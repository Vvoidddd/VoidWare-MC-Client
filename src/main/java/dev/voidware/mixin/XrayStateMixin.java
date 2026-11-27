package dev.voidware.mixin;

import dev.voidware.VoidWareClient;
import dev.voidware.modules.render.Xray;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
abstract class XrayStateMixin {
    @Inject(method = "getRenderShape", at = @At("HEAD"), cancellable = true)
    private void voidware$hide(CallbackInfoReturnable<RenderShape> cir) {
        if (VoidWareClient.active("xray") && !Xray.visible((BlockState) (Object) this)) cir.setReturnValue(RenderShape.INVISIBLE);
    }
}
