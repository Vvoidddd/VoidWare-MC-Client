package dev.voidware.mixin.gameplay;

import dev.voidware.modules.combat.AttackCooldown;
import dev.voidware.modules.combat.Criticals;
import dev.voidware.modules.movement.Freecam;
import dev.voidware.world.LocalWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public abstract class AttackMixin {
    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void voidware$guardAttack(Player player, Entity target, CallbackInfo ci) {
        if (!LocalWorld.allowed(Minecraft.getInstance())) return;
        if (Freecam.camera() != null || AttackCooldown.running() && player.getAttackStrengthScale(0) < 1
                || Criticals.running() && !player.isInWater() && !player.onClimbable() && !player.isPassenger()
                && !player.getAbilities().flying && (player.onGround() || player.getDeltaMovement().y >= 0 || player.fallDistance <= 0)) ci.cancel();
    }
}
