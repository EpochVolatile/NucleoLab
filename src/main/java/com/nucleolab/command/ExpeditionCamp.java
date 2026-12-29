package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.expedition.*;
import com.nucleolab.grid.*;
import com.nucleolab.isotope.*;
import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.light.*;
import com.nucleolab.physics.apps.SourceModel.Isotope;
import com.nucleolab.radiation.RadiationContent;
import java.util.LinkedHashMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.AABB;
import static net.minecraft.world.level.block.Blocks.*;

/** An analogue habitat, a two-seat electric rover and a field comparison on one continuous deck. */
final class ExpeditionCamp {
    private final DemoStructures site;
    private final Direction front;
    private final LinkedHashMap<BlockPos,BlockState> wiring=new LinkedHashMap<>();
    private final LinkedHashMap<BlockPos,BlockState> structure=new LinkedHashMap<>();

    private ExpeditionCamp(CommandSourceStack source) throws CommandSyntaxException {
        site=new DemoStructures(source);
        front=site.forward.getOpposite();
    }
    static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new ExpeditionCamp(source).place(source);
    }
    private BlockPos p(int x,int y,int z) { return site.local(x,y,z); }
    private void draw(int x,int y,int z,Block block) { draw(x,y,z,block.defaultBlockState()); }
    private void draw(int x,int y,int z,BlockState state) { structure.put(p(x,y,z),state); }
    private void wire(int x,int y,int z) { wiring.put(p(x,y,z),Lighting.WIRE.get().defaultBlockState()); }
    private void lamp(int x,int y,int z,LightBlock light) {
        wiring.put(p(x,y,z),light.defaultBlockState().setValue(LightBlock.FACE,front));
    }
    private void stairs(int x,int y,int z,Block block,Direction facing) {
        draw(x,y,z,block.defaultBlockState().setValue(StairBlock.FACING,facing));
    }

    private void section(String id,int x,int y,int z) {
        FieldMeshes.draw(id,site.forward,(o,s)->draw(x+o.getX(),y+o.getY(),z+o.getZ(),s));
    }
    private static boolean platform(int x,int z) { return x*x+z*z<=36; }
    private void habitat() {
        for (int x=-6;x<=6;x++) for (int z=-6;z<=6;z++) {
            int r=x*x+z*z;
            if (platform(x,z)) draw(x-10,0,z+10,r>24?POLISHED_DEEPSLATE:
                    x==0 || z==0?WAXED_EXPOSED_CUT_COPPER:SMOOTH_STONE);
        }
        for (int x=-5;x<=-3;x++) for (int z=8;z<=12;z++)
            draw(x,0,z,z==10?SMOOTH_STONE:(z&1)==1?WAXED_OXIDIZED_CUT_COPPER:POLISHED_DEEPSLATE);
        section("analog",-10,0,10);
        section("reception",-10,1,2);
        // A straight flight to the mezzanine. Leave both headroom and a
        // landing, including the diagonal corner beneath the crown.
        for (int i=0;i<4;i++) {
            for (int y=1;y<=i;y++) draw(-12,y,7+i,y==i?WAXED_OXIDIZED_CUT_COPPER:POLISHED_DEEPSLATE);
            stairs(-12,i+1,7+i,SMOOTH_QUARTZ_STAIRS,site.forward);
        }
        for (int x=-12;x<=-9;x++) for (int z=9;z<=11;z++) {
            if (x==-12 && z<11) continue;
            draw(x,4,z,z==11?WAXED_OXIDIZED_CUT_COPPER:x==-10?LIGHT_BLUE_STAINED_GLASS:SMOOTH_QUARTZ);
        }
        draw(-12,4,12,POLISHED_DEEPSLATE);
        draw(-12,5,12,IRON_BARS);
        draw(-11,4,8,WAXED_CUT_COPPER);
        draw(-10,4,8,WAXED_CUT_COPPER);
        draw(-11,5,8,CARTOGRAPHY_TABLE);
        draw(-10,5,8,BARREL.defaultBlockState().setValue(BarrelBlock.FACING,site.forward));
        draw(-9,5,9,LIGHT_BLUE_STAINED_GLASS_PANE);
        draw(-9,5,10,LIGHT_BLUE_STAINED_GLASS_PANE);
        draw(-13,1,11,CRAFTING_TABLE);
        draw(-13,1,12,SMITHING_TABLE);
        draw(-9,1,7,WAXED_CUT_COPPER);
        draw(-9,2,7,CARTOGRAPHY_TABLE);
        draw(-8,1,7,SMOOTH_STONE_SLAB);
        draw(-10,1,7,SMOOTH_STONE_SLAB);
    }

    private void station() {
        for (int x=-10;x<=-8;x++) {
            draw(x,1,12,x==-9?POLISHED_DEEPSLATE:WAXED_EXPOSED_CUT_COPPER);
            if (x!=-9) draw(x,2,12,SMOOTH_QUARTZ_SLAB);
        }
        draw(-9,2,12,Expedition.HUB.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,front));
        draw(-9,1,13,DEEPSLATE_TILES);
        lamp(-9,2,13,Lighting.FEED.get());
        for (int y=2;y<=4;y++) wire(-8,y,13);
        for (int z=8;z<=12;z++) wire(-8,4,z);
        wire(-7,4,10);
        wire(-6,4,10);
        lamp(-6,3,10,Lighting.STRIP.get());
        lamp(-8,3,9,Lighting.STRIP.get());
        lamp(-8,3,11,Lighting.BAY.get());
        for (int x=-9;x>=-11;x--) wire(x,4,13);
        lamp(-11,3,13,Lighting.STRIP.get());
        wire(-8,5,9);
        wire(-8,6,9);
        wire(-8,6,10);
        lamp(-8,5,10,Lighting.STRIP.get());
    }

    private void course() {
        for (int z=2;z<=45;z++) {
            int half=z<14?4:z>=34 ? (z<42?6:48-z) : 3;
            for (int x=-half;x<=Math.min(3,half);x++) {
                int side=Math.abs(x);
                boolean mark=z==6 || z==22 || z==38;
                Block road=mark ? (side==2?WAXED_CUT_COPPER:side<2?SMOOTH_QUARTZ:WAXED_OXIDIZED_CUT_COPPER) :
                        side==2 && z%4!=0 ? YELLOW_TERRACOTTA :
                        x==-half || x==3 ? POLISHED_DEEPSLATE : x==0 && z%4==0 ?
                        WAXED_OXIDIZED_CUT_COPPER:ANDESITE;
                draw(x,0,z,road);
            }
            if (z%4==0 && z>=16 && z<=32) {
                for (int x:new int[]{-3,3}) draw(x,0,z,SEA_LANTERN);
            }
        }
        for (int x=-2;x<=2;x++) stairs(x,0,1,STONE_BRICK_STAIRS,site.forward);
        for (int z=1;z<=6;z++) for (int x=-12;x<=-3;x++) {
            if (!platform(x+10,z-10)) draw(x,0,z,(x==-12 || z==1)?POLISHED_DEEPSLATE:
                    x==-6?WAXED_OXIDIZED_CUT_COPPER:SMOOTH_STONE);
        }
        for (int i=0;i<3;i++) {
            int z=6+16*i;
            for (int x=4;x<=6;x++) for (int j=-1;j<=1;j++)
                draw(x,0,z+j,POLISHED_DEEPSLATE);
            section("exposure",5,1,z);
            draw(5,2,z,i==0?CYAN_STAINED_GLASS:RadiationContent.GAMMA.get());
            if (i==2) for (int j=-1;j<=1;j++) {
                draw(3,2,z+j,RadiationContent.LEAD.get());
                draw(3,1,z+j,DEEPSLATE_TILES);
            }
            draw(3,0,z-3,SEA_LANTERN);
            section("trail"+i,3,1,z-3);
        }
        // No barriers in either dismount lane. A separate retractable-kit
        // locker and low antenna pad signal the start of the course.
        draw(-4,1,5,BARREL.defaultBlockState().setValue(BarrelBlock.FACING,front));
        draw(-5,1,5,SMOOTH_QUARTZ_SLAB);
        draw(-3,1,5,SMOOTH_QUARTZ_SLAB);
    }
    private int place(CommandSourceStack source) {
        course();
        habitat();
        station();
        wiring.forEach((pos,s)->structure.put(pos,s.getBlock() instanceof Wire?Wire.align(s,pos,wiring):s));
        // Reserve *air*, too. A saved player block in a cabin or the driving
        // lane must never be trapped inside a newly built exhibit.
        var center=p(-10,0,10);
        for (var floor:structure.keySet()) {
            if (floor.getY()!=center.getY()) continue;
            int top=platform(floor.getX()-center.getX(),floor.getZ()-center.getZ()) ? 8 : 3;
            for (int y=0;y<=top;y++) {
                var pos=floor.above(y);
                if (!site.accessible(pos) || !site.level.isEmptyBlock(pos)
                        || !site.level.getEntities((net.minecraft.world.entity.Entity)null,new AABB(pos),e->!e.isSpectator()
                        && (e instanceof LivingEntity || e.blocksBuilding)).isEmpty()) return site.blocked(pos);
            }
        }
        structure.forEach(site::plan);
        site.signAt(p(-4,2,5));
        if (!site.placeCampus()) return 0;
        return PlannedPlacement.finish(() -> {
            var crate=p(-4,1,5);
            site.label(p(-4,2,5),Component.literal("A → B → C"),Component.literal("2 × 16 m"));
            long now=site.level.getGameTime();
            var buffer=Grid.PACK.toStack();
            Pack.set(buffer,16400);
            var recorder=(Outpost)site.level.getBlockEntity(p(-9,2,12));
            recorder.insert(buffer);
            recorder.insert(Isotopes.cell(SourceLot.create(Isotope.STRONTIUM,now,1)));
            var drawer=Grid.PACK.toStack();
            Pack.set(drawer,12000);
            var power=Isotopes.cell(SourceLot.create(Isotope.PLUTONIUM,now,1));
            var car=Rover.place(site.level,p(0,1,6).getBottomCenter(),site.forward.toYRot());
            if (car!=null) {
                if(source.getEntity() instanceof net.minecraft.server.level.ServerPlayer who)com.nucleolab.team.Access.placed(car,who);
                car.install(drawer);
                car.install(power);
            }
            site.fill(crate,Expedition.SLATE.toStack(),Expedition.SLATE.toStack(),Grid.PACK.toStack(),
                    new ItemStack(Items.PAPER,8),new ItemStack(Items.COMPARATOR),Lighting.FEED.toStack(),
                    Lighting.WIRE.toStack(12),Lighting.STRIP.toStack(),
                    Isotopes.cell(SourceLot.create(Isotope.CARBON,now,1)),
                    car==null?Expedition.KIT.toStack():ItemStack.EMPTY,
                    drawer,power);
            source.sendSuccess(()->Expedition.say("demo",crate.getX(),crate.getY(),crate.getZ()),false);
            return 1;
        });
    }
}
