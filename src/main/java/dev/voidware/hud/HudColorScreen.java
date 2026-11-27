package dev.voidware.hud;

import java.util.Objects;

import dev.voidware.gui.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class HudColorScreen extends Screen {
    private final Screen parent;
    private final HudManager hud;
    private final HudLayout.Widget widget;
    private String error = "Enter a color as #AARRGGBB";

    HudColorScreen(Screen parent, HudManager hud, HudLayout.Widget widget) {
        super(Component.literal("HUD color"));
        this.parent = parent; this.hud = hud; this.widget = widget;
    }

    @Override protected void init() {
        int x = width / 2 - 100;
        EditBox value = addRenderableWidget(new EditBox(font, x, height / 2 - 20, 200, 22, Component.literal("ARGB color")));
        value.setMaxLength(9);
        value.setValue(Objects.requireNonNull(String.format("#%08X", widget.color)));
        addRenderableWidget(new Theme.Button(x, height / 2 + 12, 96, 24, "Apply", () -> {
            if (!value.getValue().matches("#[0-9a-fA-F]{8}")) { error = "Use exactly #AARRGGBB, e.g. #FFAD88EB"; return; }
            widget.color = (int) Long.parseLong(value.getValue().substring(1), 16);
            hud.save(); onClose();
        }));
        addRenderableWidget(new Theme.Button(x + 104, height / 2 + 12, 96, 24, "Cancel", this::onClose));
        setInitialFocus(value);
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, Theme.BACKGROUND);
        g.drawCenteredString(font, error, width / 2, height / 2 - 42, Theme.TEXT);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override public void onClose() { minecraft.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
