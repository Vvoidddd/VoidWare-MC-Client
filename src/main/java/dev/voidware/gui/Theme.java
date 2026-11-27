package dev.voidware.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Shared palette and keyboard-accessible controls, without vanilla button sprites. */
public final class Theme {
    public static final int BACKGROUND = 0xF512101B;
    public static final int PANEL = 0xFF201B2C;
    public static final int TEXT = 0xFFF1EDF8;
    public static final int MUTED = 0xFFAEA3C0;
    public static final int ACCENT = 0xFFAD88EB;

    private Theme() { }

    public static void panel(GuiGraphics g, int x, int y, int w, int h, int color) {
        if (w < 4 || h < 4) return;
        int radius = Math.min(7, Math.min(w, h) / 2);
        g.fill(x, y + radius, x + w, y + h - radius, color);
        for (int row = 0; row < radius; row++) {
            int inset = radius - (int) Math.sqrt(radius * radius - (radius - row - 0.5) * (radius - row - 0.5));
            g.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
            g.fill(x + inset, y + h - row - 1, x + w - inset, y + h - row, color);
        }
    }

    public static final class MenuButton extends AbstractWidget {
        private final String subtitle;
        private final Runnable action;
        private float hover;
        private long previousFrame = System.nanoTime();

        public MenuButton(int x, int y, int width, int height, String title, String subtitle, Runnable action) {
            super(x, y, width, height, Component.literal(title));
            this.subtitle = subtitle;
            this.action = action;
        }

        @Override protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            long now = System.nanoTime();
            hover += ((isHoveredOrFocused() && active ? 1 : 0) - hover) * Math.min(1, (now - previousFrame) / 100_000_000F);
            previousFrame = now;
            int shade = 27 + (int) (hover * 16);
            panel(g, getX(), getY(), width, height, 0xFF000000 | (shade + 6) << 16 | shade << 8 | shade + 17);
            if (isFocused()) g.renderOutline(getX(), getY(), width, height, ACCENT);
            var font = Minecraft.getInstance().font;
            int x = getX() + 14 + (int) (hover * 3);
            int y = getY() + (subtitle.isEmpty() ? (height - 8) / 2 : 9);
            g.drawString(font, getMessage(), x, y, active ? TEXT : MUTED, false);
            if (!subtitle.isEmpty()) g.drawString(font, subtitle, x, y + 14, MUTED, false);
            g.drawString(font, ">", getX() + width - 20, getY() + (height - 8) / 2, ACCENT, false);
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

    public static final class Button extends AbstractWidget {
        private final Runnable action;
        private boolean selected;
        private long lastFrame = System.nanoTime();
        private float hover;

        public Button(int x, int y, int width, int height, String text, Runnable action) {
            super(x, y, width, height, Component.literal(text));
            this.action = action;
        }

        public Button selected(boolean value) { selected = value; return this; }

        @Override protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            long now = System.nanoTime();
            float step = Math.min(1, (now - lastFrame) / 100_000_000f);
            lastFrame = now;
            hover += ((isHoveredOrFocused() ? 1 : 0) - hover) * step;
            int shade = 32 + (int) (hover * 16);
            panel(g, getX(), getY(), width, height, selected ? 0xFF63428B : 0xFF000000 | shade << 16 | (shade - 5) << 8 | shade + 14);
            if (isFocused()) g.renderOutline(getX(), getY(), width, height, ACCENT);
            var font = Minecraft.getInstance().font;
            g.drawCenteredString(font, font.plainSubstrByWidth(getMessage().getString(), width - 10),
                    getX() + width / 2, getY() + (height - 8) / 2, active ? TEXT : MUTED);
        }

        @Override public void onClick(MouseButtonEvent event, boolean doubleClick) { action.run(); }

        @Override public boolean keyPressed(KeyEvent event) {
            if (active && isFocused() && (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_SPACE)) {
                playDownSound(Minecraft.getInstance().getSoundManager());
                action.run();
                return true;
            }
            return false;
        }

        @Override protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
