package com.nucleolab.engfrontier;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.engfrontier.DivertorHeatFluxSimulator;
import com.nucleolab.physics.engfrontier.DivertorHeatFluxSimulator.*;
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

/** 1:1 11x9x11 Tokamak Tungsten Monoblock Divertor Radiative Detachment & RMP ELM Control Console. */
public final class DivertorPlasmaBlockEntity extends HallConsole {
    private int gasIdx = 2; // 0=NONE, 1=NITROGEN_N2, 2=NEON_NE
    private boolean rmpCoils = true;
    private boolean waterCooling = true;
    private boolean tungstenArmor = true;

    public DivertorPlasmaBlockEntity(BlockPos pos, BlockState state) {
        super(DIVERTOR_PLASMA_ENTITY.get(), pos, state, DIVERTOR_PLASMA_MENU,
                MonumentalKind.DIVERTOR_TESTBED_1TO1, 4);
    }

    public ImpurityGas impurityGas() {
        var all = ImpurityGas.values();
        return all[Math.floorMod(gasIdx, all.length)];
    }

    public void configure(ImpurityGas gas, boolean rmp, boolean water, boolean tungsten) {
        gasIdx = gas.ordinal();
        rmpCoils = rmp;
        waterCooling = water;
        tungstenArmor = tungsten;
        sync();
        setChanged();
    }

    public DivertorResult evaluate() {
        return DivertorHeatFluxSimulator.evaluate(new DivertorInput(
                impurityGas(), rmpCoils, waterCooling, tungstenArmor, monumentalScale));
    }

    public boolean runDivertorPulse(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.detachedSafe()) return false;
        if (player != null) {
            GuideProgress.discoverNuclide(player, "w184");
            GuideProgress.observeEngFrontier(player, 4);
            if (res.elmSuppressed()) {
                GuideProgress.observeEngFrontier(player, 5);
            }
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> gasIdx = Math.floorMod(gasIdx + 1, ImpurityGas.values().length);
            case 1 -> rmpCoils = !rmpCoils;
            case 2 -> waterCooling = !waterCooling;
            case 3 -> tungstenArmor = !tungstenArmor;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return i == 0 ? (Math.floorMod(gasIdx, 3) | ((rmpCoils ? 1 : 0) << 2)
                | ((waterCooling ? 1 : 0) << 3) | ((tungstenArmor ? 1 : 0) << 4)
                | ((monumentalScale ? 1 : 0) << 5)) : 0;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Gas", Math.floorMod(gasIdx, ImpurityGas.values().length));
        tag.putBoolean("Rmp", rmpCoils);
        tag.putBoolean("Wtr", waterCooling);
        tag.putBoolean("W184", tungstenArmor);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        if (tag.contains("Gas")) gasIdx = Math.floorMod(tag.getInt("Gas"), ImpurityGas.values().length);
        if (tag.contains("Rmp")) rmpCoils = tag.getBoolean("Rmp");
        if (tag.contains("Wtr")) waterCooling = tag.getBoolean("Wtr");
        if (tag.contains("W184")) tungstenArmor = tag.getBoolean("W184");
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
