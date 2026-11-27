package dev.voidware.gui;

import dev.voidware.VoidWareClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

/** A restrained, original home screen with a compact layout for larger GUI scales. */
public final class VoidTitleScreen extends TitleScreen {
    private static final String WORDMARK = "VoidWare";
    private final long opened = System.nanoTime();
    private boolean wide;
    private int menuX, menuY, menuWidth, rowHeight, rowGap;
    public VoidTitleScreen() { super(false); }

    @Override protected void init() {
        wide = width >= 560 && height >= 320;
        menuWidth = Math.min(250, width - 48);
        menuX = wide ? width - menuWidth - 44 : (width - menuWidth) / 2;
        rowHeight = wide ? Math.min(43, (height - 174) / 5) : Math.max(18, Math.min(31, (height - 112) / 5));
        rowGap = wide ? 8 : 5;
        menuY = wide ? (height - (rowHeight + rowGap) * 5) / 2 + 14 : 66;
        addMenu(0, "Singleplayer", "Your next world starts here", () -> minecraft.setScreen(new SelectWorldScreen(this))).selected(true);
        addMenu(1, "VoidWare modules", "Make every detail your own", () -> minecraft.setScreen(VoidWareClient.configurationScreen(this)));
        int onlineY = menuY + (rowHeight + rowGap) * 2;
        var multiplayer = addRenderableWidget(new Theme.Button(menuX, onlineY, menuWidth / 2 - 4, rowHeight,
                "Multiplayer", () -> minecraft.setScreen(new JoinMultiplayerScreen(this))));
        multiplayer.active = minecraft.allowsMultiplayer();
        var realms = addRenderableWidget(new Theme.Button(menuX + menuWidth / 2 + 4, onlineY, menuWidth / 2 - 4, rowHeight,
                "Realms", () -> minecraft.setScreen(new com.mojang.realmsclient.RealmsMainScreen(this))));
        realms.active = minecraft.allowsMultiplayer();
        String fourth = FabricLoader.getInstance().isModLoaded("modmenu") ? "Installed mods" : "HUD & profiles";
        addMenu(3, fourth, "A setup that feels like you", () -> {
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
                title, rowHeight >= 35 ? subtitle : "", action));
    }
    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, 0xFF0D0E13, 0xFF17141F);
        double seconds = (System.nanoTime() - opened) / 1_000_000_000.0;
        // Original vector planes: quiet depth without shaders or a background texture.
        int drift = (int) (Math.sin(seconds * .12) * 8);
        for (int i = 0; i < 6; i++) {
            int x = width / 2 + i * 74 + drift;
            Theme.line(g, x, 0, x - height * .55f, height, 1, 0xFF201C2B);
        }
        g.fillGradient(width / 2, 0, width, height, 0x00201B32, 0x442C203F);
        if (wide) {
            Theme.mark(g, 35, 27, 22, Theme.ACCENT);
            Theme.text(g, "VOIDWARE", 67, 34, Theme.TEXT);
            int badgeWidth = Theme.textWidth("LOCAL EDITION") + 22;
            Theme.surface(g, width - badgeWidth - 35, 27, badgeWidth, 22, 0xFF201C2B, 0xFF3B304E);
            Theme.text(g, "LOCAL EDITION", width - badgeWidth - 24, 34, Theme.ACCENT);
            int heroY = height / 2 - 66;
            Theme.text(g, "YOUR WORLD. YOUR RULES.", 44, heroY - 24, Theme.ACCENT);
            Theme.heading(g, WORDMARK, 40, heroY, Math.min(3.8f, (menuX - 64) / (float) Theme.textWidth(WORDMARK)), Theme.TEXT);
            Theme.text(g, "Minecraft, made personal.", 44, heroY + 54, Theme.TEXT);
            Theme.text(g, "A considered set of tools for your local worlds.", 44, heroY + 73, Theme.MUTED, menuX - 70);
            Theme.surface(g, 44, heroY + 109, 24, 22, 0xFF262230, 0xFF413650);
            Theme.text(g, "R", 53, heroY + 116, Theme.ACCENT);
            Theme.text(g, "Right Shift opens your workspace", 78, heroY + 116, Theme.MUTED, menuX - 100);
            Theme.text(g, "JUMP BACK IN", menuX, menuY - 24, Theme.MUTED);
        } else {
            int titleWidth = (int) (Theme.textWidth(WORDMARK) * 2.2f);
            int x = (width - titleWidth - 34) / 2;
            Theme.mark(g, x, 19, 26, Theme.ACCENT);
            Theme.heading(g, WORDMARK, x + 34, 20, 2.2f, Theme.TEXT);
            Theme.text(g, "MINECRAFT, MADE PERSONAL", (width - Theme.textWidth("MINECRAFT, MADE PERSONAL")) / 2, 48, Theme.MUTED);
        }
        if (wide) g.hLine(35, width - 35, height - 38, Theme.BORDER);
        Theme.text(g, "FABRIC  /  1.21.11", wide ? 35 : 14, height - 24, Theme.MUTED);
        String hint = "Free. Personal. Yours.";
        Theme.text(g, hint, width - Theme.textWidth(hint) - (wide ? 35 : 14), height - 24, Theme.MUTED);
        for (var child : children()) {
            if (child instanceof net.minecraft.client.gui.components.Renderable widget) widget.render(g, mouseX, mouseY, delta);
        }
    }
    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public void onClose() { }
    @Override public boolean isPauseScreen() { return false; }
}
