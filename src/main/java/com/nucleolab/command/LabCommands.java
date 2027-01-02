package com.nucleolab.command;

import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.physics.collider.StandardModelParticle;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import static net.minecraft.commands.Commands.literal;

public final class LabCommands {
    private LabCommands() {}

    public static void register(RegisterCommandsEvent event) {
        var root=event.getDispatcher().register(literal("nucleolab")
                .then(com.nucleolab.server.Performance.command())
                .then(com.nucleolab.team.TeamCommands.commands())
                .then(com.nucleolab.grid.AnchorBook.commands())
                .then(ScaleSites.commands())
                .then(com.nucleolab.oncology.OncologyCommands.commands())
                .then(literal("village_school").requires(s->s.hasPermission(2)).executes(c->VillageSchool.build(c.getSource(),false,false))
                    .then(literal("size").executes(c->VillageSchool.build(c.getSource(),false,true))))
                .then(literal("climate_station").requires(s->s.hasPermission(2)).executes(c->VillageSchool.build(c.getSource(),true,false))
                    .then(literal("size").executes(c->VillageSchool.build(c.getSource(),true,true))))
                .then(literal("climate").executes(c->climate(c.getSource(),0))
                    .then(literal("status").executes(c->climate(c.getSource(),0)))
                    .then(literal("set").requires(s->s.hasPermission(2)).then(net.minecraft.commands.Commands.argument("ppm",
                        com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(315,900))
                        .executes(c->climate(c.getSource(),com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(c,"ppm"))))))
                // Student / Survival Player Commands (Permission 0 — usable by every student on classroom servers!)
                .then(literal("status").executes(ctx -> status(ctx.getSource())))
                .then(literal("handbook").executes(ctx -> handbook(ctx.getSource())))
                .then(literal("quests").executes(ctx -> {
                    var p = ctx.getSource().getPlayerOrException();
                    if (p.getInventory().countItem(com.nucleolab.guide.GuideContent.QUEST_BOOK.get()) == 0)
                        p.getInventory().placeItemBackInInventory(com.nucleolab.guide.GuideContent.QUEST_BOOK.toStack());
                    com.nucleolab.guide.QuestNet.open(p);
                    return 1;
                }))
                .then(literal("west").executes(ctx -> {
                    var p = ctx.getSource().getPlayerOrException();
                    com.nucleolab.fusionlab.WestPulseNet.openFor(p, net.minecraft.core.BlockPos.ZERO);
                    return 1;
                }))
                // OP Level 2 World-Builder & Instructor Commands
                .then(literal("classroom").requires(s -> s.hasPermission(2)).executes(ctx -> ClassroomCampus.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ClassroomCampus.full(ctx.getSource(),false))
                                .then(literal("size").executes(ctx -> ClassroomCampus.full(ctx.getSource(),true)))))
                .then(literal("gif_park").requires(s -> s.hasPermission(2)).executes(ctx -> GifParkBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"gif_park"))))
                .then(literal("fusion_park").requires(s -> s.hasPermission(2)).executes(ctx -> FusionParkBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"fusion_park"))))
                .then(literal("detector_park").requires(s -> s.hasPermission(2)).executes(ctx -> DetectorParkBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"detector_park"))))
                .then(literal("ic_campus").requires(s -> s.hasPermission(2)).executes(ctx -> IcCampusBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"ic_campus"))))
                .then(literal("advanced_lab").requires(s -> s.hasPermission(2)).executes(ctx -> AdvancedLabBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"advanced_lab"))))
                .then(literal("metrology_institute").requires(s -> s.hasPermission(2)).executes(ctx -> MetrologyInstituteBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"metrology_institute"))))
                .then(literal("metrology_campus").requires(s -> s.hasPermission(2))
                        .executes(ctx -> ScaleSites.place(ctx.getSource(),"metrology_institute"))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"metrology_institute"))))
                .then(literal("accelerator_isotope_center").requires(s -> s.hasPermission(2)).executes(ctx -> AcceleratorCenterBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"accelerator_isotope_center"))))
                .then(literal("megascience_park").requires(s -> s.hasPermission(2)).executes(ctx -> MegascienceParkBuilder.build(ctx.getSource()))
                        .then(literal("heps_ring").executes(c->FieldSites.place(c.getSource(),"heps_ring",false))
                            .then(literal("size").executes(c->FieldSites.place(c.getSource(),"heps_ring",true))))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"megascience_park"))))
                .then(literal("nuclear_city").requires(s -> s.hasPermission(2)).executes(ctx -> NuclearCityBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"nuclear_city"))))
                .then(literal("frontier_spaceport").requires(s -> s.hasPermission(2)).executes(ctx -> FrontierSpaceportBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"frontier_spaceport"))))
                .then(literal("nuclear_medicine_center").requires(s -> s.hasPermission(2)).executes(ctx -> NuclearMedicineCenterBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"nuclear_medicine_center"))))
                .then(literal("nobel_hall").requires(s -> s.hasPermission(2)).executes(ctx -> NobelHallBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"nobel_hall"))))
                .then(literal("quantum_nuclear_lab").requires(s -> s.hasPermission(2)).executes(ctx -> QuantumNuclearLabBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"quantum_nuclear_lab"))))
                .then(literal("applied_nuclear_park").requires(s -> s.hasPermission(2)).executes(ctx -> AppliedNuclearParkBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"applied_nuclear_park"))))
                .then(literal("centennial_pavilion").requires(s -> s.hasPermission(2)).executes(ctx -> CentennialPavilionBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"centennial_pavilion"))))
                .then(literal("nuclear_history_museum").requires(s -> s.hasPermission(2)).executes(ctx -> NuclearHistoryMuseumBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"nuclear_history_museum"))))
                .then(literal("precision_frontier_wing").requires(s -> s.hasPermission(2)).executes(ctx -> PrecisionFrontierWingBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"precision_frontier_wing"))))
                .then(literal("cosmos_antimatter_dome").requires(s -> s.hasPermission(2)).executes(ctx -> CosmosAntimatterDomeBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"cosmos_antimatter_dome"))))
                .then(literal("engineering_frontier_hall").requires(s -> s.hasPermission(2)).executes(ctx -> EngFrontierHallBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"engineering_frontier_hall"))))
                .then(literal("grand_20_sanctuary").requires(s -> s.hasPermission(2)).executes(ctx -> Grand20SanctuaryBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"grand_20_sanctuary"))))
                .then(literal("quantum_bio_wing").requires(s -> s.hasPermission(2)).executes(ctx -> QuantumBioWingBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"quantum_bio_wing"))))
                .then(literal("civilization_pavilion").requires(s -> s.hasPermission(2)).executes(ctx -> CivilizationPavilionBuilder.build(ctx.getSource()))
                        .then(literal("full").executes(ctx -> ScaleSites.place(ctx.getSource(),"civilization_pavilion"))))
                .then(literal("demo").requires(s -> s.hasPermission(2))
                        .then(literal("science_museum").executes(c->ScienceMuseum.build(c.getSource(),false))
                                .then(literal("size").executes(c->ScienceMuseum.build(c.getSource(),true))))
                        .then(literal("mine_lab").executes(c->FieldSites.place(c.getSource(),"mine_lab",false)))
                        .then(literal("imaging_lab").executes(c->FieldSites.place(c.getSource(),"imaging_lab",false)))
                        .then(literal("repository").executes(c->FieldSites.place(c.getSource(),"repository",false)))
                        .then(literal("demo_grid").executes(c->FieldSites.place(c.getSource(),"demo_grid",false)))
                        .then(literal("breeding_dome").executes(c->FieldSites.place(c.getSource(),"breeding_dome",false)))
                        .then(literal("muon_dome").executes(c->FieldSites.place(c.getSource(),"muon_dome",false)))
                        .then(literal("field_dome").executes(c->FieldSites.place(c.getSource(),"field_dome",false)))
                        .then(literal("oklo_ruins").executes(c->FieldSites.place(c.getSource(),"oklo_ruins",false)))

                        .then(literal("pool_reactor").executes(ctx -> DemoStructures.pool(ctx.getSource())))
                        .then(literal("isotope_workshop").executes(ctx -> IsotopeWorkshop.build(ctx.getSource())))
                        .then(literal("lighting_hall").executes(ctx -> LightingHall.build(ctx.getSource())))
                        .then(literal("hv_corridor").executes(ctx -> HighVoltageCorridor.build(ctx.getSource())))
                        .then(literal("grid_pavilion").executes(ctx -> GridPavilion.build(ctx.getSource())))
                        .then(literal("extreme_outpost").executes(ctx -> ExtremeOutpost.build(ctx.getSource())))
                        .then(literal("lunar_outpost").executes(ctx -> ExpeditionCamp.build(ctx.getSource())))
                        .then(literal("nuclear_apps").executes(ctx -> DemoStructures.nuclearApps(ctx.getSource())))
                        .then(literal("cloud_chamber").executes(ctx -> DemoStructures.cloudChamber(ctx.getSource())))
                        .then(literal("particle_lab").executes(ctx -> DemoStructures.particleLab(ctx.getSource())))
                        .then(literal("fuel_cycle").executes(ctx -> DemoStructures.fuelCycle(ctx.getSource())))
                        .then(literal("tokamak").executes(ctx -> DemoStructures.tokamak(ctx.getSource())))
                        .then(literal("collider_lab").executes(ctx -> DemoStructures.colliderLab(ctx.getSource())))
                        .then(literal("shielding_lab").executes(ctx -> DemoStructures.shielding(ctx.getSource())))
                        .then(literal("pwr_plant").executes(ctx -> PlantDemoBuilder.pwr(ctx.getSource())))
                        .then(literal("bwr_plant").executes(ctx -> PlantDemoBuilder.bwr(ctx.getSource())))
                        .then(literal("msr_plant").executes(ctx -> PlantDemoBuilder.msr(ctx.getSource())))
                        .then(literal("sfr_plant").executes(ctx -> PlantDemoBuilder.sfr(ctx.getSource())))
                        .then(literal("phwr_plant").executes(ctx -> PlantDemoBuilder.phwr(ctx.getSource())))
                        .then(literal("vhtr_plant").executes(ctx -> PlantDemoBuilder.vhtr(ctx.getSource())))
                        .then(literal("rbmk_plant").executes(ctx -> PlantDemoBuilder.rbmk(ctx.getSource())))
                        .then(literal("lfr_plant").executes(ctx -> PlantDemoBuilder.lfr(ctx.getSource())))
                        .then(literal("gfr_plant").executes(ctx -> PlantDemoBuilder.gfr(ctx.getSource())))
                        .then(literal("scwr_plant").executes(ctx -> PlantDemoBuilder.scwr(ctx.getSource())))
                        .then(literal("naval_reactor").executes(ctx -> PlantDemoBuilder.naval(ctx.getSource())))
                        .then(literal("magnox_plant").executes(ctx -> PlantDemoBuilder.magnox(ctx.getSource())))
                        .then(literal("smr_plant").executes(ctx -> PlantDemoBuilder.smr(ctx.getSource())))
                        .then(literal("production_reactor").executes(ctx -> PlantDemoBuilder.production(ctx.getSource())))
                        .then(literal("iter_tokamak").executes(ctx -> FusionDemoBuilder.iter(ctx.getSource())))
                        .then(literal("east_tokamak").executes(ctx -> FusionDemoBuilder.east(ctx.getSource())))
                        .then(literal("sparc_tokamak").executes(ctx -> FusionDemoBuilder.sparc(ctx.getSource())))
                        .then(literal("jtext_tokamak").executes(ctx -> FusionDemoBuilder.jtext(ctx.getSource())))
                        .then(literal("stellarator_w7x").executes(ctx -> FusionDemoBuilder.stellarator(ctx.getSource())))
                        .then(literal("spherical_tokamak").executes(ctx -> FusionDemoBuilder.spherical(ctx.getSource())))
                        .then(literal("rfp_ktx").executes(ctx -> FusionDemoBuilder.rfp(ctx.getSource())))
                        .then(literal("magnetic_mirror").executes(ctx -> FusionDemoBuilder.mirror(ctx.getSource())))
                        .then(literal("laser_icf_nif").executes(ctx -> FusionDemoBuilder.laserIcf(ctx.getSource())))
                        .then(literal("z_pinch").executes(ctx -> FusionDemoBuilder.zPinch(ctx.getSource())))
                        .then(literal("craft_platform").executes(ctx -> FusionDemoBuilder.craft(ctx.getSource())))
                        .then(literal("detector_lab").executes(ctx -> DetectorDemoBuilder.detectorLab(ctx.getSource())))
                        .then(literal("onion_collider").executes(ctx -> MonumentalDemoBuilder.onionCollider(ctx.getSource())))
                        .then(literal("containment_dome").executes(ctx -> MonumentalDemoBuilder.containmentDome(ctx.getSource())))
                        .then(literal("proton_gantry").executes(ctx -> MonumentalDemoBuilder.protonGantry(ctx.getSource())))
                        .then(literal("juno_sphere").executes(ctx -> MonumentalDemoBuilder.junoSphere(ctx.getSource())))
                        .then(literal("ntr_rocket").executes(ctx -> MonumentalDemoBuilder.ntrRocket(ctx.getSource())))
                        .then(literal("ads_transmuter").executes(ctx -> MonumentalDemoBuilder.adsTransmuter(ctx.getSource())))
                        .then(literal("linac_ring").executes(ctx -> MonumentalDemoBuilder.linacRing(ctx.getSource())))
                        .then(literal("fuel_canyon").executes(ctx -> MonumentalDemoBuilder.fuelCanyon(ctx.getSource())))
                        .then(literal("csns_hall").executes(ctx -> MonumentalDemoBuilder.csnsHall(ctx.getSource())))
                        .then(literal("ssrf_ring").executes(ctx -> MonumentalDemoBuilder.ssrfRing(ctx.getSource())))
                        .then(literal("metrology_hall").executes(ctx -> MonumentalDemoBuilder.metrologyHall(ctx.getSource())))
                        .then(literal("pet_ct_suite").executes(ctx -> MonumentalDemoBuilder.petCtSuite(ctx.getSource())))
                        .then(literal("bubble_chamber").executes(ctx -> MonumentalDemoBuilder.bubbleChamber(ctx.getSource())))
                        .then(literal("super_k_tank").executes(ctx -> MonumentalDemoBuilder.superKTank(ctx.getSource())))
                        .then(literal("pound_rebka_tower").executes(ctx -> MonumentalDemoBuilder.poundRebkaTower(ctx.getSource())))
                        .then(literal("penning_trap").executes(ctx -> MonumentalDemoBuilder.penningTrap(ctx.getSource())))
                        .then(literal("wu_cryostat").executes(ctx -> MonumentalDemoBuilder.wuCryostat(ctx.getSource())))
                        .then(literal("gamma_bunker").executes(ctx -> MonumentalDemoBuilder.gammaBunker(ctx.getSource())))
                        .then(literal("mmrtg_chamber").executes(ctx -> MonumentalDemoBuilder.mmrtgChamber(ctx.getSource())))
                        .then(literal("muography_telescope").executes(ctx -> MonumentalDemoBuilder.muographyTelescope(ctx.getSource())))
                        .then(literal("tritium_plant").executes(ctx -> MonumentalDemoBuilder.tritiumPlant(ctx.getSource())))
                        .then(literal("oklo_reactor").executes(ctx -> MonumentalDemoBuilder.okloReactor(ctx.getSource())))
                        .then(literal("cp1_pile").executes(ctx -> MonumentalDemoBuilder.cp1Pile(ctx.getSource())))
                        .then(literal("ams_facility").executes(ctx -> MonumentalDemoBuilder.amsFacility(ctx.getSource())))
                        .then(literal("neutron_sans").executes(ctx -> MonumentalDemoBuilder.neutronSans(ctx.getSource())))
                        .then(literal("ucn_bottle").executes(ctx -> MonumentalDemoBuilder.ucnBottle(ctx.getSource())))
                        .then(literal("muon_g2_ring").executes(ctx -> MonumentalDemoBuilder.muonG2Ring(ctx.getSource())))
                        .then(literal("alpha_g_tower").executes(ctx -> MonumentalDemoBuilder.alphaGTower(ctx.getSource())))
                        .then(literal("ligo_kilonova").executes(ctx -> MonumentalDemoBuilder.ligoKilonova(ctx.getSource())))
                        .then(literal("solar_core_lab").executes(ctx -> MonumentalDemoBuilder.solarCoreLab(ctx.getSource())))
                        .then(literal("medical_cyclotron").executes(ctx -> MonumentalDemoBuilder.medicalCyclotron(ctx.getSource())))
                        .then(literal("msr_chemistry_loop").executes(ctx -> MonumentalDemoBuilder.msrChemistryLoop(ctx.getSource())))
                        .then(literal("divertor_testbed").executes(ctx -> MonumentalDemoBuilder.divertorTestbed(ctx.getSource())))
                        .then(literal("legend_ge76").executes(ctx -> MonumentalDemoBuilder.legendGe76(ctx.getSource())))
                        .then(literal("nep_thruster_bay").executes(ctx -> MonumentalDemoBuilder.nepThrusterBay(ctx.getSource())))
                        .then(literal("spi_mitigator").executes(ctx -> MonumentalDemoBuilder.spiMitigator(ctx.getSource())))
                        .then(literal("mri_3t_suite").executes(ctx -> MonumentalDemoBuilder.mri3TSuite(ctx.getSource())))
                        .then(literal("radiobiology_lab").executes(ctx -> MonumentalDemoBuilder.radiobiologyLab(ctx.getSource())))
                        .then(literal("th229_nuclear_clock").executes(ctx -> MonumentalDemoBuilder.th229NuclearClock(ctx.getSource())))
                        .then(literal("heavy_water_tower").executes(ctx -> MonumentalDemoBuilder.heavyWaterTower(ctx.getSource())))
                        .then(literal("aneutronic_frc").executes(ctx -> MonumentalDemoBuilder.aneutronicFrc(ctx.getSource())))
                        .then(literal("nuclear_desalination").executes(ctx -> MonumentalDemoBuilder.nuclearDesalination(ctx.getSource()))))
                .then(literal("discovery").requires(s -> s.hasPermission(2))
                        .then(literal("unlock_all").executes(ctx -> discovery(ctx.getSource(), true)))
                        .then(literal("reset").executes(ctx -> discovery(ctx.getSource(), false)))));
        PlannedPlacement.commands(root);
    }

    private static int status(CommandSourceStack source) throws CommandSyntaxException {
        var sp = source.getPlayerOrException();
        var data = sp.getData(GuideContent.DISCOVERY);
        int achDone = 0;
        var advs = sp.server.getAdvancements();
        for (var ach : NuclearAchievement.values()) {
            var holder = advs.get(ach.advancementId());
            if (holder != null && sp.getAdvancements().getOrStartProgress(holder).isDone()) achDone++;
        }
        final int earnedAchs = achDone;
        source.sendSuccess(() -> Component.translatable("civ22.nucleolab.medallion.scorecard",
                data.completedExperiments().size(), Experiment.values().length,
                data.discoveredNuclides().size(), NuclideRegistry.core().size(),
                earnedAchs, NuclearAchievement.values().length,
                data.standardModel().size(), StandardModelParticle.ALL.size(),
                data.detectorArchetypes().size(), DetectorArchetype.CATALOG.size()).withStyle(ChatFormatting.AQUA), false);
        return 1;
    }

    private static int handbook(CommandSourceStack source) throws CommandSyntaxException {
        var sp = source.getPlayerOrException();
        var nb = GuideContent.NOTEBOOK.get();
        if (sp.getInventory().countItem(nb) > 0) {
            source.sendSuccess(() -> Component.translatable("command.nucleolab.handbook_owned").withStyle(ChatFormatting.YELLOW), false);
            return 1;
        }
        var stack = new ItemStack(nb);
        if (!sp.getInventory().add(stack)) {
            source.sendFailure(Component.translatable("command.nucleolab.handbook_full"));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.nucleolab.handbook_granted").withStyle(ChatFormatting.GREEN), false);
        return 1;
    }

    private static int climate(CommandSourceStack source,double set){
        var data=com.nucleolab.climate.ClimateData.get(source.getLevel());
        if(set>0)data.teach(set);
        source.sendSuccess(()->com.nucleolab.climate.School.text("status",Math.round(data.ppm()*100)/100.,
            Math.round(com.nucleolab.physics.climate.Atmosphere.warming(data.ppm())*100)/100.,
            com.nucleolab.climate.School.text("stage"+data.stage().ordinal())),false);
        return 1;
    }

    private static int discovery(CommandSourceStack source, boolean unlock) throws CommandSyntaxException {
        var player = source.getPlayerOrException();
        GuideProgress.setAll(player, unlock);
        source.sendSuccess(() -> Component.translatable("command.nucleolab." + (unlock ? "unlocked" : "reset")), false);
        return 1;
    }
}
