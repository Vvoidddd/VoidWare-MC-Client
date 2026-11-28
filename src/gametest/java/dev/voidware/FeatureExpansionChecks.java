package dev.voidware;

import static java.util.Objects.requireNonNull;

import dev.voidware.mixin.gameplay.FishingHookAccessor;
import dev.voidware.mixin.gameplay.FoodDataAccessor;
import dev.voidware.mixin.gameplay.JumpDelayAccessor;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Runs actual inventory, input and item interactions in a disposable integrated world. */
final class FeatureExpansionChecks {
    private FeatureExpansionChecks() { }
    private static void enabled(@org.jspecify.annotations.NonNull String... ids) {
        VoidWareClient.modules().disableAll();
        for (String id : ids) requireNonNull(VoidWareClient.modules().get(id)).setEnabled(true);
    }
    // Mojang's DataComponents fields have legacy, unannotated generic type arguments.
    @org.jspecify.annotations.NullUnmarked
    private static void nameItem(ItemStack stack) {
        stack.<Component>set(DataComponents.CUSTOM_NAME, Component.literal("Keep this name"));
    }
    static void run(ClientGameTestContext context) {
        var world = context.worldBuilder().create(); // NOPMD CloseResource - finally closes only if the tested disconnect has not already closed it.
        try {
            world.getClientWorld().waitForChunksRender();
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
                    player.level().setBlockAndUpdate(new BlockPos(x, 79, z), Blocks.STONE.defaultBlockState());
                    for (int y = 80; y <= 84; y++) player.level().setBlockAndUpdate(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                }
                player.teleportTo(.5, 80, .5);
                player.getInventory().clearContent();
                player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
                player.getInventory().setItem(9, new ItemStack(Items.DIAMOND_HELMET));
                player.getInventory().setItem(2, new ItemStack(Items.STONE, 4));
                player.getInventory().setItem(10, new ItemStack(Items.STONE, 20));
                player.getInventory().setItem(11, new ItemStack(Items.DIRT, 3));
                player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 100));
                player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100));
                player.getFoodData().setFoodLevel(17);
                player.getFoodData().addExhaustion(3);
                player.inventoryMenu.broadcastChanges();
            });
            context.waitTicks(5);
            context.runOnClient(mc -> enabled("auto_armor", "hotbar_replenish", "anti_levitation", "anti_hunger"));
            context.waitTicks(15);
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                if (!player.getItemBySlot(EquipmentSlot.HEAD).is(Items.DIAMOND_HELMET)) throw new AssertionError("AutoArmor did not equip upgrade");
                if (player.getInventory().getItem(2).getCount() != 24) throw new AssertionError("Hotbar stack was not replenished");
                int count = player.getItemBySlot(EquipmentSlot.HEAD).getCount();
                for (int slot = 0; slot < 36; slot++) count += player.getInventory().getItem(slot).getCount();
                if (count != 29) throw new AssertionError("Inventory automation lost or duplicated items: " + count);
                if (player.hasEffect(MobEffects.LEVITATION) || !player.hasEffect(MobEffects.GLOWING)) throw new AssertionError("AntiLevitation changed the wrong effects");
                if (((FoodDataAccessor) player.getFoodData()).voidware$exhaustion() != 0 || player.getFoodData().getFoodLevel() != 17)
                    throw new AssertionError("AntiHunger did not preserve hunger while clearing exhaustion");
            });
            context.runOnClient(mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(requireNonNull(mc.player))));
            world.getServer().runOnServer(server -> server.getPlayerList().getPlayers().getFirst()
                    .getInventory().setItem(12, new ItemStack(Items.NETHERITE_HELMET)));
            context.waitTicks(10);
            world.getServer().runOnServer(server -> {
                if (!server.getPlayerList().getPlayers().getFirst().getItemBySlot(EquipmentSlot.HEAD).is(Items.DIAMOND_HELMET))
                    throw new AssertionError("AutoArmor modified an open inventory");
            });
            context.runOnClient(mc -> { mc.setScreen(null); enabled("auto_sorter"); });
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                player.getInventory().clearContent();
                player.getInventory().setItem(0, new ItemStack(Items.STICK));
                player.getInventory().setItem(9, new ItemStack(Items.STONE, 12));
                player.getInventory().setItem(10, new ItemStack(Items.DIRT, 3));
                var named = new ItemStack(Items.APPLE, 5);
                nameItem(named);
                player.getInventory().setItem(11, named);
            });
            context.waitTicks(25);
            world.getServer().runOnServer(server -> {
                var inventory = server.getPlayerList().getPlayers().getFirst().getInventory();
                if (!inventory.getItem(0).is(Items.STICK) || !inventory.getItem(9).is(Items.APPLE)
                        || !inventory.getItem(9).getHoverName().getString().equals("Keep this name")) throw new AssertionError("Sorter changed hotbar or item components");
                int count = 0;
                for (int slot = 0; slot < 36; slot++) count += inventory.getItem(slot).getCount();
                if (count != 21) throw new AssertionError("Sorter lost or duplicated items");
            });
            context.runOnClient(mc -> enabled("no_jump_delay", "auto_mine"));
            context.waitTicks(2);
            context.runOnClient(mc -> {
                ((JumpDelayAccessor) requireNonNull(mc.player)).voidware$jumpDelay(10);
                requireNonNull(VoidWareClient.modules().get("no_jump_delay")).tick();
                if (((JumpDelayAccessor) requireNonNull(mc.player)).voidware$jumpDelay() != 0) throw new AssertionError("Jump delay did not reset");
                var previous = mc.hitResult;
                mc.hitResult = new net.minecraft.world.phys.BlockHitResult(requireNonNull(mc.player).position(), net.minecraft.core.Direction.UP, new BlockPos(0, 79, 0), false);
                requireNonNull(VoidWareClient.modules().get("auto_mine")).tick();
                if (!mc.options.keyAttack.isDown()) throw new AssertionError("AutoMine did not hold attack");
                enabled(); mc.hitResult = previous;
                if (mc.options.keyAttack.isDown()) throw new AssertionError("AutoMine left attack held");
                if (ClientCommands.execute("vclip NaN") != 0 || ClientCommands.execute("hclip 9999") != 0
                        || ClientCommands.execute("notify test notification") != 1) throw new AssertionError("Command validation failed");
            });
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                player.teleportTo(.5, 80, .5);
                player.getInventory().setItem(0, new ItemStack(Items.FISHING_ROD));
                player.getInventory().setSelectedSlot(0);
                player.inventoryMenu.broadcastChanges();
            });
            context.waitTicks(5);
            context.runOnClient(mc -> enabled("auto_fish"));
            context.waitTicks(22);
            context.runOnClient(mc -> {
                if (requireNonNull(mc.player).fishing == null) throw new AssertionError("AutoFish did not cast");
                ((FishingHookAccessor) requireNonNull(requireNonNull(mc.player).fishing)).voidware$biting(true);
            });
            context.waitTicks(4);
            context.runOnClient(mc -> {
                if (requireNonNull(mc.player).fishing != null) throw new AssertionError("AutoFish did not reel in after bite");
                enabled();
            });
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                player.getInventory().setItem(0, new ItemStack(Items.BOW));
                player.getInventory().setItem(1, new ItemStack(Items.ARROW, 10));
                player.inventoryMenu.broadcastChanges();
            });
            context.waitTicks(5);
            context.runOnClient(mc -> { requireNonNull(mc.player).setXRot(-30); enabled("bow_spam"); });
            context.waitTicks(25);
            context.runOnClient(mc -> {
                enabled();
                if (mc.options.keyUse.isDown()) throw new AssertionError("BowSpam left Use held");
            });
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                if (player.getInventory().getItem(1).getCount() >= 10 || player.getInventory().getItem(0).getDamageValue() == 0)
                    throw new AssertionError("BowSpam did not shoot normal arrows");
                player.getInventory().setItem(0, new ItemStack(Items.SHEARS));
                var sheep = EntityType.SHEEP.create(player.level(), EntitySpawnReason.COMMAND);
                if (sheep == null) throw new AssertionError("Sheep creation failed");
                sheep.setPos(1.5, 80, 1.5); sheep.setNoAi(true); player.level().addFreshEntity(sheep);
                player.inventoryMenu.broadcastChanges();
            });
            context.waitTicks(5);
            context.runOnClient(mc -> enabled("auto_shear"));
            context.waitTicks(12);
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                if (player.level().getEntitiesOfClass(Sheep.class, player.getBoundingBox().inflate(4)).stream().noneMatch(Sheep::isSheared))
                    throw new AssertionError("AutoShear did not shear sheep");
                // Shearing drops wool: a pickup into slot 0 would invalidate AutoMount's empty-hand precondition.
                player.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, player.getBoundingBox().inflate(8))
                        .forEach(net.minecraft.world.entity.Entity::discard);
                player.getInventory().setItem(0, ItemStack.EMPTY);
                var boat = EntityType.OAK_BOAT.create(player.level(), EntitySpawnReason.COMMAND);
                if (boat == null) throw new AssertionError("Boat creation failed");
                boat.setPos(1.5, 80, -.5); player.level().addFreshEntity(boat);
            });
            context.runOnClient(mc -> enabled("auto_mount"));
            context.waitFor(mc -> mc.player != null && requireNonNull(mc.player).isPassenger());
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                if (!player.isPassenger()) throw new AssertionError("AutoMount did not enter boat");
                player.stopRiding();
                player.teleportTo(.5, 80, .5);
                player.getInventory().setItem(0, new ItemStack(Items.EXPERIENCE_BOTTLE, 4));
                player.inventoryMenu.broadcastChanges();
            });
            context.waitTicks(5);
            context.runOnClient(mc -> enabled("auto_exp"));
            context.waitTicks(12);
            world.getServer().runOnServer(server -> {
                if (server.getPlayerList().getPlayers().getFirst().getInventory().getItem(0).getCount() >= 4)
                    throw new AssertionError("AutoEXP did not use bottles");
            });
            context.runOnClient(mc -> enabled());
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                player.getInventory().clearContent();
                player.getInventory().setItem(0, new ItemStack(Items.DIRT, 8));
                player.getInventory().setItem(9, new ItemStack(Items.DIRT, 12));
                var named = new ItemStack(Items.DIRT, 3); nameItem(named);
                player.getInventory().setItem(10, named);
                player.getInventory().setItem(11, new ItemStack(Items.DIAMOND));
                player.inventoryMenu.broadcastChanges();
            });
            context.runOnClient(mc -> enabled("inventory_cleaner"));
            context.waitTicks(10);
            world.getServer().runOnServer(server -> {
                if (server.getPlayerList().getPlayers().getFirst().getInventory().getItem(9).getCount() != 12)
                    throw new AssertionError("Empty cleaner list dropped items");
            });
            context.runOnClient(mc -> {
                var cleaner = requireNonNull(VoidWareClient.modules().get("inventory_cleaner"));
                ((dev.voidware.setting.StringSetting) requireNonNull(cleaner.settings().getFirst())).set("dirt");
                mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(requireNonNull(mc.player)));
            });
            context.waitTicks(10);
            world.getServer().runOnServer(server -> {
                if (server.getPlayerList().getPlayers().getFirst().getInventory().getItem(9).getCount() != 12)
                    throw new AssertionError("Cleaner modified an open inventory");
            });
            context.runOnClient(mc -> mc.setScreen(null));
            context.waitTicks(10);
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                var inventory = player.getInventory();
                if (!inventory.getItem(9).isEmpty() || inventory.getItem(0).getCount() != 8
                        || inventory.getItem(10).getCount() != 3 || !inventory.getItem(11).is(Items.DIAMOND))
                    throw new AssertionError("Cleaner changed protected or unlisted items");
                int dropped = player.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                        player.getBoundingBox().inflate(8)).stream().filter(e -> e.getItem().is(Items.DIRT))
                        .mapToInt(e -> e.getItem().getCount()).sum();
                if (dropped != 12) throw new AssertionError("Cleaner erased or duplicated dropped items: " + dropped);
            });
            context.runOnClient(mc -> {
                enabled();
                ((dev.voidware.setting.StringSetting) requireNonNull(requireNonNull(VoidWareClient.modules().get("inventory_cleaner")).settings().getFirst())).set("");
            });
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                player.getInventory().clearContent();
                player.getInventory().setItem(0, new ItemStack(Items.STICK));
                player.getInventory().setItem(9, new ItemStack(Items.DIAMOND_PICKAXE));
                player.inventoryMenu.broadcastChanges();
            });
            context.waitTicks(5);
            context.runOnClient(mc -> {
                var tool = requireNonNull(VoidWareClient.modules().get("auto_tool"));
                ((dev.voidware.setting.BooleanSetting) requireNonNull(tool.settings().getFirst())).set(true);
                requireNonNull(mc.player).getInventory().setSelectedSlot(0);
                var previous = mc.hitResult;
                mc.hitResult = new net.minecraft.world.phys.BlockHitResult(requireNonNull(mc.player).position(), net.minecraft.core.Direction.UP, new BlockPos(0, 79, 0), false);
                mc.options.keyAttack.setDown(true);
                try { tool.tick(); }
                finally { mc.options.keyAttack.setDown(false); mc.hitResult = previous; tool.tick(); }
                ((dev.voidware.setting.BooleanSetting) requireNonNull(tool.settings().getFirst())).set(false);
            });
            context.waitTicks(5);
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                if (!player.getInventory().getItem(0).is(Items.DIAMOND_PICKAXE) || !player.getInventory().getItem(9).is(Items.STICK))
                    throw new AssertionError("AutoTool inventory swap lost items or failed to synchronize");
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200));
                player.setHealth(4);
            });
            // Health and absorption use separate packets; enable only after both fixture values arrive.
            context.waitFor(mc -> requireNonNull(mc.player).getHealth() == 4 && requireNonNull(mc.player).getAbsorptionAmount() == 4);
            context.runOnClient(mc -> enabled("auto_disconnect"));
            context.waitTicks(10);
            context.runOnClient(mc -> { if (mc.level == null) throw new AssertionError("AutoDisconnect ignored absorption"); });
            world.getServer().runOnServer(server -> server.getPlayerList().getPlayers().getFirst().removeEffect(MobEffects.ABSORPTION));
            context.waitFor(mc -> mc.level == null && mc.screen instanceof dev.voidware.gui.VoidTitleScreen, 2000);
            context.runOnClient(mc -> {
                if (requireNonNull(VoidWareClient.modules().get("auto_disconnect")).enabled()) throw new AssertionError("AutoDisconnect remained enabled");
            });
        } finally {
            // Fabric close() requires a connected world; these checks deliberately disconnect it.
            if (context.computeOnClient(mc -> mc.level != null)) world.close();
        }
    }
}
