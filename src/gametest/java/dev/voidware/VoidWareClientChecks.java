package dev.voidware;

import static java.util.Objects.requireNonNull;

import dev.voidware.gui.ClickGuiScreen;
import dev.voidware.gui.VoidTitleScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import org.lwjgl.glfw.GLFW;

public final class VoidWareClientChecks implements FabricClientGameTest {
    @Override public void runTest(ClientGameTestContext context) {
        context.waitForScreen(VoidTitleScreen.class);
        // Keep software-rendered CI focused on the nearby chunks used by these checks.
        context.runOnClient(mc -> {
            mc.options.renderDistance().set(2);
            mc.options.simulationDistance().set(5);
        });
        // Tick handlers must tolerate absent world/player state during disconnects and startup.
        context.runOnClient(mc -> VoidWareClient.modules().modules().forEach(dev.voidware.core.Module::tick));
        context.getInput().resizeWindow(1280, 720);
        context.runOnClient(mc -> { mc.options.guiScale().set(2); mc.resizeDisplay(); });
        context.waitTicks(10);
        assertControlsVisible(context);
        context.takeScreenshot("voidware-home");
        context.runOnClient(mc -> mc.setScreen(dev.voidware.gui.ModMenuIntegration.modsScreen(requireNonNull(mc.screen))));
        context.waitForScreen(com.terraformersmc.modmenu.gui.ModsScreen.class);
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        context.waitForScreen(VoidTitleScreen.class);
        context.getInput().pressKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
        context.waitForScreen(ClickGuiScreen.class);
        assertControlsVisible(context);
        context.takeScreenshot("voidware-modules");
        // Reproduce the user's high GUI scale: the menu must retain all categories and two columns.
        context.runOnClient(mc -> { mc.options.guiScale().set(4); mc.resizeDisplay(); });
        context.waitTicks(3);
        assertControlsVisible(context);
        context.runOnClient(mc -> {
            var screen = requireNonNull(mc.screen);
            long categories = screen.children().stream().filter(w -> w instanceof dev.voidware.gui.Theme.NavigationButton).count();
            if (categories != 7) throw new AssertionError("GUI scale hid categories: " + categories);
            var buttons = screen.children().stream().filter(w -> w instanceof dev.voidware.gui.Theme.Toggle)
                    .map(w -> (dev.voidware.gui.Theme.Toggle) w).toList();
            if (buttons.size() < 4 || buttons.get(0).getY() != buttons.get(1).getY())
                throw new AssertionError("Menu lost two-column layout");
            var toggle = buttons.stream().filter(button -> button.getMessage().getString().startsWith("Attack Cooldown")).findFirst().orElseThrow();
            double scale = Math.clamp(mc.getWindow().getHeight() / 480.0, 1, 2) / mc.getWindow().getGuiScale();
            boolean before = requireNonNull(VoidWareClient.modules().get("attack_cooldown")).enabled();
            var event = new net.minecraft.client.input.MouseButtonEvent((toggle.getX() + 8) * scale,
                    (toggle.getY() + 8) * scale, new net.minecraft.client.input.MouseButtonInfo(0, 0));
            screen.mouseClicked(event, false);
            screen.mouseReleased(event);
            if (before == requireNonNull(VoidWareClient.modules().get("attack_cooldown")).enabled())
                throw new AssertionError("Scaled toggle hit target missed");
            screen.mouseClicked(event, false);
            screen.mouseReleased(event);
        });
        context.takeScreenshot("voidware-modules-high-gui-scale");
        context.getInput().setCursorPos(400, 250);
        context.waitTicks(2);
        context.takeScreenshot("voidware-menu-tooltip");
        context.getInput().setCursorPos(0, 0);
        context.runOnClient(mc -> { mc.options.guiScale().set(2); mc.resizeDisplay(); });

        context.getInput().pressKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
        context.waitForScreen(VoidTitleScreen.class);
        context.getInput().resizeWindow(854, 480);
        context.waitTicks(5);
        assertControlsVisible(context);
        context.takeScreenshot("voidware-home-compact");
        context.getInput().pressKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
        context.waitForScreen(ClickGuiScreen.class);
        context.waitTicks(3);
        assertControlsVisible(context);
        context.takeScreenshot("voidware-modules-compact");
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        context.waitForScreen(VoidTitleScreen.class);
        try (var world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                player.getInventory().setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK));
                player.getInventory().setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE));
                var worn = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_PICKAXE);
                worn.setDamageValue(worn.getMaxDamage() - 2);
                player.getInventory().setItem(2, worn);
                player.level().setBlockAndUpdate(player.blockPosition().offset(2, 0, 0), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
                player.level().setWeatherParameters(0, 6000, true, false);
                var pig = net.minecraft.world.entity.EntityType.PIG.create(player.level(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                if (pig == null) throw new AssertionError("Test entity creation failed");
                pig.setPos(player.position().add(2, 0, 2));
                player.level().addFreshEntity(pig);
                player.level().setBlockAndUpdate(player.blockPosition().offset(3, 0, 3), net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState());
            });
            context.waitTicks(5);
            context.runOnClient(mc -> {
                var previousHit = mc.hitResult;
                var target = requireNonNull(mc.player).blockPosition().offset(2, 0, 0);
                requireNonNull(mc.player).getInventory().setSelectedSlot(0);
                mc.hitResult = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(target), net.minecraft.core.Direction.UP, target, false);
                mc.options.keyAttack.setDown(true);
                try {
                    requireNonNull(VoidWareClient.modules().get("auto_tool")).tick();
                    if (requireNonNull(mc.player).getInventory().getSelectedSlot() != 1) throw new AssertionError("AutoTool did not select pickaxe for stone");
                } finally {
                    mc.options.keyAttack.setDown(false); mc.hitResult = previousHit;
                    requireNonNull(VoidWareClient.modules().get("auto_tool")).tick();
                }
                if (requireNonNull(mc.player).getInventory().getSelectedSlot() != 0) throw new AssertionError("AutoTool did not restore previous slot");
                if (ClientCommands.execute("bind zoom C") != 1 || requireNonNull(VoidWareClient.modules().get("zoom")).keybind().get() != GLFW.GLFW_KEY_C)
                    throw new AssertionError("Bind command failed");
                if (ClientCommands.execute("bind zoom RIGHT_SHIFT") != 0 || ClientCommands.execute("pitch NaN") != 0)
                    throw new AssertionError("Invalid command arguments accepted");
                ClientCommands.execute("toggle zoom");
                ClientCommands.execute("toggle auto_walk");
            });
            context.waitTicks(3);
            context.runOnClient(mc -> {
                if (!VoidWareClient.active("zoom") || !mc.options.keyUp.isDown()) throw new AssertionError("Utility activation failed");
                ClientCommands.execute("panic");
                if (mc.options.keyUp.isDown() || VoidWareClient.modules().modules().stream().anyMatch(dev.voidware.core.Module::active))
                    throw new AssertionError("Panic did not release movement and modules");
                ClientCommands.execute("reset zoom");
                if (requireNonNull(VoidWareClient.modules().get("zoom")).keybind().get() != -1) throw new AssertionError("Reset did not clear bind");
                requireNonNull(mc.player).setYRot(35); requireNonNull(mc.player).setXRot(12);
                requireNonNull(VoidWareClient.modules().get("rotation_lock")).setEnabled(true);
            });
            context.waitTicks(2);
            context.runOnClient(mc -> { requireNonNull(mc.player).setYRot(80); requireNonNull(mc.player).setXRot(45); });
            context.waitTicks(2);
            context.runOnClient(mc -> {
                if (requireNonNull(mc.player).getYRot() != 35 || requireNonNull(mc.player).getXRot() != 12) throw new AssertionError("Rotation lock failed");
                VoidWareClient.modules().disableAll();
            });
            context.getInput().pressKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
            context.waitForScreen(ClickGuiScreen.class);
            context.takeScreenshot("voidware-modules-in-world");
            context.getInput().pressKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
            context.waitForScreen(null);
            context.runOnClient(mc -> {
                requireNonNull(VoidWareClient.modules().get("speed")).setEnabled(true);
                requireNonNull(VoidWareClient.modules().get("step")).setEnabled(true);
                requireNonNull(VoidWareClient.modules().get("fullbright")).setEnabled(true);
                requireNonNull(VoidWareClient.modules().get("entity_esp")).setEnabled(true);
                requireNonNull(VoidWareClient.modules().get("tracers")).setEnabled(true);
                requireNonNull(VoidWareClient.modules().get("storage_esp")).setEnabled(true);
                requireNonNull(VoidWareClient.modules().get("fly")).setEnabled(true);
                requireNonNull(VoidWareClient.modules().get("no_fall")).setEnabled(true);
                requireNonNull(VoidWareClient.modules().get("time_control")).setEnabled(true);
                requireNonNull(VoidWareClient.modules().get("weather_control")).setEnabled(true);
            });
            context.waitTicks(10);
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                if (player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) <= 0.1)
                    throw new AssertionError("Speed did not change authoritative movement attribute");
                if (player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT) < 1.0)
                    throw new AssertionError("Step did not change authoritative step height");
                if (!player.getAbilities().mayfly) throw new AssertionError("Fly did not grant flight");
                float health = player.getHealth();
                player.causeFallDamage(12, 1, player.damageSources().fall());
                if (player.getHealth() != health) throw new AssertionError("NoFall did not prevent fall damage");
                if (Math.abs(player.level().getDayTime() % 24000 - 6000) > 20) throw new AssertionError("TimeControl did not change time");
                if (player.level().getLevelData().isRaining()) throw new AssertionError("WeatherControl did not clear rain");
            });
            context.takeScreenshot("voidware-world-overlays");
            context.runOnClient(mc -> VoidWareClient.modules().disableAll());
            context.waitTicks(5);
            world.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                if (requireNonNull(player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED))
                        .hasModifier(net.minecraft.resources.Identifier.fromNamespaceAndPath("voidware", "speed")))
                    throw new AssertionError("Speed modifier survived disable");
                if (player.getAbilities().mayfly) throw new AssertionError("Fly permission survived disable");
                if (!player.level().getLevelData().isRaining()) throw new AssertionError("Weather state was not restored on disable");
            });
            context.runOnClient(mc -> requireNonNull(VoidWareClient.modules().get("freecam")).setEnabled(true));
            context.waitTicks(3);
            context.runOnClient(mc -> {
                if (mc.getCameraEntity() == requireNonNull(mc.player)) throw new AssertionError("Freecam did not detach camera");
                requireNonNull(VoidWareClient.modules().get("freecam")).setEnabled(false);
            });
            context.waitTicks(3);
            context.runOnClient(mc -> {
                if (mc.getCameraEntity() != requireNonNull(mc.player)) throw new AssertionError("Freecam did not restore camera");
            });
        }
        FeatureExpansionChecks.run(context);
        MiningChecks.run(context);
    }

    private static void assertControlsVisible(ClientGameTestContext context) {
        context.runOnClient(mc -> {
            if (mc.screen == null) throw new AssertionError("Expected a menu screen");
            for (var child : requireNonNull(mc.screen).children()) {
                if (child instanceof net.minecraft.client.gui.components.AbstractWidget widget && widget.visible
                        && (widget.getX() < 0 || widget.getY() < 0
                        || widget.getRight() > requireNonNull(mc.screen).width || widget.getBottom() > requireNonNull(mc.screen).height)) {
                    throw new AssertionError("Control outside window: " + widget.getMessage().getString());
                }
            }
        });
    }
}
