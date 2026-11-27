package dev.voidware.modules.render;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.NumberSetting;

public final class Zoom extends Module {
    public final NumberSetting magnification = setting(new NumberSetting("magnification", "Magnification", 3, 1, 10));
    public Zoom() { super("zoom", "Zoom", "Magnify the view without changing your saved field of view.", Category.RENDER, false); }
}
