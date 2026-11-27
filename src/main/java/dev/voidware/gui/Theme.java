package dev.voidware.gui;

import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** Original vector identity and accessible controls. Bundled Lato is SIL OFL licensed. */
public final class Theme {
    public static final int BACKGROUND = 0xFF111217;
    public static final int PANEL = 0xFF1B1C24;
    public static final int BORDER = 0xFF30313D;
    public static final int TEXT = 0xFFF1F0F7;
    public static final int MUTED = 0xFF9496A8;
    public static final int ACCENT = 0xFFB49BFA;
    public static final int GREEN = 0xFF8FD6B5;
    private static final Style UI_STYLE = Style.EMPTY.withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("voidware", "ui")));

    private Theme() { }
    public static Component text(String value) { return Component.literal(value).withStyle(UI_STYLE); }
    public static int textWidth(String value) { return Minecraft.getInstance().font.width(text(value)); }
    public static void text(GuiGraphics g, String value, int x, int y, int color) {
        g.drawString(Minecraft.getInstance().font, text(value), x, y, color, false);
    }
    public static void text(GuiGraphics g, String value, int x, int y, int color, int maxWidth) {
        var font = Minecraft.getInstance().font;
        if (font.width(text(value)) > maxWidth) {
            int available = maxWidth - textWidth("…");
            value = available < 0 ? "" : font.substrByWidth(text(value), available).getString() + "…";
        }
        g.drawString(font, text(value), x, y, color, false);
    }
    public static void heading(GuiGraphics g, String value, int x, int y, float scale, int color) {
        g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().scale(scale, scale);
        g.drawString(Minecraft.getInstance().font, text(value).copy().withStyle(style -> style.withBold(true)), 0, 0, color, false);
        g.pose().popMatrix();
    }
    public static void panel(GuiGraphics g, int x, int y, int w, int h, int color) {
        if (w < 4 || h < 4) return;
        int radius = Math.min(7, Math.min(w, h) / 2);
        g.fill(x, y + radius, x + w, y + h - radius, color);
        for (int row = 0; row < radius; row++) {
            int inset = radius - (int) Math.sqrt(radius * radius - (radius - row - .5) * (radius - row - .5));
            g.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
            g.fill(x + inset, y + h - row - 1, x + w - inset, y + h - row, color);
        }
    }
    public static void surface(GuiGraphics g, int x, int y, int w, int h, int fill, int border) {
        panel(g, x, y, w, h, border); panel(g, x + 1, y + 1, w - 2, h - 2, fill);
    }
    public static void line(GuiGraphics g, float x1, float y1, float x2, float y2, int thickness, int color) {
        float dx = x2 - x1, dy = y2 - y1;
        g.pose().pushMatrix(); g.pose().translate(x1, y1); g.pose().rotate((float) Math.atan2(dy, dx));
        g.fill(0, -thickness / 2, (int) Math.ceil(Math.hypot(dx, dy)), Math.max(1, thickness / 2), color);
        g.pose().popMatrix();
    }
    public static void mark(GuiGraphics g, int x, int y, int size, int color) {
        int stroke = Math.max(2, size / 7);
        line(g, x + size * .1f, y + size * .12f, x + size * .5f, y + size * .86f, stroke, color);
        line(g, x + size * .5f, y + size * .86f, x + size * .9f, y + size * .12f, stroke, color);
        line(g, x + size * .6f, y + size * .12f, x + size * .43f, y + size * .44f, stroke, color);
    }
    public static void icon(GuiGraphics g, int x, int y, int kind, int color) {
        switch (kind) {
            case 0 -> { line(g, x + 1, y + 1, x + 9, y + 9, 2, color); line(g, x + 9, y + 1, x + 1, y + 9, 2, color); }
            case 1 -> { line(g, x, y + 8, x + 5, y + 2, 2, color); line(g, x + 5, y + 2, x + 10, y + 8, 2, color); }
            case 2 -> { panel(g, x + 3, y, 5, 5, color); g.fill(x + 1, y + 7, x + 10, y + 10, color); }
            case 3 -> { g.renderOutline(x, y, 11, 11, color); g.hLine(x + 1, x + 9, y + 5, color); g.vLine(x + 5, y, y + 10, color); }
            case 4 -> { line(g, x, y + 5, x + 5, y + 1, 1, color); line(g, x + 5, y + 1, x + 10, y + 5, 1, color); line(g, x, y + 5, x + 5, y + 9, 1, color); line(g, x + 5, y + 9, x + 10, y + 5, 1, color); g.fill(x + 4, y + 4, x + 7, y + 7, color); }
            default -> { g.fill(x, y, x + 4, y + 4, color); g.fill(x + 7, y, x + 11, y + 4, color); g.fill(x, y + 7, x + 4, y + 11, color); g.fill(x + 7, y + 7, x + 11, y + 11, color); }
        }
    }

    public static class Button extends AbstractWidget {
        private final Runnable action;
        protected boolean selected;
        protected float hover;
        private long lastFrame = System.nanoTime();
        public Button(int x, int y, int width, int height, String text, Runnable action) {
            super(x, y, width, height, Component.literal(text)); this.action = action;
        }
        public Button selected(boolean value) { selected = value; return this; }
        protected void animate() {
            long now = System.nanoTime();
            hover += ((isHoveredOrFocused() && active ? 1 : 0) - hover) * Math.min(1, (now - lastFrame) / 110_000_000f);
            lastFrame = now;
        }
        @Override protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            animate();
            int shade = 29 + (int) (hover * 9);
            surface(g, getX(), getY(), width, height, selected ? 0xFF423454 : 0xFF000000 | shade << 16 | shade << 8 | shade + 7,
                    isFocused() ? ACCENT : selected ? 0xFF6C558C : BORDER);
            var font = Minecraft.getInstance().font;
            Component label = text(font.substrByWidth(text(getMessage().getString()), width - 10).getString());
            g.drawString(font, label, getX() + (width - font.width(label)) / 2, getY() + (height - 9) / 2, active ? TEXT : MUTED, false);
        }
        @Override public void onClick(MouseButtonEvent event, boolean doubleClick) { action.run(); }
        @Override public boolean keyPressed(KeyEvent event) {
            if (active && isFocused() && (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_SPACE)) {
                playDownSound(Minecraft.getInstance().getSoundManager()); action.run(); return true;
            }
            return false;
        }
        @Override protected void updateWidgetNarration(NarrationElementOutput output) { defaultButtonNarrationText(output); }
    }
    public static final class MenuButton extends Button {
        private final String subtitle;
        public MenuButton(int x, int y, int width, int height, String title, String subtitle, Runnable action) {
            super(x, y, width, height, title, action); this.subtitle = subtitle;
        }
        @Override protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            animate();
            surface(g, getX(), getY(), width, height, selected ? 0xFF7555AE : hover > .1 ? 0xFF292936 : PANEL,
                    isFocused() ? TEXT : selected ? 0xFFAE8CED : BORDER);
            int y = getY() + (subtitle.isEmpty() ? (height - 9) / 2 : 8);
            text(g, getMessage().getString(), getX() + 16 + (int) (hover * 2), y, TEXT, width - 48);
            if (!subtitle.isEmpty()) text(g, subtitle, getX() + 16, y + 14, selected ? 0xFFE0D4F5 : MUTED, width - 48);
            int cx = getX() + width - 21, cy = getY() + height / 2;
            line(g, cx - 3, cy - 3, cx, cy, 1, selected ? TEXT : ACCENT);
            line(g, cx, cy, cx - 3, cy + 3, 1, selected ? TEXT : ACCENT);
        }
    }
    public static final class NavigationButton extends Button {
        private final int icon;
        private final String count;
        public NavigationButton(int x, int y, int width, int height, String label, int icon, String count, boolean selected, Runnable action) {
            super(x, y, width, height, label, action); this.icon = icon; this.count = count; this.selected = selected;
        }
        @Override protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            animate();
            if (selected || hover > .1) panel(g, getX(), getY(), width, height, selected ? 0xFF30283F : PANEL);
            if (selected) g.fill(getX(), getY() + 7, getX() + 2, getY() + height - 7, ACCENT);
            if (isFocused()) g.renderOutline(getX(), getY(), width, height, ACCENT);
            icon(g, getX() + 11, getY() + (height - 11) / 2, icon, selected ? ACCENT : MUTED);
            text(g, getMessage().getString(), getX() + 31, getY() + (height - 9) / 2, selected ? TEXT : MUTED, width - 49);
            text(g, count, getX() + width - textWidth(count) - 10, getY() + (height - 9) / 2, MUTED);
        }
    }
    public static final class Toggle extends Button {
        private final BooleanSupplier state;
        private float position;
        private final String label;
        public Toggle(int x, int y, String label, BooleanSupplier state, Runnable action) {
            super(x, y, 30, 18, label, action); this.state = state; this.label = label; position = state.getAsBoolean() ? 1 : 0;
        }
        @Override protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            animate();
            boolean enabled = state.getAsBoolean();
            position += ((enabled ? 1 : 0) - position) * .3f;
            setMessage(Component.literal(label + (enabled ? " enabled" : " disabled")));
            surface(g, getX(), getY() + 1, width, 16, enabled ? 0xFF8260BC : 0xFF31323D, isFocused() ? TEXT : enabled ? ACCENT : BORDER);
            panel(g, getX() + 3 + (int) (position * 13), getY() + 4, 10, 10, enabled ? 0xFFF8F3FF : 0xFF989AA9);
        }
    }
}
