package dev.voidware.mixin.gameplay;

import dev.voidware.modules.movement.Freecam;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class FreecamTurnMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void voidware$turnCamera(double yaw, double pitch, CallbackInfo ci) {
        if (Freecam.camera() != null && (Object) this == Minecraft.getInstance().player) {
            Freecam.camera().turn(yaw, pitch);
            ci.cancel();
        }
    }
}
