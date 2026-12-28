package com.nucleolab.advancedeng;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.advancedeng.ForensicsAndInterdisciplinarySimulator;
import com.nucleolab.physics.advancedeng.ForensicsAndInterdisciplinarySimulator.*;
import com.nucleolab.sample.SampleContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.advancedeng.AdvancedEngContent.*;

/** IAEA Nuclear Forensics & Safeguards Workstation (Enrichment + Th-230/U-234 Age + Pu-240 Neutron Multiplicity). */
public final class NuclearForensicsBlockEntity extends LabMachine {
    private ForensicCase mystery = ForensicCase.REACTOR_GRADE_PU;
    private ForensicCase guess = ForensicCase.REACTOR_GRADE_PU;
    private boolean hpgeDone = true;
    private boolean ageDone = true;
    private boolean multDone = true;

    NuclearForensicsBlockEntity(BlockPos pos, BlockState state) {
        super(FORENSICS_ENTITY.get(), pos, state, FORENSICS_MENU);
    }

    public void configure(ForensicCase target, ForensicCase playerGuess, boolean hpge, boolean age, boolean mult) {
        mystery = target;
        guess = playerGuess;
        hpgeDone = hpge;
        ageDone = age;
        multDone = mult;
        setChanged();
    }

    public boolean submitReport(ServerPlayer player) {
        if (!sampleReady(stack(0).is(FORENSIC_SEIZED_SAMPLE.get()),player,"case") || !stack(0).is(FORENSIC_SEIZED_SAMPLE.get())) return false;
        var r = ForensicsAndInterdisciplinarySimulator.evaluateForensics(mystery, guess, hpgeDone, ageDone, multDone);
        if (r.caseSolved() && player != null) {
            var pu = SampleContent.sample("pu240").get(SampleContent.COMPONENT.get());
            if (pu != null) GuideProgress.identified(player, pu.identify());
            GuideProgress.observeUltimate(player, 6);
        }
        if(r.caseSolved())reportSample("case",mystery.name()+" · "+r.radiochronometryAgeYears()+" a");
        return r.caseSolved();
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> mystery = ForensicCase.values()[(mystery.ordinal() + 1) % 3];
            case 1 -> guess = ForensicCase.values()[(guess.ordinal() + 1) % 3];
            case 2 -> { hpgeDone = true; ageDone = true; multDone = true; }
            case 3 -> submitReport(player);
            default -> { return false; }
        }
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> mystery.ordinal();
            case 1 -> guess.ordinal();
            case 2 -> (hpgeDone ? 1 : 0) | (ageDone ? 2 : 0) | (multDone ? 4 : 0)
                    | (stack(0).is(FORENSIC_SEIZED_SAMPLE.get()) ? 8 : 0);
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Mys", mystery.ordinal());
        tag.putInt("Gue", guess.ordinal());
        tag.putBoolean("H", hpgeDone);
        tag.putBoolean("A", ageDone);
        tag.putBoolean("M", multDone);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        mystery = ForensicCase.values()[Math.floorMod(tag.getInt("Mys"), 3)];
        guess = ForensicCase.values()[Math.floorMod(tag.getInt("Gue"), 3)];
        hpgeDone = !tag.contains("H") || tag.getBoolean("H");
        ageDone = !tag.contains("A") || tag.getBoolean("A");
        multDone = !tag.contains("M") || tag.getBoolean("M");
    }
}
