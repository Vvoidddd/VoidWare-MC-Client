package dev.voidware.mixin.gameplay;

import dev.voidware.modules.movement.Freecam;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class FreecamActionMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void voidware$noAttack(CallbackInfoReturnable<Boolean> cir) {
        if (Freecam.camera() != null) cir.setReturnValue(false);
    }
    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void voidware$noMining(boolean held, CallbackInfo ci) {
        if (Freecam.camera() != null) ci.cancel();
    }
    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void voidware$noUse(CallbackInfo ci) {
        if (Freecam.camera() != null) ci.cancel();
    }
}
