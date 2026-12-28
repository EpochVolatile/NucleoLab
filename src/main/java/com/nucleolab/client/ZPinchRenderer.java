package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nucleolab.NucleoLab;
import com.nucleolab.fusionlab.ZPinchControllerBlockEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

/**
 * Pure-NeoForge 3D renderer for the 1:1 13x7x13 Sandia Z-Pinch radial pulsed-power deck:
 * renders 12 jagged radial high-voltage Marx surface flashover lightning arcs racing inward
 * across the deck onto a violently pinched central white-gold cylindrical plasma column.
 */
public final class ZPinchRenderer implements BlockEntityRenderer<ZPinchControllerBlockEntity> {
    private static final RenderType LIGHT = RenderType.entityTranslucent(NucleoLab.id("textures/effect/luminous.png"), false);

    public ZPinchRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public AABB getRenderBoundingBox(ZPinchControllerBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(42, 10, 42);
    }

    @Override public void render(ZPinchControllerBlockEntity be, float partial, PoseStack poses,
                                 MultiBufferSource buffers, int light, int overlay) {
        float flash = be.visualFlash();
        if (be.getLevel() == null || flash <= 0.02f) return;
        double time = (be.getLevel().getGameTime() % 24000 + partial) / 20.0;
        BlockPos off = ZPinchControllerBlockEntity.deckCenter(be.getBlockPos(), be.front()).subtract(be.getBlockPos());
        if(com.nucleolab.fusionlab.FusionInstallation.scaled(be.getLevel(),be.getBlockPos(),be.front()))
            off=BlockPos.ZERO.relative(be.front().getOpposite(),24).above(0);
        float cx = off.getX() + 0.5f;
        boolean deck=com.nucleolab.fusionlab.FusionInstallation.sectional(be.getLevel(),be.getBlockPos(),be.front());
        float cy = off.getY() + (deck?5.4f:1.2f);
        float cz = off.getZ() + 0.5f;

        var out = buffers.getBuffer(LIGHT);
        poses.pushPose();
        var pose = poses.last();

        int paths=deck?36:12;
        double radius=deck?14:5.4;
        int arcAlpha = (int) (235 * Math.min(1.0f, flash * 1.4f));
        for (int i = 0; i < paths; i++) {
            double ang = i * (Math.PI * 2.0 / paths) + 0.08 * Math.sin(time * 32.0 + i * 2.1);
            float prevX = cx + (float) (radius * Math.cos(ang));
            float prevY = cy + 0.15f;
            float prevZ = cz + (float) (radius * Math.sin(ang));
            for (int seg = 1; seg <= 4; seg++) {
                float frac = seg / 4.0f;
                double r = radius * (1.0 - frac);
                double jitter = (seg == 4) ? 0.0 : 0.28 * Math.sin(time * 45.0 + i * 3.7 + seg * 5.3);
                float nx = cx + (float) (r * Math.cos(ang + jitter * 0.15));
                float ny = cy + 0.25f + (float) Math.abs(jitter) * 1.2f;
                float nz = cz + (float) (r * Math.sin(ang + jitter * 0.15));
                arcStrip(out, pose, prevX, prevY, prevZ, nx, ny, nz, 0.08f, 0x70f5ff, arcAlpha);
                arcStrip(out, pose, prevX, prevY, prevZ, nx, ny, nz, 0.03f, 0xffffff, arcAlpha);
                prevX = nx; prevY = ny; prevZ = nz;
            }
        }

        // 2. Central pinched cylindrical plasma column + blinding X-ray stagnation flash!
        float pinchR = 0.16f + (1.0f - flash) * 0.65f;
        PlantMeshHelper.box(out, pose, cx - 0.18f, cy - 0.6f, cz - 0.18f,
                cx + 0.18f, cy + 3.6f, cz + 0.18f, 0xffffff, (int) (245 * flash));
        PlantMeshHelper.box(out, pose, cx - pinchR, cy - 0.4f, cz - pinchR,
                cx + pinchR, cy + 3.4f, cz + pinchR, 0x5ceeff, (int) (145 * flash));
        PlantMeshHelper.box(out, pose, cx - pinchR * 1.8f, cy + 0.6f, cz - pinchR * 1.8f,
                cx + pinchR * 1.8f, cy + 2.2f, cz + pinchR * 1.8f, 0xffd259, (int) (110 * flash));

        poses.popPose();
    }

    private static void arcStrip(VertexConsumer out, PoseStack.Pose pose,
                                 float x1, float y1, float z1, float x2, float y2, float z2,
                                 float hw, int rgb, int alpha) {
        if (alpha <= 0) return;
        int r = rgb >> 16, g = (rgb >> 8) & 255, b = rgb & 255;
        out.addVertex(pose, x1, y1 - hw, z1).setColor(r, g, b, alpha).setUv(0.5f, 0.5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
        out.addVertex(pose, x1, y1 + hw, z1).setColor(r, g, b, alpha).setUv(0.5f, 0.5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
        out.addVertex(pose, x2, y2 + hw, z2).setColor(r, g, b, alpha).setUv(0.5f, 0.5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
        out.addVertex(pose, x2, y2 - hw, z2).setColor(r, g, b, alpha).setUv(0.5f, 0.5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }
}
