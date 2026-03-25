package com.arctic.yourmod.client;

import java.util.OptionalDouble;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;

/**
 * Layers for Storage ESP and Player ESP: {@link RenderPhase#ALWAYS_DEPTH_TEST} so boxes draw on top
 * of terrain (see-through-walls / x-ray). Vanilla LEQUAL would hide geometry behind solid blocks.
 */
public final class StorageEspRenderLayers {

    /** Vanilla debug filled box: POSITION_COLOR + correct shader (1.20.1 has no public POSITION_COLOR program field). */
    public static final RenderLayer FILLED = RenderLayer.getDebugFilledBox();

    private static final RenderLayer[] ESP_LINES = new RenderLayer[13];

    /**
     * World ESP lines with a real line width (1–12). {@link org.lwjgl.opengl.GL11#glLineWidth(float)} is ignored for
     * batched {@link VertexConsumer} draws; width must come from the {@link RenderLayer} line-width phase.
     */
    public static RenderLayer lines(int widthPx) {
        int w = Math.max(1, Math.min(12, widthPx));
        if (ESP_LINES[w] == null) {
            double lw = w;
            ESP_LINES[w] = RenderLayer.of(
                    "yourmod_esp_lines_" + w,
                    VertexFormats.LINES,
                    VertexFormat.DrawMode.LINES,
                    1536,
                    RenderLayer.MultiPhaseParameters.builder()
                            .program(RenderPhase.LINES_PROGRAM)
                            .transparency(RenderPhase.TRANSLUCENT_TRANSPARENCY)
                            .depthTest(RenderPhase.ALWAYS_DEPTH_TEST)
                            .cull(RenderPhase.DISABLE_CULLING)
                            .lightmap(RenderPhase.DISABLE_LIGHTMAP)
                            .writeMaskState(RenderPhase.COLOR_MASK)
                            .lineWidth(new RenderPhase.LineWidth(OptionalDouble.of(lw)))
                            .build(false)
            );
        }
        return ESP_LINES[w];
    }

    /** Default width for Storage ESP outlines (not user-configurable). */
    public static final RenderLayer LINES = lines(2);

    private StorageEspRenderLayers() {
    }
}
