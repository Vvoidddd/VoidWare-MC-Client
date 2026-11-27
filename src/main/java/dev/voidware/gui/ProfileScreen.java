package dev.voidware.gui;

import dev.voidware.config.ConfigManager;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelResource;
import org.lwjgl.glfw.GLFW;
import org.slf4j.LoggerFactory;

final class ProfileScreen extends Screen {
    private final Screen parent;
    private final ConfigManager config;
    private final Path root;
    private String status = "";
    private int left;
    private int span;

    ProfileScreen(Screen parent, ConfigManager config, Path root) {
        super(Component.literal("Configuration profiles"));
        this.parent = parent; this.config = config; this.root = root;
    }

    @Override protected void init() {
        span = Math.min(500, width - 24); left = (width - span) / 2;
        EditBox name = addRenderableWidget(new EditBox(font, left + 16, 65, span - 32, 22, Component.literal("Profile name")));
        name.setMaxLength(48); name.setValue(config.currentProfile());
        name.setBordered(false); name.setTextColor(Theme.TEXT); name.setTextShadow(false);
        int w = (span - 40) / 3;
        addRenderableWidget(new Theme.Button(left + 12, 102, w, 25, "Save as", () -> run(() -> {
            config.save(safeName(name)); config.load(safeName(name));
        })));
        addRenderableWidget(new Theme.Button(left + 20 + w, 102, w, 25, "Load", () -> run(() -> config.load(safeName(name)))));
        addRenderableWidget(new Theme.Button(left + 28 + w * 2, 102, w, 25, "Next profile", () -> run(() -> {
            List<String> profiles = config.profiles();
            if (!profiles.isEmpty()) name.setValue(Objects.requireNonNull(profiles.get((profiles.indexOf(name.getValue()) + 1) % profiles.size())));
        })));
        addRenderableWidget(new Theme.Button(left + 12, 137, w, 25, "Import JSON", () -> run(() ->
                config.importProfile(Objects.requireNonNull(root.resolve("imports").resolve(safeName(name) + ".json")), safeName(name)))));
        addRenderableWidget(new Theme.Button(left + 20 + w, 137, w, 25, "Export JSON", () -> run(() -> {
            Path exports = root.resolve("exports");
            if (Files.isSymbolicLink(exports)) throw new IOException("Export folder is a symbolic link");
            Files.createDirectories(exports);
            config.exportProfile(safeName(name), Objects.requireNonNull(exports.resolve(safeName(name) + ".json")));
        })));
        addRenderableWidget(new Theme.Button(left + 28 + w * 2, 137, w, 25, "Bind world", () -> run(() -> {
            var server = minecraft.getSingleplayerServer();
            if (server == null || server.isPublished())
                throw new IOException("Open a private single-player world first");
            config.bindWorld(Objects.requireNonNull(server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().toString()), safeName(name));
        })));
        addRenderableWidget(new Theme.Button(left + 12, height - 38, 90, 24, "Back", this::onClose));
    }

    private static String safeName(EditBox name) {
        String value = name.getValue();
        if (!value.matches("[A-Za-z0-9_-]{1,48}")) throw new IllegalArgumentException("Use letters, digits, _ or -");
        return value;
    }

    private void run(IoAction action) {
        try { action.run(); status = "Done • active: " + config.currentProfile(); }
        catch (IOException | IllegalArgumentException exception) {
            String message = exception.getMessage();
            status = message == null ? "Profile operation failed" : message;
            LoggerFactory.getLogger(ProfileScreen.class).warn("Profile operation failed", exception);
        }
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xCC090A0E);
        Theme.surface(g, left, 14, span, height - 28, Theme.BACKGROUND, Theme.BORDER);
        Theme.heading(g, "Your profiles", left + 12, 26, 1.5f, Theme.TEXT);
        Theme.text(g, "PROFILE NAME", left + 16, 49, Theme.MUTED);
        Theme.surface(g, left + 10, 60, span - 20, 28, Theme.PANEL, Theme.BORDER);
        Theme.text(g, status.isEmpty() ? "Save your setup. Switch between worlds." : status, left + 12, 177, Theme.TEXT, span - 24);
        if (height >= 270) {
            Theme.text(g, "Imports: config/voidware/imports/<name>.json", left + 12, 197, Theme.MUTED, span - 24);
            Theme.text(g, "Exports: config/voidware/exports/<name>.json", left + 12, 212, Theme.MUTED, span - 24);
        }
        super.render(g, mouseX, mouseY, delta);
    }
    @Override public void onClose() { minecraft.setScreen(parent); }
    @Override public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) { minecraft.setScreen(null); return true; }
        return super.keyPressed(event);
    }
    @Override public boolean isPauseScreen() { return false; }
    @FunctionalInterface private interface IoAction { void run() throws IOException; }
}
