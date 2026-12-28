package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.accelerator.RingAcceleratorBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for Isochronous Cyclotron, FODO Synchrotron Storage Ring & LWFA — scales to 15 m 1:1 relativistic ring! */
final class RingAcceleratorRenderer implements BlockEntityRenderer<RingAcceleratorBlockEntity> {
    RingAcceleratorRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(RingAcceleratorBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(RingAcceleratorBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.LINAC_RING_1TO1);
        if(!com.nucleolab.LabClientConfig.CHAMBERS.get())return;
        boolean expanded = match != null && be.monumentalScale();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        double ang = ((t + partial) * 0.25) % (Math.PI * 2.0);
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        int ringCol = be.modeOrdinal() == 0 ? 0x0EA5E9 : be.modeOrdinal() == 1 ? 0x22C55E : 0xA855F7;
        if (expanded) {
            pose.translate(0.5, 1.8, 0.5);
            var p = pose.last();
            int bunches = 6;
            for (int b = 0; b < bunches; b++) {
                double a = ang + b * (Math.PI * 2.0 / bunches);
                float bx = (float) (Math.cos(a) * 6.5);
                float bz = (float) (Math.sin(a) * 6.5);
                if(be.visualStored())PlantMeshHelper.bunch(out,p,bx,0,bz,bz*.025f,-bx*.025f);
                PlantMeshHelper.box(out, p, bx - 0.22f, -0.18f, bz - 0.22f, bx + 0.22f, 0.18f, bz + 0.22f,
                        be.visualStored() ? 0xFEF08A : ringCol, 220);
            }
        } else {
            pose.translate(0.5, 1.0, 0.5);
            var p = pose.last();
            for (int k = 0; k < 8; k++) {
                double a = k * Math.PI / 4.0;
                float cx = (float) (Math.cos(a) * 0.30);
                float cz = (float) (Math.sin(a) * 0.30);
                PlantMeshHelper.box(out, p, cx - 0.07f, 0.06f, cz - 0.07f, cx + 0.07f, 0.22f, cz + 0.07f, ringCol, 200);
            }
            if (be.visualStored()) {
                float bx = (float) (Math.cos(ang) * 0.30);
                float bz = (float) (Math.sin(ang) * 0.30);
                if(be.visualStored())PlantMeshHelper.bunch(out,p,bx,0,bz,bz*.025f,-bx*.025f);
                PlantMeshHelper.box(out, p, bx - 0.05f, 0.22f, bz - 0.05f, bx + 0.05f, 0.32f, bz + 0.05f, 0xFEF08A, 245);
            }
        }
        pose.popPose();
    }
}
