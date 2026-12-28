package com.nucleolab.advancedeng;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.advancedeng.ForensicsAndInterdisciplinarySimulator;
import com.nucleolab.physics.advancedeng.ForensicsAndInterdisciplinarySimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.advancedeng.AdvancedEngContent.*;

/** Dual-Mode Aerospace Heavy-Ion SEE (Commercial vs TMR Rad-Hard Chip) & Industrial X/Gamma vs Neutron NDT Radiography. */
public final class AerospaceNdtBlockEntity extends LabMachine {
    private boolean ndtMode = false;
    private int heavyIonLet = 45;
    private NdtBeamType beam = NdtBeamType.THERMAL_NEUTRON;
    private NdtTargetDefect defect = NdtTargetDefect.WATER_CHANNEL_INSIDE_STEEL;
    private boolean visualPassed;

    AerospaceNdtBlockEntity(BlockPos pos, BlockState state) {
        super(AEROSPACE_NDT_ENTITY.get(), pos, state, AEROSPACE_NDT_MENU);
    }

    public boolean visualPassed() { return visualPassed; }
    public boolean ndtMode() { return ndtMode; }

    public void configureSee(int letMeV) {
        ndtMode = false;
        heavyIonLet = Math.clamp(letMeV, 5, 90);
        syncVisuals();
        setChanged();
    }

    public void configureNdt(NdtBeamType b, NdtTargetDefect d) {
        ndtMode = true;
        beam = b;
        defect = d;
        syncVisuals();
        setChanged();
    }

    public boolean runScan(ServerPlayer player) {
        if(!sampleReady(ndtMode?stack(0).is(net.minecraft.world.item.Items.IRON_INGOT):stack(0).is(TMR_RADHARD_CHIP.get()),
                player,ndtMode?"ndt":"see"))return false;
        boolean ok;
        if (!ndtMode) {
            var r = ForensicsAndInterdisciplinarySimulator.evaluateAerospaceSee(new SeeInput(
                    heavyIonLet, stack(0).is(TMR_RADHARD_CHIP.get())));
            ok = r.missionSurvived();
            if (ok && player != null) GuideProgress.observeUltimate(player, 9);
        } else {
            var r = ForensicsAndInterdisciplinarySimulator.evaluateNdt(beam, defect);
            ok = r.defectResolved();
            if(ok)reportSample("ndt",beam+" · "+defect+" · "+r.contrastPct()+"%");
            if (ok && defect == NdtTargetDefect.WATER_CHANNEL_INSIDE_STEEL && player != null) {
                GuideProgress.observeUltimate(player, 10);
            }
        }
        visualPassed = ok;
        if(ok&&!ndtMode)reportSample("see","LET "+heavyIonLet);
        syncVisuals();
        setChanged();
        return ok;
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> ndtMode = !ndtMode;
            case 1 -> {
                if (!ndtMode) heavyIonLet = heavyIonLet >= 75 ? 15 : heavyIonLet + 30;
                else beam = beam == NdtBeamType.X_GAMMA_RAY ? NdtBeamType.THERMAL_NEUTRON : NdtBeamType.X_GAMMA_RAY;
            }
            case 2 -> {
                if (ndtMode) defect = defect == NdtTargetDefect.STEEL_WELD_CRACK
                        ? NdtTargetDefect.WATER_CHANNEL_INSIDE_STEEL : NdtTargetDefect.STEEL_WELD_CRACK;
            }
            case 3 -> runScan(player);
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (ndtMode ? 1 : 0) | (stack(0).is(TMR_RADHARD_CHIP.get()) ? 2 : 0)
                    | (beam.ordinal() << 2) | (defect.ordinal() << 3);
            case 1 -> heavyIonLet;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putBoolean("Ndt", ndtMode);
        tag.putInt("Let", heavyIonLet);
        tag.putInt("Beam", beam.ordinal());
        tag.putInt("Def", defect.ordinal());
        tag.putBoolean("Vis", visualPassed);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        ndtMode = tag.getBoolean("Ndt");
        heavyIonLet = tag.contains("Let") ? tag.getInt("Let") : 45;
        beam = NdtBeamType.values()[Math.floorMod(tag.getInt("Beam"), 2)];
        defect = NdtTargetDefect.values()[Math.floorMod(tag.getInt("Def"), 2)];
        visualPassed = tag.getBoolean("Vis");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Vis", visualPassed);
        tag.putBoolean("Ndt", ndtMode);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
