package dev.voidware.setting;
import com.google.gson.JsonPrimitive;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.NonNull;

public final class ModeSetting extends Setting<@NonNull String> {
    private final List<@NonNull String> choices;
    public ModeSetting(String id, String name, String value, List<@NonNull String> choices) {
        super(id, name, value);
        this.choices = Objects.requireNonNull(List.copyOf(choices)); validate(value);
    }
    public List<@NonNull String> choices() { return choices; }
    @Override protected void validate(String value) {
        if (!choices.contains(value)) throw new IllegalArgumentException("Unknown mode");
    }
    @Override protected String parse(JsonPrimitive value) {
        if (!value.isString()) throw new IllegalArgumentException("Expected mode string");
        return Objects.requireNonNull(value.getAsString());
    }
}
