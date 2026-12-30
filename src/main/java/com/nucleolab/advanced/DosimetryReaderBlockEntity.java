package com.nucleolab.advanced;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.detector.SpectrumDataCardItem;
import com.nucleolab.detector.SpectrumReportComponent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.advanced.PassiveDosimetrySimulator;
import com.nucleolab.physics.advanced.PassiveDosimetrySimulator.AnnealResult;
import com.nucleolab.physics.advanced.PassiveDosimetrySimulator.ReadoutResult;
import com.nucleolab.physics.detector.DetectorArchetype;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.advanced.AdvancedContent.*;

/**
 * Passive Personal Dosimetry Reader & Thermal Annealing Oven:
 *  - Reads worn TLD-100 (50-350 C Randall-Wilkins Glow Curve) & OSL (green-laser CW-OSL decay curve)
 *  - Runs controlled 180-460 C thermal annealing directly mutating the real badge in Slot 0:
 *      * 260-420 C cleanly zeroes traps for reuse;
 *      * <260 C leaves phantom residual background bias;
 *      * >420 C permanently destroys luminescence centers!
 */
public final class DosimetryReaderBlockEntity extends LabMachine {
    private int annealTempC = 350;

    DosimetryReaderBlockEntity(BlockPos pos, BlockState state) {
        super(DOSIMETRY_ENTITY.get(), pos, state, DOSIMETRY_MENU);
    }

    public int annealTempC() { return annealTempC; }

    public void setAnnealTempC(int tempC) {
        annealTempC = Math.clamp(tempC, 180, 480);
        setChanged();
    }

    public ReadoutResult readCurrentBadge() {
        var s = stack(0);
        if (!(s.getItem() instanceof PassiveDosimeterBadgeItem)) return null;
        return PassiveDosimetrySimulator.readBadge(PassiveDosimeterBadgeItem.state(s));
    }

    public boolean readAndExport(ServerPlayer player) {
        var r = readCurrentBadge();
        if (r == null) return false;
        if (r.validReadout() && r.trueDoseMicroSv() >= 0.5 && player != null) {
            GuideProgress.observeDosimetry(player, true, false);
        }
        if (r.validReadout() && stack(1).is(DetectorContent.SPECTRUM_DATA_CARD.get()) && stack(2).isEmpty()) {
            var kind = PassiveDosimeterBadgeItem.state(stack(0)).kind();
            var rep = new SpectrumReportComponent(DetectorArchetype.TLD_OSL_DOSIMETER.id, kind.id,
                    true, r.reportedDoseMicroSv(), "personal_dose_uSv", r.reportedDoseMicroSv(), true);
            items.extractItem(1, 1, false);
            items.setStackInSlot(2, SpectrumDataCardItem.of(rep));
        }
        setChanged();
        return r.validReadout();
    }

    public AnnealResult runAnneal(ServerPlayer player) {
        var s = stack(0);
        if (!(s.getItem() instanceof PassiveDosimeterBadgeItem)) return null;
        var res = PassiveDosimetrySimulator.annealBadge(PassiveDosimeterBadgeItem.state(s), annealTempC);
        PassiveDosimeterBadgeItem.writeState(s, res.nextBadge());
        if (res.cleanZero() && player != null) {
            GuideProgress.observeDosimetry(player, false, true);
        }
        setChanged();
        return res;
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> annealTempC = Math.max(180, annealTempC - 40);
            case 1 -> annealTempC = Math.min(480, annealTempC + 40);
            case 2 -> { return readAndExport(player); }
            case 3 -> { return runAnneal(player) != null; }
            default -> { return false; }
        }
        setChanged();
        return true;
    }

    @Override protected int reading(int index) {
        var s = stack(0);
        boolean hasBadge = s.getItem() instanceof PassiveDosimeterBadgeItem;
        if (!hasBadge) {
            return index == 0 ? annealTempC : 0;
        }
        var st = PassiveDosimeterBadgeItem.state(s);
        return switch (index) {
            case 0 -> annealTempC;
            case 1 -> 1;
            case 2 -> st.kind().ordinal();
            case 3 -> (int) Math.min(Integer.MAX_VALUE, Math.round(st.accumulatedMicroSv() * 10.0));
            case 4 -> (int) Math.min(Integer.MAX_VALUE, Math.round(st.residualBackgroundMicroSv() * 10.0));
            case 5 -> (st.thermalCenterDamaged() ? 1 : 0) | (st.reuseCycles() << 1);
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("at", annealTempC);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("at")) annealTempC = tag.getInt("at");
    }
}
