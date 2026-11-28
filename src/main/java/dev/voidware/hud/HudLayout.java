package dev.voidware.hud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.Strictness;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/** HUD coordinates are normalized and clamped so resizing cannot lose a widget. */
public final class HudLayout {
    private static final Gson JSON = Objects.requireNonNull(new GsonBuilder().setPrettyPrinting().setStrictness(Strictness.STRICT).create());
    private static final int MAX_BYTES = 65_536;
    private static final int MAX_DEPTH = 32;
    public enum Alignment { LEFT, CENTER, RIGHT }

    public static final class Widget {
        public double x;
        public double y;
        public boolean visible = true;
        public float scale = 1;
        public int color = 0xFFF1EDF8;
        public int opacity = 160;
        public Alignment alignment = Alignment.LEFT;

        Widget(double x, double y) { this.x = x; this.y = y; }

        public void position(double x, double y) {
            if (!Double.isFinite(x) || !Double.isFinite(y)) throw new IllegalArgumentException("Non-finite HUD position");
            this.x = Math.clamp(x, 0, 1); this.y = Math.clamp(y, 0, 1);
        }

        public int screenX(int screenWidth, int widgetWidth) {
            return (int) Math.round(x * Math.max(0, screenWidth - widgetWidth));
        }

        public int screenY(int screenHeight, int widgetHeight) {
            return (int) Math.round(y * Math.max(0, screenHeight - widgetHeight));
        }
    }

    private final Map<@NonNull String, @NonNull Widget> widgets = new LinkedHashMap<>();
    private boolean enabled = true;

    public HudLayout() {
        @NonNull String[] names = {"FPS", "Coordinates", "Direction", "Biome", "Keystrokes", "CPS", "Session", "Active modules", "Armor", "Target", "World"};
        for (int i = 0; i < names.length; i++) {
            Widget widget = new Widget(i < 7 ? .02 : .98, .02 + (i < 7 ? i : i - 7) * .13);
            widget.visible = i < 2;
            widgets.put(names[i], widget);
        }
        @NonNull String[] extra = {"Name", "Profile", "PlayerCount", "Weather", "BindList", "IP", "Memory", "Hunger",
                "Logo", "Watermark", "Ping", "Time", "Durability", "Inventory", "OnlineTime", "Speed",
                "PotionEffects", "EntityList", "Position", "FeatureList", "CrystalCounter", "ServerBrand", "TPS"};
        for (int i = 0; i < extra.length; i++) {
            Widget widget = new Widget(.1 + (i % 3) * .3, .03 + (i / 3 % 8) * .12);
            widget.visible = false;
            widgets.put(extra[i], widget);
        }
    }

    public Map<@NonNull String, @NonNull Widget> widgets() { return Objects.requireNonNull(java.util.Collections.unmodifiableMap(widgets)); }
    public boolean enabled() { return enabled; }
    public void setEnabled(boolean value) { enabled = value; }

    public void save(Path path) throws IOException {
        requireSafe(path);
        JsonObject data = new JsonObject();
        data.addProperty("version", 1);
        data.addProperty("enabled", enabled);
        data.add("widgets", JSON.toJsonTree(widgets));
        String encoded = JSON.toJson(data);
        Files.createDirectories(path.getParent());
        if (Files.exists(path) && encoded.equals(new String(readBounded(path), StandardCharsets.UTF_8))) return;
        Path backup = Objects.requireNonNull(path.resolveSibling(path.getFileName() + ".bak"));
        requireSafe(backup);
        if (Files.exists(path, LinkOption.NOFOLLOW_LINKS)) Files.copy(path, backup, StandardCopyOption.REPLACE_EXISTING);
        Path temporary = Files.createTempFile(path.getParent(), "hud-", ".tmp");
        try {
            Files.writeString(temporary, encoded, StandardCharsets.UTF_8);
            try { Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException exception) { Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(temporary); }
    }

    public void load(Path path) throws IOException {
        requireSafe(path);
        if (!Files.exists(path)) return;
        byte[] bytes = readBounded(path);
        try {
            if (bytes.length > MAX_BYTES) throw new IllegalArgumentException("HUD layout exceeds 64 KiB");
            String text = new String(bytes, StandardCharsets.UTF_8);
            checkDepth(text);
            @Nullable JsonObject root = JSON.<@Nullable JsonObject>fromJson(text, (java.lang.reflect.Type) JsonObject.class);
            if (root == null) throw new IllegalArgumentException("Expected HUD layout object");
            if (number(root.get("version")).intValueExact() != 1) throw new IllegalArgumentException("Unsupported HUD version");
            boolean parsedEnabled = root.has("enabled") ? booleanValue(root.get("enabled")) : true;
            JsonObject data = Objects.requireNonNull(root.getAsJsonObject("widgets"), "Expected HUD widgets object");
            Map<@NonNull String, @NonNull Widget> parsed = new LinkedHashMap<>();
            for (var entry : widgets.entrySet()) {
                JsonElement element = data.get(entry.getKey());
                if (element == null) continue;
                JsonObject object = element.getAsJsonObject();
                Widget value = new Widget(0, 0);
                value.position(number(object.get("x")).doubleValue(), number(object.get("y")).doubleValue());
                value.scale = number(object.get("scale")).floatValue();
                value.opacity = number(object.get("opacity")).intValueExact();
                if (!Float.isFinite(value.scale) || value.scale < .5 || value.scale > 3 || value.opacity < 0 || value.opacity > 255)
                    throw new IllegalArgumentException("Invalid HUD scale or opacity");
                value.color = number(object.get("color")).intValueExact();
                value.visible = booleanValue(object.get("visible"));
                value.alignment = Alignment.valueOf(Objects.requireNonNull(object.get("alignment").getAsString()));
                parsed.put(Objects.requireNonNull(entry.getKey()), value);
            }
            widgets.putAll(parsed);
            enabled = parsedEnabled;
        } catch (RuntimeException exception) {
            Path preserved = Files.createTempFile(path.getParent(), "hud-", ".invalid");
            Files.move(path, preserved, StandardCopyOption.REPLACE_EXISTING);
            throw new IOException("Invalid HUD layout; original preserved at " + preserved.getFileName(), exception);
        }
    }

    private static byte[] readBounded(Path path) throws IOException {
        try (var stream = Files.newInputStream(path)) { return Objects.requireNonNull(stream.readNBytes(MAX_BYTES + 1)); }
    }

    private static java.math.BigDecimal number(@Nullable JsonElement value) {
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber())
            throw new IllegalArgumentException("Expected number");
        return Objects.requireNonNull(value.getAsBigDecimal());
    }

    private static void checkDepth(String text) {
        int depth = 0;
        boolean quoted = false;
        boolean escaped = false;
        for (int i = 0; i < text.length(); i++) {
            char value = text.charAt(i);
            if (escaped) { escaped = false; continue; }
            if (quoted && value == '\\') { escaped = true; continue; }
            if (value == '"') quoted = !quoted;
            if (!quoted && (value == '{' || value == '[')) {
                depth++;
                if (depth > MAX_DEPTH) throw new IllegalArgumentException("HUD layout nesting exceeds " + MAX_DEPTH);
            }
            if (!quoted && (value == '}' || value == ']')) depth--;
        }
    }

    private static boolean booleanValue(@Nullable JsonElement value) {
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean())
            throw new IllegalArgumentException("Expected boolean");
        return value.getAsBoolean();
    }

    private static void requireSafe(Path path) throws IOException {
        for (Path part = path.toAbsolutePath(); part != null; part = part.getParent()) {
            if (Files.isSymbolicLink(part)) throw new IOException("Symbolic links are not accepted for HUD configuration");
        }
    }
}
