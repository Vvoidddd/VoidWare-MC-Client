package dev.voidware.modules.movement;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class Freecam extends Module {
    private static RemotePlayer camera;
    private final Minecraft mc = Minecraft.getInstance();
    private final NumberSetting speed = setting(new NumberSetting("speed", "Blocks per tick", 0.5, 0.1, 3));
    private Entity originalCamera;
    public Freecam() { super("freecam", "Freecam", "Move a detached local camera with movement keys. Your body remains vulnerable; interactions are disabled.", Category.MOVEMENT, true); }
    public static RemotePlayer camera() { return camera; }
    @Override protected void onEnable() {
        if (mc.player.isPassenger()) throw new IllegalStateException("Dismount before enabling Freecam");
        originalCamera = mc.getCameraEntity();
        camera = new RemotePlayer(mc.level, mc.player.getGameProfile());
        camera.setPos(mc.player.position());
        camera.setYRot(mc.player.getYRot());
        camera.setXRot(mc.player.getXRot());
        camera.setOldPosAndRot();
        camera.noPhysics = true;
        mc.setCameraEntity(camera);
    }
    @Override public void tick() {
        if (camera == null || mc.screen != null) return;
        camera.setOldPosAndRot();
        double forward = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
        double side = (mc.options.keyLeft.isDown() ? 1 : 0) - (mc.options.keyRight.isDown() ? 1 : 0);
        double vertical = (mc.options.keyJump.isDown() ? 1 : 0) - (mc.options.keyShift.isDown() ? 1 : 0);
        double yaw = Math.toRadians(camera.getYRot());
        var motion = new Vec3(-Math.sin(yaw) * forward + Math.cos(yaw) * side, vertical,
                Math.cos(yaw) * forward + Math.sin(yaw) * side);
        if (motion.lengthSqr() > 1) motion = motion.normalize();
        camera.setPos(camera.position().add(motion.scale(speed.get() * (mc.options.keySprint.isDown() ? 2 : 1))));
    }
    @Override protected void onDisable() {
        if (mc.getCameraEntity() == camera) mc.setCameraEntity(originalCamera != null && originalCamera.level() == mc.level ? originalCamera : mc.player);
        camera = null;
        originalCamera = null;
    }
}
