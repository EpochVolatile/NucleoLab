package com.nucleolab.quantum;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.quantum.BindingEnergySimulator;
import com.nucleolab.physics.quantum.BindingEnergySimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.quantum.QuantumContent.*;

/** Bethe–Weizsäcker SEMF Nuclear Binding Energy Curve & Supernova Iron-Wall Simulator Bench (13.0.0). */
public final class BindingEnergyBlockEntity extends LabMachine {
    private ReactionChannel channel = ReactionChannel.DT_FUSION;
    private boolean analyzed;

    BindingEnergyBlockEntity(BlockPos pos, BlockState state) {
        super(BINDING_ENTITY.get(), pos, state, BINDING_MENU);
    }

    public ReactionChannel channel() { return channel; }
    public boolean analyzed() { return analyzed; }

    public void configure(ReactionChannel ch) {
        channel = ch;
        syncVisuals();
        setChanged();
    }

    public BindingResult evaluate() {
        return BindingEnergySimulator.evaluate(channel);
    }

    public boolean runAnalysis(ServerPlayer player) {
        var r = evaluate();
        analyzed = true;
        if (player != null) {
            if (r.exothermic()) {
                GuideProgress.observeQuantumLab(player, 0);
            } else {
                GuideProgress.discoverNuclide(player, "fe56");
                GuideProgress.observeQuantumLab(player, 1);
                GuideProgress.awardAchievement(player, NuclearAchievement.IRON_PEAK_SUPERNOVA_WALL);
            }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> channel = ReactionChannel.values()[(channel.ordinal() + 1) % ReactionChannel.values().length];
            case 1 -> channel = ReactionChannel.DT_FUSION;
            case 2 -> channel = ReactionChannel.U235_FISSION;
            case 3 -> channel = ReactionChannel.IRON_WALL_FUSION;
            case 4 -> runAnalysis(player);
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> channel.ordinal();
            case 1 -> analyzed ? 1 : 0;
            case 2 -> stack(0).isEmpty() ? 0 : 1;
            case 3 -> (int) Math.round(BindingEnergySimulator.evaluate(channel).qValueMeV() * 10.0);
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Ch", channel.ordinal());
        tag.putBoolean("Ana", analyzed);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        channel = ReactionChannel.values()[Math.floorMod(tag.getInt("Ch"), ReactionChannel.values().length)];
        analyzed = tag.getBoolean("Ana");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putInt("Ch", channel.ordinal());
        tag.putBoolean("Ana", analyzed);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
