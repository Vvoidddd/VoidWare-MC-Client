package dev.voidware.modules.player;

import dev.voidware.core.Category;
import dev.voidware.modules.movement.ServerModule;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;

public final class AntiLevitation extends ServerModule {
    public AntiLevitation() { super("anti_levitation", "AntiLevitation", "Remove levitation in private worlds without clearing other potion effects.", Category.PLAYER); }
    @Override protected void update(ServerPlayer player) { player.removeEffect(MobEffects.LEVITATION); }
}
