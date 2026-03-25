package com.arctic.yourmod.client;

import com.arctic.yourmod.HitboxExpanderConfig;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class HitboxExpanderWorldRenderer {

    private HitboxExpanderWorldRenderer() {
    }

    public static void register() {
        // Use world pass buffers so lines render with the scene (LAST + immediate.draw was unreliable).
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!HitboxExpanderConfig.isEnabled() || !ClientModuleGate.effectsEnabled()) {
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
            int color = HitboxExpanderConfig.getHitboxColorArgb();
            float a = ((color >> 24) & 0xFF) / 255f;
            float r = ((color >> 16) & 0xFF) / 255f;
            float g = ((color >> 8) & 0xFF) / 255f;
            float b = (color & 0xFF) / 255f;
            Vec3d camPos = context.camera().getPos();
            VertexConsumer buffer = consumers.getBuffer(RenderLayer.getLines());

            matrices.push();
            try {
                matrices.translate(-camPos.x, -camPos.y, -camPos.z);

                Vec3d center = client.player.getPos();
                Box search = new Box(
                        center.x - 128.0, center.y - 128.0, center.z - 128.0,
                        center.x + 128.0, center.y + 128.0, center.z + 128.0
                );

                try {
                    for (PlayerEntity target : client.world.getEntitiesByType(EntityType.PLAYER, search, e -> true)) {
                        if (!target.isAlive() || target == client.player) {
                            continue;
                        }
                        try {
                            Box box = target.getBoundingBox();
                            if (!boxIsFinite(box)) {
                                continue;
                            }
                            VertexRendering.drawBox(matrices, buffer, box, r, g, b, a);
                        } catch (RuntimeException ignored) {
                        }
                    }
                } catch (RuntimeException ignored) {
                }
            } finally {
                matrices.pop();
            }
        });
    }

    private static boolean boxIsFinite(Box box) {
        double minX = box.minX;
        double minY = box.minY;
        double minZ = box.minZ;
        double maxX = box.maxX;
        double maxY = box.maxY;
        double maxZ = box.maxZ;
        return Double.isFinite(minX) && Double.isFinite(minY) && Double.isFinite(minZ)
                && Double.isFinite(maxX) && Double.isFinite(maxY) && Double.isFinite(maxZ)
                && minX <= maxX && minY <= maxY && minZ <= maxZ;
    }
}
