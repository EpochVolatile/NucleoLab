package com.nucleolab.client;

import com.nucleolab.NucleoLab;
import com.nucleolab.accelerator.AcceleratorContent;
import com.nucleolab.advanced.AdvancedContent;
import com.nucleolab.advancedeng.AdvancedEngContent;
import com.nucleolab.applied.AppliedContent;
import com.nucleolab.centennial.CentennialContent;
import com.nucleolab.history.HistoryContent;
import com.nucleolab.precision.PrecisionContent;
import com.nucleolab.cosmos.CosmosContent;
import com.nucleolab.engfrontier.EngFrontierContent;
import com.nucleolab.grand20.Grand20Content;
import com.nucleolab.quantumbio.QuantumBioContent;
import com.nucleolab.civ22.Civ22Content;
import com.nucleolab.apps.AppsContent;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.fuel.FuelContent;
import com.nucleolab.fusion.FusionContent;
import com.nucleolab.fusionlab.FusionLabContent;
import com.nucleolab.ic.IcContent;
import com.nucleolab.medicine.MedicineContent;
import com.nucleolab.megascience.MegascienceContent;
import com.nucleolab.metrology.MetrologyContent;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.quantum.QuantumContent;
import com.nucleolab.collider.ColliderContent;
import com.nucleolab.particle.ParticleContent;
import com.nucleolab.plant.PlantContent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import com.nucleolab.sample.SampleContent;
import com.nucleolab.reactor.ReactorContent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.NeoForge;

@EventBusSubscriber(modid = NucleoLab.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    public static void registerFields(net.neoforged.neoforge.client.event.ModelEvent.RegisterGeometryLoaders event) {
        FieldModel.register(event);
    }

    @SubscribeEvent public static void uniform(net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers event){
        var renderer=event.getRenderer(net.minecraft.world.entity.EntityType.VILLAGER);
        if(renderer instanceof net.minecraft.client.renderer.entity.VillagerRenderer villagers)
            villagers.addLayer(new EngineerLayer(villagers));
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SchoolScreen.bind();
            InfoPanelScreen.bind();
            QuestScreen.bind();
            WestPulseScreen.bind();
            for(var stand:java.util.List.of(com.nucleolab.expedition.Polar.CORE,com.nucleolab.expedition.Polar.PLATE))
                net.minecraft.client.renderer.item.ItemProperties.register(stand.asItem(),NucleoLab.id("field_sample"),
                        (s,l,e,id)->com.nucleolab.expedition.Polar.full(s)?1:0);
            NeoForge.EVENT_BUS.addListener(RadiationHud::tick);
            NeoForge.EVENT_BUS.addListener(ToastSpace::begin);
            NeoForge.EVENT_BUS.addListener(ToastSpace::row);
            NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, ToastSpace::added);
            NeoForge.EVENT_BUS.addListener(ToastSpace::tick);
            NeoForge.EVENT_BUS.addListener(TelemetryHud::tick);
            NeoForge.EVENT_BUS.addListener(Projection::tick);
            NeoForge.EVENT_BUS.addListener(Projection::click);
            NeoForge.EVENT_BUS.addListener(Projection::forming);
            NeoForge.EVENT_BUS.addListener(Projection::render);
            NeoForge.EVENT_BUS.addListener(ProcessScreen::bind);
            NeoForge.EVENT_BUS.addListener(ProcessScreen::notice);
            NeoForge.EVENT_BUS.addListener(ProcessScreen::hotkey);
            NeoForge.EVENT_BUS.addListener(QuestScreen::hotkey);
            NeoForge.EVENT_BUS.addListener(RecipeGuideScreen::hotkey);
            NeoForge.EVENT_BUS.addListener(ExpeditionHud::tick);
            NeoForge.EVENT_BUS.addListener(EventDisplay::frame);
            NeoForge.EVENT_BUS.addListener(FacilityEffects::tick);
            NeoForge.EVENT_BUS.addListener(FacilityEffects::volume);
            NeoForge.EVENT_BUS.addListener(LabNotebookScreen::receive);
            NeoForge.EVENT_BUS.addListener(ClientEvents::tooltips);
            NeoForge.EVENT_BUS.addListener(CloudTrails::receive);
        });
    }

    private static void tooltips(ItemTooltipEvent event) {
        var item = event.getItemStack();
        int tier=com.nucleolab.engineering.Precision.tier(item);
        if(tier>0) event.getToolTip().add(com.nucleolab.engineering.Engineering.msg("kit",tier).withStyle(ChatFormatting.GOLD));
        if(item.getOrDefault(com.nucleolab.engineering.Engineering.PACKED.get(),false))
            event.getToolTip().add(com.nucleolab.engineering.Engineering.msg("packed").withStyle(ChatFormatting.GOLD));
        if (item.is(net.minecraft.world.item.Items.TORCH)) {
            event.getToolTip().add(com.nucleolab.light.Lighting.say("tip.torch").withStyle(ChatFormatting.GOLD));
        } else if (item.is(com.nucleolab.light.Lighting.TORCH.get().asItem())) {
            event.getToolTip().add(com.nucleolab.light.Lighting.say("tip.handle").withStyle(ChatFormatting.GOLD));
        } else if (item.is(com.nucleolab.light.Lighting.WICK.get())) {
            event.getToolTip().add(com.nucleolab.light.Lighting.say("tip.wick").withStyle(ChatFormatting.GOLD));
        }
        if (item.getOrDefault(AppsContent.IRRADIATED_FOOD.get(), false)) {
            event.getToolTip().add(Component.translatable("apps.nucleolab.sterilized").withStyle(ChatFormatting.AQUA));
            event.getToolTip().add(Component.translatable("apps.nucleolab.zero").withStyle(ChatFormatting.GREEN));
        }
        if (item.is(AppsContent.SEEDS.get()) || item.is(AppsContent.TRACER.get())) {
            event.getToolTip().add(Component.translatable(item.is(AppsContent.SEEDS.get())
                    ? "apps.nucleolab.plant" : "apps.nucleolab.use").withStyle(ChatFormatting.AQUA));
        }
    }

    @SubscribeEvent
    public static void menus(RegisterMenuScreensEvent event) {
        event.register(com.nucleolab.field.Field.LOG_MENU.get(), WellScreen::new);
        event.register(com.nucleolab.climate.ClimateContent.MENU.get(), ClimateScreen::new);
        event.register(com.nucleolab.light.Lighting.MENU.get(), FeedScreen::new);
        event.register(com.nucleolab.grid.Grid.MENU.get(), GridScreen::new);
        event.register(com.nucleolab.xfel.Xfel.MENU.get(),BeamScreen::new);
        event.register(com.nucleolab.orbital.Orbit.MENU.get(),BridgeScreen::new);
        event.register(com.nucleolab.museum.Museum.DRILL.get(),DefenceScreen::new);
        event.register(com.nucleolab.museum.Museum.CARD.get(),ExhibitScreen::new);
        event.register(com.nucleolab.expedition.Expedition.MENU.get(), OutpostScreen::new);
        event.register(SampleContent.MENU.get(), NuclideAnalyzerScreen::new);
        event.register(ReactorContent.MENU.get(), PoolReactorScreen::new);
        event.register(AppsContent.MEDICAL_MENU.type.get(), MedicalGeneratorScreen::new);
        event.register(AppsContent.IRRADIATOR_MENU.type.get(), GammaIrradiatorScreen::new);
        event.register(AppsContent.RTG_MENU.type.get(), RtgScreen::new);
        event.register(ParticleContent.CHAMBER_MENU.type.get(), CloudChamberScreen::new);
        event.register(ParticleContent.CYCLOTRON_MENU.type.get(), CyclotronScreen::new);
        event.register(ParticleContent.BENCH_MENU.type.get(), RutherfordScreen::new);
        event.register(FuelContent.CENTRIFUGE_MENU.type.get(), FuelStationScreen::new);
        event.register(FuelContent.RACK_MENU.type.get(), FuelStationScreen::new);
        event.register(FuelContent.KILN_MENU.type.get(), FuelStationScreen::new);
        event.register(FusionContent.MENU.type.get(), TokamakScreen::new);
        event.register(FusionLabContent.MENU.type.get(), FusionFacilityScreen::new);
        event.register(FusionLabContent.LASER_ICF_MENU.type.get(), LaserIcfScreen::new);
        event.register(FusionLabContent.Z_PINCH_MENU.type.get(), ZPinchScreen::new);
        event.register(FusionLabContent.CRAFT_MENU.type.get(), CraftPlatformScreen::new);
        event.register(DetectorContent.FURNACE_MENU.type.get(), CrystalFurnaceScreen::new);
        event.register(DetectorContent.POLYMER_MENU.type.get(), PolymerizationScreen::new);
        event.register(DetectorContent.OPTICAL_MENU.type.get(), OpticalBenchScreen::new);
        event.register(DetectorContent.GLOVEBOX_MENU.type.get(), GloveboxScreen::new);
        event.register(DetectorContent.MCA_MENU.type.get(), McaSpectrometerScreen::new);
        event.register(DetectorContent.GAS_FABRICATOR_MENU.type.get(), GasTubeFabricatorScreen::new);
        event.register(DetectorContent.GAS_BENCH_MENU.type.get(), GasDetectorTestBenchScreen::new);
        event.register(DetectorContent.HPGE_MENU.type.get(), HpgeSpectrometerScreen::new);
        event.register(DetectorContent.CVD_REACTOR_MENU.type.get(), CvdReactorScreen::new);
        event.register(DetectorContent.SEMI_FAB_MENU.type.get(), SemiconductorFabScreen::new);
        event.register(DetectorContent.SEMI_BENCH_MENU.type.get(), SemiconductorTestBenchScreen::new);
        event.register(IcContent.NEUTRON_BENCH_MENU.type.get(), NeutronBenchScreen::new);
        event.register(IcContent.NIM_CRATE_MENU.type.get(), NimCrateScreen::new);
        event.register(IcContent.RPS_MENU.type.get(), RpsVotingScreen::new);
        event.register(IcContent.AUTO_CRDM_MENU.type.get(), AutoCrdmScreen::new);
        event.register(IcContent.ARM_MENU.type.get(), ArmMonitorScreen::new);
        event.register(IcContent.CONTROL_ROOM_MENU.type.get(), ControlRoomScreen::new);
        event.register(AdvancedContent.ZONE_REFINING_MENU.type.get(), ZoneRefiningScreen::new);
        event.register(AdvancedContent.OPTO_FAB_MENU.type.get(), OptoelectronicsFabScreen::new);
        event.register(AdvancedContent.METROLOGY_MENU.type.get(), MetrologyBenchScreen::new);
        event.register(AdvancedContent.MODERN_SPEC_MENU.type.get(), ModernSpectrometerScreen::new);
        event.register(AdvancedContent.DOSIMETRY_MENU.type.get(), DosimetryReaderScreen::new);
        event.register(AdvancedContent.BEAM_PROFILER_MENU.type.get(), BeamProfiler2DScreen::new);
        event.register(MetrologyContent.DOSIMETRY_STD_MENU.type.get(), DosimetryStandardScreen::new);
        event.register(MetrologyContent.ISO_RAIL_MENU.type.get(), IsoDosimetryRailScreen::new);
        event.register(MetrologyContent.ABS_ACTIVITY_MENU.type.get(), AbsoluteActivityScreen::new);
        event.register(MetrologyContent.CLINICAL_CAL_MENU.type.get(), ClinicalCalibratorScreen::new);
        event.register(MetrologyContent.MNBATH_MENU.type.get(), ManganeseBathScreen::new);
        event.register(MetrologyContent.NEUTRON_CAL_MENU.type.get(), NeutronCalibrationScreen::new);
        event.register(AcceleratorContent.TANDEM_LINAC_MENU.type.get(), TandemLinacScreen::new);
        event.register(AcceleratorContent.RING_ACCEL_MENU.type.get(), RingAcceleratorScreen::new);
        event.register(AcceleratorContent.ISOTOPE_TARGET_MENU.type.get(), IsotopeTargetScreen::new);
        event.register(AcceleratorContent.HOT_CELL_MENU.type.get(), HotCellScreen::new);
        event.register(AcceleratorContent.RADIOTHERAPY_MENU.type.get(), RadiotherapyScreen::new);
        event.register(MegascienceContent.SPALLATION_MENU.type.get(), SpallationSourceScreen::new);
        event.register(MegascienceContent.LIGHT_SOURCE_MENU.type.get(), SynchrotronLightScreen::new);
        event.register(MegascienceContent.ONION_COLLIDER_MENU.type.get(), OnionColliderScreen::new);
        event.register(MegascienceContent.DEEP_LAB_MENU.type.get(), DeepUndergroundScreen::new);
        event.register(MegascienceContent.COSMIC_RIB_MENU.type.get(), CosmicRibScreen::new);
        event.register(AdvancedEngContent.FUEL_CASCADE_MENU.type.get(), FuelCascadePurexScreen::new);
        event.register(AdvancedEngContent.CONTAINMENT_MENU.type.get(), ContainmentSafetyScreen::new);
        event.register(AdvancedEngContent.MATERIALS_PIE_MENU.type.get(), MaterialsPieScreen::new);
        event.register(AdvancedEngContent.FORENSICS_MENU.type.get(), NuclearForensicsScreen::new);
        event.register(AdvancedEngContent.DATING_ASTRO_MENU.type.get(), DatingAstrophysicsScreen::new);
        event.register(AdvancedEngContent.AEROSPACE_NDT_MENU.type.get(), AerospaceNdtScreen::new);
        event.register(FrontierContent.ROCKET_MENU.type.get(), NuclearRocketScreen::new);
        event.register(FrontierContent.KILOPOWER_MENU.type.get(), KilopowerScreen::new);
        event.register(FrontierContent.ADS_MENU.type.get(), AdsTransmutationScreen::new);
        event.register(FrontierContent.QUIZ_MENU.type.get(), NuclearQuizScreen::new);
        event.register(MedicineContent.PET_CT_MENU.type.get(), PetCtScannerScreen::new);
        for (var stage : com.nucleolab.isotope.Isotopes.Stage.values()) {
            event.<com.nucleolab.machine.MachineMenu, SourceScreen>register(stage.layout.type.get(), (menu, inv, title) -> new SourceScreen(menu, inv, title, stage));
        }
        event.register(MedicineContent.CROSS_SECTION_MENU.type.get(), NeutronCrossSectionScreen::new);
        event.register(MedicineContent.EMERGENCY_DRILL_MENU.type.get(), EmergencyDrillScreen::new);
        event.register(NobelContent.BUBBLE_MENU.type.get(), BubbleChamberScreen::new);
        event.register(NobelContent.SOLAR_NEUTRINO_MENU.type.get(), SolarNeutrinoScreen::new);
        event.register(NobelContent.MOSSBAUER_MENU.type.get(), MossbauerTowerScreen::new);
        event.register(QuantumContent.BINDING_MENU.type.get(), BindingEnergyScreen::new);
        event.register(QuantumContent.PENNING_MENU.type.get(), PenningTrapScreen::new);
        event.register(QuantumContent.WU_MENU.type.get(), WuParityScreen::new);
        event.register(AppliedContent.IRRADIATOR_MENU.type.get(), IndustrialIrradiatorScreen::new);
        event.register(AppliedContent.RADON_MENU.type.get(), RadonMitigationScreen::new);
        event.register(AppliedContent.RTG_BAY_MENU.type.get(), SpaceRtgBayScreen::new);
        event.register(CentennialContent.MUOGRAPHY_MENU.type.get(), MuographyScannerScreen::new);
        event.register(CentennialContent.TRITIUM_PLANT_MENU.type.get(), TritiumFuelPlantScreen::new);
        event.register(HistoryContent.OKLO_MENU.type.get(), OkloNaturalReactorScreen::new);
        event.register(HistoryContent.CP1_MENU.type.get(), ChicagoPileScreen::new);
        event.register(HistoryContent.AMS_MENU.type.get(), AmsSpectrometerScreen::new);
        event.register(PrecisionContent.SANS_MENU.type.get(), NeutronOpticsScreen::new);
        event.register(PrecisionContent.UCN_MENU.type.get(), UltracoldNeutronScreen::new);
        event.register(PrecisionContent.MUON_G2_MENU.type.get(), MuonG2RingScreen::new);
        event.register(CosmosContent.ANTIMATTER_MENU.type.get(), AntimatterTrapScreen::new);
        event.register(CosmosContent.GW_KILONOVA_MENU.type.get(), GwKilonovaScreen::new);
        event.register(CosmosContent.SOLAR_CORE_MENU.type.get(), SolarCoreScreen::new);
        event.register(EngFrontierContent.MEDICAL_CYCLOTRON_MENU.type.get(), MedicalCyclotronScreen::new);
        event.register(EngFrontierContent.MSR_CHEMISTRY_MENU.type.get(), MsrChemistryScreen::new);
        event.register(EngFrontierContent.DIVERTOR_PLASMA_MENU.type.get(), DivertorPlasmaScreen::new);
        event.register(Grand20Content.DOUBLE_BETA_MENU.type.get(), DoubleBetaScreen::new);
        event.register(Grand20Content.NEP_THRUSTER_MENU.type.get(), NepThrusterScreen::new);
        event.register(Grand20Content.DISRUPTION_SPI_MENU.type.get(), DisruptionSpiScreen::new);
        event.register(QuantumBioContent.MRI_NMR_MENU.type.get(), NuclearMriScreen::new);
        event.register(QuantumBioContent.RADIOBIOLOGY_MENU.type.get(), RadiobiologyLabScreen::new);
        event.register(QuantumBioContent.NUCLEAR_CLOCK_MENU.type.get(), ThoriumClockScreen::new);
        event.register(Civ22Content.HEAVY_WATER_MENU.type.get(), HeavyWaterTowerScreen::new);
        event.register(Civ22Content.ANEUTRONIC_FRC_MENU.type.get(), AneutronicFrcScreen::new);
        event.register(Civ22Content.COGENERATION_MENU.type.get(), NuclearCogenerationScreen::new);
        event.register(ColliderContent.MENU.type.get(), ColliderScreen::new);
        event.register(PlantContent.REACTOR_MENU.type.get(), PlantReactorScreen::new);
        event.register(PlantContent.TURBINE_MENU.type.get(), GiantTurbineScreen::new);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(com.nucleolab.expedition.Expedition.ROVER.get(), RoverRenderer::new);
        event.registerEntityRenderer(com.nucleolab.ocean.SeaLab.SHIP.get(), IcebreakerRenderer::new);
        event.registerBlockEntityRenderer(com.nucleolab.ocean.SeaLab.SENSOR.get(), OpticalRenderer::new);
        event.registerBlockEntityRenderer(com.nucleolab.climate.ClimateContent.TYPE.get(), SchoolRenderer::new);
        event.registerBlockEntityRenderer(ReactorContent.ENTITY.get(), CherenkovPoolRenderer::new);
        event.registerBlockEntityRenderer(FuelContent.RACK_ENTITY.get(), ctx -> (rack,partial,poses,buffers,light,overlay) -> {
            if(!rack.glowing()||!rack.submerged()||!FacilityEffects.near(rack))return;
            FacilityEffects.vent(rack,FacilityEffects.Kind.POOL,.5,1.12,.5,.36);
            if(com.nucleolab.LabClientConfig.CHAMBERS.get()){
                var out=PlantMeshHelper.buffer(buffers);
                PlantMeshHelper.globe(out,poses.last(),.08f,.82f,.08f,.92f,1.42f,.92f,0x237aff,48);
            }
        });
        event.registerBlockEntityRenderer(ParticleContent.CHAMBER_ENTITY.get(), CloudChamberRenderer::new);
        event.registerBlockEntityRenderer(FusionContent.ENTITY.get(), TokamakPlasmaRenderer::new);
        event.registerBlockEntityRenderer(FusionLabContent.ENTITY.get(), FusionFacilityRenderer::new);
        event.registerBlockEntityRenderer(FusionLabContent.LASER_ICF_ENTITY.get(), LaserIcfRenderer::new);
        event.registerBlockEntityRenderer(FusionLabContent.Z_PINCH_ENTITY.get(), ZPinchRenderer::new);
        event.registerBlockEntityRenderer(FusionLabContent.CRAFT_ENTITY.get(), CraftPlatformRenderer::new);
        event.registerBlockEntityRenderer(DetectorContent.FURNACE_ENTITY.get(), CrystalFurnaceRenderer::new);
        event.registerBlockEntityRenderer(DetectorContent.MCA_ENTITY.get(), McaCastleRenderer::new);
        event.registerBlockEntityRenderer(DetectorContent.GAS_BENCH_ENTITY.get(), InstrumentDisplay.inspect(GasBenchRenderer::new));
        event.registerBlockEntityRenderer(DetectorContent.HPGE_ENTITY.get(), HpgeCryostatRenderer::new);
        event.registerBlockEntityRenderer(DetectorContent.CVD_REACTOR_ENTITY.get(), CvdReactorRenderer::new);
        event.registerBlockEntityRenderer(DetectorContent.SEMI_BENCH_ENTITY.get(), InstrumentDisplay.inspect(SemiconductorBenchRenderer::new));
        event.registerBlockEntityRenderer(IcContent.NEUTRON_BENCH_ENTITY.get(), InstrumentDisplay.inspect(NeutronBenchRenderer::new));
        event.registerBlockEntityRenderer(IcContent.NIM_CRATE_ENTITY.get(), NimCrateRenderer::new);
        event.registerBlockEntityRenderer(IcContent.RPS_ENTITY.get(), RpsCabinetRenderer::new);
        event.registerBlockEntityRenderer(IcContent.ARM_ENTITY.get(), ArmBeaconRenderer::new);
        event.registerBlockEntityRenderer(IcContent.CONTROL_ROOM_ENTITY.get(), ControlRoomRenderer::new);
        event.registerBlockEntityRenderer(AdvancedContent.ZONE_REFINING_ENTITY.get(), InstrumentDisplay.inspect(ZoneRefiningRenderer::new));
        event.registerBlockEntityRenderer(AdvancedContent.BEAM_PROFILER_ENTITY.get(), InstrumentDisplay.inspect(BeamProfiler2DRenderer::new));
        event.registerBlockEntityRenderer(MetrologyContent.DOSIMETRY_STD_ENTITY.get(), InstrumentDisplay.inspect(DosimetryStandardRenderer::new));
        event.registerBlockEntityRenderer(MetrologyContent.ABS_ACTIVITY_ENTITY.get(), context -> new StandardsScene<>());
        event.registerBlockEntityRenderer(MetrologyContent.CLINICAL_CAL_ENTITY.get(), context -> new StandardsScene<>());
        event.registerBlockEntityRenderer(MetrologyContent.ISO_RAIL_ENTITY.get(), InstrumentDisplay.inspect(IsoRailRenderer::new));
        event.registerBlockEntityRenderer(MetrologyContent.MNBATH_ENTITY.get(), InstrumentDisplay.inspect(ManganeseBathRenderer::new));
        event.registerBlockEntityRenderer(MetrologyContent.NEUTRON_CAL_ENTITY.get(), InstrumentDisplay.inspect(NeutronCalibrationRenderer::new));
        event.registerBlockEntityRenderer(AcceleratorContent.TANDEM_LINAC_ENTITY.get(), InstrumentDisplay.inspect(TandemLinacRenderer::new));
        event.registerBlockEntityRenderer(AcceleratorContent.RING_ACCEL_ENTITY.get(), InstrumentDisplay.inspect(RingAcceleratorRenderer::new));
        event.registerBlockEntityRenderer(AcceleratorContent.HOT_CELL_ENTITY.get(), InstrumentDisplay.inspect(HotCellRenderer::new));
        event.registerBlockEntityRenderer(AcceleratorContent.RADIOTHERAPY_ENTITY.get(), InstrumentDisplay.inspect(RadiotherapyRenderer::new));
        event.registerBlockEntityRenderer(MegascienceContent.SPALLATION_ENTITY.get(), InstrumentDisplay.inspect(SpallationSourceRenderer::new));
        event.registerBlockEntityRenderer(MegascienceContent.LIGHT_SOURCE_ENTITY.get(), InstrumentDisplay.inspect(SynchrotronLightRenderer::new));
        event.registerBlockEntityRenderer(MegascienceContent.ONION_COLLIDER_ENTITY.get(), InstrumentDisplay.inspect(OnionColliderRenderer::new));
        event.registerBlockEntityRenderer(MegascienceContent.DEEP_LAB_ENTITY.get(), InstrumentDisplay.inspect(DeepUndergroundRenderer::new));
        event.registerBlockEntityRenderer(MegascienceContent.COSMIC_RIB_ENTITY.get(), InstrumentDisplay.inspect(CosmicRibRenderer::new));
        event.registerBlockEntityRenderer(AdvancedEngContent.FUEL_CASCADE_ENTITY.get(), InstrumentDisplay.inspect(FuelCascadePurexRenderer::new));
        event.registerBlockEntityRenderer(AdvancedEngContent.CONTAINMENT_ENTITY.get(), InstrumentDisplay.inspect(ContainmentSafetyRenderer::new));
        event.registerBlockEntityRenderer(AdvancedEngContent.MATERIALS_PIE_ENTITY.get(), InstrumentDisplay.inspect(MaterialsPieRenderer::new));
        event.registerBlockEntityRenderer(AdvancedEngContent.AEROSPACE_NDT_ENTITY.get(), InstrumentDisplay.inspect(AerospaceNdtRenderer::new));
        event.registerBlockEntityRenderer(FrontierContent.NUCLEAR_ROCKET_ENTITY.get(), InstrumentDisplay.inspect(NuclearRocketRenderer::new));
        event.registerBlockEntityRenderer(FrontierContent.KILOPOWER_ENTITY.get(), InstrumentDisplay.inspect(KilopowerRenderer::new));
        event.registerBlockEntityRenderer(FrontierContent.ADS_ENTITY.get(), InstrumentDisplay.inspect(AdsTransmutationRenderer::new));
        event.registerBlockEntityRenderer(FrontierContent.TROPHY_ENTITY.get(), NuclearTrophyRenderer::new);
        event.registerBlockEntityRenderer(MedicineContent.PET_CT_ENTITY.get(), InstrumentDisplay.inspect(PetCtScannerRenderer::new));
        event.registerBlockEntityRenderer(MedicineContent.CROSS_SECTION_ENTITY.get(), InstrumentDisplay.inspect(CrossSectionBenchRenderer::new));
        event.registerBlockEntityRenderer(MedicineContent.EMERGENCY_DRILL_ENTITY.get(), EmergencyDrillRenderer::new);
        event.registerBlockEntityRenderer(NobelContent.BUBBLE_ENTITY.get(), InstrumentDisplay.inspect(BubbleChamberRenderer::new));
        event.registerBlockEntityRenderer(NobelContent.SOLAR_NEUTRINO_ENTITY.get(), InstrumentDisplay.inspect(SolarNeutrinoRenderer::new));
        event.registerBlockEntityRenderer(NobelContent.MOSSBAUER_ENTITY.get(), InstrumentDisplay.inspect(MossbauerTowerRenderer::new));
        event.registerBlockEntityRenderer(QuantumContent.BINDING_ENTITY.get(), InstrumentDisplay.inspect(BindingEnergyRenderer::new));
        event.registerBlockEntityRenderer(QuantumContent.PENNING_ENTITY.get(), InstrumentDisplay.inspect(PenningTrapRenderer::new));
        event.registerBlockEntityRenderer(QuantumContent.WU_ENTITY.get(), InstrumentDisplay.inspect(WuParityRenderer::new));
        event.registerBlockEntityRenderer(AppliedContent.IRRADIATOR_ENTITY.get(), InstrumentDisplay.inspect(IndustrialIrradiatorRenderer::new));
        event.registerBlockEntityRenderer(AppliedContent.RADON_ENTITY.get(), RadonMitigationRenderer::new);
        event.registerBlockEntityRenderer(AppliedContent.RTG_BAY_ENTITY.get(), InstrumentDisplay.inspect(SpaceRtgBayRenderer::new));
        event.registerBlockEntityRenderer(CentennialContent.MUOGRAPHY_ENTITY.get(), InstrumentDisplay.inspect(MuographyScannerRenderer::new));
        event.registerBlockEntityRenderer(CentennialContent.TRITIUM_PLANT_ENTITY.get(), InstrumentDisplay.inspect(TritiumFuelPlantRenderer::new));
        event.registerBlockEntityRenderer(HistoryContent.OKLO_ENTITY.get(), InstrumentDisplay.inspect(OkloNaturalReactorRenderer::new));
        event.registerBlockEntityRenderer(HistoryContent.CP1_ENTITY.get(), InstrumentDisplay.inspect(ChicagoPileRenderer::new));
        event.registerBlockEntityRenderer(HistoryContent.AMS_ENTITY.get(), InstrumentDisplay.inspect(AmsSpectrometerRenderer::new));
        event.registerBlockEntityRenderer(PrecisionContent.SANS_ENTITY.get(), InstrumentDisplay.inspect(NeutronOpticsRenderer::new));
        event.registerBlockEntityRenderer(PrecisionContent.UCN_ENTITY.get(), InstrumentDisplay.inspect(UltracoldNeutronRenderer::new));
        event.registerBlockEntityRenderer(PrecisionContent.MUON_G2_ENTITY.get(), InstrumentDisplay.inspect(MuonG2RingRenderer::new));
        event.registerBlockEntityRenderer(CosmosContent.ANTIMATTER_ENTITY.get(), InstrumentDisplay.inspect(AntimatterTrapRenderer::new));
        event.registerBlockEntityRenderer(CosmosContent.GW_KILONOVA_ENTITY.get(), InstrumentDisplay.inspect(GwKilonovaRenderer::new));
        event.registerBlockEntityRenderer(CosmosContent.SOLAR_CORE_ENTITY.get(), InstrumentDisplay.inspect(SolarCoreRenderer::new));
        event.registerBlockEntityRenderer(EngFrontierContent.MEDICAL_CYCLOTRON_ENTITY.get(), InstrumentDisplay.inspect(MedicalCyclotronRenderer::new));
        event.registerBlockEntityRenderer(EngFrontierContent.MSR_CHEMISTRY_ENTITY.get(), InstrumentDisplay.inspect(MsrChemistryRenderer::new));
        event.registerBlockEntityRenderer(EngFrontierContent.DIVERTOR_PLASMA_ENTITY.get(), InstrumentDisplay.inspect(DivertorPlasmaRenderer::new));
        event.registerBlockEntityRenderer(Grand20Content.DOUBLE_BETA_ENTITY.get(), InstrumentDisplay.inspect(DoubleBetaRenderer::new));
        event.registerBlockEntityRenderer(Grand20Content.NEP_THRUSTER_ENTITY.get(), InstrumentDisplay.inspect(NepThrusterRenderer::new));
        event.registerBlockEntityRenderer(Grand20Content.DISRUPTION_SPI_ENTITY.get(), InstrumentDisplay.inspect(DisruptionSpiRenderer::new));
        event.registerBlockEntityRenderer(QuantumBioContent.MRI_NMR_ENTITY.get(), InstrumentDisplay.inspect(NuclearMriRenderer::new));
        event.registerBlockEntityRenderer(QuantumBioContent.RADIOBIOLOGY_ENTITY.get(), InstrumentDisplay.inspect(RadiobiologyLabRenderer::new));
        event.registerBlockEntityRenderer(QuantumBioContent.NUCLEAR_CLOCK_ENTITY.get(), InstrumentDisplay.inspect(ThoriumClockRenderer::new));
        event.registerBlockEntityRenderer(Civ22Content.HEAVY_WATER_ENTITY.get(), InstrumentDisplay.inspect(HeavyWaterTowerRenderer::new));
        event.registerBlockEntityRenderer(Civ22Content.ANEUTRONIC_FRC_ENTITY.get(), InstrumentDisplay.inspect(AneutronicFrcRenderer::new));
        event.registerBlockEntityRenderer(Civ22Content.COGENERATION_ENTITY.get(), InstrumentDisplay.inspect(NuclearCogenerationRenderer::new));
        event.registerBlockEntityRenderer(ColliderContent.ENTITY.get(), ColliderRingRenderer::new);
        event.registerBlockEntityRenderer(PlantContent.REACTOR_ENTITY.get(), PlantVesselRenderer::new);
        event.registerBlockEntityRenderer(com.nucleolab.engineering.Engineering.WORKS.get(),WorksRenderer::new);
        event.registerBlockEntityRenderer(com.nucleolab.xfel.Xfel.SCREEN.get(),PulseRenderer::new);
        event.registerBlockEntityRenderer(com.nucleolab.orbital.Orbit.SIGNAL.get(),OrbitRenderer::new);
        event.registerBlockEntityRenderer(com.nucleolab.museum.Museum.CABINET.get(),CabinetRenderer::new);
        event.registerBlockEntityRenderer(com.nucleolab.hv.HighVoltage.UNIT.get(),TransmissionRenderer::new);
        event.registerBlockEntityRenderer(PlantContent.CRDM_ENTITY.get(), CrdmRenderer::new);
        event.registerBlockEntityRenderer(PlantContent.PIPE_ENTITY.get(), CoolantPipeRenderer::new);
        event.registerBlockEntityRenderer(PlantContent.PUMP_ENTITY.get(), CoolantPumpRenderer::new);
        event.registerBlockEntityRenderer(PlantContent.PRESSURIZER_ENTITY.get(), PressurizerRenderer::new);
        event.registerBlockEntityRenderer(PlantContent.FREEZE_PLUG_ENTITY.get(), FreezePlugRenderer::new);
        event.registerBlockEntityRenderer(FuelContent.CENTRIFUGE_ENTITY.get(),ctx->new ShaftArt.Drum());
        event.registerBlockEntityRenderer(com.nucleolab.oncology.Clinic.UNIT.get(),ctx->ShaftArt::exhaust);
        event.registerBlockEntityRenderer(com.nucleolab.power.PowerContent.TURBINE_ENTITY.get(),ctx->ShaftArt::small);
        event.registerBlockEntityRenderer(PlantContent.TURBINE_ENTITY.get(), GiantTurbineRenderer::new);
        event.registerBlockEntityRenderer(PlantContent.CONDENSER_ENTITY.get(), CoolingTowerRenderer::new);
    }

    @SubscribeEvent
    public static void keys(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
        event.register(ProcessScreen.LOOKUP);
        event.register(QuestScreen.OPEN_KEY);
        event.register(RecipeGuideScreen.OPEN_KEY);
        Projection.register(event);
    }

    @SubscribeEvent
    public static void layers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(NucleoLab.id("radiation"), RadiationHud::draw);
        event.registerAboveAll(NucleoLab.id("traverse"), ExpeditionHud::draw);
        event.registerAboveAll(NucleoLab.id("telemetry"), TelemetryHud::draw);
        event.registerAboveAll(NucleoLab.id("projection"), Projection::hud);
    }
}
