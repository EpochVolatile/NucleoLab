package com.nucleolab.engfrontier;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.engfrontier.MsrChemistrySimulator;
import com.nucleolab.physics.engfrontier.MsrChemistrySimulator.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.engfrontier.EngFrontierContent.*;

/** 1:1 11x9x11 Molten-Salt Thorium FLiBe Redox, Online He-Sparging & Pa-233 Holdup Loop Console. */
public final class MsrChemistryBlockEntity extends HallConsole {
    private boolean enrichedLi7 = true;
    private int redoxIdx = 1; // 0=OXIDIZING, 1=BALANCED_BE, 2=OVER_REDUCING
    private boolean heSparging = true;
    private boolean pa233Holdup = true;

    public MsrChemistryBlockEntity(BlockPos pos, BlockState state) {
        super(MSR_CHEMISTRY_ENTITY.get(), pos, state, MSR_CHEMISTRY_MENU,
                MonumentalKind.MSR_CHEMISTRY_LOOP_1TO1, 4);
    }

    public RedoxMode redoxMode() {
        var all = RedoxMode.values();
        return all[Math.floorMod(redoxIdx, all.length)];
    }

    public void configure(boolean li7, RedoxMode redox, boolean sparging, boolean pa233) {
        enrichedLi7 = li7;
        redoxIdx = redox.ordinal();
        heSparging = sparging;
        pa233Holdup = pa233;
        sync();
        setChanged();
    }

    public MsrChemResult evaluate() {
        return MsrChemistrySimulator.evaluate(new MsrChemInput(
                enrichedLi7, redoxMode(), heSparging, pa233Holdup, monumentalScale));
    }

    public boolean runSaltChemistry(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.chemistryOptimal()) return false;
        if (player != null) {
            GuideProgress.discoverNuclide(player, "li7");
            GuideProgress.observeEngFrontier(player, 2);
            GuideProgress.observeEngFrontier(player, 3);
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> enrichedLi7 = !enrichedLi7;
            case 1 -> redoxIdx = Math.floorMod(redoxIdx + 1, RedoxMode.values().length);
            case 2 -> heSparging = !heSparging;
            case 3 -> pa233Holdup = !pa233Holdup;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return i == 0 ? (Math.floorMod(redoxIdx, 3) | ((enrichedLi7 ? 1 : 0) << 2)
                | ((heSparging ? 1 : 0) << 3) | ((pa233Holdup ? 1 : 0) << 4)
                | ((monumentalScale ? 1 : 0) << 5)) : 0;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putBoolean("Li7", enrichedLi7);
        tag.putInt("Rdx", Math.floorMod(redoxIdx, RedoxMode.values().length));
        tag.putBoolean("Spg", heSparging);
        tag.putBoolean("Pa", pa233Holdup);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        if (tag.contains("Li7")) enrichedLi7 = tag.getBoolean("Li7");
        if (tag.contains("Rdx")) redoxIdx = Math.floorMod(tag.getInt("Rdx"), RedoxMode.values().length);
        if (tag.contains("Spg")) heSparging = tag.getBoolean("Spg");
        if (tag.contains("Pa")) pa233Holdup = tag.getBoolean("Pa");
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
