package com.arctic.yourmod.client;

import com.arctic.yourmod.PlayerEspConfig;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Player ESP: 3D box, 2D yaw outline, skeleton bones, optional tracers. Line width uses {@link StorageEspRenderLayers#lines(int)} — not GL line width.
 */
public final class PlayerEspWorldRenderer {

    private static final float BOX_SCALE = 0.88f;
    /**
     * The 2D outline thickness uses batched line rendering, and on some versions/sliders it doesn't scale well.
     * We enforce a minimum thickness so it looks right.
     */
    private static final int MIN_EFFECTIVE_LINE_W = 6;

    private PlayerEspWorldRenderer() {
    }

    public static void register() {
        WorldRenderEvents.LAST.register(PlayerEspWorldRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        if (!PlayerEspConfig.isEnabled() || !ClientModuleGate.effectsEnabled()) {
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
        float tickDelta = client.getRenderTickCounter().getTickDelta(true);
        Vec3d camPos = context.camera().getPos();
        float camYaw = context.camera().getYaw();
        float camPitch = context.camera().getPitch();
        // Camera forward vector (world space, normalized).
        float yawRad = (float) Math.toRadians(camYaw);
        float pitchRad = (float) Math.toRadians(camPitch);
        float cosPitch = (float) Math.cos(pitchRad);
        float sinPitch = (float) Math.sin(pitchRad);
        float sinYaw = (float) Math.sin(yawRad);
        float cosYaw = (float) Math.cos(yawRad);
        float camDirX = -sinYaw * cosPitch;
        float camDirY = -sinPitch;
        float camDirZ = cosYaw * cosPitch;
        float camDirLen = (float) Math.sqrt(camDirX * camDirX + camDirY * camDirY + camDirZ * camDirZ);
        if (camDirLen < 1e-5f) {
            camDirLen = 1f;
        }
        camDirX /= camDirLen;
        camDirY /= camDirLen;
        camDirZ /= camDirLen;
        int maxDist = PlayerEspConfig.getMaxDistanceBlocks();
        double maxDistSq = (double) maxDist * maxDist;

        int alpha = PlayerEspConfig.getAlpha();
        int rgb = PlayerEspConfig.getBoxColorArgb() & 0xFFFFFF;
        float r = ((rgb >> 16) & 0xFF) / 255f;
        float g = ((rgb >> 8) & 0xFF) / 255f;
        float b = (rgb & 0xFF) / 255f;
        float a = alpha / 255f;

        float rFill = Math.min(1f, r * 1.2f + 0.05f);
        float gFill = Math.min(1f, g * 1.2f + 0.05f);
        float bFill = Math.min(1f, b * 1.2f + 0.05f);

        int lineW = Math.max(1, Math.min(12, PlayerEspConfig.getLineWidth()));
        lineW = Math.max(lineW, MIN_EFFECTIVE_LINE_W);
        VertexConsumer fill = consumers.getBuffer(StorageEspRenderLayers.FILLED);
        VertexConsumer lines = consumers.getBuffer(StorageEspRenderLayers.lines(lineW));

        double searchHalf = Math.max(128.0, maxDist + 32.0);
        Vec3d origin = client.player.getPos();
        Box search = new Box(
                origin.x - searchHalf, origin.y - searchHalf, origin.z - searchHalf,
                origin.x + searchHalf, origin.y + searchHalf, origin.z + searchHalf
        );

        matrices.push();
        try {
            matrices.translate(-camPos.x, -camPos.y, -camPos.z);

            boolean tracers = PlayerEspConfig.isTracers();
            Vec3d tracerStart = null;
            if (tracers && client.crosshairTarget != null && client.crosshairTarget.getType() != HitResult.Type.MISS) {
                tracerStart = client.crosshairTarget.getPos();
            }

            Set<PlayerEntity> playerSet = new LinkedHashSet<>();
            try {
                for (PlayerEntity p : client.world.getEntitiesByType(EntityType.PLAYER, search, e -> true)) {
                    playerSet.add(p);
                }
                for (PlayerEntity p : client.world.getPlayers()) {
                    playerSet.add(p);
                }
            } catch (RuntimeException ignored) {
                return;
            }

            PlayerEspConfig.Mode mode = PlayerEspConfig.getMode();

            for (PlayerEntity player : playerSet) {
                if (player == client.player || !player.isAlive()) {
                    continue;
                }
                try {
                    Vec3d lerped = player.getLerpedPos(tickDelta);
                    if (camPos.squaredDistanceTo(lerped) > maxDistSq) {
                        continue;
                    }

                    double xPos = MathHelper.lerp(tickDelta, player.prevX, player.getX());
                    double yPos = MathHelper.lerp(tickDelta, player.prevY, player.getY());
                    double zPos = MathHelper.lerp(tickDelta, player.prevZ, player.getZ());
                    Vec3d interp = new Vec3d(xPos, yPos, zPos);
                    float rawH = player.getHeight();
                    float w = player.getWidth() * BOX_SCALE;
                    float h = rawH * BOX_SCALE;

                    if (mode == PlayerEspConfig.Mode.THREE_D) {
                        Box hit = player.getBoundingBox().offset(interp.subtract(player.getPos()));
                        Vec3d hc = hit.getCenter();
                        double hx = (hit.maxX - hit.minX) * 0.5 * BOX_SCALE;
                        double hy = (hit.maxY - hit.minY) * 0.5 * BOX_SCALE;
                        double hz = (hit.maxZ - hit.minZ) * 0.5 * BOX_SCALE;
                        double minX = hc.x - hx;
                        double maxX = hc.x + hx;
                        double minY = hc.y - hy;
                        double maxY = hc.y + hy;
                        double minZ = hc.z - hz;
                        double maxZ = hc.z + hz;
                        EspGeometry.drawFilledBox(matrices, fill, minX, minY, minZ, maxX, maxY, maxZ, rFill, gFill, bFill, a);
                        VertexRendering.drawBox(matrices, lines, new Box(minX, minY, minZ, maxX, maxY, maxZ), r, g, b, 1f);
                    } else if (mode == PlayerEspConfig.Mode.TWO_D) {
                        float maxHp = player.getMaxHealth();
                        float hpRatio = maxHp > 0f ? MathHelper.clamp(player.getHealth() / maxHp, 0f, 1f) : 0f;
                        renderTwoDOutline(matrices, lines, fill, lerped, camYaw, camDirX, camDirY, camDirZ, rawH, w, h, lineW, hpRatio, r, g, b, a);
                    } else {
                        // Legacy: skeleton-only mode. Now we treat it as 3D outline + skeleton overlay (toggle controls it).
                        Box hit = player.getBoundingBox().offset(interp.subtract(player.getPos()));
                        Vec3d hc = hit.getCenter();
                        double hx = (hit.maxX - hit.minX) * 0.5 * BOX_SCALE;
                        double hy = (hit.maxY - hit.minY) * 0.5 * BOX_SCALE;
                        double hz = (hit.maxZ - hit.minZ) * 0.5 * BOX_SCALE;
                        double minX = hc.x - hx;
                        double maxX = hc.x + hx;
                        double minY = hc.y - hy;
                        double maxY = hc.y + hy;
                        double minZ = hc.z - hz;
                        double maxZ = hc.z + hz;
                        EspGeometry.drawFilledBox(matrices, fill, minX, minY, minZ, maxX, maxY, maxZ, rFill, gFill, bFill, a);
                        VertexRendering.drawBox(matrices, lines, new Box(minX, minY, minZ, maxX, maxY, maxZ), r, g, b, 1f);
                    }

                    // Skeleton feature overlay for both 3D and 2D modes.
                    if (PlayerEspConfig.isSkeletonEnabled() || mode == PlayerEspConfig.Mode.SKELETON) {
                        renderPlayerSkeleton(matrices, lines, player, interp, tickDelta, camDirX, camDirY, camDirZ, r, g, b, a);
                    }

                    if (tracerStart != null) {
                        drawLineWorld(matrices, lines, tracerStart, lerped, camDirX, camDirY, camDirZ, r, g, b, 1f);
                    }
                } catch (RuntimeException ignored) {
                }
            }
        } finally {
            matrices.pop();
        }
    }

    /**
     * Standing-pose bone approximation (head–spine–pelvis–feet, arms). Uses lerped body yaw for lateral spread.
     */
    private static void renderPlayerSkeleton(
            MatrixStack matrices,
            VertexConsumer lines,
            PlayerEntity player,
            Vec3d feet,
            float tickDelta,
            float camDirX,
            float camDirY,
            float camDirZ,
            float r,
            float g,
            float b,
            float a
    ) {
        float h = player.getHeight();
        float w = player.getWidth();
        float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, player.prevBodyYaw, player.getBodyYaw());
        double yawRad = Math.toRadians(bodyYaw);
        float sin = (float) Math.sin(yawRad);
        float cos = (float) Math.cos(yawRad);
        float rx = -sin;
        float rz = cos;
        float fx = sin;
        float fz = -cos;

        double bx = feet.x;
        double by = feet.y;
        double bz = feet.z;

        float headY = (float) (by + h * 0.93);
        float neckY = (float) (by + h * 0.70);
        float pelvisY = (float) (by + h * 0.52);
        float footY = (float) (by + 0.06f);

        float hx = (float) bx;
        float hz = (float) bz;
        float pelvisX = hx;
        float pelvisZ = hz;

        lineSegment(matrices, lines, hx, headY, hz, hx, neckY, hz, camDirX, camDirY, camDirZ, r, g, b, a);
        lineSegment(matrices, lines, hx, neckY, hz, pelvisX, pelvisY, pelvisZ, camDirX, camDirY, camDirZ, r, g, b, a);

        float legSpread = w * 0.38f;
        float lFootX = pelvisX + rx * legSpread;
        float lFootZ = pelvisZ + rz * legSpread;
        float rFootX = pelvisX - rx * legSpread;
        float rFootZ = pelvisZ - rz * legSpread;
        lineSegment(matrices, lines, pelvisX, pelvisY, pelvisZ, lFootX, footY, lFootZ, camDirX, camDirY, camDirZ, r, g, b, a);
        lineSegment(matrices, lines, pelvisX, pelvisY, pelvisZ, rFootX, footY, rFootZ, camDirX, camDirY, camDirZ, r, g, b, a);

        float shoulderY = neckY - h * 0.02f;
        float armOut = w * 0.48f;
        float lsX = hx + rx * armOut;
        float lsZ = hz + rz * armOut;
        float rsX = hx - rx * armOut;
        float rsZ = hz - rz * armOut;

        lineSegment(matrices, lines, hx, neckY, hz, lsX, shoulderY, lsZ, camDirX, camDirY, camDirZ, r, g, b, a);
        lineSegment(matrices, lines, hx, neckY, hz, rsX, shoulderY, rsZ, camDirX, camDirY, camDirZ, r, g, b, a);

        float armLen = Math.min(0.72f, h * 0.36f);
        float handY = shoulderY - h * 0.06f;
        float lHandX = lsX + fx * armLen;
        float lHandZ = lsZ + fz * armLen;
        float rHandX = rsX + fx * armLen;
        float rHandZ = rsZ + fz * armLen;
        lineSegment(matrices, lines, lsX, shoulderY, lsZ, lHandX, handY, lHandZ, camDirX, camDirY, camDirZ, r, g, b, a);
        lineSegment(matrices, lines, rsX, shoulderY, rsZ, rHandX, handY, rHandZ, camDirX, camDirY, camDirZ, r, g, b, a);
    }

    private static void renderTwoDOutline(
            MatrixStack matrices,
            VertexConsumer lines,
            VertexConsumer quads,
            Vec3d lerpedWorld,
            float camYaw,
            float camDirX,
            float camDirY,
            float camDirZ,
            float rawHeight,
            float scaledWidth,
            float scaledHeight,
            int lineW,
            float hpRatio,
            float r,
            float g,
            float b,
            float a
    ) {
        float x = (float) lerpedWorld.x;
        float z = (float) lerpedWorld.z;
        float y = (float) (lerpedWorld.y + rawHeight / 2.0 - scaledHeight / 2.0);

        double rad = Math.toRadians(-camYaw + 90.0);
        float sin = (float) (Math.sin(rad) * (scaledWidth / 1.7f));
        float cos = (float) (Math.cos(rad) * (scaledWidth / 1.7f));
        float hh = scaledHeight;

        // 2D rectangle corners.
        float leftX = x - sin;
        float leftZ = z - cos;
        float rightX = x + sin;
        float rightZ = z + cos;

        float bottomY = y;
        float topY = y + hh;

        // Single outline loop (4 edges). Line thickness comes from `lines` RenderLayer (enforced minimum above).
        lineSegment(matrices, lines, rightX, bottomY, rightZ, leftX, bottomY, leftZ, camDirX, camDirY, camDirZ, r, g, b, a);
        lineSegment(matrices, lines, leftX, bottomY, leftZ, leftX, topY, leftZ, camDirX, camDirY, camDirZ, r, g, b, a);
        lineSegment(matrices, lines, leftX, topY, leftZ, rightX, topY, rightZ, camDirX, camDirY, camDirZ, r, g, b, a);
        lineSegment(matrices, lines, rightX, topY, rightZ, rightX, bottomY, rightZ, camDirX, camDirY, camDirZ, r, g, b, a);

        // Vertical HP bar next to the 2D ESP (left/outside).
        float vLen = (float) Math.sqrt(sin * sin + cos * cos);
        if (vLen < 1e-5f) {
            vLen = 1f;
        }
        float outX = -sin / vLen;
        float outZ = -cos / vLen;

        float barGap = Math.max(0.004f, lineW * 0.0015f);
        float barWidth = Math.max(0.004f, lineW * 0.0019f);

        float innerLeftX = leftX + outX * barGap;
        float innerLeftZ = leftZ + outZ * barGap;
        float innerRightX = innerLeftX + outX * barWidth;
        float innerRightZ = innerLeftZ + outZ * barWidth;

        // Background bar.
        quad(matrices, quads,
                innerLeftX, bottomY, innerLeftZ,
                innerRightX, bottomY, innerRightZ,
                innerRightX, topY, innerRightZ,
                innerLeftX, topY, innerLeftZ,
                0f, 0f, 0f, a * 0.55f);

        // Foreground fill.
        float filledH = hh * MathHelper.clamp(hpRatio, 0f, 1f);
        float fillTopY = bottomY + filledH;
        float barR = 1f - hpRatio;
        float barG = hpRatio;
        float barB = 0f;
        quad(matrices, quads,
                innerLeftX, bottomY, innerLeftZ,
                innerRightX, bottomY, innerRightZ,
                innerRightX, fillTopY, innerRightZ,
                innerLeftX, fillTopY, innerLeftZ,
                barR, barG, barB, a);
    }

    private static void lineSegment(
            MatrixStack matrices,
            VertexConsumer lines,
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            float camDirX,
            float camDirY,
            float camDirZ,
            float r,
            float g,
            float b,
            float a
    ) {
        Entry entry = matrices.peek();
        Matrix4f m = entry.getPositionMatrix();

        // Normal used by the line-width shader: perpendicular to both camera forward and the segment direction.
        float segX = x2 - x1;
        float segY = y2 - y1;
        float segZ = z2 - z1;
        float segLen = MathHelper.sqrt(segX * segX + segY * segY + segZ * segZ);
        if (segLen < 1e-5f) {
            return;
        }
        segX /= segLen;
        segY /= segLen;
        segZ /= segLen;

        float nx0 = camDirY * segZ - camDirZ * segY;
        float ny0 = camDirZ * segX - camDirX * segZ;
        float nz0 = camDirX * segY - camDirY * segX;

        float nLen = MathHelper.sqrt(nx0 * nx0 + ny0 * ny0 + nz0 * nz0);
        if (nLen < 1e-5f) {
            // If cameraDir is parallel to the segment, fall back to a stable perpendicular.
            nx0 = -segZ;
            ny0 = 0f;
            nz0 = segX;
            nLen = MathHelper.sqrt(nx0 * nx0 + ny0 * ny0 + nz0 * nz0);
            if (nLen < 1e-5f) {
                // Segment is vertical; pick another axis.
                nx0 = 0f;
                ny0 = segZ;
                nz0 = -segY;
                nLen = MathHelper.sqrt(nx0 * nx0 + ny0 * ny0 + nz0 * nz0);
                if (nLen < 1e-5f) {
                    nx0 = 1f;
                    ny0 = 0f;
                    nz0 = 0f;
                    nLen = 1f;
                }
            }
        }

        float nx = nx0 / nLen;
        float ny = ny0 / nLen;
        float nz = nz0 / nLen;
        lines.vertex(m, x1, y1, z1).color(r, g, b, a).normal(entry, nx, ny, nz);
        lines.vertex(m, x2, y2, z2).color(r, g, b, a).normal(entry, nx, ny, nz);
    }

    private static void quad(
            MatrixStack matrices,
            VertexConsumer buffer,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float x4, float y4, float z4,
            float r,
            float g,
            float b,
            float a
    ) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        buffer.vertex(m, x1, y1, z1).color(r, g, b, a);
        buffer.vertex(m, x2, y2, z2).color(r, g, b, a);
        buffer.vertex(m, x3, y3, z3).color(r, g, b, a);
        buffer.vertex(m, x4, y4, z4).color(r, g, b, a);
    }

    private static void drawLineWorld(
            MatrixStack matrices,
            VertexConsumer lines,
            Vec3d a,
            Vec3d b,
            float camDirX,
            float camDirY,
            float camDirZ,
            float r,
            float g,
            float bl,
            float al
    ) {
        lineSegment(matrices,
                lines,
                (float) a.x, (float) a.y, (float) a.z,
                (float) b.x, (float) b.y, (float) b.z,
                camDirX, camDirY, camDirZ,
                r, g, bl, al);
    }
}
