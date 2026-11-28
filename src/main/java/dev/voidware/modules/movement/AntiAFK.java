package dev.voidware.modules.movement;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.modules.player.PhysicalKeys;
import dev.voidware.setting.IntegerSetting;
import net.minecraft.client.Minecraft;

public final class AntiAFK extends Module {
    private final IntegerSetting interval = setting(new IntegerSetting("interval", "Idle seconds before jump", 30, 5, 300));
    private int idle;
    public AntiAFK() { super("anti_afk", "AntiAFK", "Jump periodically while idle on solid ground; never walk toward hazards.", Category.MOVEMENT, true); }
    @Override public void tick() {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || mc.screen != null || Freecam.camera() != null || PhysicalKeys.down(mc.options.keyUp)
                || PhysicalKeys.down(mc.options.keyDown) || PhysicalKeys.down(mc.options.keyLeft) || PhysicalKeys.down(mc.options.keyRight)
                || PhysicalKeys.down(mc.options.keyAttack) || PhysicalKeys.down(mc.options.keyUse)) { idle = 0; return; }
        idle++;
        if (idle >= interval.get() * 20 && player.onGround() && !player.isInWater() && !player.isInLava() && !player.isCrouching()) {
            player.jumpFromGround(); idle = 0;
        }
    }
    @Override protected void onDisable() { idle = 0; }
}
