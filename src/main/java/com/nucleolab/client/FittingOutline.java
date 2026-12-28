package com.nucleolab.client;

import com.nucleolab.NucleoLab;
import com.nucleolab.geometry.FittingIndex;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;

@EventBusSubscriber(modid=NucleoLab.MODID, value=Dist.CLIENT)
public final class FittingOutline {
    private FittingOutline() {}

    @SubscribeEvent public static void highlight(RenderHighlightEvent.Block event) {
        var level = Minecraft.getInstance().level;
        var pos = event.getTarget().getBlockPos();
        if (level == null || !level.isEmptyBlock(pos)) return;
        var shape = FittingIndex.shape(level,pos);
        if (shape.isEmpty()) return;
        var camera = event.getCamera().getPosition();
        var stack = event.getPoseStack();
        stack.pushPose();
        stack.translate(pos.getX()-camera.x,pos.getY()-camera.y,pos.getZ()-camera.z);
        var out = event.getMultiBufferSource().getBuffer(RenderType.lines());
        var p = stack.last();
        shape.forAllEdges((x,y,z,u,v,w) -> {
            float a = (float)Math.signum(u-x), b = (float)Math.signum(v-y), c = (float)Math.signum(w-z);
            out.addVertex(p,(float)x,(float)y,(float)z).setColor(32,190,208,185).setNormal(p,a,b,c);
            out.addVertex(p,(float)u,(float)v,(float)w).setColor(32,190,208,185).setNormal(p,a,b,c);
        });
        stack.popPose();
    }
}
