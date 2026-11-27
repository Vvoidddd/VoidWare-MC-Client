package dev.voidware.core;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ModuleManager {
    private static final Logger LOGGER = Objects.requireNonNull(LoggerFactory.getLogger(ModuleManager.class));
    private final Map<String, @NonNull Module> modules = new LinkedHashMap<>();
    private final Set<Integer> pressed = new HashSet<>();
    public void register(Module module) {
        Objects.requireNonNull(module);
        if (modules.putIfAbsent(module.id(), module) != null) throw new IllegalArgumentException("Duplicate module " + module.id());
    }
    public List<@NonNull Module> modules() { return Objects.requireNonNull(List.copyOf(modules.values())); }
    public @Nullable Module get(String id) { return modules.get(id); }
    public void tick(WorldContext context) {
        for (Module module : modules.values()) {
            boolean permitted = context.inWorld() && (!module.localOnly() || context.offline());
            try {
                if (module.active() && (!module.enabled() || !permitted)) module.deactivate();
                if (module.enabled() && permitted && !module.active()) module.activate();
                if (module.active()) module.tick();
            } catch (RuntimeException exception) {
                LOGGER.error("Module {} failed; disabling", module.id(), exception);
                module.setEnabled(false);
                cleanup(module);
            }
        }
    }
    private void cleanup(Module module) {
        if (!module.active()) return;
        try { module.deactivate(); }
        catch (RuntimeException exception) { LOGGER.error("Cleanup failed for {}", module.id(), exception); }
    }
    public void disableAll() {
        for (Module module : modules.values()) { module.setEnabled(false); cleanup(module); }
        pressed.clear();
    }
    public void handleKey(int key, boolean down, boolean screenOpen) {
        if (!down) { pressed.remove(key); return; }
        if (!pressed.add(key) || screenOpen || key < 0) return;
        for (Module module : modules.values()) if (module.keybind().get() == key) module.toggle();
    }
}
