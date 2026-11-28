package dev.voidware.modules.player;

import dev.voidware.VoidWareClient;
import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.IntegerSetting;
import net.minecraft.client.Minecraft;

public final class AutoDisconnect extends Module {
    private final IntegerSetting health = setting(new IntegerSetting("health", "Health threshold (2 = one heart)", 6, 1, 19));

    public AutoDisconnect() {
        super("auto_disconnect", "AutoDisconnect", "Save and leave a local world at low health. Includes absorption; disables itself before leaving.", Category.PLAYER, true);
    }

    @Override public void tick() {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || mc.isPaused() || player.isCreative() || player.isSpectator() || player.isDeadOrDying()
                || player.getHealth() + player.getAbsorptionAmount() > health.get()) return;
        setEnabled(false);
        VoidWareClient.save();
        mc.disconnectFromWorld(net.minecraft.network.chat.Component.literal("VoidWare: low health"));
    }
}
