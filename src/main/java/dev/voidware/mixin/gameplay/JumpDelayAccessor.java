package dev.voidware.mixin.gameplay;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface JumpDelayAccessor {
    @Accessor("noJumpDelay") void voidware$jumpDelay(int delay);
    @Accessor("noJumpDelay") int voidware$jumpDelay();
}
