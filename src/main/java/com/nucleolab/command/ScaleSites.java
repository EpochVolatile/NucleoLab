package com.nucleolab.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.frontier.HumanScaleLayout;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import static com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind.*;
import static net.minecraft.commands.Commands.literal;

/** Optional large plots. The original campus is a working teaching court.
 * Independent experimental halls on its flanks share a pedestrian concourse.
 * Never relocate a placed lab, open unloaded chunks, or replace the ground. */
public final class ScaleSites {
    @FunctionalInterface
    private interface Builder { int build(CommandSourceStack source) throws CommandSyntaxException; }
    private record Site(Builder court, List<MonumentalKind> halls) {}
    public record Hall(int x, MonumentalKind kind, HumanScaleLayout.Plan plan) {}
    private static final Map<String,Site> SITES = new LinkedHashMap<>();

    private ScaleSites() {}
    private static void hall(String key, MonumentalKind kind) {
        SITES.put(key,new Site(null,List.of(kind)));
    }
    private static void campus(String key, Builder court, MonumentalKind right, MonumentalKind left) {
        SITES.put(key,new Site(court,List.of(right,left)));
    }

    static {
        hall("onion_collider",ONION_COLLIDER_1TO1);
        hall("containment_dome",CONTAINMENT_DOME_1TO1);
        hall("proton_gantry",PROTON_GANTRY_1TO1);
        hall("juno_sphere",JUNO_SPHERE_1TO1);
        hall("ntr_rocket",NTR_ROCKET_STAND_1TO1);
        hall("ads_transmuter",ADS_CORE_1TO1);
        hall("linac_ring",LINAC_RING_1TO1);
        hall("fuel_canyon",FUEL_CASCADE_1TO1);
        hall("csns_hall",CSNS_SPALLATION_1TO1);
        hall("ssrf_ring",SSRF_UNDULATOR_1TO1);
        hall("metrology_hall",METROLOGY_HALL_1TO1);
        hall("spect_suite",PET_CT_SUITE_1TO1);
        hall("pet_ct_suite",PET_CT_SUITE_1TO1);
        hall("bubble_chamber",BUBBLE_CHAMBER_1TO1);
        hall("super_k_tank",SUPER_K_TANK_1TO1);
        hall("pound_rebka_tower",POUND_REBKA_TOWER_1TO1);
        hall("penning_trap",PENNING_TRAP_1TO1);
        hall("wu_cryostat",WU_CRYOSTAT_1TO1);
        hall("gamma_bunker",GAMMA_BUNKER_1TO1);
        hall("mmrtg_chamber",MMRTG_CHAMBER_1TO1);
        hall("muography_telescope",MUOGRAPHY_TELESCOPE_1TO1);
        hall("tritium_plant",TRITIUM_TOWER_1TO1);
        hall("oklo_reactor",OKLO_REACTOR_1TO1);
        hall("cp1_pile",CP1_PILE_1TO1);
        hall("ams_facility",AMS_FACILITY_1TO1);
        hall("neutron_sans",NEUTRON_SANS_1TO1);
        hall("ucn_bottle",UCN_BOTTLE_1TO1);
        hall("muon_g2_ring",MUON_G2_RING_1TO1);
        hall("alpha_g_tower",ALPHA_G_TOWER_1TO1);
        hall("ligo_kilonova",LIGO_KILONOVA_1TO1);
        hall("solar_core_lab",SOLAR_CORE_1TO1);
        hall("medical_cyclotron",MEDICAL_CYCLOTRON_1TO1);
        hall("msr_chemistry_loop",MSR_CHEMISTRY_LOOP_1TO1);
        hall("divertor_testbed",DIVERTOR_TESTBED_1TO1);
        hall("legend_ge76",LEGEND_GE76_1TO1);
        hall("nep_thruster_bay",NEP_THRUSTER_BAY_1TO1);
        hall("spi_mitigator",SPI_MITIGATOR_1TO1);
        hall("mri_3t_suite",MRI_3T_SUITE_1TO1);
        hall("radiobiology_lab",RADIOBIOLOGY_LAB_1TO1);
        hall("th229_nuclear_clock",TH229_NUCLEAR_CLOCK_1TO1);
        hall("heavy_water_tower",HEAVY_WATER_TOWER_1TO1);
        hall("aneutronic_frc",ANEUTRONIC_FRC_1TO1);
        hall("nuclear_desalination",NUCLEAR_DESALINATION_1TO1);

        campus("classroom",ClassroomCampus::withWings,LINAC_RING_1TO1,PET_CT_SUITE_1TO1);
        campus("gif_park",GifParkBuilder::build,ADS_CORE_1TO1,MSR_CHEMISTRY_LOOP_1TO1);
        campus("fusion_park",FusionHall::campus,SPI_MITIGATOR_1TO1,DIVERTOR_TESTBED_1TO1);
        campus("detector_park",DetectorParkBuilder::build,ONION_COLLIDER_1TO1,MUOGRAPHY_TELESCOPE_1TO1);
        campus("ic_campus",IcCampusBuilder::build,CONTAINMENT_DOME_1TO1,METROLOGY_HALL_1TO1);
        campus("advanced_lab",AdvancedLabBuilder::build,PENNING_TRAP_1TO1,WU_CRYOSTAT_1TO1);
        campus("metrology_institute",StandardsCampus::build,METROLOGY_HALL_1TO1,NEUTRON_SANS_1TO1);
        campus("accelerator_isotope_center",AcceleratorCenterBuilder::build,LINAC_RING_1TO1,MEDICAL_CYCLOTRON_1TO1);
        campus("megascience_park",MegascienceParkBuilder::build,CSNS_SPALLATION_1TO1,JUNO_SPHERE_1TO1);
        campus("nuclear_city",NuclearCityBuilder::build,CONTAINMENT_DOME_1TO1,NUCLEAR_DESALINATION_1TO1);
        campus("frontier_spaceport",FrontierSpaceportBuilder::build,NTR_ROCKET_STAND_1TO1,NEP_THRUSTER_BAY_1TO1);
        campus("nuclear_medicine_center",NuclearMedicineCenterBuilder::build,PROTON_GANTRY_1TO1,MRI_3T_SUITE_1TO1);
        campus("nobel_hall",NobelHallBuilder::build,SUPER_K_TANK_1TO1,POUND_REBKA_TOWER_1TO1);
        campus("quantum_nuclear_lab",QuantumNuclearLabBuilder::build,PENNING_TRAP_1TO1,ALPHA_G_TOWER_1TO1);
        campus("applied_nuclear_park",AppliedNuclearParkBuilder::build,GAMMA_BUNKER_1TO1,MMRTG_CHAMBER_1TO1);
        campus("centennial_pavilion",CentennialPavilionBuilder::build,MUOGRAPHY_TELESCOPE_1TO1,TRITIUM_TOWER_1TO1);
        campus("nuclear_history_museum",NuclearHistoryMuseumBuilder::build,CP1_PILE_1TO1,OKLO_REACTOR_1TO1);
        campus("precision_frontier_wing",PrecisionFrontierWingBuilder::build,NEUTRON_SANS_1TO1,MUON_G2_RING_1TO1);
        campus("cosmos_antimatter_dome",CosmosAntimatterDomeBuilder::build,LIGO_KILONOVA_1TO1,SOLAR_CORE_1TO1);
        campus("engineering_frontier_hall",EngFrontierHallBuilder::build,MEDICAL_CYCLOTRON_1TO1,DIVERTOR_TESTBED_1TO1);
        campus("grand_20_sanctuary",Grand20SanctuaryBuilder::build,LEGEND_GE76_1TO1,SPI_MITIGATOR_1TO1);
        campus("quantum_bio_wing",QuantumBioWingBuilder::build,MRI_3T_SUITE_1TO1,RADIOBIOLOGY_LAB_1TO1);
        campus("civilization_pavilion",CivilizationPavilionBuilder::build,HEAVY_WATER_TOWER_1TO1,ANEUTRONIC_FRC_1TO1);
    }

    static String singleName(MonumentalKind kind) {
        return SITES.entrySet().stream().filter(e->!e.getKey().equals("spect_suite")
                && e.getValue().halls.size()==1 && e.getValue().halls.getFirst()==kind)
                .map(Map.Entry::getKey).findFirst().orElseThrow();
    }

    public static List<Hall> halls(String name) {
        if(name.equals("spect_suite"))return List.of(new Hall(0,PET_CT_SUITE_1TO1,
                com.nucleolab.frontier.ClinicalRooms.spect()));
        var kinds = SITES.get(name).halls;
        var first = HumanScaleLayout.of(kinds.getFirst());
        if (kinds.size()==1) return List.of(new Hall(0,kinds.getFirst(),first));
        var second = HumanScaleLayout.of(kinds.getLast());
        return List.of(new Hall(24-first.left(),kinds.getFirst(),first),
                new Hall(-24-second.right(),kinds.getLast(),second));
    }

    static LiteralArgumentBuilder<CommandSourceStack> commands() {
        var root = literal("scale").requires(s -> s.hasPermission(2));
        root.then(literal("orbital_station").executes(c->ResearchSites.orbit(c.getSource(),false))
                .then(literal("size").executes(c->ResearchSites.orbit(c.getSource(),true))));
        root.then(literal("xfel_facility").executes(c->ResearchSites.beam(c.getSource(),false))
                .then(literal("size").executes(c->ResearchSites.beam(c.getSource(),true))));
        root.then(literal("nuclear_apps").executes(c->DemoStructures.applicationsHall(c.getSource(),false))
                .then(literal("size").executes(c->DemoStructures.applicationsHall(c.getSource(),true))));
        root.then(literal("neutral_beam").executes(c->HeatingGallery.place(c.getSource(),false))
                .then(literal("size").executes(c->HeatingGallery.place(c.getSource(),true))));
        root.then(literal("pool_reactor").executes(c->PoolHall.place(c.getSource(),false))
                .then(literal("size").executes(c->PoolHall.place(c.getSource(),true))));
        for(String line:new String[]{"heps_ring","lhaaso","hiaf","flash"})
            root.then(literal(line).executes(c->FieldSites.place(c.getSource(),line,false))
                    .then(literal("size").executes(c->FieldSites.place(c.getSource(),line,true))));
        // The original scale classroom includes the two annexes. The seven-station
        // classroom has its own preview below "classroom full".
        root.then(literal("metrology_campus").executes(c->place(c.getSource(),"metrology_institute"))
                .then(literal("size").executes(c->size(c.getSource(),"metrology_institute"))));
        for (var name:SITES.keySet()) {
            var entry = literal(name).executes(ctx -> place(ctx.getSource(),name))
                    .then(literal("size").executes(ctx -> size(ctx.getSource(),name)));
            if (name.equals("ligo_kilonova")) entry.then(InterferometerArms.command());
            root.then(entry);
        }
        for (var d:com.nucleolab.fusionlab.FusionDesign.values()) {
            var site=literal(d.id).executes(ctx -> FusionHall.single(ctx.getSource(),d,false))
                    .then(literal("size").executes(ctx -> FusionHall.single(ctx.getSource(),d,true)));
            if(FusionWorkshops.plot(d)!=null)site.then(literal("core")
                    .executes(ctx -> FusionHall.single(ctx.getSource(),d,false,null))
                    .then(literal("size").executes(ctx -> FusionHall.single(ctx.getSource(),d,true,null))));
            root.then(site);
        }
        for (var type:VesselGallery.Exhibit.values()) root.then(literal(type.id)
                .executes(ctx -> PlantDemoBuilder.gallery(ctx.getSource(), type, false))
                .then(literal("upgrade").executes(ctx -> PlantDemoBuilder.upgrade(ctx.getSource(),type)))
                .then(literal("size").executes(ctx -> PlantDemoBuilder.gallery(ctx.getSource(), type, true))));
        return root;
    }

    private static int size(CommandSourceStack source,String name) throws CommandSyntaxException {
        if(ResearchCampus.handles(name))return ResearchCampus.build(source,name,true);
        var wings = halls(name);
        boolean campus = wings.size()>1;
        int left = wings.getLast().x + wings.getLast().plan.left();
        int right = wings.getFirst().x + wings.getFirst().plan.right();
        int height = campus ? 27 : 0;
        int depth = campus ? 49 : 0;
        for(var wing:wings) {
            height=Math.max(height,wing.plan.height());
            depth=Math.max(depth,wing.plan.depth());
        }
        if(name.equals("gif_park")) {
            height=Math.max(height,PlantCampus.galleryHeight());
            depth=PlantCampus.farRow(wings)+com.nucleolab.plant.WorkingVessel.of(VesselGallery.Exhibit.SFR).depth();
            left=Math.min(left,-96);
            right=Math.max(right,96);
        }
        if(name.equals("fusion_park")) {
            left=Math.min(left,-70);right=Math.max(right,70);
            depth=FusionHall.rear()+124;height=34;
        }
        if(name.equals("ic_campus")){
            depth=Math.max(depth,48);
            height=Math.max(height,44);
        }
        var msg=Component.translatable("nucleolab.scale.size",name,-left,right,height,depth,name.equals("gif_park")?40:campus?3:0);
        source.sendSuccess(()->msg,false);
        return 1;
    }

    private static BlockPos at(BlockPos base,Direction forward,int x,int z) {
        return base.relative(forward.getClockWise(),x).relative(forward,z);
    }

    private static Map<BlockPos,BlockState> concourse(BlockPos base,Direction forward,List<Hall> wings) {
        var walk = new LinkedHashMap<BlockPos,BlockState>();
        int start=wings.getLast().x-2, end=wings.getFirst().x+2;
        for(int x=start;x<=end;x++) {
            walk.put(at(base,forward,x,-3),Blocks.POLISHED_ANDESITE_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING,forward));
            walk.put(at(base,forward,x,-2),(x%5==0 ? Blocks.SEA_LANTERN : Blocks.SMOOTH_STONE).defaultBlockState());
            walk.put(at(base,forward,x,-1),(x%5==0 ? Blocks.CYAN_CONCRETE : Blocks.SMOOTH_STONE).defaultBlockState());
            if(Math.abs(x)>1) walk.put(at(base,forward,x,0),Blocks.POLISHED_ANDESITE_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING,forward.getOpposite()));
        }
        return walk;
    }

    static BlockPos obstruction(net.minecraft.server.level.ServerPlayer player, BlockPos a, BlockPos b) {
        var level=player.serverLevel();
        if(!level.isInWorldBounds(a) || !level.getWorldBorder().isWithinBounds(a)) return a;
        if(!level.isInWorldBounds(b) || !level.getWorldBorder().isWithinBounds(b)) return b;
        if(PlannedPlacement.survey(player,a,b))return null;
        var area=AABB.encapsulatingFullBlocks(a,b);
        for (var p:BlockPos.betweenClosed(a,b)) {
            if (!level.isLoaded(p) || !level.getBlockState(p).isAir() || !level.mayInteract(player,p))
                return p.immutable();
        }
        for(var e:level.getEntitiesOfClass(LivingEntity.class,area,entity->!entity.isSpectator()))
            return e.blockPosition();
        return null;
    }

    private static int blocked(CommandSourceStack source,BlockPos p) {
        source.sendFailure(Component.translatable("command.nucleolab.blocked",p.getX(),p.getY(),p.getZ()));
        return 0;
    }

    static int place(CommandSourceStack source,String name) throws CommandSyntaxException {
        if(ResearchCampus.handles(name))return ResearchCampus.build(source,name,false);
        if(name.equals("gif_park")||name.equals("ic_campus")){
            var steps=new java.util.ArrayList<Runnable>();
            for(var kind:SITES.get(name).halls)steps.add(()->HumanScaleLayout.of(kind));
            PlantCampus.templates(name.equals("gif_park"),steps);
            if(PlannedPlacement.campus(steps,()->assemble(source,name)))return 1;
        }
        return assemble(source,name);
    }
    private static int assemble(CommandSourceStack incoming,String name) throws CommandSyntaxException {
        var site=SITES.get(name);
        var player=incoming.getPlayerOrException();
        // Like the teaching builders, always use the operator's actual level.
        // Also keep the preflight and the concourse in that level for /execute in.
        var source=incoming.withLevel(player.serverLevel());
        var base=PlannedPlacement.origin(player);
        var forward=PlannedPlacement.forward(player);
        var wings=halls(name);
        for (var h:wings) {
            var low=at(base,forward,h.x+h.plan.left(),1);
            var high=at(base,forward,h.x+h.plan.right(),h.plan.depth()).above(h.plan.height()-1);
            var hit=obstruction(player,low,high);
            if (hit!=null) return blocked(source,hit);
        }
        boolean gif=name.equals("gif_park");
        var plants=gif||name.equals("ic_campus")?new PlantCampus(player,gif,wings):null;
        if(site.court!=null && PlannedPlacement.section(()->{
            if(plants!=null) {
                var blockedAt=plants.obstruction();
                if(blockedAt!=null)return blocked(source,blockedAt);
            }
            var walk=concourse(base,forward,wings);
            for (var pos:walk.keySet()) {
                var hit=obstruction(player,pos,pos.above(2));
                if (hit!=null) return blocked(source,hit);
            }
            int result=plants==null?site.court.build(source)
                    :gif?GifParkBuilder.full(source,plants):IcCampusBuilder.full(source,plants);
            return result!=0 && PlannedPlacement.place(source,source.getLevel(),walk)?1:0;
        })==0)return 0;
        for(var hall:wings)if(PlannedPlacement.section(()->{
            if (hall.plan()!=HumanScaleLayout.prior(hall.kind()))
                return ResearchCampus.placeWing(source,hall)?1:0;
            var entry = at(base,forward,hall.x,0);
            if (MonumentalDemoBuilder.atScale(source,entry,hall.kind)==0) return 0;
            for (var part:hall.plan.hardware().entrySet()) {
                if (!(part.getValue() instanceof com.nucleolab.machine.InstrumentBlock)) continue;
                var p=part.getKey();
                var console=at(entry,forward,p.getX(),p.getZ()).above(p.getY());
                source.sendSuccess(() -> Component.translatable("nucleolab.scale.console",part.getValue().getName(),
                        console.getX(),console.getY(),console.getZ()),false);
            }
            return 1;
        })==0)return 0;
        if(plants!=null)return PlannedPlacement.section(()->{
            PlannedPlacement.finish(()->{plants.linkHall(wings);return 1;});
            return size(source,name);
        });
        if (name.equals("ligo_kilonova")) {
            var corner = at(base,forward,-30,10);
            source.sendSuccess(() -> Component.translatable("nucleolab.scale.arm",forward.getName(),
                    corner.getX(),corner.getY(),corner.getZ(),forward.getClockWise().getName()), false);
        }
        return size(source,name);
    }
}
