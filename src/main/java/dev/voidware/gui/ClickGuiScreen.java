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
import java.util.Objects;
import org.jspecify.annotations.NonNull;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import org.slf4j.LoggerFactory;
import org.jspecify.annotations.Nullable;

public final class ClickGuiScreen extends MenuScreen {
    private final ModuleManager modules;
    private final ConfigManager config;
    private final HudManager hud;
    private @Nullable Screen parent;
    private final List<@NonNull AbstractWidget> rows = new ArrayList<>();
    private @Nullable Category category;
    private int scroll, left, top, panelWidth, panelHeight, sidebar, contentX, contentWidth, columns, cardWidth, stride, listTop;
    private boolean compact;
    private String query = "";
    private String error = "";

    public ClickGuiScreen(ModuleManager modules, ConfigManager config, HudManager hud) {
        super(Component.literal("VoidWare"));
        this.modules = modules; this.config = config; this.hud = hud;
    }
    public ClickGuiScreen parent(@Nullable Screen parent) { this.parent = parent; return this; }

    @Override protected void layoutMenu() {
        panelWidth = Math.min(780, width - 16);
        panelHeight = Math.min(400, height - 32);
        left = (width - panelWidth) / 2; top = (height - panelHeight) / 2;
        compact = panelWidth < 540 || panelHeight < 310;
        sidebar = compact ? 100 : 140;
        contentX = left + sidebar + 16;
        contentWidth = panelWidth - sidebar - 32;
        columns = contentWidth >= 420 && !compact ? 2 : 1;
        cardWidth = (contentWidth - (columns - 1) * 10) / columns;
        stride = compact ? 48 : 88;
        listTop = top + (compact ? 70 : 94);
        rows.clear();
        int searchX = compact ? contentX + 23 : left + panelWidth - 223;
        int searchY = compact ? top + 42 : top + 24;
        EditBox search = addRenderableWidget(new EditBox(font, searchX, searchY, compact ? contentWidth - 29 : 193, 18,
                Component.literal("Search modules")));
        search.setBordered(false); search.setTextColor(Theme.TEXT); search.setTextShadow(false);
        search.setHint(Theme.text("Search modules..."));
        search.setValue(query); search.setMaxLength(80);
        search.setResponder(value -> { query = Objects.requireNonNull(value); scroll = 0; refreshRows(); });
        int navY = top + (compact ? 62 : 72);
        addNavigation(navY, null, "All modules");
        if (panelHeight < 340) {
            addRenderableWidget(new Theme.Button(left + 10, navY + 31, sidebar - 20, 25,
                    category == null ? "Categories >" : titleCase(category) + " >", () -> {
                        category = Category.values()[category == null ? 0 : (category.ordinal() + 1) % Category.values().length];
                        scroll = 0; rebuildWidgets();
                    }));
        } else {
            for (int i = 0; i < Category.values().length; i++) {
                Category value = Category.values()[i];
                addNavigation(navY + 31 + i * (panelHeight < 380 ? 26 : 29), value, titleCase(value));
            }
        }
        addRenderableWidget(new Theme.Button(left + 10, top + panelHeight - 79, sidebar - 20, 25, "HUD editor",
                () -> minecraft.setScreen(hud.editorScreen())));
        addRenderableWidget(new Theme.Button(left + 10, top + panelHeight - 49, sidebar - 20, 25, "Profiles",
                () -> minecraft.setScreen(new ProfileScreen(this, config, hud.configRoot()))));
        refreshRows();
    }
    private void addNavigation(int y, @Nullable Category value, String label) {
        long count = modules.modules().stream().filter(m -> value == null || m.category() == value).count();
        if (compact) addRenderableWidget(new Theme.Button(left + 10, y, sidebar - 20, 25, label, () -> select(value)).selected(category == value));
        else addRenderableWidget(new Theme.NavigationButton(left + 10, y, sidebar - 20, 26, label, value == null ? 5 : value.ordinal(),
                "" + count, category == value, () -> select(value)));
    }
    private static String titleCase(Category value) {
        String text = value.name();
        return text.charAt(0) + text.substring(1).toLowerCase(Locale.ROOT);
    }
    private void select(@Nullable Category value) { category = value; scroll = 0; rebuildWidgets(); }
    private List<@NonNull Module> filtered() {
        String needle = query.toLowerCase(Locale.ROOT);
        return Objects.requireNonNull(modules.modules().stream().filter(m -> category == null || m.category() == category)
                .filter(m -> (m.name() + " " + m.description()).toLowerCase(Locale.ROOT).contains(needle))
                .sorted(java.util.Comparator.comparing(Module::name, String.CASE_INSENSITIVE_ORDER)).toList());
    }
    private int visibleRows() { return Math.max(1, (top + panelHeight - 31 - listTop) / stride); }
    private int capacity() { return visibleRows() * columns; }
    private int cardX(int index) { return contentX + index % columns * (cardWidth + 10); }
    private int cardY(int index) { return listTop + index / columns * stride; }

    private void refreshRows() {
        rows.forEach(this::removeWidget); rows.clear();
        var list = filtered();
        int totalRows = (list.size() + columns - 1) / columns;
        scroll = Math.clamp(scroll, 0, Math.max(0, totalRows - visibleRows()));
        int start = scroll * columns;
        for (int i = start; i < Math.min(list.size(), start + capacity()); i++) {
            Module module = Objects.requireNonNull(list.get(i));
            int x = cardX(i - start), y = cardY(i - start);
            var toggle = new Theme.Toggle(x + cardWidth - 41, y + 8, module.name(), module::enabled,
                    () -> { module.toggle(); save(); });
            var settings = new Theme.Button(x + cardWidth - (compact ? 62 : 70), y + (compact ? 25 : 53), compact ? 51 : 59, compact ? 15 : 21,
                    "Settings", () -> minecraft.setScreen(module instanceof dev.voidware.modules.world.MineBot miner
                            ? new MiningScreen(this, miner) : new ModuleSettingsScreen(this, module, this::save)));
            rows.add(addRenderableWidget(toggle)); rows.add(addRenderableWidget(settings));
        }
    }
    private void save() {
        try { config.save(config.currentProfile()); error = ""; }
        catch (IOException | IllegalArgumentException exception) {
            error = "Could not save profile; see log";
            LoggerFactory.getLogger(ClickGuiScreen.class).error(error, exception);
        }
    }

    @Override protected void renderMenu(GuiGraphics g, int mouseX, int mouseY, float delta) {
        String tooltip = "";
        g.fill(0, 0, width, height, 0xB308090D);
        Theme.panel(g, left + 4, top + 7, panelWidth, panelHeight, 0x55000000);
        Theme.surface(g, left, top, panelWidth, panelHeight, Theme.BACKGROUND, Theme.BORDER);
        g.fill(left + sidebar, top + 1, left + sidebar + 1, top + panelHeight - 1, Theme.BORDER);
        Theme.mark(g, left + 16, top + 19, compact ? 18 : 23, Theme.ACCENT);
        Theme.heading(g, compact ? "Void" : "VoidWare", left + (compact ? 41 : 47), top + 23, compact ? 1.1f : 1.2f, Theme.TEXT);
        if (!compact) Theme.text(g, "WORKSPACE", left + 16, top + 59, Theme.MUTED, sidebar - 25);
        Theme.heading(g, category == null ? "All modules" : titleCase(category), contentX, top + (compact ? 17 : 23), compact ? 1.2f : 1.5f, Theme.TEXT);
        if (!compact) Theme.text(g, "Fine-tune the way you play.", contentX, top + 47, Theme.MUTED);
        int searchBoxX = compact ? contentX : left + panelWidth - 240;
        int searchBoxY = top + (compact ? 35 : 16);
        int searchWidth = compact ? contentWidth : 224;
        Theme.surface(g, searchBoxX, searchBoxY, searchWidth, 27, 0xFF171820, Theme.BORDER);
        g.renderOutline(searchBoxX + 9, searchBoxY + 8, 6, 6, Theme.MUTED);
        Theme.line(g, searchBoxX + 14, searchBoxY + 13, searchBoxX + 18, searchBoxY + 17, 1, Theme.MUTED);
        var list = filtered();
        if (!compact) {
            Theme.text(g, list.size() + " modules", contentX, top + 74, Theme.MUTED);
            String active = modules.modules().stream().filter(module -> module.active()).count() + " active";
            Theme.text(g, active, left + panelWidth - Theme.textWidth(active) - 17, top + 74, Theme.ACCENT);
        }
        int start = scroll * columns;
        for (int i = start; i < Math.min(list.size(), start + capacity()); i++) {
            Module module = Objects.requireNonNull(list.get(i));
            int x = cardX(i - start), y = cardY(i - start);
            boolean hovered = mouseX >= x && mouseX < x + cardWidth && mouseY >= y && mouseY < y + stride - 8;
            Theme.surface(g, x, y, cardWidth, stride - 8, hovered ? 0xFF22232D : Theme.PANEL,
                    module.enabled() ? 0xFF665180 : hovered ? 0xFF4A465D : Theme.BORDER);
            if (!compact) Theme.icon(g, x + 11, y + 11, module.category().ordinal(), module.enabled() ? Theme.ACCENT : Theme.MUTED);
            Theme.text(g, module.name(), x + (compact ? 10 : 30), y + 11, Theme.TEXT, cardWidth - (compact ? 57 : 80));
            if (compact) Theme.text(g, module.description(), x + 10, y + 27, Theme.MUTED, cardWidth - 81);
            else {
                var description = font.split(Theme.text(module.description()), cardWidth - 20);
                for (int line = 0; line < Math.min(2, description.size()); line++)
                    g.drawString(font, Objects.requireNonNull(description.get(line)), x + 10, y + 30 + line * 11, Theme.MUTED, false);
            }
            if (!compact) {
                String state = module.active() ? "ACTIVE" : module.enabled() ? "WAITING FOR WORLD" : titleCase(module.category());
                Theme.text(g, state, x + 11, y + 60, module.active() ? Theme.GREEN : module.enabled() ? Theme.ACCENT : Theme.MUTED, cardWidth - 92);
            }
            if (hovered && mouseX < x + cardWidth - 70)
                tooltip = module.description() + (module.localOnly() ? " • Private single-player only" : "");
        }
        if (list.isEmpty()) {
            Theme.heading(g, "No matching modules", contentX + 12, listTop + 28, 1.25f, Theme.TEXT);
            Theme.text(g, "Try a different search or category.", contentX + 12, listTop + 52, Theme.MUTED, contentWidth - 24);
        }
        int totalRows = (list.size() + columns - 1) / columns;
        if (totalRows > visibleRows()) {
            int trackHeight = visibleRows() * stride - 8, thumbHeight = Math.max(14, trackHeight * visibleRows() / totalRows);
            int thumbY = listTop + (trackHeight - thumbHeight) * scroll / (totalRows - visibleRows());
            g.fill(left + panelWidth - 8, listTop, left + panelWidth - 6, listTop + trackHeight, Theme.BORDER);
            g.fill(left + panelWidth - 8, thumbY, left + panelWidth - 6, thumbY + thumbHeight, Theme.ACCENT);
        }
        Theme.text(g, "RSHIFT / ESC", left + 15, top + panelHeight - 16, Theme.MUTED, sidebar - 25);
        String status = error.isEmpty() ? hud.context().status() + "  ·  " + config.currentProfile()
                + "  ·  " + dev.voidware.update.AutoUpdater.status() : error;
        Theme.text(g, status, contentX, top + panelHeight - 18, error.isEmpty() ? Theme.MUTED : 0xFFFFA9BD, contentWidth);
        renderWidgets(g, mouseX, mouseY, delta);
        if (!tooltip.isEmpty()) {
            // Draw inside the menu transform; vanilla deferred tooltips use the game's HUD coordinates.
            int w = Math.min(280, width - 24);
            var lines = font.split(Theme.text(tooltip), w - 16);
            int h = lines.size() * 11 + 14;
            int x = Math.clamp(mouseX + 12, 8, Math.max(8, width - w - 8));
            int y = Math.clamp(mouseY + 14, 8, Math.max(8, height - h - 8));
            Theme.surface(g, x, y, w, h, Theme.BACKGROUND, Theme.ACCENT);
            for (int i = 0; i < lines.size(); i++) g.drawString(font, Objects.requireNonNull(lines.get(i)), x + 8, y + 7 + i * 11, Theme.TEXT, false);
        }
    }
    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical); refreshRows(); return true;
    }
    @Override public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) { onClose(); return true; }
        if (event.key() == GLFW.GLFW_KEY_PAGE_DOWN || event.key() == GLFW.GLFW_KEY_PAGE_UP) {
            scroll += event.key() == GLFW.GLFW_KEY_PAGE_DOWN ? visibleRows() : -visibleRows(); refreshRows(); return true;
        }
        return super.keyPressed(event);
    }
    @Override public void onClose() { save(); minecraft.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
