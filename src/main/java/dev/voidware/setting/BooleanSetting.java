package dev.voidware.setting;
import com.google.gson.JsonPrimitive;

public final class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String id, String name, boolean value) { super(id, name, value); }
    @Override protected void validate(Boolean value) { }
    @Override protected Boolean parse(JsonPrimitive value) {
        if (!value.isBoolean()) throw new IllegalArgumentException("Expected boolean");
        return value.getAsBoolean();
    }
}
