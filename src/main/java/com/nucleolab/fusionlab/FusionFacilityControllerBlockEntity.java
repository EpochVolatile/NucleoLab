package com.nucleolab.fusionlab;

import com.nucleolab.fusion.FusionContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.fusionlab.FusionArchetype;
import com.nucleolab.physics.fusionlab.FusionPlasmaFuel;
import com.nucleolab.physics.fusionlab.MagnetTechnology;
import com.nucleolab.physics.fusionlab.McfControlInput;
import com.nucleolab.physics.fusionlab.McfFacilitySimulator;
import com.nucleolab.physics.fusionlab.McfFacilitySpec;
import com.nucleolab.physics.fusionlab.McfFacilityState;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

import static com.nucleolab.fusionlab.FusionLabContent.*;

/**
 * Master controller for 1:1 monumental Magnetic Confinement Fusion experimental facilities.
 * Draws realistic wall-plug FE from adjacent energy buffers (never pretending to be a commercial
 * grid power station), simulates route-authentic plasma physics via McfFacilitySimulator,
 * emits blanket-attenuated fusion neutrons, and syncs 3D plasma geometry to client renderers.
 */
public final class FusionFacilityControllerBlockEntity extends FusionConsole implements RadiationEmitter {
    public static final int FUEL_TICKS = 2400;
    public static final List<String> STATUS = List.of(
            "idle", "experimental_pulse", "h_mode_steady", "burning_plasma",
            "field_reversed", "mirror_trapped", "beta_clamped",
            "vacuum", "coils", "cryo", "field", "no_heating",
            "copper_overheat", "disruption_beta", "fuel", "power", "interlock"
    );

    private final PowerBus power = new PowerBus();
    private final int[] fuelReserve = new int[FusionPlasmaFuel.values().length];
    private FusionFacilityScanner.ScanResult scan = new FusionFacilityScanner.ScanResult(
            new McfFacilitySpec(FusionArchetype.TOKAMAK_SUPERCONDUCTING, MagnetTechnology.LTS_SUPERCONDUCTING,
                    0, 0, 0, 0, 0, 0, 0, 0, 0, 0, false, false, false, false, 1.0),
            BlockPos.ZERO, BlockPos.ZERO, 1);
    private McfFacilityState state = McfFacilityState.idle();
    private FusionPlasmaFuel fuel = FusionPlasmaFuel.DD;
    private int fieldDeciTesla = 50; // 5.0 T
    private int heatingMW = 30;
    private int densityCenti = 90;   // 0.90 x 10^20 m^-3
    private int mirrorDeci = 60;     // 6.0 R_m
    private double breeding;
    private boolean enabled, powerOutage;
    private int screenedTicks;
    public int screenedTicks(){return screenedTicks;}
    public boolean installTape(net.minecraft.server.level.ServerPlayer user){
        var s=user.getMainHandItem();
        if(!s.is(com.nucleolab.xfel.Xfel.COIL.get()) || screenedTicks!=0 || enabled
                || !com.nucleolab.xfel.Xfel.benefits.getAsBoolean()
                || !user.canInteractWithBlock(worldPosition,1) || !com.nucleolab.team.Access.write(user,this))return false;
        var spec=inspect();
        if(standby() || !spec.ready() || spec.magnetTech()!=com.nucleolab.physics.fusionlab.MagnetTechnology.HTS_HIGH_FIELD)return false;
        screenedTicks=24000;
        s.shrink(1);setChanged();
        return true;
    }
    private int steadyTicks;

    // Client-synced 3D visual fields
    private float visualGlow;
    private int visualWidth, visualHeight, visualDepth, visualBaseY;
    private FusionArchetype visualArchetype = FusionArchetype.TOKAMAK_SUPERCONDUCTING;
    private FusionPlasmaFuel visualFuel = FusionPlasmaFuel.DD;
    private float visualMirrorRatio = 6.0f;
    private float visualFieldReversal = 1.0f;
    private boolean visualHasNbi;

    FusionFacilityControllerBlockEntity(BlockPos pos, BlockState block) {
        super(ENTITY.get(), pos, block, MENU);
    }

    public Direction front() { return getBlockState().getValue(FusionFacilityControllerBlock.FACING); }
    public IEnergyStorage energy() { return power; }
    public McfFacilitySpec spec() { return scan.spec(); }
    public McfFacilityState state() { return state; }
    public FusionPlasmaFuel fuel() { return fuel; }
    public boolean isRunning() { return enabled && !standby(); }
    public int steadyTicks() { return steadyTicks; }

    /** Hardwired Safety-Grade RPS / Control-Room Fast Plasma Shutdown hook. */
    public boolean triggerExternalTrip() {
        if (!(level instanceof ServerLevel)) return false;
        enabled = false;
        steadyTicks = 0;
        state = new McfFacilityState(
                state.temperatureKeV(), state.density1e20m3(), state.confinementTimeS(), state.tripleProduct(),
                0.0, state.betaPercent(), state.betaFraction(), state.fieldReversalF(),
                state.lossConeFraction(), state.divertorHeatFluxMWm2(), 0.0, 0.0, 0.0, 0.0, 0.0,
                state.pulseElapsedSeconds(), state.coilThermalFraction(), 0.0, false, true, "disruption_beta");
        syncVisuals(true);
        setChanged();
        return true;
    }

    // Client visual getters
    public float visualGlow() { return visualGlow; }
    public int visualWidth() { return visualWidth; }
    public int visualHeight() { return visualHeight; }
    public int visualDepth() { return visualDepth; }
    public int visualBaseY() { return visualBaseY; }
    public FusionArchetype visualArchetype() { return visualArchetype; }
    public FusionPlasmaFuel visualFuel() { return visualFuel; }
    public float visualMirrorRatio() { return visualMirrorRatio; }
    public float visualFieldReversal() { return visualFieldReversal; }
    public boolean visualHasNbi() { return visualHasNbi; }

    public McfFacilitySpec inspect() {
        if (level instanceof ServerLevel world) {
            var next = FusionFacilityScanner.scan(world, worldPosition, front());
            partial=next.standby();
            if(standby())return scan.spec();
            scan=next;
            if (enabled && installation() != null && !installation().ready()) {
                enabled = false;
                steadyTicks = 0;
                state = McfFacilityState.idle();
                setChanged();
            }
            int maxDeci = Math.max(5, (int) Math.round(scan.spec().magnetTech().maxFieldTesla * 10.0));
            if (fieldDeciTesla > maxDeci) fieldDeciTesla = maxDeci;
        }
        return scan.spec();
    }

    /** Configures controls and warms up via the real McfFacilitySimulator (for demos & GameTests). */
    public void configureForOperation(FusionPlasmaFuel plasmaFuel, double fieldT, int heatMW,
                                      double density, double mirrorRatio, double warmSeconds) {
        inspect();
        this.fuel = plasmaFuel;
        this.fieldDeciTesla = Math.clamp((int) Math.round(fieldT * 10.0), 5,
                Math.max(5, (int) Math.round(scan.spec().magnetTech().maxFieldTesla * 10.0)));
        this.heatingMW = Math.clamp(heatMW, 5, 120);
        this.densityCenti = Math.clamp((int) Math.round(density * 100.0), 20, 260);
        this.mirrorDeci = Math.clamp((int) Math.round(mirrorRatio * 10.0), 20, 100);
        this.fuelReserve[plasmaFuel.ordinal()] = FUEL_TICKS;
        this.power.fillFull();
        this.enabled = true;
        this.powerOutage = false;
        if (warmSeconds > 0.0 && scan.spec().ready()) {
            this.state = McfFacilitySimulator.step(McfFacilityState.idle(), scan.spec(), controls(true), warmSeconds);
            if (this.state.disruptionLatched() || "copper_overheat".equals(this.state.statusCode())) {
                this.enabled = false;
            }
        }
        syncVisuals(true);
        setChanged();
    }

    private boolean hasFuel() {
        if (fuelReserve[fuel.ordinal()] > 0) return true;
        return switch (fuel) {
            case DD -> stack(0).is(FusionContent.DEUTERIUM.get()) && stack(1).is(FusionContent.DEUTERIUM.get());
            case DT -> stack(0).is(FusionContent.DEUTERIUM.get()) && stack(1).is(FusionContent.TRITIUM.get());
            case D_HE3 -> stack(0).is(FusionContent.DEUTERIUM.get()) && stack(1).is(FusionContent.HELIUM3.get());
        };
    }

    private McfControlInput controls(boolean run) {
        return new McfControlInput(fuel, fieldDeciTesla / 10.0, heatingMW,
                densityCenti / 100.0, mirrorDeci / 10.0, run);
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        inspect();
        if(standby())return false;
        int maxDeci = Math.max(5, (int) Math.round(scan.spec().magnetTech().maxFieldTesla * 10.0));
        switch (button) {
            case 0 -> {
                if (enabled || state.disruptionLatched()) return false;
                var all = FusionPlasmaFuel.values();
                fuel = all[(fuel.ordinal() + 1) % all.length];
                powerOutage = false;
            }
            case 1 -> fieldDeciTesla = Math.clamp(fieldDeciTesla - 5, 0, maxDeci);
            case 2 -> fieldDeciTesla = Math.clamp(fieldDeciTesla + 5, 0, maxDeci);
            case 3 -> heatingMW = Math.clamp(heatingMW - 5, 5, 120);
            case 4 -> heatingMW = Math.clamp(heatingMW + 5, 5, 120);
            case 5 -> {
                if (scan.spec().archetype() == FusionArchetype.MAGNETIC_MIRROR) {
                    mirrorDeci = Math.clamp(mirrorDeci - 5, 20, 100);
                } else {
                    densityCenti = Math.clamp(densityCenti - 10, 20, 260);
                }
            }
            case 6 -> {
                if (scan.spec().archetype() == FusionArchetype.MAGNETIC_MIRROR) {
                    mirrorDeci = Math.clamp(mirrorDeci + 5, 20, 100);
                } else {
                    densityCenti = Math.clamp(densityCenti + 10, 20, 260);
                }
            }
            case 7 -> {
                if (level instanceof ServerLevel world) {
                    WestPulseNet.activeStopFromConsole(world, worldPosition, player);
                }
                if (enabled) {
                    enabled = false;
                    steadyTicks = 0;
                    state = McfFacilitySimulator.step(state, scan.spec(), controls(false), 0.0);
                } else {
                    if (!scan.spec().ready() || state.disruptionLatched() || !hasFuel() || fieldDeciTesla <= 0) {
                        return false;
                    }
                    enabled = true;
                }
                powerOutage = false;
            }
            case 8 -> {
                if (!scan.spec().ready()) return false;
                state = McfFacilitySimulator.reset(state, scan.spec());
                enabled = false;
                steadyTicks = 0;
                powerOutage = false;
            }
            default -> { return false; }
        }
        syncVisuals(false);
        setChanged();
        return true;
    }

    @Override protected void tick(ServerLevel world) {
        if (enabled || surveyDue(world)) inspect();
        if(standby())return;
        var old = state;
        if (enabled && !hasFuel()) enabled = false;
        var next = McfFacilitySimulator.step(old, scan.spec(), controls(enabled), 0.05);
        if (next.disruptionLatched() || "copper_overheat".equals(next.statusCode())) {
            enabled = false;
        }
        if (enabled && next.auxHeatingMW() > 0.0) {
            int wallFe = McfFacilitySimulator.wallPlugFePerTick(next);
            boolean shield=screenedTicks>0 && com.nucleolab.xfel.Xfel.benefits.getAsBoolean()
                    && scan.spec().magnetTech()==com.nucleolab.physics.fusionlab.MagnetTechnology.HTS_HIGH_FIELD;
            if(shield)wallFe=com.nucleolab.physics.xfel.Materials.coilLoad(wallFe);
            if (!power.consumeFromGrid(world, com.nucleolab.expedition.Polar.cost(this,wallFe))) {
                enabled = false;
                powerOutage = true;
                next = McfFacilitySimulator.step(old, scan.spec(), controls(false), 0.05);
            } else {
                if(shield){screenedTicks--;setChanged();}
                int idx = fuel.ordinal();
                if (fuelReserve[idx] <= 0) {
                    items.extractItem(0, 1, false);
                    items.extractItem(1, 1, false);
                    fuelReserve[idx] = FUEL_TICKS;
                }
                fuelReserve[idx]--;
                // Experimental tritium breeding blanket test output during D-T burning shots
                if (fuel == FusionPlasmaFuel.DT && scan.spec().blanketCount() >= 8 && next.fusionPowerMW() > 20.0) {
                    double rate = Math.min(1.0, scan.spec().blanketCount() / 32.0)
                            * Math.min(1.0, next.fusionPowerMW() / 150.0) / 40.0;
                    breeding = Math.min(1.0, breeding + rate / 20.0);
                    if (breeding >= 1.0 && stack(2).isEmpty()) {
                        items.setStackInSlot(2, FusionContent.TRITIUM.toStack());
                        breeding = 0.0;
                    }
                }
            }
        }
        state = next;
        steadyTicks = (enabled && state.plasmaGlow() > 0.25) ? Math.min(2000, steadyTicks + 1) : 0;
        if (enabled || !state.equals(old)) setChanged();
        syncVisuals(false);
    }

    private boolean hasBeam(McfFacilitySpec spec) {
        return installation() != null ? installation().count(FusionDesign.Part.BEAM) > 0
                : spec.heatingInjectorCount() > 0;
    }

    private void syncVisuals(boolean force) {
        if (!(level instanceof ServerLevel world)) return;
        float nextGlow = (float) state.plasmaGlow();
        var sp = scan.spec();
        var rig=installation();
        var scale=rig==null?null:rig.scale;
        int w=scale==null?sp.width():scale.width(), h=scale==null?sp.height():scale.height();
        int d=scale==null?sp.depth():scale.depth();
        int by=scale==null?scan.baseYOffset():1+h/2-scale.mid(rig.design);
        boolean changed = force
                || Math.abs(nextGlow - visualGlow) > 0.025f
                || (nextGlow == 0f && visualGlow != 0f)
                || visualWidth != w
                || visualHeight != h
                || visualDepth != d
                || visualBaseY != by
                || visualArchetype != sp.archetype()
                || visualFuel != fuel
                || Math.abs(visualMirrorRatio - (mirrorDeci / 10.0f)) > 0.1f
                || Math.abs(visualFieldReversal - (float) state.fieldReversalF()) > 0.05f
                || visualHasNbi != hasBeam(sp);
        if (changed) {
            visualGlow = nextGlow;
            visualWidth = w;
            visualHeight = h;
            visualDepth = d;
            visualBaseY = by;
            visualArchetype = sp.archetype();
            visualFuel = fuel;
            visualMirrorRatio = mirrorDeci / 10.0f;
            visualFieldReversal = (float) state.fieldReversalF();
            visualHasNbi = hasBeam(sp);
            world.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override protected void observe(ServerPlayer player) {
        GuideProgress.observeFusionFacility(player, this);
    }

    @Override public Optional<PointRadiationSource> emission() {
        if (state.fusionPowerMW() <= 0.1) return Optional.empty();
        var centerPos = scan.center().equals(BlockPos.ZERO) ? worldPosition : scan.center();
        return Optional.of(new PointRadiationSource(RadiationField.center(centerPos),
                McfFacilitySimulator.emission(fuel, state.fusionPowerMW(), scan.spec().blanketCount())));
    }

    private String effectiveStatus() {
        if (installation() != null && !installation().ready()) return "interlock";
        if (state.disruptionLatched() || "copper_overheat".equals(state.statusCode())) return state.statusCode();
        if (!scan.spec().ready()) return scan.spec().diagnosticKey();
        if (fieldDeciTesla <= 0) return "field";
        if (!enabled && !hasFuel()) return "fuel";
        if (powerOutage) return "power";
        return enabled ? state.statusCode() : "idle";
    }

    @Override protected int reading(int i) {
        var sp = scan.spec();
        return switch (i) {
            case 0 -> sp.archetype().ordinal();
            case 1 -> sp.magnetTech().ordinal();
            case 2 -> fuel.ordinal();
            case 3 -> fieldDeciTesla;
            case 4 -> heatingMW;
            case 5 -> sp.archetype() == FusionArchetype.MAGNETIC_MIRROR ? mirrorDeci : densityCenti;
            case 6 -> enabled ? 1 : (state.disruptionLatched() || "copper_overheat".equals(state.statusCode()) ? 2 : 0);
            case 7 -> Math.max(0, STATUS.indexOf(effectiveStatus()));
            case 8 -> (int) Math.round(state.temperatureKeV() * 100.0);
            case 9 -> (int) Math.round(state.density1e20m3() * 1000.0);
            case 10 -> (int) Math.round(state.confinementTimeS() * 1000.0);
            case 11 -> (int) Math.round(state.tripleProduct() * 100.0);
            case 12 -> (int) Math.round(state.qPlasma() * 1000.0);
            case 13 -> (int) Math.round(state.qWall() * 1000.0);
            case 14 -> (int) Math.round(state.fusionPowerMW() * 10.0);
            case 15 -> (int) Math.round(state.wallPlugInputMW() * 10.0);
            case 16 -> (int) Math.round(state.plasmaCurrentMA() * 100.0);
            case 17 -> (int) Math.round(state.betaPercent() * 100.0);
            case 18 -> (int) Math.round(state.betaFraction() * 1000.0);
            case 19 -> (int) Math.round(state.fieldReversalF() * 100.0);
            case 20 -> (int) Math.round(state.lossConeFraction() * 1000.0);
            case 21 -> (int) Math.round(state.divertorHeatFluxMWm2() * 10.0);
            case 22 -> (int) Math.round(state.coilThermalFraction() * 1000.0);
            default -> Math.min(32000, (int) Math.round(state.pulseElapsedSeconds()));
        };
    }

    private final class PowerBus extends EnergyStorage {
        PowerBus() { super(256_000, 4096, 0); }

        void fillFull() { energy = capacity; }

        boolean consumeFromGrid(ServerLevel world, int cost) {
            if (cost <= 0) return true;
            for (var dir : Direction.values()) {
                if (energy >= cost) break;
                pullFrom(world, worldPosition.relative(dir), dir.getOpposite(), cost);
            }
            if (energy < cost) pullFrom(world, worldPosition.relative(front()).below(), Direction.UP, cost);
            if (energy < cost) pullFrom(world, worldPosition.below(2), Direction.UP, cost);
            if (energy < cost) return false;
            energy -= cost;
            setChanged();
            return true;
        }

        private void pullFrom(ServerLevel world, BlockPos pos, Direction side, int target) {
            if (!world.isLoaded(pos)) return;
            var src = world.getCapability(Capabilities.EnergyStorage.BLOCK, pos, side);
            if (src != null && src.canExtract()) {
                int request = receiveEnergy(target - energy, true);
                if (request > 0 && receiveEnergy(src.extractEnergy(request, false), false) > 0) setChanged();
            }
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        var tag = new CompoundTag();
        tag.putFloat("glow", visualGlow);
        tag.putInt("w", visualWidth);
        tag.putInt("h", visualHeight);
        tag.putInt("d", visualDepth);
        tag.putInt("by", visualBaseY);
        tag.putString("arch", visualArchetype.id);
        tag.putString("fuel", visualFuel.id);
        tag.putFloat("rm", visualMirrorRatio);
        tag.putFloat("frev", visualFieldReversal);
        tag.putBoolean("nbi", visualHasNbi);
        return tag;
    }

    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider lookup) {
        visualGlow = tag.getFloat("glow");
        visualWidth = tag.getInt("w");
        visualHeight = tag.getInt("h");
        visualDepth = tag.getInt("d");
        visualBaseY = tag.getInt("by");
        visualArchetype = FusionArchetype.byId(tag.getString("arch"));
        visualFuel = FusionPlasmaFuel.byId(tag.getString("fuel"));
        visualMirrorRatio = tag.contains("rm") ? tag.getFloat("rm") : 6.0f;
        visualFieldReversal = tag.contains("frev") ? tag.getFloat("frev") : 1.0f;
        visualHasNbi = tag.getBoolean("nbi");
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        if(screenedTicks>0)tag.putInt("xfelTape",screenedTicks);
        tag.putString("fuel", fuel.id);
        tag.putInt("fieldDeci", fieldDeciTesla);
        tag.putInt("heatMW", heatingMW);
        tag.putInt("densCenti", densityCenti);
        tag.putInt("mirrorDeci", mirrorDeci);
        tag.putBoolean("enabled", enabled);
        tag.putBoolean("outage", powerOutage);
        tag.putInt("steady", steadyTicks);
        tag.putDouble("breeding", breeding);
        tag.putIntArray("reserve", fuelReserve);
        tag.put("power", power.serializeNBT(lookup));
        tag.putDouble("T", state.temperatureKeV());
        tag.putDouble("n", state.density1e20m3());
        tag.putDouble("tau", state.confinementTimeS());
        tag.putDouble("qP", state.qPlasma());
        tag.putDouble("qW", state.qWall());
        tag.putDouble("fus", state.fusionPowerMW());
        tag.putDouble("wall", state.wallPlugInputMW());
        tag.putDouble("ip", state.plasmaCurrentMA());
        tag.putDouble("betaP", state.betaPercent());
        tag.putDouble("betaF", state.betaFraction());
        tag.putDouble("fRev", state.fieldReversalF());
        tag.putDouble("lossC", state.lossConeFraction());
        tag.putDouble("divF", state.divertorHeatFluxMWm2());
        tag.putDouble("pulseS", state.pulseElapsedSeconds());
        tag.putDouble("coilH", state.coilThermalFraction());
        tag.putDouble("glow", state.plasmaGlow());
        tag.putBoolean("hMode", state.hMode());
        tag.putBoolean("disrupt", state.disruptionLatched());
        tag.putString("status", state.statusCode());
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        tag=com.nucleolab.server.SavedValues.finiteReadings(tag);
        super.loadAdditional(tag, lookup);
        screenedTicks=Math.clamp(tag.getInt("xfelTape"),0,24000);
        fuel = FusionPlasmaFuel.byId(tag.getString("fuel"));
        fieldDeciTesla = tag.contains("fieldDeci") ? tag.getInt("fieldDeci") : 50;
        heatingMW = tag.contains("heatMW") ? tag.getInt("heatMW") : 30;
        densityCenti = tag.contains("densCenti") ? tag.getInt("densCenti") : 90;
        mirrorDeci = tag.contains("mirrorDeci") ? tag.getInt("mirrorDeci") : 60;
        enabled = tag.getBoolean("enabled");
        powerOutage = tag.getBoolean("outage");
        steadyTicks = tag.getInt("steady");
        breeding = tag.getDouble("breeding");
        int[] saved = tag.getIntArray("reserve");
        for (int i = 0; i < Math.min(saved.length, fuelReserve.length); i++) fuelReserve[i] = saved[i];
        if (tag.contains("power")) power.deserializeNBT(lookup, tag.get("power"));
        state = new McfFacilityState(
                tag.getDouble("T"), tag.getDouble("n"), tag.getDouble("tau"),
                tag.getDouble("n") * tag.getDouble("T") * tag.getDouble("tau"),
                tag.getDouble("ip"), tag.getDouble("betaP"), tag.getDouble("betaF"),
                tag.contains("fRev") ? tag.getDouble("fRev") : 1.0,
                tag.getDouble("lossC"), tag.getDouble("divF"),
                tag.getDouble("fus"), enabled ? heatingMW : 0.0, tag.getDouble("wall"),
                tag.getDouble("qP"), tag.getDouble("qW"),
                tag.getDouble("pulseS"), tag.getDouble("coilH"), tag.getDouble("glow"),
                tag.getBoolean("hMode"), tag.getBoolean("disrupt"),
                tag.contains("status") ? tag.getString("status") : "idle"
        );
        visualGlow = (float) state.plasmaGlow();
        visualFuel = fuel;
    }
}
