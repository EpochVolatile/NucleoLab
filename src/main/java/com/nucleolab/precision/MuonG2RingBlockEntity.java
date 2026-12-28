package com.nucleolab.precision;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.precision.MuonG2Simulator;
import com.nucleolab.physics.precision.MuonG2Simulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.precision.PrecisionContent.*;

/** 1:1 11x9x11 Muon (g - 2) 3.094 GeV/c Magic-Momentum Superconducting Storage Ring Console. */
public final class MuonG2RingBlockEntity extends HallConsole {
    private int momentumMeV = 3094;
    private boolean nmrShimmed = true;
    private boolean kickerPulsed = true;

    public MuonG2RingBlockEntity(BlockPos pos, BlockState state) {
        super(MUON_G2_ENTITY.get(), pos, state, MUON_G2_MENU,
                MonumentalKind.MUON_G2_RING_1TO1, 3);
    }

    public void configure(int pMeV, boolean shimmed, boolean kicker) {
        momentumMeV = Math.clamp(pMeV, 1000, 5000);
        nmrShimmed = shimmed;
        kickerPulsed = kicker;
        sync();
        setChanged();
    }

    public G2Result evaluate() {
        return MuonG2Simulator.evaluate(new G2Input(momentumMeV, nmrShimmed, kickerPulsed, monumentalScale));
    }

    public boolean fitWigglePlot(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.wiggleFitConverged()) return false;
        if (player != null) {
            GuideProgress.observePrecisionFrontier(player, 4);
            if (monumentalScale) GuideProgress.observePrecisionFrontier(player, 5);
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> momentumMeV = momentumMeV == 3094 ? 2000 : 3094;
            case 1 -> nmrShimmed = !nmrShimmed;
            case 2 -> kickerPulsed = !kickerPulsed;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (nmrShimmed ? 1 : 0) | (kickerPulsed ? 2 : 0) | (monumentalScale ? 4 : 0);
            case 1 -> momentumMeV;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("PMeV", momentumMeV);
        tag.putBoolean("Nmr", nmrShimmed);
        tag.putBoolean("Kick", kickerPulsed);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        if (tag.contains("PMeV")) momentumMeV = Math.clamp(tag.getInt("PMeV"), 1000, 5000);
        if (tag.contains("Nmr")) nmrShimmed = tag.getBoolean("Nmr");
        if (tag.contains("Kick")) kickerPulsed = tag.getBoolean("Kick");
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
