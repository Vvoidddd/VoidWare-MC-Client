package dev.voidware;

import static java.util.Objects.requireNonNull;

import baritone.api.BaritoneAPI;
import dev.voidware.modules.world.MineBot;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Exercises the real bundled pathfinder and vanilla Survival interactions, not a fake engine. */
final class MiningChecks {
    private MiningChecks() { }
    static void run(ClientGameTestContext context) {
        try (var world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                for (int x = -10; x <= 20; x++) for (int z = -10; z <= 10; z++) {
                    player.level().setBlockAndUpdate(new BlockPos(x, 79, z), Blocks.BEDROCK.defaultBlockState());
                    for (int y = 80; y <= 90; y++) player.level().setBlockAndUpdate(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                }
                player.teleportTo(.5, 80, .5);
                player.getInventory().clearContent();
                player.getInventory().setItem(9, new ItemStack(Items.DIAMOND_PICKAXE));
                player.getInventory().setItem(1, new ItemStack(Items.DIAMOND_SHOVEL));
                player.getInventory().setItem(2, new ItemStack(Items.COBBLESTONE, 64));
                player.getInventory().setSelectedSlot(8);
                player.level().setBlockAndUpdate(new BlockPos(10, 80, 0), Blocks.COAL_ORE.defaultBlockState());
                player.inventoryMenu.broadcastChanges();
            });
            context.waitTicks(10);
            context.runOnClient(mc -> {
                VoidWareClient.openGui();
                requireNonNull(mc.screen).children().stream().filter(w -> w instanceof net.minecraft.client.gui.components.EditBox)
                        .map(w -> (net.minecraft.client.gui.components.EditBox) w).findFirst().orElseThrow().setValue("MineBot");
                var button = requireNonNull(mc.screen).children().stream().filter(w -> w instanceof dev.voidware.gui.Theme.Button b && b.getMessage().getString().equals("Settings"))
                        .map(w -> (dev.voidware.gui.Theme.Button) w).findFirst().orElseThrow();
                button.onClick(new net.minecraft.client.input.MouseButtonEvent(0, 0, new net.minecraft.client.input.MouseButtonInfo(0, 0)), false);
            });
            context.waitTicks(2);
            context.takeScreenshot("voidware-minebot");
            context.runOnClient(mc -> mc.setScreen(null));
            context.runOnClient(mc -> {
                VoidWareClient.modules().disableAll();
                // A server-side inventory edit does not synchronize the selected hotbar index.
                requireNonNull(mc.player).getInventory().setSelectedSlot(8);
                requireNonNull(mc.gameMode).tick();
                if (MineBot.parseTargets("coal").length != 2) throw new AssertionError("Coal alias misses deepslate");
                if (ClientCommands.execute("mine not_a_block") != 0) throw new AssertionError("Unknown block accepted");
                if (ClientCommands.execute("mine bedrock") != 0) throw new AssertionError("Unbreakable target accepted");
                if (ClientCommands.execute("quarry start") != 0) throw new AssertionError("Unselected quarry started");
                if (MineBot.volume(new BlockPos(4, 81, 4), new BlockPos(3, 80, 3)) != 8) throw new AssertionError("Quarry bounds");
                try { MineBot.volume(BlockPos.ZERO, new BlockPos(Integer.MAX_VALUE, 1, 1)); throw new AssertionError("Unbounded quarry accepted"); }
                catch (IllegalArgumentException expected) { }
                if (ClientCommands.execute("mine coal") != 1 || !VoidWareClient.miner().running()) throw new AssertionError("Mining did not start");
            });
            context.waitFor(mc -> requireNonNull(mc.level).getBlockState(new BlockPos(10, 80, 0)).isAir()
                    && requireNonNull(mc.player).getInventory().contains(new ItemStack(Items.COAL)), 1000);
            context.runOnClient(mc -> {
                VoidWareClient.miner().pause();
                if (VoidWareClient.miner().running() || BaritoneAPI.getProvider().getPrimaryBaritone().getMineProcess().isActive()) throw new AssertionError("Pause left miner active");
                VoidWareClient.miner().cancel();
            });
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                if (!player.getInventory().contains(stack -> stack.is(Items.DIAMOND_PICKAXE) && stack.getDamageValue() > 0)) throw new AssertionError("Automatic pickaxe did not consume durability");
                player.teleportTo(.5, 80, .5);
                for (int x = 3; x <= 4; x++) for (int y = 80; y <= 81; y++) for (int z = 3; z <= 4; z++)
                    player.level().setBlockAndUpdate(new BlockPos(x, y, z), Blocks.STONE.defaultBlockState());
                player.level().setBlockAndUpdate(new BlockPos(5, 80, 3), Blocks.GOLD_BLOCK.defaultBlockState());
            });
            context.waitTicks(5);
            context.runOnClient(mc -> VoidWareClient.miner().beginSelection());
            context.getInput().holdShift();
            context.waitTicks(1);
            context.runOnClient(mc -> select(requireNonNull(mc), new BlockPos(3, 80, 3)));
            context.waitTicks(1);
            context.runOnClient(mc -> select(requireNonNull(mc), new BlockPos(4, 81, 4)));
            context.getInput().releaseShift();
            context.runOnClient(mc -> {
                var miner = VoidWareClient.miner();
                if (miner.selecting() || BaritoneAPI.getProvider().getPrimaryBaritone().getSelectionManager().getSelections().length != 1) throw new AssertionError("Selection outline missing");
                miner.startQuarry();
            });
            context.waitFor(mc -> {
                for (int x = 3; x <= 4; x++) for (int y = 80; y <= 81; y++) for (int z = 3; z <= 4; z++)
                    if (!requireNonNull(mc.level).getBlockState(new BlockPos(x, y, z)).isAir()) return false;
                return true;
            }, 1000);
            context.runOnClient(mc -> VoidWareClient.miner().cancel());
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                if (!player.level().getBlockState(new BlockPos(5, 80, 3)).is(Blocks.GOLD_BLOCK)) throw new AssertionError("Quarry changed outside marker");
                player.teleportTo(.5, 80, .5);
                player.level().setBlockAndUpdate(new BlockPos(0, 87, 0), Blocks.COAL_ORE.defaultBlockState());
            });
            context.waitTicks(5);
            context.runOnClient(mc -> VoidWareClient.miner().startMine("coal"));
            context.waitFor(mc -> requireNonNull(mc.level).getBlockState(new BlockPos(0, 87, 0)).isAir(), 1000);
            context.runOnClient(mc -> VoidWareClient.miner().pause());
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                boolean scaffold = false;
                for (int x = -3; x <= 3; x++) for (int y = 80; y <= 86; y++) for (int z = -3; z <= 3; z++)
                    scaffold |= player.level().getBlockState(new BlockPos(x, y, z)).is(Blocks.COBBLESTONE);
                if (!scaffold) throw new AssertionError("No scaffold blocks placed");
                for (int i = 0; i < 36; i++) if (player.getInventory().getItem(i).isEmpty()) player.getInventory().setItem(i, new ItemStack(Items.DIRT, 64));
                player.inventoryMenu.broadcastChanges();
            });
            context.waitTicks(5);
            context.runOnClient(mc -> {
                VoidWareClient.miner().resume();
                if (VoidWareClient.miner().running() || !VoidWareClient.miner().status().contains("inventory full")) throw new AssertionError("Full inventory did not pause");
            });
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                player.getInventory().clearContent(); player.inventoryMenu.broadcastChanges();
            });
            context.waitTicks(5);
            context.runOnClient(mc -> {
                VoidWareClient.miner().resume();
                if (VoidWareClient.miner().running() || !VoidWareClient.miner().status().contains("missing a suitable tool")) throw new AssertionError("Missing tool did not pause");
                VoidWareClient.modules().disableAll();
                if (VoidWareClient.miner().pending()) throw new AssertionError("Panic retained a job");
            });
        }
        context.runOnClient(mc -> {
            if (VoidWareClient.miner().pending() || VoidWareClient.miner().first() != null) throw new AssertionError("World exit retained selection/job");
        });
    }
    private static void select(net.minecraft.client.Minecraft mc, BlockPos pos) {
        var result = net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.invoker().interact(requireNonNull(mc.player), requireNonNull(mc.level),
                net.minecraft.world.InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos), net.minecraft.core.Direction.UP, pos, false));
        if (result != net.minecraft.world.InteractionResult.FAIL) throw new AssertionError("Selection did not consume Shift-right-click");
    }
}
