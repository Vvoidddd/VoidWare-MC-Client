package dev.voidware.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.Strictness;
import dev.voidware.core.Module;
import dev.voidware.core.ModuleManager;
import dev.voidware.setting.Setting;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.jspecify.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import static java.util.Objects.requireNonNull;

public final class ConfigManager {
    private static final Logger LOGGER = requireNonNull(LoggerFactory.getLogger(ConfigManager.class));
    private static final Gson GSON = requireNonNull(new GsonBuilder().setPrettyPrinting().setStrictness(Strictness.STRICT).create());
    private static final String VERSION = "version";
    private static final String MODULES = "modules";
    private static final String ENABLED = "enabled";
    private static final String SETTINGS = "settings";
    private static final int MAX_BYTES = 1_048_576;
    private final Path root;
    private final ModuleManager manager;
    private String currentProfile = "default";

    public ConfigManager(Path root, ModuleManager manager) throws IOException {
        this.root = requireNonNull(root.toAbsolutePath().normalize());
        this.manager = manager;
        rejectSymlinks(this.root);
        Files.createDirectories(this.root);
    }

    public String currentProfile() { return currentProfile; }

    public void load(String profile) throws IOException {
        Path path = profilePath(profile);
        if (!Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {
            reset(); currentProfile = profile; save(profile); return;
        }
        JsonObject document;
        try { document = read(path); validate(document); }
        catch (IllegalArgumentException exception) {
            preserveInvalid(path);
            LOGGER.warn("Invalid profile {}; preserved original and restored defaults", profile, exception);
            reset(); currentProfile = profile; save(profile); return;
        }
        reset(); apply(document); currentProfile = profile;
    }

    public void save(String profile) throws IOException { write(profilePath(profile), snapshot()); }

    public List<@NonNull String> profiles() throws IOException {
        rejectSymlinks(root);
        try (var files = Files.list(root)) {
            return requireNonNull(files.filter(path -> Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS))
                    .map(path -> path.getFileName().toString())
                    .filter(name -> name.matches("[A-Za-z0-9_-]{1,48}\\.json")
                            && !name.equalsIgnoreCase("worlds.json") && !name.equalsIgnoreCase("hud.json"))
                    .<@NonNull String>map(name -> requireNonNull(name.substring(0, name.length() - 5))).sorted().toList());
        }
    }

    public void importProfile(Path source, String name) throws IOException {
        Path target = profilePath(name);
        JsonObject document = read(requireNonNull(source.toAbsolutePath().normalize()));
        validate(document);
        write(target, document);
    }

    public void exportProfile(String name, Path target) throws IOException {
        JsonObject document = read(profilePath(name));
        validate(document);
        write(requireNonNull(target.toAbsolutePath().normalize()), document);
    }

    public void bindWorld(String worldId, String profile) throws IOException {
        validateWorldId(worldId); profilePath(profile);
        Map<String, String> worlds = worldBindings();
        worlds.put(worldId, profile);
        JsonObject document = new JsonObject();
        worlds.forEach(document::addProperty);
        write(requireNonNull(root.resolve("worlds.json")), document);
    }

    public String profileForWorld(String worldId) throws IOException {
        validateWorldId(worldId);
        return requireNonNull(worldBindings().getOrDefault(worldId, "default"));
    }

    public void loadForWorld(String worldId) throws IOException { load(profileForWorld(worldId)); }

    private Map<String, String> worldBindings() throws IOException {
        Path path = requireNonNull(root.resolve("worlds.json"));
        rejectSymlinks(path);
        Map<String, String> bindings = new TreeMap<>();
        if (!Files.exists(path, LinkOption.NOFOLLOW_LINKS)) return bindings;
        try {
            JsonObject document = read(path);
            for (var entry : document.entrySet()) {
                validateWorldId(entry.getKey());
                if (!entry.getValue().isJsonPrimitive() || !entry.getValue().getAsJsonPrimitive().isString()) {
                    throw new IllegalArgumentException("Invalid world profile");
                }
                String profile = entry.getValue().getAsString();
                profilePath(profile); bindings.put(entry.getKey(), profile);
            }
        } catch (IllegalArgumentException exception) {
            preserveInvalid(path);
            LOGGER.warn("Invalid world bindings; preserved original and restored defaults", exception);
            bindings.clear(); write(path, new JsonObject());
        }
        return bindings;
    }

    private static void validateWorldId(@Nullable String worldId) {
        if (worldId == null || worldId.isBlank() || worldId.length() > 512 || worldId.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Invalid world identifier");
        }
    }

    private Path profilePath(@Nullable String name) throws IOException {
        if (name == null || !name.matches("[A-Za-z0-9_-]{1,48}") || name.equalsIgnoreCase("worlds") || name.equalsIgnoreCase("hud")
                || name.matches("(?i)(CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9])")) {
            throw new IllegalArgumentException("Invalid profile name");
        }
        Path path = requireNonNull(root.resolve(name + ".json")); rejectSymlinks(path); return path;
    }

    private JsonObject snapshot() {
        JsonObject document = new JsonObject(); document.addProperty(VERSION, 1);
        JsonObject modules = new JsonObject(); document.add(MODULES, modules);
        for (Module module : manager.modules()) {
            JsonObject state = new JsonObject(); modules.add(module.id(), state);
            state.addProperty(ENABLED, module.enabled()); state.add("keybind", module.keybind().toJson());
            JsonObject settings = new JsonObject(); state.add(SETTINGS, settings);
            for (Setting<?> setting : module.settings()) settings.add(setting.id(), setting.toJson());
        }
        return document;
    }

    private void validate(JsonObject document) {
        if (!document.has(VERSION) || !document.get(VERSION).isJsonPrimitive()
                || !document.get(VERSION).getAsJsonPrimitive().isNumber()
                || document.get(VERSION).getAsBigDecimal().compareTo(java.math.BigDecimal.ONE) != 0
                || !document.has(MODULES) || !document.get(MODULES).isJsonObject()) {
            throw new IllegalArgumentException("Unsupported configuration schema");
        }
        JsonObject modules = document.getAsJsonObject(MODULES);
        for (var entry : modules.entrySet()) {
            if (!entry.getValue().isJsonObject()) throw new IllegalArgumentException("Invalid module state");
            JsonObject state = entry.getValue().getAsJsonObject();
            if (!state.has(ENABLED) || !state.get(ENABLED).isJsonPrimitive()
                    || !state.get(ENABLED).getAsJsonPrimitive().isBoolean()
                    || !state.has(SETTINGS) || !state.get(SETTINGS).isJsonObject()) {
                throw new IllegalArgumentException("Invalid module state");
            }
            Module module = manager.get(requireNonNull(entry.getKey()));
            if (module == null) continue; // Unknown modules may belong to a newer installation.
            module.keybind().decode(state.get("keybind"));
            JsonObject settings = state.getAsJsonObject(SETTINGS);
            for (Setting<?> setting : module.settings()) if (settings.has(setting.id())) setting.decode(settings.get(setting.id()));
        }
    }

    private void reset() {
        manager.disableAll();
        for (Module module : manager.modules()) {
            module.keybind().reset();
            for (Setting<?> setting : module.settings()) setting.reset();
        }
    }

    private void apply(JsonObject document) {
        JsonObject modules = document.getAsJsonObject(MODULES);
        for (Module module : manager.modules()) {
            if (!modules.has(module.id())) continue;
            JsonObject state = modules.getAsJsonObject(module.id());
            module.setEnabled(state.get(ENABLED).getAsBoolean());
            module.keybind().fromJson(state.get("keybind"));
            JsonObject settings = state.getAsJsonObject(SETTINGS);
            for (Setting<?> setting : module.settings()) if (settings.has(setting.id())) setting.fromJson(settings.get(setting.id()));
        }
    }

    private static JsonObject read(Path path) throws IOException {
        rejectSymlinks(path);
        byte[] bytes;
        try (InputStream stream = Files.newInputStream(path, LinkOption.NOFOLLOW_LINKS)) { bytes = stream.readNBytes(MAX_BYTES + 1); }
        if (bytes.length > MAX_BYTES) throw new IllegalArgumentException("Configuration exceeds 1 MiB");
        String text = new String(bytes, StandardCharsets.UTF_8);
        int depth = 0;
        boolean quoted = false;
        boolean escaped = false;
        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            if (escaped) { escaped = false; continue; }
            if (quoted && character == '\\') { escaped = true; continue; }
            if (character == '"') quoted = !quoted;
            if (!quoted && (character == '{' || character == '[')) {
                depth++;
                if (depth > 32) throw new IllegalArgumentException("JSON nesting exceeds 32");
            }
            if (!quoted && (character == '}' || character == ']')) depth--;
        }
        try {
            @Nullable JsonElement element = GSON.fromJson(text, JsonElement.class);
            if (element == null || !element.isJsonObject()) throw new IllegalArgumentException("Expected configuration object");
            return requireNonNull(element.getAsJsonObject());
        } catch (com.google.gson.JsonParseException exception) { throw new IllegalArgumentException("Malformed JSON", exception); }
    }

    private static void rejectSymlinks(Path path) throws IOException {
        for (Path cursor = path; cursor != null; cursor = cursor.getParent()) {
            if (Files.isSymbolicLink(cursor)) throw new IOException("Symbolic links are not allowed: " + cursor);
        }
    }

    private static void preserveInvalid(Path path) throws IOException {
        Path backup = Files.createTempFile(path.getParent(), path.getFileName() + ".invalid-", ".bak");
        Files.copy(path, backup, StandardCopyOption.REPLACE_EXISTING, LinkOption.NOFOLLOW_LINKS);
    }

    private static void write(Path path, JsonObject document) throws IOException {
        rejectSymlinks(path);
        byte[] bytes = GSON.toJson(document).getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_BYTES) throw new IOException("Configuration exceeds 1 MiB");
        if (Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {
            try (InputStream stream = Files.newInputStream(path, LinkOption.NOFOLLOW_LINKS)) {
                if (java.util.Arrays.equals(bytes, stream.readNBytes(MAX_BYTES + 1))) return;
            }
            Path backup = requireNonNull(path.resolveSibling(path.getFileName() + ".bak")); rejectSymlinks(backup);
            Files.copy(path, backup, StandardCopyOption.REPLACE_EXISTING, LinkOption.NOFOLLOW_LINKS);
        }
        Path temporary = Files.createTempFile(path.getParent(), ".voidware-", ".tmp");
        try {
            Files.write(temporary, bytes, StandardOpenOption.TRUNCATE_EXISTING);
            rejectSymlinks(path);
            try { Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException exception) {
                LOGGER.warn("Atomic replacement unavailable for {}; using backed-up replacement", path);
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally { Files.deleteIfExists(temporary); }
    }
}
