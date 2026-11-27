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
        content.put("Keystrokes", Objects.requireNonNull(List.of(key("W", mc.options.keyUp.isDown()) + " " + key("A", mc.options.keyLeft.isDown())
                + " " + key("S", mc.options.keyDown.isDown()) + " " + key("D", mc.options.keyRight.isDown()),
                key("JUMP", mc.options.keyJump.isDown()) + " " + key("SNEAK", mc.options.keyShift.isDown()))));
        if (player == null || level == null) {
            for (String name : new @NonNull String[] {"Coordinates", "Direction", "Biome", "Armor", "Target", "World"})
                content.put(name, Objects.requireNonNull(List.of(name + " • join a world")));
            return;
        }
        content.put("Coordinates", Objects.requireNonNull(List.of(Objects.requireNonNull(String.format(Locale.ROOT, "XYZ  %.1f  %.1f  %.1f", player.getX(), player.getY(), player.getZ())))));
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

    public void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!layout.enabled() || mc.player == null || mc.options.hideGui || mc.screen instanceof HudEditorScreen) return;
        draw(g, false);
    }

    void draw(GuiGraphics g, boolean preview) {
        for (var entry : layout.widgets().entrySet()) {
            HudLayout.Widget widget = Objects.requireNonNull(entry.getValue());
            if (!widget.visible && !preview) continue;
            Bounds bounds = bounds(Objects.requireNonNull(entry.getKey()), g.guiWidth(), g.guiHeight());
            g.pose().pushMatrix();
            g.pose().translate(bounds.x(), bounds.y());
            g.pose().scale(widget.scale, widget.scale);
            List<@NonNull String> lines = lines(Objects.requireNonNull(entry.getKey()));
            int w = (int) (bounds.width() / widget.scale);
            int h = (int) (bounds.height() / widget.scale);
            Theme.panel(g, 0, 0, w, h, widget.opacity << 24 | 0x14101F);
            if (preview) g.renderOutline(0, 0, w, h, widget.visible ? Theme.ACCENT : Theme.MUTED);
            var font = Minecraft.getInstance().font;
            for (int i = 0; i < lines.size(); i++) {
                String line = Objects.requireNonNull(lines.get(i));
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
