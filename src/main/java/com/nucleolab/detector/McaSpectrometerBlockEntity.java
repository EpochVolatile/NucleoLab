package com.nucleolab.detector;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.GammaSpectrumSimulator;
import com.nucleolab.physics.detector.GammaSpectrumSimulator.GammaSpectrum;
import com.nucleolab.physics.detector.McaCalibration;
import com.nucleolab.physics.detector.OpticalChainModel;
import com.nucleolab.physics.detector.PhotodetectorType;
import com.nucleolab.sample.SampleContent;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * Multi-Channel Analyzer (MCA) & Low-Background Lead Castle Gamma/LSC Spectrometer.
 * - Slot 0: DetectorProbeItem (Plastic/CsI/NaI/BGO/LYSO) OR LscVialItem (4pi H-3/C-14 LSC)
 * - Slot 1: NuclideSampleItem (Cs-137/Co-60 standard calibration source OR unknown sample)
 * - Slot 2: Blank SpectrumDataCardItem (optional input)
 * - Slot 3: Exported filled SpectrumDataCardItem (output)
 */
public final class McaSpectrometerBlockEntity extends LabMachine {
    private McaCastleScanner.ScanResult scan = new McaCastleScanner.ScanResult(false, 0, BlockPos.ZERO);
    private int hvOffsetPercent; // -4..+4 % bias offset to demonstrate PMT V^7 gain drift
    private boolean hvRippleEnabled;
    private double calCs137Channel = -1.0;
    private double calCs137GainRef = 1.0;
    private double calCs137Fwhm = 0.0;
    private String lastIdentified = "";
    private int lastStatusCode; // 0=idle, 1=cal_pt1_locked, 2=calibrated_ok, 3=identified_ok, 4=cal_err, 5=id_err

    // Client-synced visual state for 3D McaCastleRenderer
    private boolean visualHasProbe;
    private boolean visualActiveGlow;
    private int visualEmissionRgb = DetectorArchetype.NAI_TL.emissionRgb;
    private boolean visualShielded;

    McaSpectrometerBlockEntity(BlockPos pos, BlockState state) {
        super(MCA_ENTITY.get(), pos, state, MCA_MENU);
    }

    public Direction front() { return getBlockState().getValue(McaSpectrometerBlock.FACING); }
    public McaCastleScanner.ScanResult scanResult() { return scan; }
    public String lastIdentified() { return lastIdentified; }
    public int hvOffsetPercent() { return hvOffsetPercent; }
    public boolean hvRippleEnabled() { return hvRippleEnabled; }
    public boolean visualHasProbe() { return visualHasProbe; }
    public boolean visualActiveGlow() { return visualActiveGlow; }
    public int visualEmissionRgb() { return visualEmissionRgb; }
    public boolean visualShielded() { return visualShielded; }

    public McaCastleScanner.ScanResult inspect() {
        if (level instanceof ServerLevel server) {
            scan = McaCastleScanner.scan(server, worldPosition, front());
        }
        return scan;
    }

    public void setHvTestParameters(int offsetPercent, boolean ripple) {
        hvOffsetPercent = Math.max(-4, Math.min(4, offsetPercent));
        hvRippleEnabled = ripple;
        setChanged();
    }

    public int comparatorLevel() {
        if (!hasDetector()) return 0;
        if (!lastIdentified.isEmpty()) return 15;
        var probe = probeData();
        return probe != null && probe.calibrated() ? 10 : 4;
    }

    public boolean hasDetector() {
        return stack(0).is(DETECTOR_PROBE.get()) || stack(0).is(LSC_VIAL.get()) || PulseAcquisition.accepts(stack(0));
    }

    public DetectorProbeComponent probeData() {
        if (stack(0).is(DETECTOR_PROBE.get())) return DetectorProbeItem.data(stack(0));
        if (stack(0).is(LSC_VIAL.get())) {
            // Built-in dark LSC coincidence PMT pair inside the spectrometer bench
            return new DetectorProbeComponent(LscVialItem.data(stack(0)),
                    PhotodetectorType.PMT_BIALKALI.id, true, true, true, 1.0, 0.0, 1.0, 16.0);
        }
        return null;
    }

    public int ambientLightAtCavity() {
        if (level == null) return 0;
        if (scan.leadShielded()) return 0;
        return level.getMaxLocalRawBrightness(worldPosition.above());
    }

    public GammaSpectrum acquireCurrentSpectrum() {
        var probe = probeData();
        if (probe == null) return null;
        var sampleComp = sample(1);
        Map<String, Double> comp = sampleComp != null ? sampleComp.composition() : Map.of();
        var input = probe.toAssemblyInput(hvOffsetPercent / 100.0, hvRippleEnabled ? 0.025 : 0.0,
                ambientLightAtCavity());
        return GammaSpectrumSimulator.simulate(input, probe.toCalibration(), comp, scan.leadShielded());
    }

    /** Step 1 of 2-point calibration: lock Cs-137 (661.7 keV) photopeak channel & FWHM. */
    public boolean calibrateCs137() {
        if (!stack(0).is(DETECTOR_PROBE.get())) { lastStatusCode = 4; return false; }
        var sampleComp = sample(1);
        if (sampleComp == null || !"cs137".equals(sampleComp.primaryNuclideId())) {
            lastStatusCode = 4;
            return false;
        }
        var probe = DetectorProbeItem.data(stack(0));
        if (!probe.archetype().gammaPhotopeakCapable) { lastStatusCode = 4; return false; }
        var input = probe.toAssemblyInput(hvOffsetPercent / 100.0, hvRippleEnabled ? 0.025 : 0.0,
                ambientLightAtCavity());
        var report = OpticalChainModel.evaluate(input);
        var spec = GammaSpectrumSimulator.simulate(input, McaCalibration.uncalibrated(),
                sampleComp.composition(), scan.leadShielded());
        if (!report.usableForSpectroscopy() || spec.peaks().isEmpty()) {
            lastStatusCode = 4;
            return false;
        }
        calCs137Channel = spec.strongestPeakChannel() + 0.5;
        calCs137GainRef = report.gainFactor();
        calCs137Fwhm = spec.measuredFwhm662();
        lastStatusCode = 1;
        setChanged();
        return true;
    }

    /** Step 2 of 2-point calibration: lock Co-60 upper photopeak (1332.5 keV) & write certificate to probe! */
    public boolean calibrateCo60() {
        if (!stack(0).is(DETECTOR_PROBE.get()) || calCs137Channel < 0) { lastStatusCode = 4; return false; }
        var sampleComp = sample(1);
        if (sampleComp == null || !"co60".equals(sampleComp.primaryNuclideId())) {
            lastStatusCode = 4;
            return false;
        }
        var probe = DetectorProbeItem.data(stack(0));
        var input = probe.toAssemblyInput(hvOffsetPercent / 100.0, hvRippleEnabled ? 0.025 : 0.0,
                ambientLightAtCavity());
        var report = OpticalChainModel.evaluate(input);
        var spec = GammaSpectrumSimulator.simulate(input, McaCalibration.uncalibrated(),
                sampleComp.composition(), scan.leadShielded());
        if (!report.usableForSpectroscopy() || spec.peaks().size() < 2) {
            lastStatusCode = 4;
            return false;
        }
        int coHighCh = spec.peaks().stream().mapToInt(GammaSpectrumSimulator.DetectedPeak::channel).max().orElse(-1);
        var cal = McaCalibration.calibrateTwoPoint(calCs137Channel, coHighCh + 0.5,
                report.gainFactor(), calCs137Fwhm);
        if (!cal.calibrated()) { lastStatusCode = 4; return false; }

        var updated = probe.withCalibration(cal);
        stack(0).set(PROBE_DATA.get(), updated);
        lastStatusCode = 2;
        setChanged();
        return true;
    }

    /** Acquire spectrum, identify unknown sample if calibrated & healthy, and export SpectrumDataCard if blank card loaded. */
    public String identifyAndExport(ServerPlayer player) {
        if(PulseAcquisition.accepts(stack(0))){
            inspect();
            var result=scan.leadShielded()?PulseAcquisition.read(stack(0),stack(1)):null;
            lastIdentified=result==null?"":result.source();
            lastStatusCode=result==null?5:3;
            if(result!=null&&stack(2).is(SPECTRUM_DATA_CARD.get())&&stack(3).isEmpty()){
                var card=new SpectrumReportComponent(result.detector(),"charge",true,result.width(),
                        result.source(),result.peak(),true);
                items.extractItem(2,1,false);
                items.setStackInSlot(3,SpectrumDataCardItem.of(card));
            }
            setChanged();
            syncVisuals();
            return lastIdentified;
        }
        var probe = probeData();
        var spec = acquireCurrentSpectrum();
        if (probe == null || spec == null) {
            lastIdentified = "";
            lastStatusCode = 5;
            return "";
        }
        lastIdentified = spec.identifiedNuclideId();
        boolean success = !lastIdentified.isEmpty();
        lastStatusCode = success ? 3 : 5;

        // If sample in slot 1 was unidentified and matched cleanly, mark it identified!
        var sampleStack = stack(1);
        var sampleComp = sample(1);
        if (success && sampleComp != null && !sampleComp.identified()
                && !lastIdentified.equals("u235_or_ra226")
                && lastIdentified.equals(sampleComp.primaryNuclideId())) {
            var identifiedComp = sampleComp.identify();
            sampleStack.set(SampleContent.COMPONENT.get(), identifiedComp);
            if (player != null) {
                GuideProgress.identified(player, identifiedComp);
            }
        }

        // Record detector discovery & Stage 6 experiment milestones
        if (player != null) {
            GuideProgress.observeMcaMeasurement(player, probe.archetype(), probe.calibrated(), success, spec.lscMode());
        }

        // Export calibration / spectrum report card if blank card is loaded in slot 2 and slot 3 is open
        if (stack(2).is(SPECTRUM_DATA_CARD.get()) && stack(3).isEmpty()) {
            double peakKeV = spec.peaks().isEmpty() ? spec.comptonEdgeKeV() : spec.peaks().get(0).calibratedKeV();
            var cardReport = new SpectrumReportComponent(
                    probe.archetype().id,
                    probe.photodetectorId(),
                    probe.calibrated(),
                    probe.calibrated() ? probe.measuredFwhm662() : spec.measuredFwhm662(),
                    lastIdentified,
                    peakKeV,
                    success
            );
            items.extractItem(2, 1, false);
            items.setStackInSlot(3, SpectrumDataCardItem.of(cardReport));
        }

        syncVisuals();
        setChanged();
        return lastIdentified;
    }

    @Override protected void slotChanged(int slot) {
        if (slot == 0) {
            calCs137Channel = -1.0;
            lastIdentified = "";
        }
        if (slot == 0 || slot == 1) syncVisuals();
    }

    @Override protected void tick(ServerLevel level) {
        if (level.getGameTime() % 20 == 0) {
            var next = McaCastleScanner.scan(level, worldPosition, front());
            boolean changed = next.leadShielded() != scan.leadShielded();
            scan = next;
            if (changed) syncVisuals();
        }
        // Advance moisture slowly if someone puts an unsealed NaI probe in the spectrometer
        if (level.getGameTime() % 40 == 0 && stack(0).is(DETECTOR_PROBE.get())) {
            var p = DetectorProbeItem.data(stack(0));
            if (!p.crystal().hermeticSealed() && p.archetype().hygroscopicity > 0.0) {
                boolean wet = !scan.leadShielded() && level.isRainingAt(worldPosition.above());
                var updated = p.advanceMoisture(level.getGameTime(), wet);
                if (updated != p) stack(0).set(PROBE_DATA.get(), updated);
            }
        }
    }

    @Override protected void observe(ServerPlayer player) {
        var probe = probeData();
        if (probe != null) {
            GuideProgress.recordDetectorAtlas(player, probe.archetype());
            if (probe.calibrated() && probe.archetype().gammaPhotopeakCapable) {
                GuideProgress.observeMcaMeasurement(player, probe.archetype(), true, false, false);
            }
            if (probe.archetype() == DetectorArchetype.PLASTIC_SCINTILLATOR
                    || probe.archetype() == DetectorArchetype.LYSO_CE
                    || probe.archetype() == DetectorArchetype.BGO) {
                GuideProgress.observeMcaMeasurement(player, probe.archetype(), probe.calibrated(), false, false);
            }
        }
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        return switch (button) {
            case 0 -> calibrateCs137();
            case 1 -> {
                boolean ok = calibrateCo60();
                if(ok&&player!=null&&com.nucleolab.team.Progression.calibration.getAsBoolean())
                    com.nucleolab.team.Collective.record(player,"metrology/mca");
                if (ok && player != null && probeData() != null) {
                    GuideProgress.observeMcaMeasurement(player, probeData().archetype(), true, false, false);
                }
                yield ok;
            }
            case 2 -> { identifyAndExport(player); yield true; }
            case 3 -> { hvOffsetPercent = Math.max(-4, hvOffsetPercent - 1); setChanged(); yield true; }
            case 4 -> { hvOffsetPercent = Math.min(4, hvOffsetPercent + 1); setChanged(); yield true; }
            case 5 -> { hvRippleEnabled = !hvRippleEnabled; setChanged(); yield true; }
            default -> false;
        };
    }

    @Override protected int reading(int index) {
        var probe = probeData();
        return switch (index) {
            case 0 -> scan.leadShielded() ? 1 : 0;
            case 1 -> scan.shieldBlocks();
            case 2 -> hvOffsetPercent;
            case 3 -> hvRippleEnabled ? 1 : 0;
            case 4 -> ambientLightAtCavity();
            case 5 -> calCs137Channel >= 0 ? 1 : 0;
            case 6 -> probe != null && probe.calibrated() ? 1 : 0;
            case 7 -> lastStatusCode;
            case 8 -> probe != null ? (int) Math.round(probe.measuredFwhm662() * 10.0) : 0;
            default -> 0;
        };
    }

    private void syncVisuals() {
        var probe = probeData();
        visualHasProbe = hasDetector();
        visualActiveGlow = probe != null && (!stack(1).isEmpty() || probe.archetype().selfBackgroundLu176);
        visualEmissionRgb = probe != null ? probe.archetype().emissionRgb : DetectorArchetype.NAI_TL.emissionRgb;
        visualShielded = scan.leadShielded();
        if (level instanceof ServerLevel server) {
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = super.getUpdateTag(registries);
        tag.putBoolean("vp", visualHasProbe);
        tag.putBoolean("vg", visualActiveGlow);
        tag.putInt("vrgb", visualEmissionRgb);
        tag.putBoolean("vs", visualShielded);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        tag=com.nucleolab.server.SavedValues.finiteReadings(tag);
        super.loadAdditional(tag, registries);
        hvOffsetPercent = tag.getInt("hvOff");
        hvRippleEnabled = tag.getBoolean("hvRip");
        calCs137Channel = tag.contains("calCs") ? tag.getDouble("calCs") : -1.0;
        if (tag.contains("calGain")) calCs137GainRef = tag.getDouble("calGain");
        if (tag.contains("calFwhm")) calCs137Fwhm = tag.getDouble("calFwhm");
        lastIdentified = tag.getString("lastId");
        lastStatusCode = tag.getInt("lastSt");
        visualHasProbe = tag.getBoolean("vp");
        visualActiveGlow = tag.getBoolean("vg");
        if (tag.contains("vrgb")) visualEmissionRgb = tag.getInt("vrgb");
        visualShielded = tag.getBoolean("vs");
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("hvOff", hvOffsetPercent);
        tag.putBoolean("hvRip", hvRippleEnabled);
        tag.putDouble("calCs", calCs137Channel);
        tag.putDouble("calGain", calCs137GainRef);
        tag.putDouble("calFwhm", calCs137Fwhm);
        tag.putString("lastId", lastIdentified);
        tag.putInt("lastSt", lastStatusCode);
        tag.putBoolean("vp", visualHasProbe);
        tag.putBoolean("vg", visualActiveGlow);
        tag.putInt("vrgb", visualEmissionRgb);
        tag.putBoolean("vs", visualShielded);
    }
}
