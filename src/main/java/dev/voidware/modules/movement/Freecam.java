package dev.voidware.modules.movement;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class Freecam extends Module {
    private static @Nullable RemotePlayer camera;
    private final Minecraft mc = Minecraft.getInstance();
    private final NumberSetting speed = setting(new NumberSetting("speed", "Blocks per tick", 0.5, 0.1, 3));
    private @Nullable Entity originalCamera;
    public Freecam() { super("freecam", "Freecam", "Move a detached local camera with movement keys. Your body remains vulnerable; interactions are disabled.", Category.MOVEMENT, true); }
    public static @Nullable RemotePlayer camera() { return camera; }
    @Override protected void onEnable() {
        var player = mc.player;
        var level = mc.level;
        if (player == null || level == null) throw new IllegalStateException("Freecam requires a loaded world");
        if (player.isPassenger()) throw new IllegalStateException("Dismount before enabling Freecam");
        originalCamera = mc.getCameraEntity();
        var detachedCamera = new RemotePlayer(level, player.getGameProfile());
        detachedCamera.setPos(player.position());
        detachedCamera.setYRot(player.getYRot());
        detachedCamera.setXRot(player.getXRot());
        detachedCamera.setOldPosAndRot();
        detachedCamera.noPhysics = true;
        camera = detachedCamera;
        mc.setCameraEntity(detachedCamera);
    }
    @Override public void tick() {
        var detachedCamera = camera;
        if (detachedCamera == null || mc.screen != null) return;
        detachedCamera.setOldPosAndRot();
        double forward = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
        double side = (mc.options.keyLeft.isDown() ? 1 : 0) - (mc.options.keyRight.isDown() ? 1 : 0);
        double vertical = (mc.options.keyJump.isDown() ? 1 : 0) - (mc.options.keyShift.isDown() ? 1 : 0);
        double yaw = Math.toRadians(detachedCamera.getYRot());
        var motion = new Vec3(-Math.sin(yaw) * forward + Math.cos(yaw) * side, vertical,
                Math.cos(yaw) * forward + Math.sin(yaw) * side);
        if (motion.lengthSqr() > 1) motion = motion.normalize();
        detachedCamera.setPos(detachedCamera.position().add(motion.scale(speed.get() * (mc.options.keySprint.isDown() ? 2 : 1))));
    }
    @Override protected void onDisable() {
        var previousCamera = originalCamera;
        if (mc.getCameraEntity() == camera) mc.setCameraEntity(previousCamera != null && previousCamera.level() == mc.level ? previousCamera : mc.player);
        camera = null;
        originalCamera = null;
    }
}
