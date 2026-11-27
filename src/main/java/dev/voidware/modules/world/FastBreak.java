package dev.voidware.modules.world;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.NumberSetting;
import dev.voidware.world.LocalWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;
import net.minecraft.server.MinecraftServer;

public final class FastBreak extends Module {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("voidware", "fast_break");
    private final NumberSetting multiplier = setting(new NumberSetting("multiplier", "Mining multiplier", 3, 1, 20));
    private volatile @Nullable ServerPlayer modified;
    private @Nullable MinecraftServer owner;
    public FastBreak() { super("fast_break", "FastBreak", "Increase local mining speed using a reversible attribute modifier.", Category.WORLD, true); }
    @Override protected void onEnable() { owner = Minecraft.getInstance().getSingleplayerServer(); }
    @Override public void tick() {
        double amount = multiplier.get() - 1;
        LocalWorld.execute(Minecraft.getInstance(), player -> {
            if (!active()) return;
            var attribute = player.getAttribute(Attributes.BLOCK_BREAK_SPEED);
            if (attribute == null) return;
            attribute.removeModifier(ID);
            attribute.addTransientModifier(new AttributeModifier(ID, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            modified = player;
        });
    }
    @Override protected void onDisable() {
        if (owner != null) owner.execute(() -> {
            var player = modified;
            modified = null;
            if (player == null) return;
            var attribute = player.getAttribute(Attributes.BLOCK_BREAK_SPEED);
            if (attribute != null) attribute.removeModifier(ID);
        });
        owner = null;
    }
}
