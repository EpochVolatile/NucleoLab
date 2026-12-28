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
 * Primary Absolute Activity Bench:
 *  Mode 0: 4pi-beta-gamma Coincidence Absolute Counter (N0 = N_beta * N_gamma / N_c, efficiency-free!)
 *  Mode 1: 3-PMT TDCR Liquid Scintillation Absolute Counter (standard-free H-3 / C-14 / Fe-55 Bq!)
 */
public final class AbsoluteActivityBlockEntity extends StandardsBench {
    private boolean tdcrMode = false;
    private int betaEffPct = 82;
    private int gammaEffPct = 18;
    private boolean deadTimeCorrOn = true;
    private boolean threePmtBalanced = true;
    private int quenchPct = 15;

    AbsoluteActivityBlockEntity(BlockPos pos, BlockState state) {
        super(ABS_ACTIVITY_ENTITY.get(), pos, state, ABS_ACTIVITY_MENU);
    }

    public void configure4Pi(int betaPct, int gammaPct, boolean corr) {
        tdcrMode = false;
        betaEffPct = Math.clamp(betaPct, 35, 96);
        gammaEffPct = Math.clamp(gammaPct, 4, 40);
        deadTimeCorrOn = corr;
        setChanged();
    }

    public void configureTdcr(boolean balanced, int quench) {
        tdcrMode = true;
        threePmtBalanced = balanced;
        quenchPct = Math.clamp(quench, 0, 80);
        setChanged();
    }

    public Coincidence4PiResult evaluate4Pi() {
        return ActivityStandardsSimulator.evaluate4PiCoincidence(new Coincidence4PiInput(
                25_000.0, betaEffPct / 100.0, gammaEffPct / 100.0, 400.0, deadTimeCorrOn));
    }

    public TdcrResult evaluateTdcr() {
        var samp = sample(0);
        var nuc = TdcrNuclide.H3;
        if (samp != null) {
            if ("c14".equals(samp.primaryNuclideId())) nuc = TdcrNuclide.C14;
            else if ("fe55".equals(samp.primaryNuclideId())) nuc = TdcrNuclide.FE55;
        }
        return ActivityStandardsSimulator.evaluateTdcr(new TdcrInput(nuc, 12_000.0, quenchPct / 100.0, threePmtBalanced));
    }

    public boolean certifyAbsolute(ServerPlayer player) {
        if (!ready(player)) return false;
        if (room!=null && (tdcrMode!=(room==StandardsRoom.TDCR) || !(tdcrMode ? acceptsSample(stack(0),"h3","c14","fe55") : acceptsSample(stack(0),"co60"))))
            return report(player,"mode");
        if (!paper(player,1,2)) return false;
        if (stack(0).isEmpty()) return false;
        long tick = level != null ? level.getGameTime() : 0L;
        if (!tdcrMode) {
            var r = evaluate4Pi();
            if (!r.primaryQualified()) return false;
            issueCert("4pi_beta_gamma", "co60_std", 1.0, r.expandedUncertaintyPctK2(), tick);
            if (player != null) GuideProgress.observeAbsoluteActivity(player, false, true);
            return true;
        } else {
            var r = evaluateTdcr();
            if (!r.qualified()) return false;
            var samp = sample(0);
            String subj = samp != null ? samp.primaryNuclideId() : "h3_lsc";
            issueCert("tdcr_3pmt_lsc", subj, 1.0, r.expandedUncertaintyPctK2(), tick);
            if (player != null) GuideProgress.observeAbsoluteActivity(player, true, true);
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
            case 0 -> tdcrMode = !tdcrMode;
            case 1 -> {
                if (!tdcrMode) betaEffPct = betaEffPct >= 92 ? 48 : betaEffPct + 22;
                else threePmtBalanced = !threePmtBalanced;
            }
            case 2 -> {
                if (!tdcrMode) deadTimeCorrOn = !deadTimeCorrOn;
                else quenchPct = quenchPct >= 75 ? 10 : quenchPct + 25;
            }
            case 3 -> { boolean ok=certifyAbsolute(player); refresh(); return room==null || ok; }
            default -> { return false; }
        }
        if (station()!=null) refresh();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (tdcrMode ? 1 : 0) | (deadTimeCorrOn ? 2 : 0) | (threePmtBalanced ? 4 : 0)
                    | (!stack(0).isEmpty() ? 8 : 0);
            case 1 -> betaEffPct;
            case 2 -> gammaEffPct;
            case 3 -> quenchPct;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putBoolean("Tdcr", tdcrMode);
        tag.putInt("Beta", betaEffPct);
        tag.putInt("Gamma", gammaEffPct);
        tag.putBoolean("Corr", deadTimeCorrOn);
        tag.putBoolean("Bal", threePmtBalanced);
        tag.putInt("Q", quenchPct);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        tdcrMode = tag.getBoolean("Tdcr");
        betaEffPct = tag.contains("Beta") ? tag.getInt("Beta") : 82;
        gammaEffPct = tag.contains("Gamma") ? tag.getInt("Gamma") : 18;
        deadTimeCorrOn = !tag.contains("Corr") || tag.getBoolean("Corr");
        threePmtBalanced = !tag.contains("Bal") || tag.getBoolean("Bal");
        quenchPct = tag.contains("Q") ? tag.getInt("Q") : 15;
    }
}
