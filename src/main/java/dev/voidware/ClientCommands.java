package dev.voidware;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.voidware.core.Module;
import java.io.IOException;
import java.util.Locale;
import java.util.Objects;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/** Local slash commands: Fabric consumes these instead of sending them to the server. */
public final class ClientCommands {
    private static final String HELP = "help modules toggle bind panic coords clear credits openfolder reload reset yaw pitch updates notify deathcoords disconnect shutdown hclip vclip connect send mine quarry";
    private ClientCommands() { }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) -> {
            var root = literal("vw").executes(context -> execute("help"));
            for (String name : HELP.split(" ")) root.then(literal(Objects.requireNonNull(name))
                    .executes(context -> execute(Objects.requireNonNull(name)))
                    .then(argument("arguments", Objects.requireNonNull(StringArgumentType.greedyString()))
                            .executes(context -> execute(name + " " + StringArgumentType.getString(context, "arguments")))));
            var node = dispatcher.register(root);
            dispatcher.register(literal("voidware").redirect(node));
        });
    }

    public static int execute(String input) {
        var mc = Minecraft.getInstance();
        String[] parts = input.strip().split("\\s+", 2);
        String arg = parts.length == 2 ? Objects.requireNonNull(parts[1]) : "";
        try {
            switch (parts[0].toLowerCase(Locale.ROOT)) {
                case "help" -> message("/vw " + HELP.replace(" ", " | "));
                case "mine" -> {
                    var miner = VoidWareClient.miner();
                    switch (arg.toLowerCase(Locale.ROOT)) {
                        case "", "status" -> message(miner.status());
                        case "pause" -> miner.pause();
                        case "resume" -> miner.resume();
                        case "cancel", "stop" -> miner.cancel();
                        default -> miner.startMine(arg);
                    }
                }
                case "quarry" -> {
                    var miner = VoidWareClient.miner();
                    switch (arg.toLowerCase(Locale.ROOT)) {
                        case "select" -> miner.beginSelection();
                        case "start" -> miner.startQuarry();
                        case "pause" -> miner.pause();
                        case "resume" -> miner.resume();
                        case "cancel", "stop" -> miner.cancel();
                        default -> message("/vw quarry select | start | pause | resume | cancel — " + miner.status());
                    }
                }
                case "updates" -> message(java.util.Objects.requireNonNull(dev.voidware.update.AutoUpdater.command(arg)));
                case "notify" -> {
                    if (arg.isBlank() || arg.length() > 256) throw new IllegalArgumentException("Usage: /vw notify <text up to 256 characters>");
                    message(arg);
                }
                case "deathcoords" -> {
                    var player = mc.player;
                    if (player == null) throw new IllegalArgumentException("Join a world first");
                    var death = player.getLastDeathLocation().orElseThrow(() -> new IllegalArgumentException("No death location recorded"));
                    message(death.dimension().identifier() + "  " + death.pos().getX() + " " + death.pos().getY() + " " + death.pos().getZ());
                }
                case "disconnect" -> { VoidWareClient.save(); mc.disconnectFromWorld(Component.literal("VoidWare: disconnect")); }
                case "shutdown" -> { VoidWareClient.save(); mc.stop(); }
                case "send" -> {
                    var player = mc.player;
                    if (player == null || arg.isBlank() || arg.length() > 256) throw new IllegalArgumentException("Usage in a world: /vw send <chat message>");
                    player.connection.sendChat(arg);
                }
                case "connect" -> {
                    if (arg.isBlank() || arg.length() > 255 || arg.chars().anyMatch(Character::isWhitespace))
                        throw new IllegalArgumentException("Usage: /vw connect <host[:port]>");
                    var address = net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(arg);
                    if (address.getHost().isEmpty()) throw new IllegalArgumentException("Invalid server address");
                    VoidWareClient.save();
                    net.minecraft.client.gui.screens.ConnectScreen.startConnecting(new dev.voidware.gui.VoidTitleScreen(), mc, address,
                            new net.minecraft.client.multiplayer.ServerData("VoidWare connection", arg, net.minecraft.client.multiplayer.ServerData.Type.OTHER), false, null);
                }
                case "hclip", "vclip" -> {
                    if (!dev.voidware.world.LocalWorld.allowed(mc)) throw new IllegalArgumentException("Clipping requires a private single-player world");
                    double distance = Double.parseDouble(arg);
                    if (!Double.isFinite(distance) || Math.abs(distance) > 64) throw new IllegalArgumentException("Distance must be finite and within -64..64");
                    boolean vertical = parts[0].equalsIgnoreCase("vclip");
                    dev.voidware.world.LocalWorld.execute(mc, player -> {
                        double yaw = Math.toRadians(player.getYRot());
                        double dx = vertical ? 0 : -Math.sin(yaw) * distance, dy = vertical ? distance : 0, dz = vertical ? 0 : Math.cos(yaw) * distance;
                        var box = player.getBoundingBox().move(dx, dy, dz);
                        if (!player.level().noCollision(player, box) || !player.level().getWorldBorder().isWithinBounds(box)
                                || box.minY < player.level().getMinY() || box.maxY > player.level().getMaxY()) {
                            mc.execute(() -> message("Destination is obstructed or outside the world")); return;
                        }
                        player.teleportTo(player.getX() + dx, player.getY() + dy, player.getZ() + dz);
                    });
                }
                case "modules" -> message(Objects.requireNonNull(String.join(", ", VoidWareClient.modules().modules().stream().map(m -> m.id() + (m.enabled() ? " [on]" : "")).toList())));
                case "toggle" -> { var module = module(arg); module.toggle(); VoidWareClient.save(); message(module.name() + (module.enabled() ? " enabled" : " disabled")); }
                case "bind" -> {
                    String[] binding = arg.split("\\s+", 2);
                    if (binding.length != 2) throw new IllegalArgumentException("Usage: /vw bind <module_id> <key or NONE>");
                    var module = module(Objects.requireNonNull(binding[0]));
                    String key = binding[1].toUpperCase(Locale.ROOT);
                    int code;
                    if (key.equals("NONE")) code = -1;
                    else {
                        try { code = GLFW.class.getField("GLFW_KEY_" + key).getInt(null); }
                        catch (ReflectiveOperationException exception) { throw new IllegalArgumentException("Unknown key: " + key); }
                        if (code <= 0 || code == GLFW.GLFW_KEY_RIGHT_SHIFT || code == GLFW.GLFW_KEY_ESCAPE)
                            throw new IllegalArgumentException("That key is reserved or invalid");
                    }
                    module.keybind().set(code); VoidWareClient.save(); message(module.name() + " bound to " + key);
                }
                case "panic" -> { VoidWareClient.modules().disableAll(); VoidWareClient.save(); message("All modules disabled"); }
                case "coords" -> {
                    var player = mc.player;
                    if (player == null) throw new IllegalArgumentException("Join a world first");
                    message(Objects.requireNonNull(String.format(Locale.ROOT, "XYZ %.2f %.2f %.2f", player.getX(), player.getY(), player.getZ())));
                }
                case "clear" -> mc.gui.getChat().clearMessages(false);
                case "credits" -> message("VoidWare — free and open source. Font: Lato (SIL OFL). github.com/Vvoidddd/VoidWare-MC-Client");
                case "openfolder" -> {
                    var root = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("voidware");
                    java.nio.file.Files.createDirectories(root);
                    net.minecraft.util.Util.getPlatform().openFile(Objects.requireNonNull(root.toFile()));
                }
                case "reload" -> {
                    var profiles = VoidWareClient.profiles();
                    if (profiles == null) throw new IllegalArgumentException("Profiles unavailable; see log");
                    profiles.load(profiles.currentProfile()); message("Profile reloaded");
                }
                case "reset" -> {
                    var module = module(arg); module.setEnabled(false); module.settings().forEach(dev.voidware.setting.Setting::reset);
                    module.keybind().reset(); VoidWareClient.save(); message(module.name() + " reset");
                }
                case "yaw", "pitch" -> {
                    var player = mc.player;
                    if (player == null) throw new IllegalArgumentException("Join a world first");
                    float angle = Float.parseFloat(arg);
                    if (!Float.isFinite(angle) || Math.abs(angle) > 360) throw new IllegalArgumentException("Use a finite angle from -360 to 360");
                    if (parts[0].equalsIgnoreCase("pitch")) player.setXRot(Math.clamp(angle, -90, 90));
                    else player.setYRot(angle);
                }
                default -> throw new IllegalArgumentException("Unknown command; use /vw help");
            }
            return 1;
        } catch (IllegalArgumentException | IOException exception) {
            message("Error: " + exception.getMessage());
            return 0;
        }
    }

    private static Module module(String name) {
        return Objects.requireNonNull(VoidWareClient.modules().modules().stream().filter(m -> m.id().equalsIgnoreCase(name)
                || m.name().equalsIgnoreCase(name)).findFirst().orElseThrow(() -> new IllegalArgumentException("Unknown module; use /vw modules")));
    }
    private static void message(String message) { Minecraft.getInstance().gui.getChat().addMessage(Component.literal("[VoidWare] " + message)); }
}
