package com.nucleolab.detector;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.GasDetectorSimulator;
import com.nucleolab.physics.detector.GasDetectorSimulator.GasMeasurement;
import com.nucleolab.physics.detector.GasDetectorSimulator.TestBenchInput;
import com.nucleolab.physics.detector.GasDetectorSimulator.WiringScheme;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.nuclide.RadiationType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * Gas Detector Wiring, Femtoampere Dark-Current, Live 6-Region HV Plateau & Calibration Bench.
 * - Slot 0: GasDetectorItem (Ionization Chamber, Proportional Counter, or G-M Tube)
 * - Slot 1: Standard Reference Source (NuclideSampleItem)
 * - Slot 2: Blank SpectrumDataCardItem (optional input for AE2/storage logging)
 * - Slot 3: Exported filled SpectrumDataCardItem (output)
 */
public final class GasDetectorTestBenchBlockEntity extends LabMachine {
    private int wiringIndex = 1; // 0=Electrometer DC, 1=Scheme A Anode +HV, 2=Scheme B Cathode -HV
    private boolean couplingCapacitor = true;
    private boolean shieldGrounded = true;
    private int appliedVoltageV = 620;
    private boolean highFluxMode; // Toggle 1,000 cps vs 15,000 cps to demonstrate G-M dead-time vs Ion Chamber!
    private int lastStatus; // 0=idle, 1=calibrated_ok, 2=failed_checks

    // Client-synced visual state for 3D GasBenchRenderer
    private boolean visualHasTube;
    private boolean visualCalibrated;
    private boolean visualBreakdown;
    private int visualColorRgb = DetectorArchetype.PROPORTIONAL_COUNTER.emissionRgb;

    GasDetectorTestBenchBlockEntity(BlockPos pos, BlockState state) {
        super(GAS_BENCH_ENTITY.get(), pos, state, GAS_BENCH_MENU);
    }

    public WiringScheme wiring() {
        var vals = WiringScheme.values();
        return vals[Math.floorMod(wiringIndex, vals.length)];
    }

    public boolean visualHasTube() { return visualHasTube; }
    public boolean visualCalibrated() { return visualCalibrated; }
    public boolean visualBreakdown() { return visualBreakdown; }
    public int visualColorRgb() { return visualColorRgb; }

    public void configureWiring(WiringScheme scheme, boolean cap, boolean shieldGnd, int voltageV, boolean highFlux) {
        wiringIndex = scheme.ordinal();
        couplingCapacitor = cap;
        shieldGrounded = shieldGnd;
        appliedVoltageV = Math.max(0, Math.min(1475, voltageV));
        highFluxMode = highFlux;
        syncVisuals();
        setChanged();
    }

    public TestBenchInput currentInput() {
        if (!stack(0).is(GAS_DETECTOR_ASSEMBLY.get())) return null;
        var tube = GasDetectorItem.data(stack(0));
        var src = sample(1);
        boolean hasAlpha = false, hasBeta = false;
        double rate = 0.0, dose = 0.0;
        if (src != null) {
            rate = highFluxMode ? 15_000.0 : 1_200.0;
            dose = highFluxMode ? 450.0 : 35.0;
            var spec = NuclideRegistry.all().get(src.primaryNuclideId());
            if (spec != null) {
                for (var b : spec.branches()) {
                    for (var em : b.emissions()) {
                        if (em.type() == RadiationType.ALPHA) hasAlpha = true;
                        if (em.type() == RadiationType.BETA_MINUS || em.type() == RadiationType.BETA_PLUS) hasBeta = true;
                    }
                }
            }
        }
        return new TestBenchInput(tube.toSpec(), wiring(), couplingCapacitor, shieldGrounded,
                appliedVoltageV, rate, dose, hasAlpha, hasBeta);
    }

    public GasMeasurement measureNow() {
        var in = currentInput();
        return in == null ? null : GasDetectorSimulator.evaluate(in);
    }

    public boolean calibrateAndExport(ServerPlayer player) {
        var in = currentInput();
        if (in == null || sample(1) == null) {
            lastStatus = 2;
            return false;
        }
        var m = GasDetectorSimulator.evaluate(in);
        if (!m.calibrationReady()) {
            lastStatus = 2;
            syncVisuals();
            return false;
        }
        var cur = GasDetectorItem.data(stack(0));
        var updated = cur.withCalibration(appliedVoltageV, wiring(), m.darkCurrentFemtoAmps(),
                m.plateauSlopePercentPer100V());
        stack(0).set(GAS_DATA.get(), updated);
        lastStatus = 1;

        if (player != null) {
            GuideProgress.observeGasCalibration(player, cur.archetype(), true);
        }

        if (stack(2).is(SPECTRUM_DATA_CARD.get()) && stack(3).isEmpty()) {
            var card = new SpectrumReportComponent(
                    cur.archetypeId(),
                    wiring().id,
                    true,
                    cur.archetype() == DetectorArchetype.PROPORTIONAL_COUNTER
                            ? m.proportionalFwhmPercent() : m.plateauSlopePercentPer100V(),
                    sample(1).primaryNuclideId(),
                    appliedVoltageV,
                    true
            );
            items.extractItem(2, 1, false);
            items.setStackInSlot(3, SpectrumDataCardItem.of(card));
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected void slotChanged(int slot) {
        if (slot == 0 || slot == 1) syncVisuals();
    }

    @Override protected void observe(ServerPlayer player) {
        if (stack(0).is(GAS_DETECTOR_ASSEMBLY.get())) {
            var cur = GasDetectorItem.data(stack(0));
            if (cur.calibrated()) GuideProgress.observeGasCalibration(player, cur.archetype(), true);
        }
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> { return calibrateAndExport(player); }
            case 1 -> wiringIndex = (wiringIndex + 1) % WiringScheme.values().length;
            case 2 -> couplingCapacitor = !couplingCapacitor;
            case 3 -> shieldGrounded = !shieldGrounded;
            case 4 -> appliedVoltageV = Math.max(0, appliedVoltageV - 50);
            case 5 -> appliedVoltageV = Math.min(1450, appliedVoltageV + 50);
            case 6 -> highFluxMode = !highFluxMode;
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int index) {
        var m = measureNow();
        return switch (index) {
            case 0 -> wiringIndex;
            case 1 -> couplingCapacitor ? 1 : 0;
            case 2 -> shieldGrounded ? 1 : 0;
            case 3 -> appliedVoltageV;
            case 4 -> highFluxMode ? 1 : 0;
            case 5 -> lastStatus;
            case 6 -> m != null ? m.region().ordinal() : 0;
            case 7 -> m != null ? m.primaryFault().ordinal() : 0;
            case 8 -> m != null && m.calibrationReady() ? 1 : 0;
            case 9 -> m != null ? (int) Math.round(m.darkCurrentFemtoAmps() * 10.0) : 0;
            case 10 -> m != null ? (int) Math.round(m.deadTimeLossPercent() * 10.0) : 0;
            default -> 0;
        };
    }

    private void syncVisuals() {
        visualHasTube = stack(0).is(GAS_DETECTOR_ASSEMBLY.get());
        if (visualHasTube) {
            var cur = GasDetectorItem.data(stack(0));
            visualCalibrated = cur.calibrated();
            visualColorRgb = cur.archetype().emissionRgb;
            var m = measureNow();
            visualBreakdown = m != null && m.breakdownDamaged();
        } else {
            visualCalibrated = false;
            visualBreakdown = false;
        }
        if (level instanceof ServerLevel server) {
            var sensor=visualHasTube?GasDetectorItem.data(stack(0)).archetype():null;
            com.nucleolab.machine.LabFixtures.select(server,this,sensor==null?0:
                    sensor==DetectorArchetype.IONIZATION_CHAMBER?1:sensor==DetectorArchetype.PROPORTIONAL_COUNTER?2:3);
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = super.getUpdateTag(registries);
        tag.putBoolean("vt", visualHasTube);
        tag.putBoolean("vc", visualCalibrated);
        tag.putBoolean("vb", visualBreakdown);
        tag.putInt("vrgb", visualColorRgb);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("wire")) wiringIndex = tag.getInt("wire");
        if (tag.contains("cap")) couplingCapacitor = tag.getBoolean("cap");
        if (tag.contains("gnd")) shieldGrounded = tag.getBoolean("gnd");
        if (tag.contains("hv")) appliedVoltageV = tag.getInt("hv");
        highFluxMode = tag.getBoolean("flux");
        lastStatus = tag.getInt("lastSt");
        visualHasTube = tag.getBoolean("vt");
        visualCalibrated = tag.getBoolean("vc");
        visualBreakdown = tag.getBoolean("vb");
        if (tag.contains("vrgb")) visualColorRgb = tag.getInt("vrgb");
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("wire", wiringIndex);
        tag.putBoolean("cap", couplingCapacitor);
        tag.putBoolean("gnd", shieldGrounded);
        tag.putInt("hv", appliedVoltageV);
        tag.putBoolean("flux", highFluxMode);
        tag.putInt("lastSt", lastStatus);
        tag.putBoolean("vt", visualHasTube);
        tag.putBoolean("vc", visualCalibrated);
        tag.putBoolean("vb", visualBreakdown);
        tag.putInt("vrgb", visualColorRgb);
    }
}
