package com.nucleolab.quantum;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.quantum.PenningTrapSimulator;
import com.nucleolab.physics.quantum.PenningTrapSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.quantum.QuantumContent.*;

/** 7-Tesla Cryogenic Penning Trap Mass Spectrometer (scales to 1:1 7x7x7 Superconducting Trap Bore!). */
public final class PenningTrapBlockEntity extends HallConsole {
    private TrappedIon ion = TrappedIon.LI11_HALO;
    private int bFieldTenthsT = 70; // 7.0 T
    private boolean quadrupoleOn = true;
    private boolean uhvCryoOn = true;
    private int rfDetuneHz = 0;
    private boolean resonanceLocked;

    PenningTrapBlockEntity(BlockPos pos, BlockState state) {
        super(PENNING_ENTITY.get(), pos, state, PENNING_MENU,
                MonumentalKind.PENNING_TRAP_1TO1, 5);
    }

    public TrappedIon ion() {
        if(measuredHall()) {
            if(acceptsSample(stack(0),"sn132"))return TrappedIon.SN132_DOUBLY_MAGIC;
            if(acceptsSample(stack(0),"li11"))return TrappedIon.LI11_HALO;
            if(stack(0).is(com.nucleolab.cosmos.CosmosContent.ANTIMATTER_CONTAINMENT_FLASK.get()))return TrappedIon.ANTIPROTON_CPT;
        }
        return ion;
    }
    public boolean resonanceLocked() { return resonanceLocked; }

    public void configure(TrappedIon target, double bT, boolean quad, boolean uhv, int detuneHz) {
        ion = target;
        bFieldTenthsT = (int) Math.round(Math.clamp(bT, 0.0, 12.0) * 10.0);
        quadrupoleOn = quad;
        uhvCryoOn = uhv;
        rfDetuneHz = Math.clamp(detuneHz, -50, 50);
        syncVisuals();
        setChanged();
    }

    public TrapResult evaluate() {
        return PenningTrapSimulator.evaluate(new TrapInput(
                ion(), bFieldTenthsT / 10.0, quadrupoleOn && mounted(), uhvCryoOn, rfDetuneHz, monumentalScale));
    }

    public boolean weighIon(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { resonanceLocked = false; }

    @Override protected boolean experiment(ServerPlayer player) {
        var r = evaluate();
        resonanceLocked = r.massDefectMeasured();
        if (r.massDefectMeasured() && player != null) {
            if (ion() == TrappedIon.LI11_HALO) {
                GuideProgress.discoverNuclide(player, "li11");
                GuideProgress.observeQuantumLab(player, 2);
                GuideProgress.awardAchievement(player, NuclearAchievement.LI11_NEUTRON_HALO);
            } else if (ion() == TrappedIon.SN132_DOUBLY_MAGIC) {
                GuideProgress.discoverNuclide(player, "sn132");
                GuideProgress.observeQuantumLab(player, 3);
                GuideProgress.awardAchievement(player, NuclearAchievement.DOUBLY_MAGIC_SN132);
            } else {
                GuideProgress.observeQuantumLab(player, 3);
                GuideProgress.awardAchievement(player, NuclearAchievement.ANTIPROTON_CPT_SYMMETRY);
            }
            if (monumentalScale) GuideProgress.observeMonumental1to1(player);
        }
        syncVisuals();
        setChanged();
        return r.massDefectMeasured();
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> ion = TrappedIon.values()[(ion.ordinal() + 1) % TrappedIon.values().length];
            case 1 -> bFieldTenthsT = bFieldTenthsT >= 60 ? 15 : 70;
            case 2 -> quadrupoleOn = !quadrupoleOn;
            case 3 -> uhvCryoOn = !uhvCryoOn;
            case 4 -> rfDetuneHz = rfDetuneHz == 0 ? 25 : 0;
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> ion().ordinal();
            case 1 -> bFieldTenthsT;
            case 2 -> rfDetuneHz;
            case 3 -> (quadrupoleOn ? 1 : 0) | (uhvCryoOn ? 2 : 0) | (monumentalScale ? 4 : 0);
            case 4 -> resonanceLocked ? 1 : 0;
            case 5 -> stack(0).isEmpty() ? 0 : 1;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Ion", ion.ordinal());
        tag.putInt("B10", bFieldTenthsT);
        tag.putBoolean("Quad", quadrupoleOn);
        tag.putBoolean("Uhv", uhvCryoOn);
        tag.putInt("Det", rfDetuneHz);
        tag.putBoolean("Lock", resonanceLocked);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        ion = TrappedIon.values()[Math.floorMod(tag.getInt("Ion"), TrappedIon.values().length)];
        bFieldTenthsT = tag.contains("B10") ? tag.getInt("B10") : 70;
        quadrupoleOn = !tag.contains("Quad") || tag.getBoolean("Quad");
        uhvCryoOn = !tag.contains("Uhv") || tag.getBoolean("Uhv");
        rfDetuneHz = tag.contains("Det") ? tag.getInt("Det") : 0;
        resonanceLocked = tag.getBoolean("Lock");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putInt("Ion", ion.ordinal());
        tag.putBoolean("Lock", resonanceLocked);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
