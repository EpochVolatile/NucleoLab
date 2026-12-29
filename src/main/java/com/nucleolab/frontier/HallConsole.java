package com.nucleolab.frontier;

import com.nucleolab.machine.LabMachine;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Single-shot experiments on continuously monitored hardware. Starting the
 * equipment never replays a recipe, issues a certificate or awards progress. */
public abstract class HallConsole extends LabMachine {
    public static final int READINGS = 15, SELECT = 118, STOP = 116, RESTART = 117;
    public static final int DESK = 0, READY = 1, LIVE = 2, MISSING = 3, WAITING = 4,
            STOPPED = 5, INCOMPLETE = 6;
    private final MonumentalKind kind;
    private final int action;
    private boolean executing;
    private Direction facing;
    private Block plinth;
    private boolean variant, latched, powered;
    // Missing tag means the original bench. Keep the selection even when
    // its floor is removed for repairs and the chunk is saved mid-repair.
    private boolean separateBench;
    final boolean firstClassroom(){return !separateBench;}
    private int state;
    private HallAssembly drawing;
    private HallAssembly.Fault fault;
    protected boolean monumentalScale;
    private FacilityPanel panel;
    private ExperimentStation station;
    private Direction sceneAxis;
    private long sceneEnd;
    private int sceneSignal;
    private boolean replay;
    private int sceneField;
    public final boolean replaying(){return replay;}
    public final int sceneField(){return sceneField;}
    protected final Direction physicalAxis(){return plinth==null?null:facing;}
    public final Direction sceneAxis(){return sceneAxis;}
    public final long sceneEnd(){return sceneEnd;}
    public final int sceneSignal(){return sceneSignal;}
    protected final boolean measuredHall() { return station!=null; }
    final int setting(int index) { return reading(index); }
    protected final boolean mounted() { return station==null || station.accepted(); }
    protected final boolean impaired() { return fault!=null; }
    private CompoundTag settings;
    private BlockPos remote;

    public final int facility() { return station!=null?station.type:panel==null?0:panel.type; }
    protected final void planChanged() {
        if(panel!=null) {
            panel.reset();
            if(!halted())status(READY);
        }
    }
    protected final void recordBatch(com.nucleolab.accelerator.ClinicalBatch lot) {
        if(panel!=null)panel.record(lot);
    }
    protected final boolean bindPlant(BlockPos p) {
        if(remote!=null && level.isLoaded(remote) && level.getBlockEntity(remote) instanceof HallConsole target
                && target.remote==null && target.kind==kind)return target.bindPlant(p);
        return panel!=null && panel.bind(p);
    }

    final boolean clinicalFloor() { return ClinicalRooms.current(plinth) && ClinicalRooms.revised(kind); }
    private static boolean cameraBase(Block block) {
        return block==Blocks.PINK_GLAZED_TERRACOTTA || block==Blocks.PURPLE_GLAZED_TERRACOTTA;
    }
    private void attach(ServerLevel server) {
        boolean vault=(ArchiveHalls.revised(kind) || IndustrialHalls.revised(kind) || BeamlineHalls.revised(kind) || kind==MonumentalKind.MEDICAL_CYCLOTRON_1TO1 || kind==MonumentalKind.DIVERTOR_TESTBED_1TO1
                || kind==MonumentalKind.LEGEND_GE76_1TO1) && plinth==Blocks.WHITE_GLAZED_TERRACOTTA;
        if(plinth==Blocks.ORANGE_GLAZED_TERRACOTTA && SurveyHalls.revised(kind))vault=true;
        if(panel!=null || station!=null || (!vault && !clinicalFloor() && plinth!=Blocks.MAGENTA_GLAZED_TERRACOTTA && plinth!=Blocks.PINK_GLAZED_TERRACOTTA))return;
        int id=switch(kind) {
            case PET_CT_SUITE_1TO1 -> cameraBase(plinth)?FacilityPanel.CAMERA:FacilityPanel.PET;
            case MRI_3T_SUITE_1TO1 -> FacilityPanel.MRI;
            case PROTON_GANTRY_1TO1 -> FacilityPanel.GANTRY;
            case MEDICAL_CYCLOTRON_1TO1 -> FacilityPanel.VAULT;
            case LINAC_RING_1TO1 -> this instanceof com.nucleolab.accelerator.TandemLinacBlockEntity
                    ? FacilityPanel.INJECT:FacilityPanel.RING;
            case CSNS_SPALLATION_1TO1 -> FacilityPanel.TOF;
            case SSRF_UNDULATOR_1TO1 -> FacilityPanel.LIGHT;
            case CONTAINMENT_DOME_1TO1 -> FacilityPanel.DOME;
            case FUEL_CASCADE_1TO1 -> FacilityPanel.CASK;
            default -> 0;
        };
        if(id!=0)panel=new FacilityPanel(this,server,facing,id,settings);
        else if(ExperimentStation.type(kind)!=0)station=new ExperimentStation(this,server,facing,kind,settings);
    }

    public final void linkDesk(BlockPos target) {
        if(facing==null && !target.equals(worldPosition)) {
            remote=target.immutable();
            setChanged();
        }
    }
    @Override protected boolean accessible(int slot) { return remote==null; }

    public final HallConsole remoteMachine(Player p) {
        if(remote==null || level==null || !level.isLoaded(remote) || !level.mayInteract(p,remote)
                || !level.mayInteract(p,worldPosition) || !(level.getBlockEntity(remote) instanceof HallConsole target)
                || target.remote!=null || target.isRemoved() || target.getBlockState().getBlock()!=getBlockState().getBlock()
                || target.facing==null || target.plinth==null)return null;
        return target;
    }


    protected HallConsole(BlockEntityType<?> type, BlockPos pos, BlockState block,
                          MachineMenu.Layout layout, MonumentalKind kind, int action) {
        super(type,pos,block,layout);
        this.kind = kind;
        this.action = action;
    }

    public final BlockPos linkedFacility() { return remote; }
    public final void interlocks(java.util.function.Consumer<BlockPos> output) {
        if(facing!=null)assembly().interlocks(output);
    }

    public final boolean monumentalScale() { return monumentalScale; }
    public final boolean halted() { return state == MISSING || state == WAITING || state == STOPPED; }
    public final boolean standby() {
        return remote==null ? state==WAITING : level!=null && (!level.isLoaded(remote)
                || level.getBlockEntity(remote) instanceof HallConsole h && h.remote==null && h.state==WAITING);
    }
    public final boolean running() { return state == LIVE; }

    // At load time the interlocks have yet to confirm LIVE. A persisted
    // one-shot result is still on display, distinct from a newly inserted sample.
    final boolean displayingResult() { return powered && !latched; }
    public final int hallReading(int index) {
        var part = fault == null ? null : fault.member();
        return switch (index) {
            case 0 -> state;
            case 1 -> part == null ? 0 : part.pos().getX();
            case 2 -> part == null ? 0 : part.pos().getY();
            case 3 -> part == null ? 0 : part.pos().getZ();
            case 4 -> part == null ? 0 : BuiltInRegistries.BLOCK.getId(part.block());
            case 5 -> drawing == null ? 0 : drawing.size;
            case 6 -> facing == null ? -1 : facing.get2DDataValue();
            default -> station!=null?station.value(index):panel==null?0:panel.value(index);
        };
    }

    final boolean classroomVariant() { return variant && plinth==null && ClassroomLayout.revised(kind); }

    public final void commission(Direction direction, boolean physical) {
        if (facing != null || !(level instanceof ServerLevel server)) return;
        if (remote!=null) return;
        boolean camera=getBlockState().is(com.nucleolab.medicine.MedicineContent.SPECT.get());
        if (kind==MonumentalKind.PET_CT_SUITE_1TO1 && camera!=(physical &&
                cameraBase(server.getBlockState(worldPosition.below()).getBlock())))return;
        if(!physical && ClassroomLayout.revised(kind)){
            var base=server.getBlockState(worldPosition.below());
            separateBench=ClassroomLayout.separate(kind)&&base.is(Blocks.YELLOW_GLAZED_TERRACOTTA);
            if(separateBench||base.is(Blocks.LIME_GLAZED_TERRACOTTA))variant=true;
        }
        facing = direction;
        plinth = physical ? server.getBlockState(worldPosition.below()).getBlock() : null;
        inspect(server);
        setChanged();
    }

    /** A dedicated beam station has its own drawing and must not adopt a nearby SSRF floor. */
    protected boolean localInstallation(){ return false; }
    protected void checkInstallation(ServerLevel server) {}

    private void connect(ServerLevel server, boolean tryCompact) {
        if (facing != null || localInstallation()) return;
        var direction = MonumentalScanner.physicalFacing(server,worldPosition);
        if (direction != null) {
            commission(direction,true);
        } else if (tryCompact) {
            var match = MonumentalScanner.locate(server,worldPosition,kind);
            if (match.summary().fullOneToOneScale()) {
                variant = match.variant();
                commission(match.forward(),false);
            }
        }
    }

    @Override public MachineMenu createMenu(int id, Inventory inv, Player player) {
        if (level instanceof ServerLevel server) {
            if(remote!=null) {
                var target=remoteMachine(player);
                if(target==null) {
                    player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                            "facility.nucleolab.offline",remote.getX(),remote.getY(),remote.getZ()),true);
                    return null;
                }
                target.inspect(server);
                return through(id,inv,target);
            }
            connect(server,true);
            if (facing != null) inspect(server);
        }
        return super.createMenu(id,inv,player);
    }

    @Override protected final void tick(ServerLevel server) {
        if (remote!=null || (server.getGameTime() + worldPosition.asLong()) % 5 != 0) return;
        if (facing == null) {
            if(localInstallation())checkInstallation(server);
            else connect(server,false);
            return;
        }
        inspect(server);
    }

    private HallAssembly assembly() {
        if (drawing == null) drawing = new HallAssembly(kind,worldPosition,getBlockState().getBlock(),facing,plinth,variant,firstClassroom());
        return drawing;
    }

    protected final boolean verifyLive() {
        if(facing==null || !(level instanceof ServerLevel server) || isRemoved())return false;
        inspect(server);
        return running();
    }

    private void inspect(ServerLevel server) {
        fault = assembly().inspect(server);
        if (fault!=null && fault.unloaded()) { status(WAITING); return; }
        attach(server);
        if(station!=null)fault=station.inspect(fault);
        if(fault==null && panel!=null)fault=panel.inspect();
        if (fault != null) {
            if (!fault.unloaded()) {
                if(panel!=null && facility()==FacilityPanel.GANTRY)panel.reset();
                latched = true;
            }
            status(fault.unloaded() ? WAITING : MISSING);
        } else if (latched) status(STOPPED);
        else if ((panel!=null && !panel.permitted() || station!=null && !station.accepted()) && (running()||powered)) status(INCOMPLETE);
        else if (state != INCOMPLETE) status(powered ? LIVE : READY);
    }

    // Breaking the controller removes its ticker. Clear the field light while
    // the old panel and its drawing are still available during onRemove.
    final void disconnect() {
        if (facing != null && level instanceof ServerLevel server) assembly().indicate(server,false);
        if(panel!=null)panel.signal(false);
        if(station!=null)station.signal(false);
    }

    private void status(int next) {
        if (drawing != null && level instanceof ServerLevel server) drawing.indicate(server,next == LIVE);
        if(panel!=null)panel.signal(next==LIVE);
        if(station!=null)station.signal(next==LIVE);
        if (state == next && monumentalScale == (next == LIVE)) return;
        state = next;
        monumentalScale = next == LIVE;
        // Keep the last command and completed batch across chunk boundaries.
        // Restoration rechecks interlocks without re-running experiment().
        if (next != WAITING) {
            powered = monumentalScale;
            if (!powered) clearOperation();
        }
        setChanged();
        if (level instanceof ServerLevel server)
            server.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),Block.UPDATE_CLIENTS);
    }

    /** No inventory, discovery or result paths before the synchronous inspection. */
    protected final boolean operate(ServerPlayer player) {
        if (!(level instanceof ServerLevel server) || isRemoved()) return false;
        if(remote!=null)return false;
        connect(server,true);
        if (facing != null) {
            inspect(server);
            if (latched || fault != null) return false;
            if(station!=null && !station.startAllowed()) { status(INCOMPLETE);return false; }
            if(panel!=null && !panel.permitted()) { status(INCOMPLETE); return false; }
            if(facility()==FacilityPanel.PET && panel.value(8)==0 && (player==null || !panel.change(player))) {
                status(INCOMPLETE);
                return false;
            }
            // Another viewer may already have completed this batch. Do not
            // re-evaluate spent inputs or revoke the live signal for its product.
            if (running() && kind == MonumentalKind.FUEL_CASCADE_1TO1 && !stack(2).isEmpty()) return false;
        }
        monumentalScale = facing != null;
        boolean ok;
        executing = true;
        try {
            ok = experiment(player);
            if(ok && panel!=null)panel.completed();
            if(ok && station!=null)station.completed();
        } finally {
            executing = false;
        }
        if (facing != null) {
            if (ok && shutdownExercise()) {
                latched = true;
                status(STOPPED);
            } else status(ok ? LIVE : INCOMPLETE);
        }
        return ok;
    }

    @Override protected final boolean press(ServerPlayer player, int button) {
        if(button==SELECT && station!=null && level instanceof ServerLevel server) {
            inspect(server);
            if(halted()||!station.select(player))return false;
            status(READY);inspect(server);setChanged();
            return true;
        }
        if(button==SELECT && panel!=null && level instanceof ServerLevel server) {
            inspect(server);
            if(halted()||!panel.change(player))return false;
            status(READY);
            inspect(server);
            return true;
        }
        if (button == action) {
            if(station!=null && player.containerMenu instanceof MachineMenu menu && station.selectsOtherMethod(menu.pos())) {
                inspect((ServerLevel)level);
                if(halted()||!adjust(player,0))return false;
            }
            operate(player);
            // An incomplete experiment is a handled action. A suspended
            // structure never accepted the start command.
            return !standby();
        }
        if (button != RESTART && button != STOP) {
            if (facing!=null && level instanceof ServerLevel server) inspect(server);
            if (halted() || !adjust(player,button)) return false;
            if (panel!=null)panel.reset();
            if (running() || panel!=null || station!=null) status(READY);
            if(station!=null)inspect((ServerLevel)level);
            return true;
        }
        if (facing == null || !(level instanceof ServerLevel server)) return false;
        inspect(server);
        if (button == STOP) {
            latched = true;
            if (fault == null) status(STOPPED);
        } else {
            if (fault != null || !latched) return false;
            latched = false;
            status(READY);
        }
        setChanged();
        return true;
    }

    @Override protected void slotChanged(int slot) {
        if (!executing && !layoutOutput(slot)) {
            if(panel!=null)panel.reset();
            if(running()||panel!=null||station!=null)status(READY);
            if(station!=null)station.changed();
        }
    }

    private boolean layoutOutput(int slot) {
        return switch (kind) {
            case MEDICAL_CYCLOTRON_1TO1 -> slot==1;
            case FUEL_CASCADE_1TO1 -> slot == 2;
            case METROLOGY_HALL_1TO1 -> slot == 3;
            default -> false;
        };
    }

    protected abstract boolean adjust(ServerPlayer player, int button);
    protected abstract boolean experiment(ServerPlayer player);
    protected void clearOperation() {}
    /** Completing an emergency exercise is a successful experiment with no live output. */
    protected boolean shutdownExercise() { return false; }

    protected final void savePanel(CompoundTag tag) {
        tag.putBoolean("Mon",monumentalScale);
        saveHallState(tag);
    }

    /** Some older consoles already use Mon for a different instrument setting. */
    protected final void saveHallState(CompoundTag tag) {
        tag.putInt("HallState",state);
        if(station!=null&&station.moving()){
            tag.putString("SceneAxis",facing.getName());
            tag.putLong("SceneEnd",station.sceneEnd());
            tag.putInt("SceneSignal",station.sceneSignal());
            if(station.replaying()){
                tag.putBoolean("Replay",true);
                tag.putInt("SceneField",station.eventField());
            }
        }
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag,registries);
        if(remote!=null)tag.putLong("HallTarget",remote.asLong());
        if(station!=null)tag.put("Facility",station.save());
        else if(panel!=null)tag.put("Facility",panel.save());
        else if(settings!=null)tag.put("Facility",settings);
        if (facing == null) return;
        tag.putString("HallFacing",facing.getName());
        tag.putBoolean("HallVariant",variant);
        if(separateBench)tag.putBoolean("SeparateBench",true);
        tag.putBoolean("HallStop",latched);
        tag.putBoolean("HallPowered",powered);
        if (plinth != null) tag.putString("HallBase", BuiltInRegistries.BLOCK.getKey(plinth).getPath());
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag,registries);
        if (tag.contains("HallState")) {
            state = tag.getInt("HallState");
            sceneAxis=Direction.byName(tag.getString("SceneAxis"));
            sceneEnd=tag.getLong("SceneEnd");
            sceneSignal=tag.getInt("SceneSignal");
            replay=tag.getBoolean("Replay");
            sceneField=tag.getInt("SceneField");
            return;
        }
        remote=tag.contains("HallTarget")?BlockPos.of(tag.getLong("HallTarget")):null;
        settings=tag.contains("Facility")?tag.getCompound("Facility"):null;
        panel=null;station=null;
        if (!tag.contains("HallFacing")) return;
        facing = Direction.byName(tag.getString("HallFacing"));
        if (facing == null || !facing.getAxis().isHorizontal()) facing = Direction.NORTH;
        plinth = switch (tag.getString("HallBase")) {
            case "magenta_glazed_terracotta" -> Blocks.MAGENTA_GLAZED_TERRACOTTA;
            case "orange_glazed_terracotta" -> Blocks.ORANGE_GLAZED_TERRACOTTA;
            case "white_glazed_terracotta" -> Blocks.WHITE_GLAZED_TERRACOTTA;
            case "purple_glazed_terracotta" -> Blocks.PURPLE_GLAZED_TERRACOTTA;
            case "pink_glazed_terracotta" -> Blocks.PINK_GLAZED_TERRACOTTA;
            case "cyan_glazed_terracotta" -> Blocks.CYAN_GLAZED_TERRACOTTA;
            case "blue_glazed_terracotta" -> Blocks.BLUE_GLAZED_TERRACOTTA;
            case "" -> null;
            default -> Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA;
        };
        variant = tag.getBoolean("HallVariant");
        separateBench=tag.getBoolean("SeparateBench");
        latched = tag.getBoolean("HallStop");
        powered = tag.getBoolean("HallPowered");
        state = DESK;
        drawing = null;
        fault = null;
    }
}
