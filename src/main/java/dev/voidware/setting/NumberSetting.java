package dev.voidware.setting;
import com.google.gson.JsonPrimitive;
import org.jspecify.annotations.NonNull;

public final class NumberSetting extends Setting<@NonNull Double> {
    private final double min;
    private final double max;
    public NumberSetting(String id, String name, double value, double min, double max) {
        super(id, name, value);
        if (!Double.isFinite(min) || !Double.isFinite(max) || min > max) throw new IllegalArgumentException("Invalid bounds");
        this.min = min; this.max = max; validate(value);
    }
    public double min() { return min; }
    public double max() { return max; }
    @Override protected void validate(Double value) {
        if (!Double.isFinite(value) || value < min || value > max) throw new IllegalArgumentException("Number outside bounds");
    }
    @Override protected Double parse(JsonPrimitive value) {
        if (!value.isNumber()) throw new IllegalArgumentException("Expected number");
        return value.getAsDouble();
    }
}
