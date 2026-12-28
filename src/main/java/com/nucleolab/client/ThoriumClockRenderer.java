package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.quantumbio.ThoriumClockBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 Thorium-229 VUV Nuclear Optical Clock — 148.38 nm violet comb beam & glowing CaF2 crystal! */
final class ThoriumClockRenderer implements BlockEntityRenderer<ThoriumClockBlockEntity> {
    ThoriumClockRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(ThoriumClockBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(9);
    }

    @Override public void render(ThoriumClockBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        if (ChamberEffects.render(be, MonumentalKind.TH229_NUCLEAR_CLOCK_1TO1,
                be.monumentalScale(), partial, pose, buffers)) return;
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float shimmer = (float) (0.03 * Math.sin((t + partial) * 0.22));
        boolean ok = be.evaluate().nuclearLockAchieved();
        pose.pushPose();
        pose.translate(0.5, 1.15, 0.5);
        ChamberHardware.stand(pose, out);
        var p = pose.last();
        // 148.38 nm VUV frequency-comb laser intersecting central Th-229 doped CaF2 crystal
        PlantMeshHelper.box(out, p, -0.34f, 0.08f, -0.02f, 0.34f, 0.14f, 0.02f, ok ? 0xA855F7 : 0x64748B, 245);
        PlantMeshHelper.box(out, p, -0.11f, 0.01f + shimmer, -0.11f, 0.11f, 0.23f + shimmer, 0.11f, ok ? 0xFACC15 : 0x94A3B8, 250);
        pose.popPose();
    }
}
