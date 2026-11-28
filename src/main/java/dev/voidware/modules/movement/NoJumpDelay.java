package dev.voidware.modules.movement;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.mixin.gameplay.JumpDelayAccessor;
import net.minecraft.client.Minecraft;

public final class NoJumpDelay extends Module {
    public NoJumpDelay() { super("no_jump_delay", "NoJumpDelay", "Remove the normal jump cooldown while active in a private world.", Category.MOVEMENT, true); }
    @Override public void tick() {
        var player = Minecraft.getInstance().player;
        if (player != null && Freecam.camera() == null) ((JumpDelayAccessor) player).voidware$jumpDelay(0);
    }
}
