package dev.voidware.modules.combat;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.BooleanSetting;
import dev.voidware.setting.ModeSetting;
import dev.voidware.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import java.util.Comparator;
import java.util.List;
import org.jspecify.annotations.NonNull;
import static java.util.Objects.requireNonNull;

public final class TargetAssist extends Module {
    private final Minecraft mc = Minecraft.getInstance();
    private final NumberSetting range = setting(new NumberSetting("range", "Range", 3, 1, 6));
    private final NumberSetting fov = setting(new NumberSetting("fov", "Field of view", 70, 10, 180));
    private final NumberSetting turn = setting(new NumberSetting("turn", "Degrees per tick", 6, 1, 30));
    private final ModeSetting order = setting(new ModeSetting("order", "Selection", "Nearest", requireNonNull(List.of("Nearest", "Lowest health"))));
    private final BooleanSetting hostile = setting(new BooleanSetting("hostile", "Hostile mobs only", true));
    public TargetAssist() { super("target_assist", "Target Assist", "Gently aim at a visible local mob while Attack is held; never selects players.", Category.COMBAT, true); }
    @Override public void tick() {
        if (dev.voidware.modules.movement.Freecam.camera() != null) return;
        if (mc.screen != null || !mc.options.keyAttack.isDown()) return;
        var player = mc.player;
        var level = mc.level;
        if (player == null || level == null) return;
        Comparator<@NonNull LivingEntity> comparator = order.get().equals("Lowest health")
                ? Comparator.<@NonNull LivingEntity>comparingDouble(LivingEntity::getHealth) : Comparator.<@NonNull LivingEntity>comparingDouble(player::distanceToSqr);
        var selected = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range.get()),
                entity -> entity != player && !(entity instanceof Player) && entity.isAlive()
                        && (!hostile.get() || entity instanceof Monster) && player.hasLineOfSight(entity)
                        && player.distanceToSqr(entity) <= range.get() * range.get()
                        && Math.abs(Mth.wrapDegrees(yaw(player, entity) - player.getYRot())) <= fov.get() / 2)
                .stream().min(comparator);
        selected.ifPresent(target -> {
            var delta = target.getEyePosition().subtract(player.getEyePosition());
            float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, Math.sqrt(delta.x * delta.x + delta.z * delta.z)));
            float step = turn.get().floatValue();
            player.setYRot(player.getYRot() + Mth.clamp(Mth.wrapDegrees(yaw(player, target) - player.getYRot()), -step, step));
            player.setXRot(player.getXRot() + Mth.clamp(pitch - player.getXRot(), -step, step));
        });
    }
    private static float yaw(Player player, LivingEntity entity) {
        var delta = entity.position().subtract(player.position());
        return (float) Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90;
    }
}
