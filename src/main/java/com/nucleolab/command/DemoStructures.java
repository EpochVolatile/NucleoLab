package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.apps.AppsContent;
import com.nucleolab.collider.ColliderContent;
import com.nucleolab.collider.ColliderControllerBlock;
import com.nucleolab.collider.ColliderStructure;
import com.nucleolab.fuel.FuelContent;
import com.nucleolab.fusion.FusionContent;
import com.nucleolab.fusion.TokamakControllerBlock;
import com.nucleolab.fusion.TokamakStructure;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.particle.ParticleContent;
import com.nucleolab.power.PowerContent;
import com.nucleolab.power.HeatExchangerBlock;
import com.nucleolab.reactor.PoolBlueprint;
import com.nucleolab.reactor.PoolReactorControllerBlock;
import com.nucleolab.reactor.PoolReactorControllerBlockEntity;
import com.nucleolab.reactor.PoolStructure;
import com.nucleolab.reactor.ReactorContent;
import com.nucleolab.sample.SampleContent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

import static com.nucleolab.radiation.RadiationContent.*;

final class DemoStructures {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    final ServerLevel level;
    final Direction forward;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    DemoStructures(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        player = source.getPlayerOrException();
        level = player.serverLevel();
        forward = player.getDirection();
        origin = player.blockPosition();
    }

    static int pool(CommandSourceStack source) throws CommandSyntaxException {
        return new DemoStructures(source).buildPool();
    }

    static int shielding(CommandSourceStack source) throws CommandSyntaxException {
        return new DemoStructures(source).buildShielding();
    }

    static int nuclearApps(CommandSourceStack source) throws CommandSyntaxException {
        return new DemoStructures(source).buildApplications(false);
    }

    static int applicationsHall(CommandSourceStack source,boolean preview) throws CommandSyntaxException {
        if(preview){
            source.sendSuccess(()->Component.translatable("nucleolab.scale.size","nuclear_apps",6,6,7,9,0),false);
            return 1;
        }
        return new DemoStructures(source).buildApplications(true);
    }

    static int cloudChamber(CommandSourceStack source) throws CommandSyntaxException {
        return new DemoStructures(source).buildChamber();
    }

    static int particleLab(CommandSourceStack source) throws CommandSyntaxException {
        return new DemoStructures(source).buildParticleLab();
    }

    static int fuelCycle(CommandSourceStack source) throws CommandSyntaxException {
        return new DemoStructures(source).buildFuelCycle();
    }

    static int tokamak(CommandSourceStack source) throws CommandSyntaxException {
        return new DemoStructures(source).buildTokamak();
    }

    static int colliderLab(CommandSourceStack source) throws CommandSyntaxException {
        return new DemoStructures(source).buildCollider();
    }

    BlockPos local(int right, int up, int ahead) {
        return origin.relative(forward.getClockWise(), right).relative(forward, ahead).above(up);
    }

    void addPool(BlockPos panel, int layers) {
        addPool(panel,layers,forward.getOpposite());
    }
    void addPool(BlockPos panel,int layers,Direction front) {
        for (int page = 0; page < layers; page++) for (var part : PoolBlueprint.layer(page)) {
            var pos = PoolStructure.at(panel, front, 3, part.x(), part.y(), part.z());
            var state = part.block().defaultBlockState();
            if (part.block() == ReactorContent.CONTROLLER.get()) state = state.setValue(PoolReactorControllerBlock.FACING, front);
            blocks.put(pos, state);
        }
    }

    private com.nucleolab.machine.Vault pen(){
        return new com.nucleolab.machine.Vault(forward,(x,y,z,s)->trim(local(x,y,z),s));
    }

    private void mesh(String id,int x,int y,int z){
        com.nucleolab.machine.FieldMeshes.draw(id,forward,
                (p,s)->trim(local(x+p.getX(),y+p.getY(),z+p.getZ()),s));
    }

    private int buildPool() {
        var panel = local(0, 2, 4);
        addPool(panel, 4);
        for (int i = -2; i <= 0; i++) {
            blocks.put(local(i, 0, 3), CONCRETE.get().defaultBlockState());
            blocks.put(local(i, 1, 3), Blocks.IRON_BARS.defaultBlockState());
        }
        // A short side stair gives a player standing at ground level a view of the water and the console.
        for (int i = 1; i <= 4; i++) for (int y = 0; y < Math.min(i, 3); y++) {
            blocks.put(local(2, y, i), i < 4 && y == i - 1
                    ? Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, forward)
                    : CONCRETE.get().defaultBlockState());
        }
        var v=pen();
        for(int s:new int[]{-1,1}){
            v.set(2*s,0,5,CONCRETE.get());
            v.set(2*s,0,6,CONCRETE.get());
            v.column(2*s,6,1,2,com.nucleolab.machine.Vault.AMBER);
        }
        v.set(-2,1,5,Blocks.WAXED_CUT_COPPER);
        v.set(-2,2,5,Blocks.CYAN_TERRACOTTA);
        for(int x=-1;x<=1;x++)v.set(x,0,2,Blocks.POLISHED_ANDESITE);
        var opening = panel.relative(forward).above();
        if (!level.isLoaded(opening) || !level.getBlockState(opening).isAir()) return blocked(opening);
        // An extra wall on the same rim would change the automatically detected tank width.
        for (int side : new int[]{-2, 2}) {
            var rim = local(side, 2, 4);
            if (!level.isLoaded(rim) || level.getBlockState(rim).is(ReactorContent.WALL.get())) return blocked(rim);
        }
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {
            return warmPool(panel) ? built("pool", panel) : 0;
        });
    }

    boolean warmPool(BlockPos panel) {
        return warmPool(panel,forward.getOpposite());
    }
    boolean warmPool(BlockPos panel,Direction face) {
        var heat = (HeatExchangerBlock.Entity) level.getBlockEntity(panel.relative(face));
        var core = (PoolReactorControllerBlockEntity) level.getBlockEntity(panel);
        heat.tank().fill(new FluidStack(Fluids.WATER, 1000), FluidAction.EXECUTE);
        if (!core.setInsertion(0.05)) {
            source.sendFailure(core.structure().diagnosis());
            return false;
        }
        // Warm up the demonstration using the same simulator as player-built tanks. No FE is inserted by command.
        core.advance(260);
        core.advance(0.25);
        return true;
    }

    private int buildShielding() {
        List<Block> materials = List.of(Blocks.OAK_PLANKS, Blocks.GLASS, LEAD.get());
        List<Block> plinths = List.of(Blocks.YELLOW_CONCRETE, Blocks.LIGHT_BLUE_CONCRETE, Blocks.PURPLE_CONCRETE);
        List<Block> sources = List.of(ALPHA.get(), BETA.get(), GAMMA.get());
        var facing = forward.getOpposite();
        for (int i = 0; i < 3; i++) {
            int lane = 4 * (i - 1);
            blocks.put(local(lane, 0, 6), plinths.get(i).defaultBlockState());
            blocks.put(local(lane, 1, 6), sources.get(i).defaultBlockState());
            for (int dx = -1; dx <= 1; dx++) for (int y = 0; y <= 1; y++) {
                blocks.put(local(lane + dx, y, 4), materials.get(i).defaultBlockState());
            }
            blocks.put(local(lane, 2, 4), Blocks.DARK_OAK_SIGN.defaultBlockState()
                    .setValue(StandingSignBlock.ROTATION, RotationSegment.convertToSegment(facing)));
        }
        for(int i=0;i<3;i++)exhibitScale(4*(i-1)+1,0,6,"panels"+i);
        var tools = local(-6, 0, 4);
        blocks.put(tools, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, facing));
        blocks.put(tools.above(), SampleContent.ANALYZER.get().defaultBlockState());
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {
            for (int i = 0; i < 3; i++) {
                var pos = local(4 * (i - 1), 2, 4);
                label(pos, Component.literal(List.of("α", "β", "γ").get(i)), materials.get(i).getName());
            }
            var barrel = (BarrelBlockEntity) level.getBlockEntity(tools);
            barrel.setItem(0, GEIGER.toStack());
            barrel.setItem(1, DOSIMETER.toStack());
            barrel.setItem(2, GuideContent.NOTEBOOK.toStack());
            barrel.setItem(3, SampleContent.sample("k40"));
            barrel.setItem(4, SampleContent.sample("tc99m"));
            return built("shielding", tools);
        });
    }

    private int buildApplications(boolean hall) {
        var barrel = supplies(-4);
        var generator = exhibit(-2, AppsContent.MEDICAL.get(), Blocks.CYAN_TERRACOTTA);
        var irradiator = exhibit(0, AppsContent.IRRADIATOR.get(), Blocks.PURPLE_TERRACOTTA);
        var pu = exhibit(2, AppsContent.RTG.get(), PowerContent.BUFFER.get());
        var sr = exhibit(4, AppsContent.RTG.get(), PowerContent.BUFFER.get());
        var v=pen();
        for(int x:new int[]{-3,-1,1}){
            v.set(x,0,3,x==-3?Blocks.CYAN_TERRACOTTA:Blocks.PURPLE_TERRACOTTA);
            v.set(x,1,3,x==1?LEAD.get():LEAD_GLASS.get());
        }
        v.set(3,0,3,Blocks.POLISHED_ANDESITE);
        mesh("metrestick",3,1,3);
        if(hall){
            for(int x=-6;x<=6;x++)for(int z=1;z<=9;z++)
                v.set(x,0,z,x<0?Blocks.SMOOTH_QUARTZ:x<2?Blocks.POLISHED_ANDESITE:Blocks.DEEPSLATE_TILES);
            mesh("transfer",-3,1,7);
            for(int x:new int[]{-5,-1}){
                v.column(x,7,1,4,com.nucleolab.machine.Vault.CLINIC);
                for(int y=1;y<=3;y++)v.set(x,y,6,LEAD_GLASS.get());
            }
            v.barrel(-3,4,6,2,1,2,2,false,com.nucleolab.machine.Vault.CLINIC);
            for(int y=1;y<=3;y++)for(int x=-4;x<=-2;x++)v.set(x,y,8,CONCRETE.get());
            v.set(-2,1,6,Blocks.CYAN_TERRACOTTA);
            signAt(local(-2,2,6));
            for(int y=1;y<=3;y++)for(int x=0;x<=2;x++)for(int z=6;z<=8;z++)
                if(z==8||x!=1)v.set(x,y,z,y==2?LEAD_GLASS.get():CONCRETE.get());
            v.set(1,1,7,Blocks.PURPLE_CONCRETE);
            v.set(1,2,7,Blocks.END_ROD);
            v.set(1,3,7,Blocks.IRON_BLOCK);
            mesh("exgenerator",4,1,7);
        }
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {
            if(hall)label(local(-2,2,6),Component.literal("Mo-99"),Component.literal("→ Tc-99m"));
            source.sendSuccess(()->Component.translatable("command.nucleolab.transfer"),false);
            label(generator.above(), Component.literal("Mo-99"), Component.literal("→ Tc-99m"));
            label(irradiator.above(), Component.literal("Co-60"), Component.literal("γ"));
            label(pu.above(), Component.literal("Pu-238"), Component.literal("α  ·  RTG"));
            label(sr.above(), Component.literal("Sr-90"), Component.literal("β⁻  ·  RTG"));
            loadApplications(generator, irradiator, pu, sr);
            fill(barrel, reference("mo99"), reference("co60"), new ItemStack(Items.APPLE, 4),
                    new ItemStack(Items.WHEAT_SEEDS, 4), new ItemStack(Items.CARROT), new ItemStack(Items.POTATO),
                    new ItemStack(Items.BEETROOT_SEEDS), AppsContent.PU_CORE.toStack(), AppsContent.SR_CORE.toStack());
            return built("nuclear_apps", barrel);
        });
    }

    private int buildChamber() {
        var barrel = supplies(-2);
        exhibitScale(2,0,3,"clouds");
        var chamber = local(0, 1, 3);
        var coil = local(1, 1, 3);
        blocks.put(chamber.below(), Blocks.BLUE_ICE.defaultBlockState());
        blocks.put(chamber, ParticleContent.CHAMBER.get().defaultBlockState());
        blocks.put(coil.below(), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        blocks.put(coil, ParticleContent.COIL.get().defaultBlockState());
        blocks.put(coil.above(), Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.FLOOR)
                .setValue(LeverBlock.FACING, forward).setValue(LeverBlock.POWERED, true));
        var alpha = exhibit(-4, ALPHA.get(), Blocks.YELLOW_TERRACOTTA);
        var beta = exhibit(4, BETA.get(), Blocks.LIGHT_BLUE_TERRACOTTA);
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {
            label(alpha.above(), Component.literal("α"), Component.literal("+2 e"));
            label(beta.above(), Component.literal("β⁻"), Component.literal("−1 e"));
            fill(barrel, reference("u238"), reference("sr90"), reference("na22"), reference("f18"),
                    reference("ra226"), reference("cs137"));
            insert(chamber, 0, reference("na22"));
            return built("cloud_chamber", barrel);
        });
    }

    private int buildParticleLab() {
        var barrel = supplies(-3);
        var cyclotron = exhibit(-1, ParticleContent.CYCLOTRON.get(), PowerContent.BUFFER.get());
        var bench = exhibit(2, ParticleContent.BENCH.get(), Blocks.POLISHED_DEEPSLATE);
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {
            label(cyclotron.above(), Component.literal("Desk · 桌面模型"), Component.literal("O-18 → F-18"));
            source.sendSuccess(()->Component.translatable("beam.nucleolab.particle"),false);
            label(bench.above(), Component.literal("α → Au"), Component.literal("θ > 90°"));
            loadParticleLab(cyclotron, bench);
            fill(barrel, ParticleContent.O18.toStack(), ParticleContent.NE22.toStack(), ParticleContent.MO98.toStack(),
                    ParticleContent.CO59.toStack(), new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.IRON_INGOT),
                    new ItemStack(Items.COPPER_INGOT), reference("ra226"), AppsContent.MEDICAL.toStack(),
                    AppsContent.IRRADIATOR.toStack());
            return built("particle_lab", barrel);
        });
    }

    private int buildFuelCycle() {
        var barrel = supplies(-5);
        var centrifuge = exhibit(-3, FuelContent.CENTRIFUGE.get(), PowerContent.BUFFER.get());
        var kiln = exhibit(3, FuelContent.KILN.get(), PowerContent.BUFFER.get());
        var rack = local(0, 1, 5);
        // Place the complete floor and glass rim before either source of water.
        for (int x = -1; x <= 1; x++) for (int z = 4; z <= 6; z++) {
            blocks.put(local(x, 0, z), CONCRETE.get().defaultBlockState());
            if (x == 0 && z == 5) continue;
            for (int y = 1; y <= 2; y++) blocks.put(local(x, y, z), LEAD_GLASS.get().defaultBlockState());
        }
        for (int z = 1; z <= 3; z++) {
            for (int y = 0; y < z - 1; y++) blocks.put(local(0, y, z), CONCRETE.get().defaultBlockState());
            blocks.put(local(0, z - 1, z), Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, forward));
        }
        blocks.put(rack, FuelContent.RACK.get().defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true));
        blocks.put(rack.above(), Blocks.WATER.defaultBlockState());
        var rackSign = local(0, 3, 6);
        signAt(rackSign);
        var panel = local(6, 2, 4);
        addPool(panel, 3);
        signAt(panel.above());
        var v=pen();
        for(int x=-4;x<=4;x++)for(int z=3;z<=6;z++)
            v.set(x,0,z,x<0?Blocks.DEEPSLATE_TILES:Blocks.SMOOTH_STONE);
        for(int s:new int[]{-1,1}){
            v.column(s*2,6,1,3,com.nucleolab.machine.Vault.STEEL);
            v.set(2*s,1,5,Blocks.CYAN_STAINED_GLASS);
            v.set(2*s,2,5,Blocks.IRON_BARS);
        }
        v.strut(-2,3,5,-2,3,6,Blocks.CYAN_CONCRETE);
        v.strut(2,3,5,2,3,6,Blocks.CYAN_CONCRETE);
        mesh("metrestick",4,1,3);
        v.bow(-3,1,4,1.26,1.62,false,false);
        v.set(-3,1,4,Blocks.IRON_BLOCK);
        for(int h=1;h<=3;h++){
            v.set(4,h,5,h==3?Blocks.WAXED_CUT_COPPER:Blocks.BRICKS);
            v.set(3,h,4,h==2?Blocks.ORANGE_STAINED_GLASS:Blocks.POLISHED_BLACKSTONE);
        }
        v.set(4,3,4,Blocks.WAXED_CUT_COPPER);
        v.set(3,1,5,Blocks.ORANGE_TERRACOTTA);
        for (var opening : List.of(panel.relative(forward).above(), rack.above(2))) {
            if (!level.isLoaded(opening) || !level.getBlockState(opening).isAir()) return blocked(opening);
        }
        for (int side : new int[]{4, 8}) {
            var rim = local(side, 2, 4);
            if (!level.isLoaded(rim) || level.getBlockState(rim).is(ReactorContent.WALL.get())) return blocked(rim);
        }
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {
            label(centrifuge.above(), Component.literal("U-235"), Component.literal("0.72 → 4.5 %"));
            label(rackSign, Component.literal("H₂O"), Component.literal("γ ↓   Q ↓"));
            label(kiln.above(), Component.literal("SiO₂ + B₂O₃"), Component.literal("14  /  III"));
            label(panel.above(), Component.literal("I-135 → Xe-135"), Component.literal("14  /  SCRAM"));
            loadFuelCycle(centrifuge, rack, kiln);
            fill(barrel, URANINITE.toStack(4), new ItemStack(Items.IRON_BARS, 4), ReactorContent.FUEL.toStack(),
                    FuelContent.SPENT.toStack(), FuelContent.SPENT.toStack(), new ItemStack(Items.GLASS, 4),
                    BORAX.toStack(4), new ItemStack(Items.BUCKET), new ItemStack(Items.WATER_BUCKET));
            var core = (PoolReactorControllerBlockEntity) level.getBlockEntity(panel);
            if (core.setInsertion(.05)) core.advance(260);
            return built("fuel_cycle", barrel);
        });
    }

    void addCollider(BlockPos panel) {
        var front = forward.getOpposite();
        for (var part : ColliderStructure.layer()) {
            var pos = ColliderStructure.at(panel, front, part);
            var state = part.block().defaultBlockState();
            if (pos.equals(panel)) state = state.setValue(ColliderControllerBlock.FACING, front);
            blocks.put(pos, state);
            blocks.put(pos.below(), (pos.equals(panel) ? PowerContent.BUFFER.get() : Blocks.POLISHED_DEEPSLATE)
                    .defaultBlockState());
        }
        var center = panel.relative(forward);
        blocks.put(center.below(), Blocks.SEA_LANTERN.defaultBlockState());
    }

    private int buildCollider() {
        var panel = local(0, 1, 3);
        var barrel = supplies(-3);
        var display = exhibit(3, ColliderContent.DISPLAY.get(), Blocks.POLISHED_DEEPSLATE);
        addCollider(panel);
        new DetectorFittings(blocks,local(0,0,0),forward).teachingRing();
        var center = panel.relative(forward);
        if (!level.isLoaded(center) || !level.getBlockState(center).isAir() || !clear(center)) return blocked(center);
        signAt(barrel.above());
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {
            chargeBuffer(panel.below());
            fill(barrel, ColliderContent.PIPE.toStack(6), ColliderContent.DETECTOR.toStack(),
                    ColliderContent.CONTROLLER.toStack(), ColliderContent.DISPLAY.toStack(), PowerContent.BUFFER.toStack());
            label(barrel.above(), Component.literal("16  /  17"), Component.literal("250+ GeV"));
            label(display.above(), Component.literal("Standard Model"), Component.literal("标准模型"));
            return built("collider_lab", panel);
        });
    }

    void addTokamak(BlockPos panel) {
        var front = forward.getOpposite();
        for (int y = 0; y < 3; y++) for (var part : TokamakStructure.layer(y)) {
            var pos = TokamakStructure.at(panel, front, part.x(), y, part.z());
            var state = part.block().defaultBlockState();
            if (pos.equals(panel)) state = state.setValue(TokamakControllerBlock.FACING, front);
            blocks.put(pos, state);
        }
    }

    private int buildTokamak() {
        var barrel = supplies(-4);
        var panel = local(0, 1, 4);
        var front = forward.getOpposite();
        addTokamak(panel);
        exhibitScale(4,0,5,"tokamak");
        // Reserve every vacuum cell as well. No water, plants or living occupants inside the vessel.
        for (int x = 1; x <= 3; x++) for (int z = 1; z <= 3; z++) {
            if (x == 2 && z == 2) continue;
            var pos = TokamakStructure.at(panel, front, x, 1, z);
            if (!level.isLoaded(pos) || !level.getBlockState(pos).isAir() || !clear(pos)) return blocked(pos);
        }
        signAt(barrel.above());
        var sign = local(4, 1, 3);
        blocks.put(sign.below(), PARAFFIN.get().defaultBlockState());
        signAt(sign);
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {
            chargeBuffer(panel.below());
            label(barrel.above(), Component.literal("D + T"), Component.literal("D + ³He"));
            label(sign, Component.literal("15  /  Fusion"), Component.literal("Q ≥ 1  ·  5 s"));
            loadFusion(panel);
            fill(barrel, FusionContent.DEUTERIUM.toStack(8), FusionContent.TRITIUM.toStack(4),
                    FusionContent.HELIUM3.toStack(4), FusionContent.WINDOW.toStack(4), new ItemStack(Items.BLUE_ICE, 5),
                    PARAFFIN.toStack(12), new ItemStack(Items.WATER_BUCKET));
            return built("tokamak", panel);
        });
    }

    void loadApplications(BlockPos generator, BlockPos irradiator, BlockPos pu, BlockPos sr) {
        insert(generator, 0, reference("mo99"));
        insert(irradiator, 0, reference("co60"));
        insert(irradiator, 1, Items.APPLE.getDefaultInstance());
        insert(pu, 0, AppsContent.PU_CORE.toStack());
        insert(sr, 0, AppsContent.SR_CORE.toStack());
    }

    void loadParticleLab(BlockPos cyclotron, BlockPos bench) {
        chargeBuffer(cyclotron.below());
        insert(cyclotron, 0, ParticleContent.O18.toStack());
        insert(bench, 0, reference("u238"));
        insert(bench, 1, new ItemStack(Items.GOLD_INGOT));
    }

    void loadFuelCycle(BlockPos centrifuge, BlockPos rack, BlockPos kiln) {
        chargeBuffer(centrifuge.below());
        chargeBuffer(kiln.below());
        insert(centrifuge, 0, URANINITE.toStack());
        insert(rack, 0, FuelContent.SPENT.toStack());
        insert(kiln, 1, new ItemStack(Items.GLASS));
        insert(kiln, 2, BORAX.toStack());
    }

    void loadFusion(BlockPos panel) {
        insert(panel, 0, FusionContent.DEUTERIUM.toStack());
        insert(panel, 1, FusionContent.TRITIUM.toStack());
    }

    void chargeBuffer(BlockPos pos) {
        var buffer = (com.nucleolab.power.EnergyBufferBlock.Entity) level.getBlockEntity(pos);
        for (int i = 0; i < 64; i++) buffer.storage().receiveEnergy(512, false);
    }

    private BlockPos supplies(int offset) {
        var pos = local(offset, 1, 3);
        blocks.put(pos.below(), Blocks.DARK_OAK_PLANKS.defaultBlockState());
        blocks.put(pos, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, forward.getOpposite()));
        return pos;
    }

    void fill(BlockPos pos, ItemStack... stacks) {
        var barrel = (BarrelBlockEntity) level.getBlockEntity(pos);
        barrel.setItem(0, GuideContent.NOTEBOOK.toStack());
        barrel.setItem(1, GEIGER.toStack());
        for (int i = 0; i < stacks.length; i++) barrel.setItem(i + 2, stacks[i]);
    }

    static ItemStack reference(String id) {
        var item = SampleContent.sample(id);
        item.set(SampleContent.COMPONENT.get(), item.get(SampleContent.COMPONENT.get()).identify());
        return item;
    }

    void insert(BlockPos pos, int slot, ItemStack item) {
        ((LabMachine) level.getBlockEntity(pos)).inventory().insertItem(slot, item, false);
    }

    private BlockPos exhibit(int offset, Block block, Block stand) {
        var pos = local(offset, 1, 3);
        blocks.put(pos.below(), stand.defaultBlockState());
        blocks.put(pos, block.defaultBlockState());
        signAt(pos.above());
        return pos;
    }

    void signAt(BlockPos pos) {
        blocks.put(pos, Blocks.DARK_OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION,
                RotationSegment.convertToSegment(forward.getOpposite())));
    }

    void label(BlockPos pos, Component first, Component second) {
        if (level.getBlockEntity(pos) instanceof SignBlockEntity sign) {
            var text = new SignText().setColor(DyeColor.WHITE).setHasGlowingText(true)
                    .setMessage(1, first).setMessage(2, second);
            sign.setText(text, true);
            sign.setText(text, false);
            sign.setWaxed(true);
        }
    }

    void trim(BlockPos pos,BlockState state) {
        blocks.putIfAbsent(pos,state);
    }

    boolean placeCampus() {
        for(var p:blocks.keySet())if(!accessible(p)||!clear(p)){blocked(p);return false;}
        return PlannedPlacement.place(source,level,blocks);
    }

    void plan(BlockPos pos, BlockState state) {
        blocks.put(pos, state);
    }

    boolean accessible(BlockPos pos) {
        return level.isInWorldBounds(pos) && level.getWorldBorder().isWithinBounds(pos) && level.isLoaded(pos)
                && level.mayInteract(player, pos);
    }

    void exhibitScale(int x,int y,int z,String key) {
        com.nucleolab.machine.ScaleReference.install(blocks, local(x,y,z), forward, key);
    }

    void decorateClassroom() {
        CampusDesign.decorate(CampusDesign.Site.CLASSROOM, blocks, origin, forward);
    }

    boolean place() {
        // Check the complete footprint before editing. Never remove a build, occupy a player or load distant terrain.
        for (var pos : blocks.keySet()) {
            if (!accessible(pos) || !clear(pos)) {
                blocked(pos);
                return false;
            }
        }
        return PlannedPlacement.replaceable(source,level,blocks);
    }

    private boolean clear(BlockPos pos) {
        var old = level.getBlockState(pos);
        if (!old.canBeReplaced() || !old.getFluidState().isEmpty() || old.hasBlockEntity()) return false;
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(pos), e -> !e.isSpectator()).isEmpty();
    }

    int blocked(BlockPos pos) {
        source.sendFailure(Component.translatable("command.nucleolab.blocked", pos.getX(), pos.getY(), pos.getZ()));
        return 0;
    }

    int built(String type, BlockPos pos) {
        source.sendSuccess(() -> Component.translatable("command.nucleolab." + type, pos.getX(), pos.getY(), pos.getZ()), false);
        return 1;
    }
}
