package com.nucleolab.history;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.history.ChicagoPileSimulator;
import com.nucleolab.physics.history.ChicagoPileSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.history.HistoryContent.*;

/** 1:1 13x9x13 Chicago Pile-1 (Dec 2, 1942) Historic Graphite-Uranium Reactor Console. */
public final class ChicagoPileBlockEntity extends HallConsole {
    private boolean agotPureGraphite = true;
    private int rodWithdrawnCm = 280;
    private boolean scramRopeCut = false;

    public ChicagoPileBlockEntity(BlockPos pos, BlockState state) {
        super(CP1_ENTITY.get(), pos, state, CP1_MENU,
                MonumentalKind.CP1_PILE_1TO1, 3);
    }

    public void configure(boolean agotPure, int rodCm, boolean scramCut) {
        agotPureGraphite = agotPure;
        rodWithdrawnCm = Math.clamp(rodCm, 0, 320);
        scramRopeCut = scramCut;
        sync();
        setChanged();
    }

    public Cp1Result evaluate() {
        return ChicagoPileSimulator.evaluate(new Cp1Input(
                agotPureGraphite ? GraphitePurity.AGOT_ULTRA_PURE : GraphitePurity.BORON_CONTAMINATED,
                rodWithdrawnCm, scramRopeCut, monumentalScale));
    }

    public boolean pullZipRodAndLog(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean shutdownExercise() { return scramRopeCut; }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (player != null) {
            if (res.scramTripped()) {
                GuideProgress.observeHistoryMuseum(player, 5);
                return true;
            }
            if (res.selfSustainingCritical()) {
                GuideProgress.observeHistoryMuseum(player, 3);
                GuideProgress.observeHistoryMuseum(player, 4);
                return true;
            }
        }
        return res.selfSustainingCritical() || res.scramTripped();
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> agotPureGraphite = !agotPureGraphite;
            case 1 -> {
                scramRopeCut = false;
                rodWithdrawnCm = rodWithdrawnCm >= 300 ? 60 : rodWithdrawnCm + 60;
            }
            case 2 -> scramRopeCut = !scramRopeCut;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (agotPureGraphite ? 1 : 0) | (scramRopeCut ? 2 : 0) | (monumentalScale ? 4 : 0);
            case 1 -> rodWithdrawnCm;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putBoolean("Agot", agotPureGraphite);
        tag.putInt("Rod", rodWithdrawnCm);
        tag.putBoolean("Scram", scramRopeCut);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        if (tag.contains("Agot")) agotPureGraphite = tag.getBoolean("Agot");
        if (tag.contains("Rod")) rodWithdrawnCm = Math.clamp(tag.getInt("Rod"), 0, 320);
        scramRopeCut = tag.getBoolean("Scram");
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
