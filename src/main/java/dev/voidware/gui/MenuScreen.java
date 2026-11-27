package dev.voidware.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Menu density is independent of Minecraft's HUD scale; input uses the same transform. */
abstract class MenuScreen extends Screen {
    private float scale = 1;

    protected MenuScreen(Component title) { super(title); }

    @Override protected final void init() {
        var window = minecraft.getWindow(); // NOPMD CloseResource — Minecraft owns the window.
        double pixels = Math.clamp(window.getHeight() / 480.0, 1, 2);
        scale = (float) (pixels / window.getGuiScale());
        width = (int) (window.getWidth() / pixels);
        height = (int) (window.getHeight() / pixels);
        layoutMenu();
    }

    protected abstract void layoutMenu();
    protected abstract void renderMenu(GuiGraphics graphics, int mouseX, int mouseY, float delta);

    @Override public final void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.pose().pushMatrix();
        g.pose().scale(scale, scale);
        renderMenu(g, (int) (mouseX / scale), (int) (mouseY / scale), delta);
        g.pose().popMatrix();
    }

    protected final void renderWidgets(GuiGraphics g, int x, int y, float delta) { super.render(g, x, y, delta); }
    @Override public void renderBackground(GuiGraphics g, int x, int y, float delta) { }
    private MouseButtonEvent transform(MouseButtonEvent event) {
        return new MouseButtonEvent(event.x() / scale, event.y() / scale, event.buttonInfo());
    }
    @Override public boolean mouseClicked(MouseButtonEvent event, boolean twice) { return super.mouseClicked(transform(event), twice); }
    @Override public boolean mouseReleased(MouseButtonEvent event) { return super.mouseReleased(transform(event)); }
    @Override public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return super.mouseDragged(transform(event), dx / scale, dy / scale);
    }
    @Override public void mouseMoved(double x, double y) { super.mouseMoved(x / scale, y / scale); }
}
