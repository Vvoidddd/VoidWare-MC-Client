package dev.voidware.modules.player;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;

public final class InventoryMove extends Module {
    private final Minecraft mc = Minecraft.getInstance();
    private boolean forced;
    public InventoryMove() { super("inventory_move", "InventoryMove", "Move in container screens, except creative search and focused text fields.", Category.PLAYER, true); }
    private KeyMapping[] keys() { return new KeyMapping[] { mc.options.keyUp, mc.options.keyDown, mc.options.keyLeft, mc.options.keyRight, mc.options.keyJump, mc.options.keySprint }; }
    @Override public void tick() {
        var screen = mc.screen;
        if (screen instanceof AbstractContainerScreen<?> && !(screen instanceof CreativeModeInventoryScreen)
                && !(screen.getFocused() instanceof EditBox)) {
            for (var key : keys()) key.setDown(PhysicalKeys.down(key));
            forced = true;
        } else if (forced) clear();
    }
    private void clear() {
        for (var key : keys()) key.setDown(mc.screen == null && PhysicalKeys.down(key));
        forced = false;
    }
    @Override protected void onDisable() { if (forced) clear(); }
}
