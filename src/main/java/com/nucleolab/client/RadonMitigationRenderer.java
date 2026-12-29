package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.applied.RadonMitigationBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Cutaway demonstrator on the mitigation teaching console. */
final class RadonMitigationRenderer implements BlockEntityRenderer<RadonMitigationBlockEntity> {
    RadonMitigationRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(RadonMitigationBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if(!ShaftArt.nearby(be))return;
        var out=PlantMeshHelper.buffer(buffers);
        float phase=ShaftArt.angle(be,partial,com.nucleolab.physics.feedback.Drive.Shaft.FAN,be.subSlabFan()?1:0);
        pose.pushPose();
        pose.translate(.75,.91,.5625);
        pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90));
        ShaftArt.impeller(out,pose,phase,.124f,4,.15f);
        pose.popPose();
        int col=be.safeLocked()?0x50edb7:0xff7651;
        PlantMeshHelper.box(out,pose.last(),.694f,.318f,.18f,.805f,.412f,.19f,col,206);
    }
}
