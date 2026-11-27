package dev.voidware.render;

import dev.voidware.modules.render.StorageESP;
import dev.voidware.modules.render.Tracers;
import java.util.ArrayList;
import java.util.List;
import static java.util.Objects.requireNonNull;
import org.jspecify.annotations.NonNull;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

/** Extract immutable positions before drawing; never traverse a live world in the draw callback. */
public final class WorldOverlays {
    private record Frame(List<@NonNull Vec3> targets, List<@NonNull Vec3> storage, Vec3 forward, int lineColor, int boxColor) { }
    private volatile Frame frame = new Frame(requireNonNull(List.of()), requireNonNull(List.of()), Vec3.ZERO, 0, 0);

    public WorldOverlays(Tracers tracers, StorageESP storage) {
        WorldRenderEvents.END_EXTRACTION.register(context -> {
            var mc = Minecraft.getInstance();
            var player = mc.player;
            var targets = new ArrayList<@NonNull Vec3>();
            var boxes = new ArrayList<@NonNull Vec3>();
            Vec3 camera = context.camera().position();
            if (player != null && tracers.active()) {
                double range = tracers.range.get();
                for (var entity : context.world().entitiesForRendering()) {
                    if (targets.size() >= 256) break;
                    if (entity instanceof LivingEntity && entity != player && entity.isAlive()
                            && entity.distanceToSqr(player) <= range * range) {
                        targets.add(entity.position().add(0, entity.getBbHeight() / 2.0, 0).subtract(camera));
                    }
                }
            }
            if (player != null && storage.active()) {
                int cx = player.blockPosition().getX() >> 4;
                int cz = player.blockPosition().getZ() >> 4;
                for (int x = cx - 2; x <= cx + 2; x++) for (int z = cz - 2; z <= cz + 2; z++) {
                    var chunk = context.world().getChunkSource().getChunk(x, z, ChunkStatus.FULL, false);
                    if (chunk == null) continue;
                    for (var blockEntity : chunk.getBlockEntities().values()) {
                        if (boxes.size() >= 256) break;
                        if ((blockEntity instanceof Container || blockEntity instanceof EnderChestBlockEntity)
                                && blockEntity.getBlockPos().distSqr(player.blockPosition()) <= 1024) {
                            boxes.add(Vec3.atLowerCornerOf(blockEntity.getBlockPos()).subtract(camera));
                        }
                    }
                }
            }
            var direction = new org.joml.Vector3f(0, 0, -1).rotate(context.camera().rotation()).mul(0.5F);
            frame = new Frame(requireNonNull(List.copyOf(targets)), requireNonNull(List.copyOf(boxes)), new Vec3(direction.x, direction.y, direction.z), tracers.color.get(), storage.color.get());
        });
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> {
            var current = frame;
            if (current.targets().isEmpty() && current.storage().isEmpty()) return;
            var consumer = context.consumers().getBuffer(RenderTypes.lines());
            var pose = context.matrices().last();
            for (var target : current.targets()) {
                var from = current.forward();
                var normal = target.subtract(from).normalize();
                consumer.addVertex(pose, (float) from.x, (float) from.y, (float) from.z).setColor(current.lineColor())
                        .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z).setLineWidth(1.5F);
                consumer.addVertex(pose, (float) target.x, (float) target.y, (float) target.z).setColor(current.lineColor())
                        .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z).setLineWidth(1.5F);
            }
            for (var pos : current.storage()) ShapeRenderer.renderShape(context.matrices(), consumer, Shapes.block(), pos.x, pos.y, pos.z, current.boxColor(), 1.5F);
        });
    }
}
