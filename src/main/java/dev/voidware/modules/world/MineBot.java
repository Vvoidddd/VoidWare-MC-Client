package dev.voidware.modules.world;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.Settings;
import baritone.api.utils.BetterBlockPos;
import dev.voidware.VoidWareClient;
import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.BooleanSetting;
import dev.voidware.setting.StringSetting;
import dev.voidware.world.LocalWorld;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/** Explicit jobs only: enabling a saved profile never starts excavation. */
public final class MineBot extends Module {
    public final StringSetting targets = setting(new StringSetting("targets", "Blocks to mine", "coal_ore,deepslate_coal_ore", 256));
    public final BooleanSetting place = setting(new BooleanSetting("place", "Place blocks for access", true));
    private final List<@NonNull Runnable> restorers = new ArrayList<>();
    private @Nullable ClientLevel world;
    private @Nullable BlockPos first, second;
    private Block @Nullable [] mining;
    private boolean selecting, clickHeld, running, pending, screenPaused;
    private String status = "Idle — choose ore or select a quarry";
    private int grace;

    public MineBot() {
        super("mine_bot", "MineBot", "Find ores, walk, dig and build to reach them, or clear a two-corner quarry with automatic tools.", Category.WORLD, true);
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (!level.isClientSide() || hand != InteractionHand.MAIN_HAND || !selecting || !player.isShiftKeyDown()) return InteractionResult.PASS;
            if (!clickHeld) { clickHeld = true; selectCorner(hit.getBlockPos()); }
            return InteractionResult.FAIL; // Select without opening containers or placing the held block.
        });
        ClientTickEvents.START_CLIENT_TICK.register(this::guard);
    }

    private static IBaritone bot() { return Objects.requireNonNull(BaritoneAPI.getProvider().getPrimaryBaritone()); }
    public String status() { return status; }
    public boolean running() { return running; }
    public boolean pending() { return pending; }
    public boolean selecting() { return selecting; }
    public @Nullable BlockPos first() { return first; }
    public @Nullable BlockPos second() { return second; }

    private void requireWorld() {
        var mc = Minecraft.getInstance();
        if (!LocalWorld.allowed(mc)) throw new IllegalArgumentException("MineBot requires a private single-player world");
        if (world != mc.level) { cancel(); clearSelection(); world = mc.level; }
        setEnabled(true);
    }

    public void beginSelection() {
        requireWorld(); cancel(); clearSelection(); selecting = true;
        tell("Selection armed: Shift + right-click two opposite corners, then Start quarry");
    }

    public void selectCorner(BlockPos pos) {
        if (!selecting || !LocalWorld.allowed(Minecraft.getInstance())) return;
        if (first == null) {
            first = pos.immutable();
            bot().getSelectionManager().addSelection(new BetterBlockPos(pos), new BetterBlockPos(pos));
            tell("First corner: " + pos.toShortString() + ". Shift + right-click the second corner");
        } else {
            try { volume(first, pos); }
            catch (IllegalArgumentException error) { tell(Objects.requireNonNull(error.getMessage())); return; }
            second = pos.immutable(); selecting = false;
            bot().getSelectionManager().removeAllSelections();
            bot().getSelectionManager().addSelection(new BetterBlockPos(first), new BetterBlockPos(pos));
            tell("Quarry selected: " + volume(Objects.requireNonNull(first), pos) + " blocks. Open MineBot and Start quarry");
        }
    }

    public static long volume(BlockPos a, BlockPos b) {
        long x = Math.abs((long) a.getX() - b.getX()) + 1, y = Math.abs((long) a.getY() - b.getY()) + 1, z = Math.abs((long) a.getZ() - b.getZ()) + 1;
        if (x > 256 || y > 256 || z > 256 || x * y * z > 1_000_000) throw new IllegalArgumentException("Quarry limit: 256 per side and 1,000,000 blocks");
        return x * y * z;
    }

    public static Block[] parseTargets(String value) {
        String text = value.strip().toLowerCase(java.util.Locale.ROOT);
        if (text.equals("coal")) text = "coal_ore,deepslate_coal_ore";
        if (text.equals("iron") || text.equals("gold") || text.equals("copper") || text.equals("diamond") || text.equals("emerald") || text.equals("redstone") || text.equals("lapis")) text = text + "_ore,deepslate_" + text + "_ore";
        String[] names = text.split(",", -1);
        if (text.length() > 256 || names.length > 16) throw new IllegalArgumentException("Choose at most 16 block IDs");
        var blocks = new ArrayList<@NonNull Block>();
        for (String name : names) {
            var id = Identifier.tryParse(Objects.requireNonNull(name.strip()));
            if (id == null || !BuiltInRegistries.BLOCK.containsKey(id)) throw new IllegalArgumentException("Unknown block: " + name);
            var block = Objects.requireNonNull(BuiltInRegistries.BLOCK.getValue(id));
            if (block.defaultBlockState().isAir() || !block.defaultBlockState().getFluidState().isEmpty()
                    || block.defaultDestroyTime() < 0) throw new IllegalArgumentException("Cannot mine: " + name);
            blocks.add(block);
        }
        return Objects.requireNonNull(blocks.toArray(Block[]::new));
    }

    public void startMine(String value) {
        Block[] parsed = parseTargets(value);
        requireWorld(); cancel(); mining = parsed; targets.set(value); pending = true; selecting = false;
        resume();
    }

    public void startQuarry() {
        requireWorld();
        if (first == null || second == null) throw new IllegalArgumentException("Select two corners first");
        volume(Objects.requireNonNull(first), Objects.requireNonNull(second));
        cancel(); mining = null; pending = true; selecting = false; resume();
    }

    public void resume() {
        requireWorld();
        if (!pending) throw new IllegalArgumentException("No paused mining job");
        String reason = stopReason();
        if (!reason.isEmpty()) { tell("Paused: " + reason); return; }
        // Baritone owns movement and tools during a job; other automation must not fight it.
        for (String id : new String[] {"auto_mine", "auto_tool", "auto_walk", "rotation_lock", "freecam", "scaffold", "nuker", "vein_miner", "auto_build", "fast_break", "auto_sorter", "hotbar_replenish", "inventory_move", "parkour", "anti_afk", "fly", "speed", "step", "jesus", "safe_walk", "bow_spam", "auto_exp", "auto_mount", "auto_fish"})
        {
            var module = VoidWareClient.modules().get(Objects.requireNonNull(id));
            if (module != null) module.setEnabled(false);
        }
        stopEngine();
        var settings = BaritoneAPI.getSettings();
        override(settings.allowBreak, true); override(settings.allowPlace, place.get().booleanValue());
        override(settings.allowInventory, true); override(settings.autoTool, true); override(settings.assumeExternalAutoTool, false);
        override(settings.itemSaver, true); override(settings.itemSaverThreshold, 10);
        override(settings.strictLiquidCheck, true); override(settings.allowWaterBucketFall, false);
        override(settings.allowParkour, false); override(settings.allowParkourPlace, false);
        override(settings.renderSelection, true); override(settings.renderSelectionCorners, true);
        override(settings.legitMine, false);
        if (mining != null) bot().getMineProcess().mine(mining);
        else bot().getBuilderProcess().clearArea(Objects.requireNonNull(first), Objects.requireNonNull(second));
        running = true; screenPaused = false; grace = 20;
        tell(mining != null ? "Mining " + targets.get() + " — automatic tools enabled" : "Clearing selected quarry — automatic tools enabled");
    }

    private <T> void override(Settings.@Nullable Setting<T> candidate, T value) {
        var setting = Objects.requireNonNull(candidate);
        T previous = setting.value;
        restorers.add(() -> setting.value = previous); setting.value = value;
    }

    public void pause() { pause("Paused — Resume continues this job", false); }
    private void pause(String reason, boolean forScreen) {
        if (!pending) return;
        stopEngine(); screenPaused = forScreen; tell(reason);
    }
    public void cancel() { stopEngine(); pending = false; screenPaused = false; selecting = false; status = "Idle — job cancelled"; }
    private void stopEngine() {
        if (running || !restorers.isEmpty()) {
            bot().getPathingBehavior().cancelEverything();
            bot().getInputOverrideHandler().clearAllKeys();
        }
        running = false;
        for (Runnable restore : restorers) restore.run();
        restorers.clear();
    }
    private void clearSelection() {
        first = null; second = null; selecting = false; clickHeld = false;
        bot().getSelectionManager().removeAllSelections();
    }

    private String stopReason() {
        var player = Minecraft.getInstance().player;
        if (player == null || !player.isAlive()) return "player unavailable";
        if (player.isInLava() || player.getHealth() <= 6) return "lava or low health; move somewhere safe";
        if (!player.isCreative()) {
            if (player.getInventory().getFreeSlot() < 0) return "inventory full; free a slot";
            Block[] required = mining == null ? new Block[] {Blocks.STONE} : mining;
            for (Block block : required) {
                var state = block.defaultBlockState();
                if (!state.requiresCorrectToolForDrops()) continue;
                boolean found = false;
                for (int i = 0; i < 36; i++) {
                    var stack = player.getInventory().getItem(i);
                    if (stack.isCorrectToolForDrops(state) && (!stack.isDamageableItem() || stack.getMaxDamage() - stack.getDamageValue() > 10)) { found = true; break; }
                }
                if (!found) return "missing a suitable tool with more than 10 durability for " + BuiltInRegistries.BLOCK.getKey(block);
            }
        }
        return "";
    }

    private void guard(Minecraft mc) {
        // All bundled Baritone jobs go through VoidWare's world/lifecycle guards.
        BaritoneAPI.getSettings().chatControl.value = false;
        BaritoneAPI.getSettings().chatControlAnyway.value = false;
        BaritoneAPI.getSettings().prefixControl.value = false;
        if (!mc.options.keyUse.isDown()) clickHeld = false;
        if (world != null && (world != mc.level || !LocalWorld.allowed(mc))) {
            cancel(); clearSelection(); world = null; status = "Stopped — world changed"; return;
        }
        if (!enabled() && (pending || selecting)) { cancel(); return; }
        if (!pending) return;
        if (running) {
            String reason = stopReason();
            if (!reason.isEmpty()) { pause("Paused: " + reason, false); return; }
            if (mc.screen != null || mc.isPaused() || !mc.isWindowActive()) { pause("Paused while a screen is open or the game is unfocused", true); return; }
            if (dev.voidware.modules.movement.Freecam.camera() != null) { pause("Paused: disable Freecam before resuming", false); return; }
            if (grace > 0) { grace--; return; }
            if (!bot().getMineProcess().isActive() && !bot().getBuilderProcess().isActive()) {
                cancel(); tell("Job ended — finished or no reachable targets; check Baritone's chat details");
            }
        } else if (screenPaused && mc.screen == null && !mc.isPaused() && mc.isWindowActive()) resume();
    }

    @Override protected void onDisable() { cancel(); }
    private void tell(String text) {
        status = text;
        var player = Minecraft.getInstance().player;
        if (player != null) player.displayClientMessage(Component.literal("[VoidWare] " + text), false);
    }
}
