package dev.voidware.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Objects;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public abstract class Setting<T extends @NonNull Object> {
    private final String id;
    private final String name;
    private final T defaultValue;
    private volatile T value;

    protected Setting(@Nullable String id, String name, T defaultValue) {
        if (id == null || !id.matches("[a-z][a-z0-9_]*")) throw new IllegalArgumentException("Invalid setting id");
        this.id = id;
        this.name = Objects.requireNonNull(name);
        this.defaultValue = Objects.requireNonNull(defaultValue);
        this.value = defaultValue;
    }

    public final String id() { return id; }
    public final String name() { return name; }
    public final T get() { return value; }
    public final T defaultValue() { return defaultValue; }
    public final void set(T value) { validate(Objects.requireNonNull(value)); this.value = value; }
    public final void reset() { set(defaultValue); }
    protected abstract void validate(T value);
    protected abstract T parse(JsonPrimitive value);
    public final T decode(@Nullable JsonElement json) {
        if (json == null || !json.isJsonPrimitive()) throw new IllegalArgumentException("Expected primitive for " + id);
        T decoded = parse(Objects.requireNonNull(json.getAsJsonPrimitive()));
        validate(decoded);
        return decoded;
    }
    public final void fromJson(@Nullable JsonElement json) { set(decode(json)); }
    public final JsonElement toJson() {
        if (value instanceof Boolean bool) return new JsonPrimitive(bool);
        if (value instanceof Number number) return new JsonPrimitive(number);
        return new JsonPrimitive(value.toString());
    }
}
