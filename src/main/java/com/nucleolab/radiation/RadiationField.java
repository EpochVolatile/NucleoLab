package com.nucleolab.radiation;

import com.nucleolab.server.Performance;

import com.nucleolab.accelerator.AcceleratorContent;
import com.nucleolab.applied.AppliedContent;
import com.nucleolab.centennial.CentennialContent;
import com.nucleolab.history.HistoryContent;
import com.nucleolab.precision.PrecisionContent;
import com.nucleolab.cosmos.CosmosContent;
import com.nucleolab.engfrontier.EngFrontierContent;
import com.nucleolab.grand20.Grand20Content;
import com.nucleolab.quantumbio.QuantumBioContent;
import com.nucleolab.civ22.Civ22Content;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.fuel.FuelContent;
import com.nucleolab.medicine.MedicineContent;
import com.nucleolab.metrology.MetrologyContent;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.quantum.QuantumContent;
import com.nucleolab.physics.radiation.DoseBreakdown;
import com.nucleolab.physics.radiation.DoseCalculator;
import com.nucleolab.physics.radiation.PointRadiationSource;
import com.nucleolab.physics.radiation.ShieldingProfile;
import com.nucleolab.physics.radiation.Vec3d;
import com.nucleolab.fusionlab.FusionLabContent;
import com.nucleolab.reactor.ReactorContent;
import com.nucleolab.plant.PlantContent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import static com.nucleolab.radiation.RadiationContent.*;

public final class RadiationField {
    public static final int INTERVAL = 10;
    private static final int RANGE = 24;

    private RadiationField() {}

    public static Vec3d center(BlockPos p) {
        return new Vec3d(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5);
    }

    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % INTERVAL != 0) return;
        var armor = armor(player);
        if (armor.exoPieces() == 4) {
            GuideProgress.awardAchievement(player, com.nucleolab.guide.NuclearAchievement.EXOSUIT_GUARDIAN);
        }
        Vec3d detector = new Vec3d(player.getX(), player.getY() + 1, player.getZ());
        var rate = armor.apply(measure(player, detector));
        double increment = rate.doseForSeconds(INTERVAL / 20.0);
        var data = new PlayerRadiation(rate, player.getData(RADIATION).cumulative() + increment);
        player.setData(DAILY_DOSE, player.getData(DAILY_DOSE).add(day(player), increment));
        player.setData(RADIATION, data);
        PacketDistributor.sendToPlayer(player, new SyncDosePayload(data));
    }

    static long day(ServerPlayer player) {
        return Math.floorDiv(player.server.overworld().getDayTime(), 24000L);
    }

    record Armor(int labPieces, int exoPieces, boolean cabin) {
        DoseBreakdown apply(DoseBreakdown rate) {
            var worn=rate.withAdvancedArmor(labPieces,exoPieces);
            return cabin?com.nucleolab.physics.expedition.RadiantBus.shell(worn):worn;
        }
    }

    static Armor armor(ServerPlayer player) {
        int labPieces = 0;
        int exoPieces = 0;
        for (var stack : player.getArmorSlots()) {
            if (stack.getItem() instanceof ArmorItem armor) {
                if (armor.getMaterial().is(SUIT.getKey())) labPieces++;
                else if (armor.getMaterial().is(FrontierContent.EXOSUIT_MATERIAL.getKey())) exoPieces++;
            }
        }
        return new Armor(labPieces,exoPieces,player.getVehicle() instanceof com.nucleolab.expedition.Rover car
                &&car.has(com.nucleolab.expedition.Polar.Gear.SHELL));
    }

    public static DoseBreakdown measure(ServerPlayer player, Vec3d detector) {
        var level = player.serverLevel();
        long perfStart=Performance.begin(level,Performance.Part.FIELD,player.getUUID().getLeastSignificantBits());
        try {
            var emitters = sources(level, detector);
            var rate = DoseCalculator.total(emitters, detector, (x, y, z) -> material(level, x, y, z));
            GuideProgress.measure(player, detector, emitters, rate);
            return rate;
        } finally {Performance.end(level,Performance.Part.FIELD,perfStart);}

    }

    public static DoseBreakdown at(ServerLevel level, Vec3d detector) {
        long perfStart=Performance.begin(level,Performance.Part.FIELD,BlockPos.containing(detector.x(),detector.y(),detector.z()).asLong());
        try {
            return DoseCalculator.total(sources(level, detector), detector, (x, y, z) -> material(level, x, y, z));
        } finally {Performance.end(level,Performance.Part.FIELD,perfStart);}

    }

    public static List<PointRadiationSource> sources(ServerLevel level, Vec3d detector) {
        return sources(level, detector, RANGE);
    }

    public static List<PointRadiationSource> sources(ServerLevel level, Vec3d detector, int range) {
        if (range < 0 || range > RANGE) throw new IllegalArgumentException("Source radius");
        int x = (int) Math.floor(detector.x()), z = (int) Math.floor(detector.z());
        var nearby = new ArrayList<PointRadiationSource>();
        int limit=com.nucleolab.server.Operations.sources.getAsInt();
        var candidates=new java.util.PriorityQueue<Candidate>(Math.min(32,limit),CLOSEST.reversed());
        for (int cx = (x - range) >> 4; cx <= (x + range) >> 4; cx++) {
            for (int cz = (z - range) >> 4; cz <= (z + range) >> 4; cz++) {
                var chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (var entity : chunk.getBlockEntities().values()) {
                    if (!entity.isRemoved() && entity instanceof RadiationEmitter emitter) {
                        var p=entity.getBlockPos();
                        consider(candidates,limit,emitter,detector,p.getX()+.5,p.getY()+.5,p.getZ()+.5,p.asLong());
                    }
                }
            }
        }
        // Only tracked entities in this level. The rear socket is offset from the centre.
        double edge=range+2;
        var around=new net.minecraft.world.phys.AABB(detector.x()-edge, detector.y()-edge, detector.z()-edge,
                detector.x()+edge, detector.y()+edge, detector.z()+edge);
        for (var car:level.getEntitiesOfClass(com.nucleolab.expedition.Rover.class,around))
            consider(candidates,limit,car,detector,car.getX(),car.getY(),car.getZ(),car.getUUID().getLeastSignificantBits());
        for(var candidate:candidates)
            candidate.emitter.emission().filter(s->s.position().distanceSquared(detector)<=range*range).ifPresent(nearby::add);
        nearby.sort(Comparator.comparingDouble((PointRadiationSource s) -> s.position().x())
                .thenComparingDouble(s -> s.position().y()).thenComparingDouble(s -> s.position().z()));
        return nearby;
    }

    private record Candidate(RadiationEmitter emitter,double distance,long key) {}
    private static final Comparator<Candidate> CLOSEST=Comparator.comparingDouble(Candidate::distance)
            .thenComparingLong(Candidate::key);
    // Bound expensive source updates and DDA rays without introducing chunk-order bias.
    private static void consider(java.util.PriorityQueue<Candidate> queue,int max,RadiationEmitter emitter,
                                 Vec3d at,double x,double y,double z,long key){
        var entry=new Candidate(emitter,new Vec3d(x,y,z).distanceSquared(at),key);
        if(queue.size()==max) {
            if(CLOSEST.compare(entry,queue.peek())>=0)return;
            queue.remove();
        }
        queue.add(entry);
    }

    public static ShieldingProfile material(ServerLevel level, int x, int y, int z) {
        var chunk = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
        return chunk == null ? ShieldingProfile.AIR : profile(chunk.getBlockState(new BlockPos(x, y, z)));
    }

    public static ShieldingProfile profile(BlockState state) {
        if (state.isAir() || state.getBlock() instanceof CalibrationSourceBlock) return ShieldingProfile.AIR;
        if (state.is(LEAD.get()) || state.is(DetectorContent.MCA_LEAD_CASTLE.get())
                || state.is(AcceleratorContent.BEAM_DUMP_SHIELD.get())
                || state.is(EngFrontierContent.TUNGSTEN_MONOBLOCK_TILE.get())
                || state.is(Grand20Content.ENRICHED_GE76_CRYOSTAT.get())) return ShieldingProfile.LEAD;
        if (state.is(FuelContent.SHIELD.get()) || state.is(FrontierContent.CORE_CATCHER_CRUCIBLE.get())) return ShieldingProfile.DEPLETED;
        if (state.is(LEAD_GLASS.get()) || state.is(PlantContent.VESSEL_WINDOW.get())
                || state.is(AcceleratorContent.HOT_CELL_WORKSTATION.get())
                || state.is(MedicineContent.PET_LYSO_DETECTOR_RING.get())) return ShieldingProfile.LEAD_GLASS;
        if (state.is(PARAFFIN.get()) || state.getFluidState().is(FluidTags.WATER)
                || state.is(FrontierContent.WATER_SHIELD_VETO_WALL.get())
                || state.is(FrontierContent.PRHR_GRAVITY_TANK.get())
                || state.is(MetrologyContent.MANGANESE_BATH_TANK.get())) return ShieldingProfile.WATER;
        if (state.is(BlockTags.PLANKS) || state.is(BlockTags.LOGS) || state.is(BlockTags.WOOL)
                || state.is(Blocks.BOOKSHELF)) return ShieldingProfile.WOOD;
        if (state.is(Blocks.GLASS) || state.is(Tags.Blocks.GLASS_BLOCKS) || state.is(Tags.Blocks.GLASS_PANES)
                || state.is(FrontierContent.ACRYLIC_VESSEL_SHELL.get())
                || state.is(NobelContent.BUBBLE_CHAMBER_WINDOW.get())
                || state.is(CosmosContent.BOREXINO_SCINTILLATOR_DOME.get())
                || state.is(QuantumBioContent.MICROBEAM_CELL_CHAMBER.get()))
            return ShieldingProfile.GLASS;
        if (state.is(CONCRETE.get()) || state.is(Tags.Blocks.CONCRETES) || state.is(Blocks.IRON_BLOCK)
                || state.is(ReactorContent.WALL.get()) || state.is(ReactorContent.GRID.get())
                || state.is(PlantContent.VESSEL_HULL.get()) || state.is(PlantContent.SALT_DRAIN_TANK.get())
                || state.is(FusionLabContent.CRYOSTAT_WALL.get())
                || state.is(FusionLabContent.TUNGSTEN_DIVERTOR.get())
                || state.is(FusionLabContent.TARGET_CHAMBER_HULL.get())
                || state.is(FrontierContent.CONTAINMENT_CONCRETE_DOME.get())
                || state.is(FrontierContent.STEEL_LINER_WALL.get())
                || state.is(FrontierContent.HADRON_HCAL_IRON.get())
                || state.is(FrontierContent.GANTRY_STEEL_DRUM.get())
                || state.is(FrontierContent.SRF_CRYOMODULE_BLOCK.get())
                || state.is(FrontierContent.FODO_DIPOLE_MAGNET.get())
                || state.is(FrontierContent.SUPERCONDUCTING_BENDING_MAGNET.get())
                || state.is(FrontierContent.SOLENOID_CRYOSTAT_RING.get())
                || state.is(FrontierContent.MUON_CHAMBER_PLATE.get())
                || state.is(MedicineContent.CT_HELICAL_GANTRY_ARCH.get())
                || state.is(NobelContent.MOSSBAUER_TOWER_COLUMN.get())
                || state.is(QuantumContent.PENNING_ELECTRODE_RING.get())
                || state.is(QuantumContent.ADIABATIC_CRYOSTAT_WALL.get())
                || state.is(AppliedContent.IRRADIATOR_MAZE_CONCRETE.get())
                || state.is(AppliedContent.THERMAL_VAC_CHAMBER_WALL.get())
                || state.is(CentennialContent.MUON_HODOSCOPE_PLANE.get())
                || state.is(CentennialContent.CRYO_DISTILLATION_COLUMN.get())
                || state.is(HistoryContent.OKLO_SANDSTONE_MATRIX.get())
                || state.is(HistoryContent.CP1_GRAPHITE_BRICK.get())
                || state.is(HistoryContent.AMS_MAGNET_YOKE.get())
                || state.is(PrecisionContent.NEUTRON_SUPERMIRROR_GUIDE.get())
                || state.is(PrecisionContent.UCN_MAGNETIC_TRAP_COIL.get())
                || state.is(PrecisionContent.MUON_STORAGE_MAGNET.get())
                || state.is(CosmosContent.ANTIPROTON_DECELERATOR_RING.get())
                || state.is(CosmosContent.LIGO_VACUUM_BEAM_TUBE.get())
                || state.is(EngFrontierContent.CYCLOTRON_SELF_SHIELD_WALL.get())
                || state.is(EngFrontierContent.HASTELLOY_SALT_VESSEL.get())
                || state.is(Grand20Content.XENON_HALL_THRUSTER_RING.get())
                || state.is(Grand20Content.SHATTERED_PELLET_GUN_WALL.get())
                || state.is(QuantumBioContent.SUPERCONDUCTING_MRI_BORE.get())
                || state.is(QuantumBioContent.TH229_VUV_CAVITY_WALL.get())
                || state.is(Civ22Content.GIRDLER_SULFIDE_COLUMN.get())
                || state.is(Civ22Content.FRC_DIRECT_CONVERTER_RING.get())
                || state.is(Civ22Content.MED_DESALINATION_EVAPORATOR.get()))
            return ShieldingProfile.CONCRETE;
        return state.canOcclude() ? ShieldingProfile.STONE : ShieldingProfile.AIR;
    }
}
