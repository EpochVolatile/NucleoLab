package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nucleolab.NucleoLab;
import com.nucleolab.fusionlab.LaserIcfControllerBlockEntity;
import com.nucleolab.fusionlab.LaserIcfScanner;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

/**
 * Pure-NeoForge 3D renderer for the 1:1 11x11x11 Laser ICF Target Chamber (NIF / SG-III / LMJ):
 *   - Suspended gleaming gold Hohlraum cylinder (or bare cryogenic capsule in direct drive) at sphere center.
 *   - Converging 351 nm UV electric-violet laser beams firing from every Laser Beamline Port to center.
 *   - Expanding white-gold thermonuclear implosion flash wave decaying over 40 ticks.
 */
public final class LaserIcfRenderer implements BlockEntityRenderer<LaserIcfControllerBlockEntity> {
    private static final RenderType LIGHT = RenderType.entityTranslucent(NucleoLab.id("textures/effect/luminous.png"), false);

    public LaserIcfRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public AABB getRenderBoundingBox(LaserIcfControllerBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(14, 14, 14);
    }

    @Override public void render(LaserIcfControllerBlockEntity be, float partial, PoseStack poses,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.getLevel() == null) return;
        BlockPos centerOff = LaserIcfScanner.chamberCenter(be.getBlockPos(), be.front()).subtract(be.getBlockPos());
        if(com.nucleolab.fusionlab.FusionInstallation.scaled(be.getLevel(),be.getBlockPos(),be.front()))
            centerOff=BlockPos.ZERO.relative(be.front().getOpposite(),13).above(10);
        float cx = centerOff.getX() + 0.5f;
        float cy = centerOff.getY() + 0.5f;
        float cz = centerOff.getZ() + 0.5f;
        float flash = be.visualFlash();

        var out = buffers.getBuffer(LIGHT);
        poses.pushPose();
        var pose = poses.last();

        // Always render central gleaming Gold Hohlraum (or cyan cryo pellet in direct drive) at chamber center
        int targetRgb = be.visualIndirect() ? 0xffd24d : 0x80f2ff;
        PlantMeshHelper.box(out, pose, cx - 0.24f, cy - 0.16f, cz - 0.24f,
                cx + 0.24f, cy + 0.16f, cz + 0.24f, targetRgb, 220);

        if (flash > 0.02f) {
            // 1. Converging 351 nm UV violet laser beams from every beamline port straight to center!
            int beamAlpha = (int) (230 * Math.min(1.0f, flash * 1.6f));
            for (BlockPos port : be.visualPorts()) {
                float px = port.getX() - be.getBlockPos().getX() + 0.5f;
                float py = port.getY() - be.getBlockPos().getY() + 0.5f;
                float pz = port.getZ() - be.getBlockPos().getZ() + 0.5f;
                drawBeam(out, pose, px, py, pz, cx, cy, cz, 0.11f, 0xc975ff, beamAlpha);
                drawBeam(out, pose, px, py, pz, cx, cy, cz, 0.045f, 0xffffff, beamAlpha);
            }
            // 2. Blinding white-gold implosion core & expanding spherical shockwave shell
            float waveR = 0.45f + (1.0f - flash) * 3.4f;
            int coreAlpha = (int) (245 * flash);
            PlantMeshHelper.box(out, pose, cx - 0.55f * flash - 0.2f, cy - 0.55f * flash - 0.2f, cz - 0.55f * flash - 0.2f,
                    cx + 0.55f * flash + 0.2f, cy + 0.55f * flash + 0.2f, cz + 0.55f * flash + 0.2f, 0xfff8d6, coreAlpha);
            PlantMeshHelper.box(out, pose, cx - waveR, cy - waveR, cz - waveR,
                    cx + waveR, cy + waveR, cz + waveR, 0xffaa44, (int) (95 * flash));
        }

        poses.popPose();
    }

    private static void drawBeam(VertexConsumer out, PoseStack.Pose pose,
                                 float x1, float y1, float z1, float x2, float y2, float z2,
                                 float halfW, int rgb, int alpha) {
        if (alpha <= 0) return;
        float dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1e-4f) return;
        // Two perpendicular ribbon quads forming an omnidirectional luminous laser beam
        float ux = -dz / len, uz = dx / len;
        float uLen = (float) Math.hypot(ux, uz);
        if (uLen < 1e-3f) { ux = 1f; uz = 0f; } else { ux /= uLen; uz /= uLen; }
        float vx = -dy * uz / len, vy = (dx * uz - dz * ux) / len, vz = dy * ux / len;

        quad(out, pose, x1 - ux * halfW, y1, z1 - uz * halfW, x1 + ux * halfW, y1, z1 + uz * halfW,
                x2 + ux * halfW, y2, z2 + uz * halfW, x2 - ux * halfW, y2, z2 - uz * halfW, rgb, alpha);
        quad(out, pose, x1 - vx * halfW, y1 - vy * halfW, z1 - vz * halfW,
                x1 + vx * halfW, y1 + vy * halfW, z1 + vz * halfW,
                x2 + vx * halfW, y2 + vy * halfW, z2 + vz * halfW,
                x2 - vx * halfW, y2 - vy * halfW, z2 - vz * halfW, rgb, alpha);
    }

    private static void quad(VertexConsumer out, PoseStack.Pose pose,
                             float x1, float y1, float z1, float x2, float y2, float z2,
                             float x3, float y3, float z3, float x4, float y4, float z4,
                             int rgb, int alpha) {
        int r = rgb >> 16, g = (rgb >> 8) & 255, b = rgb & 255;
        out.addVertex(pose, x1, y1, z1).setColor(r, g, b, alpha).setUv(0.5f, 0.5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
        out.addVertex(pose, x2, y2, z2).setColor(r, g, b, alpha).setUv(0.5f, 0.5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
        out.addVertex(pose, x3, y3, z3).setColor(r, g, b, alpha).setUv(0.5f, 0.5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
        out.addVertex(pose, x4, y4, z4).setColor(r, g, b, alpha).setUv(0.5f, 0.5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }
}
