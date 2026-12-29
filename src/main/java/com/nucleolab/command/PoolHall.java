package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.machine.Vault;
import com.nucleolab.reactor.GalleryPool;
import com.nucleolab.reactor.PoolBlueprint;
import com.nucleolab.reactor.PoolReactorControllerBlock;
import com.nucleolab.reactor.ReactorContent;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.StairBlock;
import static net.minecraft.world.level.block.Blocks.*;

/** Raised teaching pool with a dry observation aisle under the upper deck. */
final class PoolHall {
    private PoolHall() {}

    static int place(CommandSourceStack source,boolean preview) throws CommandSyntaxException {
        if(preview){
            source.sendSuccess(()->Component.translatable("nucleolab.scale.size","pool_reactor",8,8,20,20,0),false);
            return 1;
        }
        var d=new DemoStructures(source);
        var panel=d.local(0,9,7);
        var front=d.forward.getOpposite();
        for(var p:GalleryPool.parts()){
            var at=GalleryPool.at(panel,front,p.x(),p.y(),p.z());
            if(p.block()==AIR){
                if(!d.accessible(at)||!d.level.getBlockState(at).isAir())return d.blocked(at);
            }else{
                var s=p.block().defaultBlockState();
                if(p.block()==ReactorContent.CONTROLLER.get())s=s.setValue(PoolReactorControllerBlock.FACING,front);
                d.plan(at,s);
            }
        }
        // Heat exchanger, turbine and storage stay accessible from the front gallery.
        for(var p:PoolBlueprint.layer(3))d.plan(d.local(1-p.x(),9,6),p.block().defaultBlockState());
        var v=new Vault(d.forward,(x,y,z,s)->d.trim(d.local(x,y,z),s));
        for(int x=-7;x<=7;x++)for(int z=2;z<=20;z++){
            v.set(x,0,z,z%4==0?POLISHED_ANDESITE:SMOOTH_STONE);
            if(z>=4&&(Math.abs(x)<=5||z>=11)){
                v.set(x,8,z,Math.abs(x)==5||z==4||z==20?CYAN_CONCRETE:SMOOTH_QUARTZ);
                if(z==4||z==20||Math.abs(x)==7&&z>=12||Math.abs(x)==5&&z<11)v.set(x,9,z,IRON_BARS);
            }
        }
        for(int s:new int[]{-1,1}){
            for(int i=0;i<9;i++)for(int a=6;a<=7;a++){
                for(int h=0;h<i;h++)v.set(a*s,h,2+i,h==i-1?CYAN_TERRACOTTA:POLISHED_ANDESITE);
                d.plan(d.local(a*s,i,2+i),STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,d.forward));
            }
            for(int z:new int[]{5,8,12,16,19})v.column(5*s,z,1,7,Vault.CLINIC);
            v.column(8*s,5,0,14,Vault.STEEL);
            v.set(7*s,14,5,IRON_BLOCK);
            for(int z:new int[]{12,19})v.column(7*s,z,9,14,Vault.STEEL);
            for(int i=0;i<9;i++){
                for(int h=0;h<=i;h++)v.set(8*s,h,i+2,POLISHED_ANDESITE);
                v.set(8*s,i+1,i+2,IRON_BARS);
            }
            for(int z=7;z<=17;z++)v.set(2*s,12,z,WAXED_CUT_COPPER);
            for(int z:new int[]{7,17}){
                v.column(5*s,z,9,12,Vault.AMBER);
                v.strut(5*s,12,z,2*s,12,z,IRON_BLOCK);
            }
            for(int h=1;h<=7;h++)v.set(s>0?3:-4,h,12,h%2==0?YELLOW_CONCRETE:BLACK_CONCRETE);
            for(int z=9;z<=15;z+=3)v.set(4*s,7,z,SEA_LANTERN);
        }
        v.barrel(0,14,5,7,4,14,4,false,Vault.CLINIC);
        FieldMeshes.draw("bridgecart",d.forward,(p,b)->d.plan(d.local(p.getX(),13+p.getY(),12+p.getZ()),b));
        v.set(0,12,12,CHAIN);
        v.set(0,11,12,END_ROD);
        if(!d.place())return 0;
        return PlannedPlacement.finish(()->d.warmPool(panel)?d.built("pool",panel):0);
    }
}
