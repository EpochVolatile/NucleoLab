package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.ic.NimCrateBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Pure-NeoForge 3D renderer showing modular NIM crate status LEDs & live pulse oscilloscope atop the rack. */
final class NimCrateRenderer implements BlockEntityRenderer<NimCrateBlockEntity> {
    NimCrateRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(NimCrateBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;

        pose.pushPose();
        // Small panel lamps sit on the top grille of the tabletop crate.
        if(be.getBlockState().getValue(com.nucleolab.machine.LabFixtures.HEAD)>0){
            pose.translate(.5,.935,.5);
            var face=be.getBlockState().getValue(com.nucleolab.machine.LabFixtures.FRONT);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180-face.toYRot()));
        }else pose.translate(.5, .495, .5);
        pose.scale(.75f, .25f, .80f);
        var p = pose.last();
        int hvCol = be.visualTripped() ? 0xFF4D6D : be.visualHvOn() ? 0x38BDF8 : 0x475569;
        int optCol = be.visualOptimal() ? 0x34D399 : 0xFACC15;
        int alpha = (int) (175 + 70 * Math.abs(Math.sin((t + partial) * 0.25)));
        PlantMeshHelper.box(out, p, -0.26f, 0.14f, -0.06f, -0.10f, 0.18f, 0.06f, hvCol, alpha);
        PlantMeshHelper.box(out, p, 0.10f, 0.14f, -0.06f, 0.26f, 0.18f, 0.06f, optCol, alpha);
        pose.popPose();
    }
}
