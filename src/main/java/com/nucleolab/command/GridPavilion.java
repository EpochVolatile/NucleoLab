package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.grid.*;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.light.*;
import com.nucleolab.machine.Vault;
import com.nucleolab.power.PowerContent;
import java.util.LinkedHashMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

import static net.minecraft.world.level.block.Blocks.*;

/** A radial glass lantern over one independent microgrid. Real turbine output,
 * two empty drawers, two lighting circuits and two adjustable test banks. */
final class GridPavilion {
    private final DemoStructures site;
    private final Vault pen;
    private final Direction front;
    private final LinkedHashMap<BlockPos,BlockState> line=new LinkedHashMap<>();

    private GridPavilion(CommandSourceStack source) throws CommandSyntaxException {
        site=new DemoStructures(source);
        front=site.forward.getOpposite();
        pen=new Vault(site.forward,(x,y,z,state)->site.trim(site.local(x,y,z),state));
    }
    static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new GridPavilion(source).create(source);
    }

    private static int radius(int x,int z) { return x*x*64+(z-11)*(z-11)*100; }
    private void hall() {
        for (int z=3;z<=19;z++) for (int x=-10;x<=10;x++) {
            int r=radius(x,z);
            if (r>7040) continue;
            boolean edge=r>=5790;
            Block floor=edge ? POLISHED_DEEPSLATE : r>4780 ? WAXED_OXIDIZED_CUT_COPPER :
                    Math.abs(x)==2 && z<8 ? YELLOW_TERRACOTTA : SMOOTH_STONE;
            pen.set(x,1,z,floor);
            if (edge) {
                pen.set(x,0,z,DEEPSLATE_BRICKS);
            }
        }
        for (int x=-2;x<=2;x++) {
            for (int z=1;z<=2;z++) {
                if (z==2) pen.set(x,0,z,DEEPSLATE_BRICKS);
                site.plan(site.local(x,z-1,z),STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,site.forward));
            }
        }
        var finish=new Vault.Finish(POLISHED_DEEPSLATE,WAXED_CUT_COPPER,CYAN_STAINED_GLASS);
        pen.lantern(0,7,11,10,8,4,2,12,0,finish);
        for (int sign:new int[]{-1,1}) {
            for (int[] foot:new int[][]{{10,11},{9,7},{9,15},{5,4},{5,18}}) {
                int x=foot[0]*sign, z=foot[1];
                pen.set(x,1,z,POLISHED_DEEPSLATE);
                for (int y=2;y<=7;y++) site.plan(site.local(x,y,z),
                        (y==2||y==6||y==7 ? WAXED_CUT_COPPER : QUARTZ_PILLAR).defaultBlockState());
            }
            pen.bow(sign*9,5,11,4,1.8,true,false);
            pen.strut(sign*9,6,7,sign*6,7,9,POLISHED_DEEPSLATE);
        }
        // Tangential sections bridge diagonal steps in the floor edge.
        // Keep the whole five-block stair landing clear.
        var rail=new Vault(site.forward,(x,y,z,s)->{
            if (Math.abs(x)<=2 && z<8) return;
            pen.set(x,0,z,DEEPSLATE_BRICKS);
            pen.set(x,1,z,POLISHED_DEEPSLATE);
            site.trim(site.local(x,y,z),s);
        });
        rail.ring(0,2,11,9.85,7.85);
        pen.bow(0,5,4,5,2.6,false,false);
        pen.bow(0,5,18,5,2.6,false,false);
        for (int x=-8;x<=8;x++) pen.set(x,7,9,POLISHED_DEEPSLATE);
        for (int x:new int[]{-5,0,4,7}) {
            for (int y=8;y<=10;y++) pen.set(x,y,9,IRON_BARS);
            pen.set(x,6,9,WAXED_CUT_COPPER_SLAB);
        }
        for (int x=-6;x<=0;x++) pen.set(x,7,6,POLISHED_DEEPSLATE);
        for (int z=7;z<=9;z++) pen.set(-6,7,z,POLISHED_DEEPSLATE);
        for (int y=8;y<=9;y++) pen.set(0,y,6,IRON_BARS);
        for (int x=-6;x<=0;x++) pen.set(x,7,11,POLISHED_DEEPSLATE);
        for (int z=10;z<=11;z++) pen.set(-6,7,z,POLISHED_DEEPSLATE);
        for (int y=8;y<=10;y++) pen.set(-4,y,11,IRON_BARS);
        for (int z=10;z<=11;z++) pen.set(6,7,z,POLISHED_DEEPSLATE);
        pen.set(6,6,11,WAXED_CUT_COPPER_SLAB);
    }

    private void unit(int x,int y,int z,GridBlock device,int setting) {
        line.put(site.local(x,y,z),device.defaultBlockState().setValue(GridBlock.FACE,front).setValue(GridBlock.MODE,setting));
    }
    private void trunk(int x,int y,int z) { line.put(site.local(x,y,z),Grid.BUS.get().defaultBlockState()); }
    private void wire(int x,int y,int z) { line.put(site.local(x,y,z),Lighting.WIRE.get().defaultBlockState()); }
    private void lamp(int x,int y,int z,LightBlock lamp) {
        line.put(site.local(x,y,z),lamp.defaultBlockState().setValue(LightBlock.FACE,front));
    }
    private void network() {
        unit(0,3,10,Grid.HUB.get(),0);
        unit(1,3,10,Grid.RACK.get(),0);
        trunk(0,4,10);
        trunk(0,5,10);
        for (int x=-5;x<=7;x++) trunk(x,5,9);
        int[] columns={-5,4,7};
        for (int i=0;i<columns.length;i++) {
            int x=columns[i];
            pen.set(x,2,9,i==0?RED_TERRACOTTA:i==1?BLUE_TERRACOTTA:YELLOW_TERRACOTTA);
            unit(x,4,9,Grid.TAP.get(),i);
            if (i!=0) unit(x,3,9,Grid.BANK.get(),i==1?2:1);
        }
        lamp(-5,3,9,Lighting.FEED.get());
        for (int y=3;y<=6;y++) wire(-6,y,9);
        for (int z=6;z<9;z++) wire(-6,6,z);
        for (int x=-5;x<=0;x++) wire(x,6,6);
        wire(-4,5,6);
        lamp(-4,4,6,Lighting.STRIP.get());
        lamp(0,5,6,Lighting.BAY.get());
        for (int z=10;z<=11;z++) wire(-6,6,z);
        for (int x=-5;x<=0;x++) wire(x,6,11);
        lamp(0,5,11,Lighting.BAY.get());

        // Let an outage be visible even with no menu open. The court loses
        // its floodlight while the red overhead route stays on until empty.
        trunk(6,5,10);
        trunk(6,5,11);
        unit(6,4,11,Grid.TAP.get(),2);
        pen.set(6,2,11,YELLOW_TERRACOTTA);
        lamp(6,3,11,Lighting.FEED.get());
        wire(5,3,11);
        wire(5,2,11);
        wire(5,2,10);
        lamp(5,3,10,Lighting.FLOOD.get());
        line.forEach((p,s)->site.plan(p,s.getBlock() instanceof Bus ? Bus.align(s,p,line) :
                s.getBlock() instanceof Wire ? Wire.align(s,p,line) : s));
    }
    private int create(CommandSourceStack source) {
        for (int z=1;z<=19;z++) for (int x=-10;x<=10;x++) {
            if (z<3 ? Math.abs(x)>2 : radius(x,z)>7040) continue;
            for (int y=z==1 ? 0 : 1;y<=(z<3?3:6);y++) {
                var p=site.local(x,y,z);
                if (!site.accessible(p) || !site.level.isEmptyBlock(p)) return site.blocked(p);
            }
        }
        var panel=site.local(1,2,11);
        site.addPool(panel,3);
        site.plan(site.local(1,2,10),PowerContent.EXCHANGER.get().defaultBlockState());
        site.plan(site.local(0,2,10),PowerContent.TURBINE.get().defaultBlockState());
        hall();
        network();
        var box=site.local(3,3,6);
        pen.set(3,2,6,POLISHED_DEEPSLATE);
        site.plan(box,BARREL.defaultBlockState().setValue(BarrelBlock.FACING,front));
        site.signAt(site.local(3,4,6));
        if (!site.placeCampus()) return 0;
        return PlannedPlacement.finish(() -> {
            if(!site.warmPool(panel))return 0;
            if (site.level.getBlockEntity(site.local(-5,3,9)) instanceof Feed feed) feed.receiveFromGrid();
            if (site.level.getBlockEntity(site.local(6,3,11)) instanceof Feed court) court.receiveFromGrid();
            if (site.level.getBlockEntity(site.local(1,3,10)) instanceof Frame frame) {
                frame.insert(Grid.PACK.toStack());
                frame.insert(Grid.PACK.toStack());
            }
            site.label(site.local(3,4,6),Component.literal("5 + 12 + 7"),Component.literal("24 FE/t"));
            site.fill(box,GuideContent.NOTEBOOK.toStack(),Grid.PACK.toStack(),Grid.PACK.toStack(),
                    Grid.BUS.toStack(16),Grid.TAP.toStack(3),Grid.BANK.toStack(),Lighting.FEED.toStack(),
                    Lighting.WIRE.toStack(16),Lighting.STRIP.toStack(),new ItemStack(Items.LEVER),new ItemStack(Items.COMPARATOR));
            source.sendSuccess(()->Grid.say("demo",box.getX(),box.getY(),box.getZ()),false);
            return 1;
        });
    }
}
