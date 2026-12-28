package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nucleolab.frontier.MonumentalScanner.Match;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Visual fittings on verified structural blocks. Local origin is the floor surface at
 * the instrument axis. Positive Z is towards the entrance, X is operator right. */
final class LandmarkScene {
    static void align(PoseStack p, Match hit, int localZ) {
        var c = hit.offset();
        p.translate(.5 + c.getX(), c.getY(), .5 + c.getZ());
        p.mulPose(Axis.YP.rotationDegrees(180 - hit.forward().toYRot()));
        p.translate(-.5, 0, localZ - .5);
    }

    static Match draw(BlockEntity be, float partial, PoseStack p, MultiBufferSource buffers, MonumentalKind kind) {
        var hit = ChamberEffects.locate(be, kind);
        if (hit == null) return null;
        p.pushPose();
        align(p, hit, 0);
        p.translate(.5, 0, .5);
        double time = (be.getLevel().getGameTime() % 24000 + partial) / 20.0;
        var model = new ChamberHardware(p, PlantMeshHelper.buffer(buffers), time);
        if(!hit.variant() || !com.nucleolab.frontier.ClassroomLayout.revised(kind))
            model.draw(kind, hit.variant());
        p.popPose();
        return hit;
    }

}
