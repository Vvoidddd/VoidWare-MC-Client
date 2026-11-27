package dev.voidware.mixin;

import dev.voidware.VoidWareClient;
import dev.voidware.modules.render.Zoom;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
abstract class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void voidware$zoom(CallbackInfoReturnable<Float> result) {
        var module = VoidWareClient.modules().get("zoom");
        if (module instanceof Zoom zoom && zoom.active()) result.setReturnValue(result.getReturnValueF() / zoom.magnification.get().floatValue());
    }
}
