package dev.voidware.mixin;

import dev.voidware.VoidWareClient;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonInfo;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
abstract class MouseMixin {
    @Inject(method = "onButton", at = @At("HEAD"))
    private void voidware$click(long window, MouseButtonInfo button, int action, CallbackInfo ci) {
        if (window == Minecraft.getInstance().getWindow().handle() && button.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT
                && action == GLFW.GLFW_PRESS && Minecraft.getInstance().screen == null) VoidWareClient.click();
    }
}
