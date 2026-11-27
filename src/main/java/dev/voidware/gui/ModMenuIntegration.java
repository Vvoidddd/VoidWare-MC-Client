package dev.voidware.gui;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.voidware.VoidWareClient;

public final class ModMenuIntegration implements ModMenuApi {
    public static net.minecraft.client.gui.screens.Screen modsScreen(net.minecraft.client.gui.screens.Screen parent) {
        return new com.terraformersmc.modmenu.gui.ModsScreen(parent);
    }
    @Override public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return VoidWareClient::configurationScreen;
    }
}
