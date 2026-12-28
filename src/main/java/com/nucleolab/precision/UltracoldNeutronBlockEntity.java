package com.nucleolab.precision;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.precision.UltracoldNeutronSimulator;
import com.nucleolab.physics.precision.UltracoldNeutronSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.precision.PrecisionContent.*;

/** 1:1 9x9x9 Ultracold Neutron (UCN) Halbach Magnetic Bottle & 10-Second Neutron Lifetime Puzzle Console. */
public final class UltracoldNeutronBlockEntity extends HallConsole {
    private boolean beamMethod = false; // false = Bottle (877.75 s), true = Beam (887.7 s)
    private int energyNeV = 150;
    private boolean halbachTrap = true;
    private boolean solidD2Source = true;

    public UltracoldNeutronBlockEntity(BlockPos pos, BlockState state) {
        super(UCN_ENTITY.get(), pos, state, UCN_MENU,
                MonumentalKind.UCN_BOTTLE_1TO1, 4);
    }

    public void configure(MeasurementMethod method, int eNeV, boolean halbach, boolean solidD2) {
        beamMethod = method == MeasurementMethod.COLD_BEAM_PROTON_TRAP;
        energyNeV = Math.clamp(eNeV, 50, 900);
        halbachTrap = halbach;
        solidD2Source = solidD2;
        sync();
        setChanged();
    }

    public UcnResult evaluate() {
        return UltracoldNeutronSimulator.evaluate(new UcnInput(
                beamMethod ? MeasurementMethod.COLD_BEAM_PROTON_TRAP : MeasurementMethod.MAGNETIC_BOTTLE_UCNTAU,
                energyNeV, halbachTrap, solidD2Source, monumentalScale));
    }

    public boolean runLifetimeMeasurement(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.ucnTrappedCleanly()) return false;
        if (player != null) {
            GuideProgress.observePrecisionFrontier(player, beamMethod ? 3 : 2);
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> beamMethod = !beamMethod;
            case 1 -> energyNeV = energyNeV <= 300 ? 600 : 150;
            case 2 -> halbachTrap = !halbachTrap;
            case 3 -> solidD2Source = !solidD2Source;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (beamMethod ? 1 : 0) | (halbachTrap ? 2 : 0) | (solidD2Source ? 4 : 0) | (monumentalScale ? 8 : 0);
            case 1 -> energyNeV;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putBoolean("Beam", beamMethod);
        tag.putInt("NeV", energyNeV);
        tag.putBoolean("Hal", halbachTrap);
        tag.putBoolean("D2", solidD2Source);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        beamMethod = tag.getBoolean("Beam");
        if (tag.contains("NeV")) energyNeV = Math.clamp(tag.getInt("NeV"), 50, 900);
        if (tag.contains("Hal")) halbachTrap = tag.getBoolean("Hal");
        if (tag.contains("D2")) solidD2Source = tag.getBoolean("D2");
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
