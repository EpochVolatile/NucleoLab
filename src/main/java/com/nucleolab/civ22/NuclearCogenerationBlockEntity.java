package com.nucleolab.civ22;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.civ22.NuclearCogenerationSimulator;
import com.nucleolab.physics.civ22.NuclearCogenerationSimulator.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.civ22.Civ22Content.*;

/** 1:1 11x9x11 Nuclear Desalination & District-Heating Cogeneration Plant Console (0.00 Bq/L 3-Loop Barrier!). */
public final class NuclearCogenerationBlockEntity extends HallConsole {
    private int modeIdx = 2; // 0=ELEC_ONLY, 1=MED_DESAL, 2=CITY_CHP
    private boolean barrierLoop = true;
    private boolean positivePressure = true;
    private boolean tritiumMonitor = true;

    public NuclearCogenerationBlockEntity(BlockPos pos, BlockState state) {
        super(COGENERATION_ENTITY.get(), pos, state, COGENERATION_MENU,
                MonumentalKind.NUCLEAR_DESALINATION_1TO1, 4);
    }

    public CogenMode mode() {
        var all = CogenMode.values();
        return all[Math.floorMod(modeIdx, all.length)];
    }

    public void configure(CogenMode mode, boolean barrier, boolean posP, boolean monitor) {
        modeIdx = mode.ordinal();
        barrierLoop = barrier;
        positivePressure = posP;
        tritiumMonitor = monitor;
        sync();
        setChanged();
    }

    public CogenResult evaluate() {
        return NuclearCogenerationSimulator.evaluate(new CogenInput(
                mode(), barrierLoop, positivePressure, tritiumMonitor, monumentalScale));
    }

    public boolean dispatchMunicipalDelivery(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.safeZeroBqDelivery()) return false;
        if (player != null) {
            if(monumentalScale&&res.freshwaterM3PerDay()>0)com.nucleolab.town.TownBook.irrigate(player,this);
            GuideProgress.observeCiv22(player, mode() == CogenMode.DISTRICT_HEAT_AND_DESAL ? 5 : 4);
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> modeIdx = Math.floorMod(modeIdx + 1, CogenMode.values().length);
            case 1 -> barrierLoop = !barrierLoop;
            case 2 -> positivePressure = !positivePressure;
            case 3 -> tritiumMonitor = !tritiumMonitor;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return i == 0 ? (Math.floorMod(modeIdx, 3)
                | ((barrierLoop ? 1 : 0) << 2) | ((positivePressure ? 1 : 0) << 3)
                | ((tritiumMonitor ? 1 : 0) << 4) | ((monumentalScale ? 1 : 0) << 5)) : 0;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Mode", Math.floorMod(modeIdx, CogenMode.values().length));
        tag.putBoolean("Bar", barrierLoop);
        tag.putBoolean("PosP", positivePressure);
        tag.putBoolean("Mon", tritiumMonitor);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        if (tag.contains("Mode")) modeIdx = Math.floorMod(tag.getInt("Mode"), CogenMode.values().length);
        if (tag.contains("Bar")) barrierLoop = tag.getBoolean("Bar");
        if (tag.contains("PosP")) positivePressure = tag.getBoolean("PosP");
        if (tag.contains("Mon")) tritiumMonitor = tag.getBoolean("Mon");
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
