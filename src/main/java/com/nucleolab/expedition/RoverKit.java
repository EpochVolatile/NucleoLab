package com.nucleolab.expedition;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;

public final class RoverKit extends Item {
    RoverKit() { super(new Properties().stacksTo(1)); }
    @Override public InteractionResult useOn(UseOnContext ctx) {
        var p=ctx.getPlayer();
        if (p==null || p.isSpectator() || !p.mayBuild() || ctx.getClickedFace()!=Direction.UP)
            return InteractionResult.FAIL;
        if (!(ctx.getLevel() instanceof ServerLevel world)) return InteractionResult.SUCCESS;
        if(p instanceof net.minecraft.server.level.ServerPlayer pilot
                && !com.nucleolab.engineering.Precision.hull(pilot,ctx.getItemInHand())) return InteractionResult.FAIL;
        var target=ctx.getClickedPos().above();
        var side=ctx.getHorizontalDirection();
        var pos=target.getBottomCenter();
        // The nose and tail extend past the central three blocks.
        for (int x=-1;x<=1;x++) for (int z=-2;z<=2;z++) {
            var near=target.relative(side,z).relative(side.getClockWise(),x);
            if (!world.isLoaded(near) || !world.mayInteract(p,near)) return InteractionResult.FAIL;
        }
        var car=Rover.place(world,pos,side.toYRot());
        if (car==null) {
            p.displayClientMessage(Expedition.say("clearance"),true);
            return InteractionResult.FAIL;
        }
        if(p instanceof net.minecraft.server.level.ServerPlayer owner)com.nucleolab.team.Access.placed(car,owner);
        ctx.getItemInHand().consume(1,p);
        p.displayClientMessage(Expedition.say("tip.kit"),true);
        return InteractionResult.CONSUME;
    }
    @Override public void appendHoverText(ItemStack item,TooltipContext context,List<Component> lines,TooltipFlag flag) {
        lines.add(Expedition.say("tip.kit"));
    }
}
