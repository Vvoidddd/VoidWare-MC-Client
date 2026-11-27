package dev.voidware.modules.render;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.NumberSetting;

public final class EntityESP extends Module {
    public final NumberSetting range = setting(new NumberSetting("range", "Range", 64, 8, 128));
    public EntityESP() { super("entity_esp", "EntityESP", "Outline living entities in local worlds.", Category.RENDER, true); }
}
