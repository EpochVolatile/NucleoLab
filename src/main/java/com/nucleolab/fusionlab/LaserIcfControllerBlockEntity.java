package com.nucleolab.fusionlab;

import com.nucleolab.fusion.FusionContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.fusionlab.FusionPlasmaFuel;
import com.nucleolab.physics.fusionlab.IcfPulseSimulator;
import com.nucleolab.physics.fusionlab.IcfPulseSimulator.LaserDriveMode;
import com.nucleolab.physics.fusionlab.IcfPulseSimulator.LaserShotResult;
import com.nucleolab.physics.radiation.DoseBreakdown;
import com.nucleolab.physics.radiation.PointRadiationSource;
import com.nucleolab.radiation.RadiationEmitter;
import com.nucleolab.radiation.RadiationField;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

import static com.nucleolab.fusionlab.FusionLabContent.*;

/**
 * Controller for the 1:1 11x11x11 spherical Laser ICF Target Chamber (NIF / SG-III / LMJ scale).
 * Charges high-voltage capacitor banks from external grid FE, fires converging multi-beam UV laser
 * pulses onto the central gold Hohlraum, computes scientific target gain Q_target vs engineering
 * wall-plug gain Q_wall via IcfPulseSimulator, emits a brief fusion neutron burst, and triggers
 * dramatic 3D converging beam + implosion flash visuals on clients.
 */
public final class LaserIcfControllerBlockEntity extends FusionConsole implements RadiationEmitter {
    public static final int SHOT_FE_COST = 40_000;
    public static final List<String> STATUS = List.of(
            "ready", "charging", "fired_ignition", "fired_subignition",
            "sphere", "hohlraum", "beams", "capacitors", "fuel", "unloaded", "interlock"
    );

    public int shotCost(){return com.nucleolab.expedition.Polar.cost(this,SHOT_FE_COST);}
    private final ChargeBank bank = new ChargeBank();
    private LaserIcfScanner.ScanResult scan = new LaserIcfScanner.ScanResult(
            false, "sphere", BlockPos.ZERO, 0, 0, 0, false, List.of());
    private LaserDriveMode driveMode = LaserDriveMode.INDIRECT_HOHLRAUM;
    private FusionPlasmaFuel fuel = FusionPlasmaFuel.DT;
    private int laserEnergyCentiMJ = 205; // 2.05 MJ (NIF Dec 2022 milestone)
    private LaserShotResult lastShot = new LaserShotResult(0, 0, 0, 0, 0, 0, 0, false);
    private int shotCount;
    private int flashTicks;

    // Client-synced visual state
    private float visualFlash;
    private List<BlockPos> visualPorts = List.of();
    private boolean visualIndirect = true;

    LaserIcfControllerBlockEntity(BlockPos pos, BlockState block) {
        super(LASER_ICF_ENTITY.get(), pos, block, LASER_ICF_MENU);
    }

    public Direction front() { return getBlockState().getValue(LaserIcfControllerBlock.FACING); }
    public IEnergyStorage energy() { return bank; }
    public LaserIcfScanner.ScanResult scanResult() { return scan; }
    public LaserShotResult lastShot() { return lastShot; }
    public LaserDriveMode driveMode() { return driveMode; }
    public FusionPlasmaFuel fuel() { return fuel; }
    public int shotCount() { return shotCount; }
    public float visualFlash() { return visualFlash; }
    public List<BlockPos> visualPorts() { return visualPorts; }
    public boolean visualIndirect() { return visualIndirect; }

    public LaserIcfScanner.ScanResult inspect() {
        if (level instanceof ServerLevel world) {
            var next=LaserIcfScanner.scan(world, worldPosition, front());
            partial="unloaded".equals(next.diagnostic());
            if(!standby())scan=next;
        }
        return scan;
    }

    private boolean hasTargetFuel() {
        return switch (fuel) {
            case DD -> stack(0).is(FusionContent.DEUTERIUM.get()) && stack(1).is(FusionContent.DEUTERIUM.get());
            case DT -> stack(0).is(FusionContent.DEUTERIUM.get()) && stack(1).is(FusionContent.TRITIUM.get());
            case D_HE3 -> stack(0).is(FusionContent.DEUTERIUM.get()) && stack(1).is(FusionContent.HELIUM3.get());
        };
    }

    /** Fires a shot programmatically (for demos & GameTests) after verifying structure, charge & fuel. */
    public boolean triggerShot(LaserDriveMode mode, FusionPlasmaFuel plasmaFuel, double energyMJ, boolean chargeForDemo) {
        inspect();
        if(standby())return false;
        this.driveMode = mode;
        this.fuel = plasmaFuel;
        this.laserEnergyCentiMJ = Math.clamp((int) Math.round(energyMJ * 100.0), 50, 350);
        if (chargeForDemo) {
            this.bank.fillFull();
            if (!hasTargetFuel()) {
                items.setStackInSlot(0, FusionContent.DEUTERIUM.toStack(8));
                items.setStackInSlot(1, (plasmaFuel == FusionPlasmaFuel.DT ? FusionContent.TRITIUM
                        : plasmaFuel == FusionPlasmaFuel.D_HE3 ? FusionContent.HELIUM3 : FusionContent.DEUTERIUM).toStack(8));
            }
        }
        return fireInternal();
    }

    private boolean fireInternal() {
        if (standby() || !scan.valid() || bank.getEnergyStored() < shotCost() || !hasTargetFuel()) return false;
        bank.fire();
        items.extractItem(0, 1, false);
        items.extractItem(1, 1, false);
        lastShot = IcfPulseSimulator.fireLaserShot(laserEnergyCentiMJ / 100.0, scan.beamlineCount(), driveMode, fuel);
        shotCount++;
        flashTicks = 40;
        syncVisuals(true);
        setChanged();
        return true;
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        inspect();
        if(standby())return false;
        switch (button) {
            case 0 -> driveMode = driveMode == LaserDriveMode.INDIRECT_HOHLRAUM
                    ? LaserDriveMode.DIRECT_DRIVE : LaserDriveMode.INDIRECT_HOHLRAUM;
            case 1 -> {
                var all = FusionPlasmaFuel.values();
                fuel = all[(fuel.ordinal() + 1) % all.length];
            }
            case 2 -> laserEnergyCentiMJ = Math.clamp(laserEnergyCentiMJ - 15, 50, 350);
            case 3 -> laserEnergyCentiMJ = Math.clamp(laserEnergyCentiMJ + 15, 50, 350);
            case 4 -> { return fireInternal(); }
            default -> { return false; }
        }
        syncVisuals(false);
        setChanged();
        return true;
    }

    @Override protected void tick(ServerLevel world) {
        if (surveyDue(world)) inspect();
        if(standby())return;
        bank.chargeFromGrid(world, 2000);
        if (flashTicks > 0) {
            flashTicks--;
            syncVisuals(false);
        }
    }

    private void syncVisuals(boolean force) {
        if (!(level instanceof ServerLevel world)) return;
        float nextFlash = flashTicks / 40.0f;
        boolean indirect = driveMode == LaserDriveMode.INDIRECT_HOHLRAUM;
        if (force || Math.abs(nextFlash - visualFlash) > 0.04f || (nextFlash == 0f && visualFlash != 0f)
                || visualIndirect != indirect || visualPorts.size() != scan.beamPorts().size()) {
            visualFlash = nextFlash;
            visualIndirect = indirect;
            visualPorts = scan.beamPorts();
            world.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override protected void observe(ServerPlayer player) {
        GuideProgress.observeLaserIcf(player, this);
    }

    @Override public Optional<PointRadiationSource> emission() {
        if(standby())return Optional.empty();
        if (flashTicks <= 0 || lastShot.fusionYieldMJ() <= 0.05) return Optional.empty();
        var center = scan.center().equals(BlockPos.ZERO) ? LaserIcfScanner.chamberCenter(worldPosition, front()) : scan.center();
        double pulseStrength = lastShot.fusionYieldMJ() * 18.0 * fuel.neutronFraction * (flashTicks / 40.0);
        return Optional.of(new PointRadiationSource(RadiationField.center(center),
                new DoseBreakdown(0, 0, 0.03 * pulseStrength, pulseStrength)));
    }

    private String effectiveStatus() {
        if(standby())return "unloaded";
        if (!scan.valid()) return scan.diagnostic();
        if (flashTicks > 0) return lastShot.targetIgnitionAchieved() ? "fired_ignition" : "fired_subignition";
        if (!hasTargetFuel()) return "fuel";
        if (bank.getEnergyStored() < shotCost()) return "charging";
        return "ready";
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> driveMode.ordinal();
            case 1 -> fuel.ordinal();
            case 2 -> laserEnergyCentiMJ;
            case 3 -> Math.max(0, STATUS.indexOf(effectiveStatus()));
            case 4 -> scan.beamlineCount();
            case 5 -> scan.capacitorBanks();
            case 6 -> (int) Math.round(1000.0 * bank.getEnergyStored() / shotCost());
            case 7 -> (int) Math.round(lastShot.fusionYieldMJ() * 100.0);
            case 8 -> (int) Math.round(lastShot.wallEnergyMJ());
            case 9 -> (int) Math.round(lastShot.qTarget() * 1000.0);
            case 10 -> (int) Math.round(lastShot.qWall() * 10000.0);
            case 11 -> (int) Math.round(lastShot.implosionSymmetry() * 1000.0);
            case 12 -> (int) Math.round(lastShot.peakPressureGBar());
            case 13 -> lastShot.targetIgnitionAchieved() ? 1 : 0;
            case 14 -> flashTicks;
            default -> shotCount;
        };
    }

    private final class ChargeBank extends EnergyStorage {
        ChargeBank() { super(SHOT_FE_COST * 2, 4096, 0); }
        // This is the internal pulse, not one rate-limited cable transfer.
        void fire() { energy -= shotCost(); setChanged(); }

        void fillFull() { energy = capacity; }

        void chargeFromGrid(ServerLevel world, int maxRate) {
            if (energy >= capacity) return;
            int need = Math.min(maxRate, capacity - energy);
            for (var dir : Direction.values()) {
                if (need <= 0) break;
                need -= pull(world, worldPosition.relative(dir), dir.getOpposite(), need);
            }
            if (need > 0) pull(world, worldPosition.relative(front()).below(), Direction.UP, need);
        }

        private int pull(ServerLevel world, BlockPos pos, Direction side, int want) {
            if (!world.isLoaded(pos)) return 0;
            var src = world.getCapability(Capabilities.EnergyStorage.BLOCK, pos, side);
            if (src != null && src.canExtract()) {
                int got = src.extractEnergy(want, false);
                if (got > 0) { receiveEnergy(got, false); setChanged(); }
                return got;
            }
            return 0;
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        var tag = new CompoundTag();
        tag.putFloat("flash", visualFlash);
        tag.putBoolean("indirect", visualIndirect);
        int[] packed = new int[visualPorts.size() * 3];
        for (int i = 0; i < visualPorts.size(); i++) {
            BlockPos p = visualPorts.get(i).subtract(worldPosition);
            packed[i * 3] = p.getX();
            packed[i * 3 + 1] = p.getY();
            packed[i * 3 + 2] = p.getZ();
        }
        tag.putIntArray("ports", packed);
        return tag;
    }

    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider lookup) {
        visualFlash = tag.getFloat("flash");
        visualIndirect = !tag.contains("indirect") || tag.getBoolean("indirect");
        int[] packed = tag.getIntArray("ports");
        var list = new ArrayList<BlockPos>(packed.length / 3);
        for (int i = 0; i + 2 < packed.length; i += 3) {
            list.add(worldPosition.offset(packed[i], packed[i + 1], packed[i + 2]));
        }
        visualPorts = list;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putString("mode", driveMode.id);
        tag.putString("fuel", fuel.id);
        tag.putInt("energyMJ", laserEnergyCentiMJ);
        tag.putInt("shots", shotCount);
        tag.putInt("flashTicks", flashTicks);
        tag.put("bank", bank.serializeNBT(lookup));
        tag.putDouble("lMJ", lastShot.laserEnergyMJ());
        tag.putDouble("wMJ", lastShot.wallEnergyMJ());
        tag.putDouble("fMJ", lastShot.fusionYieldMJ());
        tag.putDouble("qT", lastShot.qTarget());
        tag.putDouble("qW", lastShot.qWall());
        tag.putDouble("sym", lastShot.implosionSymmetry());
        tag.putDouble("pGB", lastShot.peakPressureGBar());
        tag.putBoolean("ign", lastShot.targetIgnitionAchieved());
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        tag=com.nucleolab.server.SavedValues.finiteReadings(tag);
        super.loadAdditional(tag, lookup);
        driveMode = "direct_drive".equals(tag.getString("mode"))
                ? LaserDriveMode.DIRECT_DRIVE : LaserDriveMode.INDIRECT_HOHLRAUM;
        fuel = FusionPlasmaFuel.byId(tag.getString("fuel"));
        laserEnergyCentiMJ = tag.contains("energyMJ") ? tag.getInt("energyMJ") : 205;
        shotCount = tag.getInt("shots");
        flashTicks = tag.getInt("flashTicks");
        if (tag.contains("bank")) bank.deserializeNBT(lookup, tag.get("bank"));
        lastShot = new LaserShotResult(tag.getDouble("lMJ"), tag.getDouble("wMJ"), tag.getDouble("fMJ"),
                tag.getDouble("qT"), tag.getDouble("qW"), tag.getDouble("sym"), tag.getDouble("pGB"),
                tag.getBoolean("ign"));
        visualFlash = flashTicks / 40.0f;
        visualIndirect = driveMode == LaserDriveMode.INDIRECT_HOHLRAUM;
    }
}
