package dev.voidware.gui;

import dev.voidware.VoidWareClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

/** Custom home screen, including compact layouts at Minecraft's larger GUI scales. */
public final class VoidTitleScreen extends TitleScreen {
    private final long opened = System.nanoTime();
    private boolean wide;
    private int menuX;
    private int menuY;
    private int menuWidth;
    private int rowHeight;
    private int rowGap;

    public VoidTitleScreen() { super(false); }

    @Override protected void init() {
        wide = width >= 560 && height >= 320;
        menuWidth = Math.min(248, width - 48);
        menuX = wide ? width - menuWidth - 42 : (width - menuWidth) / 2;
        rowHeight = wide ? 42 : Math.max(18, Math.min(30, (height - 106) / 5));
        rowGap = wide ? 7 : 5;
        menuY = wide ? (height - (rowHeight + rowGap) * 5) / 2 : 62;
        addMenu(0, "Singleplayer", "Enter your worlds", () -> minecraft.setScreen(new SelectWorldScreen(this)));
        addMenu(1, "VoidWare modules", "Customize your experience", () -> minecraft.setScreen(VoidWareClient.configurationScreen(this)));
        int onlineY = menuY + (rowHeight + rowGap) * 2;
        var multiplayer = addRenderableWidget(new Theme.Button(menuX, onlineY, menuWidth / 2 - 4, rowHeight,
                "Multiplayer", () -> minecraft.setScreen(new JoinMultiplayerScreen(this))));
        multiplayer.active = minecraft.allowsMultiplayer();
        var realms = addRenderableWidget(new Theme.Button(menuX + menuWidth / 2 + 4, onlineY, menuWidth / 2 - 4, rowHeight,
                "Realms", () -> minecraft.setScreen(new com.mojang.realmsclient.RealmsMainScreen(this))));
        realms.active = minecraft.allowsMultiplayer();
        String fourth = FabricLoader.getInstance().isModLoaded("modmenu") ? "Installed mods" : "HUD & profiles";
        addMenu(3, fourth, "Manage your installation", () -> {
            if (FabricLoader.getInstance().isModLoaded("modmenu")) minecraft.setScreen(ModMenuIntegration.modsScreen(this));
            else minecraft.setScreen(VoidWareClient.configurationScreen(this));
        });
        int bottom = menuY + (rowHeight + rowGap) * 4;
        addRenderableWidget(new Theme.Button(menuX, bottom, menuWidth / 2 - 4, rowHeight, "Options",
                () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))));
        addRenderableWidget(new Theme.Button(menuX + menuWidth / 2 + 4, bottom, menuWidth / 2 - 4, rowHeight, "Quit game", minecraft::stop));
    }

    private Theme.MenuButton addMenu(int row, String title, String subtitle, Runnable action) {
        return addRenderableWidget(new Theme.MenuButton(menuX, menuY + row * (rowHeight + rowGap), menuWidth, rowHeight,
                title, rowHeight >= 34 ? subtitle : "", action));
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, 0xFF0B0912, 0xFF191025);
        double seconds = (System.nanoTime() - opened) / 1_000_000_000.0;
        // Sparse, deterministic accents keep the backdrop calm and allocation-free.
        for (int i = 0; i < 28; i++) {
            int x = (i * 137 + 23) % Math.max(1, width);
            int y = (int) ((i * 83 + seconds * (i % 3 + 1)) % Math.max(1, height));
            g.fill(x, y, x + 1, y + 1, 0x665F477E);
        }
        if (wide) {
            g.fill(32, 42, 34, height - 42, 0xFF6B489B);
            logo(g, 54, height / 2 - 75, 3.4F);
            g.drawString(font, "A different kind of Minecraft.", 56, height / 2 - 19, Theme.TEXT, false);
            g.drawString(font, "Local worlds. Personal control.", 56, height / 2, Theme.MUTED, false);
            Theme.panel(g, 54, height / 2 + 28, 160, 24, 0xFF251D35);
            g.drawString(font, "RIGHT SHIFT  /  MODULES", 64, height / 2 + 36, Theme.ACCENT, false);
            g.drawString(font, "FABRIC  /  1.21.11", 56, height / 2 + 72, Theme.MUTED, false);
        } else {
            logo(g, (width - (int) (font.width("VOIDWARE") * 2.4F)) / 2, 17, 2.4F);
            g.drawCenteredString(font, "YOUR LOCAL WORLD, REIMAGINED", width / 2, 47, Theme.MUTED);
        }
        Theme.panel(g, menuX - 9, menuY - 9, menuWidth + 18, (rowHeight + rowGap) * 5 + 11, 0x442C203B);
        g.drawString(font, "VOIDWARE / DEV", 14, height - 16, Theme.MUTED, false);
        String hint = "RSHIFT open / close";
        g.drawString(font, hint, width - font.width(hint) - 14, height - 16, Theme.MUTED, false);
        for (var child : children()) {
            if (child instanceof net.minecraft.client.gui.components.Renderable widget) widget.render(g, mouseX, mouseY, delta);
        }
    }

    private void logo(GuiGraphics g, int x, int y, float scale) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.drawString(font, "VOID", 0, 0, 0xFFF6F1FF, false);
        g.drawString(font, "WARE", font.width("VOID"), 0, Theme.ACCENT, false);
        g.pose().popMatrix();
    }

    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public void onClose() { }
    @Override public boolean isPauseScreen() { return false; }
}
