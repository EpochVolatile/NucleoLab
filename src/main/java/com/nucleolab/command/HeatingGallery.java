package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.fusionlab.FusionLabContent;
import com.nucleolab.fusionlab.HeatingBench.Route;
import com.nucleolab.machine.FieldMeshes;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import static net.minecraft.world.level.block.Blocks.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS;

/** Two facing cutaways at the same scale as the adjacent fusion halls. */
final class HeatingGallery {
    private HeatingGallery() {}
    static int place(CommandSourceStack source,boolean preview) throws CommandSyntaxException{
        if(preview){
            source.sendSuccess(()->Component.translatable("nucleolab.scale.size","neutral_beam",13,13,9,18,0),false);
            return 1;
        }
        var plan=new FusionDemoBuilder(source);
        draw(plan,0,5);
        return plan.finish("neutral_beam",plan.at(-4,1,5),plan.at(1,1,3),13,18,8);
    }

    static void draw(FusionDemoBuilder b,int x,int z){
        for(int i=-13;i<=13;i++)for(int j=-3;j<=13;j++){
            boolean rim=Math.abs(i)==13||j==13;
            b.put(x+i,-1,z+j,rim?POLISHED_DEEPSLATE:i==4?WAXED_CUT_COPPER:
                    j==-2&&i%5==0?SEA_LANTERN:SMOOTH_STONE);
        }
        for(var t:Route.values()){
            boolean beam=t==Route.NBI;
            int cx=x+(beam?-4:9),r=beam?7:2;
            var face=b.forward.getOpposite();
            b.blocks.put(b.at(cx,0,z),t.foot(b.forward));
            b.blocks.put(b.at(cx,1,z),FusionLabContent.NBI_INJECTOR.get().defaultBlockState()
                    .setValue(AXIS,b.forward.getClockWise().getAxis()));
            b.put(cx,0,z+1,POLISHED_DEEPSLATE);
            b.blocks.put(b.at(cx,1,z+1),t.head(b.forward));
            b.plaque(b.at(cx+2,1,z),face,beam?"MITICA · NBI":"ITER · ICRH","原型 / Ref.",beam?"15×5×5 m":"4×6 straps");
            for(int i=-r;i<=r;i++){
                b.put(cx+i,0,z+4,beam?WAXED_CUT_COPPER:BLUE_CONCRETE);
                b.put(cx+i,0,z+7,POLISHED_DEEPSLATE);
                if(Math.abs(i)==r||i%3==0)
                    for(int j=5;j<=6;j++)b.put(cx+i,0,z+j,IRON_BLOCK);
                if(i%2==0)b.put(cx+i,0,z+4,SEA_LANTERN);
            }
            FieldMeshes.draw(t.mesh,b.forward,(p,s)->b.blocks.put(b.at(cx+p.getX(),1+p.getY(),z+6+p.getZ()),s));
            for(int sign:new int[]{-1,1}){
                int side=cx+sign*(r+1);
                for(int y=0;y<7;y++)b.put(side,y,z+9,y==5?SEA_LANTERN:POLISHED_DEEPSLATE);
                b.put(side,7,z+9,WAXED_CUT_COPPER);
                b.put(side-sign,7,z+9,IRON_BLOCK);
            }
            for(int i=-r;i<=r;i++)b.put(cx+i,8,z+9,WAXED_EXPOSED_COPPER_GRATE);
        }
        for(int i=0;i<4;i++){
            int column=x-10+4*i;
            b.plaque(b.at(column,1,z+3),b.forward.getOpposite(),
                    new String[]{"Source","Neutralizer","Ion dump","Calorimeter"}[i],
                    "原型 / Ref.",new String[]{"离子源 · 7 栅","中性化器","剩余离子收集","V 形量热器"}[i]);
        }
    }
}
