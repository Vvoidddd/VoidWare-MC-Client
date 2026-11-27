package dev.voidware.modules.render;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.ColorSetting;
import dev.voidware.setting.IntegerSetting;

public final class Tracers extends Module {
    public final ColorSetting color = setting(new ColorSetting("color", "Line color", 0xFFBD9CFF));
    public final IntegerSetting range = setting(new IntegerSetting("range", "Range", 48, 8, 128));
    public Tracers() { super("tracers", "Tracers", "Draw depth-tested lines from your view to nearby living entities.", Category.RENDER, true); }
}
