package com.nucleolab.nobel;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.nobel.MossbauerGravitySimulator;
import com.nucleolab.physics.nobel.MossbauerGravitySimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.nobel.NobelContent.*;

/** Mössbauer 14.41 keV Recoilless Resonance & Pound–Rebka 19 m Gravitational Redshift Tower Console! */
public final class MossbauerTowerBlockEntity extends HallConsole {
    private boolean solidLattice = true;
    private int towerHeightM = 19;      // 19 m 1:1 vertical Jefferson Tower shaft
    private int velocityHundredthsUm = 62; // 0.62 µm/s exact g*H/c compensation for H = 19 m!
    private boolean zeemanSplit = false;
    private boolean visualLocked;

    MossbauerTowerBlockEntity(BlockPos pos, BlockState state) {
        super(MOSSBAUER_ENTITY.get(), pos, state, MOSSBAUER_MENU,
                MonumentalKind.POUND_REBKA_TOWER_1TO1, 4);
    }

    public boolean visualLocked() { return visualLocked; }
    public boolean zeemanSplit() { return zeemanSplit; }

    public void configure(boolean solid, int heightM, double velUmSec, boolean zeeman) {
        solidLattice = solid;
        towerHeightM = Math.clamp(heightM, 1, 25);
        velocityHundredthsUm = (int) Math.round(Math.clamp(velUmSec, 0.0, 2.0) * 100.0);
        zeemanSplit = zeeman;
        syncVisuals();
        setChanged();
    }

    public boolean hasCo57Source() {
        return stack(0).is(CO57_MOSSBAUER_FOIL.get()) || acceptsSample(stack(0), "co57");
    }

    public MossbauerResult evaluate() {
        return MossbauerGravitySimulator.evaluate(new MossbauerInput(
                hasCo57Source(), solidLattice, towerHeightM, velocityHundredthsUm / 100.0,
                zeemanSplit, monumentalScale));
    }

    public boolean measureRedshift(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { visualLocked = false; }

    @Override protected boolean experiment(ServerPlayer player) {
        var r = evaluate();
        visualLocked = r.gravityRedshiftMeasured();
        if (r.gravityRedshiftMeasured() && player != null) {
            GuideProgress.observeNobelHall(player, 4);
            GuideProgress.discoverNuclide(player, "co57");
            GuideProgress.discoverNuclide(player, "bi209");
            if (monumentalScale) GuideProgress.observeMonumental1to1(player);
        }
        syncVisuals();
        setChanged();
        return r.gravityRedshiftMeasured();
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> solidLattice = !solidLattice;
            case 1 -> towerHeightM = towerHeightM >= 19 ? 2 : 19;
            case 2 -> velocityHundredthsUm = velocityHundredthsUm == 62 ? 0 : 62; // Toggle 0.62 µm/s vs 0.00 µm/s!
            case 3 -> zeemanSplit = !zeemanSplit;
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> towerHeightM;
            case 1 -> velocityHundredthsUm;
            case 2 -> (solidLattice ? 1 : 0) | (zeemanSplit ? 2 : 0) | (hasCo57Source() ? 4 : 0) | (monumentalScale ? 8 : 0);
            case 3 -> visualLocked ? 1 : 0;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putBoolean("Sol", solidLattice);
        tag.putInt("H", towerHeightM);
        tag.putInt("Vel", velocityHundredthsUm);
        tag.putBoolean("Zee", zeemanSplit);
        tag.putBoolean("Vis", visualLocked);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        solidLattice = !tag.contains("Sol") || tag.getBoolean("Sol");
        towerHeightM = tag.contains("H") ? tag.getInt("H") : 19;
        velocityHundredthsUm = tag.contains("Vel") ? tag.getInt("Vel") : 62;
        zeemanSplit = tag.getBoolean("Zee");
        visualLocked = tag.getBoolean("Vis");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Zee", zeemanSplit);
        tag.putBoolean("Vis", visualLocked);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
