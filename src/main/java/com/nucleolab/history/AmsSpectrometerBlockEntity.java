package com.nucleolab.history;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.history.AmsSpectrometerSimulator;
import com.nucleolab.physics.history.AmsSpectrometerSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.history.HistoryContent.*;

/** 1:1 11x7x9 5 MV Tandem Accelerator Mass Spectrometry (AMS) Facility (C-14, Al-26, Pu-244). */
public final class AmsSpectrometerBlockEntity extends HallConsole {
    private int isotopeOrdinal = 0; // 0=C-14, 1=Al-26, 2=Pu-244
    private boolean negIonSource = true;
    private int terminalMv = 5;
    private boolean argonStripper = true;
    private boolean braggDetector = true;

    public AmsSpectrometerBlockEntity(BlockPos pos, BlockState state) {
        super(AMS_ENTITY.get(), pos, state, AMS_MENU,
                MonumentalKind.AMS_FACILITY_1TO1, 5);
    }

    public void configure(AmsIsotope iso, boolean negSource, int mv, boolean stripper, boolean bragg) {
        isotopeOrdinal = iso.ordinal();
        negIonSource = negSource;
        terminalMv = Math.clamp(mv, 1, 6);
        argonStripper = stripper;
        braggDetector = bragg;
        sync();
        setChanged();
    }

    public AmsResult evaluate() {
        var iso = AmsIsotope.values()[Math.floorMod(isotopeOrdinal, AmsIsotope.values().length)];
        return AmsSpectrometerSimulator.evaluate(new AmsInput(
                iso, negIonSource, terminalMv, argonStripper, braggDetector && mounted() && !stack(0).isEmpty(), monumentalScale));
    }

    public boolean runAmsScan(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var iso = AmsIsotope.values()[Math.floorMod(isotopeOrdinal, AmsIsotope.values().length)];
        var res = evaluate();
        sync();
        setChanged();
        if (!res.ultratraceLocked()) return false;
        if (player != null) {
            GuideProgress.observeHistoryMuseum(player, 6);
            GuideProgress.observeHistoryMuseum(player, 7);
            if (iso == AmsIsotope.AL26_SOLAR_CLOCK) {
                GuideProgress.discoverNuclide(player, "al26");
                GuideProgress.observeHistoryMuseum(player, 8);
            } else if (iso == AmsIsotope.PU244_KILONOVA) {
                GuideProgress.discoverNuclide(player, "pu244");
                GuideProgress.observeHistoryMuseum(player, 9);
            }
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> isotopeOrdinal = (isotopeOrdinal + 1) % AmsIsotope.values().length;
            case 1 -> negIonSource = !negIonSource;
            case 2 -> terminalMv = terminalMv >= 5 ? 2 : 5;
            case 3 -> argonStripper = !argonStripper;
            case 4 -> braggDetector = !braggDetector;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (negIonSource ? 1 : 0) | (argonStripper ? 2 : 0) | (braggDetector ? 4 : 0) | (monumentalScale ? 8 : 0);
            case 1 -> Math.floorMod(isotopeOrdinal, AmsIsotope.values().length);
            case 2 -> terminalMv;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Iso", isotopeOrdinal);
        tag.putBoolean("Neg", negIonSource);
        tag.putInt("Mv", terminalMv);
        tag.putBoolean("Strip", argonStripper);
        tag.putBoolean("Bragg", braggDetector);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        if (tag.contains("Iso")) isotopeOrdinal = Math.floorMod(tag.getInt("Iso"), AmsIsotope.values().length);
        if (tag.contains("Neg")) negIonSource = tag.getBoolean("Neg");
        if (tag.contains("Mv")) terminalMv = Math.clamp(tag.getInt("Mv"), 1, 6);
        if (tag.contains("Strip")) argonStripper = tag.getBoolean("Strip");
        if (tag.contains("Bragg")) braggDetector = tag.getBoolean("Bragg");
        monumentalScale = tag.getBoolean("Mono");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        saveAdditional(tag, r);
        saveHallState(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
