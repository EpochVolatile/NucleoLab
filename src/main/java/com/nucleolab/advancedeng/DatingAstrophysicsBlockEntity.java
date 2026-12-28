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

/** Dual-Mode Radiometric Dating (C-14 / K-Ar / U-Pb) & Nuclear Astrophysics Stellar Nucleosynthesis Lab. */
public final class DatingAstrophysicsBlockEntity extends LabMachine {
    private boolean astroMode = false;
    private DatingClock clock = DatingClock.U238_PB206_ZIRCON;
    private StellarProcess process = StellarProcess.SUPERNOVA_NI56;

    DatingAstrophysicsBlockEntity(BlockPos pos, BlockState state) {
        super(DATING_ASTRO_ENTITY.get(), pos, state, DATING_ASTRO_MENU);
    }

    public void configureDating(DatingClock c) {
        astroMode = false;
        clock = c;
        setChanged();
    }

    public void configureAstro(StellarProcess p) {
        astroMode = true;
        process = p;
        setChanged();
    }

    public boolean runAnalysis(ServerPlayer player) {
        if(!sampleReady(astroMode?acceptsSample(stack(0),"ni56"):stack(0).is(ANCIENT_FOSSIL_SPECIMEN.get()),
                player,astroMode?"star":"age"))return false;
        if (!astroMode) {
            var r = ForensicsAndInterdisciplinarySimulator.evaluateDating(clock, stack(0).is(ANCIENT_FOSSIL_SPECIMEN.get()));
            if (r.validClock() && player != null) GuideProgress.observeUltimate(player, 7);
            if(r.validClock())reportSample("age",clock.name()+" · "+Math.round(r.calculatedAgeYears())+" a");
            return r.validClock();
        } else {
            var r = ForensicsAndInterdisciplinarySimulator.evaluateAstrophysics(process);
            if (r.pathwayVerified() && player != null) {
                var ni = SampleContent.sample("ni56").get(SampleContent.COMPONENT.get());
                if (ni != null) GuideProgress.identified(player, ni.identify());
                GuideProgress.observeUltimate(player, 8);
            }
            if(r.pathwayVerified())reportSample("star",r.signatureNuclide()+" · "+r.coreTempMK()+" MK");
            return r.pathwayVerified();
        }
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> astroMode = !astroMode;
            case 1 -> {
                if (!astroMode) clock = DatingClock.values()[(clock.ordinal() + 1) % 3];
                else process = StellarProcess.values()[(process.ordinal() + 1) % 4];
            }
            case 2 -> runAnalysis(player);
            default -> { return false; }
        }
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (astroMode ? 1 : 0) | (stack(0).is(ANCIENT_FOSSIL_SPECIMEN.get()) ? 2 : 0);
            case 1 -> clock.ordinal();
            case 2 -> process.ordinal();
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putBoolean("Astro", astroMode);
        tag.putInt("Clk", clock.ordinal());
        tag.putInt("Proc", process.ordinal());
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        astroMode = tag.getBoolean("Astro");
        clock = DatingClock.values()[Math.floorMod(tag.getInt("Clk"), 3)];
        process = StellarProcess.values()[Math.floorMod(tag.getInt("Proc"), 4)];
    }
}
