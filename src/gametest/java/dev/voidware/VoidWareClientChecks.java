package dev.voidware;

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
        context.runOnClient(mc -> mc.setScreen(dev.voidware.gui.ModMenuIntegration.modsScreen(mc.screen)));
        context.waitForScreen(com.terraformersmc.modmenu.gui.ModsScreen.class);
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        context.waitForScreen(VoidTitleScreen.class);
        context.getInput().pressKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
        context.waitForScreen(ClickGuiScreen.class);
        assertControlsVisible(context);
        context.takeScreenshot("voidware-modules");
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
                player.level().setWeatherParameters(0, 6000, true, false);
                var pig = net.minecraft.world.entity.EntityType.PIG.create(player.level(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                if (pig == null) throw new AssertionError("Test entity creation failed");
                pig.setPos(player.position().add(2, 0, 2));
                player.level().addFreshEntity(pig);
                player.level().setBlockAndUpdate(player.blockPosition().offset(3, 0, 3), net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState());
            });
            context.getInput().pressKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
            context.waitForScreen(ClickGuiScreen.class);
            context.takeScreenshot("voidware-modules-in-world");
            context.getInput().pressKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
            context.waitForScreen(null);
            context.runOnClient(mc -> {
                VoidWareClient.modules().get("speed").setEnabled(true);
                VoidWareClient.modules().get("step").setEnabled(true);
                VoidWareClient.modules().get("fullbright").setEnabled(true);
                VoidWareClient.modules().get("entity_esp").setEnabled(true);
                VoidWareClient.modules().get("tracers").setEnabled(true);
                VoidWareClient.modules().get("storage_esp").setEnabled(true);
                VoidWareClient.modules().get("fly").setEnabled(true);
                VoidWareClient.modules().get("no_fall").setEnabled(true);
                VoidWareClient.modules().get("time_control").setEnabled(true);
                VoidWareClient.modules().get("weather_control").setEnabled(true);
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
                if (player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED)
                        .hasModifier(net.minecraft.resources.Identifier.fromNamespaceAndPath("voidware", "speed")))
                    throw new AssertionError("Speed modifier survived disable");
                if (player.getAbilities().mayfly) throw new AssertionError("Fly permission survived disable");
                if (!player.level().getLevelData().isRaining()) throw new AssertionError("Weather state was not restored on disable");
            });
            context.runOnClient(mc -> VoidWareClient.modules().get("freecam").setEnabled(true));
            context.waitTicks(3);
            context.runOnClient(mc -> {
                if (mc.getCameraEntity() == mc.player) throw new AssertionError("Freecam did not detach camera");
                VoidWareClient.modules().get("freecam").setEnabled(false);
            });
            context.waitTicks(3);
            context.runOnClient(mc -> {
                if (mc.getCameraEntity() != mc.player) throw new AssertionError("Freecam did not restore camera");
            });
        }
    }

    private static void assertControlsVisible(ClientGameTestContext context) {
        context.runOnClient(mc -> {
            if (mc.screen == null) throw new AssertionError("Expected a menu screen");
            for (var child : mc.screen.children()) {
                if (child instanceof net.minecraft.client.gui.components.AbstractWidget widget && widget.visible
                        && (widget.getX() < 0 || widget.getY() < 0
                        || widget.getRight() > mc.screen.width || widget.getBottom() > mc.screen.height)) {
                    throw new AssertionError("Control outside window: " + widget.getMessage().getString());
                }
            }
        });
    }
}
