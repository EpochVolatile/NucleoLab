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
 * ISO 4037 Reference Radiation Field Laser Calibration Rail + 30x30x15 cm Water Slab Phantom.
 * Calibrates TLD/OSL badges & survey meters for Hp(10) and issues traceable calibration certificates!
 */
public final class IsoDosimetryRailBlockEntity extends StandardsBench {
    private int fieldOrdinal = 1; // Default N-120 X-ray (strong 1.42x phantom backscatter!)
    private int distanceCm = 200; // 2.00 m
    private boolean laserAligned = true;
    private boolean collimatorOn = true;
    private boolean visualPhantom;

    private int targetCm = 200;
    private int transverseCm;
    private int tube;
    private boolean blocked;
    private int visualMeter;
    private long syncTick;

    public int tube() { return tube; }
    public int transverseCm() { return transverseCm; }
    public int meter() { return visualMeter; }
    public boolean aligned() { return laserAligned; }
    public boolean collimated() { return collimatorOn; }
    public boolean obstructed() { return blocked; }
    public int targetCm() { return targetCm; }

    private int targetX() {
        return room!=StandardsRoom.XRAY ? 0 : switch (tube) {
            case 0 -> -200; case 1 -> -100; case 2 -> 100; default -> 200;
        };
    }

    @Override public boolean moving() {
        return room!=null && (distanceCm!=targetCm || transverseCm!=targetX());
    }

    private static int step(int value, int goal) {
        return value + Math.clamp(goal-value,-5,5);
    }

    // Only interpolate between server snapshots. The certificate always uses the server encoder.
    private float projected(int value,int goal,float partial) {
        if (blocked || !moving() || level==null) return value;
        float travel=Math.clamp(level.getGameTime()-syncTick+partial,0f,4f)*5f;
        return value+Math.clamp(goal-value,-travel,travel);
    }

    public float longitudinal(float partial) { return projected(distanceCm,targetCm,partial)/100f; }
    public float transverse(float partial) { return projected(transverseCm,targetX(),partial)/100f; }

    private boolean occupied() {
        var from=part(new BlockPos(-room.trackEdge(),1,4));
        var to=part(new BlockPos(room.trackEdge(),2,room.trackEnd()));
        var region=net.minecraft.world.phys.AABB.encapsulatingFullBlocks(from,to);
        return !level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,region,e->!e.isSpectator()).isEmpty();
    }

    @Override protected void tick(ServerLevel server) {
        super.tick(server);
        if (!moving()) return;
        if (blocked && server.getGameTime()%5!=0) return;
        boolean wait=problem()!=null || occupied();
        if (wait) {
            if (!blocked) { blocked=true; refresh(); syncVisuals(); }
            return;
        }
        boolean resumed=blocked;
        blocked=false;
        distanceCm=step(distanceCm,targetCm);
        transverseCm=step(transverseCm,targetX());
        setChanged();
        if (!moving() || resumed || server.getGameTime()%4==0) syncVisuals();
        if (!moving()) refresh();
    }

    IsoDosimetryRailBlockEntity(BlockPos pos, BlockState state) {
        super(ISO_RAIL_ENTITY.get(), pos, state, ISO_RAIL_MENU);
    }

    public boolean visualPhantom() { return visualPhantom; }
    public int distanceCm() { return distanceCm; }

    public void configure(IsoReferenceField field, int distCm, boolean laser, boolean coll) {
        fieldOrdinal = field.ordinal();
        distanceCm = Math.clamp(distCm, room==null?50:room.minDistanceCm(), room==null?400:room.maxDistanceCm());
        targetCm=distanceCm;
        transverseCm=targetX();
        blocked=false;
        laserAligned = laser;
        collimatorOn = coll;
        syncVisuals();
        setChanged();
    }

    public IsoRailResult evaluate() {
        var fields = IsoReferenceField.values();
        var field = fields[Math.floorMod(fieldOrdinal, fields.length)];
        boolean hasPhantom = stack(1).is(ISO_WATER_PHANTOM.get());
        return DosimetryStandardsSimulator.evaluateIsoRail(new IsoRailInput(
                field, distanceCm / 100.0, hasPhantom, laserAligned, collimatorOn));
    }

    public boolean calibrateAndIssueCert(ServerPlayer player) {
        if (!ready(player)) return false;
        if (room!=null && occupied()) return report(player,"clear");
        if (moving()) return report(player,"busy");
        if (room==StandardsRoom.XRAY && distanceCm>400) return report(player,"park");
        if (room!=null && ((fieldOrdinal<2)!=(room==StandardsRoom.XRAY)))
            return report(player,"mode");
        if (!paper(player,2,3)) return false;
        if (stack(0).isEmpty()) return false;
        var r = evaluate();
        if (!r.isoQualified()) return false;
        long tick = level != null ? level.getGameTime() : 0L;
        String subj = stack(0).getItem().builtInRegistryHolder().key().location().getPath();
        if (stack(2).is(CALIBRATION_CERTIFICATE.get()) && stack(3).isEmpty()) {
            items.extractItem(2, 1, false);
            items.setStackInSlot(3, CalibrationCertificateItem.of(new CalibrationCertificateComponent(
                    "dosimetry", "iso4037_hp10_phantom", subj, r.calibrationFactorN(),
                    r.expandedUncertaintyPctK2(), tick)));
        }
        if (player != null) GuideProgress.observeIsoPhantomCalibration(player, true);
        setChanged();
        return true;
    }

    @Override protected void slotChanged(int slot) { syncVisuals(); refresh(); }

    private void syncVisuals() {
        visualMeter=stack(0).isEmpty()?0 : stack(0).is(com.nucleolab.radiation.RadiationContent.GEIGER.get())?2
                : stack(0).is(com.nucleolab.detector.DetectorContent.GAS_DETECTOR_ASSEMBLY.get())?3
                : stack(0).is(com.nucleolab.advanced.AdvancedContent.OSL_BADGE.get())?4:1;
        visualPhantom = stack(1).is(ISO_WATER_PHANTOM.get());
        if (level instanceof ServerLevel sl) {
            sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        if (room!=null) {
            if (button==4) {
                boolean ok=calibrateAndIssueCert(player);
                refresh();
                return ok;
            }
            if (moving()) {
                if (!ready(player)) return false;
                return report(player,blocked?"clear":"busy");
            }
            if ((button==1 || button==5) && !ready(player)) return false;
            if ((button==1 || button==5) && occupied()) return report(player,"clear");
            switch (button) {
                case 0 -> fieldOrdinal=(room==StandardsRoom.XRAY?0:2)+(1-(fieldOrdinal&1));
                case 1 -> targetCm=room.nextDistanceCm(distanceCm);
                case 2 -> laserAligned=!laserAligned;
                case 3 -> collimatorOn=!collimatorOn;
                case 5 -> {
                    if (room!=StandardsRoom.XRAY) return false;
                    tube=(tube+1)%4;
                }
                default -> { return false; }
            }
            setChanged();
            refresh();
            syncVisuals();
            return true;
        }
        switch (button) {
            case 0 -> fieldOrdinal = (fieldOrdinal + 1) % IsoReferenceField.values().length;
            case 1 -> distanceCm = distanceCm >= 400 ? 100 : distanceCm + 50;
            case 2 -> laserAligned = !laserAligned;
            case 3 -> collimatorOn = !collimatorOn;
            case 4 -> calibrateAndIssueCert(player);
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 3 -> room==StandardsRoom.XRAY ? tube+1 : 0;
            case 4 -> blocked ? -targetCm : targetCm;
            case 0 -> fieldOrdinal;
            case 1 -> distanceCm;
            case 2 -> (stack(1).is(ISO_WATER_PHANTOM.get()) ? 1 : 0) | (laserAligned ? 2 : 0)
                    | (collimatorOn ? 4 : 0) | (!stack(0).isEmpty() ? 8 : 0);
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        motionTag(tag);
    }

    private void motionTag(CompoundTag tag) {
        tag.putInt("Field", fieldOrdinal);
        tag.putInt("Meter",visualMeter);
        if (room!=null) {
            tag.putInt("Setpoint",targetCm);
            tag.putInt("StageX",transverseCm);
            tag.putInt("Tube",tube);
            tag.putBoolean("Blocked",blocked);
        }
        tag.putInt("Dist", distanceCm);
        tag.putBoolean("Laser", laserAligned);
        tag.putBoolean("Coll", collimatorOn);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        fieldOrdinal = Math.floorMod(tag.getInt("Field"), IsoReferenceField.values().length);
        distanceCm = tag.contains("Dist") ? tag.getInt("Dist") : 200;
        laserAligned = !tag.contains("Laser") || tag.getBoolean("Laser");
        collimatorOn = !tag.contains("Coll") || tag.getBoolean("Coll");
        targetCm=room!=null && tag.contains("Setpoint")?Math.clamp(tag.getInt("Setpoint"),room.minDistanceCm(),room.maxDistanceCm()):distanceCm;
        transverseCm=Math.clamp(tag.getInt("StageX"),-200,200);
        tube=Math.clamp(tag.getInt("Tube"),0,3);
        blocked=tag.getBoolean("Blocked");
        visualMeter=tag.getInt("Meter");
        syncTick=tag.getLong("SyncTick");
        visualPhantom = tag.contains("Ph") ? tag.getBoolean("Ph") : stack(1).is(ISO_WATER_PHANTOM.get());
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Ph", visualPhantom);
        writeRoom(tag);
        motionTag(tag);
        tag.putLong("SyncTick",level!=null?level.getGameTime():0);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
