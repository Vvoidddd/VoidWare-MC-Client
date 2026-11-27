package dev.voidware.mixin;

import dev.voidware.VoidWareClient;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
abstract class EntityGlowMixin {
    @Inject(method = "isCurrentlyGlowing", at = @At("HEAD"), cancellable = true)
    private void voidware$glow(CallbackInfoReturnable<Boolean> cir) {
        var entity = (Entity) (Object) this;
        if (!entity.level().isClientSide() || !(entity instanceof LivingEntity) || entity == Minecraft.getInstance().player) return;
        var player = Minecraft.getInstance().player;
        if (player == null || player.distanceToSqr(entity) > VoidWareClient.espRangeSquared()) return;
        if (VoidWareClient.active("entity_esp") || (entity instanceof Player && VoidWareClient.active("player_esp"))
                || (entity instanceof Mob && VoidWareClient.active("mob_esp"))) cir.setReturnValue(true);
    }
}
