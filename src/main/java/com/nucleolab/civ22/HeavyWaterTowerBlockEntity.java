package com.nucleolab.civ22;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.civ22.HeavyWaterSeparationSimulator;
import com.nucleolab.physics.civ22.HeavyWaterSeparationSimulator.*;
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

/** 1:1 11x9x11 Heavy-Water (D2O) Girdler-Sulfide Isotope Separation Tower Console (32 C / 130 C H2S Exchange!). */
public final class HeavyWaterTowerBlockEntity extends HallConsole {
    private int routeIdx = 0; // 0=GS_H2S, 1=NH3_H2, 2=ELECTROLYSIS
    private boolean coldTower32C = true;
    private boolean hotTower130C = true;
    private boolean h2sContainment = true;
    private boolean vacuumDistill = true;

    public HeavyWaterTowerBlockEntity(BlockPos pos, BlockState state) {
        super(HEAVY_WATER_ENTITY.get(), pos, state, HEAVY_WATER_MENU,
                MonumentalKind.HEAVY_WATER_TOWER_1TO1, 5);
    }

    public IsotopeRoute route() {
        var all = IsotopeRoute.values();
        return all[Math.floorMod(routeIdx, all.length)];
    }

    public void configure(IsotopeRoute route, boolean cold, boolean hot, boolean h2sSafe, boolean distill) {
        routeIdx = route.ordinal();
        coldTower32C = cold;
        hotTower130C = hot;
        h2sContainment = h2sSafe;
        vacuumDistill = distill;
        sync();
        setChanged();
    }

    public SeparationResult evaluate() {
        return HeavyWaterSeparationSimulator.evaluate(new SeparationInput(
                route(), coldTower32C, hotTower130C, h2sContainment, vacuumDistill, monumentalScale));
    }

    public boolean runSeparationBatch(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.reactorGradeD2O() && res.productPurityPct() < 99.0) return false;
        if (player != null) {
            GuideProgress.discoverNuclide(player, "h2");
            GuideProgress.observeCiv22(player, monumentalScale ? 1 : 0);
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> routeIdx = Math.floorMod(routeIdx + 1, IsotopeRoute.values().length);
            case 1 -> coldTower32C = !coldTower32C;
            case 2 -> hotTower130C = !hotTower130C;
            case 3 -> h2sContainment = !h2sContainment;
            case 4 -> vacuumDistill = !vacuumDistill;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return i == 0 ? (Math.floorMod(routeIdx, 3)
                | ((coldTower32C ? 1 : 0) << 2) | ((hotTower130C ? 1 : 0) << 3)
                | ((h2sContainment ? 1 : 0) << 4) | ((vacuumDistill ? 1 : 0) << 5)
                | ((monumentalScale ? 1 : 0) << 6)) : 0;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Rte", Math.floorMod(routeIdx, IsotopeRoute.values().length));
        tag.putBoolean("Cold", coldTower32C);
        tag.putBoolean("Hot", hotTower130C);
        tag.putBoolean("H2S", h2sContainment);
        tag.putBoolean("Dist", vacuumDistill);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        if (tag.contains("Rte")) routeIdx = Math.floorMod(tag.getInt("Rte"), IsotopeRoute.values().length);
        if (tag.contains("Cold")) coldTower32C = tag.getBoolean("Cold");
        if (tag.contains("Hot")) hotTower130C = tag.getBoolean("Hot");
        if (tag.contains("H2S")) h2sContainment = tag.getBoolean("H2S");
        if (tag.contains("Dist")) vacuumDistill = tag.getBoolean("Dist");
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
