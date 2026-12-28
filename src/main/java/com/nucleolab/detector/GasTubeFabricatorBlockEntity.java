package com.nucleolab.detector;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.GasDetectorSimulator.GasFillType;
import com.nucleolab.physics.detector.GasDetectorSimulator.WiringScheme;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * Cleanroom Gas-Filled Detector Fabrication, Anode Tensioning, Vacuum Bakeout & Gas-Filling Station.
 * - Slot 0: Cathode shell (graphite_cathode_shell for Ion Chamber, polished_metal_cylinder for Proportional/G-M)
 * - Slot 1: Anode wire / window (tungsten_anode_wire or mica_entrance_window)
 * - Slot 2: Ceramic-metal feedthrough insulator (optional; omitting causes insulation creepage!)
 * - Slot 3: Guard Ring assembly (optional; critical for Ionization Chamber fA dark current!)
 * - Slot 4: Working gas cylinder (inert_gas_cylinder, p10_gas_cylinder, halogen_quench_gas, organic_quench_gas)
 * - Slot 5: Finished GasDetectorItem output
 */
public final class GasTubeFabricatorBlockEntity extends LabMachine {
    public static final List<DetectorArchetype> TARGETS = List.of(
            DetectorArchetype.IONIZATION_CHAMBER,
            DetectorArchetype.PROPORTIONAL_COUNTER,
            DetectorArchetype.GEIGER_MULLER
    );

    private final FluidTank gasTank = new FluidTank(4000, GasTubeFabricatorBlockEntity::isWorkingGasFluid);
    private int targetIndex;
    private boolean polishElectrodes = true;
    private int anodeCenterPercent = 98;
    private boolean vacuumBakeout = true;
    private boolean leakCheck = true;
    private int p10MethanePercent = 10;

    GasTubeFabricatorBlockEntity(BlockPos pos, BlockState state) {
        super(GAS_FABRICATOR_ENTITY.get(), pos, state, GAS_FABRICATOR_MENU);
    }

    public IFluidHandler gasTank() { return gasTank; }
    public DetectorArchetype target() { return TARGETS.get(Math.floorMod(targetIndex, TARGETS.size())); }

    public void configure(DetectorArchetype arch, boolean polish, int centeringPct,
                          boolean bakeout, boolean leakOk, int ch4Pct) {
        int idx = TARGETS.indexOf(arch);
        if (idx >= 0) targetIndex = idx;
        polishElectrodes = polish;
        anodeCenterPercent = Math.max(40, Math.min(100, centeringPct));
        vacuumBakeout = bakeout;
        leakCheck = leakOk;
        p10MethanePercent = Math.max(2, Math.min(24, ch4Pct));
        setChanged();
    }

    private GasFillType detectedGasFill() {
        if (stack(4).is(P10_GAS_CYLINDER.get())) return GasFillType.P10_AR_CH4;
        if (stack(4).is(HALOGEN_QUENCH_GAS.get())) return GasFillType.AR_HALOGEN;
        if (stack(4).is(ORGANIC_QUENCH_GAS.get())) return GasFillType.AR_ORGANIC;
        if (stack(4).is(INERT_GAS_CYLINDER.get()) || gasTank.getFluidAmount() >= 250) return GasFillType.DRY_AIR_ARGON;
        return GasFillType.DRY_AIR_ARGON;
    }

    private boolean hasGasSupply() {
        return !stack(4).isEmpty() || gasTank.getFluidAmount() >= 250;
    }

    public boolean fabricateNow(ServerPlayer player) {
        if (stack(0).isEmpty() || stack(1).isEmpty() || !stack(5).isEmpty()) return false;
        var arch = target();
        var fill = detectedGasFill();
        boolean hasInsulator = stack(2).is(CERAMIC_FEEDTHROUGH.get());
        boolean hasGuard = stack(3).is(GUARD_RING_ASSEMBLY.get());
        boolean gasPresent = hasGasSupply();

        items.extractItem(0, 1, false);
        items.extractItem(1, 1, false);
        if (hasInsulator) items.extractItem(2, 1, false);
        if (hasGuard) items.extractItem(3, 1, false);
        if (!stack(4).isEmpty()) items.extractItem(4, 1, false);
        else if (gasTank.getFluidAmount() >= 250) gasTank.drain(250, IFluidHandler.FluidAction.EXECUTE);

        String defaultWiring = arch == DetectorArchetype.IONIZATION_CHAMBER
                ? WiringScheme.ELECTROMETER_DC.id : WiringScheme.SCHEME_A_ANODE_POS_HV.id;
        var comp = new GasDetectorComponent(
                arch.id,
                polishElectrodes,
                anodeCenterPercent / 100.0,
                hasGuard,
                hasInsulator,
                vacuumBakeout && gasPresent,
                leakCheck && gasPresent,
                fill.id,
                fill == GasFillType.P10_AR_CH4 ? p10MethanePercent : 0.0,
                1.0,
                false, 0.0, defaultWiring, 0.0, 0.0
        );
        items.setStackInSlot(5, GasDetectorItem.of(comp));
        if (player != null) GuideProgress.recordDetectorAtlas(player, arch);
        setChanged();
        return true;
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> { return fabricateNow(player); }
            case 1 -> targetIndex = (targetIndex + 1) % TARGETS.size();
            case 2 -> polishElectrodes = !polishElectrodes;
            case 3 -> anodeCenterPercent = Math.max(40, anodeCenterPercent - 10);
            case 4 -> anodeCenterPercent = Math.min(100, anodeCenterPercent + 10);
            case 5 -> vacuumBakeout = !vacuumBakeout;
            case 6 -> leakCheck = !leakCheck;
            case 7 -> p10MethanePercent = Math.max(2, p10MethanePercent - 2);
            case 8 -> p10MethanePercent = Math.min(24, p10MethanePercent + 2);
            default -> { return false; }
        }
        setChanged();
        return true;
    }

    @Override protected int reading(int index) {
        return switch (index) {
            case 0 -> targetIndex;
            case 1 -> polishElectrodes ? 1 : 0;
            case 2 -> anodeCenterPercent;
            case 3 -> vacuumBakeout ? 1 : 0;
            case 4 -> leakCheck ? 1 : 0;
            case 5 -> p10MethanePercent;
            case 6 -> stack(2).is(CERAMIC_FEEDTHROUGH.get()) ? 1 : 0;
            case 7 -> stack(3).is(GUARD_RING_ASSEMBLY.get()) ? 1 : 0;
            case 8 -> hasGasSupply() ? 1 : 0;
            case 9 -> (!stack(0).isEmpty() && !stack(1).isEmpty() && stack(5).isEmpty()) ? 1 : 0;
            default -> 0;
        };
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        targetIndex = tag.getInt("target");
        if (tag.contains("pol")) polishElectrodes = tag.getBoolean("pol");
        if (tag.contains("cent")) anodeCenterPercent = tag.getInt("cent");
        if (tag.contains("bake")) vacuumBakeout = tag.getBoolean("bake");
        if (tag.contains("leak")) leakCheck = tag.getBoolean("leak");
        if (tag.contains("ch4")) p10MethanePercent = tag.getInt("ch4");
        if (tag.contains("gas")) gasTank.readFromNBT(registries, tag.getCompound("gas"));
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("target", targetIndex);
        tag.putBoolean("pol", polishElectrodes);
        tag.putInt("cent", anodeCenterPercent);
        tag.putBoolean("bake", vacuumBakeout);
        tag.putBoolean("leak", leakCheck);
        tag.putInt("ch4", p10MethanePercent);
        tag.put("gas", gasTank.writeToNBT(registries, new CompoundTag()));
    }

    private static boolean isWorkingGasFluid(FluidStack stack) {
        if (stack.isEmpty()) return false;
        String path = BuiltInRegistries.FLUID.getKey(stack.getFluid()).getPath();
        return path.contains("argon") || path.contains("nitrogen") || path.contains("methane") || path.contains("inert");
    }
}
