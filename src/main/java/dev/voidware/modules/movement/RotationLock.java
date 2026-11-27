package dev.voidware.modules.movement;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import net.minecraft.client.Minecraft;

public final class RotationLock extends Module {
    private float yaw, pitch;
    public RotationLock() { super("rotation_lock", "RotationLock", "Keep the view at the direction captured when enabled.", Category.MOVEMENT, false); }
    @Override protected void onEnable() {
        var player = Minecraft.getInstance().player;
        if (player != null) { yaw = player.getYRot(); pitch = player.getXRot(); }
    }
    @Override public void tick() {
        var player = Minecraft.getInstance().player;
        if (player != null && Freecam.camera() == null) { player.setYRot(yaw); player.setXRot(pitch); }
    }
}
