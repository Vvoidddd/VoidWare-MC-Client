package dev.voidware.modules.render;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.ColorSetting;

public final class StorageESP extends Module {
    public final ColorSetting color = setting(new ColorSetting("color", "Outline color", 0xFFE4B66A));
    public StorageESP() { super("storage_esp", "StorageESP", "Depth-tested container outlines in loaded chunks within 32 blocks.", Category.RENDER, true); }
}
