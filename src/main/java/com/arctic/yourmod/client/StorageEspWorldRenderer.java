package com.arctic.yourmod.client;

import com.arctic.yourmod.StorageEspConfig;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.TrappedChestBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.WorldChunk;

import java.util.Map;

public final class StorageEspWorldRenderer {

    private StorageEspWorldRenderer() {
    }

    public static void register() {
        WorldRenderEvents.LAST.register(StorageEspWorldRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        if (!StorageEspConfig.isEnabled() || !ClientModuleGate.effectsEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (!WorldRenderSafety.worldEffectsSafe(client)) {
            return;
        }
        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();
        if (matrices == null || consumers == null) {
            return;
        }
        Vec3d camPos = context.camera().getPos();
        int maxDist = StorageEspConfig.getMaxDistanceBlocks();
        double maxDistSq = (double) maxDist * maxDist;

        int alpha = StorageEspConfig.getAlpha();
        int rgb = StorageEspConfig.getBoxColorArgb() & 0xFFFFFF;
        float r = ((rgb >> 16) & 0xFF) / 255f;
        float g = ((rgb >> 8) & 0xFF) / 255f;
        float b = (rgb & 0xFF) / 255f;
        float a = alpha / 255f;

        VertexConsumer fill = consumers.getBuffer(StorageEspRenderLayers.FILLED);
        VertexConsumer lines = consumers.getBuffer(StorageEspRenderLayers.LINES);

        matrices.push();
        try {
            matrices.translate(-camPos.x, -camPos.y, -camPos.z);

            ChunkPos center = client.player.getChunkPos();
            int viewDist = client.options.getViewDistance().getValue();
            int chunkRadius = Math.min(viewDist, Math.max(2, (maxDist / 16) + 2));
            for (int dx = -chunkRadius; dx <= chunkRadius; dx++) {
                for (int dz = -chunkRadius; dz <= chunkRadius; dz++) {
                    int cx = center.x + dx;
                    int cz = center.z + dz;
                    final WorldChunk wc;
                    try {
                        Chunk chunk = client.world.getChunk(cx, cz);
                        if (!(chunk instanceof WorldChunk w)) {
                            continue;
                        }
                        wc = w;
                    } catch (RuntimeException ignored) {
                        continue;
                    }
                    for (Map.Entry<BlockPos, BlockEntity> entry : wc.getBlockEntities().entrySet()) {
                        BlockPos pos = entry.getKey();
                        BlockEntity be = entry.getValue();
                        if (be == null || !isTrackedStorage(be)) {
                            continue;
                        }
                        Vec3d centerPos = Vec3d.ofCenter(pos);
                        if (camPos.squaredDistanceTo(centerPos) > maxDistSq) {
                            continue;
                        }

                        double x0 = pos.getX();
                        double y0 = pos.getY();
                        double z0 = pos.getZ();
                        double x1 = pos.getX() + 1.0;
                        double y1 = pos.getY() + 1.0;
                        double z1 = pos.getZ() + 1.0;

                        EspGeometry.drawFilledBox(matrices, fill, x0, y0, z0, x1, y1, z1, r, g, b, a);
                        VertexRendering.drawBox(matrices, lines, new Box(x0, y0, z0, x1, y1, z1), r, g, b, 1f);
                    }
                }
            }
        } finally {
            matrices.pop();
        }
    }

    private static boolean isTrackedStorage(BlockEntity be) {
        return be instanceof ChestBlockEntity
                || be instanceof TrappedChestBlockEntity
                || be instanceof EnderChestBlockEntity
                || be instanceof MobSpawnerBlockEntity
                || be instanceof ShulkerBoxBlockEntity
                || be instanceof FurnaceBlockEntity
                || be instanceof BarrelBlockEntity
                || be instanceof EnchantingTableBlockEntity;
    }
}
