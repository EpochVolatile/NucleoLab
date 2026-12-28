package com.nucleolab.cosmos;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.cosmos.AntimatterFactorySimulator;
import com.nucleolab.physics.cosmos.AntimatterFactorySimulator.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.cosmos.CosmosContent.*;

/** 1:1 11x9x11 CERN AD/ELENA & ALPHA-g Antihydrogen Gravity Drop Tower Console. */
public final class AntimatterTrapBlockEntity extends HallConsole {
    private boolean laserMode = false;
    private boolean elenaOn = true;
    private boolean ioffeTrapOn = true;
    private boolean cryo4KOn = true;

    public AntimatterTrapBlockEntity(BlockPos pos, BlockState state) {
        super(ANTIMATTER_ENTITY.get(), pos, state, ANTIMATTER_MENU,
                MonumentalKind.ALPHA_G_TOWER_1TO1, 4);
    }

    public void configure(ExperimentMode mode, boolean elena, boolean ioffe, boolean cryo4k) {
        laserMode = mode == ExperimentMode.LASER_1S2S_CPT;
        elenaOn = elena;
        ioffeTrapOn = ioffe;
        cryo4KOn = cryo4k;
        sync();
        setChanged();
    }

    public AntimatterResult evaluate() {
        return AntimatterFactorySimulator.evaluate(new AntimatterInput(
                laserMode ? ExperimentMode.LASER_1S2S_CPT : ExperimentMode.ALPHA_G_GRAVITY_DROP,
                elenaOn, ioffeTrapOn, cryo4KOn, monumentalScale));
    }

    public boolean releaseAntihydrogen(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.gravityOrCptVerified()) return false;
        if (player != null) {
            GuideProgress.observeCosmosDome(player, laserMode ? 1 : 0);
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> laserMode = !laserMode;
            case 1 -> elenaOn = !elenaOn;
            case 2 -> ioffeTrapOn = !ioffeTrapOn;
            case 3 -> cryo4KOn = !cryo4KOn;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return i == 0 ? ((laserMode ? 1 : 0) | (elenaOn ? 2 : 0) | (ioffeTrapOn ? 4 : 0)
                | (cryo4KOn ? 8 : 0) | (monumentalScale ? 16 : 0)) : 0;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putBoolean("Lsr", laserMode);
        tag.putBoolean("Eln", elenaOn);
        tag.putBoolean("Iof", ioffeTrapOn);
        tag.putBoolean("Cry", cryo4KOn);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        laserMode = tag.getBoolean("Lsr");
        if (tag.contains("Eln")) elenaOn = tag.getBoolean("Eln");
        if (tag.contains("Iof")) ioffeTrapOn = tag.getBoolean("Iof");
        if (tag.contains("Cry")) cryo4KOn = tag.getBoolean("Cry");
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
