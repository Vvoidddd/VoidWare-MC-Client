package dev.voidware.modules.movement;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.modules.player.PhysicalKeys;
import net.minecraft.client.Minecraft;

public final class AutoWalk extends Module {
    public AutoWalk() { super("auto_walk", "AutoWalk", "Hold forward automatically; pause while a screen is open.", Category.MOVEMENT, true); }
    @Override public void tick() {
        var mc = Minecraft.getInstance();
        mc.options.keyUp.setDown(mc.player != null && mc.screen == null && mc.isWindowActive() && Freecam.camera() == null);
    }
    @Override protected void onDisable() {
        var key = Minecraft.getInstance().options.keyUp;
        key.setDown(PhysicalKeys.down(key));
    }
}
