package dev.voidware.modules.player;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class PhysicalKeys {
    private PhysicalKeys() { }
    public static boolean down(KeyMapping mapping) {
        var mc = Minecraft.getInstance();
        var key = InputConstants.getKey(mapping.saveString());
        if (!mc.isWindowActive() || key.getValue() < 0) return false;
        if (key.getType() == InputConstants.Type.MOUSE) return GLFW.glfwGetMouseButton(mc.getWindow().handle(), key.getValue()) == GLFW.GLFW_PRESS;
        if (key.getType() == InputConstants.Type.KEYSYM) return InputConstants.isKeyDown(mc.getWindow(), key.getValue());
        return false;
    }
}
