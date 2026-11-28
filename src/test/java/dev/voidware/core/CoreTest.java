package dev.voidware.core;

import com.google.gson.JsonPrimitive;
import dev.voidware.config.ConfigManager;
import dev.voidware.setting.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class CoreTest {
    private static final String TRAVEL = "travel";
    static final class Probe extends Module {
        final NumberSetting speed = setting(new NumberSetting("speed", "Speed", 1, 0, 5));
        int starts;
        int stops;
        int ticks;
        boolean fail;
        Probe() { super("probe", "Probe", "Testing", Category.MOVEMENT, true); }
        @Override protected void onEnable() { starts++; }
        @Override protected void onDisable() { stops++; }
        @Override public void tick() { ticks++; if (fail) throw new IllegalStateException("Test failure"); }
    }

    @Test void lifecycleAndOfflinePolicy() {
        ModuleManager manager = new ModuleManager(); Probe module = new Probe(); manager.register(module);
        assertThrows(IllegalArgumentException.class, () -> manager.register(new Probe()));
        module.setEnabled(true);
        manager.tick(new WorldContext(false, false)); manager.tick(new WorldContext(true, false));
        assertEquals(0, module.starts);
        manager.tick(new WorldContext(true, true)); manager.tick(new WorldContext(true, true));
        assertEquals(1, module.starts); assertEquals(2, module.ticks);
        manager.tick(new WorldContext(true, false));
        assertEquals(1, module.stops); assertFalse(module.active()); assertTrue(module.enabled());
        manager.tick(new WorldContext(true, true)); module.fail = true;
        manager.tick(new WorldContext(true, true));
        assertFalse(module.enabled()); assertFalse(module.active()); assertEquals(2, module.stops);
    }

    @Test void keybindEdgesAndScreenCapture() {
        ModuleManager manager = new ModuleManager(); Probe module = new Probe(); manager.register(module); module.keybind().set(65);
        manager.handleKey(65, true, false); manager.handleKey(65, true, false); assertTrue(module.enabled());
        manager.handleKey(65, false, false); manager.handleKey(65, true, true); assertTrue(module.enabled());
        manager.handleKey(65, true, false); assertTrue(module.enabled());
        manager.handleKey(65, false, false); manager.handleKey(65, true, false); assertFalse(module.enabled());
    }

    @Test void failedActivationRollsBackAndRenderModulesWorkOnline() {
        ModuleManager manager = new ModuleManager();
        int[] cleanup = {0};
        Module failing = new Module("failing", "Failing", "Test", Category.MOVEMENT, true) {
            @Override protected void onEnable() { throw new IllegalStateException("Activation failed"); }
            @Override protected void onDisable() { cleanup[0]++; }
        };
        Module render = new Module("render", "Render", "Test", Category.RENDER, false) { };
        manager.register(failing); manager.register(render); failing.setEnabled(true); render.setEnabled(true);
        manager.tick(new WorldContext(true, true));
        assertEquals(1, cleanup[0]); assertFalse(failing.active()); assertFalse(failing.enabled());
        manager.tick(new WorldContext(true, false)); assertTrue(render.active());
        manager.tick(new WorldContext(false, false)); assertFalse(render.active()); assertTrue(render.enabled());
    }

    @Test void settingsRejectInvalidTypesAndBounds() {
        NumberSetting number = new NumberSetting("number", "Number", 1, 0, 2);
        assertThrows(IllegalArgumentException.class, () -> number.set(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> number.set(Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> number.fromJson(new JsonPrimitive("1")));
        IntegerSetting integer = new IntegerSetting("integer", "Integer", 1, 0, 5);
        assertThrows(IllegalArgumentException.class, () -> integer.fromJson(new JsonPrimitive(1.5)));
        assertThrows(IllegalArgumentException.class, () -> integer.fromJson(new JsonPrimitive(2147483648L)));
        assertThrows(IllegalArgumentException.class, () -> new KeybindSetting("key", "Key", 999));
        assertThrows(IllegalArgumentException.class, () -> new BooleanSetting("bool", "Boolean", false).fromJson(new JsonPrimitive("true")));
        assertThrows(IllegalArgumentException.class, () -> new StringSetting("text", "Text", "bad\n", 20));
        ModeSetting mode = new ModeSetting("mode", "Mode", "a", Objects.requireNonNull(List.of("a", "b")));
        assertThrows(IllegalArgumentException.class, () -> mode.set("c"));
        ColorSetting color = new ColorSetting("color", "Color", 0xffaabbcc);
        ColorSetting restored = new ColorSetting("color", "Color", 0); restored.fromJson(color.toJson());
        assertEquals(color.get(), restored.get());
    }

    @Test void profilesRoundTripRecoveryAndBackups(@TempDir Path temporary) throws Exception {
        ModuleManager manager = new ModuleManager(); Probe module = new Probe(); manager.register(module);
        ConfigManager config = new ConfigManager(temporary, manager);
        module.setEnabled(true); module.speed.set(4.0); module.keybind().set(65); config.save(TRAVEL);
        module.setEnabled(false); module.speed.set(2.0); config.load(TRAVEL);
        assertTrue(module.enabled()); assertEquals(4.0, module.speed.get()); assertEquals(65, module.keybind().get());
        module.speed.set(2.0); config.save(TRAVEL);
        assertTrue(Files.exists(temporary.resolve("travel.json.bak")));
        String backup = Files.readString(temporary.resolve("travel.json.bak"));
        config.save(TRAVEL); assertEquals(backup, Files.readString(temporary.resolve("travel.json.bak")));
        Path exported = Objects.requireNonNull(temporary.resolve("export.json")); config.exportProfile(TRAVEL, exported);
        config.importProfile(exported, "copy"); assertTrue(config.profiles().contains("copy"));
        config.bindWorld("world/with spaces", TRAVEL); assertEquals(TRAVEL, config.profileForWorld("world/with spaces"));
        config.loadForWorld("world/with spaces"); assertEquals(TRAVEL, config.currentProfile());
        Files.writeString(temporary.resolve("travel.json"), "{bad json"); config.load(TRAVEL);
        assertFalse(module.enabled()); assertEquals(1.0, module.speed.get());
        try (var files = Files.list(temporary)) { assertTrue(files.anyMatch(path -> path.getFileName().toString().startsWith("travel.json.invalid-"))); }
    }

    @Test void hostileProfilesNeverMutateExistingState(@TempDir Path temporary) throws Exception {
        ModuleManager manager = new ModuleManager(); Probe module = new Probe(); manager.register(module);
        ConfigManager config = new ConfigManager(temporary, manager); module.speed.set(3.0);
        assertThrows(IllegalArgumentException.class, () -> config.save("../escape"));
        assertThrows(IllegalArgumentException.class, () -> config.save("CON"));
        assertThrows(IllegalArgumentException.class, () -> config.save("worlds"));
        assertThrows(IllegalArgumentException.class, () -> config.save("hud"));
        Files.writeString(temporary.resolve("hud.json"), "{}");
        assertFalse(config.profiles().contains("hud"));
        Path hostile = Objects.requireNonNull(temporary.resolve("hostile.txt"));
        Files.writeString(hostile, "[".repeat(40) + "]".repeat(40));
        assertThrows(IllegalArgumentException.class, () -> config.importProfile(hostile, "unsafe"));
        Files.writeString(hostile, "x".repeat(1_048_577));
        assertThrows(IllegalArgumentException.class, () -> config.importProfile(hostile, "unsafe"));
        assertFalse(Files.exists(temporary.resolve("unsafe.json"))); assertEquals(3.0, module.speed.get());
        config.save("safe");
        String document = Files.readString(temporary.resolve("safe.json")).replace("\"speed\": 3.0", "\"speed\": 50");
        Files.writeString(hostile, document);
        assertThrows(IllegalArgumentException.class, () -> config.importProfile(hostile, "safe"));
        config.load("safe"); assertEquals(3.0, module.speed.get());
    }

    @Test void cleanupFailureDoesNotInterruptOtherModules() {
        ModuleManager manager = new ModuleManager();
        Module failing = new Module("failing", "Failing", "Test", Category.MOVEMENT, true) {
            @Override protected void onDisable() { throw new IllegalStateException("Cleanup failed"); }
        };
        Probe probe = new Probe(); manager.register(failing); manager.register(probe);
        failing.setEnabled(true); probe.setEnabled(true); manager.tick(new WorldContext(true, true));
        manager.tick(new WorldContext(false, false));
        assertFalse(failing.active()); assertFalse(failing.enabled()); assertFalse(probe.active()); assertEquals(1, probe.stops);
    }
}
