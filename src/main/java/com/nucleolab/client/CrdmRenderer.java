package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.plant.CrdmDriveBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/**
 * Renders a 4-meter tall industrial roof-mounted Control Rod Drive Mechanism (CRDM) tower
 * with a physically moving boron-steel shaft translating up/down with live rod insertion.
 */
public final class CrdmRenderer implements BlockEntityRenderer<CrdmDriveBlockEntity> {
    public CrdmRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public AABB getRenderBoundingBox(CrdmDriveBlockEntity be) {
        return new AABB(be.getBlockPos()).expandTowards(0, 5.5, 0).inflate(0.5);
    }

    @Override public void render(CrdmDriveBlockEntity be, float partial, PoseStack poses,
                                 MultiBufferSource buffers, int light, int overlay) {
        float ins = be.insertion(); // 1.0 = fully down/inserted, 0.0 = fully raised/withdrawn
        float lift = (1.0f - ins) * 2.6f; // 2.6 meters of real vertical mechanical stroke!
        var out = PlantMeshHelper.buffer(buffers);
        poses.pushPose();
        var base = be.getLevel() == null ? null : be.getLevel().getBlockState(be.getBlockPos().below());
        if (base != null && (base.is(com.nucleolab.plant.PlantContent.VESSEL_HULL.get())
                || base.is(net.minecraft.world.level.block.Blocks.IRON_BLOCK)
                || base.is(net.minecraft.world.level.block.Blocks.WAXED_CUT_COPPER))) {
            poses.translate(.5, 1, .5);
        } else {
            poses.translate(.5, .12, .5);
            poses.scale(.21f, .22f, .21f);
        }
        var pose = poses.last();
        // Fixed 3.2m tall outer guide cage pillars & magnetic latch collar
        for (float sx : new float[]{-0.28f, 0.20f}) {
            for (float sz : new float[]{-0.28f, 0.20f}) {
                PlantMeshHelper.box(out, pose, sx, 0.0f, sz, sx + 0.08f, 3.2f, sz + 0.08f, 0x627788, 255);
            }
        }
        PlantMeshHelper.box(out, pose, -0.34f, 0.0f, -0.34f, 0.34f, 0.28f, 0.34f, 0x3b4d5e, 255);
        PlantMeshHelper.box(out, pose, -0.32f, 1.45f, -0.32f, 0.32f, 1.68f, 0.32f, 0x4b5f70, 255);
        PlantMeshHelper.box(out, pose, -0.34f, 3.12f, -0.34f, 0.34f, 3.35f, 0.34f, 0x3b4d5e, 255);

        // Moving central boron-steel drive shaft + glowing indicator cap (red when SCRAMmed, cyan when active)
        int indicator = be.scrammed() ? 0xff4d45 : (ins < 0.85f ? 0x6ee7fc : 0xffc969);
        PlantMeshHelper.box(out, pose, -0.14f, 0.0f, -0.14f, 0.14f, 1.25f + lift, 0.14f, 0xc3d5e0, 255);
        PlantMeshHelper.box(out, pose, -0.22f, 1.05f + lift, -0.22f, 0.22f, 1.38f + lift, 0.22f, indicator, 255);
        poses.popPose();
    }
}
