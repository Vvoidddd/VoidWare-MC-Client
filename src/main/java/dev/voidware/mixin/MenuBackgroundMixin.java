package dev.voidware.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
abstract class MenuBackgroundMixin {
    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void voidware$background(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (Minecraft.getInstance().level == null) {
            g.fillGradient(0, 0, g.guiWidth(), g.guiHeight(), 0xFF0B0912, 0xFF191025);
            ci.cancel();
        }
    }
}
