package dev.voidware.gui;

import com.google.gson.JsonPrimitive;
import dev.voidware.core.Module;
import dev.voidware.setting.BooleanSetting;
import dev.voidware.setting.ColorSetting;
import dev.voidware.setting.KeybindSetting;
import dev.voidware.setting.ModeSetting;
import dev.voidware.setting.Setting;
import dev.voidware.setting.StringSetting;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.NonNull;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import org.jspecify.annotations.Nullable;

final class ModuleSettingsScreen extends MenuScreen {
    private final Screen parent;
    private final Module module;
    private final Runnable save;
    private final List<@NonNull Setting<?>> settings;
    private @Nullable KeybindSetting binding;
    private int offset;
    private int left;
    private int top;
    private int span;
    private int count;
    private String error = "";

    ModuleSettingsScreen(Screen parent, Module module, Runnable save) {
        super(Component.literal(module.name() + " settings"));
        this.parent = parent;
        this.module = module;
        this.save = save;
        settings = new ArrayList<>();
        for (Setting<?> setting : module.settings()) settings.add(Objects.requireNonNull(setting));
        if (!settings.contains(module.keybind())) settings.addFirst(module.keybind());
    }

    @Override protected void layoutMenu() {
        span = Math.min(width - 24, 520);
        left = (width - span) / 2;
        top = 24;
        count = Math.max(1, (height - 122) / 40);
        offset = Math.clamp(offset, 0, Math.max(0, settings.size() - count));
        for (int i = offset; i < Math.min(settings.size(), offset + count); i++) {
            Setting<?> setting = Objects.requireNonNull(settings.get(i));
            int y = top + 46 + (i - offset) * 40;
            int x = left + span / 2;
            int w = span / 2 - 16;
            if (setting instanceof BooleanSetting flag) {
                addRenderableWidget(new Theme.Toggle(x + w - 32, y + 3, flag.name(), flag::get,
                        () -> { flag.set(!flag.get()); save.run(); }));
            } else if (setting instanceof ModeSetting mode) {
                addRenderableWidget(new Theme.Button(x, y, w, 24, Objects.requireNonNull(mode.get()), () -> {
                    mode.set(Objects.requireNonNull(mode.choices().get((mode.choices().indexOf(mode.get()) + 1) % mode.choices().size())));
                    save.run(); rebuildWidgets();
                }));
            } else if (setting instanceof KeybindSetting key) {
                addRenderableWidget(new Theme.Button(x, y, w, 24, binding == key ? "Press key / Delete clears" : key.get() == -1 ? "Unbound" : "Key: " + key.get(),
                        () -> { binding = key; rebuildWidgets(); }));
            } else {
                EditBox input = addRenderableWidget(new EditBox(font, x + 5, y + 6, w - 48, 18, Component.literal(setting.name())));
                input.setBordered(false);
                input.setTextColor(Theme.TEXT);
                input.setMaxLength(512);
                input.setValue(Objects.requireNonNull(setting instanceof ColorSetting color ? String.format("#%08X", color.get()) : String.valueOf(setting.get())));
                addRenderableWidget(new Theme.Button(x + w - 39, y, 39, 24, "Set", () -> {
                    try {
                        if (setting instanceof ColorSetting color) {
                            String hex = input.getValue();
                            if (!hex.matches("#[0-9a-fA-F]{8}")) throw new IllegalArgumentException("Expected #AARRGGBB");
                            color.set((int) Long.parseLong(hex.substring(1), 16));
                        } else if (setting instanceof StringSetting) setting.fromJson(new JsonPrimitive(input.getValue()));
                        else setting.fromJson(new JsonPrimitive(new java.math.BigDecimal(input.getValue())));
                        error = ""; save.run(); rebuildWidgets();
                    } catch (IllegalArgumentException exception) {
                        error = "Invalid " + setting.name() + ": " + exception.getMessage();
                    }
                }));
            }
        }
        addRenderableWidget(new Theme.Button(left + 12, height - 42, 90, 24, "Back", this::onClose));
        addRenderableWidget(new Theme.Button(left + span - 102, height - 42, 90, 24, "Reset settings", () -> {
            settings.forEach(Setting::reset); save.run(); rebuildWidgets();
        }));
    }

    @Override protected void renderMenu(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xCC090A0E);
        Theme.surface(g, left, top, span, height - 40, Theme.BACKGROUND, Theme.BORDER);
        Theme.heading(g, module.name(), left + 14, top + 10, 1.35f, Theme.TEXT);
        Theme.text(g, module.description(), left + 14, top + 28, Theme.MUTED, span - 28);
        for (int i = offset; i < Math.min(settings.size(), offset + count); i++) {
            int y = top + 46 + (i - offset) * 40;
            Theme.surface(g, left + 10, y - 2, span - 20, 32, Theme.PANEL, Theme.BORDER);
            Theme.text(g, Objects.requireNonNull(settings.get(i)).name(), left + 18, y + 8, Theme.TEXT, span / 2 - 25);
        }
        Theme.text(g, error.isEmpty() ? "Scroll for more  ·  Changes save automatically" : error,
                left + 12, height - 57, error.isEmpty() ? Theme.MUTED : 0xFFFFA9BD, span - 24);
        renderWidgets(g, mouseX, mouseY, delta);
    }

    @Override public boolean keyPressed(KeyEvent event) {
        KeybindSetting capturedBinding = binding;
        if (capturedBinding != null) {
            if (event.key() != GLFW.GLFW_KEY_ESCAPE)
                capturedBinding.set(event.key() == GLFW.GLFW_KEY_DELETE || event.key() == GLFW.GLFW_KEY_BACKSPACE ? -1 : event.key());
            binding = null; save.run(); rebuildWidgets(); return true;
        }
        if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) { minecraft.setScreen(null); return true; }
        return super.keyPressed(event);
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        offset -= (int) Math.signum(vertical); rebuildWidgets(); return true;
    }
    @Override public void onClose() { save.run(); minecraft.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
