package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.expedition.*;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.grid.*;
import com.nucleolab.grid.Pack;
import com.nucleolab.team.Access;
import java.util.LinkedHashMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** The demo uses the field guide drawing. No hidden blocks or pre-fitted vehicle inventory. */
final class ExtremeOutpost {
    private ExtremeOutpost(){}
    private static ItemStack pack(int n){
        var s=Grid.PACK.toStack();
        Pack.set(s,n);
        return s;
    }
    static int build(CommandSourceStack source)throws CommandSyntaxException{
        var site=new DemoStructures(source);
        var d=site.forward;
        var front=d.getOpposite();
        var origin=site.local(0,1,14);
        var drawing=DockPlan.of(d);
        var map=new LinkedHashMap<BlockPos,BlockState>();
        drawing.draw(origin,map);
        var barrel=site.local(-4,1,9);
        map.put(barrel,Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING,front));
        for(int x=-2;x<=2;x++)for(int z=2;z<=3;z++)
            map.put(site.local(x,0,z),Math.abs(x)==2?Blocks.WAXED_CUT_COPPER.defaultBlockState():Blocks.SMOOTH_STONE.defaultBlockState());
        for(int x=-2;x<=2;x++)map.put(site.local(x,0,1),Blocks.STONE_BRICK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING,d));
        var world=site.level;
        for(int x=-11;x<=11;x++)for(int z=1;z<=16;z++){
            boolean wing=Math.abs(x)>6;
            if(wing&&Math.abs(z-10)>1)continue;
            if(x*x+(z-10)*(z-10)>43&&!wing&&(Math.abs(x)>2||z>3))continue;
            for(int y=0;y<=(wing?4:z<=3?2:8);y++){
                var p=site.local(x,y,z);
                if(!site.accessible(p)||!world.isEmptyBlock(p)||PlannedPlacement.reserved(world,p))return site.blocked(p);
            }
        }
        var bounds=AABB.encapsulatingFullBlocks(site.local(-11,0,1),site.local(11,7,16));
        for(var e:world.getEntities((net.minecraft.world.entity.Entity)null,bounds,e->!e.isSpectator()
                &&(e.blocksBuilding||e instanceof LivingEntity)))return site.blocked(e.blockPosition());
        map.forEach(site::plan);
        if(!site.placeCampus())return 0;
        return PlannedPlacement.finish(()->{
            if(!(world.getBlockEntity(origin) instanceof KiloDock dock)
                    ||!(world.getBlockEntity(dock.terminal()) instanceof Outpost hub)
                    ||!hub.insert(pack(9000))||!dock.prime(FrontierContent.CARBIDE_NTR_FUEL_ROD.toStack()))
                return site.blocked(origin);
            var car=Rover.place(world,dock.garage().getBottomCenter(),front.toYRot());
            if(car!=null&&source.getEntity() instanceof ServerPlayer who)Access.placed(car,who);
            var battery=pack(20000);
            if(car!=null)car.install(battery);
            site.fill(barrel,Polar.Gear.ARM.item.toStack(),Polar.Gear.SHELL.item.toStack(),Polar.Gear.DISH.item.toStack(),
                    Polar.Gear.JET.item.toStack(),Expedition.SLATE.toStack(),Expedition.SLATE.toStack(),
                    Polar.CORE.toStack(3),Polar.PLATE.toStack(3),Grid.PACK.toStack(),
                    FrontierContent.CARBIDE_NTR_FUEL_ROD.toStack(),new ItemStack(Items.PAPER,6),
                    car==null?Expedition.KIT.toStack():ItemStack.EMPTY,battery);
            source.sendSuccess(()->Polar.msg("demo",barrel.toShortString()),false);
            return 1;
        });
    }
}
