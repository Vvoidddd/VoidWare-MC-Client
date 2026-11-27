package dev.voidware.setting;
public final class ColorSetting extends IntegerSetting {
    public ColorSetting(String id, String name, int value) { super(id, name, value, Integer.MIN_VALUE, Integer.MAX_VALUE); }
}
