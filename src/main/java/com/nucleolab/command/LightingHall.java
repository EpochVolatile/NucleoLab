package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.climate.ClimateContent;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.light.*;
import com.nucleolab.machine.Vault;
import com.nucleolab.power.PowerContent;
import java.util.LinkedHashMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.light.Lighting.*;
import static net.minecraft.world.level.block.Blocks.*;

/** An electrically lit teaching shed, with a comparison rack in the side aisle.
 * No hidden lamps, filled battery, time change or forced chunks. */
final class LightingHall {
    private final DemoStructures site;
    private final Vault pen;
    private final Direction front;
    private final LinkedHashMap<BlockPos,BlockState> line = new LinkedHashMap<>();

    private LightingHall(CommandSourceStack source) throws CommandSyntaxException {
        site = new DemoStructures(source);
        front = site.forward.getOpposite();
        pen = new Vault(site.forward,(x,y,z,state) -> site.trim(site.local(x,y,z),state));
    }

    static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new LightingHall(source).create(source);
    }
    private void frame() {
        for (int z=4; z<=16; z++) for (int x=-8; x<=8; x++) {
            var edge = Math.abs(x)==8 || z==16;
            Block tile = edge ? POLISHED_DEEPSLATE : z==5 || z==13 ? CYAN_TERRACOTTA :
                    Math.abs(x)==2 ? YELLOW_TERRACOTTA : SMOOTH_STONE;
            pen.set(x,1,z,tile);
            if (edge || z==4) pen.set(x,0,z,WAXED_CUT_COPPER);
            if (edge) pen.set(x,2,z,IRON_BARS);
        }
        for (int x=-2; x<=2; x++) {
            for (int z=1; z<=2; z++) {
                if (z==2) pen.set(x,0,z,POLISHED_DEEPSLATE);
                site.plan(site.local(x,z-1,z),STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,site.forward));
            }
            pen.set(x,0,3,DEEPSLATE_BRICKS);
            pen.set(x,1,3,SMOOTH_STONE);
        }
        var materials = new Vault.Finish(POLISHED_DEEPSLATE,WAXED_CUT_COPPER,LIGHT_BLUE_STAINED_GLASS);
        pen.barrel(0,7,3,8,3,14,4,false,materials);
        for (int x : new int[]{-8,8}) {
            for (int z : new int[]{4,8,12,16}) {
                for (int y=2;y<=7;y++) site.plan(site.local(x,y,z),
                        (y==2||y==6 ? WAXED_CUT_COPPER : QUARTZ_PILLAR).defaultBlockState());
            }
            for (int z : new int[]{6,10,14}) pen.bow(x,5,z,2,1.25,true,false);
            for (int z=4; z<=16; z++) pen.set(x,6,z,POLISHED_DEEPSLATE);
        }
        for (int z : new int[]{4,16}) {
            pen.bow(0,6,z,8,3,false,false);
            for (int x : new int[]{-6,6}) {
                pen.set(x,7,z,WAXED_CHISELED_COPPER);
                pen.set(x,8,z,WAXED_CUT_COPPER);
            }
        }
        // Longitudinal support over the open floor with droppers to the two ceiling routes.
        for (int x=-7;x<=7;x++) pen.set(x,7,9,POLISHED_DEEPSLATE);
        for (int x : new int[]{-4,0,5}) {
            for (int y=8;y<=10;y++) pen.set(x,y,9,IRON_BARS);
            for (int z=6;z<9;z++) pen.set(x,7,z,POLISHED_DEEPSLATE);
        }
        for (int z=6;z<=9;z++) pen.set(-4,6,z,WAXED_CUT_COPPER_SLAB);
    }

    private void wire(int x,int y,int z) { line.put(site.local(x,y,z), WIRE.get().defaultBlockState()); }
    private void lamp(int x, int y, int z, LightBlock b) {
        line.put(site.local(x,y,z), b.defaultBlockState().setValue(LightBlock.FACE,front));
    }
    private void circuit() {
        lamp(0,3,9,FEED.get());
        // Cross the rear aisle above a standing player, not at head height.
        for(int x=-1;x>=-3;x--) wire(x,5,9);
        for(int z=6;z<=9;z++) wire(-4,5,z);
        lamp(-4,4,6,STRIP.get());
        for(int y=4;y<=6;y++) wire(0,y,9);
        for(int z=6;z<9;z++) wire(0,6,z);
        lamp(0,5,6,BAY.get());
        for(int x=1;x<=5;x++) wire(x,6,9);
        // Drop at the back of the yoke. Keep the turn by the pool free of floor cables.
        for(int z=7;z<9;z++) wire(5,6,z);
        for(int y=2;y<=5;y++) wire(5,y,7);
        wire(5,2,6);
        lamp(5,3,6,FLOOD.get());
        line.forEach((p,state)->site.plan(p,state.getBlock() instanceof Wire ? Wire.align(state,p,line) : state));
    }

    private int create(CommandSourceStack source) {
        // Keep the walking surface, overhead clearance and stair approach clear too.
        for(int z=1;z<=16;z++) {
            int width=z<4?2:8;
            int low=z==1?0:1;
            for(int x=-width;x<=width;x++) for(int y=low;y<=(z<4?3:6);y++){
                var p=site.local(x,y,z);
                if(!site.accessible(p) || !site.level.isEmptyBlock(p)) return site.blocked(p);
            }
        }
        var panel=site.local(1,2,10);
        site.addPool(panel,3);
        site.plan(site.local(1,2,9), PowerContent.EXCHANGER.get().defaultBlockState());
        site.plan(site.local(0,2,9), PowerContent.TURBINE.get().defaultBlockState());
        frame();
        circuit();
        var box=site.local(-3,3,5);
        pen.set(-3,2,5,POLISHED_DEEPSLATE);
        site.plan(box,BARREL.defaultBlockState().setValue(BarrelBlock.FACING,front));
        for(int z : new int[]{7,9,11}) {
            pen.set(-6,2,z,CHISELED_QUARTZ_BLOCK);
            pen.set(-7,2,z,POLISHED_DEEPSLATE);
            pen.set(-7,3,z,WAXED_CUT_COPPER);
        }
        var torch=Lighting.TORCH.get().defaultBlockState();
        site.plan(site.local(-6,3,7),torch.setValue(HandTorch.FIRE,0));
        site.plan(site.local(-6,3,9),torch);
        site.plan(site.local(-6,3,11),torch.setValue(HandTorch.OUT,site.forward.getClockWise()));
        site.signAt(site.local(-7,4,7));
        site.signAt(site.local(7,3,6));
        pen.set(7,2,6,WAXED_CUT_COPPER);
        if(!site.placeCampus()) return 0;
        return PlannedPlacement.finish(() -> {
            if(!site.warmPool(panel))return 0;
            site.label(site.local(-7,4,7),Component.literal("12 000 t"),Component.literal("14 > 10 > 5 > 0"));
            site.label(site.local(7,3,6),Component.literal("1 + 2 + 3"),Component.literal("6 FE/t"));
            site.fill(box,GuideContent.NOTEBOOK.toStack(),WICK.toStack(8),new ItemStack(Items.TORCH,4),
                    WIRE.toStack(28),STRIP.toStack(2),BAY.toStack(),FLOOD.toStack(),FEED.toStack(),
                    new ItemStack(Items.LEVER),new ItemStack(Items.COMPARATOR), ClimateContent.SCANNER.toStack());
            source.sendSuccess(() -> say("demo",box.getX(),box.getY(),box.getZ()),false);
            return 1;
        });
    }
}
