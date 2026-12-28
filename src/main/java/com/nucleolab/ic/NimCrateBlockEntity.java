package com.nucleolab.ic;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.detector.DetectorProbeItem;
import com.nucleolab.detector.GasDetectorItem;
import com.nucleolab.detector.SemiconductorDetectorItem;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.ic.NimElectronicsSimulator;
import com.nucleolab.physics.ic.NimElectronicsSimulator.NimInput;
import com.nucleolab.physics.ic.NimElectronicsSimulator.NimMode;
import com.nucleolab.physics.ic.NimElectronicsSimulator.NimResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.ic.IcContent.*;

/**
 * Modular NIM (Nuclear Instrumentation Module) Electronics Crate:
 *  - Slot 0: NIM HV Supply Module (nim_hv_module)
 *  - Slot 1: NIM Shaping Main Amplifier Module (nim_shaping_amp_module)
 *  - Slot 2: NIM Dual Coincidence / Anti-Coincidence Veto Module (nim_coincidence_module)
 *  - Slot 3: Primary Detector (Probe / HPGe Core / Gas Tube / Semiconductor Chip)
 *  - Slot 4: Secondary Detector (Opposing LYSO for PET 511 keV Coincidence, or Plastic paddle for Cosmic Veto!)
 *  - Slot 5: Reference Source (e.g., F-18 or Na-22 positron emitter for PET Coincidence)
 */
public final class NimCrateBlockEntity extends LabMachine {
    private int modeIndex = 0; // 0=Shaping Single, 1=PET Coincidence, 2=Cosmic Veto
    private int hvSetpointV = 900;
    private int shapingTimeTenthUs = 30; // 3.0 us (range 5..120 -> 0.5..12.0 us)
    private int windowNs = 6;            // 2..100 ns
    private boolean highRateMode;        // 2,000 cps vs 45,000 cps (pile-up & PET accidentals!)

    private boolean visualHvOn;
    private boolean visualTripped;
    private boolean visualOptimal;
    private int visualMode;

    NimCrateBlockEntity(BlockPos pos, BlockState state) {
        super(NIM_CRATE_ENTITY.get(), pos, state, NIM_CRATE_MENU);
    }

    public NimMode mode() {
        var vals = NimMode.values();
        return vals[Math.floorMod(modeIndex, vals.length)];
    }

    public boolean visualHvOn() { return visualHvOn; }
    public boolean visualTripped() { return visualTripped; }
    public boolean visualOptimal() { return visualOptimal; }
    public int visualMode() { return visualMode; }

    public void configure(NimMode mode, int hvV, double tauUs, int winNs, boolean highRate) {
        modeIndex = mode.ordinal();
        hvSetpointV = Math.max(0, Math.min(2000, hvV));
        shapingTimeTenthUs = Math.max(5, Math.min(120, (int) Math.round(tauUs * 10.0)));
        windowNs = Math.max(2, Math.min(100, winNs));
        highRateMode = highRate;
        syncVisuals();
        setChanged();
    }

    public static DetectorArchetype archetypeFromStack(ItemStack s) {
        if (s.isEmpty()) return null;
        if (s.is(DetectorContent.DETECTOR_PROBE.get())) return DetectorProbeItem.data(s).archetype();
        if (s.is(DetectorContent.HPGE_CRYSTAL_CORE.get())) return DetectorArchetype.HPGE_SEMICONDUCTOR;
        if (s.is(DetectorContent.GAS_DETECTOR_ASSEMBLY.get())) return GasDetectorItem.data(s).archetype();
        if (s.is(DetectorContent.SEMICONDUCTOR_DETECTOR.get())) return SemiconductorDetectorItem.data(s).archetype();
        if (s.is(CLYC_PSD_PROBE.get())) return DetectorArchetype.CLYC_PSD;
        if (s.is(FISSION_CHAMBER_PROBE.get())) return DetectorArchetype.FISSION_CHAMBER;
        return null;
    }

    public NimInput currentInput() {
        var primary = archetypeFromStack(stack(3));
        var secondary = archetypeFromStack(stack(4));
        var src = sample(5);
        boolean positron511 = src != null
                && ("f18".equals(src.primaryNuclideId()) || "na22".equals(src.primaryNuclideId()));
        double breakdown = primary == DetectorArchetype.SBD_SILICON ? 150.0
                : primary == DetectorArchetype.SI_PIN ? 360.0
                : primary == DetectorArchetype.HPGE_SEMICONDUCTOR ? 4000.0 : 1400.0;
        return new NimInput(
                mode(),
                stack(0).is(NIM_HV_MODULE.get()),
                stack(1).is(NIM_SHAPING_AMP_MODULE.get()),
                stack(2).is(NIM_COINCIDENCE_MODULE.get()),
                hvSetpointV,
                breakdown,
                shapingTimeTenthUs / 10.0,
                windowNs,
                highRateMode ? 45_000.0 : 2_000.0,
                primary,
                secondary,
                positron511
        );
    }

    public NimResult evaluateNow() {
        return NimElectronicsSimulator.evaluate(currentInput());
    }

    public int comparatorLevel() {
        var r = evaluateNow();
        if (r.hvTripActive()) return 0;
        return r.optimalSetup() ? 15 : (stack(0).is(NIM_HV_MODULE.get()) ? 6 : 0);
    }

    @Override protected void slotChanged(int slot) {
        syncVisuals();
    }

    public void recordObservation(ServerPlayer player) {
        var r = evaluateNow();
        GuideProgress.observeNimCrate(player, mode(), r.optimalSetup());
    }

    @Override protected void observe(ServerPlayer player) {
        recordObservation(player);
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> modeIndex = (modeIndex + 1) % NimMode.values().length;
            case 1 -> hvSetpointV = Math.max(0, hvSetpointV - 100);
            case 2 -> hvSetpointV = Math.min(2000, hvSetpointV + 100);
            case 3 -> shapingTimeTenthUs = Math.max(5, shapingTimeTenthUs - 5);
            case 4 -> shapingTimeTenthUs = Math.min(120, shapingTimeTenthUs + 5);
            case 5 -> windowNs = windowNs >= 80 ? 4 : (windowNs < 10 ? 10 : windowNs + 15);
            case 6 -> highRateMode = !highRateMode;
            default -> { return false; }
        }
        syncVisuals();
        recordObservation(player);
        setChanged();
        return true;
    }

    @Override protected int reading(int index) {
        return switch (index) {
            case 0 -> modeIndex;
            case 1 -> hvSetpointV;
            case 2 -> shapingTimeTenthUs;
            case 3 -> windowNs;
            case 4 -> highRateMode ? 1 : 0;
            default -> 0;
        };
    }

    private void syncVisuals() {
        var r = evaluateNow();
        visualHvOn = stack(0).is(NIM_HV_MODULE.get()) && !r.hvTripActive();
        visualTripped = r.hvTripActive();
        visualOptimal = r.optimalSetup();
        visualMode = modeIndex;
        if (level instanceof ServerLevel server) {
            com.nucleolab.machine.LabFixtures.select(server,this,mode().ordinal()+1);
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = super.getUpdateTag(registries);
        tag.putBoolean("vh", visualHvOn);
        tag.putBoolean("vt", visualTripped);
        tag.putBoolean("vo", visualOptimal);
        tag.putInt("vm", visualMode);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        modeIndex = tag.getInt("m");
        if (tag.contains("hv")) hvSetpointV = tag.getInt("hv");
        if (tag.contains("tau")) shapingTimeTenthUs = tag.getInt("tau");
        if (tag.contains("win")) windowNs = tag.getInt("win");
        highRateMode = tag.getBoolean("hr");
        visualHvOn = tag.getBoolean("vh");
        visualTripped = tag.getBoolean("vt");
        visualOptimal = tag.getBoolean("vo");
        visualMode = tag.getInt("vm");
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("m", modeIndex);
        tag.putInt("hv", hvSetpointV);
        tag.putInt("tau", shapingTimeTenthUs);
        tag.putInt("win", windowNs);
        tag.putBoolean("hr", highRateMode);
        tag.putBoolean("vh", visualHvOn);
        tag.putBoolean("vt", visualTripped);
        tag.putBoolean("vo", visualOptimal);
        tag.putInt("vm", visualMode);
    }
}
