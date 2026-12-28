package com.nucleolab.grand20;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.grand20.DoubleBetaDecaySimulator;
import com.nucleolab.physics.grand20.DoubleBetaDecaySimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.grand20.Grand20Content.*;

/** 1:1 11x9x11 LEGEND-1000 / CDEX-1T 0vbb Neutrinoless Double-Beta Ge-76 LAr Cryostat Console. */
public final class DoubleBetaBlockEntity extends HallConsole {
    private boolean enrichedGe76 = true;
    private boolean deepUnderground = true;
    private boolean larVeto = true;
    private boolean psdCut = true;

    public DoubleBetaBlockEntity(BlockPos pos, BlockState state) {
        super(DOUBLE_BETA_ENTITY.get(), pos, state, DOUBLE_BETA_MENU,
                MonumentalKind.LEGEND_GE76_1TO1, 4);
    }

    public void configure(boolean ge76, boolean deep, boolean lar, boolean psd) {
        enrichedGe76 = ge76;
        deepUnderground = deep;
        larVeto = lar;
        psdCut = psd;
        sync();
        setChanged();
    }

    public DoubleBetaResult evaluate() {
        return DoubleBetaDecaySimulator.evaluate(new DoubleBetaInput(
                enrichedGe76, deepUnderground, larVeto && !impaired(), psdCut, monumentalScale));
    }

    public boolean acquireExposure(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.sensitivityWorldClass()) return false;
        if (player != null) {
            GuideProgress.discoverNuclide(player, "ge76");
            GuideProgress.discoverNuclide(player, "ca48");
            GuideProgress.observeGrand20(player, 0);
            if (monumentalScale) GuideProgress.observeGrand20(player, 1);
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> enrichedGe76 = !enrichedGe76;
            case 1 -> deepUnderground = !deepUnderground;
            case 2 -> larVeto = !larVeto;
            case 3 -> psdCut = !psdCut;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return i == 0 ? ((enrichedGe76 ? 1 : 0) | (deepUnderground ? 2 : 0) | (larVeto ? 4 : 0)
                | (psdCut ? 8 : 0) | (monumentalScale ? 16 : 0)) : 0;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putBoolean("Ge76", enrichedGe76);
        tag.putBoolean("Deep", deepUnderground);
        tag.putBoolean("LAr", larVeto);
        tag.putBoolean("Psd", psdCut);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        if (tag.contains("Ge76")) enrichedGe76 = tag.getBoolean("Ge76");
        if (tag.contains("Deep")) deepUnderground = tag.getBoolean("Deep");
        if (tag.contains("LAr")) larVeto = tag.getBoolean("LAr");
        if (tag.contains("Psd")) psdCut = tag.getBoolean("Psd");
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
