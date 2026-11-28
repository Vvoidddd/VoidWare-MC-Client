package dev.voidware.update;

import com.google.gson.JsonParser;
import dev.voidware.VoidWareClient;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipFile;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.metadata.ModOrigin;

/** Only the CI-gated, same-dependency Pages channel is eligible for automatic replacement. */
public final class AutoUpdater {
    private static final String BASE = "https://vvoidddd.github.io/VoidWare-MC-Client/";
    private static final int MAX_JAR = 32 * 1024 * 1024;
    private static final AtomicBoolean CHECKING = new AtomicBoolean();
    private static volatile String status = "Updates: not checked";
    private static volatile Pending pending;
    private static volatile boolean stopping;
    private static String notified = "";
    private record Pending(Path target, Path staged, String oldHash, String newHash) { }
    private AutoUpdater() { }

    private static Path directory() { return FabricLoader.getInstance().getConfigDir().resolve("voidware/updates"); }
    private static Path disabledFile() { return directory().resolve("disabled"); }
    public static String status() { return status; }
    public static void tick() {
        var update = pending;
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (update != null && player != null && !notified.equals(update.newHash())) {
            notified = update.newHash();
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("VoidWare update ready. Close Minecraft, wait a few seconds, then reopen to apply."), false);
        }
    }

    public static String command(String argument) throws IOException {
        switch (argument) {
            case "off" -> {
                UpdateFiles.safe(disabledFile()); Files.createDirectories(directory()); Files.writeString(disabledFile(), "Automatic updates disabled\n");
                pending = null; status = "Updates: disabled";
            }
            case "on" -> { UpdateFiles.safe(disabledFile()); Files.deleteIfExists(disabledFile()); check(); }
            case "check" -> check();
            case "", "status" -> { }
            default -> throw new IllegalArgumentException("Usage: /vw updates [status|check|on|off]");
        }
        return status;
    }

    public static void check() {
        if (stopping || pending != null || !CHECKING.compareAndSet(false, true)) return;
        Thread.ofPlatform().daemon().name("VoidWare update check").start(() -> {
            try { prepare(); }
            catch (Exception exception) {
                status = "Updates: unavailable; keeping current version";
                VoidWareClient.LOGGER.warn("Update check failed; installed JAR unchanged", exception);
            } finally { CHECKING.set(false); }
        });
    }

    private static void prepare() throws IOException {
        if (Files.exists(disabledFile())) { status = "Updates: disabled"; return; }
        var loader = FabricLoader.getInstance();
        var mod = loader.getModContainer("voidware").orElseThrow();
        if (loader.isDevelopmentEnvironment() || mod.getOrigin().getKind() != ModOrigin.Kind.PATH || mod.getOrigin().getPaths().size() != 1) {
            status = "Updates: development build"; return;
        }
        Path target = mod.getOrigin().getPaths().getFirst().toAbsolutePath().normalize();
        Path mods = loader.getGameDir().resolve("mods").toAbsolutePath().normalize();
        if (!target.getParent().equals(mods) || !Files.isRegularFile(target) || !target.toString().endsWith(".jar")) {
            status = "Updates: use installer for this layout"; return;
        }
        UpdateFiles.safe(target); UpdateFiles.safe(directory());
        Properties current = buildInfo(target);
        long build = Long.parseLong(current.getProperty("build", "0"));
        if (build == 0) { status = "Updates: local build"; return; }
        status = "Updates: checking";
        var manifest = JsonParser.parseString(new String(download(BASE + "update.json", 16_384), StandardCharsets.UTF_8)).getAsJsonObject();
        long nextBuild = manifest.get("build").getAsBigDecimal().longValueExact();
        if (nextBuild <= build) { status = "Updates: up to date"; return; }
        for (String dependency : new String[] {"minecraft", "loader", "api"}) {
            String id = dependency.equals("loader") ? "fabricloader" : dependency.equals("api") ? "fabric-api" : dependency;
            String required = manifest.get(dependency).getAsString();
            if (!required.equals(current.getProperty(dependency)) || !required.equals(loader.getModContainer(id).orElseThrow().getMetadata().getVersion().getFriendlyString())) {
                status = "Updates: new installer required for dependencies"; return;
            }
        }
        String digest = manifest.get("sha256").getAsString();
        String url = manifest.get("url").getAsString();
        long size = manifest.get("size").getAsBigDecimal().longValueExact();
        validateArtifact(url, digest, size);
        status = "Updates: downloading";
        byte[] bytes = download(url, MAX_JAR);
        if (bytes.length != size) throw new IOException("Incomplete update download");
        Files.createDirectories(directory());
        Path staged = Files.createTempFile(directory(), "pending-", ".jar.download");
        try {
            Files.write(staged, bytes);
            if (!UpdateFiles.hash(staged).equals(digest)) throw new IOException("Update checksum mismatch");
            Properties next = buildInfo(staged);
            if (!next.getProperty("build", "").equals(Long.toString(nextBuild)) || !next.getProperty("revision", "").equals(manifest.get("revision").getAsString()))
                throw new IOException("Update identity mismatch");
            for (String dependency : new String[] {"minecraft", "loader", "api"})
                if (!next.getProperty(dependency, "").equals(current.getProperty(dependency))) throw new IOException("Update dependencies changed");
            if (stopping || Files.exists(disabledFile())) { Files.deleteIfExists(staged); return; }
            pending = new Pending(target, staged, UpdateFiles.hash(target), digest);
            status = "Update ready — close Minecraft, then reopen";
        } catch (IOException | RuntimeException exception) { Files.deleteIfExists(staged); throw exception; }
    }

    static void validateArtifact(String url, String digest, long size) throws IOException {
        if (!digest.matches("[0-9a-f]{64}") || !url.equals(BASE + "downloads/voidware-" + digest + ".jar"))
            throw new IOException("Invalid update URL or checksum");
        if (size <= 0 || size > MAX_JAR) throw new IOException("Invalid update size");
    }

    static Properties buildInfo(Path path) throws IOException {
        try (var jar = new ZipFile(path.toFile())) {
            var entry = jar.getEntry("voidware-build.properties");
            var metadata = jar.getEntry("fabric.mod.json");
            if (entry == null || metadata == null) throw new IOException("Not a VoidWare build");
            try (var input = jar.getInputStream(metadata)) {
                if (!JsonParser.parseString(new String(input.readNBytes(16_385), StandardCharsets.UTF_8)).getAsJsonObject().get("id").getAsString().equals("voidware"))
                    throw new IOException("Wrong mod in update");
            }
            var properties = new Properties();
            try (var input = jar.getInputStream(entry)) { properties.load(new java.io.ByteArrayInputStream(input.readNBytes(16_384))); }
            return properties;
        }
    }

    private static byte[] download(String url, int limit) throws IOException {
        if (!url.startsWith(BASE)) throw new IOException("Untrusted update origin");
        var connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
        connection.setConnectTimeout((int) Duration.ofSeconds(10).toMillis());
        connection.setReadTimeout((int) Duration.ofSeconds(20).toMillis());
        connection.setInstanceFollowRedirects(false);
        connection.setRequestProperty("User-Agent", "VoidWare-Updater");
        try {
            if (connection.getResponseCode() != 200 || connection.getContentLengthLong() > limit) throw new IOException("Update server response rejected");
            try (var stream = connection.getInputStream()) {
                byte[] bytes = stream.readNBytes(limit + 1);
                if (bytes.length > limit) throw new IOException("Update exceeds size limit");
                return bytes;
            }
        } finally { connection.disconnect(); }
    }

    public static synchronized void shutdown() {
        stopping = true;
        Pending update = pending;
        if (update == null || Files.exists(disabledFile())) return;
        try {
            UpdateFiles.safe(directory());
            Path helper = directory().resolve("helper.jar");
            UpdateFiles.safe(helper);
            Files.copy(update.target(), helper, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            if (!UpdateFiles.hash(helper).equals(update.oldHash())) throw new IOException("Installed JAR changed before update");
            boolean windows = System.getProperty("os.name", "").startsWith("Windows");
            Path java = Path.of(System.getProperty("java.home"), "bin", windows ? "javaw.exe" : "java");
            Path log = directory().resolve("last-update.log");
            UpdateFiles.safe(log);
            new ProcessBuilder(java.toString(), "-cp", helper.toString(), UpdateFiles.class.getName(), Long.toString(ProcessHandle.current().pid()),
                    update.target().toString(), update.staged().toString(), update.oldHash(), update.newHash())
                    .redirectErrorStream(true).redirectOutput(log.toFile()).start();
        } catch (IOException exception) { VoidWareClient.LOGGER.error("Cannot start updater; installed JAR unchanged", exception); }
    }
}
