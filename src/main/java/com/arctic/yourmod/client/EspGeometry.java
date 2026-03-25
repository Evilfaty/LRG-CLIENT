package com.arctic.yourmod.client;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

/**
 * World-space box geometry for ESP buffers (1.20.1 has no {@code WorldRenderer.drawFilledBox} / {@code VertexRendering}).
 */
public final class EspGeometry {

    private EspGeometry() {
    }

    public static void drawFilledBox(
            MatrixStack matrices,
            VertexConsumer buffer,
            double x1,
            double y1,
            double z1,
            double x2,
            double y2,
            double z2,
            float red,
            float green,
            float blue,
            float alpha
    ) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        float minX = (float) Math.min(x1, x2);
        float minY = (float) Math.min(y1, y2);
        float minZ = (float) Math.min(z1, z2);
        float maxX = (float) Math.max(x1, x2);
        float maxY = (float) Math.max(y1, y2);
        float maxZ = (float) Math.max(z1, z2);

        quad(m, buffer, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ, red, green, blue, alpha);
        quad(m, buffer, minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, red, green, blue, alpha);
        quad(m, buffer, minX, minY, minZ, minX, maxY, minZ, minX, maxY, maxZ, minX, minY, maxZ, red, green, blue, alpha);
        quad(m, buffer, maxX, minY, minZ, maxX, minY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, red, green, blue, alpha);
        quad(m, buffer, minX, minY, minZ, maxX, minY, minZ, maxX, maxY, minZ, minX, maxY, minZ, red, green, blue, alpha);
        quad(m, buffer, minX, minY, maxZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, minY, maxZ, red, green, blue, alpha);
    }

    private static void quad(
            Matrix4f m,
            VertexConsumer buffer,
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            float x3,
            float y3,
            float z3,
            float x4,
            float y4,
            float z4,
            float r,
            float g,
            float b,
            float a
    ) {
        buffer.vertex(m, x1, y1, z1).color(r, g, b, a);
        buffer.vertex(m, x2, y2, z2).color(r, g, b, a);
        buffer.vertex(m, x3, y3, z3).color(r, g, b, a);
        buffer.vertex(m, x4, y4, z4).color(r, g, b, a);
    }
}
