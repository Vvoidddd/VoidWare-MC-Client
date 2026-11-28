package dev.voidware.gui;

import dev.voidware.modules.world.MineBot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Job actions are deliberately separate from saved profile toggles. */
final class MiningScreen extends MenuScreen {
    private final Screen parent;
    private final MineBot miner;
    private String error = "";
    private int left, top, span;

    MiningScreen(Screen parent, MineBot miner) {
        super(Component.literal("MineBot")); this.parent = parent; this.miner = miner;
    }
    @Override protected void layoutMenu() {
        span = Math.min(width - 24, 550); left = (width - span) / 2; top = Math.max(10, (height - 320) / 2);
        var input = addRenderableWidget(new EditBox(font, left + 20, top + 73, span - 40, 22, Component.literal("Ore or block IDs")));
        input.setMaxLength(256); input.setValue(miner.targets.get());
        input.setResponder(value -> miner.targets.set(java.util.Objects.requireNonNull(value)));
        int half = (span - 48) / 2;
        addRenderableWidget(new Theme.Button(left + 20, top + 108, half, 26, "Start ore mining", () -> action(() -> {
            miner.startMine(input.getValue()); dev.voidware.VoidWareClient.save(); minecraft.setScreen(null);
        })));
        addRenderableWidget(new Theme.Button(left + 28 + half, top + 108, half, 26, "Select quarry corners", () -> action(() -> {
            miner.beginSelection(); minecraft.setScreen(null);
        })));
        addRenderableWidget(new Theme.Button(left + 20, top + 146, half, 26, "Start selected quarry", () -> action(() -> {
            miner.startQuarry(); minecraft.setScreen(null);
        })));
        addRenderableWidget(new Theme.Button(left + 28 + half, top + 146, half, 26, "Resume job", () -> action(() -> {
            miner.resume(); minecraft.setScreen(null);
        })));
        addRenderableWidget(new Theme.Button(left + 20, top + 184, half, 26, "Cancel job", () -> action(miner::cancel)));
        addRenderableWidget(new Theme.Button(left + 28 + half, top + 184, half, 26, "Place blocks: " + (miner.place.get() ? "On" : "Off"), () -> {
            miner.place.set(!miner.place.get()); dev.voidware.VoidWareClient.save(); rebuildWidgets();
        }));
        addRenderableWidget(new Theme.Button(left + 20, top + 274, 90, 24, "Back", this::onClose));
        addRenderableWidget(new Theme.Button(left + 120, top + 274, 100, 24, "Pause job", () -> action(miner::pause)));
    }
    private void action(Runnable action) {
        try { action.run(); error = ""; }
        catch (IllegalArgumentException exception) { error = "Cannot start: " + exception.getMessage(); }
    }
    @Override protected void renderMenu(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(left, top, left + span, top + 314, Theme.PANEL);
        Theme.text(g, "MineBot", left + 20, top + 16, Theme.TEXT, span - 40);
        Theme.text(g, "Ore name or block IDs (coal, iron, diamond, minecraft:stone)", left + 20, top + 43, Theme.MUTED, span - 40);
        Theme.text(g, "Quarry: Shift + right-click two opposite corners, then Start.", left + 20, top + 224, Theme.MUTED, span - 40);
        Theme.text(g, error.isEmpty() ? miner.status() : error, left + 20, top + 245, error.isEmpty() ? Theme.ACCENT : 0xFFFFA9BD, span - 40);
        renderWidgets(g, mouseX, mouseY, delta);
    }
    @Override public void onClose() { minecraft.setScreen(parent); }
}
