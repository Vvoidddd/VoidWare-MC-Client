package dev.voidware.hud;

import dev.voidware.gui.Theme;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.NonNull;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

final class HudEditorScreen extends Screen {
    private final HudManager hud;
    private final List<@NonNull String> names;
    private int selected;
    private boolean dragging;
    private double dragX;
    private double dragY;

    HudEditorScreen(HudManager hud) {
        super(Component.literal("VoidWare HUD editor"));
        this.hud = hud;
        names = new ArrayList<>(hud.layout().widgets().keySet());
    }

    private HudLayout.Widget widget() { return Objects.requireNonNull(hud.layout().widgets().get(names.get(selected))); }

    @Override protected void init() {
        int gap = 4;
        int w = Math.max(36, (width - 24 - gap * 3) / 4);
        int y = height - 64;
        addRenderableWidget(new Theme.Button(12, y, w, 22, Objects.requireNonNull(names.get(selected)), () -> {
            selected = (selected + 1) % names.size(); rebuildWidgets();
        }));
        addRenderableWidget(new Theme.Button(12 + (w + gap), y, w, 22, widget().visible ? "Visible" : "Hidden", () -> {
            widget().visible = !widget().visible; changed();
        }));
        addRenderableWidget(new Theme.Button(12 + (w + gap) * 2, y, w, 22, "Scale " + Math.round(widget().scale * 100) + "%", () -> {
            widget().scale = widget().scale >= 2 ? .5f : widget().scale + .25f; changed();
        }));
        addRenderableWidget(new Theme.Button(12 + (w + gap) * 3, y, w, 22, "Opacity " + widget().opacity, () -> {
            widget().opacity = widget().opacity >= 255 ? 0 : Math.min(255, widget().opacity + 32); changed();
        }));
        addRenderableWidget(new Theme.Button(12, y + 27, w, 22, "Color", () ->
                minecraft.setScreen(new HudColorScreen(this, hud, widget()))));
        addRenderableWidget(new Theme.Button(12 + (w + gap), y + 27, w, 22, Objects.requireNonNull(widget().alignment.name()), () -> {
            widget().alignment = HudLayout.Alignment.values()[(widget().alignment.ordinal() + 1) % 3]; changed();
        }));
        addRenderableWidget(new Theme.Button(12 + (w + gap) * 2, y + 27, w, 22, hud.layout().enabled() ? "HUD: on" : "HUD: off", () -> {
            hud.layout().setEnabled(!hud.layout().enabled()); changed();
        }));
        addRenderableWidget(new Theme.Button(12 + (w + gap) * 3, y + 27, w, 22, "Save & close", this::onClose));
    }

    private void changed() { hud.save(); rebuildWidgets(); }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x55090710);
        hud.draw(g, names.get(selected));
        var bounds = hud.bounds(Objects.requireNonNull(names.get(selected)), width, height);
        g.renderOutline(bounds.x() - 2, bounds.y() - 2, bounds.width() + 4, bounds.height() + 4, 0xFFFFFFFF);
        Theme.panel(g, 6, height - 87, width - 12, 81, Theme.BACKGROUND);
        String hint = hud.error().isEmpty() ? "Drag widgets • Arrow keys move selected • Tab selects controls" : hud.error();
        g.drawString(font, font.plainSubstrByWidth(hint, width - 24), 12, height - 81, Theme.MUTED, false);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT || event.y() >= height - 87) return false;
        for (int i = names.size() - 1; i >= 0; i--) {
            if (i != selected && !Objects.requireNonNull(hud.layout().widgets().get(names.get(i))).visible) continue;
            var bounds = hud.bounds(Objects.requireNonNull(names.get(i)), width, height);
            if (bounds.contains(event.x(), event.y())) {
                selected = i; dragging = true; dragX = event.x() - bounds.x(); dragY = event.y() - bounds.y();
                rebuildWidgets(); return true;
            }
        }
        return false;
    }

    @Override public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (!dragging) return super.mouseDragged(event, dx, dy);
        var bounds = hud.bounds(Objects.requireNonNull(names.get(selected)), width, height);
        widget().position((event.x() - dragX) / Math.max(1, width - bounds.width()),
                (event.y() - dragY) / Math.max(1, height - bounds.height()));
        return true;
    }

    @Override public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging) { dragging = false; hud.save(); return true; }
        return super.mouseReleased(event);
    }

    @Override public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) { onClose(); return true; }
        double dx = event.key() == GLFW.GLFW_KEY_RIGHT ? 1 : event.key() == GLFW.GLFW_KEY_LEFT ? -1 : 0;
        double dy = event.key() == GLFW.GLFW_KEY_DOWN ? 1 : event.key() == GLFW.GLFW_KEY_UP ? -1 : 0;
        if (dx != 0 || dy != 0) {
            widget().position(widget().x + dx / Math.max(1, width), widget().y + dy / Math.max(1, height));
            hud.save(); return true;
        }
        return super.keyPressed(event);
    }

    @Override public void onClose() { hud.save(); super.onClose(); }
    @Override public boolean isPauseScreen() { return false; }
}
