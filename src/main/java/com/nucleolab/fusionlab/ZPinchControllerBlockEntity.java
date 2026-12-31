package com.nucleolab.fusionlab;

import com.nucleolab.fusion.FusionContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.fusionlab.FusionPlasmaFuel;
import com.nucleolab.physics.fusionlab.IcfPulseSimulator;
import com.nucleolab.physics.fusionlab.IcfPulseSimulator.ZPinchShotResult;
import com.nucleolab.physics.radiation.DoseBreakdown;
import com.nucleolab.physics.radiation.PointRadiationSource;
import com.nucleolab.radiation.RadiationEmitter;
import com.nucleolab.radiation.RadiationField;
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
 * Controller for the 1:1 13x7x13 Sandia Z-Pinch radial pulsed-power deck.
 * Scans the circular Marx transmission wheel (radius 6 m) behind the controller for radial
 * Marx transmission lines, outer capacitor banks, and the central tungsten wire-array column.
 * Discharges 10-28 MA pulses computing exact SI B_theta = mu0*I/(2*pi*r) and pinch pressure P_B (MBar).
 */
public final class ZPinchControllerBlockEntity extends FusionConsole implements RadiationEmitter {
    public static final int SHOT_FE_COST = 35_000;
    public static final int RADIUS = 6;
    public static final List<String> STATUS = List.of(
            "ready", "charging", "fired", "wire_array", "spokes", "capacitors", "fuel", "unloaded", "interlock"
    );

    public record ScanResult(boolean valid, String diagnostic, BlockPos center,
                             int spokeCount, int capacitorCount, int wireColumnHeight) {}

    public int shotCost(){return com.nucleolab.expedition.Polar.cost(this,SHOT_FE_COST);}
    private final ChargeBank bank = new ChargeBank();
    private ScanResult scan = new ScanResult(false, "wire_array", BlockPos.ZERO, 0, 0, 0);
    private FusionPlasmaFuel fuel = FusionPlasmaFuel.DT;
    private int peakCurrentMA = 24;
    private int radiusDeciMm = 10; // 1.0 mm stagnation radius
    private ZPinchShotResult lastShot = new ZPinchShotResult(0, 0, 0, 0, 0, 0, 0);
    private int shotCount;
    private int flashTicks;
    private float visualFlash;

    ZPinchControllerBlockEntity(BlockPos pos, BlockState block) {
        super(Z_PINCH_ENTITY.get(), pos, block, Z_PINCH_MENU);
    }

    public Direction front() { return getBlockState().getValue(ZPinchControllerBlock.FACING); }
    public IEnergyStorage energy() { return bank; }
    public ScanResult scanResult() { return scan; }
    public ZPinchShotResult lastShot() { return lastShot; }
    public float visualFlash() { return visualFlash; }

    public static BlockPos deckCenter(BlockPos controller, Direction front) {
        return controller.relative(front.getOpposite(), RADIUS);
    }

    public ScanResult inspect() {
        if (!(level instanceof ServerLevel world)) return scan;
        var site = inspectSite(world, worldPosition);
        partial=false;
        if(standby())return scan;
        if(site!=null && site.scale!=null) {
            int lines=site.count(FusionDesign.Part.LINE), banks=site.count(FusionDesign.Part.BANK);
            int wires=site.count(FusionDesign.Part.WIRE);
            boolean ok=site.ready() && lines>=12 && banks>=8 && wires>=3;
            return scan=new ScanResult(ok,ok?"ready":"interlock",site.at(0,1,site.scale.center()),lines,banks,wires);
        }
        BlockPos center = deckCenter(worldPosition, front());
        int spokes = 0, caps = 0, wireHeight = 0;
        for (int dy = -1; dy <= 5; dy++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                    double r = Math.hypot(dx, dz);
                    if (r > RADIUS + 0.5) continue;
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (!world.isLoaded(pos)) {
                        partial=true;
                        return scan;
                    }
                    BlockState st = world.getBlockState(pos);
                    if (dx == 0 && dz == 0 && st.is(Z_PINCH_WIRE_ARRAY.get())) wireHeight++;
                    else if (st.is(MARX_TRANSMISSION_LINE.get())) spokes++;
                    else if (st.is(CAPACITOR_BANK.get())) caps++;
                }
            }
        }
        if (wireHeight < 3) scan = new ScanResult(false, "wire_array", center, spokes, caps, wireHeight);
        else if (spokes < 12) scan = new ScanResult(false, "spokes", center, spokes, caps, wireHeight);
        else if (caps < 8) scan = new ScanResult(false, "capacitors", center, spokes, caps, wireHeight);
        else if (site != null && !site.ready()) scan = new ScanResult(false, "interlock", center, spokes, caps, wireHeight);
        else scan = new ScanResult(true, "ready", center, spokes, caps, wireHeight);
        return scan;
    }

    private boolean hasFuel() {
        return switch (fuel) {
            case DD -> stack(0).is(FusionContent.DEUTERIUM.get()) && stack(1).is(FusionContent.DEUTERIUM.get());
            case DT -> stack(0).is(FusionContent.DEUTERIUM.get()) && stack(1).is(FusionContent.TRITIUM.get());
            case D_HE3 -> stack(0).is(FusionContent.DEUTERIUM.get()) && stack(1).is(FusionContent.HELIUM3.get());
        };
    }

    public boolean triggerPulse(double currentMA, double radiusMm, FusionPlasmaFuel plasmaFuel, boolean chargeForDemo) {
        inspect();
        if(standby())return false;
        this.peakCurrentMA = Math.clamp((int) Math.round(currentMA), 8, 28);
        this.radiusDeciMm = Math.clamp((int) Math.round(radiusMm * 10.0), 5, 30);
        this.fuel = plasmaFuel;
        if (chargeForDemo) {
            this.bank.fillFull();
            if (!hasFuel()) {
                items.setStackInSlot(0, FusionContent.DEUTERIUM.toStack(8));
                items.setStackInSlot(1, (plasmaFuel == FusionPlasmaFuel.DT ? FusionContent.TRITIUM
                        : plasmaFuel == FusionPlasmaFuel.D_HE3 ? FusionContent.HELIUM3 : FusionContent.DEUTERIUM).toStack(8));
            }
        }
        return fireInternal();
    }

    private boolean fireInternal() {
        if (standby() || !scan.valid() || bank.getEnergyStored() < shotCost() || !hasFuel()) return false;
        bank.fire();
        items.extractItem(0, 1, false);
        items.extractItem(1, 1, false);
        lastShot = IcfPulseSimulator.fireZPinchShot(peakCurrentMA, radiusDeciMm / 10.0, fuel);
        shotCount++;
        flashTicks = 36;
        syncVisuals(true);
        setChanged();
        return true;
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        inspect();
        if(standby())return false;
        switch (button) {
            case 0 -> {
                var all = FusionPlasmaFuel.values();
                fuel = all[(fuel.ordinal() + 1) % all.length];
            }
            case 1 -> peakCurrentMA = Math.clamp(peakCurrentMA - 2, 8, 28);
            case 2 -> peakCurrentMA = Math.clamp(peakCurrentMA + 2, 8, 28);
            case 3 -> radiusDeciMm = Math.clamp(radiusDeciMm - 2, 5, 30);
            case 4 -> radiusDeciMm = Math.clamp(radiusDeciMm + 2, 5, 30);
            case 5 -> { return fireInternal(); }
            default -> { return false; }
        }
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
        float nextFlash = flashTicks / 36.0f;
        if (force || Math.abs(nextFlash - visualFlash) > 0.04f || (nextFlash == 0f && visualFlash != 0f)) {
            visualFlash = nextFlash;
            world.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override protected void observe(ServerPlayer player) {
        GuideProgress.observeZPinch(player, this);
    }

    @Override public Optional<PointRadiationSource> emission() {
        if(standby())return Optional.empty();
        if (flashTicks <= 0 || lastShot.xrayYieldMJ() <= 0.05) return Optional.empty();
        var center = (scan.center().equals(BlockPos.ZERO)?deckCenter(worldPosition,front()):scan.center()).above(2);
        double gammaXray = lastShot.xrayYieldMJ() * 8.0 * (flashTicks / 36.0);
        double neutron = lastShot.fusionYieldMJ() * 14.0 * fuel.neutronFraction * (flashTicks / 36.0);
        return Optional.of(new PointRadiationSource(RadiationField.center(center),
                new DoseBreakdown(0, 0, gammaXray, neutron)));
    }

    private String effectiveStatus() {
        if(standby())return "unloaded";
        if (!scan.valid()) return scan.diagnostic();
        if (flashTicks > 0) return "fired";
        if (!hasFuel()) return "fuel";
        if (bank.getEnergyStored() < shotCost()) return "charging";
        return "ready";
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> fuel.ordinal();
            case 1 -> peakCurrentMA;
            case 2 -> radiusDeciMm;
            case 3 -> Math.max(0, STATUS.indexOf(effectiveStatus()));
            case 4 -> scan.spokeCount();
            case 5 -> scan.capacitorCount();
            case 6 -> (int) Math.round(1000.0 * bank.getEnergyStored() / shotCost());
            case 7 -> (int) Math.round(lastShot.magneticFieldTesla());
            case 8 -> (int) Math.round(lastShot.pinchPressureMBar() * 10.0);
            case 9 -> (int) Math.round(lastShot.xrayYieldMJ() * 100.0);
            case 10 -> (int) Math.round(lastShot.fusionYieldMJ() * 1000.0);
            case 11 -> (int) Math.round(lastShot.qWall() * 10000.0);
            case 12 -> flashTicks;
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
        return tag;
    }

    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider lookup) {
        visualFlash = tag.getFloat("flash");
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putString("fuel", fuel.id);
        tag.putInt("iMA", peakCurrentMA);
        tag.putInt("rMm", radiusDeciMm);
        tag.putInt("shots", shotCount);
        tag.putInt("flashTicks", flashTicks);
        tag.put("bank", bank.serializeNBT(lookup));
        tag.putDouble("bT", lastShot.magneticFieldTesla());
        tag.putDouble("pMB", lastShot.pinchPressureMBar());
        tag.putDouble("xMJ", lastShot.xrayYieldMJ());
        tag.putDouble("fMJ", lastShot.fusionYieldMJ());
        tag.putDouble("qW", lastShot.qWall());
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        tag=com.nucleolab.server.SavedValues.finiteReadings(tag);
        super.loadAdditional(tag, lookup);
        fuel = FusionPlasmaFuel.byId(tag.getString("fuel"));
        peakCurrentMA = tag.contains("iMA") ? tag.getInt("iMA") : 24;
        radiusDeciMm = tag.contains("rMm") ? tag.getInt("rMm") : 10;
        shotCount = tag.getInt("shots");
        flashTicks = tag.getInt("flashTicks");
        if (tag.contains("bank")) bank.deserializeNBT(lookup, tag.get("bank"));
        lastShot = new ZPinchShotResult(peakCurrentMA, radiusDeciMm / 10.0,
                tag.getDouble("bT"), tag.getDouble("pMB"), tag.getDouble("xMJ"),
                tag.getDouble("fMJ"), tag.getDouble("qW"));
        visualFlash = flashTicks / 36.0f;
    }
}
