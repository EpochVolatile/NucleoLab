package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.plant.PlantTopologyScanner;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** Renders volumetric internal core glow visible through the towering panoramic vessel windows. */
public final class PlantVesselRenderer implements BlockEntityRenderer<PlantReactorControllerBlockEntity> {
    public PlantVesselRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public AABB getRenderBoundingBox(PlantReactorControllerBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(be.reference()==null?18:32);
    }

    @Override public void render(PlantReactorControllerBlockEntity be, float partial, PoseStack poses,
                                 MultiBufferSource buffers, int light, int overlay) {
        float glow = be.visualGlow();
        int w = be.visualWidth(), h = be.visualHeight();
        if (be.getLevel() == null || glow <= 0.01f || w <= 0 || h <= 0) return;
        double time = (be.getLevel().getGameTime() % 24000 + partial) / 20.0;
        float pulse = 0.88f + 0.12f * (float) Math.sin(time * 2.8);
        if (be.reference()!=null) {
            var t=be.reference();
            var right=be.front().getCounterClockWise();
            float rx=Math.min(3.6f, Math.max(.49f,(t.diameter-2)*.45f));
            int low=(t==com.nucleolab.command.VesselGallery.Exhibit.PHWR || t==com.nucleolab.command.VesselGallery.Exhibit.PRODUCTION)
                    ?4:Math.max(2,h/5);
            float height=Math.min(h-low, 1+Math.max(2,h/3));
            boolean twin=t==com.nucleolab.command.VesselGallery.Exhibit.VHTR;
            for(int axis=twin?-6:0;axis<=6;axis+=12) {
                var offset=be.getBlockPos().relative(right,axis).relative(be.front().getOpposite(),t.axis()-4)
                        .subtract(be.getBlockPos());
                poses.pushPose();
                poses.translate(offset.getX()+.5,low-1,offset.getZ()+.5);
                var out=PlantMeshHelper.buffer(buffers);
                PlantMeshHelper.box(out,poses.last(),-rx,0,-rx,rx,height,rx,be.visualColor(),(int)(74*glow*pulse));
                float line=(float)(time*.52%1)*Math.max(.2f,height-.15f);
                PlantMeshHelper.box(out,poses.last(),-rx,line,-rx,rx,line+.14f,rx,0xbceeff,(int)(108*glow));
                poses.popPose();
            }
            return;
        }
        if(w<5 || h<7) return;
        var center = PlantTopologyScanner.vesselAt(be.getBlockPos(), be.front(), w, w / 2, 1, w / 2)
                .subtract(be.getBlockPos());
        float rx = (w - 2) * 0.46f;
        float ry = Math.max(2f, h - 2.4f);
        var out = PlantMeshHelper.buffer(buffers);
        poses.pushPose();
        poses.translate(center.getX() + 0.5, center.getY() + 0.1, center.getZ() + 0.5);
        int rgb = be.visualColor();
        // Outer soft volumetric halo + brighter inner nuclear core shimmer
        PlantMeshHelper.box(out, poses.last(), -rx, 0, -rx, rx, ry, rx, rgb, (int) (78 * glow * pulse));
        PlantMeshHelper.box(out, poses.last(), -rx * 0.65f, 0.4f, -rx * 0.65f,
                rx * 0.65f, ry - 0.4f, rx * 0.65f, rgb, (int) (115 * glow * pulse));
        // Rising thermal convection glow bands
        for (int i = 0; i < 4; i++) {
            float y = (float) (((time * 0.65 + i * 0.25) % 1.0) * (ry - 0.5f));
            PlantMeshHelper.box(out, poses.last(), -rx * 0.85f, y, -rx * 0.85f,
                    rx * 0.85f, y + 0.22f, rx * 0.85f, 0xffffff, (int) (70 * glow));
        }
        poses.popPose();
    }
}
