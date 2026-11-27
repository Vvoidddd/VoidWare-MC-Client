package dev.voidware.setting;
import com.google.gson.JsonPrimitive;
import org.jspecify.annotations.NonNull;

public class IntegerSetting extends Setting<@NonNull Integer> {
    private final int min;
    private final int max;
    public IntegerSetting(String id, String name, int value, int min, int max) {
        super(id, name, value);
        if (min > max) throw new IllegalArgumentException("Invalid bounds");
        this.min = min; this.max = max; validate(value);
    }
    public int min() { return min; }
    public int max() { return max; }
    @Override protected final void validate(Integer value) {
        if (value < min || value > max) throw new IllegalArgumentException("Integer outside bounds");
    }
    @Override protected Integer parse(JsonPrimitive value) {
        if (!value.isNumber()) throw new IllegalArgumentException("Expected integer");
        try { return value.getAsBigDecimal().intValueExact(); }
        catch (ArithmeticException exception) { throw new IllegalArgumentException("Expected bounded integer", exception); }
    }
}
