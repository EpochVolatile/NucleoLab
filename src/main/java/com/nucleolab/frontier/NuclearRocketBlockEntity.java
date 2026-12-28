package com.nucleolab.frontier;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.frontier.SpaceNuclearSimulator;
import com.nucleolab.physics.frontier.SpaceNuclearSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.frontier.FrontierContent.*;

/** 1:1 Scale Nuclear Thermal Rocket (NERVA / DRACO) Test Stand BlockEntity. */
public final class NuclearRocketBlockEntity extends HallConsole {
    private PropellantGas gas = PropellantGas.LIQUID_HYDROGEN;
    private int coreTempK = 2700;
    private boolean nozzleOn = true;
    private boolean visualFiring;

    NuclearRocketBlockEntity(BlockPos pos, BlockState state) {
        super(NUCLEAR_ROCKET_ENTITY.get(), pos, state, ROCKET_MENU,
                MonumentalKind.NTR_ROCKET_STAND_1TO1, 3);
    }

    public boolean visualFiring() { return visualFiring; }

    public void configure(PropellantGas propellant, int tempK, boolean nozzle) {
        gas = propellant;
        coreTempK = Math.clamp(tempK, 1200, 3200);
        nozzleOn = nozzle;
        syncVisuals();
        setChanged();
    }

    public boolean fireStaticTest(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { visualFiring = false; }

    @Override protected boolean experiment(ServerPlayer player) {
        boolean hasFuel = stack(0).is(CARBIDE_NTR_FUEL_ROD.get());
        boolean hasLh2 = stack(1).is(LIQUID_HYDROGEN_TANK.get());
        var effectiveGas = (gas == PropellantGas.LIQUID_HYDROGEN && !hasLh2) ? PropellantGas.WATER_STEAM : gas;
        // A bound stand must have both the physical nozzle and its control enabled.
        boolean nozzlePresent = nozzleOn || (!monumentalScale && MonumentalScanner.scan(
                level, worldPosition, MonumentalKind.NTR_ROCKET_STAND_1TO1).subsystemsMatched() >= 1);
        var r = SpaceNuclearSimulator.evaluateNtr(new NtrInput(effectiveGas, coreTempK, 900.0, hasFuel, nozzlePresent));
        visualFiring = r.highIspQualified();
        if (r.highIspQualified() && player != null) {
            GuideProgress.observeFrontier(player, 0);
            if (monumentalScale) GuideProgress.observeMonumental1to1(player);
        }
        syncVisuals();
        setChanged();
        return r.highIspQualified();
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> gas = PropellantGas.values()[(gas.ordinal() + 1) % PropellantGas.values().length];
            case 1 -> coreTempK = coreTempK >= 3050 ? 2200 : coreTempK + 250;
            case 2 -> nozzleOn = !nozzleOn;
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> gas.ordinal();
            case 1 -> coreTempK;
            case 2 -> (nozzleOn ? 1 : 0) | (stack(0).is(CARBIDE_NTR_FUEL_ROD.get()) ? 2 : 0)
                    | (stack(1).is(LIQUID_HYDROGEN_TANK.get()) ? 4 : 0) | (monumentalScale ? 8 : 0);
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Gas", gas.ordinal());
        tag.putInt("Temp", coreTempK);
        tag.putBoolean("Noz", nozzleOn);
        tag.putBoolean("Fire", visualFiring);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        gas = PropellantGas.values()[Math.floorMod(tag.getInt("Gas"), PropellantGas.values().length)];
        coreTempK = tag.contains("Temp") ? tag.getInt("Temp") : 2700;
        nozzleOn = !tag.contains("Noz") || tag.getBoolean("Noz");
        visualFiring = tag.getBoolean("Fire");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Fire", visualFiring);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
