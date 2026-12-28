package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nucleolab.geometry.FittingGeometry;
import org.joml.Quaternionf;

import static java.lang.Math.*;

/** Turned metal jackets, split flanges and coils. Client interpreter for shared hardware. */
final class ChamberHardware extends FittingGeometry {
    private final PoseStack poses;
    private final VertexConsumer out;

    ChamberHardware(PoseStack poses, VertexConsumer out) {
        this(poses, out, 0);
    }

    ChamberHardware(PoseStack poses, VertexConsumer out, double time) {
        super(com.nucleolab.LabClientConfig.CHAMBERS.get(), time);
        this.poses = poses;
        this.out = out;
    }

    static void stand(PoseStack poses, VertexConsumer out) {
        if (com.nucleolab.LabClientConfig.CHAMBERS.get())
            new ChamberHardware(poses, out).flange(.17, .4, -.04, .073, 0x243346, 0x5de6fc);
    }

    @Override protected void push() { poses.pushPose(); }
    @Override protected void pop() { poses.popPose(); }
    @Override protected void translate(double x, double y, double z) { poses.translate(x,y,z); }
    @Override protected void scale(float x, float y, float z) { poses.scale(x,y,z); }
    @Override protected void rotate(Quaternionf rotation) { poses.mulPose(rotation); }
    @Override protected void glow() {
        PlantMeshHelper.globe(out,poses.last(),-1.41f,-1.41f,-1.41f,1.41f,1.41f,1.41f,0xffb83c,232);
    }

    @Override protected void box(double x, double y, double z, double w, double h, double d, int color) {
        PlantMeshHelper.box(out, poses.last(), (float)(x-w/2), (float)(y-h/2), (float)(z-d/2),
                (float)(x+w/2), (float)(y+h/2), (float)(z+d/2), color, 255);
    }

    @Override protected void drum(double x, double low, double z, double r, double high, int color) {
        PlantMeshHelper.drum(out, poses.last(), (float)(x-r), (float)low, (float)(z-r),
                (float)(x+r), (float)high, (float)(z+r), color, 255);
    }

    @Override protected void band(double r, double y, double endR, double endY, int rgb, boolean split, double arc) {
        float a = (float)r, b = (float)endR, bottom = (float)y, top = (float)endY;
        double length = hypot(endY - y, endR - r);
        double radial = (endY - y) / length, vertical = (r - endR) / length;
        double step = 2 * PI / FACETS;
        for (int i = 0; i < round(arc / step); i++) {
            double start = step * i;
            double end = start + step - (split && i % 4 == 3 ? .022 : 0);
            float x = (float)cos(start), z = (float)sin(start);
            float u = (float)cos(end), v = (float)sin(end);
            double mid = (start + end) * .5;
            float nx = (float)(radial * cos(mid)), nz = (float)(radial * sin(mid));
            double shine = .75 + .16 * vertical + .17 * (nx - nz) + .07 * cos(3 * mid);
            if (split && (i / 4) % 2 == 0) shine *= .87;
            PlantMeshHelper.quad(out, poses.last(),
                    x*a, bottom, z*a, x*b, top, z*b, u*b, top, v*b, u*a, bottom, v*a,
                    min(255, (int)((rgb >> 16) * shine)), min(255, (int)((rgb >> 8 & 255) * shine)),
                    min(255, (int)((rgb & 255) * shine)), 255, nx, (float)vertical, nz);
        }
    }
}
