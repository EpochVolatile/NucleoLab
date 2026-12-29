package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.grid.*;
import com.nucleolab.hv.*;
import com.nucleolab.hv.LineShape.Kind;
import com.nucleolab.light.*;
import com.nucleolab.light.LightBlock;
import com.nucleolab.power.PowerContent;
import java.util.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import static net.minecraft.world.level.block.Blocks.*;

/** A live, initially empty receiving yard. No initialized electricity or heat. */
final class HighVoltageCorridor {
    private final DemoStructures site;
    private final Direction front;
    private final Map<BlockPos,BlockState> machines=new LinkedHashMap<>();
    private final List<BlockPos> bases=new ArrayList<>();
    private HighVoltageCorridor(CommandSourceStack s)throws CommandSyntaxException{
        site=new DemoStructures(s);front=site.forward.getOpposite();
    }
    static int build(CommandSourceStack s)throws CommandSyntaxException{return new HighVoltageCorridor(s).draw(s);}
    private BlockPos p(int x,int y,int z){return site.local(x,y,z);}
    private void shell(int x,int y,int z,Block b){site.trim(p(x,y,z),b.defaultBlockState());}
    private void machine(BlockPos pos,BlockState state){
        if(machines.putIfAbsent(pos,state)!=null)throw new IllegalArgumentException("Overlapping service bays at "+pos);
    }
    private void line(Kind k,int x,int z){
        var root=p(x,2,z);
        bases.add(root);
        LineShape.draw(root,k,front,this::machine);
    }
    private void grid(int x,int y,int z,GridBlock b,int step){
        machine(p(x,y,z),b.defaultBlockState().setValue(GridBlock.FACE,front).setValue(GridBlock.MODE,step));
    }
    private void pad(int cx,int cz,int rx,int rz,Block stripe){
        for(int x=-rx;x<=rx;x++)for(int z=-rz;z<=rz;z++){
            double r=x*x/(double)(rx*rx)+z*z/(double)(rz*rz);
            if(r>1.05||cz+z<3)continue;
            shell(cx+x,1,cz+z,r>.87?POLISHED_DEEPSLATE:r>.70?stripe:SMOOTH_STONE);
            if(r>.87||x%4==0&&z%3==0)shell(cx+x,0,cz+z,DEEPSLATE_BRICKS);
        }
    }
    private void promenade(){
        for(int x=-2;x<=2;x++)for(int z=1;z<=2;z++){
            if(z==2)shell(x,0,z,DEEPSLATE_BRICKS);
            site.plan(p(x,z-1,z),STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,site.forward));
        }
        for(int z=3;z<=78;z++){
            int x=z<6?0:Math.min(4,z-6);
            for(int n=-1;n<=1;n++)shell(x+n,1,z,n==0?SMOOTH_STONE:z%4==0?YELLOW_TERRACOTTA:POLISHED_ANDESITE);
            if(z%6==0)for(int n:new int[]{-1,1})shell(x+n,0,z,DEEPSLATE_BRICKS);
            if(z>=18&&z<=72&&z%9==0){
                shell(x+2,0,z,POLISHED_DEEPSLATE);shell(x+2,1,z,WAXED_CUT_COPPER);
                shell(x+2,2,z,DEEPSLATE_BRICK_WALL);shell(x+2,3,z,END_ROD);
            }
        }
    }
    private void utility(){
        grid(1,2,81,Grid.HUB.get(),0);grid(2,2,81,Grid.RACK.get(),0);
        for(int x=-6;x<=-1;x++)machine(p(x,2,81),Grid.BUS.get().defaultBlockState());
        machine(p(1,3,81),Grid.BUS.get().defaultBlockState());
        for(int x=1;x<=8;x++)machine(p(x,4,81),Grid.BUS.get().defaultBlockState());
        grid(5,3,81,Grid.TAP.get(),0);
        machine(p(5,2,81),Lighting.FEED.get().defaultBlockState().setValue(LightBlock.FACE,front));
        grid(8,3,81,Grid.TAP.get(),1);
        grid(8,2,81,Grid.BANK.get(),2);
        for(int y=2;y<=6;y++)machine(p(5,y,82),Lighting.WIRE.get().defaultBlockState());
        for(int x=4;x<=9;x++)if(x!=5)machine(p(x,6,82),Lighting.WIRE.get().defaultBlockState());
        for(int x:new int[]{4,9})machine(p(x,5,82),Lighting.BAY.get().defaultBlockState().setValue(LightBlock.FACE,front));
        // Copper bow canopy with a glazed inspection strip over the low-voltage switchboard.
        for(int z=79;z<=84;z++){
            boolean rib=z==79||z==84;
            for(int x=3;x<=10;x++){
                int h=x==3||x==10?6:x==4||x==9?7:8;
                shell(x,h,z,rib?WAXED_OXIDIZED_CUT_COPPER:CYAN_STAINED_GLASS);
                if(rib&&(x==3||x==10))for(int y=2;y<h;y++)
                    shell(x,y,z,y==2?POLISHED_DEEPSLATE:y==h-1?WAXED_CUT_COPPER:QUARTZ_PILLAR);
            }
        }
    }
    private int draw(CommandSourceStack source){
        var panel=p(-3,2,9);
        var face=site.forward.getClockWise();
        site.addPool(panel,3,face);
        machine(p(-2,2,9),PowerContent.EXCHANGER.get().defaultBlockState());
        machine(p(-1,2,9),PowerContent.TURBINE.get().defaultBlockState());
        machine(p(1,2,9),LEVER.defaultBlockState().setValue(LeverBlock.FACE,AttachFace.FLOOR).setValue(LeverBlock.FACING,front));
        for(int z:new int[]{10,46,82})line(Kind.PYLON,0,z);
        line(Kind.BOOST,0,9);line(Kind.DROP,0,81);line(Kind.STORE,-7,81);
        utility();
        for(int z:new int[]{10,46}){
            var span=new Span(p(0,2,z),p(0,2,z+36),front,front,false);
            for(var pos:span.cells())if(!site.accessible(pos)||!site.level.isEmptyBlock(pos))return site.blocked(pos);
        }
        var box=p(3,2,6);
        site.signAt(box.above());
        shell(3,2,6,BARREL);
        promenade();
        pad(-1,10,9,8,WAXED_CUT_COPPER);
        pad(0,46,6,6,YELLOW_TERRACOTTA);
        pad(0,82,14,9,WAXED_OXIDIZED_CUT_COPPER);
        machines.forEach((p,s)->site.plan(p,s.getBlock() instanceof Bus?Bus.align(s,p,machines):
                s.getBlock() instanceof Wire?Wire.align(s,p,machines):s));
        if(!site.placeCampus())return 0;
        return PlannedPlacement.finish(()->{
            var level=site.level;
            for(var base:bases){
                if(!(level.getBlockEntity(base) instanceof LineEntity unit)||!unit.intact(level))return 0;
                unit.commission();
            }
            for(int z:new int[]{10,46}){
                var result=LineLedger.get(level).connect(level,p(0,2,z),p(0,2,z+36),null,false);
                if(!result.equals("ok")){source.sendFailure(HighVoltage.msg(result));return 0;}
            }
            if(!site.warmPool(panel,face))return 0;
            if(level.getBlockEntity(p(5,2,81)) instanceof Feed feed)feed.receiveFromGrid();
            site.label(box.above(),Component.literal("400 V / 10 kV"),Component.literal("2 × 36 m"));
            site.fill(box,HighVoltage.SPOOL.toStack(3),HighVoltage.PYLON.toStack(2),HighVoltage.DROP.toStack(),
                    Grid.BUS.toStack(12),Grid.PACK.toStack(),Grid.BANK.toStack(),new ItemStack(Items.LEVER));
            source.sendSuccess(()->HighVoltage.msg("demo"),false);
            return 1;
        });
    }
}
