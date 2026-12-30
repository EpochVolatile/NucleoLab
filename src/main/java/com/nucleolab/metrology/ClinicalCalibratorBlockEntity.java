package com.nucleolab.metrology;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.metrology.ActivityStandardsSimulator;
import com.nucleolab.physics.metrology.ActivityStandardsSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.metrology.MetrologyContent.*;

/**
 * Dual-mode Clinical & Secondary Activity Bench:
 *  Mode 0: 4pi-gamma Hospital Well Dose Calibrator (wrong nuclide dial & glass vial self-absorption errors!)
 *  Mode 1: HPGe Eu-152 Full-Energy Efficiency Curve eps(E) + Co-60 True Coincidence Summing (2505 keV TCS)!
 */
public final class ClinicalCalibratorBlockEntity extends StandardsBench {
    private boolean tcsMode = false;
    private int dialOrdinal = 0; // Preserve legacy dial ordinals. Lu and Ac are appended.
    private boolean plasticSyringe = true;
    private boolean geomCorrected = true;
    private int shelfDistanceCm = 0; // 0 cm close shelf shows ~15% Co-60 TCS summing!
    private boolean eu152Calibrated = false;
    private boolean tcsCorrectionOn = false;

    ClinicalCalibratorBlockEntity(BlockPos pos, BlockState state) {
        super(CLINICAL_CAL_ENTITY.get(), pos, state, CLINICAL_CAL_MENU);
    }

    public void configureWell(ClinicalNuclide dial, boolean syringe, boolean geomCorr) {
        tcsMode = false;
        dialOrdinal = dial.ordinal();
        plasticSyringe = syringe;
        geomCorrected = geomCorr;
        setChanged();
    }

    public void configureHpgeTcs(int distCm, boolean euCal, boolean tcsCorr) {
        tcsMode = true;
        shelfDistanceCm = Math.clamp(distCm, 0, 20);
        eu152Calibrated = euCal;
        tcsCorrectionOn = tcsCorr;
        setChanged();
    }

    public ClinicalNuclide detectedClinicalNuclide() {
        var samp = sample(0);
        if (samp == null) return ClinicalNuclide.TC99M;
        return switch (samp.primaryNuclideId()) {
            case "f18" -> ClinicalNuclide.F18;
            case "lu177" -> ClinicalNuclide.LU177;
            case "ac225" -> ClinicalNuclide.AC225;
            case "i131" -> ClinicalNuclide.I131;
            case "mo99" -> ClinicalNuclide.MO99;
            case "co60" -> ClinicalNuclide.CO60;
            default -> ClinicalNuclide.TC99M;
        };
    }

    public WellCalibratorResult evaluateWell() {
        var dials = ClinicalNuclide.values();
        var lot=com.nucleolab.accelerator.ClinicalBatch.read(stack(0));
        return ActivityStandardsSimulator.evaluateWellCalibrator(new WellCalibratorInput(
                detectedClinicalNuclide(), dials[Math.floorMod(dialOrdinal, dials.length)],
                lot==null ? 370.0 : lot.activity(level.getGameTime()), plasticSyringe, geomCorrected));
    }

    public HpgeEfficiencyResult evaluateHpgeTcs() {
        return ActivityStandardsSimulator.evaluateHpgeEfficiencyAndTcs(new HpgeEfficiencyInput(
                shelfDistanceCm, eu152Calibrated, tcsCorrectionOn, 10_000.0));
    }

    public boolean runAndCertify(ServerPlayer player) {
        if (!ready(player)) return false;
        if (room!=null && (tcsMode!=(room==StandardsRoom.HPGE)
                || !(tcsMode ? acceptsSample(stack(0),"co60","eu152")
                    : wellSample(stack(0)))))
            return report(player,"mode");
        if (!(tcsMode && acceptsSample(stack(0),"eu152")) && !paper(player,1,2)) return false;
        var samp = sample(0);
        if (samp == null) return false;
        long tick = level != null ? level.getGameTime() : 0L;
        if (!tcsMode) {
            var r = evaluateWell();
            if (!r.clinicalPass()) return false;
            var lot=com.nucleolab.accelerator.ClinicalBatch.read(stack(0));
            if (lot!=null && (station()!=ReferenceStation.WELL || lot.stage()!=com.nucleolab.accelerator.ClinicalBatch.VIAL
                    || !lot.matches(stack(0)) || !(lot.activity(tick)>0))) return false;
            if (station()==ReferenceStation.WELL && lot==null && acceptsSample(stack(0),"tc99m","f18")) {
                boolean tc=acceptsSample(stack(0),"tc99m");
                lot=new com.nucleolab.accelerator.ClinicalBatch(java.util.UUID.randomUUID(),samp.primaryNuclideId(),
                        tick,370,(tc ? com.nucleolab.physics.oncology.Theranostics.Isotope.TC99M :
                                com.nucleolab.physics.oncology.Theranostics.Isotope.F18).minutes,
                        com.nucleolab.accelerator.ClinicalBatch.VIAL);
            }
            if (lot!=null) items.setStackInSlot(0,lot.check(stack(0)));
            if(player!=null&&com.nucleolab.team.Progression.calibration.getAsBoolean())
                com.nucleolab.team.Collective.record(player,"metrology/well");
            issueCert("well_4pi_gamma", samp.primaryNuclideId(), 1.0, 2.5, tick);
            if (player != null) GuideProgress.observeClinicalAndTcs(player, false, true);
            return true;
        } else {
            if ("eu152".equals(samp.primaryNuclideId())) {
                eu152Calibrated = true;
                if (player != null) GuideProgress.identified(player, samp.identify());
                setChanged();
                return true;
            }
            var r = evaluateHpgeTcs();
            if (!r.activityQualified()) return false;
            issueCert("hpge_eu152_tcs", samp.primaryNuclideId(), 1.0, r.expandedUncertaintyPctK2(), tick);
            if (player != null) GuideProgress.observeClinicalAndTcs(player, true, true);
            return true;
        }
    }

    private void issueCert(String std, String subj, double factor, double u95, long tick) {
        if (stack(1).is(CALIBRATION_CERTIFICATE.get()) && stack(2).isEmpty()) {
            items.extractItem(1, 1, false);
            items.setStackInSlot(2, CalibrationCertificateItem.of(new CalibrationCertificateComponent(
                    "activity", std, subj, factor, u95, tick)));
        }
        setChanged();
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        if (acquiring()) return false;
        if (station()!=null && button==3) return begin(player);
        if (room!=null && button==0) return report(player,"fixed");
        switch (button) {
            case 0 -> tcsMode = !tcsMode;
            case 1 -> {
                if (!tcsMode) dialOrdinal = (dialOrdinal + 1) % ClinicalNuclide.values().length;
                else shelfDistanceCm = shelfDistanceCm == 0 ? 15 : 0;
            }
            case 2 -> {
                if (!tcsMode) plasticSyringe = !plasticSyringe;
                else tcsCorrectionOn = !tcsCorrectionOn;
            }
            case 3 -> { boolean ok=runAndCertify(player); refresh(); return room==null || ok; }
            default -> { return false; }
        }
        if (station()!=null) refresh();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (tcsMode ? 1 : 0) | (plasticSyringe ? 2 : 0) | (geomCorrected ? 4 : 0)
                    | (eu152Calibrated ? 8 : 0) | (tcsCorrectionOn ? 16 : 0) | (!stack(0).isEmpty() ? 32 : 0);
            case 1 -> dialOrdinal;
            case 2 -> shelfDistanceCm;
            case 3 -> detectedClinicalNuclide().ordinal();
            case 4 -> {
                var lot=com.nucleolab.accelerator.ClinicalBatch.read(stack(0));
                yield lot==null?37000:(int)Math.round(lot.activity(level.getGameTime())*100);
            }
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putBoolean("Tcs", tcsMode);
        tag.putInt("Dial", dialOrdinal);
        tag.putBoolean("Syr", plasticSyringe);
        tag.putBoolean("Geom", geomCorrected);
        tag.putInt("Dist", shelfDistanceCm);
        tag.putBoolean("EuCal", eu152Calibrated);
        tag.putBoolean("TcsOn", tcsCorrectionOn);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        tcsMode = tag.getBoolean("Tcs");
        dialOrdinal = tag.getInt("Dial");
        plasticSyringe = !tag.contains("Syr") || tag.getBoolean("Syr");
        geomCorrected = !tag.contains("Geom") || tag.getBoolean("Geom");
        shelfDistanceCm = tag.getInt("Dist");
        eu152Calibrated = tag.getBoolean("EuCal");
        tcsCorrectionOn = tag.getBoolean("TcsOn");
    }
}
