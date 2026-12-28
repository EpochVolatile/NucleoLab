package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.detector.McaSpectrometerBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/**
 * Pure-NeoForge 3D renderer for the 3x3x3 Low-Background Lead Castle cavity:
 * renders the mounted scintillation crystal + optical coupling interface + PMT/SiPM tube,
 * pulsing with authentic emission-wavelength scintillation light when measuring a sample!
 */
final class McaCastleRenderer implements BlockEntityRenderer<McaSpectrometerBlockEntity> {
    McaCastleRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(McaSpectrometerBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (!be.visualHasProbe()) return;
        Direction back = be.front().getOpposite();
        float cx = 0.5f + back.getStepX();
        float cz = 0.5f + back.getStepZ();
        long gameTime = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        float pulse = be.visualActiveGlow()
                ? 0.55f + 0.45f * (float) Math.sin((gameTime + partial) * 0.45f)
                : 0.25f;
        var out = PlantMeshHelper.buffer(buffers);

        pose.pushPose();
        pose.translate(cx, 1.0, cz);
        var p = pose.last();

        // Sample stage pedestal on floor of cavity
        PlantMeshHelper.box(out, p, -0.22f, 0.02f, -0.22f, 0.22f, 0.14f, 0.22f, 0x3A4756, 235);
        // Scintillator crystal cylinder/block glowing at emission wavelength
        int alpha = Math.clamp(Math.round(115 + 115 * pulse), 80, 235);
        PlantMeshHelper.box(out, p, -0.17f, 0.22f, -0.17f, 0.17f, 0.56f, 0.17f,
                be.visualEmissionRgb(), alpha);
        // Optical coupling silicone ring
        PlantMeshHelper.box(out, p, -0.16f, 0.56f, -0.16f, 0.16f, 0.61f, 0.16f, 0xA8F5EE, 200);
        // PMT / SiPM barrel & light-tight upper housing
        PlantMeshHelper.box(out, p, -0.18f, 0.61f, -0.18f, 0.18f, 0.94f, 0.18f, 0x222C38, 240);
        // Subtle scintillation flash halo when active
        if (be.visualActiveGlow()) {
            PlantMeshHelper.box(out, p, -0.26f, 0.18f, -0.26f, 0.26f, 0.62f, 0.26f,
                    be.visualEmissionRgb(), Math.clamp(Math.round(65 * pulse), 18, 85));
        }

        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(McaSpectrometerBlockEntity be) { return true; }

    @Override public AABB getRenderBoundingBox(McaSpectrometerBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(2.5, 3.0, 2.5);
    }
}
