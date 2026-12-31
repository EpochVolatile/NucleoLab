package com.nucleolab.plant;

import com.nucleolab.team.Access;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.plant.CoolantType;
import com.nucleolab.physics.plant.PowerIslandSimulator;
import com.nucleolab.physics.plant.PowerIslandState;
import com.nucleolab.physics.radiation.PointRadiationSource;
import com.nucleolab.radiation.RadiationEmitter;
import com.nucleolab.radiation.RadiationField;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

import static com.nucleolab.plant.PlantContent.*;

/**
 * Controller for the monumental 5x5x15..7x7x21 multi-stage rotating turbine-generator.
 * Exports high-capacity FE via standard NeoForge Capabilities and emits short-lived N-16 gamma
 * ONLY when driven by direct-cycle BWR steam (zero for PWR/MSR/SFR clean secondary loops).
 */
public final class GiantTurbineControllerBlockEntity extends LabMachine implements RadiationEmitter {
    private final GeneratorBus bus = new GeneratorBus();
    private GiantTurbineStructure.Layout layout = new GiantTurbineStructure.Layout(false, 0, 0, 0, 0, java.util.List.of(), BlockPos.ZERO);
    private PowerIslandState island = PowerIslandState.IDLE;
    private boolean directCycleBwr;
    private boolean hasCoolingTower;
    private int electricalLoad;
    public int electricalLoad() { return electricalLoad; }
    private float visualRpm;
    // A single panel has no shaft. A legacy save may contain the old 5×15
    // defaults, so verify it once the surrounding chunks have loaded.
    private int visualWidth;
    private int visualLength;
    private boolean paired;
    public boolean paired(){return paired;}
    private int visualStages;
    private long lastInspection = -1;
    private boolean visualRunning;

    public long utilityUntil=-1;
    public GiantTurbineControllerBlockEntity(BlockPos pos, BlockState state) {
        super(TURBINE_ENTITY.get(), pos, state, TURBINE_MENU);
    }

    public Direction front() { return getBlockState().getValue(GiantTurbineControllerBlock.FACING); }
    public IEnergyStorage energy() { return bus; }
    public float visualRpm() { return visualRpm; }
    public int visualWidth() { return visualWidth; }
    public int visualLength() { return visualLength; }
    public int visualStages() { return visualStages; }
    public boolean visualRunning() { return visualRunning; }
    public boolean directCycleBwr() { return directCycleBwr; }
    public PowerIslandState islandState() { return island; }
    public GiantTurbineStructure.Layout layout() { return layout; }

    @Override protected void observe(net.minecraft.server.level.ServerPlayer player) {
        GuideProgress.observeTurbine(player, this);
    }

    @Override public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel server) server.scheduleTick(worldPosition, getBlockState().getBlock(), 1);
    }

    void checkShaft(ServerLevel server) {
        // Powered turbines already get a fresh layout from the island.
        if (lastInspection < 0 || server.getGameTime() - lastInspection >= 60) inspect();
    }

    private void measure(ServerLevel server) {
        layout = GiantTurbineStructure.inspect(server, worldPosition, front());
        lastInspection = server.getGameTime();
    }

    public GiantTurbineStructure.Layout inspect() {
        if (level instanceof ServerLevel server) {
            measure(server);
            updateRotor(server, visualRpm, visualRunning);
        }
        return layout;
    }

    void receiveIslandUpdate(ServerLevel server, PowerIslandState next, CoolantType coolant,
                             boolean running, boolean towerConnected, boolean step) {
        measure(server);
        island = next;
        directCycleBwr = coolant == CoolantType.BOILING_WATER || coolant == CoolantType.SUPERCRITICAL_WATER;
        hasCoolingTower = towerConnected;
        int generated = (int) Math.round(next.electricalFePerTick() * 5.0); // 5 ticks per reactor step
        if (step && running && generated > 0 && layout.valid()) {
            utilityUntil=server.getGameTime()+45;
            bus.produce(server, generated);
        }
        updateRotor(server, (float)next.turbineRpm(), running);
        setChanged();
    }

    private void updateRotor(ServerLevel server, float rpm, boolean running) {
        boolean visible = layout.valid();
        int width = visible ? layout.width() : 0;
        int length = visible ? layout.length() : 0;
        int stages = visible ? layout.stages() : 0;
        float speed = visible ? rpm : 0;
        boolean active = visible && running;
        int load = active ? com.nucleolab.physics.feedback.Drive.load(island.electricalFePerTick(), 2000) : 0;
        boolean pair=visible&&IslandWorks.paired(server,worldPosition);
        if (load != electricalLoad || Math.abs(speed - visualRpm) > 18f || (speed == 0f && visualRpm != 0f)
                || width != visualWidth || length != visualLength || stages != visualStages || active != visualRunning || paired!=pair) {
            paired=pair;
            electricalLoad = load;
            visualRpm = speed;
            visualWidth = width;
            visualLength = length;
            visualStages = stages;
            visualRunning = active;
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            setChanged();
        }
    }

    @Override public Optional<PointRadiationSource> emission() {
        var dose = PowerIslandSimulator.turbineRadiation(island);
        if (dose.total() <= 0.05 || !layout.valid()) return Optional.empty();
        return Optional.of(new PointRadiationSource(RadiationField.center(layout.centerPos()), dose));
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> layout.valid() ? 1 : 0;
            case 1 -> layout.width();
            case 2 -> layout.length();
            case 3 -> layout.stages();
            case 4 -> (int) Math.round(island.turbineRpm());
            case 5 -> (int) Math.round(island.steamInletK() * 10);
            case 6 -> (int) Math.round(island.thermalEfficiency() * 1000);
            case 7 -> (int) Math.round(island.electricalFePerTick());
            case 8 -> bus.getEnergyStored();
            case 9 -> (int) Math.round(island.bwrTurbineN16Gamma() * 10);
            case 10 -> (directCycleBwr ? 1 : 0) | (hasCoolingTower ? 2 : 0);
            default -> bus.getMaxEnergyStored();
        };
    }

    private final class GeneratorBus extends EnergyStorage {
        GeneratorBus() { super(4_000_000, 0, 65_536); }

        void produce(ServerLevel server, int produced) {
            int rem = com.nucleolab.climate.CleanGrid.dispatch(server,worldPosition,produced);
            rem = pushFrom(server, worldPosition, rem);
            if (rem > 0 && layout.valid()) {
                var genTail = GiantTurbineStructure.at(worldPosition, front(), layout.width(),
                        layout.width() / 2, 1, layout.length() - 1);
                rem = pushFrom(server, genTail, rem);
                if (rem > 0) rem = feedSubstation(server, genTail, rem);
            }
            com.nucleolab.climate.ClimateData.get(server).power(produced - Math.max(0,rem - (capacity-energy)),true);
            if (rem > 0) energy = Math.min(capacity, energy + rem);
            setChanged();
        }

        // A complete transformer and its first tower cannot fit against the
        // 5-wide turbine casing. Carry only this step's remaining generation
        // down the shaft axis. A trunk never stores or certifies external FE.
        private int feedSubstation(ServerLevel server, BlockPos tail, int rem) {
            var direction = front().getOpposite();
            var source = GiantTurbineControllerBlockEntity.this;
            for (int i = 1; i <= 8; i++) {
                var pos = tail.relative(direction, i);
                if (!server.isLoaded(pos) || !Access.mayConnect(source, pos)
                        || com.nucleolab.command.PlannedPlacement.reserved(server, pos)) break;
                if (server.getBlockState(pos).is(com.nucleolab.grid.Grid.BUS.get())) continue;
                if (i > 1 && server.getBlockEntity(pos) instanceof com.nucleolab.hv.LineEntity station)
                    rem -= station.generation(source, rem);
                break;
            }
            return rem;
        }

        private int pushFrom(ServerLevel server, BlockPos origin, int rem) {
            for (var dir : Direction.values()) {
                if (rem <= 0) break;
                var pos = origin.relative(dir);
                if (!server.isLoaded(pos) || !Access.maySupply(GiantTurbineControllerBlockEntity.this,pos)) continue;
                if(server.getBlockEntity(pos) instanceof com.nucleolab.hv.LineEntity station){
                    rem-=station.generation(GiantTurbineControllerBlockEntity.this,rem);
                    continue;
                }
                var sink = server.getCapability(Capabilities.EnergyStorage.BLOCK, pos, dir.getOpposite());
                if (sink != null && sink.canReceive()) rem -= sink.receiveEnergy(rem, false);
            }
            return rem;
        }

        @Override public int extractEnergy(int amount, boolean simulate) {
            int taken = super.extractEnergy(amount, simulate);
            if (!simulate && taken > 0) setChanged();
            return taken;
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        var tag = new CompoundTag();
        tag.putInt("AudioLoad",electricalLoad);
        tag.putFloat("rpm", visualRpm);
        tag.putInt("w", visualWidth);
        tag.putInt("l", visualLength);
        tag.putInt("st", visualStages);
        tag.putBoolean("run", visualRunning);
        if(paired)tag.putBoolean("pair",true);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.put("energy", bus.serializeNBT(lookup));
        tag.putFloat("rpm", visualRpm);
        tag.putInt("w", visualWidth);
        tag.putInt("l", visualLength);
        tag.putInt("st", visualStages);
        tag.putBoolean("run", visualRunning);
        if(paired)tag.putBoolean("pair",true);
        tag.putBoolean("bwr", directCycleBwr);
        tag.putBoolean("tower", hasCoolingTower);
        tag.putDouble("n16", island.bwrTurbineN16Gamma());
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        tag=com.nucleolab.server.SavedValues.finiteReadings(tag);
        super.loadAdditional(tag, lookup);
        electricalLoad = Math.clamp(tag.getInt("AudioLoad"),0,16);
        if (tag.contains("rpm")) visualRpm = tag.getFloat("rpm");
        if (tag.contains("w")) visualWidth = tag.getInt("w");
        if (tag.contains("l")) visualLength = tag.getInt("l");
        if (tag.contains("st")) visualStages = tag.getInt("st");
        visualRunning = tag.getBoolean("run");
        paired=tag.getBoolean("pair");
        if (tag.contains("energy")) bus.deserializeNBT(lookup, tag.get("energy"));
        directCycleBwr = tag.getBoolean("bwr");
        hasCoolingTower = tag.getBoolean("tower");
        island = new PowerIslandState(0, 0, 300, visualRpm, 0, 0, 0, tag.getDouble("n16"));
    }
}
