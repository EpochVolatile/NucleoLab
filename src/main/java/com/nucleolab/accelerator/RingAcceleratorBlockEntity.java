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
 * Three-Mode Circular & Plasma Frontier Accelerator Console:
 *  Mode 0: Isochronous Spiral-Sector Cyclotron (radial B(r) overcoming relativistic phase slip!)
 *  Mode 1: Synchrotron Storage Ring (B(t)-f_RF(t) ramp, FODO Tune Q resonance -> BLM Beam Dump!)
 *  Mode 2: Laser Wakefield Plasma Bench (LWFA GeV/m vs 25 MV/m SRF contrast!)
 */
public final class RingAcceleratorBlockEntity extends HallConsole {
    private int modeOrdinal = 0; // 0=Isochronous Cyclotron, 1=Synchrotron Ring, 2=LWFA
    private int targetEnergy = 120; // MeV for cyclotron, GeV*10 for synchrotron
    private boolean isoOrSyncRampOn = true;
    private boolean spiralOrSextupoleOn = true;
    private int tuneQ100 = 423; // 4.23 safe working point vs 450 (4.50 half-integer resonance!)
    private boolean visualStored;


    RingAcceleratorBlockEntity(BlockPos pos, BlockState state) {
        super(RING_ACCEL_ENTITY.get(), pos, state, RING_ACCEL_MENU, MonumentalKind.LINAC_RING_1TO1, 4);
    }

    public int modeOrdinal() { return modeOrdinal; }
    public boolean visualStored() { return visualStored; }

    public void configureIsochronous(int energyMeV, boolean radialB, boolean spiral) {
        modeOrdinal = 0;
        targetEnergy = Math.clamp(energyMeV, 20, 240);
        isoOrSyncRampOn = radialB;
        spiralOrSextupoleOn = spiral;
        setChanged();
    }

    public void configureSynchrotron(int energyGeV, double tuneQ, boolean rampLock, boolean sextupole) {
        modeOrdinal = 1;
        targetEnergy = Math.clamp(energyGeV, 1, 50);
        tuneQ100 = (int) Math.round(Math.clamp(tuneQ, 2.0, 8.0) * 100.0);
        isoOrSyncRampOn = rampLock;
        spiralOrSextupoleOn = sextupole;
        setChanged();
    }

    public void configureLwfa(int laserTW) {
        modeOrdinal = 2;
        targetEnergy = Math.clamp(laserTW, 20, 600);
        setChanged();
    }

    public boolean hasBeamDumpNearby() {
        if (stack(1).is(BEAM_DUMP_SHIELD.asItem())) return true;
        if (level == null) return false;
        for (int dx = -10; dx <= 10; dx++) {
            for (int dz = -10; dz <= 10; dz++) {
                var pos = worldPosition.offset(dx, 0, dz);
                if (level.isLoaded(pos) && level.getBlockState(pos).is(BEAM_DUMP_SHIELD.get())) return true;
            }
        }
        return false;
    }

    public IsochronousCyclotronResult evaluateCyclotron() {
        return AcceleratorLadderSimulator.evaluateIsochronousCyclotron(new IsochronousCyclotronInput(
                Math.max(20, targetEnergy), 1.5, isoOrSyncRampOn, spiralOrSextupoleOn));
    }

    public SynchrotronResult evaluateSynchrotron() {
        return AcceleratorLadderSimulator.evaluateSynchrotron(new SynchrotronInput(
                Math.clamp(targetEnergy, 1, 50), 16.0, isoOrSyncRampOn,
                tuneQ100 / 100.0, spiralOrSextupoleOn, hasBeamDumpNearby()));
    }

    public LwfaResult evaluateLwfa() {
        return AcceleratorLadderSimulator.evaluateLwfa(new LwfaInput(Math.max(50, targetEnergy), 4.0, 10.0));
    }

    public boolean operateRing(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { visualStored = false; }

    @Override protected boolean experiment(ServerPlayer player) {
        boolean ok;
        if (modeOrdinal == 0) {
            ok = evaluateCyclotron().beamExtracted();
            if (ok && player != null) GuideProgress.observeRingAccelerator(player, 0);
        } else if (modeOrdinal == 1) {
            ok = stack(0).is(FODO_QUADRUPOLE_MAGNET.get()) && evaluateSynchrotron().storedCleanly();
            if (ok && player != null) GuideProgress.observeRingAccelerator(player, 1);
        } else {
            ok = evaluateLwfa().plasmaAccelLocked();
            if (ok && player != null) GuideProgress.observeRingAccelerator(player, 2);
        }
        if (ok && player != null) {
            if(monumentalScale) GuideProgress.observeMonumental1to1(player);
            // Valence content is inferred from the proton beam, never a detected free quark.
            if(modeOrdinal==0) {
                var beam=evaluateCyclotron();
                com.nucleolab.museum.Archive.observe(player,com.nucleolab.museum.Piece.UP,"cyclotron",beam.achievedEnergyMeV(),beam.edgeFieldTesla(),0);
            }else if(modeOrdinal==1){
                var beam=evaluateSynchrotron();
                com.nucleolab.museum.Archive.observe(player,com.nucleolab.museum.Piece.DOWN,"ring",beam.achievedEnergyGeV(),beam.requiredDipoleFieldTesla(),0);
            }else{
                var beam=evaluateLwfa();
                com.nucleolab.museum.Archive.particle(player,com.nucleolab.physics.collider.StandardModelParticle.ELECTRON,"wake",beam.outputElectronEnergyGeV(),beam.wakefieldGradientGeVPerM());
            }
        }
        visualStored = ok;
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
            case 0 -> {
                modeOrdinal = Math.floorMod(modeOrdinal + 1, 3);
                targetEnergy = modeOrdinal == 0 ? 120 : modeOrdinal == 1 ? 12 : 200;
            }
            case 1 -> isoOrSyncRampOn = !isoOrSyncRampOn;
            case 2 -> spiralOrSextupoleOn = !spiralOrSextupoleOn;
            case 3 -> tuneQ100 = tuneQ100 == 450 ? 423 : 450; // Toggle half-integer resonance 4.50 vs safe 4.23!
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> modeOrdinal;
            case 1 -> (isoOrSyncRampOn ? 1 : 0) | (spiralOrSextupoleOn ? 2 : 0)
                    | (hasBeamDumpNearby() ? 4 : 0) | (stack(0).is(FODO_QUADRUPOLE_MAGNET.get()) ? 8 : 0);
            case 2 -> targetEnergy;
            case 3 -> tuneQ100;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Mode", modeOrdinal);
        tag.putInt("E", targetEnergy);
        tag.putBoolean("Iso", isoOrSyncRampOn);
        tag.putBoolean("Sp", spiralOrSextupoleOn);
        tag.putInt("Tune", tuneQ100);
        tag.putBoolean("Vis", visualStored);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        modeOrdinal = Math.floorMod(tag.getInt("Mode"), 3);
        targetEnergy = tag.contains("E") ? tag.getInt("E") : 120;
        isoOrSyncRampOn = !tag.contains("Iso") || tag.getBoolean("Iso");
        spiralOrSextupoleOn = !tag.contains("Sp") || tag.getBoolean("Sp");
        tuneQ100 = tag.contains("Tune") ? tag.getInt("Tune") : 423;
        visualStored = tag.getBoolean("Vis");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putInt("Mode", modeOrdinal);
        tag.putBoolean("Vis", visualStored);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
