package dev.voidware.hud;

import dev.voidware.core.Module;
import dev.voidware.core.ModuleManager;
import dev.voidware.core.WorldContext;
import dev.voidware.gui.Theme;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import org.slf4j.LoggerFactory;
import org.jspecify.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public final class HudManager {
    private final ModuleManager modules;
    private final Path root;
    private final HudLayout layout = new HudLayout();
    private final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private final Map<@NonNull String, @NonNull List<@NonNull String>> content = new LinkedHashMap<>();
    private long sessionStart = System.nanoTime();
    private @Nullable Object lastLevel;
    private String error = "";

    public HudManager(ModuleManager modules, Path configRoot) {
        this.modules = modules; root = configRoot;
    }
    public Path configRoot() { return root; }
    public HudLayout layout() { return layout; }
    public String error() { return error; }
    public void recordClick() { clicks.addLast(System.nanoTime()); }

    public WorldContext context() {
        Minecraft mc = Minecraft.getInstance();
        var server = mc.getSingleplayerServer();
        return new WorldContext(mc.player != null && mc.level != null,
                mc.player != null && mc.level != null && mc.hasSingleplayerServer()
                        && server != null && !server.isPublished());
    }

    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        var player = mc.player;
        var level = mc.level;
        var profiles = dev.voidware.VoidWareClient.profiles();
        put("Profile", "Profile  " + (profiles == null ? "unavailable" : profiles.currentProfile()));
        put("Logo", "VOIDWARE");
        put("Watermark", "VoidWare / 1.21.11");
        put("Time", Objects.requireNonNull(java.time.LocalTime.now().withNano(0).toString()));
        Runtime runtime = Runtime.getRuntime();
        put("Memory", "Memory  " + (runtime.totalMemory() - runtime.freeMemory()) / 1_048_576 + " / " + runtime.maxMemory() / 1_048_576 + " MiB");
        content.put("BindList", Objects.requireNonNull(modules.modules().stream().filter(m -> m.keybind().get() >= 0)
                .<@NonNull String>map(m -> Objects.requireNonNull(m.name() + "  [" + m.keybind().get() + "]")).toList()));
        long now = System.nanoTime();
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1_000_000_000L) clicks.removeFirst();
        if (lastLevel == null && level != null) sessionStart = now;
        lastLevel = level;
        content.put("FPS", Objects.requireNonNull(List.of("VOIDWARE  /  " + mc.getFps() + " FPS")));
        content.put("CPS", Objects.requireNonNull(List.of(clicks.size() + " CPS")));
        long seconds = (now - sessionStart) / 1_000_000_000L;
        content.put("Session", Objects.requireNonNull(List.of(Objects.requireNonNull(String.format(Locale.ROOT, "Session  %02d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60)))));
        List<@NonNull String> activeModules = new ArrayList<>();
        for (Module module : modules.modules()) if (module.active()) activeModules.add(module.name());
        content.put("Active modules", activeModules);
        content.put("FeatureList", activeModules);
        content.put("OnlineTime", Objects.requireNonNull(content.get("Session")));
        content.put("Keystrokes", Objects.requireNonNull(List.of(key("W", mc.options.keyUp.isDown()) + " " + key("A", mc.options.keyLeft.isDown())
                + " " + key("S", mc.options.keyDown.isDown()) + " " + key("D", mc.options.keyRight.isDown()),
                key("JUMP", mc.options.keyJump.isDown()) + " " + key("SNEAK", mc.options.keyShift.isDown()))));
        if (player == null || level == null) {
            for (String name : new @NonNull String[] {"Coordinates", "Direction", "Biome", "Armor", "Target", "World"})
                content.put(name, Objects.requireNonNull(List.of(name + " • join a world")));
            for (String name : new @NonNull String[] {"Name", "PlayerCount", "Weather", "IP", "Hunger", "Ping", "Durability",
                    "Inventory", "Speed", "PotionEffects", "EntityList", "Position", "CrystalCounter", "ServerBrand", "TPS"}) put(name, name + " • join a world");
            return;
        }
        put("Name", player.getName().getString());
        String brand = player.connection.serverBrand();
        put("ServerBrand", "Server  " + (brand == null ? "unknown" : brand));
        double tps = ServerMetrics.tps();
        put("TPS", Double.isNaN(tps) || ServerMetrics.silentMillis(System.nanoTime()) > 5000 ? "TPS  waiting for server samples"
                : Objects.requireNonNull(String.format(Locale.ROOT, "TPS  %.1f (estimated)", tps)));
        put("PlayerCount", "Players  " + player.connection.getOnlinePlayers().size());
        put("Weather", level.isThundering() ? "Thunderstorm" : level.isRaining() ? "Rain" : "Clear weather");
        var server = mc.getCurrentServer();
        put("IP", server == null ? "Single-player" : server.ip);
        put("Hunger", "Hunger  " + player.getFoodData().getFoodLevel() + " / 20");
        var info = player.connection.getPlayerInfo(player.getUUID());
        put("Ping", info == null ? "Ping unavailable" : "Ping  " + info.getLatency() + " ms");
        var held = player.getMainHandItem();
        put("Durability", held.isDamageableItem() ? "Durability  " + (held.getMaxDamage() - held.getDamageValue()) + " / " + held.getMaxDamage() : "Held item has no durability");
        put("Speed", Objects.requireNonNull(String.format(Locale.ROOT, "Speed  %.2f blocks/s", player.getDeltaMovement().horizontalDistance() * 20)));
        var inventory = new ArrayList<@NonNull String>();
        int crystals = 0;
        for (int slot = 0; slot < 36; slot++) {
            var item = player.getInventory().getItem(slot);
            if (item.is(net.minecraft.world.item.Items.END_CRYSTAL)) crystals += item.getCount();
            if (!item.isEmpty()) inventory.add(item.getHoverName().getString() + " x" + item.getCount());
        }
        content.put("Inventory", inventory);
        put("CrystalCounter", "Crystals  " + crystals);
        content.put("PotionEffects", Objects.requireNonNull(player.getActiveEffects().stream().<@NonNull String>map(effect -> Objects.requireNonNull(
                effect.getEffect().value().getDisplayName().getString() + " " + (effect.getAmplifier() + 1) + "  "
                        + (effect.isInfiniteDuration() ? "∞" : effect.getDuration() / 20 + "s"))).toList()));
        var entities = new LinkedHashMap<@NonNull String, @NonNull Integer>();
        for (var entity : level.entitiesForRendering()) {
            if (entity != player && entity.distanceToSqr(player) <= 4096)
                entities.merge(entity.getType().getDescription().getString(), 1, Integer::sum);
        }
        content.put("EntityList", Objects.requireNonNull(entities.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .limit(12).<@NonNull String>map(entry -> Objects.requireNonNull(entry.getKey() + " x" + entry.getValue())).toList()));
        content.put("Coordinates", Objects.requireNonNull(List.of(Objects.requireNonNull(String.format(Locale.ROOT, "XYZ  %.1f  %.1f  %.1f", player.getX(), player.getY(), player.getZ())))));
        content.put("Position", Objects.requireNonNull(content.get("Coordinates")));
        content.put("Direction", Objects.requireNonNull(List.of("Facing " + player.getDirection().getName())));
        content.put("Biome", Objects.requireNonNull(List.of(Objects.requireNonNull(level.getBiome(player.blockPosition()).unwrapKey()
                .map(key -> key.identifier().getPath().replace('_', ' ')).orElse("Unknown biome")))));
        content.put("World", Objects.requireNonNull(List.of(level.dimension().identifier().getPath(), context().status())));
        List<@NonNull String> armor = new ArrayList<>();
        for (EquipmentSlot slot : new @NonNull EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            var stack = player.getItemBySlot(slot);
            armor.add(slot.getName() + ": " + (stack.isEmpty() ? "empty" : stack.getHoverName().getString()
                    + (stack.isDamageableItem() ? " " + (stack.getMaxDamage() - stack.getDamageValue()) + "/" + stack.getMaxDamage() : "")));
        }
        content.put("Armor", armor);
        if (mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity target)
            content.put("Target", Objects.requireNonNull(List.of(target.getName().getString(), Objects.requireNonNull(String.format(Locale.ROOT, "Health %.1f / %.1f", target.getHealth(), target.getMaxHealth())))));
        else content.put("Target", Objects.requireNonNull(List.of("Target: none")));
    }

    private static String key(String name, boolean pressed) { return pressed ? "[" + name + "]" : name; }
    private void put(String name, String value) { content.put(name, Objects.requireNonNull(List.of(value))); }

    public void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!layout.enabled() || mc.player == null || mc.options.hideGui || mc.screen instanceof HudEditorScreen) return;
        draw(g, null);
    }

    void draw(GuiGraphics g, @Nullable String selected) {
        for (var entry : layout.widgets().entrySet()) {
            HudLayout.Widget widget = Objects.requireNonNull(entry.getValue());
            if (!widget.visible && !Objects.requireNonNull(entry.getKey()).equals(selected)) continue;
            Bounds bounds = bounds(Objects.requireNonNull(entry.getKey()), g.guiWidth(), g.guiHeight());
            g.pose().pushMatrix();
            g.pose().translate(bounds.x(), bounds.y());
            g.pose().scale(widget.scale, widget.scale);
            List<@NonNull String> lines = lines(Objects.requireNonNull(entry.getKey()));
            int w = (int) (bounds.width() / widget.scale);
            int h = (int) (bounds.height() / widget.scale);
            Theme.panel(g, 0, 0, w, h, widget.opacity << 24 | 0x14101F);
            if (selected != null) g.renderOutline(0, 0, w, h, widget.visible ? Theme.ACCENT : Theme.MUTED);
            var font = Minecraft.getInstance().font;
            int count = Math.min(lines.size(), Math.max(1, (h - 8) / 11));
            for (int i = 0; i < count; i++) {
                String value = i == count - 1 && lines.size() > count ? "… +" + (lines.size() - count + 1) + " lines" : Objects.requireNonNull(lines.get(i));
                String line = font.plainSubstrByWidth(value, Math.max(1, w - 12));
                int x = switch (widget.alignment) {
                    case LEFT -> 6;
                    case CENTER -> (w - font.width(line)) / 2;
                    case RIGHT -> w - font.width(line) - 6;
                };
                g.drawString(font, line, x, 5 + i * 11, widget.color, false);
            }
            g.pose().popMatrix();
        }
    }

    private List<@NonNull String> lines(String name) {
        if (!content.containsKey(name)) return Objects.requireNonNull(List.of(name));
        List<@NonNull String> lines = Objects.requireNonNull(content.get(name));
        return lines.isEmpty() ? Objects.requireNonNull(List.of(name + ": none")) : lines;
    }

    Bounds bounds(String name, int screenWidth, int screenHeight) {
        var widget = Objects.requireNonNull(layout.widgets().get(name), "Unknown HUD widget");
        var font = Minecraft.getInstance().font;
        List<@NonNull String> lines = lines(name);
        int w = (int) Math.ceil((lines.stream().mapToInt(font::width).max().orElse(70) + 12) * widget.scale);
        int h = (int) Math.ceil((lines.size() * 11 + 8) * widget.scale);
        w = Math.min(w, Math.max(1, screenWidth - 8));
        h = Math.min(h, Math.max(1, screenHeight - 8));
        return new Bounds(widget.screenX(screenWidth, w), widget.screenY(screenHeight, h), w, h);
    }

    public void load() {
        try { layout.load(Objects.requireNonNull(root.resolve("hud.json"))); error = ""; }
        catch (IOException exception) {
            String message = exception.getMessage();
            error = message == null ? "Could not load HUD layout" : message;
            LoggerFactory.getLogger(HudManager.class).warn(error, exception);
        }
    }
    public void save() {
        try { layout.save(Objects.requireNonNull(root.resolve("hud.json"))); error = ""; }
        catch (IOException exception) {
            String message = exception.getMessage();
            error = message == null ? "Could not save HUD layout" : message;
            LoggerFactory.getLogger(HudManager.class).error(error, exception);
        }
    }
    public Screen editorScreen() { return new HudEditorScreen(this); }
    record Bounds(int x, int y, int width, int height) {
        boolean contains(double x, double y) { return x >= this.x && x < this.x + width && y >= this.y && y < this.y + height; }
    }
}
