package dev.voidware.modules.render;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;

public final class Xray extends Module {
    private static final Set<String> EXTRA = java.util.Objects.requireNonNull(Set.of("ancient_debris", "chest", "trapped_chest", "ender_chest", "barrel", "spawner"));
    public Xray() { super("xray", "Xray", "Local ore view. Rebuilds chunk meshes when enabled or disabled.", Category.RENDER, true); }
    public static boolean visible(BlockState state) {
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return path.endsWith("_ore") || EXTRA.contains(path);
    }
    @Override protected void onEnable() { Minecraft.getInstance().levelRenderer.allChanged(); }
    @Override protected void onDisable() { Minecraft.getInstance().levelRenderer.allChanged(); }
}
