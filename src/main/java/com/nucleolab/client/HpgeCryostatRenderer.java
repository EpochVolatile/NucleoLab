package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.detector.HpgeCryostatBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/**
 * Pure-NeoForge 3D renderer for the 3x3x4 77 K LN2-Cooled HPGe Cryostat Vault:
 * renders the copper cold finger, purple-tinted coaxial HPGe crystal endcap, and drifting
 * white liquid-nitrogen frost mist when cooled to 77 K.
 */
final class HpgeCryostatRenderer implements BlockEntityRenderer<HpgeCryostatBlockEntity> {
    HpgeCryostatRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public void render(HpgeCryostatBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (!FacilityEffects.near(be)) return;
        if (!be.visualValid()) return;
        Direction back = be.front().getOpposite();
        float cx = 0.5f + back.getStepX();
        float cz = 0.5f + back.getStepZ();
        if (be.visualCold()) FacilityEffects.vent(be, FacilityEffects.Kind.DEWAR, cx, 2.7, cz, .42);
        var out = PlantMeshHelper.buffer(buffers);

        pose.pushPose();
        pose.translate(cx, 2.0, cz);
        var p = pose.last();

        // Copper cold finger & coaxial HPGe endcap rising into the sample cavity (dy=2)
        PlantMeshHelper.drum(out, p, -0.14f, 0.0f, -0.14f, 0.14f, 0.36f, 0.14f, 0xC97A40, 235);
        int headRgb = be.visualHvActive() ? 0xC084FC : (be.visualCold() ? 0x7DD3FC : 0x7A8794);
        PlantMeshHelper.drum(out, p, -0.20f, 0.34f, -0.20f, 0.20f, 0.68f, 0.20f, headRgb, 215);

        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(HpgeCryostatBlockEntity be) { return true; }

    @Override public AABB getRenderBoundingBox(HpgeCryostatBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(2.5, 4.0, 2.5);
    }
}
