package com.nucleolab.metrology;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.metrology.DosimetryStandardsSimulator;
import com.nucleolab.physics.metrology.DosimetryStandardsSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.metrology.MetrologyContent.*;

/**
 * Primary Dosimetry Standards Bench hosting FAIC (X-ray CPE + kTP/kpol/ks),
 * Bragg-Gray Graphite Cavity Chamber (Co-60), and mK Water Absorbed-Dose Calorimeter.
 */
public final class DosimetryStandardBlockEntity extends StandardsBench {
    private int modeOrdinal = 0; // 0=FAIC, 1=Graphite Cavity, 2=Water Calorimeter
    private int roomTempC = 25;
    private int roomPressureKPa = 98;
    private boolean ktpOn = true;
    private boolean kpolKsOn = true;
    private boolean guardRingOn = true;
    private boolean cpeOrH2Ok = true;

    DosimetryStandardBlockEntity(BlockPos pos, BlockState state) {
        super(DOSIMETRY_STD_ENTITY.get(), pos, state, DOSIMETRY_STD_MENU);
    }

    public int modeOrdinal() { return modeOrdinal; }

    public void configure(PrimaryDosimetryMode mode, int tempC, int pressKPa, boolean ktp, boolean kpol, boolean guard, boolean cpeH2) {
        modeOrdinal = mode.ordinal();
        roomTempC = Math.clamp(tempC, 15, 35);
        roomPressureKPa = Math.clamp(pressKPa, 90, 105);
        ktpOn = ktp;
        kpolKsOn = kpol;
        guardRingOn = guard;
        cpeOrH2Ok = cpeH2;
        syncVisuals();
        setChanged();
    }

    public PrimaryStandardResult evaluate() {
        var modes = PrimaryDosimetryMode.values();
        var mode = modes[Math.floorMod(modeOrdinal, modes.length)];
        return DosimetryStandardsSimulator.evaluatePrimary(new PrimaryStandardInput(
                mode, roomTempC, roomPressureKPa, ktpOn, kpolKsOn, guardRingOn, cpeOrH2Ok, cpeOrH2Ok, 2.0));
    }

    public boolean runStandardAndCertify(ServerPlayer player) {
        if (!ready(player)) return false;
        if (room!=null && (modeOrdinal!=switch (room) { case FREE_AIR -> 0; case GRAPHITE -> 1; default -> 2; }))
            return report(player,"mode");
        if (!paper(player,0,1)) return false;
        var r = evaluate();
        if (!r.primaryQualified()) return false;
        long tick = level != null ? level.getGameTime() : 0L;
        if (stack(0).is(CALIBRATION_CERTIFICATE.get()) && stack(1).isEmpty()) {
            items.extractItem(0, 1, false);
            items.setStackInSlot(1, CalibrationCertificateItem.of(new CalibrationCertificateComponent(
                    "dosimetry", r.mode().id, "primary_beam", 1.0, r.expandedUncertaintyPctK2(), tick)));
        }
        if (player != null) GuideProgress.observeDosimetryStandard(player, r.mode(), true);
        setChanged();
        return true;
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        if (acquiring()) return false;
        if (station()!=null && button==5) return begin(player);
        if (room!=null && button==0) return report(player,"fixed");
        switch (button) {
            case 0 -> { modeOrdinal = (modeOrdinal + 1) % 3; syncVisuals(); }
            case 1 -> ktpOn = !ktpOn;
            case 2 -> kpolKsOn = !kpolKsOn;
            case 3 -> cpeOrH2Ok = !cpeOrH2Ok;
            case 4 -> guardRingOn = !guardRingOn;
            case 5 -> { boolean ok=runStandardAndCertify(player); refresh(); return room==null || ok; }
            default -> { return false; }
        }
        if (station()!=null) refresh();
        setChanged();
        return true;
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) {
            sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> modeOrdinal;
            case 1 -> (ktpOn ? 1 : 0) | (kpolKsOn ? 2 : 0) | (guardRingOn ? 4 : 0) | (cpeOrH2Ok ? 8 : 0);
            case 2 -> roomTempC;
            case 3 -> roomPressureKPa;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Mode", modeOrdinal);
        tag.putInt("TempC", roomTempC);
        tag.putInt("Press", roomPressureKPa);
        tag.putBoolean("Ktp", ktpOn);
        tag.putBoolean("Kpol", kpolKsOn);
        tag.putBoolean("Guard", guardRingOn);
        tag.putBoolean("CpeH2", cpeOrH2Ok);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        modeOrdinal = tag.getInt("Mode");
        roomTempC = tag.contains("TempC") ? tag.getInt("TempC") : 25;
        roomPressureKPa = tag.contains("Press") ? tag.getInt("Press") : 98;
        ktpOn = !tag.contains("Ktp") || tag.getBoolean("Ktp");
        kpolKsOn = !tag.contains("Kpol") || tag.getBoolean("Kpol");
        guardRingOn = !tag.contains("Guard") || tag.getBoolean("Guard");
        cpeOrH2Ok = !tag.contains("CpeH2") || tag.getBoolean("CpeH2");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = super.getUpdateTag(r);
        tag.putInt("Mode", modeOrdinal);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
