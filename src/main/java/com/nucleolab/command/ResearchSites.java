package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.facility.SitePlan;
import com.nucleolab.xfel.*;
import java.util.LinkedHashMap;
import java.util.function.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** The same footprint is previewed, surveyed by the work queue and commissioned. */
final class ResearchSites {
    private ResearchSites(){}
    static int orbit(CommandSourceStack source,boolean preview)throws CommandSyntaxException{
        var p=source.getPlayerOrException();
        var plan=com.nucleolab.orbital.FlightPlan.of(p.getDirection());
        if(p.level().dimension()==net.minecraft.world.level.Level.END)
            plan.advise(p,p.blockPosition().relative(plan.forward,2));
        return place(source,p,preview,plan,plan.desk(),pos->{
            if(!(p.serverLevel().getBlockEntity(pos) instanceof com.nucleolab.orbital.Helm station))return false;
            station.demonstrate();
            return true;
        });
    }
    static int beam(CommandSourceStack source,boolean preview)throws CommandSyntaxException{
        var p=source.getPlayerOrException();
        var d=p.getDirection();
        var plan=PhotonHall.of(d);
        return place(source,p,preview,plan,plan.desk(),pos->{
            if(!(p.serverLevel().getBlockEntity(pos) instanceof BeamLine line))return false;
            line.demonstrate();
            return true;
        });
    }

    static int place(CommandSourceStack source,ServerPlayer p,boolean preview,SitePlan plan,BlockPos console,
                     Predicate<BlockPos> start){
        BlockPos origin=p.blockPosition().relative(plan.forward,2);
        var door=origin.offset(console);
        var states=new LinkedHashMap<BlockPos,BlockState>();
        plan.copy(origin,states);
        var box=BoundingBox.encapsulatingPositions(states.keySet()).orElseThrow();
        var a=new BlockPos(box.minX(),box.minY(),box.minZ());
        var b=new BlockPos(box.maxX(),box.maxY(),box.maxZ());
        source.sendSuccess(()->Xfel.text("size",box.getXSpan(),box.getYSpan(),box.getZSpan(),
                a.toShortString(),b.toShortString(),door.toShortString()),false);
        var bad=ScaleSites.obstruction(p,a,b);
        if(bad!=null){
            source.sendFailure(Component.translatable("command.nucleolab.blocked",bad.getX(),bad.getY(),bad.getZ()));
            return 0;
        }
        if(preview)return 1;
        if(!PlannedPlacement.place(source,p.serverLevel(),states))return 0;
        return PlannedPlacement.finish(()->start.test(door)?1:0);
    }
}
