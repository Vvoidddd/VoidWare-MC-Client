package dev.voidware.modules.movement;

import dev.voidware.core.Category;
import dev.voidware.setting.NumberSetting;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

public final class Fly extends ServerModule {
    private final NumberSetting speed = setting(new NumberSetting("speed", "Flight speed", 0.05, 0.01, 0.3));
    private @Nullable ServerPlayer savedPlayer;
    private boolean mayfly;
    private boolean flying;
    private float originalSpeed;
    public Fly() { super("fly", "Fly", "Grant local flight; double-tap Jump to fly. Restores abilities on disable.", Category.MOVEMENT); }
    @Override protected void update(ServerPlayer player) {
        var abilities = player.getAbilities();
        if (savedPlayer == null) {
            mayfly = abilities.mayfly;
            flying = abilities.flying;
            originalSpeed = abilities.getFlyingSpeed();
        }
        savedPlayer = player;
        float wanted = speed.get().floatValue();
        if (!abilities.mayfly || abilities.getFlyingSpeed() != wanted) {
            abilities.mayfly = true;
            abilities.setFlyingSpeed(wanted);
            player.onUpdateAbilities();
        }
    }
    @Override protected void restore(ServerPlayer player) {
        if (savedPlayer == player) {
            var abilities = player.getAbilities();
            abilities.mayfly = mayfly || player.isCreative() || player.isSpectator();
            abilities.flying = abilities.mayfly && (flying || player.isSpectator());
            abilities.setFlyingSpeed(originalSpeed);
            player.onUpdateAbilities();
        }
        savedPlayer = null;
    }
    /** Runs before the integrated server saves players during shutdown. */
    public void restoreBeforeStop(net.minecraft.server.MinecraftServer server) {
        var player = savedPlayer;
        if (player != null && player.level().getServer() == server) restore(player);
    }
}
