package com.arctic.yourmod.gui;

import net.minecraft.client.gui.DrawContext;

/**
 * Filled rounded rectangles using scanline quarter-circle corners (pixel-aligned).
 */
public final class GuiRounded {

    private GuiRounded() {
    }

    public static void fillRoundedRect(DrawContext ctx, int x, int y, int w, int h, int radius, int argb) {
        if (w <= 0 || h <= 0) {
            return;
        }
        int r = Math.min(radius, Math.max(1, Math.min(w / 2, h / 2)));
        if (r <= 1) {
            ctx.fill(x, y, x + w, y + h, argb);
            return;
        }
        ctx.fill(x + r, y, x + w - r, y + h, argb);
        ctx.fill(x, y + r, x + r, y + h - r, argb);
        ctx.fill(x + w - r, y + r, x + w, y + h - r, argb);
        fillCornerTL(ctx, x, y, r, argb);
        fillCornerTR(ctx, x + w - r, y, r, argb);
        fillCornerBR(ctx, x + w - r, y + h - r, r, argb);
        fillCornerBL(ctx, x, y + h - r, r, argb);
    }

    /** 1px border: outer rounded fill, then inner rounded fill with {@code innerArgb}. */
    public static void fillRoundedBorder(DrawContext ctx, int x, int y, int w, int h, int radius, int borderArgb, int innerArgb) {
        if (w <= 2 || h <= 2) {
            fillRoundedRect(ctx, x, y, w, h, radius, borderArgb);
            return;
        }
        int r = Math.min(radius, Math.max(1, Math.min(w / 2, h / 2)));
        fillRoundedRect(ctx, x, y, w, h, r, borderArgb);
        int ir = Math.max(1, r - 1);
        fillRoundedRect(ctx, x + 1, y + 1, w - 2, h - 2, Math.min(ir, Math.max(1, Math.min((w - 2) / 2, (h - 2) / 2))), innerArgb);
    }

    private static void fillCornerTL(DrawContext c, int left, int top, int r, int color) {
        int cx = left + r;
        int cy = top + r;
        for (int py = top; py < top + r; py++) {
            double dy = py - cy;
            double dx = Math.sqrt(Math.max(0, r * r - dy * dy));
            int x0 = (int) Math.floor(cx - dx);
            c.fill(x0, py, cx, py + 1, color);
        }
    }

    private static void fillCornerTR(DrawContext c, int cx, int top, int r, int color) {
        int cy = top + r;
        int right = cx + r;
        for (int py = top; py < top + r; py++) {
            double dy = py - cy;
            double dx = Math.sqrt(Math.max(0, r * r - dy * dy));
            int x1 = (int) Math.ceil(cx + dx);
            c.fill(cx, py, Math.min(right, x1), py + 1, color);
        }
    }

    private static void fillCornerBL(DrawContext c, int left, int cy, int r, int color) {
        int cx = left + r;
        int bottom = cy + r;
        for (int py = cy; py < bottom; py++) {
            double dy = py - cy;
            double dx = Math.sqrt(Math.max(0, r * r - dy * dy));
            int x0 = (int) Math.floor(cx - dx);
            c.fill(x0, py, cx, py + 1, color);
        }
    }

    private static void fillCornerBR(DrawContext c, int cx, int cy, int r, int color) {
        int right = cx + r;
        int bottom = cy + r;
        for (int py = cy; py < bottom; py++) {
            double dy = py - cy;
            double dx = Math.sqrt(Math.max(0, r * r - dy * dy));
            int x1 = (int) Math.ceil(cx + dx);
            c.fill(cx, py, Math.min(right, x1), py + 1, color);
        }
    }
}
