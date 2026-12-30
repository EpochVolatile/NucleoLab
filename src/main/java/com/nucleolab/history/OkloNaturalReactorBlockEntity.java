package com.nucleolab.history;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.history.OkloNaturalReactorSimulator;
import com.nucleolab.physics.history.OkloNaturalReactorSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.history.HistoryContent.*;

/** 1:1 11x9x11 Oklo Natural Nuclear Fission Reactor Console (Gabon, 1.7 Billion Years Ago). */
public final class OkloNaturalReactorBlockEntity extends HallConsole {
    private int ageTenthsGa = 17;      // 0 = Today (0.72% U-235), 17 = 1.7 Ga (3.11% U-235!)
    private boolean groundwaterFlooded = true;
    private boolean claySealIntact = true;

    public OkloNaturalReactorBlockEntity(BlockPos pos, BlockState state) {
        super(OKLO_ENTITY.get(), pos, state, OKLO_MENU,
                MonumentalKind.OKLO_REACTOR_1TO1, 3);
    }

    public void configure(int ageTenths, boolean flooded, boolean clayIntact) {
        ageTenthsGa = Math.clamp(ageTenths, 0, 20);
        groundwaterFlooded = flooded;
        claySealIntact = clayIntact;
        sync();
        setChanged();
    }

    public OkloResult evaluate() {
        return OkloNaturalReactorSimulator.evaluate(new OkloInput(
                ageTenthsGa / 10.0, groundwaterFlooded, claySealIntact, monumentalScale));
    }

    public boolean runGeologicalCycle(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.naturalCriticalityAchieved()) return false;
        if (player != null) {
            GuideProgress.observeHistoryMuseum(player, 0);
            com.nucleolab.museum.Archive.observe(player,com.nucleolab.museum.Piece.OKLO,"oklo",ageTenthsGa/10.0,res.kEff(),0);
            if (res.geyserSelfRegulated()) GuideProgress.observeHistoryMuseum(player, 1);
            if (res.clayContainmentVerified()) GuideProgress.observeHistoryMuseum(player, 2);
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> ageTenthsGa = ageTenthsGa >= 17 ? 0 : 17;
            case 1 -> groundwaterFlooded = !groundwaterFlooded;
            case 2 -> claySealIntact = !claySealIntact;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (groundwaterFlooded ? 1 : 0) | (claySealIntact ? 2 : 0) | (monumentalScale ? 4 : 0);
            case 1 -> ageTenthsGa;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Age", ageTenthsGa);
        tag.putBoolean("H2O", groundwaterFlooded);
        tag.putBoolean("Clay", claySealIntact);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        if (tag.contains("Age")) ageTenthsGa = Math.clamp(tag.getInt("Age"), 0, 20);
        if (tag.contains("H2O")) groundwaterFlooded = tag.getBoolean("H2O");
        if (tag.contains("Clay")) claySealIntact = tag.getBoolean("Clay");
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
