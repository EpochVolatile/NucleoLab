package com.nucleolab.centennial;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.centennial.MuographyTomographySimulator;
import com.nucleolab.physics.centennial.MuographyTomographySimulator.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.centennial.CentennialContent.*;

/** 1:1 9x9x9 Cosmic-Ray Muography Pyramid & Volcano Tomography Telescope Console (15.0.0). */
public final class MuographyScannerBlockEntity extends HallConsole {
    private ScanTarget target = ScanTarget.KHUFU_PYRAMID_VOID;
    private boolean tripleCoinc = true;
    private int exposureDays = 30;
    private boolean imaged;

    MuographyScannerBlockEntity(BlockPos pos, BlockState state) {
        super(MUOGRAPHY_ENTITY.get(), pos, state, MUOGRAPHY_MENU,
                MonumentalKind.MUOGRAPHY_TELESCOPE_1TO1, 3);
    }

    public boolean imaged() { return imaged; }
    public ScanTarget target() { return target; }

    public void configure(ScanTarget tgt, boolean coinc, int days) {
        target = tgt;
        tripleCoinc = coinc;
        exposureDays = Math.clamp(days, 1, 90);
        syncVisuals();
        setChanged();
    }

    public MuographyResult evaluate() {
        return MuographyTomographySimulator.evaluate(new MuographyInput(
                target, tripleCoinc, exposureDays, monumentalScale));
    }

    public boolean integrateMuons(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { imaged = false; }

    @Override protected boolean experiment(ServerPlayer player) {
        var r = evaluate();
        imaged = r.anomalyImaged();
        if (r.anomalyImaged() && player != null) {
            if (target == ScanTarget.KHUFU_PYRAMID_VOID) {
                GuideProgress.observeCentennial(player, 0);
                GuideProgress.awardAchievement(player, NuclearAchievement.SCANPYRAMIDS_BIG_VOID);
            } else {
                GuideProgress.observeCentennial(player, 1);
                GuideProgress.awardAchievement(player, NuclearAchievement.VOLCANO_CORIUM_MUOGRAPHY);
            }
            if (monumentalScale) GuideProgress.observeMonumental1to1(player);
        }
        syncVisuals();
        setChanged();
        return r.anomalyImaged();
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> target = ScanTarget.values()[(target.ordinal() + 1) % ScanTarget.values().length];
            case 1 -> tripleCoinc = !tripleCoinc;
            case 2 -> exposureDays = exposureDays >= 30 ? 1 : 30;
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> target.ordinal();
            case 1 -> exposureDays;
            case 2 -> (tripleCoinc ? 1 : 0) | (monumentalScale ? 2 : 0) | (imaged ? 4 : 0);
            case 3 -> (int) Math.round(evaluate().discoverySigma() * 10.0);
            case 4 -> (int) Math.round(evaluate().voidFluxExcessPct() * 10.0);
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Tgt", target.ordinal());
        tag.putBoolean("Co", tripleCoinc);
        tag.putInt("Day", exposureDays);
        tag.putBoolean("Img", imaged);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        target = ScanTarget.values()[Math.floorMod(tag.getInt("Tgt"), ScanTarget.values().length)];
        tripleCoinc = !tag.contains("Co") || tag.getBoolean("Co");
        exposureDays = tag.contains("Day") ? tag.getInt("Day") : 30;
        imaged = tag.getBoolean("Img");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putInt("Tgt", target.ordinal());
        tag.putBoolean("Img", imaged);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
