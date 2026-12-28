package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nucleolab.NucleoLab;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Shared pure-NeoForge 3D cuboid & radial-blade mesh primitives for Create-scale kinetic machinery. */
final class PlantMeshHelper {
    static final RenderType LIGHT = RenderType.entityTranslucent(
            NucleoLab.id("textures/effect/luminous.png"), false);

    private PlantMeshHelper() {}

    static void bunch(VertexConsumer out,PoseStack.Pose pose,float x,float y,float z,float dx,float dz) {
        for(int i=0;i<FacilityEffects.detail(8);i++){
            float a=x+i*dx,b=z+i*dz,r=.09f-.008f*i;
            box(out,pose,a-r,y-r,b-r,a+r,y+r,b+r,i==0?0xfffad9:0x69cfff,220-25*i);
        }
    }

    static VertexConsumer buffer(MultiBufferSource buffers) {
        return buffers.getBuffer(LIGHT);
    }

    /** Draws an axis-aligned 3D cuboid in current PoseStack space with subtle directional face shading. */
    static void box(VertexConsumer out, PoseStack.Pose pose,
                    float x1, float y1, float z1, float x2, float y2, float z2, int rgb, int alpha) {
        if (alpha <= 0) return;
        int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
        // Top (+Y) brightest, sides medium, bottom slightly shaded for strong 3D depth
        quad(out, pose, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1, r, g, b, alpha, 0, 1, 0);
        quad(out, pose, x1, y1, z2, x1, y1, z1, x2, y1, z1, x2, y1, z2, shade(r, 0.72f), shade(g, 0.72f), shade(b, 0.72f), alpha, 0, -1, 0);
        quad(out, pose, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1, shade(r, 0.86f), shade(g, 0.86f), shade(b, 0.86f), alpha, 0, 0, -1);
        quad(out, pose, x2, y1, z2, x2, y2, z2, x1, y2, z2, x1, y1, z2, shade(r, 0.86f), shade(g, 0.86f), shade(b, 0.86f), alpha, 0, 0, 1);
        quad(out, pose, x1, y1, z2, x1, y2, z2, x1, y2, z1, x1, y1, z1, shade(r, 0.80f), shade(g, 0.80f), shade(b, 0.80f), alpha, -1, 0, 0);
        quad(out, pose, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2, shade(r, 0.92f), shade(g, 0.92f), shade(b, 0.92f), alpha, 1, 0, 0);
    }

    private static final float[] X = {1, .707107f, 0, -.707107f, -1, -.707107f, 0, .707107f, 1};
    private static final float[] Z = {0, .707107f, 1, .707107f, 0, -.707107f, -1, -.707107f, 0};

    static void drum(VertexConsumer out, PoseStack.Pose p, float x1, float y1, float z1,
                     float x2, float y2, float z2, int rgb, int alpha) {
        if (alpha <= 0 || y2 <= y1) return;
        float x = (x1+x2)/2, z = (z1+z2)/2, w = (x2-x1)/2, d = (z2-z1)/2;
        belt(out, p, x, z, w, d, y1, y1, 0, 1, rgb, alpha);
        belt(out, p, x, z, w, d, y1, y2, 1, 1, rgb, alpha);
        belt(out, p, x, z, w, d, y2, y2, 1, 0, rgb, alpha);
    }

    static void globe(VertexConsumer out, PoseStack.Pose p, float x1, float y1, float z1,
                      float x2, float y2, float z2, int rgb, int alpha) {
        if (alpha <= 0 || y2 <= y1) return;
        float x = (x1+x2)/2, z = (z1+z2)/2, w = (x2-x1)/2, d = (z2-z1)/2;
        float low = y1 + (y2-y1)*.25f, high = y2 - (y2-y1)*.25f;
        belt(out, p, x, z, w, d, y1, y1, 0, .45f, rgb, alpha);
        belt(out, p, x, z, w, d, y1, low, .45f, 1, rgb, alpha);
        belt(out, p, x, z, w, d, low, high, 1, 1, rgb, alpha);
        belt(out, p, x, z, w, d, high, y2, 1, .45f, rgb, alpha);
        belt(out, p, x, z, w, d, y2, y2, .45f, 0, rgb, alpha);
    }

    private static void belt(VertexConsumer out, PoseStack.Pose p, float x, float z, float w, float d,
                             float y, float top, float r, float s, int rgb, int alpha) {
        float ny = Math.signum(r-s) * (y == top ? 1 : .707107f);
        float radial = y == top ? 0 : r == s ? 1 : .707107f;
        for (int i = 0; i < 8; i++) {
            float nx = radial*(X[i]+X[i+1])*.541196f, nz = radial*(Z[i]+Z[i+1])*.541196f;
            float light = .82f + .16f*ny + .11f*(nx-nz);
            quad(out, p, x+w*r*X[i], y, z+d*r*Z[i], x+w*s*X[i], top, z+d*s*Z[i],
                    x+w*s*X[i+1], top, z+d*s*Z[i+1], x+w*r*X[i+1], y, z+d*r*Z[i+1],
                    shade(rgb >> 16 & 255, light), shade(rgb >> 8 & 255, light), shade(rgb & 255, light),
                    alpha, nx, ny, nz);
        }
    }

    private static int shade(int c, float factor) {
        return Math.clamp(Math.round(c * factor), 0, 255);
    }

    static void quad(VertexConsumer out, PoseStack.Pose pose,
                             float x1, float y1, float z1, float x2, float y2, float z2,
                             float x3, float y3, float z3, float x4, float y4, float z4,
                             int r, int g, int b, int a, float nx, float ny, float nz) {
        v(out, pose, x1, y1, z1, r, g, b, a, nx, ny, nz);
        v(out, pose, x2, y2, z2, r, g, b, a, nx, ny, nz);
        v(out, pose, x3, y3, z3, r, g, b, a, nx, ny, nz);
        v(out, pose, x4, y4, z4, r, g, b, a, nx, ny, nz);
    }

    private static void v(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z,
                          int r, int g, int b, int a, float nx, float ny, float nz) {
        out.addVertex(pose, x, y, z).setColor(r, g, b, a).setUv(0.5f, 0.5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, nx, ny, nz);
    }
}
