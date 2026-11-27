package dev.voidware.modules.movement;

import dev.voidware.core.Category;
import dev.voidware.setting.NumberSetting;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class Speed extends ServerModule {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("voidware", "speed");
    private final NumberSetting multiplier = setting(new NumberSetting("multiplier", "Multiplier", 1.5, 1, 5));
    public Speed() { super("speed", "Speed", "Increase local movement speed using a reversible attribute modifier.", Category.MOVEMENT); }
    @Override protected void update(ServerPlayer player) {
        var attribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attribute != null) attribute.addOrUpdateTransientModifier(new AttributeModifier(ID, multiplier.get() - 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    @Override protected void restore(ServerPlayer player) {
        var attribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attribute != null) attribute.removeModifier(ID);
    }
}
