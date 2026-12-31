package com.nucleolab.reactor;

import com.nucleolab.server.Performance;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.fuel.FuelContent;
import com.nucleolab.physics.radiation.PointRadiationSource;
import com.nucleolab.physics.reactor.ReactorControlInput;
import com.nucleolab.physics.reactor.ReactorSimulator;
import com.nucleolab.physics.reactor.ReactorState;
import com.nucleolab.physics.reactor.XenonPoisonModel;
import com.nucleolab.physics.reactor.XenonPoisonModel.Lesson;
import com.nucleolab.power.HeatExchangerBlock;
import com.nucleolab.radiation.RadiationEmitter;
import com.nucleolab.radiation.RadiationField;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class PoolReactorControllerBlockEntity extends BlockEntity implements RadiationEmitter, MenuProvider {
    private static final int PERIOD = 5;
    private PoolStructure structure;
    private ReactorSimulator simulator;
    private ReactorState state = ReactorState.cold();
    private double insertion = 1;
    private boolean interlock = true;
    private double fePerTick;
    private int criticalTicks;
    private boolean xenonEnabled;
    private boolean clad,hafnium,screened;
    public boolean screened(){return screened;}
    /** Teaching rabbit, one sealed return capsule per nickel target. Never changes core control or safety state. */
    public boolean activateNickel(ServerPlayer player){
        var target=player.getMainHandItem();
        if(!target.is(com.nucleolab.field.Field.NI62.get()) || state.scramActive()
                || !state.inTeachingBand() || !inspect().valid())return false;
        target.shrink(1);
        player.getInventory().placeItemBackInInventory(com.nucleolab.field.Field.NI63.toStack());
        return true;
    }
    public boolean retrofit(net.minecraft.world.item.ItemStack s){
        if(!state.scramActive() || !inspect().valid())return false;
        if(!hafnium && s.is(com.nucleolab.field.Field.HAF.get()))hafnium=true;
        else if(!screened && !xenon.spent() && s.is(com.nucleolab.xfel.Xfel.ARMOUR.get())
                && com.nucleolab.xfel.Xfel.benefits.getAsBoolean())screened=true;
        else if(!clad && !screened && s.is(com.nucleolab.field.Field.REPAIRED.get()) && !xenon.spent())clad=true;
        else return false;
        s.shrink(1);setChanged();return true;
    }
    private Lesson xenon = Lesson.EMPTY;

    public PoolReactorControllerBlockEntity(BlockPos pos, BlockState block) {
        super(ReactorContent.ENTITY.get(), pos, block);
    }

    public Direction front() { return getBlockState().getValue(PoolReactorControllerBlock.FACING); }
    public ReactorState state() { return state; }
    public double insertion() { return insertion; }
    public boolean interlock() { return interlock; }
    public boolean standby() {return structure!=null && structure.fault()==PoolStructure.Fault.UNLOADED;}
    public boolean assembled() { return structure != null && structure.valid(); }
    public PoolStructure structure() { return structure; }
    public double fePerTick() { return fePerTick; }
    public int criticalTicks() { return criticalTicks; }
    public boolean xenonEnabled() { return xenonEnabled; }
    public Lesson xenon() { return xenon; }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new PoolReactorMenu(id, inventory, worldPosition);
    }

    public SyncReactorTelemetryPayload telemetry() {
        return new SyncReactorTelemetryPayload(worldPosition, state, structure, insertion, interlock, fePerTick,
                xenonEnabled, xenon);
    }

    void receive(SyncReactorTelemetryPayload packet) {
        if (level == null || !level.isClientSide || !packet.pos().equals(worldPosition)) return;
        state = packet.state();
        structure = packet.structure();
        insertion = packet.insertion();
        interlock = packet.interlock();
        fePerTick = packet.fePerTick();
        xenonEnabled = packet.xenonEnabled();
        xenon = packet.xenon();
    }

    void synchronize() {
        if (level instanceof ServerLevel server && structure != null)
            PacketDistributor.sendToPlayersTrackingChunk(server, new ChunkPos(worldPosition), telemetry());
    }

    public PoolStructure inspect() {
        if (!(level instanceof ServerLevel server)) throw new IllegalStateException("Inspection requires a server level");
        var next = PoolStructure.inspect(server, worldPosition, front());
        if (next.fault()==PoolStructure.Fault.UNLOADED && (assembled()||standby()))
            next=new PoolStructure(structure.size(),structure.grid(),next.fault(),next.location());
        if (structure == null || !structure.grid().equals(next.grid())) simulator = new ReactorSimulator(next.grid());
        structure = next;
        return structure;
    }

    void tickServer() {
        if (level == null || level.getGameTime() % PERIOD != 0) return;
        long perfStart=Performance.begin((ServerLevel)level,Performance.Part.REACTOR,worldPosition.asLong());
        try {
            advance(PERIOD / 20.0);
            if (standby()) {
                if (level.getGameTime()%10==0) synchronize();
                return;
            }
            criticalTicks = state.inTeachingBand() && assembled() ? Math.min(100, criticalTicks + PERIOD) : 0;
            if (criticalTicks >= 100 || fePerTick > 0) {
                for (var player : ((ServerLevel) level).players()) GuideProgress.observeReactor(player, this);
            }
            if (level.getGameTime() % 10 == 0) synchronize();
        } finally {Performance.end((ServerLevel)level,Performance.Part.REACTOR,perfStart);}

    }

    public void advance(double seconds) {
        inspect();
        if (standby()) { fePerTick=0; return; }
        if (!assembled() && !state.waterCovered() && !state.scramActive()) return;
        var loop = assembled() ? HeatExchangerBlock.find((ServerLevel) level, worldPosition) : null;
        var previous = state;
        double sink = loop == null ? 0 : loop.cooling(previous);
        var input = new ReactorControlInput(com.nucleolab.physics.field.FieldPhysics.insertion(insertion,hafnium), false, interlock, ReactorSimulator.POOL_COOLING + sink);
        simulate(input, seconds);
        if (!state.inTeachingBand()) criticalTicks = 0;
        if (seconds > 0) {
            int produced = loop == null ? 0 : loop.transfer(previous, state, sink, seconds);
            fePerTick = produced / (20 * seconds);
        }
        if (state.scramActive()) insertion = 1;
        if (state.scramActive()) fePerTick = 0;
        setChanged();
    }

    private void simulate(ReactorControlInput input, double seconds) {
        if (!xenonEnabled) {
            state = simulator.step(state, input, assembled(), seconds);
            return;
        }
        boolean improved=screened && com.nucleolab.xfel.Xfel.benefits.getAsBoolean();
        var next = simulator.stepWithXenon(state,input,assembled(),seconds,xenon,clad || improved,improved);
        xenon = next.lesson();
        state = next.reactor();
    }

    boolean toggleXenon() {
        if (!xenonEnabled && !inspect().valid()) return false;
        xenonEnabled = !xenonEnabled;
        xenon = Lesson.EMPTY;
        advance(0);
        setChanged();
        return true;
    }

    /** Replace a spent assembly in place. The core stays shut down and the structure remains intact. */
    boolean exchange(ServerPlayer player) {
        if (!xenonEnabled || !xenon.spent() || !state.scramActive() || !inspect().valid()) return false;
        var inventory = player.getInventory();
        int slot = inventory.findSlotMatchingItem(ReactorContent.FUEL.toStack());
        if (slot < 0 || inventory.getItem(slot).getCount() > 1 && inventory.getFreeSlot() < 0) {
            player.displayClientMessage(Component.translatable("pool.nucleolab.fresh"), true);
            return false;
        }
        inventory.removeItem(slot, 1);
        clad=false;screened=false;
        inventory.placeItemBackInInventory(FuelContent.SPENT.toStack());
        xenon = Lesson.EMPTY;
        advance(0);
        setChanged();
        player.displayClientMessage(Component.translatable("pool.nucleolab.exchanged"), true);
        return true;
    }

    public boolean setInsertion(double fraction) {
        if (!(fraction >= 0 && fraction <= 1) || state.scramActive() || !inspect().valid()) return false;
        insertion = fraction;
        advance(0);
        return true;
    }

    public void setInterlock(boolean enabled) {
        interlock = enabled;
        advance(0);
        setChanged();
    }

    public void scram() {
        boolean wasActive = state.scramActive();
        inspect();
        criticalTicks = 0;
        insertion = 1;
        fePerTick = 0;
        simulate(new ReactorControlInput(1, true, interlock, ReactorSimulator.POOL_COOLING), 0);
        if (!wasActive && state.scramActive()) com.nucleolab.LabSounds.play(this, com.nucleolab.LabSounds.SCRAM);
        setChanged();
    }

    /** Hardwired external RPS / Control-Room SCRAM hook. */
    public boolean triggerExternalScram() {
        if (!(level instanceof ServerLevel)) return false;
        scram();
        synchronize();
        return state.scramActive();
    }

    public boolean isRunning() {
        return assembled() && !state.scramActive() && state.thermalPowerMW() > 0.01;
    }

    public boolean reset() {
        if (!inspect().valid() || !state.scramActive()) return false;
        advance(0);
        insertion = 1;
        state = xenonEnabled ? simulator.reset(state, xenon.state().deltaK()) : simulator.reset(state);
        setChanged();
        return !state.scramActive();
    }

    @Override
    public Optional<PointRadiationSource> emission() {
        if (structure == null || state.neutronFlux() <= 0) return Optional.empty();
        int n = structure.size();
        BlockPos core = GalleryPool.large(level, worldPosition) ? GalleryPool.at(worldPosition, front(), 0, 1, 5)
                : PoolStructure.at(worldPosition, front(), n, (n - 1) / 2, 1, (n - 1) / 2);
        return Optional.of(new PointRadiationSource(RadiationField.center(core), ReactorSimulator.radiation(state)));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        if(screened)tag.putBoolean("xfelClad",true);
        if(clad)tag.putBoolean("clad",true);
        if(hafnium)tag.putBoolean("hafnium",true);
        tag.putDouble("insertion", insertion);
        tag.putBoolean("interlock", interlock);
        tag.putDouble("flux", state.neutronFlux());
        tag.putDouble("precursor", state.delayedPrecursor());
        tag.putDouble("k", state.keff());
        tag.putDouble("temperature", state.coreTempKelvin());
        tag.putDouble("power", state.thermalPowerMW());
        tag.putDouble("glow", state.cherenkovIntensity());
        tag.putBoolean("scram", state.scramActive());
        tag.putBoolean("covered", state.waterCovered());
        tag.putString("status", state.statusCode());
        if (xenonEnabled) {
            var data = new CompoundTag();
            data.putDouble("iodine", xenon.state().iodine());
            data.putDouble("xenon", xenon.state().xenon());
            data.putString("phase", xenon.phase().name());
            data.putDouble("highFlux", xenon.highFlux());
            data.putDouble("atDrop", xenon.atDrop());
            data.putDouble("peak", xenon.peak());
            data.putDouble("exposure", xenon.exposure());
            tag.put("xenonLesson", data);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        screened=tag.getBoolean("xfelClad");
        clad=tag.getBoolean("clad");hafnium=tag.getBoolean("hafnium");
        xenonEnabled = tag.contains("xenonLesson", CompoundTag.TAG_COMPOUND);
        xenon = Lesson.EMPTY;
        if (xenonEnabled) {
            var data = tag.getCompound("xenonLesson");
            var phase = XenonPoisonModel.Phase.BUILDING;
            for (var p : XenonPoisonModel.Phase.values()) if (p.name().equals(data.getString("phase"))) phase = p;
            boolean valid=true;
            for(String field:java.util.List.of("iodine","xenon","highFlux","atDrop","peak","exposure")){
                double value=data.getDouble(field);
                if(!Double.isFinite(value)||value<0)valid=false;
            }
            if(valid)xenon = new Lesson(new XenonPoisonModel.State(data.getDouble("iodine"), data.getDouble("xenon")),
                    phase, data.getDouble("highFlux"), data.getDouble("atDrop"), data.getDouble("peak"),
                    data.getDouble("exposure"));
        }
        if (!tag.contains("temperature")) return;
        if(!Double.isFinite(tag.getDouble("insertion")) || tag.getDouble("insertion")<0 || tag.getDouble("insertion")>1){
            state=ReactorState.cold();insertion=1;interlock=true;return;
        }
        insertion = tag.getDouble("insertion");
        interlock = !tag.contains("interlock") || tag.getBoolean("interlock");
        try {
            state = new ReactorState(tag.getDouble("flux"), tag.getDouble("precursor"), tag.getDouble("k"),
                tag.getDouble("temperature"), tag.getDouble("power"), tag.getDouble("glow"),
                tag.getBoolean("scram"), tag.getBoolean("covered"), tag.getString("status"));
        } catch (IllegalArgumentException invalidState) {
            state=ReactorState.cold();
            insertion=1;
            interlock=true;
        }
    }
}
