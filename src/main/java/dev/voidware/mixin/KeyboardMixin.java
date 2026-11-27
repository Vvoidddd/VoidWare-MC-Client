package dev.voidware.mixin;

import dev.voidware.VoidWareClient;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
abstract class KeyboardMixin {
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void voidware$key(long window, int action, KeyEvent event, CallbackInfo ci) {
        var mc = Minecraft.getInstance();
        if (window != mc.getWindow().handle()) return;
        if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT && action == GLFW.GLFW_PRESS) {
            var screen = mc.screen;
            if (screen == null || screen instanceof dev.voidware.gui.VoidTitleScreen) {
                mc.setScreen(VoidWareClient.configurationScreen(screen));
                ci.cancel(); return;
            }
            String screenPackage = screen.getClass().getPackageName();
            if (screenPackage.equals("dev.voidware.gui") || screenPackage.equals("dev.voidware.hud")) {
                VoidWareClient.save();
                mc.setScreen(mc.level == null ? new dev.voidware.gui.VoidTitleScreen() : null);
                ci.cancel(); return;
            }
        }
        if (action != GLFW.GLFW_REPEAT) VoidWareClient.modules().handleKey(event.key(), action == GLFW.GLFW_PRESS, mc.screen != null);
    }
}
