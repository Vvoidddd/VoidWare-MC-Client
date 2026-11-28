package dev.voidware.modules.player;

import dev.voidware.core.Category;
import dev.voidware.modules.movement.ServerModule;
import net.minecraft.server.level.ServerPlayer;

public final class AntiHunger extends ServerModule {
    public AntiHunger() { super("anti_hunger", "AntiHunger", "Clear exhaustion in private worlds; does not refill hunger or alter health.", Category.PLAYER); }
    @Override protected void update(ServerPlayer player) { ((dev.voidware.mixin.gameplay.FoodDataAccessor) player.getFoodData()).voidware$exhaustion(0); }
}
