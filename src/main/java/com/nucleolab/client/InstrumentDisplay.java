package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nucleolab.geometry.FittingIndex;
import com.nucleolab.machine.FloorInstrumentBlock;
import com.nucleolab.machine.InstrumentLayout;
import com.nucleolab.machine.InstrumentSection;
import com.nucleolab.nobel.BlueprintScaleInspectorItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Mount live readouts on the housing. A teaching projection is visual only:
 * summoned for inspection, never a second solid instrument above the first. */
final class InstrumentDisplay<T extends BlockEntity> implements BlockEntityRenderer<T> {
    private final BlockEntityRenderer<T> delegate;

    private InstrumentDisplay(BlockEntityRenderer<T> delegate) { this.delegate = delegate; }

    static <T extends BlockEntity> BlockEntityRendererProvider<T> inspect(BlockEntityRendererProvider<T> source) {
        return context -> new InstrumentDisplay<>(source.create(context));
    }

    static void align(PoseStack pose, BlockEntity be) {
        var state = be.getBlockState();
        pose.translate(.5,0,.5);
        if (state.getBlock() instanceof FloorInstrumentBlock block) {
            var front = state.getValue(FloorInstrumentBlock.MODE).front;
            if (front != null) {
                var size = InstrumentLayout.size(block.equipmentId());
                pose.mulPose(Axis.YP.rotationDegrees(180-front.toYRot()));
                pose.translate(0,0,Math.max(0,size.depth()-16)/32.0);
                pose.scale(size.width()/16f,size.height()/16f,size.depth()/16f);
            }
        }
    }

    @Override public void render(T be, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (be instanceof com.nucleolab.metrology.StandardsBench meter && meter.room()!=null) {
            StandardsScene.draw(meter,partial,pose,buffers);
            return;
        }
        // Full halls have no compact FittingIndex entry. A valid server event
        // must be visible from the viewing gallery without targeting its console.
        if (FittingIndex.match(be) != null
                || be instanceof com.nucleolab.megascience.OnionColliderBlockEntity c && c.barrel()!=null
                || be instanceof com.nucleolab.nobel.BubbleChamberBlockEntity b && b.sceneAxis()!=null) {
            delegate.render(be,partial,pose,buffers,light,overlay);
            return;
        }
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || !(mc.hitResult instanceof BlockHitResult hit)
                || (!mc.player.isShiftKeyDown()
                && !mc.player.isHolding(stack -> stack.getItem() instanceof BlueprintScaleInspectorItem))) return;
        var pos = hit.getBlockPos();
        var state = mc.level.getBlockState(pos);
        if (state.getBlock() instanceof InstrumentSection) pos = InstrumentSection.root(state,pos);
        if (!be.getBlockPos().equals(pos)) return;
        pose.pushPose();
        var anchor = be.getBlockState();
        if (anchor.getBlock() instanceof FloorInstrumentBlock block) {
            var front = anchor.getValue(FloorInstrumentBlock.MODE).front;
            if (front != null) {
                var size = InstrumentLayout.size(block.equipmentId());
                double depth = Math.max(0,size.depth()-16)/32.0;
                pose.translate(-front.getStepX()*depth, size.height()/16.0-1, -front.getStepZ()*depth);
            }
        }
        delegate.render(be,partial,pose,buffers,light,overlay);
        pose.popPose();
    }

    @Override public AABB getRenderBoundingBox(T be) { return be instanceof com.nucleolab.metrology.StandardsBench bench && bench.room()!=null
                ? StandardsScene.bounds(bench) : delegate.getRenderBoundingBox(be).inflate(0,2,0); }
    @Override public boolean shouldRenderOffScreen(T be) { return delegate.shouldRenderOffScreen(be); }
    @Override public boolean shouldRender(T be, Vec3 camera) { return delegate.shouldRender(be,camera); }
    @Override public int getViewDistance() { return delegate.getViewDistance(); }
}
