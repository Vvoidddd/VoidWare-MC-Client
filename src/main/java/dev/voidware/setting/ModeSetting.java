package dev.voidware.setting;
import com.google.gson.JsonPrimitive;
import java.util.List;

public final class ModeSetting extends Setting<String> {
    private final List<String> choices;
    public ModeSetting(String id, String name, String value, List<String> choices) {
        super(id, name, value);
        this.choices = List.copyOf(choices); validate(value);
    }
    public List<String> choices() { return choices; }
    @Override protected void validate(String value) {
        if (!choices.contains(value)) throw new IllegalArgumentException("Unknown mode");
    }
    @Override protected String parse(JsonPrimitive value) {
        if (!value.isString()) throw new IllegalArgumentException("Expected mode string");
        return value.getAsString();
    }
}
