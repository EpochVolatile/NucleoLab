package com.nucleolab.plant;

import com.nucleolab.server.Performance;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.command.VesselGallery.Exhibit;
import net.minecraft.network.chat.Component;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.plant.ClassifiedReactor;
import com.nucleolab.physics.plant.CoolantType;
import com.nucleolab.physics.plant.ModularReactorControl;
import com.nucleolab.physics.plant.ModularReactorSimulator;
import com.nucleolab.physics.plant.ModularReactorState;
import com.nucleolab.physics.plant.PlantAssemblySpec;
import com.nucleolab.physics.plant.PowerIslandSimulator;
import com.nucleolab.physics.plant.PowerIslandState;
import com.nucleolab.physics.plant.ReactorArchetype;
import com.nucleolab.physics.plant.ReactorClassifier;
import com.nucleolab.physics.radiation.PointRadiationSource;
import com.nucleolab.radiation.RadiationEmitter;
import com.nucleolab.radiation.RadiationField;
import com.nucleolab.sample.SampleContent;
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

import static com.nucleolab.plant.PlantContent.*;

/**
 * Master controller for giant modular reactor vessels (5x7x5..13x17x13, flagship 7x11x7).
 * Auto-classifies built geometry across spectrum/coolant/fuel/loop axes, steps multi-spectrum
 * neutronics and the connected power island, and broadcasts live animation parameters to all
 * roof CRDM drives, transparent coolant pipes, centrifugal pumps, pressurizers, and freeze plugs.
 */
public final class PlantReactorControllerBlockEntity extends LabMachine implements RadiationEmitter {
    public static final List<CoolantType> ACTIVE_COOLANTS = List.of(CoolantType.values());
    public static final List<String> STATUS_CODES = List.of(
            "idle", "subcritical", "operating", "rising", "scram", "drained",
            "vessel_open", "no_fuel", "no_crdm", "no_pump", "sodium_water_hazard",
            "pwr_needs_pressurizer", "pwr_needs_sg", "msr_needs_salt_fuel",
            "fast_needs_mox_or_salt", "natural_u_needs_heavy_water",
            "lfr_needs_heater", "scwr_needs_pressurizer");

    private CoolantType coolant = CoolantType.PRESSURIZED_WATER;
    private PlantTopologyScanner.ScanResult scan;
    private ClassifiedReactor classified;
    private ModularReactorState reactor = ModularReactorState.COLD;
    private PowerIslandState island = PowerIslandState.IDLE;
    private double rodInsertion = 1.0;
    private double pumpDemand = 1.0;
    private boolean interlock = true;
    private boolean enabled;
    private float visualGlow;
    private int visualWidth = 7;
    private int visualHeight = 11;
    private int visualColor = 0x38a6ff;

    public PlantReactorControllerBlockEntity(BlockPos pos, BlockState state) {
        super(REACTOR_ENTITY.get(), pos, state, REACTOR_MENU);
    }

    public Direction front() { return getBlockState().getValue(PlantReactorControllerBlock.FACING); }
    public CoolantType coolant() {
        if(remote!=null) { var p=target(); return p==null?coolant:p.coolant(); }
        return coolant; }
    public ModularReactorState reactorState() {
        if(remote!=null) { var p=target(); return p==null?reactor:p.reactorState(); }
        return reactor; }
    public PowerIslandState powerIslandState() {
        if(remote!=null) { var p=target(); return p==null?PowerIslandState.IDLE:p.powerIslandState(); }
        return island; }
    public ClassifiedReactor classified() {
        if(remote!=null) { var p=target(); return p==null?null:p.classified(); }
        return classified; }
    public PlantTopologyScanner.ScanResult lastScan() {
        if(remote!=null) { var p=target(); return p==null?null:p.lastScan(); }
        return scan; }
    public boolean enabled() {
        if(remote!=null) { var p=target(); return p==null?false:p.enabled(); }
        return enabled && fault==null; }
    public double rodInsertion() {
        if(remote!=null) { var p=target(); return p==null?0:p.rodInsertion(); }
        return rodInsertion; }
    public boolean isRunning() {
        if(remote!=null) { var p=target(); return p==null?false:p.isRunning(); }
        return enabled() && !reactor.scramLatched() && !reactor.saltDrained(); }
    public double liveThermalPowerMW() {
        if(remote!=null) { var p=target(); return p==null?0:p.liveThermalPowerMW(); }
        return reactor.thermalPowerMW(); }
    public double liveKeff() {
        if(remote!=null) { var p=target(); return p==null?0:p.liveKeff(); }
        return reactor.keff(); }
    public double liveCoreTempK() {
        if(remote!=null) { var p=target(); return p==null?0:p.liveCoreTempK(); }
        return reactor.coreTempK(); }
    public double livePressureMPa() {
        if(remote!=null) { var p=target(); return p==null?0:p.livePressureMPa(); }
        return reactor.pressureMPa(); }
    public boolean isScramLatched() {
        if(remote!=null) { var p=target(); return p==null?false:p.isScramLatched(); }
        return reactor.scramLatched(); }

    /** Hardwired Safety-Grade RPS / Control-Room SCRAM command for live in-world I&C coupling. */
    public boolean triggerExternalScram() {
        if(remote!=null) { var p=target(); return p==null?false:p.triggerExternalScram(); }

        if (!(level instanceof ServerLevel server)) return false;
        inspect();
        latchScram();
        syncConnectedMachinery(server);
        setChanged();
        return reactor.scramLatched();
    }

    private void latchScram() {
        boolean previous = reactor.scramLatched();
        enabled = false;
        rodInsertion = 1.0;
        reactor = ModularReactorSimulator.step(reactor, scan.spec(), classified,
                new ModularReactorControl(1.0, pumpDemand, true, interlock, false, false), 0.0);
        if (!previous && reactor.scramLatched())
            com.nucleolab.LabSounds.play(this, com.nucleolab.LabSounds.SCRAM);
    }

    public boolean resetScram() {
        if(remote!=null) { var p=target(); return p==null?false:p.resetScram(); }

        if (!(level instanceof ServerLevel server)) return false;
        inspect();
        if (standby()) return false;
        if (!reactor.scramLatched() && !reactor.saltDrained()) return true;
        enabled = false;
        rodInsertion = 1.0;
        reactor = ModularReactorSimulator.reset(reactor, scan.spec(), classified);
        syncConnectedMachinery(server);
        setChanged();
        return !reactor.scramLatched();
    }

    /** Closed-loop Auto-CRDM PID control-rod actuator hook. */
    public void applyAutoCrdmRod(double nextInsertion) {
        if(remote!=null) {var p=target(); if(p!=null)p.applyAutoCrdmRod(nextInsertion);return;}
        if (!(level instanceof ServerLevel server)) return;
        if (standby() || !enabled || reactor.scramLatched() || reactor.saltDrained()) return;
        rodInsertion = Math.clamp(nextInsertion, 0.02, 0.98);
        syncConnectedMachinery(server);
        setChanged();
    }
    public float visualGlow() { return visualGlow; }
    public int visualWidth() { return visualWidth; }
    public int visualHeight() { return visualHeight; }
    public int visualColor() { return visualColor; }

    public void configure(CoolantType nextCoolant, double nextInsertion, boolean run) {
        coolant = reference==null?nextCoolant:WorkingVessel.of(reference).coolant;
        rodInsertion = Math.clamp(nextInsertion, 0.0, 1.0);
        enabled = run;
        inspect();
        setChanged();
    }

    private BlockPos remote;
    private Exhibit remoteType;
    public BlockPos remotePanel() { return remote; }

    public void linkPlant(BlockPos target,Exhibit expected) {
        remote=target.immutable();
        remoteType=expected;
        setChanged();
    }

    // The desk has neither a second simulation nor a copy of the plant inventory.
    private PlantReactorControllerBlockEntity target() {
        if(remote!=null && level instanceof ServerLevel server && server.isLoaded(remote)
                && server.getBlockEntity(remote) instanceof PlantReactorControllerBlockEntity p
                && p.remote==null && p.modern && p.reference==remoteType)return p;
        return null;
    }

    private boolean modern, longTrain;
    private Exhibit reference;
    private WorkingVessel.Fault fault;

    public BlockPos linkedFacility() { return remote; }
    public void interlocks(java.util.function.Consumer<BlockPos> output) {
        if (reference!=null) {
            var vessel=!modern?WorkingVessel.original(reference):longTrain?
                    WorkingVessel.of(reference):WorkingVessel.shortTrain(reference);
            vessel.layout().keySet().forEach(local->output.accept(vessel.at(worldPosition,front(),local)));
        } else if(scan!=null && scan.vesselWidth()>0) {
            for(int x=0;x<scan.vesselWidth();x++) for(int z=0;z<scan.vesselWidth();z++)
                for(int y=0;y<scan.vesselHeight();y++)
                    output.accept(PlantTopologyScanner.vesselAt(worldPosition,front(),scan.vesselWidth(),x,y,z));
            scan.crdms().forEach(output);scan.pumps().forEach(output);scan.freezePlugs().forEach(output);
            scan.reformers().forEach(output);scan.refuelers().forEach(output);scan.pressurizers().forEach(output);
            scan.primaryPipes().keySet().forEach(output);scan.secondaryPipes().keySet().forEach(output);
            if(scan.turbineController()!=null)output.accept(scan.turbineController());
            if(scan.coolingTowerBasin()!=null)output.accept(scan.coolingTowerBasin());
        }
    }
    private int batches;
    public int batchProgress(){return batches;}
    boolean useBatch(){
        if(batches<100||remote!=null||standby()||!isRunning()||liveThermalPowerMW()<=1||fault!=null)return false;
        batches=0;setChanged();return true;
    }
    public Exhibit reference() { return reference; }
    public WorkingVessel.Fault fault() {
        if(remote!=null) { var p=target(); return p==null?null:p.fault(); }
        return fault; }

    public void bind(Exhibit type) {
        reference=type;
        modern=level instanceof ServerLevel server && WorkingVessel.modernAt(server,worldPosition,front());
        longTrain=level instanceof ServerLevel server && WorkingVessel.longAt(server,worldPosition,front());
        coolant=WorkingVessel.of(type).coolant;
        setChanged();
    }

    public void reportFault(ServerPlayer player) {
        if(remote!=null) {
            var p=target();
            if(p!=null)p.reportFault(player);
            else player.displayClientMessage(Component.translatable("nucleolab.scale.offline",remote.getX(),remote.getY(),remote.getZ()),false);
            return;
        }
        if (fault==null) return;
        var p=fault.pos();
        player.displayClientMessage(fault.unloaded()?Component.translatable("nucleolab.scale.paused")
                :Component.translatable("nucleolab.scale.missing",fault.expected().getName(),p.getX(),p.getY(),p.getZ()),false);
    }

    void disconnect() {
        if (!(level instanceof ServerLevel server) || scan==null) return;
        island=PowerIslandState.IDLE;
        PlantPowerBridge.syncPowerIsland(server,scan.turbineController(),scan.coolingTowerBasin(),island,coolant,false,false);
        for(var p:scan.crdms()) if(server.isLoaded(p) && server.getBlockEntity(p) instanceof CrdmDriveBlockEntity drive)
            drive.syncState(1,true);
        for(var p:scan.pumps()) if(server.isLoaded(p) && server.getBlockEntity(p) instanceof CoolantPumpBlockEntity pump)
            pump.syncState(0,coolant.colorRgb);
        for(var pipes:List.of(scan.primaryPipes(),scan.secondaryPipes())) for(var e:pipes.entrySet())
            if(server.isLoaded(e.getKey()) && server.getBlockEntity(e.getKey()) instanceof CoolantPipeBlockEntity pipe)
                pipe.syncFlow(coolant.colorRgb,0,e.getValue());
    }

    public boolean standby() {
        if(remote!=null) {
            if(level==null || !level.isLoaded(remote))return true;
            var linked=target();
            return linked!=null && linked.standby();
        }
        return fault!=null && fault.unloaded();
    }

    private PlantTopologyScanner.ScanResult suspend(BlockPos pos) {
        fault=new WorkingVessel.Fault(pos,null,true);
        if(scan==null){
            scan=PlantTopologyScanner.invalid(worldPosition,coolant);
            classified=ReactorClassifier.classify(scan.spec());
        }
        return scan;
    }

    /** Read-only walk for the training desk. Unlike inspect(), this cannot trip, bind, or advance a plant. */
    public boolean intactForExercise() {
        if (!(level instanceof ServerLevel l) || remote!=null || !isRunning() || standby()
                || classified==null || !classified.operable() || scan==null) return false;
        if (reference==null) {
            var survey=new PlantTopologyScanner();
            var candidate=survey.scan(l,worldPosition,front(),coolant);
            return survey.waiting()==null && ReactorClassifier.classify(candidate.spec()).operable();
        }
        return (!modern?WorkingVessel.original(reference):longTrain?
                WorkingVessel.of(reference):WorkingVessel.shortTrain(reference)).inspect(l,worldPosition,front()).fault()==null;
    }

    public PlantTopologyScanner.ScanResult inspect() {
        if(remote!=null) {
            var p=target();
            return p==null?PlantTopologyScanner.invalid(worldPosition,coolant):p.inspect();
        }
        if (level instanceof ServerLevel server) {
            if(reference==null) {
                var id=WorkingVessel.identify(server,worldPosition,front());
                if(id!=null) bind(id);
            }
            if(reference==null) {
                var survey=new PlantTopologyScanner();
                var candidate=survey.scan(server,worldPosition,front(),coolant);
                if(survey.waiting()!=null)return suspend(survey.waiting());
                fault=null;
                scan=candidate;
                classified=ReactorClassifier.classify(scan.spec());
            } else {
                var result=(!modern?WorkingVessel.original(reference):longTrain?
                        WorkingVessel.of(reference):WorkingVessel.shortTrain(reference)).inspect(server,worldPosition,front());
                if(result.fault()!=null && result.fault().unloaded())return suspend(result.fault().pos());
                var next=ReactorClassifier.classify(result.scan().spec());
                if(!next.operable()) {
                    if(fault==null || fault.unloaded()) disconnect();
                    // A temporarily absent chunk suspends the simulation. A confirmed
                    // missing part requires a deliberate restart even after repair.
                    if(enabled && (result.fault()==null || !result.fault().unloaded())) {
                        enabled=false;
                        rodInsertion=1.0;
                        setChanged();
                    }
                }
                scan=result.scan();
                classified=next;
                fault=result.fault();
            }
        }
        return scan;
    }

    public void setPumpDemand(double demand) {
        pumpDemand = Math.clamp(demand, 0.0, 1.0);
        setChanged();
    }

    public boolean triggerOnlineRefuel() {
        if (!(level instanceof ServerLevel server)) return false;
        inspect();
        if (standby() || classified == null
                || (classified.archetype() != ReactorArchetype.PHWR_CANDU
                        && classified.archetype() != ReactorArchetype.MAGNOX_AGR)
                || !scan.spec().hasOnlineRefueler() || !enabled || reactor.scramLatched()) return false;
        int before = reactor.onlineRefuelCount();
        var control = new ModularReactorControl(rodInsertion, pumpDemand, false, interlock, false, enabled, true);
        reactor = ModularReactorSimulator.step(reactor, scan.spec(), classified, control, 0.05);
        syncConnectedMachinery(server);
        setChanged();
        return reactor.onlineRefuelCount() > before;
    }

    public void advance(double seconds) {
        if(remote!=null)return;
        if (!(level instanceof ServerLevel server)) return;
        inspect();
        if(fault!=null && fault.unloaded()) return;
        var control = new ModularReactorControl(rodInsertion, pumpDemand, false, interlock, false, enabled, false);
        reactor = ModularReactorSimulator.step(reactor, scan.spec(), classified, control, seconds);
        if (reactor.scramLatched() || reactor.saltDrained()) {
            enabled = false;
            rodInsertion = 1.0;
        }
        island = PowerIslandSimulator.step(island, scan.spec(), classified, reactor,
                enabled && !reactor.saltDrained() ? pumpDemand : 0.0, seconds, modern && reference!=null ? WorkingVessel.of(reference).cycle:null);

        if(remote==null){
            var route=com.nucleolab.team.Progression.routes.getAsBoolean()?IndustrialService.route(this):
                    com.nucleolab.physics.plant.IndustrialRoutes.OTHER;
            if(seconds>0)batches=route.accrue(batches,reactor.thermalPowerMW(),isRunning());
            island=route.dispatch(island,com.nucleolab.team.Collective.benefit(this,2));
        }

        // Emit bred fissile sample (Pu-239 for SFR/MOX, U-233 for Thorium MSR) once breeding fills
        if (classified.operable() && reactor.breedingProgress() >= 1.0 && stack(0).isEmpty()) {
            String bredId = classified.archetype() == ReactorArchetype.MSR_THERMAL
                    || classified.archetype() == ReactorArchetype.MSR_FAST ? "u233" : "pu239";
            items.setStackInSlot(0, SampleContent.sample(bredId));
            reactor = new ModularReactorState(reactor.neutronFlux(), reactor.delayedPrecursor(), reactor.keff(),
                    reactor.coreTempK(), reactor.coolantOutletK(), reactor.pressureMPa(), reactor.thermalPowerMW(),
                    reactor.voidFraction(), reactor.xenonDeltaK(), reactor.breedingRatio(), 0.0,
                    reactor.coreGlow(), reactor.freezePlugMelted(), reactor.saltDrained(), reactor.scramLatched(),
                    reactor.statusCode(), reactor.processHeatMW(), reactor.hydrogenProgress(),
                    reactor.fuelDepletion(), reactor.onlineRefuelCount());
        }

        // Emit clean industrial hydrogen_cell into connected Process Heat Reformer when high-temp VHTR/GFR fills
        if (reactor.hydrogenProgress() >= 1.0 && !scan.reformers().isEmpty()) {
            boolean deposited = false;
            for (var rpos : scan.reformers()) {
                if (!server.isLoaded(rpos)) continue;
                if (server.getBlockEntity(rpos) instanceof ProcessHeatReformerBlockEntity reformer
                        && reformer.depositHydrogen()) {
                    deposited = true;
                    break;
                }
            }
            if (deposited) {
                reactor = new ModularReactorState(reactor.neutronFlux(), reactor.delayedPrecursor(), reactor.keff(),
                        reactor.coreTempK(), reactor.coolantOutletK(), reactor.pressureMPa(), reactor.thermalPowerMW(),
                        reactor.voidFraction(), reactor.xenonDeltaK(), reactor.breedingRatio(), reactor.breedingProgress(),
                        reactor.coreGlow(), reactor.freezePlugMelted(), reactor.saltDrained(), reactor.scramLatched(),
                        reactor.statusCode(), reactor.processHeatMW(), 0.0,
                        reactor.fuelDepletion(), reactor.onlineRefuelCount());
            }
        }

        syncConnectedMachinery(server,seconds>0);
        setChanged();
    }

    void tickServer() {
        if (!(level instanceof ServerLevel server)) return;
        if (server.getGameTime() % 5 != 0) return;
        long perfStart=Performance.begin(server,Performance.Part.REACTOR,worldPosition.asLong());
        try {
            advance(0.25);
        } finally {Performance.end(server,Performance.Part.REACTOR,perfStart);}

    }

    private void syncConnectedMachinery(ServerLevel server) {
        syncConnectedMachinery(server,false);
    }

    private void syncConnectedMachinery(ServerLevel server, boolean step) {
        if (scan == null || standby()) return;
        float rod = (float) rodInsertion;
        boolean scram = reactor.scramLatched();
        for (var pos : scan.crdms()) {
            if (server.isLoaded(pos) && server.getBlockEntity(pos) instanceof CrdmDriveBlockEntity crdm) crdm.syncState(rod, scram);
        }
        float flow = (float) island.coolantFlowFraction();
        int primaryColor = classified.archetype() == ReactorArchetype.SMR_INTEGRAL ? 0xe4f7ff : coolant.colorRgb;
        for (var entry : scan.primaryPipes().entrySet()) {
            if (server.isLoaded(entry.getKey()) && server.getBlockEntity(entry.getKey()) instanceof CoolantPipeBlockEntity pipe) {
                pipe.syncFlow(primaryColor, flow, entry.getValue());
            }
        }
        int secColor = modern && (reference==Exhibit.GFR || reference==Exhibit.MSR) ? coolant.colorRgb
                : classified.archetype() == ReactorArchetype.SFR && !scan.spec().hasSteamGenerator()
                ? CoolantType.LIQUID_SODIUM.colorRgb : 0xe4f7ff;
        for (var entry : scan.secondaryPipes().entrySet()) {
            if (server.isLoaded(entry.getKey()) && server.getBlockEntity(entry.getKey()) instanceof CoolantPipeBlockEntity pipe) {
                pipe.syncFlow(secColor, island.turbineRpm() > 20 ? Math.max(0.3f, flow) : 0f, entry.getValue());
            }
        }
        for (var pos : scan.pumps()) {
            if (server.isLoaded(pos) && server.getBlockEntity(pos) instanceof CoolantPumpBlockEntity pump) {
                pump.syncState((float) island.pumpRpm(), coolant.colorRgb);
            }
        }
        for (var pos : scan.pressurizers()) {
            if (server.isLoaded(pos) && server.getBlockEntity(pos) instanceof PressurizerBlockEntity pz) {
                float lvl = (float) Math.clamp(0.45 + 0.25 * (reactor.pressureMPa() / 16.0), 0.2, 0.8);
                pz.syncState((float) reactor.pressureMPa(), lvl, 9);
            }
        }
        for (var pos : scan.freezePlugs()) {
            if (server.isLoaded(pos) && server.getBlockEntity(pos) instanceof FreezePlugBlockEntity plug) {
                plug.syncState(reactor.freezePlugMelted(), reactor.saltDrained() ? 1.0f : 0.0f);
            }
        }
        for (var pos : scan.reformers()) {
            if (server.isLoaded(pos) && server.getBlockEntity(pos) instanceof ProcessHeatReformerBlockEntity reformer) {
                reformer.syncState((float) reactor.coolantOutletK(), (float) reactor.processHeatMW(),
                        (float) reactor.hydrogenProgress());
            }
        }
        for (var pos : scan.refuelers()) {
            if (server.isLoaded(pos) && server.getBlockEntity(pos) instanceof OnlineRefuelMachineBlockEntity refueler) {
                refueler.syncState(reactor.onlineRefuelCount(), (float) reactor.fuelDepletion());
            }
        }
        PlantPowerBridge.syncPowerIsland(server, scan.turbineController(), scan.coolingTowerBasin(),
                island, coolant, isRunning(), step);

        float nextGlow = (float) reactor.coreGlow();
        int nextColor = switch (coolant) {
            case MOLTEN_SALT -> 0xff9a3c;
            case HEAVY_WATER -> 0x2b7fff;
            case CARBON_DIOXIDE -> 0xa8e0ff;
            case HELIUM_GAS -> 0xffe08a;
            case LEAD_BISMUTH -> 0x9c8cff;
            case SUPERCRITICAL_WATER -> 0x9cf7ff;
            case BOILING_WATER -> classified.archetype() == ReactorArchetype.GRAPHITE_WATER_RBMK && reactor.voidFraction() > 0.15
                    ? 0xff5a42 : 0x5cc4ff;
            default -> classified.archetype() == ReactorArchetype.SMR_INTEGRAL ? 0x38e5ff
                    : (classified.spectrum() == com.nucleolab.physics.plant.NeutronSpectrum.FAST ? 0xa56eff : 0x45d4ff);
        };
        if (Math.abs(nextGlow - visualGlow) > 0.025f || nextWidthDiff() || nextColor != visualColor) {
            visualGlow = nextGlow;
            visualWidth = scan.vesselWidth();
            visualHeight = scan.vesselHeight();
            visualColor = nextColor;
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private boolean nextWidthDiff() {
        return scan != null && (scan.vesselWidth() != visualWidth || scan.vesselHeight() != visualHeight);
    }

    private boolean serverMayOperate(ServerPlayer player,PlantReactorControllerBlockEntity p) {
        return player.level()==level && level.mayInteract(player,p.getBlockPos());
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        if(remote!=null) {
            var p=target();
            if(p==null){reportFault(player);return false;}
            if(!serverMayOperate(player,p))return false;
            boolean ok=p.press(player,button);
            if(ok)p.setChanged();
            return ok;
        }
        if (!(level instanceof ServerLevel server)) return false;
        inspect();
        if(fault!=null && button!=4) { reportFault(player); return false; }
        if(reference!=null && button==0) {
            player.displayClientMessage(Component.translatable("nucleolab.scale.locked"),true);
            return false;
        }
        switch (button) {
            case 0 -> { // Cycle active coolant charging when stopped
                if (enabled || reactor.saltDrained()) return false;
                int idx = (ACTIVE_COOLANTS.indexOf(coolant) + 1) % ACTIVE_COOLANTS.size();
                coolant = ACTIVE_COOLANTS.get(idx);
                inspect();
            }
            case 1 -> { // Withdraw rods -5%
                if (reactor.scramLatched() || reactor.saltDrained()) return false;
                rodInsertion = Math.clamp(Math.round((rodInsertion - 0.05) * 20.0) / 20.0, 0.0, 1.0);
            }
            case 2 -> { // Insert rods +5%
                if (reactor.scramLatched() || reactor.saltDrained()) return false;
                rodInsertion = Math.clamp(Math.round((rodInsertion + 0.05) * 20.0) / 20.0, 0.0, 1.0);
            }
            case 3 -> { // Start / Stop
                if (enabled) {
                    enabled = false;
                } else {
                    if (!classified.operable() || reactor.scramLatched() || reactor.saltDrained()) return false;
                    enabled = true;
                }
            }
            case 4 -> { // SCRAM
                latchScram();
            }
            case 5 -> { // Reset after SCRAM or Drain
                if (!reactor.scramLatched() && !reactor.saltDrained()) return false;
                enabled = false;
                rodInsertion = 1.0;
                reactor = ModularReactorSimulator.reset(reactor, scan.spec(), classified);
            }
            case 6 -> interlock = !interlock;
            case 7 -> { // MSR Passive Freeze-Plug Drain Demonstration!
                if (coolant != CoolantType.MOLTEN_SALT || !scan.spec().hasFreezePlug() || !scan.spec().hasDrainTank()) {
                    return false;
                }
                enabled = false;
                rodInsertion = 1.0;
                reactor = ModularReactorSimulator.step(reactor, scan.spec(), classified,
                        new ModularReactorControl(1.0, 0.0, false, false, true, true), 0.05);
            }
            case 8 -> pumpDemand = pumpDemand > 0.5 ? 0.3 : 1.0;
            case 9 -> { // CANDU / PHWR online refueling at full power!
                if (!triggerOnlineRefuel()) return false;
                GuideProgress.observePlant(player, this);
                return true;
            }
            default -> { return false; }
        }
        syncConnectedMachinery(server);
        GuideProgress.observePlant(player, this);
        return true;
    }

    @Override protected void observe(ServerPlayer player) {
        if(remote!=null) {
            var p=target();
            if(p!=null)p.observe(player);
            return;
        }
        if (classified == null) inspect();
        GuideProgress.observePlant(player, this);
    }

    public boolean triggerFreezePlugTest() {
        if (!(level instanceof ServerLevel server)) return false;
        inspect();
        if (coolant != CoolantType.MOLTEN_SALT || !scan.spec().hasFreezePlug() || !scan.spec().hasDrainTank()) return false;
        enabled = false;
        rodInsertion = 1.0;
        reactor = ModularReactorSimulator.step(reactor, scan.spec(), classified,
                new ModularReactorControl(1.0, 0.0, false, false, true, true), 0.05);
        syncConnectedMachinery(server);
        setChanged();
        return reactor.saltDrained();
    }

    @Override public Optional<PointRadiationSource> emission() {
        if (scan == null || classified == null || reactor.thermalPowerMW() <= 0.1 || reactor.saltDrained()) {
            return Optional.empty();
        }
        return Optional.of(new PointRadiationSource(
                RadiationField.center(scan.vesselCenter()),
                ModularReactorSimulator.coreRadiation(reactor, classified)));
    }

    @Override protected int reading(int i) {
        if(remote!=null) {
            var p=target();
            if(p!=null && (i<20 || p.fault!=null))return p.reading(i);
            return switch(i) {
                case 16 -> 8192 | 32768 | ((remoteType.ordinal()+1)<<9);
                case 20 -> remote.getX();
                case 21 -> remote.getY();
                case 22 -> remote.getZ();
                case 23 -> p==null?-2:-3;
                default -> 0;
            };
        }
        var c = classified;
        var s = scan != null ? scan.spec() : null;
        return switch (i) {
            case 0 -> c != null ? c.archetype().ordinal() : ReactorArchetype.CUSTOM_EXPERIMENTAL.ordinal();
            case 1 -> c != null ? c.spectrum().ordinal() : 0;
            case 2 -> coolant.ordinal();
            case 3 -> s != null ? s.fuel().ordinal() : 0;
            case 4 -> fault!=null?6:Math.max(0, STATUS_CODES.indexOf(reactor.statusCode()));
            case 5 -> (int) Math.round(reactor.keff() * 10000);
            case 6 -> (int) Math.round(reactor.coreTempK() * 10);
            case 7 -> (int) Math.round(reactor.pressureMPa() * 100);
            case 8 -> fault!=null?0:(int) Math.round(reactor.thermalPowerMW() * 10);
            case 9 -> (int) Math.round(rodInsertion * 100);
            case 10 -> (int) Math.round(island.turbineRpm());
            case 11 -> standby()?0:(int) Math.round(island.electricalFePerTick());
            case 12 -> (int) Math.round(reactor.breedingRatio() * 100);
            case 13 -> (int) Math.round(reactor.breedingProgress() * 100);
            case 14 -> (int) Math.round(reactor.voidFraction() * 100);
            case 15 -> enabled() ? 1 : reactor.saltDrained() ? 3 : reactor.scramLatched() ? 2 : 0;
            case 16 -> (interlock ? 1 : 0) | (c != null && c.genIV() ? 2 : 0)
                    | (s != null && s.hasFreezePlug() && s.hasDrainTank() ? 4 : 0)
                    | (s != null && s.hasCoolingTower() ? 8 : 0)
                    | (s != null && s.hasOnlineRefueler() ? 16 : 0)
                    | (s != null && s.hasProcessHeatReformer() ? 32 : 0)
                    | (c != null && c.voidReactivityCoeff() > 0 ? 64 : 0)
                    | ((c != null ? c.purpose().ordinal() : 0) << 7)
                    | (reference==null?0:(reference.ordinal()+1)<<9) | (fault==null?0:8192) | (modern?32768:0) | (pumpDemand>.5?16384:0);
            case 17 -> reference!=null?reference.diameter:s != null ? s.vesselWidth() : 0;
            case 18 -> reference!=null?(longTrain?WorkingVessel.of(reference).vesselHeight:reference.height):s != null ? s.vesselHeight() : 0;
            case 20 -> fault==null?0:fault.pos().getX();
            case 21 -> fault==null?0:fault.pos().getY();
            case 22 -> fault==null?0:fault.pos().getZ();
            case 23 -> fault==null?0:fault.unloaded()?-1:Block.getId(fault.expected().defaultBlockState());
            default -> (int) Math.round(island.pumpRpm());
        };
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        var tag = new CompoundTag();
        if(modern)tag.putBoolean("cyclePlant",true);
        if(longTrain)tag.putBoolean("extendedTrain",true);
        if(reference!=null) tag.putString("referencePlant",reference.id);
        tag.putFloat("glow", visualGlow);
        tag.putInt("vw", visualWidth);
        tag.putInt("vh", visualHeight);
        tag.putInt("vc", visualColor);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        if(modern)tag.putBoolean("cyclePlant",true);
        if(longTrain)tag.putBoolean("extendedTrain",true);
        if(reference!=null) tag.putString("referencePlant",reference.id);
        if(remote!=null) {
            tag.putLong("remotePlant",remote.asLong());
            tag.putString("remoteType",remoteType.id);
        }
        tag.putString("coolant", coolant.name());
        tag.putDouble("rod", rodInsertion);
        tag.putDouble("pump", pumpDemand);
        tag.putBoolean("interlock", interlock);
        tag.putBoolean("enabled", enabled);
        tag.putDouble("flux", reactor.neutronFlux());
        tag.putDouble("prec", reactor.delayedPrecursor());
        tag.putDouble("k", reactor.keff());
        tag.putDouble("temp", reactor.coreTempK());
        tag.putDouble("out", reactor.coolantOutletK());
        tag.putDouble("press", reactor.pressureMPa());
        tag.putDouble("mw", reactor.thermalPowerMW());
        tag.putDouble("voidf", reactor.voidFraction());
        tag.putDouble("xe", reactor.xenonDeltaK());
        tag.putDouble("br", reactor.breedingRatio());
        tag.putDouble("bprog", reactor.breedingProgress());
        tag.putDouble("rglow", reactor.coreGlow());
        tag.putBoolean("melt", reactor.freezePlugMelted());
        tag.putBoolean("drained", reactor.saltDrained());
        tag.putBoolean("scram", reactor.scramLatched());
        tag.putString("status", reactor.statusCode());
        tag.putDouble("trpm", island.turbineRpm());
        tag.putDouble("fe", island.electricalFePerTick());
        tag.putDouble("n16", island.bwrTurbineN16Gamma());
        tag.putDouble("pheat", reactor.processHeatMW());
        tag.putDouble("hprog", reactor.hydrogenProgress());
        tag.putInt("Industry",batches);tag.putDouble("depl", reactor.fuelDepletion());
        tag.putInt("refuels", reactor.onlineRefuelCount());
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        modern=tag.getBoolean("cyclePlant");
        longTrain=modern&&tag.getBoolean("extendedTrain");
        if(tag.contains("remotePlant"))for(var t:Exhibit.values())if(t.id.equals(tag.getString("remoteType"))) {
            remote=BlockPos.of(tag.getLong("remotePlant"));
            remoteType=t;
        }
        batches=Math.clamp(tag.getInt("Industry"),0,100);
        if(tag.contains("referencePlant")) {
            for(var t:Exhibit.values()) if(t.id.equals(tag.getString("referencePlant"))) reference=t;
        }
        if (tag.contains("glow")) {
            visualGlow = tag.getFloat("glow");
            visualWidth = tag.getInt("vw");
            visualHeight = tag.getInt("vh");
            visualColor = tag.getInt("vc");
            return;
        }
        if (tag.contains("coolant")) {
            try { coolant = CoolantType.valueOf(tag.getString("coolant")); }
            catch (IllegalArgumentException ignored) { coolant = CoolantType.PRESSURIZED_WATER; }
        }
        if (!tag.contains("temp")) return;
        for(String key:java.util.List.of("rod","pump","flux","prec","k","temp","out","press","mw","voidf",
                "xe","br","bprog","rglow","pheat","hprog","depl","trpm","fe","n16")){
            if(!Double.isFinite(tag.getDouble(key)) || tag.getDouble("temp")<=0){
                reactor=ModularReactorState.COLD;
                island=PowerIslandState.IDLE;
                enabled=false;
                interlock=true;
                rodInsertion=1;
                return;
            }
        }
        rodInsertion = Math.clamp(tag.getDouble("rod"), 0.0, 1.0);
        pumpDemand = Math.clamp(tag.getDouble("pump"), 0.0, 1.0);
        interlock = tag.getBoolean("interlock");
        enabled = tag.getBoolean("enabled");
        reactor = new ModularReactorState(
                tag.getDouble("flux"), tag.getDouble("prec"), tag.getDouble("k"),
                tag.getDouble("temp"), tag.getDouble("out"), tag.getDouble("press"),
                tag.getDouble("mw"), tag.getDouble("voidf"), tag.getDouble("xe"),
                tag.getDouble("br"), tag.getDouble("bprog"), tag.getDouble("rglow"),
                tag.getBoolean("melt"), tag.getBoolean("drained"), tag.getBoolean("scram"),
                tag.getString("status"),
                tag.getDouble("pheat"), tag.getDouble("hprog"), tag.getDouble("depl"), tag.getInt("refuels"));
        island = new PowerIslandState(0, 0, reactor.coolantOutletK(), tag.getDouble("trpm"),
                0, tag.getDouble("fe"), 0, tag.getDouble("n16"));
        visualGlow = (float) reactor.coreGlow();
    }
}
