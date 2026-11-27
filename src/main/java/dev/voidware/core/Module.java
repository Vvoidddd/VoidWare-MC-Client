package dev.voidware.core;

import dev.voidware.setting.KeybindSetting;
import dev.voidware.setting.Setting;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public abstract class Module {
    private final String id;
    private final String name;
    private final String description;
    private final Category category;
    private final boolean localOnly;
    private final List<@NonNull Setting<?>> settings = new ArrayList<>();
    private final KeybindSetting keybind = new KeybindSetting("keybind", "Keybind", -1);
    private volatile boolean enabled;
    private volatile boolean active;

    protected Module(@Nullable String id, String name, String description, Category category, boolean localOnly) {
        if (id == null || !id.matches("[a-z][a-z0-9_]*")) throw new IllegalArgumentException("Invalid module id");
        this.id = id; this.name = Objects.requireNonNull(name); this.description = Objects.requireNonNull(description);
        this.category = Objects.requireNonNull(category); this.localOnly = localOnly;
    }
    public final String id() { return id; }
    public final String name() { return name; }
    public final String description() { return description; }
    public final Category category() { return category; }
    public final boolean localOnly() { return localOnly; }
    public final boolean enabled() { return enabled; }
    public final boolean active() { return active; }
    public final List<@NonNull Setting<?>> settings() { return Objects.requireNonNull(List.copyOf(settings)); }
    public final KeybindSetting keybind() { return keybind; }
    public final void setEnabled(boolean enabled) { this.enabled = enabled; }
    public final void toggle() { setEnabled(!enabled); }
    protected final <S extends @NonNull Setting<?>> S setting(S setting) {
        if (setting.id().equals("keybind") || settings.stream().anyMatch(existing -> existing.id().equals(setting.id()))) {
            throw new IllegalArgumentException("Duplicate setting " + setting.id());
        }
        settings.add(setting); return setting;
    }
    protected void onEnable() { }
    protected void onDisable() { }
    public void tick() { }
    final void activate() { active = true; onEnable(); }
    final void deactivate() { active = false; onDisable(); }
}
