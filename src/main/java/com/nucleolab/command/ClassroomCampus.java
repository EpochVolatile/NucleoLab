package com.nucleolab.command;

import com.nucleolab.metrology.ClinicalCalibratorBlockEntity;
import com.nucleolab.metrology.MetrologyContent;
import com.nucleolab.metrology.ReferenceHeadBlock;
import com.nucleolab.metrology.ReferenceStation;
import com.nucleolab.metrology.StandardsRoom;
import com.nucleolab.physics.metrology.ActivityStandardsSimulator.ClinicalNuclide;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.apps.AppsContent;
import com.nucleolab.collider.ColliderContent;
import com.nucleolab.fuel.FuelContent;
import com.nucleolab.fusion.FusionContent;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.particle.ParticleContent;
import com.nucleolab.power.PowerContent;
import com.nucleolab.reactor.ReactorContent;
import com.nucleolab.sample.SampleContent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

import static com.nucleolab.command.DemoStructures.reference;
import static com.nucleolab.radiation.RadiationContent.*;

/** All dimensions are relative to the teacher's feet and facing. The entrance is two blocks ahead. */
final class ClassroomCampus {
    private final DemoStructures site;
    private final List<Runnable> setup = new ArrayList<>();

    private boolean full;
    private boolean wings;
    private ClassroomCampus(DemoStructures site) {
        this.site = site;
    }

    static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new ClassroomCampus(new DemoStructures(source)).build();
    }

    static int withWings(CommandSourceStack source) throws CommandSyntaxException {
        var campus = new ClassroomCampus(new DemoStructures(source));
        campus.wings = true;
        return campus.build();
    }

    static int full(CommandSourceStack source,boolean preview) throws CommandSyntaxException {
        var campus=new ClassroomCampus(new DemoStructures(source));
        campus.full=true;
        source.sendSuccess(()->net.minecraft.network.chat.Component.translatable("nucleolab.scale.size",
                "classroom",18,18,13,39,0),false);
        if(preview){
            var p=source.getPlayerOrException();
            var bad=ScaleSites.obstruction(p,campus.at(-18,0,2),campus.at(18,12,39));
            return bad==null?1:campus.site.blocked(bad);
        }
        return campus.build();
    }

    private int build() {
        // Reserve even the empty walkways, headroom, tank openings and vacuum volume before writing anything.
        var corner = at(-18, 0, 2);
        var opposite = at(18, full?12:8, 39);
        for (var pos : BlockPos.betweenClosed(corner, opposite)) {
            if (!site.accessible(pos) || !site.level.getBlockState(pos).isAir()) return site.blocked(pos);
        }
        var space = AABB.encapsulatingFullBlocks(corner, opposite);
        for (var entity : site.level.getEntities((Entity) null, space, e -> !e.isSpectator())) {
            return site.blocked(BlockPos.containing(space.intersect(entity.getBoundingBox()).getCenter()));
        }

        plaza();
        var chest = entrance();
        shielding();
        analyzer();
        var pool = reactor();
        applications();
        particles();
        fuelCycle();
        rings();
        site.exhibitScale(-15,1,21,"cyclotron");
        site.exhibitScale(-5,1,21,"scattering");
        site.exhibitScale(-12,1,19,"cooling");
        site.exhibitScale(-13,1,30,"tokamak");
        site.exhibitScale(12,1,30,"crossing");
        site.exhibitScale(-1,1,37,"routes");
        if(wings)activityBench();
        if(full)rotunda();else site.decorateClassroom();
        if (!(full?site.placeCampus():site.place())) return 0;
        return PlannedPlacement.finish(() -> {
            if(!site.warmPool(pool))return 0;
            setup.forEach(Runnable::run);
            return site.built("classroom", chest);
        });
    }

    private BlockPos at(int x, int y, int z) {
        return site.local(x, y, z);
    }

    private void put(int x, int y, int z, Block block) {
        site.plan(at(x, y, z), block.defaultBlockState());
    }

    private void sign(BlockPos pos, String english, String chinese) {
        site.signAt(pos);
        setup.add(() -> site.label(pos, Component.literal(english), Component.literal(chinese)));
    }

    private void stairs(int x, int start, int count) {
        for (int step = 0; step < count; step++) {
            for (int y = 1; y <= step; y++) put(x, y, start + step, Blocks.SMOOTH_QUARTZ);
            site.plan(at(x, step + 1, start + step), Blocks.QUARTZ_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING, site.forward));
        }
    }

    /** Supply the missing verification step for the PET wing, never a pre-approved vial. */
    private void activityBench() {
        var desk=at(6,1,19);
        var direction=site.forward.getClockWise();
        site.plan(desk, MetrologyContent.CLINICAL_CALIBRATOR_BENCH.get().defaultBlockState());
        ReferenceStation.WELL.plan().forEach((offset,block)->{
            if(block!=Blocks.AIR)site.plan(StandardsRoom.at(desk,direction,offset),
                    block instanceof ReferenceHeadBlock head?head.facing(direction):block.defaultBlockState());
        });
        sign(at(5,1,19),"F-18 > PET/CT","先核验再转运");
        setup.add(()->{
            var bench=(ClinicalCalibratorBlockEntity)site.level.getBlockEntity(desk);
            bench.installReference(StandardsRoom.WELL,direction);
            bench.configureWell(ClinicalNuclide.F18,true,true);
            bench.inventory().setStackInSlot(0,com.nucleolab.sample.SampleContent.sample("f18"));
            bench.inventory().setStackInSlot(1,MetrologyContent.CALIBRATION_CERTIFICATE.toStack());
        });
    }

    private void rotunda() {
        var roof=new com.nucleolab.machine.Vault(site.forward,(x,y,z,b)->{
            if(z>=2&&z<=39&&Math.abs(x)<=18)site.trim(at(x,y,z),b);
        });
        var f=com.nucleolab.machine.Vault.IVORY;
        roof.lantern(0,5,19,7,7,5,3,8,0,f);
        roof.ring(0,5,19,7.35,7.35);
        for(int side:new int[]{-1,1}){
            for(int z:new int[]{7,15,23,31}){
                var tint=switch(z){
                    case 7->Blocks.ORANGE_STAINED_GLASS;
                    case 15->Blocks.LIGHT_BLUE_STAINED_GLASS;
                    case 23->Blocks.YELLOW_STAINED_GLASS;
                    default->Blocks.PURPLE_STAINED_GLASS;
                };
                var roofColor=new com.nucleolab.machine.Vault.Finish(Blocks.QUARTZ_PILLAR,Blocks.DARK_PRISMARINE,tint);
                roof.barrel(side*11,5,z-3,6,z==31?5:3,6,3,false,roofColor);
                for(int dz=-3;dz<=3;dz++)
                    for(int y=1;y<=5;y++)
                        roof.set(side*(18-Math.max(0,Math.abs(dz)-1)),y,z+dz,
                                y==1||y==5?Blocks.SMOOTH_QUARTZ:Math.abs(dz)==3?Blocks.QUARTZ_PILLAR:tint);
            }
            for(int z:new int[]{4,12,16,22,26,34})roof.column(side*5,z,1,5,f);
        }
        for(int z:new int[]{3,10,27,37})roof.bow(0,4,z,5,4,false,false);
    }

    private void plaza() {
        for (int x = -18; x <= 18; x++) for (int z = 2; z <= 39; z++) {
            int side = Math.abs(x);
            if(full&&Math.hypot(Math.max(0,side-12),Math.max(0,Math.abs(z-21)-13))>6.5)continue;
            int row = (z - 2) % 8;
            Block paving = Blocks.SMOOTH_QUARTZ;
            if (side == 18 || z == 2 || z == 39) paving = Blocks.DEEPSLATE_TILES;
            else if (side <= 2 || row == 2 || row == 3) paving = Blocks.POLISHED_DEEPSLATE;
            if (side == 2) paving = row == 2 || row == 3 ? Blocks.SEA_LANTERN : Blocks.OXIDIZED_CUT_COPPER;
            if (side == 0 && row == 6) paving = Blocks.SEA_LANTERN;
            if (side > 3 && side % 4 == 2 && row == 2) paving = Blocks.SEA_LANTERN;
            put(x, 0, z, paving);
        }
        for (int x = -3; x <= 3; x++) {
            site.plan(at(x, 0, 2), Blocks.QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING, site.forward));
        }
        for (int side : new int[]{-1, 1}) {
            if(full)continue;
            for (int z = 3; z < 39; z++) {
                put(side * 18, 1, z, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
                if (z % 8 == 0 || z % 8 == 1) planter(side * 17, z);
            }
            for (int x = 4; x <= 18; x++) {
                put(side * x, 1, 2, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
                if (x % 4 < 2) planter(side * x, 3);
            }
        }
        bay(-1, 7, Blocks.YELLOW_CONCRETE, "01  ALARA", "屏蔽与防护");
        bay(1, 7, Blocks.ORANGE_CONCRETE, "02  Decay", "核素与衰变");
        bay(-1, 15, Blocks.LIGHT_BLUE_CONCRETE, "03  Reactor", "池式堆与发电");
        bay(1, 15, Blocks.LIME_CONCRETE, "04  Isotopes", "核技术应用");
        bay(-1, 23, Blocks.CYAN_CONCRETE, "05  Particles", "粒子物理");
        bay(1, 23, Blocks.RED_CONCRETE, "06  Fuel cycle", "燃料循环");
        bay(-1, 31, Blocks.MAGENTA_CONCRETE, "07  Fusion", "托卡马克聚变");
        bay(1, 31, Blocks.PURPLE_CONCRETE, "07  Collider", "对撞与标准模型");
        gallery();
    }

    private void planter(int x, int z) {
        put(x, 1, z, Blocks.STRIPPED_SPRUCE_WOOD);
        site.plan(at(x, 2, z), Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
    }

    private void bay(int side, int row, Block color, String title, String subtitle) {
        for (int i = 4; i <= 16; i++) {
            int x = side * i;
            for (int z = row - 1; z <= row + 3; z++) {
                Block tile = Blocks.LIGHT_GRAY_CONCRETE;
                if (i == 4 || i == 16 || z == row - 1 || z == row + 3) tile = color;
                if (z == row + 1 && i % 4 == 2) tile = Blocks.SEA_LANTERN;
                put(x, 0, z, tile);
            }
        }
        int marker = side * 3;
        put(marker, 1, row, color);
        put(marker, 2, row, Blocks.SEA_LANTERN);
        sign(at(marker, 3, row), title, subtitle);
        // The edge canopy leaves open sky over the cloud chamber and an uninterrupted view of both rings.
        for (int z = row - 1; z <= row + 3; z++) {
            if (z == row - 1 || z == row + 3) {
                for (int y = 1; y <= 4; y++) put(side * 16, y, z, y == 3 ? Blocks.SEA_LANTERN : Blocks.QUARTZ_PILLAR);
            }
            put(side * 16, 5, z, Blocks.SMOOTH_QUARTZ);
            put(side * 15, 5, z, z == row + 1 ? Blocks.SEA_LANTERN : color);
        }
    }

    private void gallery() {
        for (int x = -1; x <= 1; x++) stairs(x, 31, 5);
        for (int x = -16; x <= 16; x++) {
            if (x % 8 == 0) {
                for (int y = 1; y <= 4; y++) put(x, y, 37, y == 3 ? Blocks.SEA_LANTERN : Blocks.QUARTZ_PILLAR);
            }
            for (int z = 36; z <= 38; z++) {
                put(x, 5, z, z == 37 ? Blocks.POLISHED_DEEPSLATE : Blocks.SMOOTH_QUARTZ);
                if (Math.abs(x) == 16 || z == 38 || z == 36 && Math.abs(x) > 1)
                    put(x, 6, z, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
            }
            if (x % 4 == 0) put(x, 5, 37, Blocks.SEA_LANTERN);
        }
        for (int x : new int[]{-15, 15}) {
            put(x, 6, 38, Blocks.QUARTZ_PILLAR);
            put(x, 7, 38, Blocks.SEA_LANTERN);
            put(x, 8, 38, Blocks.END_ROD);
        }
        put(0, 6, 38, Blocks.OXIDIZED_CUT_COPPER);
        sign(at(0, 7, 38), "NucleoLab", "核理视界");
    }

    private void supply(BlockPos pos, ItemStack... items) {
        setup.add(() -> {
            var container = (Container) site.level.getBlockEntity(pos);
            for (int slot = 0; slot < items.length; slot++) container.setItem(slot, items[slot]);
        });
    }

    private BlockPos entrance() {
        var chest = at(2, 1, 4);
        site.plan(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, site.forward.getOpposite()));
        put(-3, 1, 4, Blocks.OXIDIZED_CUT_COPPER);
        sign(at(-3, 2, 4), "Geiger > 24 m", "远离源测本底");
        put(3, 1, 4, Blocks.OXIDIZED_CUT_COPPER);
        sign(at(3, 2, 4), "Start here", "领取实验用品");
        supply(chest, GuideContent.NOTEBOOK.toStack(), GEIGER.toStack(), DOSIMETER.toStack(),
                HOOD.toStack(), COAT.toStack(), PANTS.toStack(), SHOES.toStack(), reference("k40"), reference("tc99m"),
                FusionContent.DEUTERIUM.toStack(8), FusionContent.TRITIUM.toStack(4), FusionContent.HELIUM3.toStack(4),
                FusionContent.BLANKET.toStack(4), FusionContent.WINDOW.toStack(4), FusionContent.COIL.toStack(4),
                new ItemStack(Items.BLUE_ICE, 5), PARAFFIN.toStack(12), new ItemStack(Items.WATER_BUCKET),
                ColliderContent.PIPE.toStack(6), ColliderContent.DETECTOR.toStack(), ColliderContent.CONTROLLER.toStack(),
                ColliderContent.DISPLAY.toStack(), PowerContent.BUFFER.toStack(), ReactorContent.FUEL.toStack(),
                ParticleContent.O18.toStack(), new ItemStack(Items.GOLD_INGOT), reference("na22"));
        return chest;
    }

    private BlockPos station(int x, int z, Block device, Block stand) {
        put(x, 1, z, stand);
        put(x, 2, z, device);
        return at(x, 2, z);
    }

    private void shielding() {
        var walls = List.of(Blocks.OAK_PLANKS, Blocks.GLASS, LEAD.get());
        var sources = List.of(ALPHA.get(), BETA.get(), GAMMA.get());
        var stands = List.of(Blocks.YELLOW_CONCRETE, Blocks.LIGHT_BLUE_CONCRETE, Blocks.PURPLE_CONCRETE);
        for (int i = 0; i < 3; i++) {
            int x = -14 + 4 * i;
            station(x, 9, sources.get(i), stands.get(i));
            for (int dx = -1; dx <= 1; dx++) for (int y = 1; y <= 2; y++) put(x + dx, y, 7, walls.get(i));
            sign(at(x, 3, 7), List.of("α  Wood", "β  Glass", "γ  Lead").get(i),
                    List.of("木板", "玻璃", "铅屏蔽").get(i));
        }
    }

    private void analyzer() {
        for (int x = 7; x <= 13; x++) put(x, 1, 7, Blocks.POLISHED_ANDESITE);
        put(10, 2, 7, SampleContent.ANALYZER.get());
        sign(at(10, 3, 7), "Analyze", "核素分析");
        var left = at(7, 2, 7);
        var right = at(13, 2, 7);
        for (var pos : List.of(left, right)) {
            site.plan(pos, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, site.forward.getOpposite()));
        }
        sign(left.above(), "Short-lived", "短寿命样品");
        sign(right.above(), "Long-lived", "长寿命样品");
        supply(left, SampleContent.sample("tc99m"), SampleContent.sample("f18"), SampleContent.sample("mo99"));
        supply(right, SampleContent.sample("k40"), SampleContent.sample("c14"), SampleContent.sample("u238"));
    }

    private BlockPos reactor() {
        var panel = at(-10, 3, 15);
        site.addPool(panel, 4);
        for (int x = -12; x <= -10; x++) {
            put(x, 1, 14, CONCRETE.get());
            put(x, 2, 14, Blocks.IRON_BARS);
        }
        stairs(-8, 12, 3);
        for (int z = 15; z <= 17; z++) for (int y = 1; y <= 3; y++) put(-8, y, z, CONCRETE.get());
        sign(at(-12, 4, 14), "Heat → FE", "热电转换");
        sign(at(-8, 4, 17), "Pool view", "俯视堆芯");
        return panel;
    }

    private void applications() {
        var generator = station(7, 15, AppsContent.MEDICAL.get(), Blocks.CYAN_TERRACOTTA);
        var irradiator = station(9, 15, AppsContent.IRRADIATOR.get(), Blocks.PURPLE_TERRACOTTA);
        var pu = station(11, 15, AppsContent.RTG.get(), PowerContent.BUFFER.get());
        var sr = station(13, 15, AppsContent.RTG.get(), PowerContent.BUFFER.get());
        sign(generator.above(), "Mo → Tc-99m", "医用发生器");
        sign(irradiator.above(), "Co-60  γ", "食品辐照");
        sign(pu.above(), "Pu-238  RTG", "钚热电机");
        sign(sr.above(), "Sr-90  RTG", "锶热电机");
        setup.add(() -> site.loadApplications(generator, irradiator, pu, sr));
    }

    private void particles() {
        var cyclotron = station(-14, 23, ParticleContent.CYCLOTRON.get(), PowerContent.BUFFER.get());
        var chamber = station(-10, 23, ParticleContent.CHAMBER.get(), Blocks.BLUE_ICE);
        var coil = station(-9, 23, ParticleContent.COIL.get(), Blocks.POLISHED_DEEPSLATE);
        site.plan(coil.above(), Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.FLOOR)
                .setValue(LeverBlock.FACING, site.forward).setValue(LeverBlock.POWERED, true));
        var bench = station(-6, 23, ParticleContent.BENCH.get(), Blocks.POLISHED_DEEPSLATE);
        station(-12, 25, ALPHA.get(), Blocks.YELLOW_TERRACOTTA);
        station(-8, 25, BETA.get(), Blocks.LIGHT_BLUE_TERRACOTTA);
        sign(cyclotron.above(), "O-18 → F-18", "回旋加速器");
        sign(bench.above(), "α → Au", "卢瑟福散射");
        put(-10, 1, 25, Blocks.CYAN_TERRACOTTA);
        sign(at(-10, 2, 25), "Cloud tracks", "云室与磁场");
        setup.add(() -> site.loadParticleLab(cyclotron, bench));
        setup.add(() -> site.insert(chamber, 0, reference("na22")));
    }

    private void fuelCycle() {
        var centrifuge = station(7, 23, FuelContent.CENTRIFUGE.get(), PowerContent.BUFFER.get());
        var kiln = station(13, 23, FuelContent.KILN.get(), PowerContent.BUFFER.get());
        var rack = at(10, 2, 25);
        for (int x = 9; x <= 11; x++) for (int z = 24; z <= 26; z++) {
            put(x, 1, z, CONCRETE.get());
            if (x == 10 && z == 25) continue;
            for (int y = 2; y <= 3; y++) put(x, y, z, LEAD_GLASS.get());
        }
        stairs(10, 21, 3);
        site.plan(rack, FuelContent.RACK.get().defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true));
        put(10, 3, 25, Blocks.WATER);
        sign(centrifuge.above(), "Centrifuge", "离心机");
        sign(at(10, 4, 26), "Wet storage", "水下冷却");
        sign(kiln.above(), "Vitrification", "玻璃固化");
        setup.add(() -> site.loadFuelCycle(centrifuge, rack, kiln));
    }

    private void rings() {
        var tokamak = at(-10, 2, 30);
        var collider = at(10, 2, 31);
        site.addTokamak(tokamak);
        site.addCollider(collider);
        var display = station(6, 31, ColliderContent.DISPLAY.get(), Blocks.POLISHED_DEEPSLATE);
        sign(display.above(), "Standard Model", "标准模型");
        setup.add(() -> {
            site.chargeBuffer(tokamak.below());
            site.loadFusion(tokamak);
            site.chargeBuffer(collider.below());
        });
    }
}
