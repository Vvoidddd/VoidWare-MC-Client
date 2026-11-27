package dev.voidware.mixin;

import dev.voidware.gui.VoidTitleScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.jspecify.annotations.Nullable;

@Mixin(Minecraft.class)
abstract class TitleScreenMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private @Nullable Screen voidware$home(@Nullable Screen screen) {
        return screen != null && screen.getClass() == TitleScreen.class ? new VoidTitleScreen() : screen;
    }
}
