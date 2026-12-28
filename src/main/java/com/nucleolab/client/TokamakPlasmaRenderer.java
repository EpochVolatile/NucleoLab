package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nucleolab.NucleoLab;
import com.nucleolab.fusion.TokamakControllerBlockEntity;
import com.nucleolab.physics.fusion.FusionFuel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.AABB;

/** Nested emissive toroidal shells with moving helical filaments, entirely inside the evacuated cells. */
public final class TokamakPlasmaRenderer implements BlockEntityRenderer<TokamakControllerBlockEntity> {
    private static final RenderType LIGHT = RenderType.entityTranslucent(NucleoLab.id("textures/effect/luminous.png"), false);
    private static final double TURN = Math.PI * 2;
    private static final int[] DT = {0xffe2ff, 0xff75f6, 0xb842f5, 0x892fff};
    private static final int[] HE = {0xeaffff, 0x85ffff, 0x23d5ff, 0x2976ff};

    public TokamakPlasmaRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public AABB getRenderBoundingBox(TokamakControllerBlockEntity unit) {
        return new AABB(unit.center()).inflate(1.5, .25, 1.5);
    }

    @Override public int getViewDistance() { return 96; }

    @Override public void render(TokamakControllerBlockEntity unit, float partial, PoseStack poses,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (!com.nucleolab.LabClientConfig.CHAMBERS.get() || !FacilityEffects.near(unit)) return;
        if (unit.getLevel() == null || unit.glow() <= 0) return;
        double time = (unit.getLevel().getGameTime() % 24000 + partial) / 20;
        var center = unit.center().subtract(unit.getBlockPos());
        var out = buffers.getBuffer(LIGHT);
        poses.pushPose();
        poses.translate(center.getX() + .5, .5, center.getZ() + .5);
        var pose = poses.last();
        var colors = unit.fuel() == FusionFuel.DT ? DT : HE;
        double glow = unit.glow();
        int segments = FacilityEffects.detail(72), sides = FacilityEffects.detail(12);
        for (int i = 0; i < segments; i++) {
            double a = i * TURN / segments, b = (i + 1) * TURN / segments;
            double wave = .87 + .13 * Math.sin(3*a - 1.4*time);
            for (int j = 0; j < sides; j++) {
                double c = TURN * j / sides;
                double d = TURN * (j + 1) / sides;
                int band = (int) (230 * glow * wave);
                strip(out, pose, a, b, c, d, c, d, .11, colors[0], band);
                strip(out, pose, a, b, c, d, c, d, .208, colors[1], band / 3);
                strip(out, pose, a, b, c, d, c, d, .293, colors[2], band / 6);
                strip(out, pose, a, b, c, d, c, d, .365, colors[3], band / 12);
            }
            double strike = Math.pow(Math.max(0, Math.cos(2*a - time*3)), 12);
            strip(out, pose, a, b, 4.43, 4.78, 4.43, 4.78, .398, 0xffbd56, (int)((96 + 155 * strike) * glow));
            for (int j = 0; j < 6; j++) {
                double phase = j * TURN / 6 - time * 1.8;
                double c = 3*a + phase, d = 3*b + phase;
                strip(out, pose, a, b, c, c+.095, d, d+.095, .255, colors[j % 2], (int) (174 * glow * wave));
            }
        }
        poses.popPose();
    }

    private static void strip(VertexConsumer out, PoseStack.Pose pose, double a, double b, double c1, double c2,
                              double d1, double d2, double r, int color, int alpha) {
        if (alpha <= 0) return;
        vertex(out, pose, a, c1, r, color, alpha);
        vertex(out, pose, a, c2, r, color, alpha);
        vertex(out, pose, b, d2, r, color, alpha);
        vertex(out, pose, b, d1, r, color, alpha);
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, double a, double c, double r, int rgb, int alpha) {
        double radius = 1.088 + r * Math.cos(c + .23 * Math.sin(c));
        out.addVertex(pose, (float) (radius * Math.cos(a)), (float) (1.08 * r * Math.sin(c)),
                        (float) (radius * Math.sin(a)))
                .setColor(rgb >> 16, rgb >> 8 & 255, rgb & 255, alpha).setUv(.5f, .5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }
}
