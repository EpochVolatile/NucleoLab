package com.nucleolab.accelerator;

import com.nucleolab.frontier.HallConsole;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.accelerator.AcceleratorLadderSimulator;
import com.nucleolab.physics.accelerator.AcceleratorLadderSimulator.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.accelerator.AcceleratorContent.*;

/**
 * Dual-Mode Linear Injector Station:
 *  Mode 0: Tandem Van de Graaff Electrostatic Accelerator (SF6 gas + Carbon Stripper Foil -> (1+q)*V MeV!)
 *  Mode 1: Superconducting LINAC (RFQ -> DTL -> 2 K Liquid-He Niobium SRF cavities -> 250+ MeV CW beam!)
 */
public final class TandemLinacBlockEntity extends HallConsole {
    private boolean linacMode = false;
    private int terminalMv = 10;
    private int chargeQ = 4;
    private boolean sf6OrCryoOn = true;
    private boolean rfSyncOn = true;
    private int srfGradientMvM = 25;
    private boolean visualActive;


    TandemLinacBlockEntity(BlockPos pos, BlockState state) {
        super(TANDEM_LINAC_ENTITY.get(), pos, state, TANDEM_LINAC_MENU, MonumentalKind.LINAC_RING_1TO1, 4);
    }

    public boolean visualActive() { return visualActive; }
    public boolean linacMode() { return linacMode; }

    public void configureTandem(int mv, int q, boolean sf6) {
        linacMode = false;
        terminalMv = Math.clamp(mv, 1, 16);
        chargeQ = Math.clamp(q, 1, 8);
        sf6OrCryoOn = sf6;
        syncVisuals();
        setChanged();
    }

    public void configureLinac(int gradMvM, boolean cryo2K, boolean rfSync) {
        linacMode = true;
        srfGradientMvM = Math.clamp(gradMvM, 5, 42);
        sf6OrCryoOn = cryo2K;
        rfSyncOn = rfSync;
        syncVisuals();
        setChanged();
    }

    public TandemResult evaluateTandem() {
        return AcceleratorLadderSimulator.evaluateTandem(new TandemInput(
                terminalMv, chargeQ, stack(0).is(CARBON_STRIPPER_FOIL.get()), sf6OrCryoOn));
    }

    public LinacResult evaluateLinac() {
        int cavities = stack(0).is(NIOBIUM_SRF_CAVITY.get()) ? Math.max(8, stack(0).getCount() * 4) : 0;
        return AcceleratorLadderSimulator.evaluateLinac(new LinacInput(
                Math.max(1, cavities), srfGradientMvM, sf6OrCryoOn, rfSyncOn, cavities > 0));
    }

    public boolean fireBeam(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { visualActive = false; }

    @Override protected boolean experiment(ServerPlayer player) {
        boolean ok;
        if (!linacMode) {
            ok = evaluateTandem().beamExtracted();
            if (ok && player != null) GuideProgress.observeTandemLinac(player, false);
        } else {
            ok = stack(0).is(NIOBIUM_SRF_CAVITY.get()) && evaluateLinac().beamExtracted();
            if (ok && player != null) GuideProgress.observeTandemLinac(player, true);
        }
        if (ok && monumentalScale && player != null) GuideProgress.observeMonumental1to1(player);
        visualActive = ok;
        syncVisuals();
        setChanged();
        return ok;
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) {
            sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> linacMode = !linacMode;
            case 1 -> {
                if (!linacMode) terminalMv = terminalMv >= 15 ? 4 : terminalMv + 3;
                else srfGradientMvM = srfGradientMvM >= 38 ? 15 : srfGradientMvM + 5;
            }
            case 2 -> sf6OrCryoOn = !sf6OrCryoOn;
            case 3 -> rfSyncOn = !rfSyncOn;
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (linacMode ? 1 : 0) | (sf6OrCryoOn ? 2 : 0) | (rfSyncOn ? 4 : 0)
                    | (stack(0).is(CARBON_STRIPPER_FOIL.get()) ? 8 : 0)
                    | (stack(0).is(NIOBIUM_SRF_CAVITY.get()) ? 16 : 0);
            case 1 -> terminalMv;
            case 2 -> chargeQ;
            case 3 -> srfGradientMvM;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putBoolean("Linac", linacMode);
        tag.putInt("Mv", terminalMv);
        tag.putInt("Q", chargeQ);
        tag.putBoolean("GasCryo", sf6OrCryoOn);
        tag.putBoolean("Sync", rfSyncOn);
        tag.putInt("Grad", srfGradientMvM);
        tag.putBoolean("Act", visualActive);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        linacMode = tag.getBoolean("Linac");
        terminalMv = tag.contains("Mv") ? tag.getInt("Mv") : 10;
        chargeQ = tag.contains("Q") ? tag.getInt("Q") : 4;
        sf6OrCryoOn = !tag.contains("GasCryo") || tag.getBoolean("GasCryo");
        rfSyncOn = !tag.contains("Sync") || tag.getBoolean("Sync");
        srfGradientMvM = tag.contains("Grad") ? tag.getInt("Grad") : 25;
        visualActive = tag.getBoolean("Act");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Linac", linacMode);
        tag.putBoolean("Act", visualActive);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
