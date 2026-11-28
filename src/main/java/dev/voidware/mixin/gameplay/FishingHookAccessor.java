package dev.voidware.mixin.gameplay;

import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FishingHook.class)
public interface FishingHookAccessor {
    @Accessor("biting") boolean voidware$biting();
    @Accessor("biting") void voidware$biting(boolean value);
}
