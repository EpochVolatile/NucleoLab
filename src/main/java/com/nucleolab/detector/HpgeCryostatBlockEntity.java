package com.nucleolab.detector;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.HpgeDetectorSimulator;
import com.nucleolab.physics.detector.HpgeDetectorSimulator.HpgeResult;
import com.nucleolab.sample.SampleContent;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * 77 K Liquid-Nitrogen Cooled HPGe Semiconductor Gamma Spectrometer Controller.
 * - Slot 0: Liquid Nitrogen Canister (liquid_nitrogen_canister -> fills 4000 mB LN2 Dewar!)
 * - Slot 1: Radioactive Sample (NuclideSampleItem — e.g. U-235 185.7 keV or Ra-226 186.2 keV!)
 * - Slot 2: Blank SpectrumDataCardItem (optional input)
 * - Slot 3: Exported filled SpectrumDataCardItem (output)
 */
public final class HpgeCryostatBlockEntity extends LabMachine {
    public static final int MAX_LN2_MB = 4000;
    public static final List<String> STATUS = List.of(
            "ready_77k", "cooling", "warm_interlock", "vacuum_lost",
            "need_dewar", "need_head", "cavity_blocked", "unloaded"
    );

    private final FluidTank ln2Tank = new FluidTank(MAX_LN2_MB, HpgeCryostatBlockEntity::isLn2Fluid);
    private HpgeCryostatScanner.ScanResult scan = new HpgeCryostatScanner.ScanResult(false, false, "need_dewar", BlockPos.ZERO);
    private double crystalTempK = 295.0;
    private int ln2LevelMb;
    private boolean hvBiasEnabled;
    private boolean vacuumIntact = true;
    private HpgeDetectorSimulator.HpgeCrystalType crystalType = HpgeDetectorSimulator.HpgeCrystalType.P_TYPE_COAXIAL;
    private HpgeDetectorSimulator.HpgeCryoMode cryoMode = HpgeDetectorSimulator.HpgeCryoMode.LN2_DEWAR_77K;
    private String lastIdentified = "";

    // Client-synced visual state for 3D HpgeCryostatRenderer
    private boolean visualValid;
    private boolean visualCold;
    private boolean visualHvActive;

    HpgeCryostatBlockEntity(BlockPos pos, BlockState state) {
        super(HPGE_ENTITY.get(), pos, state, HPGE_MENU);
    }

    public Direction front() { return getBlockState().getValue(HpgeCryostatBlock.FACING); }
    public IFluidHandler ln2Tank() { return ln2Tank; }
    public HpgeCryostatScanner.ScanResult scanResult() { return scan; }
    public double crystalTempK() { return crystalTempK; }
    public int ln2LevelMb() { return ln2LevelMb; }
    public boolean hvBiasEnabled() { return hvBiasEnabled; }
    public boolean vacuumIntact() { return vacuumIntact; }
    public HpgeDetectorSimulator.HpgeCrystalType crystalType() { return crystalType; }
    public HpgeDetectorSimulator.HpgeCryoMode cryoMode() { return cryoMode; }
    public String lastIdentified() { return lastIdentified; }

    public void setVacuumIntact(boolean intact) {
        vacuumIntact = intact;
        if (!intact) {
            hvBiasEnabled = false;
            crystalTempK = Math.max(crystalTempK, 220.0);
        }
        syncVisuals();
        setChanged();
    }

    public void configureCryostat(HpgeDetectorSimulator.HpgeCrystalType type,
                                  HpgeDetectorSimulator.HpgeCryoMode mode, boolean vac) {
        crystalType = type;
        cryoMode = mode;
        vacuumIntact = vac;
        if (!vac) hvBiasEnabled = false;
        syncVisuals();
        setChanged();
    }

    public HpgeDetectorSimulator.HpgeDewarConfig dewarConfig() {
        return new HpgeDetectorSimulator.HpgeDewarConfig(crystalType, cryoMode, vacuumIntact, true, true);
    }
    public boolean visualValid() { return visualValid; }
    public boolean visualCold() { return visualCold; }
    public boolean visualHvActive() { return visualHvActive; }

    public int comparatorLevel() {
        if (!scan.valid()) return 0;
        if (crystalTempK > HpgeDetectorSimulator.MAX_OPERATING_TEMP_K) return 2;
        if (!hvBiasEnabled) return 8;
        return lastIdentified.isEmpty() ? 11 : 15;
    }

    public HpgeCryostatScanner.ScanResult inspect() {
        if (level instanceof ServerLevel server) {
            scan = HpgeCryostatScanner.scan(server, worldPosition, front());
            if (!scan.valid() && !"unloaded".equals(scan.fault()) && hvBiasEnabled) {
                hvBiasEnabled = false;
                syncVisuals();
                setChanged();
            }
        }
        return scan;
    }

    public void primeCryo77K(int ln2Mb, boolean engageHv) {
        ln2LevelMb = Math.max(0, Math.min(MAX_LN2_MB, ln2Mb));
        crystalTempK = ln2LevelMb > 0 ? HpgeDetectorSimulator.LN2_TEMP_K : 295.0;
        hvBiasEnabled = engageHv && crystalTempK <= HpgeDetectorSimulator.MAX_OPERATING_TEMP_K;
        inspect();
        syncVisuals();
        setChanged();
    }

    public HpgeResult acquireSpectrum() {
        var sampleComp = sample(1);
        Map<String, Double> comp = sampleComp != null ? sampleComp.composition() : Map.of();
        return HpgeDetectorSimulator.simulate(crystalTempK, hvBiasEnabled && scan.valid(),
                scan.leadShielded(), dewarConfig(), comp, flightHead());
    }

    private boolean flightHead(){
        var p=scan.dewarPos().above();
        return scan.valid() && level!=null && level.isLoaded(p)
                && level.getBlockState(p).is(com.nucleolab.orbital.Orbit.HEAD.get());
    }

    public String identifyAndExport(ServerPlayer player) {
        // The head may have been swapped since the last periodic scan. Recheck
        // before touching a report card, even in the same tick as removal.
        inspect();
        var res = acquireSpectrum();
        if (!res.hvBiasEngaged() || res.identifiedNuclideId().isEmpty()) {
            lastIdentified = "";
            return "";
        }
        lastIdentified = res.identifiedNuclideId();
        var sampleStack = stack(1);
        var sampleComp = sample(1);
        if (sampleComp != null && !sampleComp.identified() && lastIdentified.equals(sampleComp.primaryNuclideId())) {
            var idComp = sampleComp.identify();
            sampleStack.set(SampleContent.COMPONENT.get(), idComp);
            if (player != null) GuideProgress.identified(player, idComp);
        }
        if (player != null) {
            if (res.hvBiasEngaged()) GuideProgress.observeHpgeMeasurement(player, true, res.doubletResolved());
            if ("au198".equals(lastIdentified)) {
                GuideProgress.observeHpgeAu198(player);
            }
        }
        if (stack(2).is(SPECTRUM_DATA_CARD.get()) && stack(3).isEmpty()) {
            double pk = res.peaks().isEmpty() ? 0.0 : res.peaks().get(0).energyKeV();
            var report = new SpectrumReportComponent(
                    DetectorArchetype.HPGE_SEMICONDUCTOR.id,
                    flightHead()?"orbit_jfet_77k":"cryo_jfet_77k",
                    true,
                    res.fwhmPercentAt662(),
                    lastIdentified,
                    pk,
                    true
            );
            items.extractItem(2, 1, false);
            items.setStackInSlot(3, SpectrumDataCardItem.of(report));
        }
        syncVisuals();
        setChanged();
        return lastIdentified;
    }

    private boolean firstStructureCheck = true;

    @Override protected void tick(ServerLevel level) {
        // An unfinished instrument may stand idle indefinitely. Manual inspection still refreshes immediately.
        if (firstStructureCheck || level.getGameTime() % 20 == 0
                || scan.valid() && hvBiasEnabled && !HpgeCryostatScanner.headPresent(level,scan.dewarPos().above())) {
            firstStructureCheck = false;
            inspect();
        }
        // Refill Dewar from liquid_nitrogen_canister in slot 0 or external fluid tank
        if (stack(0).is(LIQUID_NITROGEN_CANISTER.get()) && ln2LevelMb <= MAX_LN2_MB - 1000) {
            items.extractItem(0, 1, false);
            ln2LevelMb = Math.min(MAX_LN2_MB, ln2LevelMb + 1000);
            setChanged();
        }
        if (ln2Tank.getFluidAmount() > 0 && ln2LevelMb < MAX_LN2_MB) {
            int moved = Math.min(200, Math.min(ln2Tank.getFluidAmount(), MAX_LN2_MB - ln2LevelMb));
            ln2Tank.drain(moved, IFluidHandler.FluidAction.EXECUTE);
            ln2LevelMb += moved;
            setChanged();
        }

        // Thermal dynamics: Dewar vacuum breach causes rapid frost warming; LN2 cools to 77.4 K; Electrocooler to 95 K
        double prevT = crystalTempK;
        if (!vacuumIntact) {
            crystalTempK = Math.min(295.0, crystalTempK + 6.5);
        } else if (scan.valid() && cryoMode == HpgeDetectorSimulator.HpgeCryoMode.ELECTROCOOLER_95K) {
            crystalTempK = Math.max(cryoMode.targetTempK, crystalTempK - 3.5);
        } else if (scan.valid() && ln2LevelMb > 0) {
            crystalTempK = Math.max(HpgeDetectorSimulator.LN2_TEMP_K, crystalTempK - 4.5);
            if (level.getGameTime() % 200 == 0) ln2LevelMb = Math.max(0, ln2LevelMb - 1);
        } else {
            crystalTempK = Math.min(295.0, crystalTempK + 2.5);
        }
        // Automatic thermal/vacuum HV interlock trip above 105 K or on vacuum breach!
        if (hvBiasEnabled && (!vacuumIntact || crystalTempK > HpgeDetectorSimulator.MAX_OPERATING_TEMP_K)) {
            hvBiasEnabled = false;
            syncVisuals();
            setChanged();
        } else if (Math.abs(prevT - crystalTempK) > 2.0 && level.getGameTime() % 10 == 0) {
            syncVisuals();
        }
    }

    @Override protected void observe(ServerPlayer player) {
        if (scan.valid() && hvBiasEnabled && crystalTempK <= HpgeDetectorSimulator.MAX_OPERATING_TEMP_K) {
            var res = acquireSpectrum();
            if (res.hvBiasEngaged()) GuideProgress.observeHpgeMeasurement(player, true, res.doubletResolved());
        }
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        return switch (button) {
            case 0 -> {
                if (!inspect().valid() || !vacuumIntact || crystalTempK > HpgeDetectorSimulator.MAX_OPERATING_TEMP_K) yield false;
                hvBiasEnabled = !hvBiasEnabled;
                syncVisuals();
                setChanged();
                yield true;
            }
            case 1 -> { identifyAndExport(player); yield true; }
            case 2 -> {
                crystalType = crystalType == HpgeDetectorSimulator.HpgeCrystalType.P_TYPE_COAXIAL
                        ? HpgeDetectorSimulator.HpgeCrystalType.N_TYPE_THIN_WINDOW
                        : HpgeDetectorSimulator.HpgeCrystalType.P_TYPE_COAXIAL;
                setChanged();
                yield true;
            }
            case 3 -> {
                cryoMode = cryoMode == HpgeDetectorSimulator.HpgeCryoMode.LN2_DEWAR_77K
                        ? HpgeDetectorSimulator.HpgeCryoMode.ELECTROCOOLER_95K
                        : HpgeDetectorSimulator.HpgeCryoMode.LN2_DEWAR_77K;
                setChanged();
                yield true;
            }
            case 4 -> {
                setVacuumIntact(!vacuumIntact);
                yield true;
            }
            default -> false;
        };
    }

    private String statusCode() {
        if (!scan.valid()) return scan.fault();
        if (!vacuumIntact) return "vacuum_lost";
        if (crystalTempK <= HpgeDetectorSimulator.MAX_OPERATING_TEMP_K) return "ready_77k";
        return (ln2LevelMb > 0 || cryoMode == HpgeDetectorSimulator.HpgeCryoMode.ELECTROCOOLER_95K)
                ? "cooling" : "warm_interlock";
    }

    @Override protected int reading(int index) {
        return switch (index) {
            case 0 -> (int) Math.round(crystalTempK * 10.0);
            case 1 -> ln2LevelMb;
            case 2 -> hvBiasEnabled ? 1 : 0;
            case 3 -> scan.valid() ? 1 : 0;
            case 4 -> scan.leadShielded() ? 1 : 0;
            case 5 -> STATUS.indexOf(statusCode());
            case 6 -> vacuumIntact ? 1 : 0;
            case 7 -> crystalType.ordinal();
            case 8 -> cryoMode.ordinal();
            case 9 -> flightHead() ? 1 : 0;
            default -> 0;
        };
    }

    private void syncVisuals() {
        visualValid = scan.valid();
        visualCold = crystalTempK <= HpgeDetectorSimulator.MAX_OPERATING_TEMP_K;
        visualHvActive = visualValid && visualCold && hvBiasEnabled;
        if (level instanceof ServerLevel server) {
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = super.getUpdateTag(registries);
        tag.putBoolean("vv", visualValid);
        tag.putBoolean("vc", visualCold);
        tag.putBoolean("vh", visualHvActive);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        tag=com.nucleolab.server.SavedValues.finiteReadings(tag);
        super.loadAdditional(tag, registries);
        if (tag.contains("tempK")) crystalTempK = tag.getDouble("tempK");
        ln2LevelMb = tag.getInt("ln2");
        hvBiasEnabled = tag.getBoolean("hv");
        if (tag.contains("vac")) vacuumIntact = tag.getBoolean("vac");
        if (tag.contains("ctype")) crystalType = HpgeDetectorSimulator.HpgeCrystalType.byId(tag.getString("ctype"));
        if (tag.contains("cmode")) cryoMode = HpgeDetectorSimulator.HpgeCryoMode.byId(tag.getString("cmode"));
        lastIdentified = tag.getString("lastId");
        if (tag.contains("tank")) ln2Tank.readFromNBT(registries, tag.getCompound("tank"));
        visualValid = tag.getBoolean("vv");
        visualCold = tag.getBoolean("vc");
        visualHvActive = tag.getBoolean("vh");
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("tempK", crystalTempK);
        tag.putInt("ln2", ln2LevelMb);
        tag.putBoolean("hv", hvBiasEnabled);
        tag.putBoolean("vac", vacuumIntact);
        tag.putString("ctype", crystalType.id);
        tag.putString("cmode", cryoMode.id);
        tag.putString("lastId", lastIdentified);
        tag.put("tank", ln2Tank.writeToNBT(registries, new CompoundTag()));
        tag.putBoolean("vv", visualValid);
        tag.putBoolean("vc", visualCold);
        tag.putBoolean("vh", visualHvActive);
    }

    private static boolean isLn2Fluid(FluidStack stack) {
        if (stack.isEmpty()) return false;
        String path = BuiltInRegistries.FLUID.getKey(stack.getFluid()).getPath();
        return path.contains("nitrogen") || path.contains("ln2") || path.contains("cryo");
    }
}
