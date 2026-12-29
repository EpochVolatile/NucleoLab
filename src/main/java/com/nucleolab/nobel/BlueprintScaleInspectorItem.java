package com.nucleolab.nobel;

import com.nucleolab.accelerator.RadiotherapyBlockEntity;
import com.nucleolab.accelerator.RingAcceleratorBlockEntity;
import com.nucleolab.accelerator.TandemLinacBlockEntity;
import com.nucleolab.advancedeng.ContainmentSafetyBlockEntity;
import com.nucleolab.advancedeng.FuelCascadePurexBlockEntity;
import com.nucleolab.applied.IndustrialIrradiatorBlockEntity;
import com.nucleolab.applied.SpaceRtgBayBlockEntity;
import com.nucleolab.centennial.MuographyScannerBlockEntity;
import com.nucleolab.centennial.TritiumFuelPlantBlockEntity;
import com.nucleolab.frontier.AdsTransmutationBlockEntity;
import com.nucleolab.frontier.MonumentalScanner;
import com.nucleolab.frontier.NuclearRocketBlockEntity;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.history.AmsSpectrometerBlockEntity;
import com.nucleolab.history.ChicagoPileBlockEntity;
import com.nucleolab.history.OkloNaturalReactorBlockEntity;
import com.nucleolab.precision.MuonG2RingBlockEntity;
import com.nucleolab.precision.NeutronOpticsBlockEntity;
import com.nucleolab.precision.UltracoldNeutronBlockEntity;
import com.nucleolab.cosmos.AntimatterTrapBlockEntity;
import com.nucleolab.cosmos.GwKilonovaBlockEntity;
import com.nucleolab.cosmos.SolarCoreBlockEntity;
import com.nucleolab.engfrontier.DivertorPlasmaBlockEntity;
import com.nucleolab.engfrontier.MedicalCyclotronBlockEntity;
import com.nucleolab.engfrontier.MsrChemistryBlockEntity;
import com.nucleolab.grand20.DisruptionSpiBlockEntity;
import com.nucleolab.grand20.DoubleBetaBlockEntity;
import com.nucleolab.grand20.NepThrusterBlockEntity;
import com.nucleolab.quantumbio.NuclearMriBlockEntity;
import com.nucleolab.quantumbio.RadiobiologyLabBlockEntity;
import com.nucleolab.quantumbio.ThoriumClockBlockEntity;
import com.nucleolab.civ22.AneutronicFrcBlockEntity;
import com.nucleolab.civ22.HeavyWaterTowerBlockEntity;
import com.nucleolab.civ22.NuclearCogenerationBlockEntity;
import com.nucleolab.medicine.PetCtScannerBlockEntity;
import com.nucleolab.megascience.DeepUndergroundBlockEntity;
import com.nucleolab.megascience.OnionColliderBlockEntity;
import com.nucleolab.megascience.SpallationSourceBlockEntity;
import com.nucleolab.megascience.SynchrotronLightBlockEntity;
import com.nucleolab.metrology.NeutronCalibrationBlockEntity;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.quantum.PenningTrapBlockEntity;
import com.nucleolab.quantum.WuParityBlockEntity;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Survival 1:1 Monumental Blueprint & Scale Inspector Tool (12.0.0+):
 * Right-click a monumental console in the world to run a live chunk-safe
 * MonumentalScanner audit reporting exact structural blocks, matched subsystems & 1:1 scale bonus!
 */
public final class BlueprintScaleInspectorItem extends Item {
    public BlueprintScaleInspectorItem() {
        super(new Properties().stacksTo(1));
    }

    public static MonumentalKind kindFor(BlockEntity be) {
        if (be instanceof OnionColliderBlockEntity) return MonumentalKind.ONION_COLLIDER_1TO1;
        if (be instanceof ContainmentSafetyBlockEntity) return MonumentalKind.CONTAINMENT_DOME_1TO1;
        if (be instanceof RadiotherapyBlockEntity) return MonumentalKind.PROTON_GANTRY_1TO1;
        if (be instanceof RingAcceleratorBlockEntity || be instanceof TandemLinacBlockEntity) return MonumentalKind.LINAC_RING_1TO1;
        if (be instanceof DeepUndergroundBlockEntity) return MonumentalKind.JUNO_SPHERE_1TO1;
        if (be instanceof FuelCascadePurexBlockEntity) return MonumentalKind.FUEL_CASCADE_1TO1;
        if (be instanceof NuclearRocketBlockEntity) return MonumentalKind.NTR_ROCKET_STAND_1TO1;
        if (be instanceof AdsTransmutationBlockEntity) return MonumentalKind.ADS_CORE_1TO1;
        if (be instanceof SpallationSourceBlockEntity) return MonumentalKind.CSNS_SPALLATION_1TO1;
        if (be instanceof SynchrotronLightBlockEntity) return MonumentalKind.SSRF_UNDULATOR_1TO1;
        if (be instanceof NeutronCalibrationBlockEntity) return MonumentalKind.METROLOGY_HALL_1TO1;
        if (be instanceof PetCtScannerBlockEntity) return MonumentalKind.PET_CT_SUITE_1TO1;
        if (be instanceof BubbleChamberBlockEntity) return MonumentalKind.BUBBLE_CHAMBER_1TO1;
        if (be instanceof SolarNeutrinoBlockEntity) return MonumentalKind.SUPER_K_TANK_1TO1;
        if (be instanceof MossbauerTowerBlockEntity) return MonumentalKind.POUND_REBKA_TOWER_1TO1;
        if (be instanceof PenningTrapBlockEntity) return MonumentalKind.PENNING_TRAP_1TO1;
        if (be instanceof WuParityBlockEntity) return MonumentalKind.WU_CRYOSTAT_1TO1;
        if (be instanceof IndustrialIrradiatorBlockEntity) return MonumentalKind.GAMMA_BUNKER_1TO1;
        if (be instanceof SpaceRtgBayBlockEntity) return MonumentalKind.MMRTG_CHAMBER_1TO1;
        if (be instanceof MuographyScannerBlockEntity) return MonumentalKind.MUOGRAPHY_TELESCOPE_1TO1;
        if (be instanceof TritiumFuelPlantBlockEntity) return MonumentalKind.TRITIUM_TOWER_1TO1;
        if (be instanceof OkloNaturalReactorBlockEntity) return MonumentalKind.OKLO_REACTOR_1TO1;
        if (be instanceof ChicagoPileBlockEntity) return MonumentalKind.CP1_PILE_1TO1;
        if (be instanceof AmsSpectrometerBlockEntity) return MonumentalKind.AMS_FACILITY_1TO1;
        if (be instanceof NeutronOpticsBlockEntity) return MonumentalKind.NEUTRON_SANS_1TO1;
        if (be instanceof UltracoldNeutronBlockEntity) return MonumentalKind.UCN_BOTTLE_1TO1;
        if (be instanceof MuonG2RingBlockEntity) return MonumentalKind.MUON_G2_RING_1TO1;
        if (be instanceof AntimatterTrapBlockEntity) return MonumentalKind.ALPHA_G_TOWER_1TO1;
        if (be instanceof GwKilonovaBlockEntity) return MonumentalKind.LIGO_KILONOVA_1TO1;
        if (be instanceof SolarCoreBlockEntity) return MonumentalKind.SOLAR_CORE_1TO1;
        if (be instanceof MedicalCyclotronBlockEntity) return MonumentalKind.MEDICAL_CYCLOTRON_1TO1;
        if (be instanceof MsrChemistryBlockEntity) return MonumentalKind.MSR_CHEMISTRY_LOOP_1TO1;
        if (be instanceof DivertorPlasmaBlockEntity) return MonumentalKind.DIVERTOR_TESTBED_1TO1;
        if (be instanceof DoubleBetaBlockEntity) return MonumentalKind.LEGEND_GE76_1TO1;
        if (be instanceof NepThrusterBlockEntity) return MonumentalKind.NEP_THRUSTER_BAY_1TO1;
        if (be instanceof DisruptionSpiBlockEntity) return MonumentalKind.SPI_MITIGATOR_1TO1;
        if (be instanceof NuclearMriBlockEntity) return MonumentalKind.MRI_3T_SUITE_1TO1;
        if (be instanceof RadiobiologyLabBlockEntity) return MonumentalKind.RADIOBIOLOGY_LAB_1TO1;
        if (be instanceof ThoriumClockBlockEntity) return MonumentalKind.TH229_NUCLEAR_CLOCK_1TO1;
        if (be instanceof HeavyWaterTowerBlockEntity) return MonumentalKind.HEAVY_WATER_TOWER_1TO1;
        if (be instanceof AneutronicFrcBlockEntity) return MonumentalKind.ANEUTRONIC_FRC_1TO1;
        if (be instanceof NuclearCogenerationBlockEntity) return MonumentalKind.NUCLEAR_DESALINATION_1TO1;
        return null;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        var level = ctx.getLevel();
        var player = ctx.getPlayer();
        if (level.isClientSide || player == null) return InteractionResult.sidedSuccess(level.isClientSide);
        var kind = kindFor(level.getBlockEntity(ctx.getClickedPos()));
        if (kind == null) {
            player.displayClientMessage(Component.translatable("nobel12.nucleolab.inspector.not_monumental"), true);
            return InteractionResult.PASS;
        }
        var match = MonumentalScanner.locate(level, ctx.getClickedPos(), kind);
        var scan = match.summary();
        var plan = match.physical() || (!scan.fullOneToOneScale()
                && MonumentalScanner.physicalFacing(level,ctx.getClickedPos()) != null)
                ? MonumentalScanner.planAt(level,ctx.getClickedPos(),kind) : null;
        if (scan.fullOneToOneScale() && player instanceof ServerPlayer sp) {
            GuideProgress.awardAchievement(sp, NuclearAchievement.ARCHITECT_SCALE_INSPECTOR);
            GuideProgress.observeCentennial(sp, 5);
            GuideProgress.recordInspection(sp, kind);
            var reference=com.nucleolab.machine.ScaleReference.instrument(kind);
            if(reference!=null)sp.displayClientMessage(com.nucleolab.machine.ScaleReference.label(reference),false);
        }
        int width=plan==null?kind.widthM:plan.width();
        int height=plan==null?kind.heightM:plan.height();
        int depth=plan==null?kind.depthM:plan.depth();
        if(match.cutaway(kind)&&com.nucleolab.machine.ScaleReference.instrument(kind)!=null){
            var drawing=com.nucleolab.frontier.ClassroomLayout.exhibit(kind);
            var xs=new java.util.IntSummaryStatistics();
            var ys=new java.util.IntSummaryStatistics();
            var zs=new java.util.IntSummaryStatistics();
            drawing.blocks().forEach((p,s)->{
                if(!s.isAir()){
                    xs.accept(p.getX());
                    ys.accept(p.getY());
                    zs.accept(p.getZ());
                }
            });
            width=xs.getMax()-xs.getMin()+1;
            height=ys.getMax()-ys.getMin()+1;
            depth=zs.getMax()-zs.getMin()+1;
        }
        player.displayClientMessage(Component.translatable(
                scan.fullOneToOneScale() ? "nobel12.nucleolab.inspector.full_ok" : "nobel12.nucleolab.inspector.partial",
                kind.id,width,height,depth,
                scan.structuralBlocksFound(), scan.subsystemsMatched(), kind.requiredSubsystems,
                String.format("%.2f", scan.precisionBonusMultiplier())), false);
        if (!scan.fullOneToOneScale()) {
            var facing = plan == null ? player.getDirection() : MonumentalScanner.physicalFacing(level,ctx.getClickedPos());
            var gap = MonumentalScanner.nextPart(level, ctx.getClickedPos(), kind, facing);
            if (gap != null) {
                player.displayClientMessage(Component.translatable("nucleolab.build.next",
                        Component.translatable("nucleolab.build." + facing.getName()), gap.layer(),
                        gap.expected().getName(), gap.sameType(), gap.pos().getX(), gap.pos().getY(), gap.pos().getZ(),
                        gap.remaining()), false);
                if (!gap.loaded()) player.displayClientMessage(Component.translatable("nucleolab.build.unloaded"), false);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        tips.add(Component.translatable("nobel12.nucleolab.inspector.tip").withStyle(ChatFormatting.AQUA));
        tips.add(Component.translatable("nucleolab.scale.tip").withStyle(ChatFormatting.GRAY));
        tips.add(Component.translatable("nucleolab.scale.direction").withStyle(ChatFormatting.GRAY));
    }
}
