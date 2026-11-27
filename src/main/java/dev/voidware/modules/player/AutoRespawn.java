package dev.voidware.modules.player;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.IntegerSetting;
import net.minecraft.client.Minecraft;

public final class AutoRespawn extends Module {
    private final IntegerSetting delay = setting(new IntegerSetting("delay", "Delay in ticks", 20, 1, 200));
    private int ticks;
    public AutoRespawn() { super("auto_respawn", "AutoRespawn", "Respawn after death in non-hardcore local worlds.", Category.PLAYER, true); }
    @Override public void tick() {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        var level = mc.level;
        if (player == null || level == null || !player.isDeadOrDying() || level.getLevelData().isHardcore()) { ticks = 0; return; }
        ticks++;
        if (ticks >= delay.get()) { player.respawn(); ticks = 0; }
    }
    @Override protected void onDisable() { ticks = 0; }
}
