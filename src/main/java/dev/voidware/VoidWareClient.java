package dev.voidware;

import dev.voidware.config.ConfigManager;
import dev.voidware.core.ModuleManager;
import dev.voidware.core.WorldContext;
import dev.voidware.gui.ClickGuiScreen;
import dev.voidware.hud.HudManager;
import dev.voidware.modules.GameplayModules;
import dev.voidware.modules.render.*;
import dev.voidware.modules.world.*;
import dev.voidware.render.WorldOverlays;
import dev.voidware.world.LocalWorld;
import java.io.IOException;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.jspecify.annotations.Nullable;
import net.minecraft.client.gui.screens.Screen;

public final class VoidWareClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("VoidWare");
    private static final ModuleManager MODULES = new ModuleManager();
    private static @Nullable ConfigManager config;
    private static @Nullable HudManager hud;
    private static @Nullable EntityESP entityEsp;
    private @Nullable ClientLevel previousLevel;
    private @Nullable String worldId;
    private int ticks;

    @Override public void onInitializeClient() {
        GameplayModules.register(MODULES);
        MODULES.register(new Nuker());
        MODULES.register(new VeinMiner());
        MODULES.register(new Scaffold());
        MODULES.register(new AutoBuild());
        MODULES.register(new FastBreak());
        MODULES.register(new TimeControl());
        var weather = new WeatherControl();
        MODULES.register(weather);
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPING.register(weather::restoreBeforeStop);
        entityEsp = new EntityESP();
        MODULES.register(entityEsp);
        MODULES.register(new PlayerESP());
        MODULES.register(new MobESP());
        MODULES.register(new Fullbright());
        MODULES.register(new Xray());
        var tracers = new Tracers();
        var storage = new StorageESP();
        MODULES.register(tracers);
        MODULES.register(storage);
        new WorldOverlays(tracers, storage);
        var root = FabricLoader.getInstance().getConfigDir().resolve("voidware");
        try {
            config = new ConfigManager(root, MODULES);
            config.load("default");
        } catch (IOException e) {
            config = null;
            LOGGER.error("Cannot initialize profiles; configuration controls unavailable", e);
        }
        hud = new HudManager(MODULES, root);
        hud.load();
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("voidware", "hud"), hud::render);
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            save();
            MODULES.disableAll();
        });
        LOGGER.info("VoidWare initialized: {} modules; gameplay requires a private integrated world", MODULES.modules().size());
    }

    private void tick(Minecraft client) {
        if (previousLevel != client.level) {
            MODULES.tick(new WorldContext(false, false));
            previousLevel = client.level;
        }
        var server = client.getSingleplayerServer();
        @Nullable String nextWorld = server != null && LocalWorld.allowed(client)
                ? server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().toString() : null;
        if (!java.util.Objects.equals(nextWorld, worldId)) {
            save();
            worldId = nextWorld;
            if (config != null) try {
                if (worldId == null) config.load("default");
                else config.loadForWorld(worldId);
            } catch (IOException e) { LOGGER.error("Could not load world profile", e); }
        }
        MODULES.tick(new WorldContext(client.player != null && client.level != null, LocalWorld.allowed(client)));
        if (hud != null) hud.tick();
        ticks++;
        if (ticks % 100 == 0) save();
    }

    public static boolean active(String id) {
        var module = MODULES.get(id);
        return module != null && module.active() && (!module.localOnly() || LocalWorld.allowed(Minecraft.getInstance()));
    }

    public static ModuleManager modules() { return MODULES; }
    public static double espRangeSquared() {
        double range = entityEsp == null ? 64 : entityEsp.range.get();
        return range * range;
    }

    public static void openGui() {
        if (config != null && hud != null) Minecraft.getInstance().setScreen(new ClickGuiScreen(MODULES, config, hud));
    }

    public static @Nullable Screen configurationScreen(@Nullable Screen parent) {
        return config == null || hud == null ? parent : new ClickGuiScreen(MODULES, config, hud).parent(parent);
    }

    public static void click() { if (hud != null) hud.recordClick(); }

    public static void save() {
        if (config != null) try { config.save(config.currentProfile()); }
        catch (IOException e) { LOGGER.error("Could not save profile; previous file retained", e); }
        if (hud != null) hud.save();
    }
}
