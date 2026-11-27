package dev.voidware.setting;
import com.google.gson.JsonPrimitive;
import org.jspecify.annotations.NonNull;
import java.util.Objects;

public final class StringSetting extends Setting<@NonNull String> {
    private final int maxLength;
    public StringSetting(String id, String name, String value, int maxLength) {
        super(id, name, value);
        if (maxLength < 0) throw new IllegalArgumentException("Negative length");
        this.maxLength = maxLength; validate(value);
    }
    public int maxLength() { return maxLength; }
    @Override protected void validate(String value) {
        if (value.length() > maxLength || value.chars().anyMatch(Character::isISOControl)) throw new IllegalArgumentException("Invalid text");
    }
    @Override protected String parse(JsonPrimitive value) {
        if (!value.isString()) throw new IllegalArgumentException("Expected string");
        return Objects.requireNonNull(value.getAsString());
    }
}
