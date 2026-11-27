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
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

final class ModuleSettingsScreen extends Screen {
    private final Screen parent;
    private final Module module;
    private final Runnable save;
    private final List<Setting<?>> settings;
    private KeybindSetting binding;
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
        settings = new ArrayList<>(module.settings());
        if (!settings.contains(module.keybind())) settings.addFirst(module.keybind());
    }

    @Override protected void init() {
        span = Math.min(width - 24, 520);
        left = (width - span) / 2;
        top = 24;
        count = Math.max(1, (height - 122) / 40);
        offset = Math.clamp(offset, 0, Math.max(0, settings.size() - count));
        for (int i = offset; i < Math.min(settings.size(), offset + count); i++) {
            Setting<?> setting = settings.get(i);
            int y = top + 46 + (i - offset) * 40;
            int x = left + span / 2;
            int w = span / 2 - 16;
            if (setting instanceof BooleanSetting flag) {
                addRenderableWidget(new Theme.Button(x, y, w, 24, flag.get() ? "Enabled" : "Disabled",
                        () -> { flag.set(!flag.get()); save.run(); rebuildWidgets(); }));
            } else if (setting instanceof ModeSetting mode) {
                addRenderableWidget(new Theme.Button(x, y, w, 24, mode.get(), () -> {
                    mode.set(mode.choices().get((mode.choices().indexOf(mode.get()) + 1) % mode.choices().size()));
                    save.run(); rebuildWidgets();
                }));
            } else if (setting instanceof KeybindSetting key) {
                addRenderableWidget(new Theme.Button(x, y, w, 24, binding == key ? "Press key / Delete clears" : "Key: " + key.get(),
                        () -> { binding = key; rebuildWidgets(); }));
            } else {
                EditBox input = addRenderableWidget(new EditBox(font, x + 5, y + 6, w - 48, 18, Component.literal(setting.name())));
                input.setBordered(false);
                input.setTextColor(Theme.TEXT);
                input.setMaxLength(512);
                input.setValue(setting instanceof ColorSetting color ? String.format("#%08X", color.get()) : String.valueOf(setting.get()));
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

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xBB090710);
        Theme.panel(g, left, top, span, height - 40, Theme.BACKGROUND);
        g.drawString(font, module.name(), left + 14, top + 12, Theme.ACCENT, false);
        g.drawString(font, font.plainSubstrByWidth(module.description(), span - 28), left + 14, top + 28, Theme.MUTED, false);
        for (int i = offset; i < Math.min(settings.size(), offset + count); i++) {
            int y = top + 46 + (i - offset) * 40;
            Theme.panel(g, left + 10, y - 2, span - 20, 32, Theme.PANEL);
            g.drawString(font, font.plainSubstrByWidth(settings.get(i).name(), span / 2 - 25), left + 18, y + 8, Theme.TEXT, false);
        }
        g.drawString(font, font.plainSubstrByWidth(error.isEmpty() ? "Scroll for more • Colors: #AARRGGBB" : error, span - 24),
                left + 12, height - 57, error.isEmpty() ? Theme.MUTED : 0xFFFFA9BD, false);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override public boolean keyPressed(KeyEvent event) {
        if (binding != null) {
            if (event.key() != GLFW.GLFW_KEY_ESCAPE)
                binding.set(event.key() == GLFW.GLFW_KEY_DELETE || event.key() == GLFW.GLFW_KEY_BACKSPACE ? -1 : event.key());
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
