package dev.voidware.mixin;

import dev.voidware.VoidWareClient;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LightTexture.class)
abstract class FullbrightMixin {
    @Redirect(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/dimension/DimensionType;ambientLight()F"))
    private float voidware$ambient(DimensionType dimension) {
        return VoidWareClient.active("fullbright") ? 1.0F : dimension.ambientLight();
    }
}
