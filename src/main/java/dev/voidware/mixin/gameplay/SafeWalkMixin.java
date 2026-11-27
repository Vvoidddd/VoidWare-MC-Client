package dev.voidware.mixin.gameplay;

import dev.voidware.modules.movement.SafeWalk;
import dev.voidware.world.LocalWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class SafeWalkMixin {
    @Inject(method = "maybeBackOffFromEdge", at = @At("RETURN"), cancellable = true)
    private void voidware$clipEdge(Vec3 movement, MoverType type, CallbackInfoReturnable<Vec3> cir) {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        var level = mc.level;
        if (player == null || level == null || (Object) this != player || !SafeWalk.running() || !LocalWorld.allowed(mc) || !player.onGround()
                || type != MoverType.SELF) return;
        var result = cir.getReturnValue();
        double x = result.x;
        double z = result.z;
        while (x != 0 && level.noCollision(player, player.getBoundingBox().move(x, -0.6, 0))) x = trim(x);
        while (z != 0 && level.noCollision(player, player.getBoundingBox().move(0, -0.6, z))) z = trim(z);
        while (x != 0 && z != 0 && level.noCollision(player, player.getBoundingBox().move(x, -0.6, z))) {
            x = trim(x);
            z = trim(z);
        }
        cir.setReturnValue(new Vec3(x, result.y, z));
    }
    private static double trim(double value) { return Math.abs(value) < 0.05 ? 0 : value - Math.copySign(0.05, value); }
}
