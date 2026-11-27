package dev.voidware.gui;

import dev.voidware.config.ConfigManager;
import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.core.ModuleManager;
import dev.voidware.hud.HudManager;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import org.slf4j.LoggerFactory;

public final class ClickGuiScreen extends Screen {
    private final ModuleManager modules;
    private final ConfigManager config;
    private final HudManager hud;
    private Screen parent;
    private final List<AbstractWidget> rows = new ArrayList<>();
    private EditBox search;
    private Category category;
    private int scroll;
    private int left;
    private int top;
    private int panelWidth;
    private int panelHeight;
    private String query = "";
    private String error = "";

    public ClickGuiScreen(ModuleManager modules, ConfigManager config, HudManager hud) {
        super(Component.literal("VoidWare"));
        this.modules = modules;
        this.config = config;
        this.hud = hud;
    }

    public ClickGuiScreen parent(Screen parent) { this.parent = parent; return this; }

    @Override protected void init() {
        panelWidth = Math.min(720, width - 16);
        panelHeight = Math.min(450, height - 16);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        rows.clear();
        search = addRenderableWidget(new EditBox(font, left + 120, top + 14, panelWidth - 134, 18,
                Component.literal("Search modules")));
        search.setBordered(false);
        search.setTextColor(Theme.TEXT);
        search.setHint(Component.literal("Search modules..."));
        search.setValue(query);
        search.setMaxLength(80);
        search.setResponder(value -> { query = value; scroll = 0; refreshRows(); });
        addRenderableWidget(new Theme.Button(left + 10, top + 54, 94, 23, category == null ? "• All modules" : "All modules", () -> select(null)));
        if (panelHeight < 335) {
            addRenderableWidget(new Theme.Button(left + 10, top + 82, 94, 23,
                    category == null ? "Category >" : titleCase(category.name()), () -> {
                        category = Category.values()[category == null ? 0 : (category.ordinal() + 1) % Category.values().length];
                        scroll = 0; rebuildWidgets();
                    }));
        } else {
            int y = top + 82;
            for (Category value : Category.values()) {
                addRenderableWidget(new Theme.Button(left + 10, y, 94, 23,
                        (category == value ? "• " : "") + titleCase(value.name()), () -> select(value)));
                y += 27;
            }
        }
        addRenderableWidget(new Theme.Button(left + 10, top + panelHeight - 64, 94, 23, "HUD editor",
                () -> minecraft.setScreen(hud.editorScreen())));
        addRenderableWidget(new Theme.Button(left + 10, top + panelHeight - 36, 94, 23, "Profiles",
                () -> minecraft.setScreen(new ProfileScreen(this, config, hud.configRoot()))));
        refreshRows();
    }

    private static String titleCase(String text) {
        return text.charAt(0) + text.substring(1).toLowerCase(Locale.ROOT);
    }

    private void select(Category value) { category = value; scroll = 0; rebuildWidgets(); }

    private List<Module> filtered() {
        String needle = query.toLowerCase(Locale.ROOT);
        return modules.modules().stream().filter(m -> category == null || m.category() == category)
                .filter(m -> (m.name() + " " + m.description()).toLowerCase(Locale.ROOT).contains(needle)).toList();
    }

    private int rowStride() { return panelHeight < 335 ? 42 : 50; }
    private int capacity() { return Math.max(1, (panelHeight - 88) / rowStride()); }

    private void refreshRows() {
        rows.forEach(this::removeWidget);
        rows.clear();
        List<Module> list = filtered();
        scroll = Math.clamp(scroll, 0, Math.max(0, list.size() - capacity()));
        for (int i = scroll; i < Math.min(list.size(), scroll + capacity()); i++) {
            Module module = list.get(i);
            int y = top + 54 + (i - scroll) * rowStride();
            Theme.Button toggle = new Theme.Button(left + panelWidth - 102, y + 7, 42, 25,
                    module.enabled() ? "ON" : "OFF", () -> { module.toggle(); save(); refreshRows(); }).selected(module.enabled());
            toggle.setTooltip(Tooltip.create(Component.literal("Toggle " + module.name())));
            Theme.Button settings = new Theme.Button(left + panelWidth - 54, y + 7, 34, 25, "...",
                    () -> minecraft.setScreen(new ModuleSettingsScreen(this, module, this::save)));
            settings.setTooltip(Tooltip.create(Component.literal(module.name() + " settings and keybind")));
            rows.add(addRenderableWidget(toggle));
            rows.add(addRenderableWidget(settings));
        }
    }

    private void save() {
        try { config.save(config.currentProfile()); error = ""; }
        catch (IOException | IllegalArgumentException exception) {
            error = "Could not save profile; see log";
            LoggerFactory.getLogger(ClickGuiScreen.class).error(error, exception);
        }
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x99090710);
        Theme.panel(g, left + 3, top + 5, panelWidth, panelHeight, 0x66000000);
        Theme.panel(g, left, top, panelWidth, panelHeight, Theme.BACKGROUND);
        g.drawString(font, "VOIDWARE", left + 14, top + 16, Theme.ACCENT, false);
        g.drawString(font, "OFFLINE FIRST", left + 14, top + 32, Theme.MUTED, false);
        g.fill(left + 112, top + 48, left + 113, top + panelHeight - 14, 0xFF342B45);
        List<Module> list = filtered();
        for (int i = scroll; i < Math.min(list.size(), scroll + capacity()); i++) {
            Module module = list.get(i);
            int y = top + 54 + (i - scroll) * rowStride();
            Theme.panel(g, left + 120, y, panelWidth - 132, rowStride() - 6, Theme.PANEL);
            if (module.enabled()) g.fill(left + 120, y + 10, left + 122, y + 34, module.active() ? Theme.ACCENT : 0xFF70617F);
            int textWidth = panelWidth - 238;
            g.drawString(font, font.plainSubstrByWidth(module.name(), textWidth), left + 130, y + 8, Theme.TEXT, false);
            g.drawString(font, font.plainSubstrByWidth(module.description(), textWidth), left + 130, y + 23, Theme.MUTED, false);
            if (mouseX >= left + 120 && mouseX < left + panelWidth - 106 && mouseY >= y && mouseY < y + rowStride() - 6)
                g.setTooltipForNextFrame(font, Component.literal(module.description() +
                        (module.localOnly() ? " • Requires a private single-player world" : "")), mouseX, mouseY);
        }
        String status = error.isEmpty() ? hud.context().status() + " | " + list.size() + " modules | RSHIFT / ESC close" : error;
        g.drawString(font, font.plainSubstrByWidth(status, panelWidth - 138), left + 122,
                top + panelHeight - 22, Theme.MUTED, false);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        refreshRows();
        return true;
    }

    @Override public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) { onClose(); return true; }
        return super.keyPressed(event);
    }

    @Override public void onClose() { save(); minecraft.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
