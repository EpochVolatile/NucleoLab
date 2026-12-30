package com.nucleolab.guide;

import com.nucleolab.NucleoLab;
import com.nucleolab.fusionlab.CraftPlatformControllerBlockEntity;
import com.nucleolab.fusionlab.FusionFacilityControllerBlockEntity;
import com.nucleolab.fusionlab.LaserIcfControllerBlockEntity;
import com.nucleolab.fusionlab.ZPinchControllerBlockEntity;
import com.nucleolab.physics.collider.DetectorEvent;
import com.nucleolab.physics.collider.StandardModelParticle;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.DetectorFamily;
import com.nucleolab.physics.fusionlab.FusionArchetype;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.particle.ParticleSpecies;
import com.nucleolab.physics.plant.ReactorArchetype;
import com.nucleolab.physics.radiation.DoseBand;
import com.nucleolab.physics.radiation.DoseBreakdown;
import com.nucleolab.physics.radiation.DoseCalculator;
import com.nucleolab.physics.radiation.PointRadiationSource;
import com.nucleolab.physics.radiation.ShieldingProfile;
import com.nucleolab.physics.radiation.Vec3d;
import com.nucleolab.plant.GiantTurbineControllerBlockEntity;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.radiation.RadiationField;
import com.nucleolab.reactor.PoolReactorControllerBlockEntity;
import com.nucleolab.sample.NuclideSampleComponent;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent.AdvancementProgressEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import static com.nucleolab.guide.Experiment.*;
import static com.nucleolab.guide.GuideContent.DISCOVERY;

/** Only the server awards progress. Both grant and revoke events update the same player attachment. */
public final class GuideProgress {
    private GuideProgress() {}

    static void joined(Player player) {
        if (player instanceof ServerPlayer server) {
            com.nucleolab.team.Collective.refresh(server);
            sync(server,false);
        }
    }

    static void changed(AdvancementProgressEvent event) {
        var id = event.getAdvancement().id();
        if (id.getNamespace().equals(NucleoLab.MODID)
                && (id.getPath().startsWith("experiments/") || id.getPath().startsWith("discovery/"))
                && event.getEntity() instanceof ServerPlayer server) {
            if (event.getProgressType() == AdvancementProgressEvent.ProgressType.GRANT) {
                update(server, GuideContent.FIELD_NOTES, true);
            }
            sync(server, false);
        }
    }

    private static AdvancementProgress progress(ServerPlayer player, ResourceLocation id) {
        var holder = player.server.getAdvancements().get(id);
        return holder == null ? null : player.getAdvancements().getOrStartProgress(holder);
    }

    /** Also imports prior analyzer discoveries when a world is opened for the first time with the notebook. */
    public static void sync(ServerPlayer player, boolean open) {
        sync(player, open, false);
    }

    public static void openStandardModel(ServerPlayer player) {
        sync(player, true, true);
    }

    private static void sync(ServerPlayer player, boolean open, boolean wall) {
        if (open) update(player, GuideContent.FIELD_NOTES, true);
        var nuclides = new HashSet<String>();
        var experiments = new HashSet<String>();
        var articles = new HashSet<String>();
        for (var spec : NuclideRegistry.core()) {
            var p = progress(player, NucleoLab.id("discovery/" + spec.id()));
            if (p != null && p.isDone()) nuclides.add(spec.id());
        }
        var evidence=new java.util.HashSet<String>();
        int shields = 0, fuelSteps = 0;
        for (var exp : Experiment.values()) {
            var p = progress(player, exp.advancement());
            if (p == null) continue;
            if(exp.criteria.size()>1)for(String key:exp.criteria){
                var part=p.getCriterion(key);
                if(part!=null&&part.isDone())evidence.add("criterion/"+exp.id+"/"+key);
            }
            if (exp == FUEL_CYCLE) {
                for (String key : exp.criteria) {
                    var criterion = p.getCriterion(key);
                    if (criterion != null && criterion.isDone()) fuelSteps++;
                }
            }
            if (exp == SHIELDING) {
                for (int i = 0; i < exp.criteria.size(); i++) {
                    var criterion = p.getCriterion(exp.criteria.get(i));
                    if (criterion != null && criterion.isDone()) shields |= 1 << i;
                }
            }
            if (p.isDone()) {
                experiments.add(exp.id);
                articles.add(exp.article);
            }
        }
        var old = player.getData(DISCOVERY);
        var data = new PlayerDiscoveryData(nuclides, experiments, articles, old.discoveredParticles(), old.deflections(),
                old.standardModel(), old.reactorArchetypes(), old.fusionArchetypes(), old.detectorArchetypes());
        player.setData(DISCOVERY, data);
        checkAchievements(player, data);
        com.nucleolab.team.Collective.criteria(player,evidence);
        var projected=com.nucleolab.team.Collective.view(player,data);
        if(projected!=data){
            var team=com.nucleolab.team.Collective.ledger(player.serverLevel(),player.getUUID());
            for(int i=0;i<SHIELDING.criteria.size();i++)
                if(team.has("criterion/"+SHIELDING.id+"/"+SHIELDING.criteria.get(i)))shields|=1<<i;
            int shared=0;
            for(String key:FUEL_CYCLE.criteria)if(team.has("criterion/"+FUEL_CYCLE.id+"/"+key))shared++;
            fuelSteps=Math.max(shared,fuelSteps);
        }
        PacketDistributor.sendToPlayer(player,new SyncDiscoveryPayload(projected,shields,fuelSteps,open,wall,com.nucleolab.team.Collective.summary(player)));
    }

    public static void awardAchievement(ServerPlayer player, NuclearAchievement ach) {
        if (player == null || player.isSpectator() || ach == null) return;
        update(player, NuclearAchievement.ROOT, true);
        var holder = player.server.getAdvancements().get(ach.advancementId());
        if (holder != null) {
            var p = player.getAdvancements().getOrStartProgress(holder);
            if (!p.isDone()) {
                player.getAdvancements().award(holder, "earned");
            }
        }
    }

    private static void checkAchievements(ServerPlayer player, PlayerDiscoveryData data) {
        var done = data.completedExperiments();
        if (done.contains(BACKGROUND.id)) awardAchievement(player, NuclearAchievement.ALARA_INITIATE);
        if (done.contains(SHIELDING.id)) awardAchievement(player, NuclearAchievement.THREE_CHANNEL_SHIELD);
        if (data.discoveredNuclides().size() >= 25) awardAchievement(player, NuclearAchievement.NUCLIDE_EXPLORER_25);
        if (data.discoveredNuclides().size() >= 52) awardAchievement(player, NuclearAchievement.NUCLIDE_CARTOGRAPHER_52);
        if (done.contains(CRITICALITY.id)) awardAchievement(player, NuclearAchievement.BLUE_CHERENKOV);
        if (done.contains(PWR_LOOP.id)) awardAchievement(player, NuclearAchievement.MONUMENTAL_PWR_ENGINEER);
        if (done.contains(GEN_IV_MASTERY.id)) awardAchievement(player, NuclearAchievement.GEN_IV_INNOVATOR);
        if (data.reactorArchetypes().size() >= ReactorArchetype.CATALOG.size()) awardAchievement(player, NuclearAchievement.FISSION_FLEET_ADMIRAL);
        if (done.contains(CONTAINMENT_AND_CORE_FQ.id)) awardAchievement(player, NuclearAchievement.ZERO_AC_SBO_SURVIVOR);
        if (done.contains(CLOSED_FUEL_PUREX_REPO.id)) awardAchievement(player, NuclearAchievement.CLOSED_CYCLE_PUREX);
        if (done.contains(TOKAMAK.id)) awardAchievement(player, NuclearAchievement.LAWSON_BREAKEVEN);
        if (data.fusionArchetypes().size() >= FusionArchetype.CATALOG.size()) awardAchievement(player, NuclearAchievement.GRAND_FUSION_PIONEER);
        if (done.contains(NERVA_NUCLEAR_ROCKET.id)) awardAchievement(player, NuclearAchievement.MARS_IN_115_DAYS);
        if (done.contains(KILOPOWER_SPACE_REACTOR.id)) awardAchievement(player, NuclearAchievement.LUNAR_NIGHT_KILOPOWER);
        if (done.contains(ADS_SUBCRITICAL_TRANSMUTATION.id)) awardAchievement(player, NuclearAchievement.WASTE_TO_300_YEARS_ADS);
        if (done.contains(MCA_CALIBRATION_ID.id)) awardAchievement(player, NuclearAchievement.GAMMA_SPECTROSCOPIST);
        if (done.contains(HPGE_CRYO_DOUBLET.id)) awardAchievement(player, NuclearAchievement.SPLIT_U235_RA226_DOUBLET);
        if (done.contains(RPS_PID_CONTROL.id)) awardAchievement(player, NuclearAchievement.SAFETY_RPS_VOTER);
        if (data.detectorArchetypes().size() >= DetectorArchetype.CATALOG.size()) awardAchievement(player, NuclearAchievement.ALL_22_DETECTOR_MASTER);
        if (done.contains(DOSIMETRY_PRIMARY_STANDARDS.id) || done.contains(ACTIVITY_ABSOLUTE_METROLOGY.id)) {
            awardAchievement(player, NuclearAchievement.NATIONAL_METROLOGIST);
        }
        if (done.contains(PROTON_BRAGG_GANTRY.id)) awardAchievement(player, NuclearAchievement.BRAGG_ZERO_EXIT_SURGEON);
        if (data.standardModel().size() >= StandardModelParticle.IDS.size()) awardAchievement(player, NuclearAchievement.STANDARD_MODEL_17);
        if (done.contains(HIAF_RIB_SUPERHEAVY.id)) awardAchievement(player, NuclearAchievement.ISLAND_OF_STABILITY);
        if (done.contains(JUNO_REACTOR_NEUTRINOS.id) || done.contains(PANDAX_XENON_DARK_MATTER.id)) {
            awardAchievement(player, NuclearAchievement.DEEP_UNDERGROUND_HUNTER);
        }
        if (done.contains(IAEA_NUCLEAR_FORENSICS.id)) awardAchievement(player, NuclearAchievement.IAEA_CHIEF_INSPECTOR);
        if (done.contains(RADIOMETRIC_DATING_CLOCKS.id)) awardAchievement(player, NuclearAchievement.FOUR_POINT_FIVE_GYR);
        if (done.contains(CSNS_SPALLATION_TOF.id)) awardAchievement(player, NuclearAchievement.CSNS_SPALLATION_DIRECTOR);
        if (done.contains(SSRF_UNDULATOR_BRAGG.id)) awardAchievement(player, NuclearAchievement.SSRF_XFEL_PHOTON_MASTER);
        if (done.contains(LHAASO_PEV_COSMIC.id)) awardAchievement(player, NuclearAchievement.LHAASO_PEVATRON_HUNTER);
        if (done.contains(MATERIALS_DPA_PIE.id)) awardAchievement(player, NuclearAchievement.MATERIALS_100_DPA_SURVIVOR);
        if (done.contains(AEROSPACE_SEE_AND_NDT.id)) {
            awardAchievement(player, NuclearAchievement.TMR_RAD_HARD_ENGINEER);
            awardAchievement(player, NuclearAchievement.DUAL_BEAM_NDT_INSPECTOR);
        }
        if (data.discoveredNuclides().contains("be10")) awardAchievement(player, NuclearAchievement.COSMOGENIC_ICE_CORE_CLOCK);
        if (data.discoveredNuclides().contains("ac225")) awardAchievement(player, NuclearAchievement.TARGETED_ALPHA_THERAPY);
        if (done.contains(PET_CT_AND_SPECT.id)) {
            awardAchievement(player, NuclearAchievement.PET_CT_TOF_RADIOLOGIST);
            awardAchievement(player, NuclearAchievement.SPECT_VS_PET_SENSITIVITY);
        }
        if (done.contains(NEUTRON_CROSS_SECTION_DOPPLER.id)) {
            awardAchievement(player, NuclearAchievement.DOPPLER_NEGATIVE_FEEDBACK);
            awardAchievement(player, NuclearAchievement.XENON_POISON_SPECTRUM);
        }
        if (done.contains(CONTROL_ROOM_EMERGENCY_DRILLS.id)) awardAchievement(player, NuclearAchievement.SENIOR_REACTOR_OPERATOR);
        if (done.size() >= 80) awardAchievement(player, NuclearAchievement.NUCLEOLAB_ACADEMICIAN_80);
        if (done.size() >= 84) awardAchievement(player, NuclearAchievement.GRAND_LAUREATE_84);
        if (data.discoveredNuclides().contains("bi209")) awardAchievement(player, NuclearAchievement.QUASISTABLE_BISMUTH_209);
        if (data.discoveredNuclides().contains("ar39")) awardAchievement(player, NuclearAchievement.DEEP_OCEAN_ARGON_39);
        if (done.contains(BUBBLE_CHAMBER_TRACKS.id)) {
            awardAchievement(player, NuclearAchievement.BUBBLE_PAIR_SPIRALS);
            awardAchievement(player, NuclearAchievement.GARGAMELLE_NEUTRAL_CURRENT);
        }
        if (done.contains(SUPER_K_AND_SNO.id)) {
            awardAchievement(player, NuclearAchievement.SUPER_K_CHERENKOV_RING);
            awardAchievement(player, NuclearAchievement.SNO_SOLAR_NEUTRINO_SOLVED);
        }
        if (done.contains(POUND_REBKA_MOSSBAUER.id)) {
            awardAchievement(player, NuclearAchievement.MOSSBAUER_RECOILLESS_FE57);
            awardAchievement(player, NuclearAchievement.POUND_REBKA_GRAVITY_SHIFT);
        }
        if (done.size() >= 88 && data.discoveredNuclides().size() >= 58) {
            awardAchievement(player, NuclearAchievement.NOBEL_LAUREATE_88);
        }
        if (done.contains(SEMF_BINDING_CURVE.id)) {
            awardAchievement(player, NuclearAchievement.SEMF_BINDING_CURVE_MASTER);
            awardAchievement(player, NuclearAchievement.IRON_PEAK_SUPERNOVA_WALL);
        }
        if (done.contains(PENNING_TRAP_WEIGHING.id)) {
            awardAchievement(player, NuclearAchievement.PENNING_TRAP_PPB);
        }
        if (data.discoveredNuclides().contains("li11")) awardAchievement(player, NuclearAchievement.LI11_NEUTRON_HALO);
        if (data.discoveredNuclides().contains("sn132")) awardAchievement(player, NuclearAchievement.DOUBLY_MAGIC_SN132);
        if (done.contains(WU_PARITY_VIOLATION.id)) {
            awardAchievement(player, NuclearAchievement.WU_CRYO_10MK_SPIN);
            awardAchievement(player, NuclearAchievement.WU_PARITY_BROKEN_1957);
        }
        if (done.size() >= 92 && data.discoveredNuclides().size() >= 60) {
            awardAchievement(player, NuclearAchievement.QUANTUM_LAUREATE_92);
        }
        if (done.contains(GAMMA_STERILIZATION_PLANT.id)) {
            awardAchievement(player, NuclearAchievement.FOOD_ZERO_INDUCED_BQ);
            awardAchievement(player, NuclearAchievement.STERILE_25KGY_MEDICAL);
        }
        if (done.contains(RADON_HOME_MITIGATION.id)) {
            awardAchievement(player, NuclearAchievement.RADON_BASEMENT_DETECTIVE);
            awardAchievement(player, NuclearAchievement.SUBSLAB_RADON_GUARDIAN);
        }
        if (data.discoveredNuclides().contains("po210")) awardAchievement(player, NuclearAchievement.PO210_ALPHA_PROGENY);
        if (data.discoveredNuclides().contains("ir192")) awardAchievement(player, NuclearAchievement.IR192_WELD_INSPECTOR);
        if (done.contains(DEEP_SPACE_MMRTG_BAY.id)) {
            awardAchievement(player, NuclearAchievement.VOYAGER_45YR_MMRTG);
            awardAchievement(player, NuclearAchievement.STIRLING_26PCT_RTG);
        }
        if (done.size() >= 96 && data.discoveredNuclides().size() >= 62) {
            awardAchievement(player, NuclearAchievement.APPLIED_LAUREATE_96);
        }
        if (done.contains(COSMIC_MUOGRAPHY.id)) {
            awardAchievement(player, NuclearAchievement.SCANPYRAMIDS_BIG_VOID);
            awardAchievement(player, NuclearAchievement.VOLCANO_CORIUM_MUOGRAPHY);
        }
        if (done.contains(TRITIUM_CRYO_DISTILLATION.id)) {
            awardAchievement(player, NuclearAchievement.LI6_TRITIUM_BREEDER);
            awardAchievement(player, NuclearAchievement.CRYO_24K_DISTILLATION);
            awardAchievement(player, NuclearAchievement.ZRCO_HYDRIDE_SAFETY);
        }
        if (data.discoveredNuclides().contains("he4")) awardAchievement(player, NuclearAchievement.DOUBLY_MAGIC_HE4_ASH);
        if (data.discoveredNuclides().size() >= 64) awardAchievement(player, NuclearAchievement.NUCLIDE_CARTOGRAPHER_64);
        if (data.discoveredNuclides().size() >= 66) awardAchievement(player, NuclearAchievement.NUCLIDE_CARTOGRAPHER_66);
        if (data.discoveredNuclides().size() >= 68) awardAchievement(player, NuclearAchievement.NUCLIDE_CARTOGRAPHER_68);
        if (data.discoveredNuclides().size() >= 70) awardAchievement(player, NuclearAchievement.NUCLIDE_CARTOGRAPHER_70);
        if (data.discoveredNuclides().size() >= 72) awardAchievement(player, NuclearAchievement.NUCLIDE_CARTOGRAPHER_72);
        if (data.discoveredNuclides().size() >= 75) awardAchievement(player, NuclearAchievement.NUCLIDE_CARTOGRAPHER_75);
        if (data.discoveredNuclides().size() >= 78) awardAchievement(player, NuclearAchievement.NUCLIDE_CARTOGRAPHER_78);
        if (data.discoveredNuclides().size() >= 80) awardAchievement(player, NuclearAchievement.NUCLIDE_CARTOGRAPHER_80);
        if (player.hasData(GuideContent.QUIZ)) awardQuizMilestones(player);
        if (done.size() >= 100 && data.discoveredNuclides().size() >= 64) {
            awardAchievement(player, NuclearAchievement.CENTENNIAL_100_LAUREATE);
        }
        if (done.size() >= 104 && data.discoveredNuclides().size() >= 66) {
            awardAchievement(player, NuclearAchievement.GRAND_HISTORIAN_104);
        }
        if (done.size() >= 108 && data.discoveredNuclides().size() >= 68) {
            awardAchievement(player, NuclearAchievement.PRECISION_LAUREATE_108);
        }
        if (done.size() >= 112 && data.discoveredNuclides().size() >= 70) {
            awardAchievement(player, NuclearAchievement.COSMOS_SUPREME_LAUREATE_112);
        }
        if (done.size() >= 116 && data.discoveredNuclides().size() >= 72) {
            awardAchievement(player, NuclearAchievement.ENGINEERING_SUPREME_116);
        }
        if (done.size() >= 120 && data.discoveredNuclides().size() >= 75) {
            awardAchievement(player, NuclearAchievement.GRAND_SANCTUARY_120_LAUREATE);
        }
        if (done.size() >= 124 && data.discoveredNuclides().size() >= 78) {
            awardAchievement(player, NuclearAchievement.QUANTUM_BIO_150_LAUREATE);
        }
        if (done.size() >= Experiment.values().length && data.discoveredNuclides().size() >= NuclideRegistry.core().size()) {
            awardAchievement(player, NuclearAchievement.NUCLEAR_CIVILIZATION_160_CROWN);
        }
    }

    public static void award(ServerPlayer player, Experiment experiment, int index) {
        if (player.isSpectator() || player.getData(DISCOVERY).completed(experiment)) return;
        var holder = player.server.getAdvancements().get(experiment.advancement());
        if (holder != null && player.getAdvancements().award(holder, experiment.criteria.get(index))
                && player.getData(DISCOVERY).completed(experiment)) {
            // An action bar message leaves the reactor readouts unobstructed and does not queue operator unlocks.
            player.displayClientMessage(Component.translatable("guide.nucleolab.completed",
                    Component.translatable("guide.nucleolab." + experiment.id + ".title")), true);
        }
    }

    /** Observe production, a wet cooling endpoint and a sealed product, in that order. */
    public static void observeFuel(ServerPlayer player, int index) {
        if (player.isSpectator() || player.getData(DISCOVERY).completed(FUEL_CYCLE)) return;
        var progress = progress(player, FUEL_CYCLE.advancement());
        if (progress == null) return;
        for (int i = 0; i <= index; i++) {
            var criterion = progress.getCriterion(FUEL_CYCLE.criteria.get(i));
            if (criterion == null || i < index && !criterion.isDone()) return;
            if (i == index && !criterion.isDone()) award(player, FUEL_CYCLE, i);
        }
    }

    /** A recorded post-reduction xenon peak independently satisfies all three alternatives. */
    public static void observePeak(ServerPlayer player) {
        for (int i = 0; i < FUEL_CYCLE.criteria.size(); i++) award(player, FUEL_CYCLE, i);
    }

    /** Limit the operator command to the notebook. Recipe unlocks and other advancements are preserved. */
    public static void setAll(ServerPlayer player, boolean grant) {
        Set<String> particles = grant ? Set.of("alpha", "electron", "positron", "cosmic_muon") : Set.of();
        Set<String> plants = grant ? ReactorArchetype.CATALOG.stream().map(a -> a.id).collect(Collectors.toSet()) : Set.of();
        Set<String> fusions = grant ? FusionArchetype.CATALOG.stream().map(a -> a.id).collect(Collectors.toSet()) : Set.of();
        Set<String> detectors = grant ? DetectorArchetype.CATALOG.stream().map(a -> a.id).collect(Collectors.toSet()) : Set.of();
        player.setData(DISCOVERY, player.getData(DISCOVERY).withObservations(particles, Set.of())
                .withStandardModel(grant ? Set.copyOf(StandardModelParticle.IDS) : Set.of())
                .withReactorArchetypes(plants)
                .withFusionArchetypes(fusions)
                .withDetectorArchetypes(detectors));
        for (var spec : NuclideRegistry.core()) update(player, NucleoLab.id("discovery/" + spec.id()), grant);
        for (var experiment : Experiment.values()) update(player, experiment.advancement(), grant);
        update(player, NuclearAchievement.ROOT, grant);
        for (var ach : NuclearAchievement.values()) update(player, ach.advancementId(), grant);
        sync(player, false);
    }

    public static void reconstructed(ServerPlayer player, DetectorEvent event, int slot) {
        if (player.isSpectator() || !event.correct(slot)) return;
        var old = player.getData(DISCOVERY);
        var ids = new HashSet<>(old.standardModel());
        var particle = event.target();
        com.nucleolab.museum.Archive.observe(player,com.nucleolab.museum.Piece.valueOf(particle.name()),"collider",
                event.tier().sqrtSGeV,event.observation().energyGeV(),0);
        ids.add(particle.id());
        var observed = old.withStandardModel(ids);
        player.setData(DISCOVERY, observed);
        int index = DETECTORS.criteria.indexOf(particle.signature.name().toLowerCase(java.util.Locale.ROOT));
        if (index >= 0) award(player, DETECTORS, index);
        if (particle == StandardModelParticle.HIGGS_BOSON && event.tier().sqrtSGeV >= 250) award(player, HIGGS, 0);
        if (player.getData(DISCOVERY) == observed) sync(player, false);
    }

    /** Compare two observations at the same field, including its sign, even across logins. */
    public static void observeParticle(ServerPlayer player, ParticleSpecies species, int halfTesla) {
        if (player.isSpectator()) return;
        var previous = player.getData(DISCOVERY);
        String id = species.id();
        boolean compare = halfTesla != 0 && !previous.completed(POSITRON)
                && (species == ParticleSpecies.ELECTRON || species == ParticleSpecies.POSITRON);
        String bend = id + "@" + halfTesla;
        if (previous.discoveredParticles().contains(id) && (!compare || previous.deflections().contains(bend))) return;
        var particles = new HashSet<>(previous.discoveredParticles());
        var bends = new HashSet<>(previous.deflections());
        particles.add(id);
        if (compare) bends.add(bend);
        var observed = previous.withObservations(particles, bends);
        player.setData(DISCOVERY, observed);
        int index = TRACKS.criteria.indexOf(id);
        if (index >= 0) award(player, TRACKS, index);
        if (compare && bends.contains("electron@" + halfTesla) && bends.contains("positron@" + halfTesla)) {
            award(player, POSITRON, 0);
        }
        // A newly granted criterion already synchronized the updated attachment.
        if (player.getData(DISCOVERY) == observed) sync(player, false);
    }

    private static void update(ServerPlayer player, ResourceLocation id, boolean grant) {
        var holder = player.server.getAdvancements().get(id);
        if (holder == null) return;
        for (var key : holder.value().criteria().keySet()) {
            if (grant) player.getAdvancements().award(holder, key);
            else player.getAdvancements().revoke(holder, key);
        }
    }

    public static void identified(ServerPlayer player, NuclideSampleComponent sample) {
        if (!sample.identified()) return;
        var discovery = player.server.getAdvancements().get(NucleoLab.id("discovery/" + sample.primaryNuclideId()));
        if (discovery == null) return;
        player.getAdvancements().award(discovery, "identified");
        award(player, CHART, 0);
        observeSample(player, sample);
    }

    public static void observeSample(ServerPlayer player, NuclideSampleComponent sample) {
        if (sample != null && sample.identified() && sample.remainingFraction() <= 0.99
                && sample.leadingDaughter().isPresent()) award(player, HALF_LIFE, 0);
    }

    /** Reuse the loaded source list. Check the actual detector ray, not a nearby block search. */
    public static void measure(ServerPlayer player, Vec3d detector, List<PointRadiationSource> sources, DoseBreakdown rate) {
        if (!player.isHolding(RadiationContent.GEIGER.get()) || player.isSpectator()) return;
        if (rate.band() == DoseBand.BACKGROUND && sources.isEmpty()) award(player, BACKGROUND, 0);
        if (player.getData(DISCOVERY).completed(SHIELDING)) return;
        var level = player.serverLevel();
        for (var source : sources) {
            var from = source.position();
            if (from.distanceSquared(detector) > 25) continue;
            var pos = BlockPos.containing(from.x(), from.y(), from.z());
            if (!level.isLoaded(pos)) continue;
            var state = level.getBlockState(pos);
            int index = state.is(RadiationContent.ALPHA.get()) ? 0 : state.is(RadiationContent.BETA.get()) ? 1
                    : state.is(RadiationContent.GAMMA.get()) ? 2 : -1;
            if (index < 0) continue;
            var wanted = switch (index) {
                case 0 -> ShieldingProfile.WOOD;
                case 1 -> ShieldingProfile.GLASS;
                default -> ShieldingProfile.LEAD;
            };
            boolean[] found = {false};
            DoseCalculator.from(source, detector, (x, y, z) -> {
                var material = RadiationField.material(level, x, y, z);
                if (material.equals(wanted)) found[0] = true;
                return material;
            });
            if (found[0]) award(player, SHIELDING, index);
        }
    }

    public static void observeReactor(ServerPlayer player, PoolReactorControllerBlockEntity core) {
        if (player.serverLevel() != core.getLevel() || !core.assembled()
                || !core.getBlockPos().closerToCenterThan(player.position(), 12)) return;
        if (core.criticalTicks() >= 100) award(player, CRITICALITY, 0);
        if (core.fePerTick() > 0) award(player, POWER, 0);
    }

    public static void observePlant(ServerPlayer player, PlantReactorControllerBlockEntity core) {
        if (player.isSpectator() || player.serverLevel() != core.getLevel()
                || !core.getBlockPos().closerToCenterThan(player.position(), 24)) return;
        var classified = core.classified();
        if (classified == null) return;
        var state = core.reactorState();
        var island = core.powerIslandState();
        var arch = classified.archetype();
        boolean rbmkTripped = arch == ReactorArchetype.GRAPHITE_WATER_RBMK
                && state.scramLatched() && state.voidFraction() > 0.08;
        boolean activeOrDrained = state.thermalPowerMW() > 10.0 || state.saltDrained() || rbmkTripped;
        if (!classified.operable() || !activeOrDrained) return;

        var old = player.getData(DISCOVERY);
        boolean addedArch = false;
        if (arch != ReactorArchetype.CUSTOM_EXPERIMENTAL && !old.reactorArchetypes().contains(arch.id)) {
            var next = new HashSet<>(old.reactorArchetypes());
            next.add(arch.id);
            old = old.withReactorArchetypes(next);
            player.setData(DISCOVERY, old);
            addedArch = true;
        }
        if (arch == ReactorArchetype.PWR && state.thermalPowerMW() > 20.0
                && state.pressureMPa() > 12.0 && state.voidFraction() == 0.0
                && island.electricalFePerTick() > 100.0) {
            award(player, PWR_LOOP, 0);
        }
        if (arch == ReactorArchetype.BWR && state.voidFraction() > 0.02
                && island.bwrTurbineN16Gamma() > 5.0 && island.electricalFePerTick() > 100.0) {
            award(player, BWR_DIRECT, 0);
        }
        if ((arch == ReactorArchetype.MSR_THERMAL || arch == ReactorArchetype.MSR_FAST)
                && state.saltDrained() && state.keff() == 0.0) {
            award(player, MSR_DRAIN, 0);
        }
        if (arch == ReactorArchetype.SFR && state.thermalPowerMW() > 20.0
                && state.breedingRatio() > 1.0 && state.breedingProgress() > 0.01) {
            award(player, SFR_BREED, 0);
        }
        if (arch == ReactorArchetype.PHWR_CANDU && state.onlineRefuelCount() >= 1 && state.thermalPowerMW() > 20.0) {
            award(player, PHWR_NATURAL_U, 0);
        }
        if (arch == ReactorArchetype.HTGR_VHTR && state.coolantOutletK() > 950.0 && state.processHeatMW() > 10.0) {
            award(player, VHTR_HYDROGEN, 0);
        }
        if (rbmkTripped) {
            award(player, RBMK_VOID_SAFETY, 0);
        }
        if (arch == ReactorArchetype.LFR && state.thermalPowerMW() > 20.0 && state.breedingRatio() > 1.0) {
            award(player, GEN_IV_MASTERY, 0);
        }
        if (arch == ReactorArchetype.GFR && state.thermalPowerMW() > 20.0 && state.coolantOutletK() > 900.0) {
            award(player, GEN_IV_MASTERY, 1);
        }
        if (arch == ReactorArchetype.SCWR && state.thermalPowerMW() > 20.0
                && state.pressureMPa() > 22.1 && state.voidFraction() == 0.0) {
            award(player, GEN_IV_MASTERY, 2);
        }
        if (arch == ReactorArchetype.MAGNOX_AGR && state.onlineRefuelCount() >= 1 && state.thermalPowerMW() > 20.0) {
            award(player, MAGNOX_AGR_CO2, 0);
        }
        if (arch == ReactorArchetype.SMR_INTEGRAL && state.thermalPowerMW() > 20.0
                && state.pressureMPa() > 12.0 && state.voidFraction() == 0.0) {
            award(player, SMR_AND_PRODUCTION, 0);
        }
        if (classified.purpose() == com.nucleolab.physics.plant.ReactorPurpose.PRODUCTION_BREEDER
                && state.thermalPowerMW() > 20.0 && state.breedingRatio() > 1.1) {
            award(player, SMR_AND_PRODUCTION, 1);
        }
        if (addedArch && player.getData(DISCOVERY) == old) sync(player, false);
    }

    public static void observeTurbine(ServerPlayer player, GiantTurbineControllerBlockEntity turbine) {
        if (player.isSpectator() || player.serverLevel() != turbine.getLevel()
                || !turbine.layout().valid()
                || !turbine.getBlockPos().closerToCenterThan(player.position(), 24)) return;
        var island = turbine.islandState();
        if (turbine.directCycleBwr() && island.bwrTurbineN16Gamma() > 5.0 && island.electricalFePerTick() > 100.0) {
            var old = player.getData(DISCOVERY);
            boolean addedArch = false;
            if (!old.reactorArchetypes().contains(ReactorArchetype.BWR.id)) {
                var next = new HashSet<>(old.reactorArchetypes());
                next.add(ReactorArchetype.BWR.id);
                old = old.withReactorArchetypes(next);
                player.setData(DISCOVERY, old);
                addedArch = true;
            }
            award(player, BWR_DIRECT, 0);
            if (addedArch && player.getData(DISCOVERY) == old) sync(player, false);
        }
    }

    /** Records Fusion Atlas discovery and Stage 5 experimental fusion milestones when inspecting a live 1:1 MCF facility. */
    public static void observeFusionFacility(ServerPlayer player, FusionFacilityControllerBlockEntity facility) {
        if (player.isSpectator() || player.serverLevel() != facility.getLevel()
                || !facility.getBlockPos().closerToCenterThan(player.position(), 24)) return;
        var spec = facility.spec();
        var state = facility.state();
        if (!spec.ready() || state.plasmaGlow() <= 0.15) return;

        var arch = spec.archetype();
        var old = player.getData(DISCOVERY);
        boolean addedArch = false;
        if (!old.fusionArchetypes().contains(arch.id)) {
            var next = new HashSet<>(old.fusionArchetypes());
            next.add(arch.id);
            old = old.withFusionArchetypes(next);
            player.setData(DISCOVERY, old);
            addedArch = true;
        }
        if (arch == FusionArchetype.TOKAMAK_SUPERCONDUCTING && (state.hMode() || state.qPlasma() >= 5.0)) {
            award(player, GRAND_TOKAMAK, 0);
        }
        if ((arch == FusionArchetype.TOKAMAK_HTS_COMPACT && state.qPlasma() >= 1.5)
                || (arch == FusionArchetype.TOKAMAK_COPPER && state.plasmaGlow() > 0.2)) {
            award(player, GRAND_TOKAMAK, 1);
        }
        if (arch == FusionArchetype.STELLARATOR && state.plasmaCurrentMA() == 0.0 && !state.disruptionLatched()) {
            award(player, STELLARATOR_AND_ST, 0);
        }
        if (arch == FusionArchetype.SPHERICAL_TOKAMAK && state.betaPercent() > 12.0 && !state.disruptionLatched()) {
            award(player, STELLARATOR_AND_ST, 1);
        }
        if (arch == FusionArchetype.REVERSED_FIELD_PINCH && state.fieldReversalF() < 0.0) {
            award(player, RFP_AND_MIRROR, 0);
        }
        if (arch == FusionArchetype.MAGNETIC_MIRROR && state.lossConeFraction() > 0.0 && state.plasmaCurrentMA() == 0.0) {
            award(player, RFP_AND_MIRROR, 1);
        }
        if (addedArch && player.getData(DISCOVERY) == old) sync(player, false);
    }

    public static void observeLaserIcf(ServerPlayer player, LaserIcfControllerBlockEntity icf) {
        if (player.isSpectator() || player.serverLevel() != icf.getLevel()
                || !icf.getBlockPos().closerToCenterThan(player.position(), 24)) return;
        if (!icf.scanResult().valid() || icf.shotCount() <= 0) return;
        recordFusionAtlas(player, FusionArchetype.LASER_ICF);
        if (icf.lastShot().targetIgnitionAchieved()) award(player, LASER_ICF_IGNITION, 0);
    }

    public static void observeZPinch(ServerPlayer player, ZPinchControllerBlockEntity zpinch) {
        if (player.isSpectator() || player.serverLevel() != zpinch.getLevel()
                || !zpinch.getBlockPos().closerToCenterThan(player.position(), 24)) return;
        if (!zpinch.scanResult().valid() || zpinch.lastShot().pinchPressureMBar() <= 0.0) return;
        recordFusionAtlas(player, FusionArchetype.Z_PINCH);
        if (zpinch.lastShot().pinchPressureMBar() >= 50.0) award(player, Z_PINCH_PRESSURE, 0);
    }

    public static void observeCraftPlatform(ServerPlayer player, CraftPlatformControllerBlockEntity craft) {
        if (player.isSpectator() || player.serverLevel() != craft.getLevel()
                || !craft.getBlockPos().closerToCenterThan(player.position(), 24)) return;
        if (!craft.scanResult().allBaysPresent()) return;
        recordFusionAtlas(player, FusionArchetype.CRAFT_ENGINEERING);
        if (craft.result().allQualified()) award(player, CRAFT_QUALIFICATION, 0);
    }

    private static void recordFusionAtlas(ServerPlayer player, FusionArchetype arch) {
        var old = player.getData(DISCOVERY);
        if (old.fusionArchetypes().contains(arch.id)) return;
        var next = new HashSet<>(old.fusionArchetypes());
        next.add(arch.id);
        player.setData(DISCOVERY, old.withFusionArchetypes(next));
        sync(player, false);
    }

    public static void recordDetectorAtlas(ServerPlayer player, DetectorArchetype arch) {
        if (player == null || player.isSpectator() || arch == null) return;
        var old = player.getData(DISCOVERY);
        if (!old.detectorArchetypes().contains(arch.id)) {
            var next = new HashSet<>(old.detectorArchetypes());
            next.add(arch.id);
            old = old.withDetectorArchetypes(next);
            player.setData(DISCOVERY, old);
            sync(player, false);
        }
        checkThreeGenDetectorMastery(player);
        checkFullSemiconductorMastery(player);
        checkAllFourDetectorFamilies(player);
    }

    private static void checkAllFourDetectorFamilies(ServerPlayer player) {
        var found = player.getData(DISCOVERY).detectorArchetypes();
        boolean hasGas = DetectorArchetype.CATALOG.stream()
                .anyMatch(a -> a.family == DetectorFamily.GAS_FILLED && found.contains(a.id));
        boolean hasScint = DetectorArchetype.SCINTILLATORS.stream().anyMatch(a -> found.contains(a.id));
        boolean hasSemi = DetectorArchetype.SEMICONDUCTORS.stream().anyMatch(a -> found.contains(a.id));
        boolean hasNeutron = DetectorArchetype.NEUTRON_DETECTORS.stream().anyMatch(a -> found.contains(a.id));
        boolean hasDosimetry = DetectorArchetype.CATALOG.stream()
                .anyMatch(a -> a.family == DetectorFamily.DOSIMETRY && found.contains(a.id));
        if (hasGas && hasScint && hasSemi && hasNeutron) {
            award(player, IC_FACILITY_MASTERY, 2);
            if (hasDosimetry) award(player, MWPC_GEM_MASTERY, 1);
        }
    }

    public static void observeZoneRefining(ServerPlayer player, boolean succeeded) {
        if (player == null || player.isSpectator() || !succeeded) return;
        award(player, UPSTREAM_REFINING_QA, 0);
    }

    public static void observeOptoFab(ServerPlayer player, boolean succeeded) {
        if (player == null || player.isSpectator() || !succeeded) return;
        award(player, UPSTREAM_REFINING_QA, 1);
    }

    public static void observeMetrologyQa(ServerPlayer player, boolean passed) {
        if (player == null || player.isSpectator() || !passed) return;
        award(player, UPSTREAM_REFINING_QA, 2);
    }

    public static void observeModernSpec(ServerPlayer player, DetectorArchetype arch, boolean passed) {
        if (player == null || player.isSpectator() || arch == null || !passed) return;
        recordDetectorAtlas(player, arch);
        if (arch == DetectorArchetype.CZT_SEMICONDUCTOR) award(player, MODERN_SPECS_CZT_SDD, 0);
        if (arch == DetectorArchetype.LABR3_CE) award(player, MODERN_SPECS_CZT_SDD, 1);
        if (arch == DetectorArchetype.SDD_XRF) award(player, MODERN_SPECS_CZT_SDD, 2);
    }

    public static void observeDosimetry(ServerPlayer player, boolean readoutValid, boolean cleanAnneal) {
        if (player == null || player.isSpectator()) return;
        if (readoutValid) {
            recordDetectorAtlas(player, DetectorArchetype.TLD_OSL_DOSIMETER);
            award(player, TLD_OSL_DOSIMETRY, 0);
        }
        if (cleanAnneal) {
            recordDetectorAtlas(player, DetectorArchetype.TLD_OSL_DOSIMETER);
            award(player, TLD_OSL_DOSIMETRY, 1);
        }
    }

    public static void observeBeamProfiler(ServerPlayer player, boolean locked) {
        if (player == null || player.isSpectator() || !locked) return;
        recordDetectorAtlas(player, DetectorArchetype.MWPC_GEM_TRACKER);
        award(player, MWPC_GEM_MASTERY, 0);
    }

    public static void observeDosimetryStandard(ServerPlayer player,
                                                com.nucleolab.physics.metrology.DosimetryStandardsSimulator.PrimaryDosimetryMode mode,
                                                boolean qualified) {
        if (player == null || player.isSpectator() || !qualified) return;
        if (mode == com.nucleolab.physics.metrology.DosimetryStandardsSimulator.PrimaryDosimetryMode.WATER_CALORIMETER) {
            award(player, DOSIMETRY_PRIMARY_STANDARDS, 1);
        } else {
            award(player, DOSIMETRY_PRIMARY_STANDARDS, 0);
        }
    }

    public static void observeIsoPhantomCalibration(ServerPlayer player, boolean qualified) {
        if (player == null || player.isSpectator() || !qualified) return;
        award(player, ISO_PHANTOM_CALIBRATION, 0);
    }

    public static void observeAbsoluteActivity(ServerPlayer player, boolean tdcr, boolean qualified) {
        if (player == null || player.isSpectator() || !qualified) return;
        award(player, ACTIVITY_ABSOLUTE_METROLOGY, tdcr ? 1 : 0);
    }

    public static void observeClinicalAndTcs(ServerPlayer player, boolean hpgeTcs, boolean qualified) {
        if (player == null || player.isSpectator() || !qualified) return;
        award(player, CLINICAL_WELL_AND_TCS, hpgeTcs ? 1 : 0);
    }

    public static void observeNeutronMetrology(ServerPlayer player, boolean mnBath, boolean shadowCone, boolean cadmiumRatio) {
        if (player == null || player.isSpectator()) return;
        if (mnBath) award(player, NEUTRON_METROLOGY_STANDARDS, 0);
        if (shadowCone) award(player, NEUTRON_METROLOGY_STANDARDS, 1);
        if (cadmiumRatio) award(player, NEUTRON_METROLOGY_STANDARDS, 2);
    }

    public static void observeTandemLinac(ServerPlayer player, boolean linac) {
        if (player == null || player.isSpectator()) return;
        award(player, TANDEM_AND_SRF_LINAC, linac ? 1 : 0);
    }

    public static void observeRingAccelerator(ServerPlayer player, int mode) {
        if (player == null || player.isSpectator()) return;
        if (mode == 0) award(player, ISOCHRONOUS_CYCLOTRON, 0);
        else if (mode == 1) award(player, SYNCHROTRON_FODO_RING, 0);
        else if (mode == 2) award(player, SYNCHROTRON_FODO_RING, 1);
    }

    public static void observeIsotopeIrradiation(ServerPlayer player, boolean reactorRoute) {
        if (player == null || player.isSpectator()) return;
        award(player, DUAL_ROUTE_ISOTOPES, reactorRoute ? 0 : 1);
    }

    public static void observeHotCellRelease(ServerPlayer player, String nuclideId) {
        if (player == null || player.isSpectator()) return;
        award(player, HOT_CELL_RADIOPHARMA, 0);
    }

    public static void observeRadiotherapy(ServerPlayer player, boolean bnct) {
        if (player == null || player.isSpectator()) return;
        if (bnct) award(player, BNCT_CELLULAR_THERAPY, 0);
        else award(player, PROTON_BRAGG_GANTRY, 0);
    }

    public static void observeMegascience(ServerPlayer player, int index) {
        if (player == null || player.isSpectator()) return;
        switch (index) {
            case 0 -> award(player, CSNS_SPALLATION_TOF, 0);
            case 1 -> award(player, SSRF_UNDULATOR_BRAGG, 0);
            case 2 -> award(player, ONION_COLLIDER_LAYERS, 0);
            case 3 -> award(player, JUNO_REACTOR_NEUTRINOS, 0);
            case 4 -> award(player, PANDAX_XENON_DARK_MATTER, 0);
            case 5 -> award(player, LHAASO_PEV_COSMIC, 0);
            case 6 -> award(player, HIAF_RIB_SUPERHEAVY, 0);
        }
    }

    public static void observeUltimate(ServerPlayer player, int index) {
        if (player == null || player.isSpectator()) return;
        switch (index) {
            case 0 -> award(player, CLOSED_FUEL_PUREX_REPO, 0);
            case 1 -> award(player, CLOSED_FUEL_PUREX_REPO, 1);
            case 2 -> award(player, CLOSED_FUEL_PUREX_REPO, 2);
            case 3 -> award(player, CONTAINMENT_AND_CORE_FQ, 0);
            case 4 -> award(player, CONTAINMENT_AND_CORE_FQ, 1);
            case 5 -> award(player, MATERIALS_DPA_PIE, 0);
            case 6 -> award(player, IAEA_NUCLEAR_FORENSICS, 0);
            case 7 -> award(player, RADIOMETRIC_DATING_CLOCKS, 0);
            case 8 -> award(player, NUCLEAR_ASTROPHYSICS_NI56, 0);
            case 9 -> award(player, AEROSPACE_SEE_AND_NDT, 0);
            case 10 -> award(player, AEROSPACE_SEE_AND_NDT, 1);
        }
    }

    public static void observeFrontier(ServerPlayer player, int index) {
        if (player == null || player.isSpectator()) return;
        switch (index) {
            case 0 -> award(player, NERVA_NUCLEAR_ROCKET, 0);
            case 1 -> award(player, KILOPOWER_SPACE_REACTOR, 0);
            case 2 -> award(player, ADS_SUBCRITICAL_TRANSMUTATION, 0);
        }
    }

    public static void observeMonumental1to1(ServerPlayer player) {
        if (player == null || player.isSpectator()) return;
        awardAchievement(player, NuclearAchievement.MONUMENTAL_ONE_TO_ONE);
        award(player, MONUMENTAL_AND_QUIZ_MASTERY, 0);
    }

    private static void awardQuizMilestones(ServerPlayer player) {
        int count = player.getData(GuideContent.QUIZ).solved().size();
        if (count >= 90) awardAchievement(player, NuclearAchievement.QUIZ_90_SCHOLAR);
        if (count >= 100) awardAchievement(player, NuclearAchievement.QUIZ_100_CENTURION);
    }

    public static void recordInspection(ServerPlayer player,
                                        com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind kind) {
        if (player.isSpectator()) return;
        var inspected = new HashSet<>(player.getData(GuideContent.INSPECTED));
        if (!inspected.add(kind.id)) return;
        player.setData(GuideContent.INSPECTED, Set.copyOf(inspected));
        switch (inspected.size()) {
            case 21 -> awardAchievement(player, NuclearAchievement.MONUMENTAL_21_ARCHITECT);
            case 24 -> awardAchievement(player, NuclearAchievement.MONUMENTAL_24_ARCHITECT);
            case 27 -> awardAchievement(player, NuclearAchievement.MONUMENTAL_27_ARCHITECT);
            case 30 -> awardAchievement(player, NuclearAchievement.MONUMENTAL_30_ARCHITECT);
            case 33 -> awardAchievement(player, NuclearAchievement.MONUMENTAL_33_ARCHITECT);
            case 36 -> awardAchievement(player, NuclearAchievement.MONUMENTAL_36_ARCHITECT);
            case 39 -> awardAchievement(player, NuclearAchievement.MONUMENTAL_39_ARCHITECT);
            case 42 -> awardAchievement(player, NuclearAchievement.MONUMENTAL_42_ARCHITECT);
            default -> {}
        }
    }

    public static void observeQuizExam(ServerPlayer player) {
        if (player == null || player.isSpectator()) return;
        if (player.getData(GuideContent.QUIZ).solved().size() < 3) return;
        awardQuizMilestones(player);
        awardAchievement(player, NuclearAchievement.PHYSICS_QUIZ_CHAMPION);
        award(player, MONUMENTAL_AND_QUIZ_MASTERY, 1);
    }

    public static void observeNeutronMeasurement(ServerPlayer player, DetectorArchetype arch, boolean valid) {
        if (player == null || player.isSpectator() || arch == null || !valid) return;
        recordDetectorAtlas(player, arch);
        if (arch == DetectorArchetype.HE3_PROPORTIONAL) award(player, NEUTRON_BONNER_PSD, 0);
        if (arch == DetectorArchetype.FISSION_CHAMBER || arch == DetectorArchetype.CLYC_PSD) {
            award(player, NEUTRON_BONNER_PSD, 1);
        }
    }

    public static void observeHpgeAu198(ServerPlayer player) {
        if (player == null || player.isSpectator()) return;
        recordDetectorAtlas(player, DetectorArchetype.ACTIVATION_FOIL);
        award(player, NEUTRON_BONNER_PSD, 2);
    }

    public static void observeNimCrate(ServerPlayer player, com.nucleolab.physics.ic.NimElectronicsSimulator.NimMode mode,
                                       boolean optimal) {
        if (player == null || player.isSpectator() || !optimal) return;
        switch (mode) {
            case SHAPING_SINGLE -> award(player, NIM_SHAPING_PET_VETO, 0);
            case PET_COINCIDENCE -> award(player, NIM_SHAPING_PET_VETO, 1);
            case COSMIC_VETO -> award(player, NIM_SHAPING_PET_VETO, 2);
        }
    }

    public static void observeRpsVoting(ServerPlayer player, boolean singleAlarmNoScram, boolean scram2of3Bound) {
        if (player == null || player.isSpectator()) return;
        if (singleAlarmNoScram) award(player, RPS_PID_CONTROL, 0);
        if (scram2of3Bound) award(player, RPS_PID_CONTROL, 1);
    }

    public static void observeAutoCrdm(ServerPlayer player, boolean activeBoundWithProbe) {
        if (player == null || player.isSpectator() || !activeBoundWithProbe) return;
        award(player, RPS_PID_CONTROL, 2);
    }

    public static void observeArmMonitor(ServerPlayer player, boolean alarmActiveWithProbe) {
        if (player == null || player.isSpectator() || !alarmActiveWithProbe) return;
        award(player, IC_FACILITY_MASTERY, 0);
    }

    public static void observeControlRoomScada(ServerPlayer player, boolean integratedBound) {
        if (player == null || player.isSpectator() || !integratedBound) return;
        award(player, IC_FACILITY_MASTERY, 1);
    }

    private static void checkFullSemiconductorMastery(ServerPlayer player) {
        var found = player.getData(DISCOVERY).detectorArchetypes();
        if (found.contains(DetectorArchetype.SBD_SILICON.id)
                && found.contains(DetectorArchetype.SI_PIN.id)
                && found.contains(DetectorArchetype.CVD_DIAMOND.id)
                && found.contains(DetectorArchetype.HPGE_SEMICONDUCTOR.id)) {
            award(player, SEMICONDUCTOR_MASTERY, 0);
        }
    }

    public static void observeSemiconductorCalibration(ServerPlayer player, DetectorArchetype arch, boolean calibrated) {
        if (player == null || player.isSpectator() || arch == null) return;
        recordDetectorAtlas(player, arch);
        if (!calibrated) return;
        if (arch == DetectorArchetype.SBD_SILICON) award(player, SEMICONDUCTOR_TRIAD, 0);
        if (arch == DetectorArchetype.SI_PIN) award(player, SEMICONDUCTOR_TRIAD, 1);
        if (arch == DetectorArchetype.CVD_DIAMOND) award(player, SEMICONDUCTOR_TRIAD, 2);
    }

    private static void checkThreeGenDetectorMastery(ServerPlayer player) {
        var found = player.getData(DISCOVERY).detectorArchetypes();
        boolean hasGas = DetectorArchetype.CATALOG.stream()
                .anyMatch(a -> a.family == DetectorFamily.GAS_FILLED && found.contains(a.id));
        boolean hasScint = DetectorArchetype.SCINTILLATORS.stream().anyMatch(a -> found.contains(a.id));
        boolean hasHpge = found.contains(DetectorArchetype.HPGE_SEMICONDUCTOR.id);
        if (hasGas && hasScint && hasHpge) {
            award(player, THREE_GEN_MASTERY, 0);
        }
    }

    public static void observeGasCalibration(ServerPlayer player, DetectorArchetype arch, boolean calibrated) {
        if (player == null || player.isSpectator() || arch == null) return;
        recordDetectorAtlas(player, arch);
        if (!calibrated) return;
        if (arch == DetectorArchetype.IONIZATION_CHAMBER) award(player, GAS_DETECTORS_PLATEAU, 0);
        if (arch == DetectorArchetype.PROPORTIONAL_COUNTER) award(player, GAS_DETECTORS_PLATEAU, 1);
        if (arch == DetectorArchetype.GEIGER_MULLER) award(player, GAS_DETECTORS_PLATEAU, 2);
    }

    public static void observeHpgeMeasurement(ServerPlayer player, boolean coldAndBiased, boolean doubletSplit) {
        if (player == null || player.isSpectator()) return;
        if (!coldAndBiased) return;
        recordDetectorAtlas(player, DetectorArchetype.HPGE_SEMICONDUCTOR);
        award(player, HPGE_CRYO_DOUBLET, 0);
        if (doubletSplit) award(player, HPGE_CRYO_DOUBLET, 1);
    }

    public static void observeDetectorGrowth(ServerPlayer player, DetectorArchetype arch) {
        if (player == null || player.isSpectator() || arch == null) return;
        recordDetectorAtlas(player, arch);
        if (arch.isInorganicCrystal()) award(player, CRYSTAL_AND_OPTICS, 0);
        if (arch == DetectorArchetype.PLASTIC_SCINTILLATOR) award(player, PLASTIC_AND_LSC, 0);
        if (arch == DetectorArchetype.LYSO_CE || arch == DetectorArchetype.BGO) award(player, HIGH_Z_LYSO_BGO, 0);
    }

    public static void observeDetectorAssembly(ServerPlayer player, DetectorArchetype arch) {
        if (player == null || player.isSpectator() || arch == null) return;
        recordDetectorAtlas(player, arch);
        award(player, CRYSTAL_AND_OPTICS, 1);
        if (arch == DetectorArchetype.PLASTIC_SCINTILLATOR) award(player, PLASTIC_AND_LSC, 0);
        if (arch == DetectorArchetype.LYSO_CE || arch == DetectorArchetype.BGO) award(player, HIGH_Z_LYSO_BGO, 0);
    }

    public static void observeMcaMeasurement(ServerPlayer player, DetectorArchetype arch,
                                             boolean calibrated, boolean identified, boolean lscMode) {
        if (player == null || player.isSpectator() || arch == null) return;
        recordDetectorAtlas(player, arch);
        if (arch == DetectorArchetype.PLASTIC_SCINTILLATOR) award(player, PLASTIC_AND_LSC, 0);
        if (lscMode && identified) award(player, PLASTIC_AND_LSC, 1);
        if (calibrated && arch.gammaPhotopeakCapable) award(player, MCA_CALIBRATION_ID, 0);
        if (calibrated && identified && arch.gammaPhotopeakCapable) award(player, MCA_CALIBRATION_ID, 1);
        if (arch == DetectorArchetype.LYSO_CE || arch == DetectorArchetype.BGO) award(player, HIGH_Z_LYSO_BGO, 0);
    }

    /** 11.0.0 helper to unlock a core nuclide discovery advancement cleanly from any lab instrument. */
    public static void discoverNuclide(ServerPlayer player, String nuclideId) {
        if (player == null || player.isSpectator() || nuclideId == null) return;
        var discovery = player.server.getAdvancements().get(NucleoLab.id("discovery/" + nuclideId));
        if (discovery != null) player.getAdvancements().award(discovery, "identified");
    }

    /** 11.0.0 Stage 13: PET/CT & SPECT Imaging (0/1), Neutron Cross-Section Doppler/Xe (2/3), Emergency Drills SRO (4/5). */
    public static void observeMedicineLab(ServerPlayer player, int step) {
        if (player == null || player.isSpectator()) return;
        switch (step) {
            case 0 -> { award(player, PET_CT_AND_SPECT, 0); awardAchievement(player, NuclearAchievement.PET_CT_TOF_RADIOLOGIST); }
            case 1 -> { award(player, PET_CT_AND_SPECT, 1); awardAchievement(player, NuclearAchievement.SPECT_VS_PET_SENSITIVITY); }
            case 2 -> { award(player, NEUTRON_CROSS_SECTION_DOPPLER, 0); awardAchievement(player, NuclearAchievement.DOPPLER_NEGATIVE_FEEDBACK); }
            case 3 -> { award(player, NEUTRON_CROSS_SECTION_DOPPLER, 1); awardAchievement(player, NuclearAchievement.XENON_POISON_SPECTRUM); }
            case 4 -> {
                award(player, CONTROL_ROOM_EMERGENCY_DRILLS, 0);
                awardAchievement(player, NuclearAchievement.SENIOR_REACTOR_OPERATOR);
            }
            case 5 -> awardAchievement(player, NuclearAchievement.ZERO_ERROR_EOP_COMMANDER);
            default -> {}
        }
        var done = player.getData(DISCOVERY).completedExperiments();
        if (done.contains(PET_CT_AND_SPECT.id) && done.contains(NEUTRON_CROSS_SECTION_DOPPLER.id)
                && done.contains(CONTROL_ROOM_EMERGENCY_DRILLS.id)) {
            award(player, CLINICAL_AND_SRO_MASTERY, 0);
        }
    }

    /** 12.0.0 Stage 14: Bubble Chamber (0/1), Super-K/SNO Neutrino Rings (2/3), Pound-Rebka Mössbauer Gravity Tower (4). */
    public static void observeNobelHall(ServerPlayer player, int step) {
        if (player == null || player.isSpectator()) return;
        switch (step) {
            case 0 -> { award(player, BUBBLE_CHAMBER_TRACKS, 0); awardAchievement(player, NuclearAchievement.BUBBLE_PAIR_SPIRALS); }
            case 1 -> { award(player, BUBBLE_CHAMBER_TRACKS, 1); awardAchievement(player, NuclearAchievement.GARGAMELLE_NEUTRAL_CURRENT); }
            case 2 -> { award(player, SUPER_K_AND_SNO, 0); awardAchievement(player, NuclearAchievement.SUPER_K_CHERENKOV_RING); }
            case 3 -> { award(player, SUPER_K_AND_SNO, 1); awardAchievement(player, NuclearAchievement.SNO_SOLAR_NEUTRINO_SOLVED); }
            case 4 -> {
                award(player, POUND_REBKA_MOSSBAUER, 0);
                awardAchievement(player, NuclearAchievement.MOSSBAUER_RECOILLESS_FE57);
                awardAchievement(player, NuclearAchievement.POUND_REBKA_GRAVITY_SHIFT);
            }
            default -> {}
        }
        var done = player.getData(DISCOVERY).completedExperiments();
        if (done.contains(BUBBLE_CHAMBER_TRACKS.id) && done.contains(SUPER_K_AND_SNO.id)
                && done.contains(POUND_REBKA_MOSSBAUER.id)) {
            award(player, NOBEL_HALL_MASTERY, 0);
        }
    }

    /** 13.0.0 Stage 15: SEMF Binding Curve (0/1), 7 T Penning Trap (2/3), 1957 Wu Parity Violation Cryostat (4/5). */
    public static void observeQuantumLab(ServerPlayer player, int step) {
        if (player == null || player.isSpectator()) return;
        switch (step) {
            case 0 -> { award(player, SEMF_BINDING_CURVE, 0); awardAchievement(player, NuclearAchievement.SEMF_BINDING_CURVE_MASTER); }
            case 1 -> { award(player, SEMF_BINDING_CURVE, 1); awardAchievement(player, NuclearAchievement.IRON_PEAK_SUPERNOVA_WALL); }
            case 2 -> { award(player, PENNING_TRAP_WEIGHING, 0); awardAchievement(player, NuclearAchievement.PENNING_TRAP_PPB); }
            case 3 -> { award(player, PENNING_TRAP_WEIGHING, 1); awardAchievement(player, NuclearAchievement.PENNING_TRAP_PPB); }
            case 4 -> { award(player, WU_PARITY_VIOLATION, 0); awardAchievement(player, NuclearAchievement.WU_CRYO_10MK_SPIN); }
            case 5 -> { award(player, WU_PARITY_VIOLATION, 1); awardAchievement(player, NuclearAchievement.WU_PARITY_BROKEN_1957); }
            default -> {}
        }
        var done = player.getData(DISCOVERY).completedExperiments();
        if (done.contains(SEMF_BINDING_CURVE.id) && done.contains(PENNING_TRAP_WEIGHING.id)
                && done.contains(WU_PARITY_VIOLATION.id)) {
            award(player, QUANTUM_NUCLEAR_MASTERY, 0);
        }
    }

    /** 14.0.0 Stage 16: Gamma Sterilization (0/1), Radon Home Mitigation (2/3), Voyager MMRTG & Stirling Bay (4/5). */
    public static void observeAppliedPark(ServerPlayer player, int step) {
        if (player == null || player.isSpectator()) return;
        switch (step) {
            case 0 -> { award(player, GAMMA_STERILIZATION_PLANT, 0); awardAchievement(player, NuclearAchievement.FOOD_ZERO_INDUCED_BQ); }
            case 1 -> { award(player, GAMMA_STERILIZATION_PLANT, 1); awardAchievement(player, NuclearAchievement.STERILE_25KGY_MEDICAL); }
            case 2 -> { award(player, RADON_HOME_MITIGATION, 0); awardAchievement(player, NuclearAchievement.RADON_BASEMENT_DETECTIVE); }
            case 3 -> { award(player, RADON_HOME_MITIGATION, 1); awardAchievement(player, NuclearAchievement.SUBSLAB_RADON_GUARDIAN); }
            case 4 -> { award(player, DEEP_SPACE_MMRTG_BAY, 0); awardAchievement(player, NuclearAchievement.VOYAGER_45YR_MMRTG); }
            case 5 -> { award(player, DEEP_SPACE_MMRTG_BAY, 1); awardAchievement(player, NuclearAchievement.STIRLING_26PCT_RTG); }
            default -> {}
        }
        var done = player.getData(DISCOVERY).completedExperiments();
        if (done.contains(GAMMA_STERILIZATION_PLANT.id) && done.contains(RADON_HOME_MITIGATION.id)
                && done.contains(DEEP_SPACE_MMRTG_BAY.id)) {
            award(player, APPLIED_NUCLEAR_MASTERY, 0);
        }
    }

    /** 15.0.0 Stage 17 Centennial Capstone: Muography (0/1), Tritium 24 K Column (2/3), Field Tools & 1:1 Audit (4/5). */
    public static void observeCentennial(ServerPlayer player, int step) {
        if (player == null || player.isSpectator()) return;
        switch (step) {
            case 0 -> { award(player, COSMIC_MUOGRAPHY, 0); awardAchievement(player, NuclearAchievement.SCANPYRAMIDS_BIG_VOID); }
            case 1 -> { award(player, COSMIC_MUOGRAPHY, 1); awardAchievement(player, NuclearAchievement.VOLCANO_CORIUM_MUOGRAPHY); }
            case 2 -> { award(player, TRITIUM_CRYO_DISTILLATION, 0); awardAchievement(player, NuclearAchievement.LI6_TRITIUM_BREEDER); }
            case 3 -> { award(player, TRITIUM_CRYO_DISTILLATION, 1); awardAchievement(player, NuclearAchievement.CRYO_24K_DISTILLATION); }
            case 4 -> { award(player, FIELD_INSTRUMENTS_AND_SCALE, 0); awardAchievement(player, NuclearAchievement.COSMIC_MUON_SURVEYOR); }
            case 5 -> award(player, FIELD_INSTRUMENTS_AND_SCALE, 1);
            default -> {}
        }
        var done = player.getData(DISCOVERY).completedExperiments();
        if (done.contains(COSMIC_MUOGRAPHY.id) && done.contains(TRITIUM_CRYO_DISTILLATION.id)
                && done.contains(FIELD_INSTRUMENTS_AND_SCALE.id)) {
            award(player, CENTENNIAL_NUCLEAR_MASTERY, 0);
        }
    }

    /** 16.0.0 Stage 18 Nuclear History & Deep-Time AMS: Oklo (0..2), CP-1 (3..5), 5 MV AMS (6..9), Hammer (10). */
    public static void observeHistoryMuseum(ServerPlayer player, int step) {
        if (player == null || player.isSpectator()) return;
        switch (step) {
            case 0 -> { award(player, OKLO_NATURAL_REACTOR, 0); awardAchievement(player, NuclearAchievement.OKLO_1_7GA_CRITICALITY); }
            case 1 -> { award(player, OKLO_NATURAL_REACTOR, 1); awardAchievement(player, NuclearAchievement.OKLO_GEYSER_SELF_REGULATION); }
            case 2 -> awardAchievement(player, NuclearAchievement.OKLO_CLAY_CONTAINMENT);
            case 3 -> { award(player, CHICAGO_PILE_1942, 0); awardAchievement(player, NuclearAchievement.CP1_AGOT_PURE_GRAPHITE); }
            case 4 -> awardAchievement(player, NuclearAchievement.CP1_FIRST_CHAIN_REACTION);
            case 5 -> { award(player, CHICAGO_PILE_1942, 1); awardAchievement(player, NuclearAchievement.CP1_SCRAM_AXE_MAN); }
            case 6 -> { award(player, AMS_ULTRATRACE_ISOBARS, 0); awardAchievement(player, NuclearAchievement.AMS_NEGATIVE_ION_N14_KILL); }
            case 7 -> awardAchievement(player, NuclearAchievement.AMS_5MV_MOLECULAR_SHATTER);
            case 8 -> { award(player, AMS_ULTRATRACE_ISOBARS, 1); awardAchievement(player, NuclearAchievement.AMS_AL26_EARLY_SOLAR_HEAT); }
            case 9 -> { award(player, AMS_ULTRATRACE_ISOBARS, 1); awardAchievement(player, NuclearAchievement.AMS_PU244_KILONOVA_TRACER); }
            case 10 -> awardAchievement(player, NuclearAchievement.GEOCHRON_FIELD_HAMMER);
            default -> {}
        }
        var done = player.getData(DISCOVERY).completedExperiments();
        if (done.contains(OKLO_NATURAL_REACTOR.id) && done.contains(CHICAGO_PILE_1942.id)
                && done.contains(AMS_ULTRATRACE_ISOBARS.id)) {
            award(player, NUCLEAR_HISTORY_MASTERY, 0);
        }
    }

    /** 17.0.0 Stage 19 Precision Quantum Frontier: SANS Optics (0/1), UCN Bottle vs Beam (2/3), Muon g-2 (4/5), Compass (6). */
    public static void observePrecisionFrontier(ServerPlayer player, int step) {
        if (player == null || player.isSpectator()) return;
        switch (step) {
            case 0 -> { award(player, NEUTRON_SANS_OPTICS, 0); awardAchievement(player, NuclearAchievement.COLD_NEUTRON_SANS_HYDROGEN); }
            case 1 -> { award(player, NEUTRON_SANS_OPTICS, 1); awardAchievement(player, NuclearAchievement.POLARIZED_SPIN_VORTEX); }
            case 2 -> { award(player, UCN_LIFETIME_PUZZLE, 0); awardAchievement(player, NuclearAchievement.UCN_BOTTLE_877S); }
            case 3 -> { award(player, UCN_LIFETIME_PUZZLE, 1); awardAchievement(player, NuclearAchievement.NEUTRON_LIFETIME_10S_PUZZLE); }
            case 4 -> { award(player, MUON_G2_MAGIC_RING, 0); awardAchievement(player, NuclearAchievement.MUON_G2_MAGIC_MOMENTUM); }
            case 5 -> award(player, MUON_G2_MAGIC_RING, 1);
            case 6 -> awardAchievement(player, NuclearAchievement.NEUTRON_SPIN_NAVIGATOR);
            default -> {}
        }
        var done = player.getData(DISCOVERY).completedExperiments();
        if (done.contains(NEUTRON_SANS_OPTICS.id) && done.contains(UCN_LIFETIME_PUZZLE.id)
                && done.contains(MUON_G2_MAGIC_RING.id)) {
            award(player, PRECISION_FRONTIER_MASTERY, 0);
        }
    }

    /** 18.0.0 Stage 20 Cosmos & Antimatter: ALPHA-g (0/1), GW170817/SN1987A (2/3), Solar Core pp/CNO (4/5), Flask (6). */
    public static void observeCosmosDome(ServerPlayer player, int step) {
        if (player == null || player.isSpectator()) return;
        switch (step) {
            case 0 -> { award(player, ALPHA_G_ANTIMATTER_GRAVITY, 0); awardAchievement(player, NuclearAchievement.ALPHA_G_ANTIMATTER_FALLS_DOWN); }
            case 1 -> { award(player, ALPHA_G_ANTIMATTER_GRAVITY, 1); awardAchievement(player, NuclearAchievement.ANTIHYDROGEN_1S2S_CPT); }
            case 2 -> { award(player, GW170817_KILONOVA_RPROCESS, 0); awardAchievement(player, NuclearAchievement.GW170817_KILONOVA_GOLD); }
            case 3 -> { award(player, GW170817_KILONOVA_RPROCESS, 1); awardAchievement(player, NuclearAchievement.SN1987A_CO56_LIGHTCURVE); }
            case 4 -> { award(player, SOLAR_CORE_PP_AND_CNO, 0); awardAchievement(player, NuclearAchievement.BOREXINO_BE7_SOLAR_PP); }
            case 5 -> { award(player, SOLAR_CORE_PP_AND_CNO, 1); awardAchievement(player, NuclearAchievement.MASSIVE_STAR_CNO_T17); }
            case 6 -> awardAchievement(player, NuclearAchievement.ANTIMATTER_FLASK_GUARDIAN);
            default -> {}
        }
        var done = player.getData(DISCOVERY).completedExperiments();
        if (done.contains(ALPHA_G_ANTIMATTER_GRAVITY.id) && done.contains(GW170817_KILONOVA_RPROCESS.id)
                && done.contains(SOLAR_CORE_PP_AND_CNO.id)) {
            award(player, COSMOS_SUPREME_MASTERY, 0);
        }
    }

    /** 19.0.0 Stage 21 Engineering Frontier: Medical Cyclotron (0/1), FLiBe MSR (2/3), W-184 Divertor (4/5), Watch (6). */
    public static void observeEngFrontier(ServerPlayer player, int step) {
        if (player == null || player.isSpectator()) return;
        switch (step) {
            case 0 -> { award(player, MEDICAL_CYCLOTRON_HMINUS, 0); awardAchievement(player, NuclearAchievement.HMINUS_STRIPPER_CYCLOTRON); }
            case 1 -> { award(player, MEDICAL_CYCLOTRON_HMINUS, 1); awardAchievement(player, NuclearAchievement.AC225_ALPHA_CYCLOTRON); }
            case 2 -> { award(player, MSR_FLIBE_REDOX_SPARGING, 0); awardAchievement(player, NuclearAchievement.MSR_FLIBE_REDOX_MASTER); }
            case 3 -> { award(player, MSR_FLIBE_REDOX_SPARGING, 1); awardAchievement(player, NuclearAchievement.MSR_XENON_SPARGING_ZERO_PIT); }
            case 4 -> { award(player, DIVERTOR_DETACHMENT_ELM, 0); awardAchievement(player, NuclearAchievement.DIVERTOR_RADIATIVE_DETACHMENT); }
            case 5 -> { award(player, DIVERTOR_DETACHMENT_ELM, 1); awardAchievement(player, NuclearAchievement.RMP_ELM_SUPPRESSION_MASTER); }
            case 6 -> awardAchievement(player, NuclearAchievement.ALARA_WRIST_DOSIMETER);
            default -> {}
        }
        var done = player.getData(DISCOVERY).completedExperiments();
        if (done.contains(MEDICAL_CYCLOTRON_HMINUS.id) && done.contains(MSR_FLIBE_REDOX_SPARGING.id)
                && done.contains(DIVERTOR_DETACHMENT_ELM.id)) {
            award(player, ENGINEERING_FRONTIER_MASTERY, 0);
        }
    }

    /** 20.0.0 Stage 22 Grand Sanctuary: LEGEND 0vbb (0/1), NEP Ion (2/3), ITER SPI (4/5), Survey Tablet (6). */
    public static void observeGrand20(ServerPlayer player, int step) {
        if (player == null || player.isSpectator()) return;
        switch (step) {
            case 0 -> { award(player, LEGEND_GE76_DOUBLE_BETA, 0); awardAchievement(player, NuclearAchievement.LEGEND_GE76_MAJORANA); }
            case 1 -> { award(player, LEGEND_GE76_DOUBLE_BETA, 1); awardAchievement(player, NuclearAchievement.CDEX_LAR_PSD_ZERO_BG); }
            case 2 -> { award(player, NEP_XENON_ION_PROPULSION, 0); awardAchievement(player, NuclearAchievement.NEP_JUPITER_1MWE_HALL); }
            case 3 -> { award(player, NEP_XENON_ION_PROPULSION, 1); awardAchievement(player, NuclearAchievement.NEP_GRIDDED_ION_5600S); }
            case 4 -> { award(player, ITER_SPI_DISRUPTION_SHIELD, 0); awardAchievement(player, NuclearAchievement.ITER_SPI_DISRUPTION_SHIELD); }
            case 5 -> { award(player, ITER_SPI_DISRUPTION_SHIELD, 1); awardAchievement(player, NuclearAchievement.ROSENBLUTH_RUNAWAY_KILLER); }
            case 6 -> awardAchievement(player, NuclearAchievement.FACILITY_SURVEY_TABLET_AUDITOR);
            default -> {}
        }
        var done = player.getData(DISCOVERY).completedExperiments();
        if (done.contains(LEGEND_GE76_DOUBLE_BETA.id) && done.contains(NEP_XENON_ION_PROPULSION.id)
                && done.contains(ITER_SPI_DISRUPTION_SHIELD.id)) {
            award(player, GRAND_SANCTUARY_MASTERY, 0);
        }
    }

    /** 21.0.0 Stage 23 Quantum & Bio-Nuclear: 3T MRI (0/1), LET Radiobiology (2/3), Th-229 Clock (4/5), Magnetometer (6). */
    public static void observeQuantumBio(ServerPlayer player, int step) {
        if (player == null || player.isSpectator()) return;
        switch (step) {
            case 0 -> { award(player, NUCLEAR_MRI_LARMOR_ZERO_DOSE, 0); awardAchievement(player, NuclearAchievement.MRI_ZERO_IONIZING_LARMOR); }
            case 1 -> { award(player, NUCLEAR_MRI_LARMOR_ZERO_DOSE, 1); awardAchievement(player, NuclearAchievement.MRI_T2_FLUID_CONTRAST); }
            case 2 -> { award(player, RADIOBIOLOGY_LET_RBE_HYPOXIA, 0); awardAchievement(player, NuclearAchievement.RADIOBIOLOGY_LQ_FRACTIONATION); }
            case 3 -> { award(player, RADIOBIOLOGY_LET_RBE_HYPOXIA, 1); awardAchievement(player, NuclearAchievement.HIGH_LET_HYPOXIA_CONQUEROR); }
            case 4 -> { award(player, TH229_NUCLEAR_OPTICAL_CLOCK, 0); awardAchievement(player, NuclearAchievement.TH229_VUV_NUCLEAR_CLOCK); }
            case 5 -> { award(player, TH229_NUCLEAR_OPTICAL_CLOCK, 1); awardAchievement(player, NuclearAchievement.SUB_MILLIMETER_GRAVITY_CLOCK); }
            case 6 -> awardAchievement(player, NuclearAchievement.FIVE_GAUSS_MAGNET_SENTINEL);
            default -> {}
        }
        var done = player.getData(DISCOVERY).completedExperiments();
        if (done.contains(NUCLEAR_MRI_LARMOR_ZERO_DOSE.id) && done.contains(RADIOBIOLOGY_LET_RBE_HYPOXIA.id)
                && done.contains(TH229_NUCLEAR_OPTICAL_CLOCK.id)) {
            award(player, QUANTUM_BIO_LAUREATE_124, 0);
        }
    }

    /** 22.0.0 Stage 24 Nuclear Civilization: Heavy-Water GS Tower (0/1), Aneutronic FRC (2/3), Nuclear CHP/Desal (4/5), Tester (6). */
    public static void observeCiv22(ServerPlayer player, int step) {
        if (player == null || player.isSpectator()) return;
        switch (step) {
            case 0 -> award(player, HEAVY_WATER_GIRDLER_SULFIDE, 0);
            case 1 -> { award(player, HEAVY_WATER_GIRDLER_SULFIDE, 0); award(player, HEAVY_WATER_GIRDLER_SULFIDE, 1); awardAchievement(player, NuclearAchievement.GIRDLER_SULFIDE_D2O_9975); awardAchievement(player, NuclearAchievement.CANDU_HEAVY_WATER_TOWER); }
            case 2 -> { award(player, ANEUTRONIC_FRC_DIRECT_POWER, 0); awardAchievement(player, NuclearAchievement.DHE3_ANEUTRONIC_DIRECT); }
            case 3 -> { award(player, ANEUTRONIC_FRC_DIRECT_POWER, 1); awardAchievement(player, NuclearAchievement.PB11_BREMSSTRAHLUNG_SLAYER); }
            case 4 -> { award(player, NUCLEAR_DESALINATION_CHP, 0); awardAchievement(player, NuclearAchievement.MED_ZERO_BQ_DESALINATION); }
            case 5 -> { award(player, NUCLEAR_DESALINATION_CHP, 1); awardAchievement(player, NuclearAchievement.WARM_NUCLEAR_CITY_CHP); }
            case 6 -> awardAchievement(player, NuclearAchievement.WHO_TRITIUM_WATER_GUARDIAN);
            default -> {}
        }
        var done = player.getData(DISCOVERY).completedExperiments();
        if (done.contains(HEAVY_WATER_GIRDLER_SULFIDE.id) && done.contains(ANEUTRONIC_FRC_DIRECT_POWER.id)
                && done.contains(NUCLEAR_DESALINATION_CHP.id)) {
            award(player, NUCLEAR_CIVILIZATION_CROWN_128, 0);
        }
    }
}
