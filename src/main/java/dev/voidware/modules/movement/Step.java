package dev.voidware.modules.movement;

import dev.voidware.core.Category;
import dev.voidware.setting.NumberSetting;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class Step extends ServerModule {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("voidware", "step");
    private final NumberSetting extra = setting(new NumberSetting("height", "Additional step height", 0.6, 0, 2.4));
    public Step() { super("step", "Step", "Step over taller obstacles in your local world.", Category.MOVEMENT); }
    @Override protected void update(ServerPlayer player) {
        var attribute = player.getAttribute(Attributes.STEP_HEIGHT);
        if (attribute != null) attribute.addOrUpdateTransientModifier(new AttributeModifier(ID, extra.get(), AttributeModifier.Operation.ADD_VALUE));
    }
    @Override protected void restore(ServerPlayer player) {
        var attribute = player.getAttribute(Attributes.STEP_HEIGHT);
        if (attribute != null) attribute.removeModifier(ID);
    }
}
