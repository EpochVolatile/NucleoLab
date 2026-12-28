package com.nucleolab.grand20;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.grand20.NuclearElectricPropulsionSimulator;
import com.nucleolab.physics.grand20.NuclearElectricPropulsionSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.grand20.Grand20Content.*;

/** 1:1 13x9x13 Deep-Space 1 MWe Nuclear Electric Propulsion (NEP) Xenon Hall/Ion Thruster Bay Console. */
public final class NepThrusterBlockEntity extends HallConsole {
    private int thrusterIdx = 2; // 0=CHEMICAL, 1=HALL_XENON, 2=GRIDDED_ION_XE
    private int radTempIdx = 1;  // 0=450 K, 1=900 K, 2=1350 K
    private boolean xenonFeed = true;
    private boolean magneticNozzle = true;

    private static final int[] RAD_TEMPS = {450, 900, 1350};

    public NepThrusterBlockEntity(BlockPos pos, BlockState state) {
        super(NEP_THRUSTER_ENTITY.get(), pos, state, NEP_THRUSTER_MENU,
                MonumentalKind.NEP_THRUSTER_BAY_1TO1, 4);
    }

    public ThrusterType thruster() {
        var all = ThrusterType.values();
        return all[Math.floorMod(thrusterIdx, all.length)];
    }

    public int radiatorTempK() {
        return RAD_TEMPS[Math.floorMod(radTempIdx, RAD_TEMPS.length)];
    }

    public void configure(ThrusterType t, int radTempK, boolean xe, boolean nozzle) {
        thrusterIdx = t.ordinal();
        radTempIdx = radTempK <= 600 ? 0 : (radTempK >= 1200 ? 2 : 1);
        xenonFeed = xe;
        magneticNozzle = nozzle;
        sync();
        setChanged();
    }

    public NepResult evaluate() {
        return NuclearElectricPropulsionSimulator.evaluate(new NepInput(
                thruster(), radiatorTempK(), xenonFeed, magneticNozzle, monumentalScale));
    }

    public boolean testFireThruster(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.missionQualified()) return false;
        if (player != null) {
            GuideProgress.discoverNuclide(player, "xe131");
            GuideProgress.observeGrand20(player, 2);
            if (thruster() == ThrusterType.GRIDDED_ION_XE) GuideProgress.observeGrand20(player, 3);
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> thrusterIdx = Math.floorMod(thrusterIdx + 1, ThrusterType.values().length);
            case 1 -> radTempIdx = Math.floorMod(radTempIdx + 1, RAD_TEMPS.length);
            case 2 -> xenonFeed = !xenonFeed;
            case 3 -> magneticNozzle = !magneticNozzle;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return i == 0 ? (Math.floorMod(thrusterIdx, 3) | (Math.floorMod(radTempIdx, 3) << 2)
                | ((xenonFeed ? 1 : 0) << 4) | ((magneticNozzle ? 1 : 0) << 5)
                | ((monumentalScale ? 1 : 0) << 6)) : 0;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Thr", Math.floorMod(thrusterIdx, ThrusterType.values().length));
        tag.putInt("Tmp", Math.floorMod(radTempIdx, RAD_TEMPS.length));
        tag.putBoolean("Xe", xenonFeed);
        tag.putBoolean("Noz", magneticNozzle);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        if (tag.contains("Thr")) thrusterIdx = Math.floorMod(tag.getInt("Thr"), ThrusterType.values().length);
        if (tag.contains("Tmp")) radTempIdx = Math.floorMod(tag.getInt("Tmp"), RAD_TEMPS.length);
        if (tag.contains("Xe")) xenonFeed = tag.getBoolean("Xe");
        if (tag.contains("Noz")) magneticNozzle = tag.getBoolean("Noz");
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
