package dev.voidware.mixin;

import dev.voidware.gui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Preserve vanilla actions, focus and narration while replacing text-button styling. */
@Mixin(AbstractButton.class)
abstract class MenuThemeMixin {
    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true)
    private void voidware$button(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!((Object) this instanceof Button button)) return; // Preserve icon-only controls.
        Theme.panel(g, button.getX(), button.getY(), button.getWidth(), button.getHeight(),
                button.isHoveredOrFocused() && button.active ? 0xFF463259 : Theme.PANEL);
        if (button.isFocused()) g.renderOutline(button.getX(), button.getY(), button.getWidth(), button.getHeight(), Theme.ACCENT);
        var font = Minecraft.getInstance().font;
        g.drawCenteredString(font, font.plainSubstrByWidth(button.getMessage().getString(), button.getWidth() - 8),
                button.getX() + button.getWidth() / 2, button.getY() + (button.getHeight() - 8) / 2,
                button.active ? Theme.TEXT : Theme.MUTED);
        ci.cancel();
    }
}
