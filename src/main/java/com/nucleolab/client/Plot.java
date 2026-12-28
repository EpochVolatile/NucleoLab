package com.nucleolab.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;

/** Submit an entire plot as colored quads before the next text or widget draw. */
final class Plot {
    private final Matrix4f pose;
    private final VertexConsumer buffer;

    Plot(GuiGraphics graphics) {
        pose = graphics.pose().last().pose();
        buffer = graphics.bufferSource().getBuffer(RenderType.gui());
    }

    void stroke(double x1, double y1, double x2, double y2, double width, int color) {
        double length = Math.hypot(x2 - x1, y2 - y1);
        if (length < 1e-6) return;
        double dx = (x2 - x1) * width / (2 * length);
        double dy = (y2 - y1) * width / (2 * length);
        vertex(x1 - dx + dy, y1 - dy - dx, color);
        vertex(x1 - dx - dy, y1 - dy + dx, color);
        vertex(x2 + dx - dy, y2 + dy + dx, color);
        vertex(x2 + dx + dy, y2 + dy - dx, color);
    }

    void ring(double cx, double cy, double radius, double width, int color) {
        double x = cx + radius, y = cy;
        for (int i = 1; i <= 80; i++) {
            double angle = 2 * Math.PI * i / 80;
            double nx = cx + radius * Math.cos(angle), ny = cy + radius * Math.sin(angle);
            stroke(x, y, nx, ny, width, color);
            x = nx;
            y = ny;
        }
    }

    CloudTrails.Strip strip(int color) {
        return (a, b, c, d, e, f, u, v) -> {
            vertex(a, b, color);
            vertex(c, d, color);
            vertex(e, f, color);
            vertex(u, v, color);
        };
    }

    private void vertex(double x, double y, int argb) {
        buffer.addVertex(pose, (float) x, (float) y, 0).setColor(argb);
    }
}
