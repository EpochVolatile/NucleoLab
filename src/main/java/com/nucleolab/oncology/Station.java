package com.nucleolab.oncology;

import com.nucleolab.machine.AutomationPorts;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.energy.EnergyStorage;
import static com.nucleolab.oncology.Clinic.*;

public class Station extends Block {
    public static final DirectionProperty FACE=BlockStateProperties.FACING;
    private final java.util.Map<Direction,VoxelShape> shapes = new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Map<Direction,VoxelShape> tops = new java.util.concurrent.ConcurrentHashMap<>();

    VoxelShape top(BlockState state) {
        return tops.computeIfAbsent(state.getValue(FACE), face -> {
            var body = state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            if (body.isEmpty() || body.max(Direction.Axis.Y) <= 1) return Shapes.empty();
            return Shapes.join(body.move(0, -1, 0), Shapes.block(), BooleanOp.AND);
        });
    }

    public static java.util.List<int[]> parts(String name) {
        return switch (name) {
            case "consultation_desk", "radiopharmacy_qc", "radon_exhaust", "healer_pennant" -> ClinicGeometry.parts(name);
            default -> com.nucleolab.field.FieldModels.parts(name);
        };
    }

    static VoxelShape body(java.util.List<int[]> pieces, Direction face) {
        VoxelShape result = Shapes.empty();
        for (int[] b : pieces) {
            int x=b[0], y=b[1], z=b[2], X=b[3], Y=b[4], Z=b[5];
            if (face==Direction.UP) {
                y=16-b[5]; Y=16-b[2]; z=b[1]; Z=b[4];
            } else if (face==Direction.DOWN) {
                y=b[2]; Y=b[5]; z=16-b[4]; Z=16-b[1];
            } else {
                for (int turns=Math.floorMod(face.get2DDataValue()-2,4); turns>0; turns--) {
                    int left=16-Z, right=16-z;
                    z=x; Z=X; x=left; X=right;
                }
            }
            result = Shapes.joinUnoptimized(result,box(x,y,z,X,Y,Z),BooleanOp.OR);
        }
        return result.optimize();
    }

    public Station(){
        this(Properties.ofFullCopy(Blocks.COPPER_BLOCK));
    }
    private Station(Properties properties) {
        super(properties.noOcclusion().forceSolidOn());
        registerDefaultState(defaultBlockState().setValue(FACE,Direction.NORTH));
    }
    // Tall passive wells have no block entity to prevent a piston splitting the pair.
    public static Station fixedWell() {
        return new Station(Properties.ofFullCopy(Blocks.COPPER_BLOCK)
                .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACE);}
    @Override protected BlockState rotate(BlockState s,Rotation rotation){return s.setValue(FACE,rotation.rotate(s.getValue(FACE)));}
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){
        var state = defaultBlockState().setValue(FACE,c.getHorizontalDirection().getOpposite());
        var level = c.getLevel();
        var pos = c.getClickedPos();
        if (!top(state).isEmpty()) {
            var above = pos.above();
            if (level.isOutsideBuildHeight(above) || !level.getWorldBorder().isWithinBounds(above)
                    || !level.isEmptyBlock(above)
                    || c.getPlayer()!=null && !level.mayInteract(c.getPlayer(),above)) return null;
        }
        return state;
    }

    @Override protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state,level,pos,old,moving);
        StationTop.attach(level,pos,state);
    }

    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity who, ItemStack stack) {
        // Include both cells in the same NeoForge placement snapshot.
        StationTop.attach(level,pos,state);
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide && !top(state).isEmpty() && !StationTop.needed(next)
                && level.getBlockState(pos.above()).is(com.nucleolab.NucleoLab.STATION_TOP.get()))
            level.removeBlock(pos.above(),false);
        super.onRemove(state,level,pos,next,moving);
    }

    @Override protected BlockState updateShape(BlockState state, Direction side, BlockState neighbor,
            LevelAccessor level, BlockPos pos, BlockPos other) {
        if (side == Direction.UP && neighbor.isAir() && level instanceof ServerLevel && !top(state).isEmpty())
            level.scheduleTick(pos,this,1);
        return super.updateShape(state,side,neighbor,level,pos,other);
    }

    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random) {
        StationTop.attach(level,pos,state);
    }
    public static class Mounted extends Station {
        @Override public BlockState getStateForPlacement(BlockPlaceContext c){
            var s=defaultBlockState().setValue(FACE,c.getClickedFace());
            return s.canSurvive(c.getLevel(),c.getClickedPos()) ? s : null;
        }
        @Override protected boolean canSurvive(BlockState s,LevelReader l,BlockPos p){
            var d=s.getValue(FACE);
            if(s.is(PENNANT.get()) && !d.getAxis().isHorizontal())return false;
            var back=p.relative(d.getOpposite());
            return l.getBlockState(back).isFaceSturdy(l,back,d);
        }
        @Override protected BlockState updateShape(BlockState s,Direction d,BlockState other,LevelAccessor l,BlockPos p,BlockPos q){
            return canSurvive(s,l,p)?s:Blocks.AIR.defaultBlockState();
        }
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return shapes.computeIfAbsent(s.getValue(FACE), face ->
                body(parts(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(this).getPath()),face));
    }
    public static final class Pharmacy extends Station implements Active {
        @Override protected boolean hasAnalogOutputSignal(BlockState state){return true;}
        @Override protected int getAnalogOutputSignal(BlockState state,Level l,BlockPos p){
            return l.getBlockEntity(p) instanceof Unit u && u.line!=null ? u.line.signal():0;
        }
        @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){
            if(!s.is(next.getBlock()) && !l.isClientSide && l.getBlockEntity(p) instanceof Unit u && u.line!=null)
                u.line.drop();
            super.onRemove(s,l,p,next,moving);
        }
    }
    public static final class Desk extends Station implements Active {}
    public static final class Fan extends Mounted implements Active {}
    private interface Active extends EntityBlock {
        @Override default BlockEntity newBlockEntity(BlockPos p,BlockState s){return new Unit(p,s);}
        @Override default <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState s,BlockEntityType<T> type){
            return l.isClientSide || type!=UNIT.get()?null:(world,p,state,be)->((Unit)be).tick((ServerLevel)world);
        }
    }
    static {
        com.nucleolab.climate.InfoPanelNet.registerHandler("clinic_station", Station::onUiAction);
    }

    private static void onUiAction(ServerPlayer p, BlockPos pos, int btn) {
        if (p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) > 100) return;
        var l = p.serverLevel();
        var s = l.getBlockState(pos);
        if (s.is(BENCH.get()) && l.getBlockEntity(pos) instanceof Unit u && u.line != null) {
            if (btn == 1) u.line.collect(p, false);
            else if (btn == 2) u.line.collect(p, true);
            openStationPanel(p, pos, s, u, null);
        } else if (s.is(DESK.get())) {
            if (btn == 1) Screening.consult(p, pos);
            openStationPanel(p, pos, s, l.getBlockEntity(pos) instanceof Unit u ? u : null, btn == 1 ? net.minecraft.network.chat.Component.translatable("schoolui.nucleolab.fb.screened") : null);
        } else if (l.getBlockEntity(pos) instanceof Unit u) {
            openStationPanel(p, pos, s, u, null);
        }
    }

    private static boolean openStationPanel(ServerPlayer p, BlockPos pos, BlockState s, Unit u, net.minecraft.network.chat.Component note) {
        if (!com.nucleolab.climate.SchoolNet.supportsUi(p)) return false;
        var meters = new java.util.ArrayList<com.nucleolab.climate.InfoPanelNet.Meter>();
        var lines = new java.util.ArrayList<net.minecraft.network.chat.Component>();
        var buttons = new java.util.ArrayList<com.nucleolab.climate.InfoPanelNet.ButtonSpec>();
        int accent = com.nucleolab.climate.InfoPanelNet.CYAN;
        net.minecraft.network.chat.Component sub = net.minecraft.network.chat.Component.literal("GMP / CLINIC");
        if (s.is(BENCH.get()) && u != null && u.motor != null) {
            int fe = u.motor.getEnergyStored();
            sub = net.minecraft.network.chat.Component.literal(fe + " FE");
            meters.add(new com.nucleolab.climate.InfoPanelNet.Meter(
                    net.minecraft.network.chat.Component.translatable("schoolui.nucleolab.meter.energy"),
                    net.minecraft.network.chat.Component.literal(fe + " / 12000 FE"),
                    fe / 12000f, fe > 0 ? com.nucleolab.climate.InfoPanelNet.GREEN : com.nucleolab.climate.InfoPanelNet.GOLD));
            lines.add(note != null ? note : msg("chapter2"));
            buttons.add(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(1, net.minecraft.network.chat.Component.translatable("stationui.nucleolab.take_out"), true, false));
            buttons.add(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(2, net.minecraft.network.chat.Component.translatable("stationui.nucleolab.return_in"), true, false));
            buttons.add(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(3, net.minecraft.network.chat.Component.translatable("stationui.nucleolab.refresh"), true, false));
            accent = fe > 0 ? com.nucleolab.climate.InfoPanelNet.GREEN : com.nucleolab.climate.InfoPanelNet.GOLD;
        } else if (s.is(DESK.get())) {
            var v = p.getData(Vitals.LAST);
            sub = msg("stage" + v.stage());
            meters.add(new com.nucleolab.climate.InfoPanelNet.Meter(msg("radon"),
                    net.minecraft.network.chat.Component.literal(Math.round(v.radon()) + " Bq/m³"),
                    (float) Math.clamp(v.radon() / 500.0, 0, 1), v.radon() >= 100 ? com.nucleolab.climate.InfoPanelNet.GOLD : com.nucleolab.climate.InfoPanelNet.GREEN));
            meters.add(new com.nucleolab.climate.InfoPanelNet.Meter(msg("score"),
                    net.minecraft.network.chat.Component.literal(Math.round(v.risk()) + " / 100"),
                    (float) Math.clamp(v.risk() / 100.0, 0, 1), v.risk() >= 50 ? com.nucleolab.climate.InfoPanelNet.ALERT : com.nucleolab.climate.InfoPanelNet.CYAN));
            if (note != null) lines.add(note);
            lines.add(msg("reference"));
            buttons.add(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(1, net.minecraft.network.chat.Component.translatable("schoolui.nucleolab.board.btn_screen"), true, false));
            buttons.add(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(3, net.minecraft.network.chat.Component.translatable("stationui.nucleolab.refresh"), true, false));
            accent = v.risk() >= 50 ? com.nucleolab.climate.InfoPanelNet.GOLD : com.nucleolab.climate.InfoPanelNet.GREEN;
        } else if (u != null) {
            boolean on = u.powered();
            sub = msg(on ? "on" : "off");
            int fe = u.fe.getEnergyStored();
            meters.add(new com.nucleolab.climate.InfoPanelNet.Meter(
                    net.minecraft.network.chat.Component.translatable("schoolui.nucleolab.meter.energy"),
                    net.minecraft.network.chat.Component.literal(fe + " / 1000 FE"),
                    fe / 1000f, on ? com.nucleolab.climate.InfoPanelNet.GREEN : com.nucleolab.climate.InfoPanelNet.GOLD));
            lines.add(msg(on ? "on" : "off"));
            buttons.add(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(3, net.minecraft.network.chat.Component.translatable("stationui.nucleolab.refresh"), true, false));
            accent = on ? com.nucleolab.climate.InfoPanelNet.GREEN : com.nucleolab.climate.InfoPanelNet.GOLD;
        }
        return com.nucleolab.climate.InfoPanelNet.showInteractive(p, pos, "clinic_station",
                s.getBlock().getName(), sub, meters, lines, net.minecraft.network.chat.Component.empty(), accent, buttons);
    }

    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level l,BlockPos pos,
            Player player,InteractionHand hand,BlockHitResult hit){
        if(hand==InteractionHand.MAIN_HAND && player instanceof ServerPlayer p){
            if(s.is(BENCH.get())){
                if(stack.isEmpty() && l.getBlockEntity(pos) instanceof Unit u && u.line!=null){
                    if(openStationPanel(p, pos, s, u, null)) return ItemInteractionResult.CONSUME;
                    u.line.collect(p,p.isShiftKeyDown());
                }else if(l.getBlockEntity(pos) instanceof Unit u && u.line!=null && com.nucleolab.team.Access.write(p,u)){
                    if(stack.is(com.nucleolab.xfel.Xfel.MAP.get())){
                        boolean ok=u.line.feedByHand(p,stack);
                        p.displayClientMessage(com.nucleolab.xfel.Xfel.text(ok?"charts":"refused",u.line.maps()),true);
                    }else Treatment.synthesize(p,stack,u.line);
                }
            }
            else if(s.is(DESK.get())){
                if(openStationPanel(p, pos, s, l.getBlockEntity(pos) instanceof Unit u ? u : null, null)) return ItemInteractionResult.CONSUME;
                Screening.consult(p,pos);
            }else if(l.getBlockEntity(pos) instanceof Unit u){
                if(!openStationPanel(p, pos, s, u, null)) say(p,u.powered()?"on":"off");
            }
        }
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    static void capabilities(RegisterCapabilitiesEvent e){
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK,UNIT.get(),(be,side)->
                AutomationPorts.input(be,be.line!=null?be.motor:be.getBlockState().is(FAN.get())?be.fe:null));
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK,UNIT.get(),(be,side)->be.line==null?null:be.line.items);
    }
    public static final class Unit extends BlockEntity {
        private final EnergyStorage fe=new EnergyStorage(1000,100,10){
            @Override public int receiveEnergy(int amount,boolean simulate){
                int n=super.receiveEnergy(amount,simulate);
                if(n>0 && !simulate)setChanged();
                return n;
            }
        };
        private final com.nucleolab.process.BatchLine line;
        private final Motor motor;
        private int signal;
        private final class Motor extends EnergyStorage {
            Motor(){super(12000,512,0);}
            @Override public int receiveEnergy(int amount,boolean simulate) {
                if(isRemoved())return 0;
                int result=super.receiveEnergy(Math.max(0,amount),simulate);
                if(!simulate && result>0)setChanged();
                return result;
            }
            void consume(int n){energy-=n;setChanged();}
        }
        // Send the drive edge only. The FE balance and prepaid interval stay server-side.
        private boolean blades;
        public boolean spinning(){return blades;}
        @Override public CompoundTag getUpdateTag(HolderLookup.Provider r){
            var tag = new CompoundTag();
            if(getBlockState().is(FAN.get()))tag.putBoolean("Blades",blades);
            return tag;
        }
        @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket(){
            return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
        }
        private boolean invite;
        private long until;
        public Unit(BlockPos pos,BlockState s){
            super(UNIT.get(),pos,s);
            line=s.is(BENCH.get())?new com.nucleolab.process.BatchLine(this,1,true,true):null;
            motor=line!=null?new Motor():null;
        }
        public int charts(){return line==null?0:line.maps();}
        public void invite(){invite=true;setChanged();}
        public boolean powered(){return level.hasNeighborSignal(worldPosition) || until>level.getGameTime();}
        void tick(ServerLevel l){
            if(line!=null){
                line.tick(l,motor.getEnergyStored(),motor::consume,r->true);
                int next=line.signal();
                if(next!=signal){signal=next;l.updateNeighbourForOutputSignal(worldPosition,getBlockState().getBlock());}
            }else if(getBlockState().is(FAN.get())){
                if(!powered() && fe.getEnergyStored()>=10){
                    fe.extractEnergy(10,false);until=l.getGameTime()+20;setChanged();
                }
                boolean next=powered();
                if(blades!=next){
                    blades=next;
                    l.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),Block.UPDATE_CLIENTS);
                }
            }else{
                if(invite && l.getGameTime()%20==0 && Screening.invite(l,worldPosition)){invite=false;setChanged();}
                if(l.getGameTime()%600==0)Screening.rounds(l,worldPosition);
            }
        }
        @Override protected void saveAdditional(CompoundTag t,HolderLookup.Provider registry){
            super.saveAdditional(t,registry);
            if(line!=null){
                line.save(t,registry);
                if(motor.getEnergyStored()>0)t.putInt("motor",motor.getEnergyStored());
            }else {
                t.putBoolean("invite",invite);
                t.putInt("fe",fe.getEnergyStored());
                // Absolute game time preserves a prepaid interval without pausing
                // or renewing it across unloaded chunks and server restarts.
                if(until>0)t.putLong("fanUntil",until);
            }
        }
        @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider registry){
            super.loadAdditional(t,registry);
            if(line!=null){
                line.load(t,registry,false);
                motor.deserializeNBT(registry,net.minecraft.nbt.IntTag.valueOf(Math.clamp(t.getInt("motor"),0,12000)));
                return;
            }
            invite=t.getBoolean("invite");
            blades=t.getBoolean("Blades");
            until=t.getLong("fanUntil");
            fe.deserializeNBT(registry,net.minecraft.nbt.IntTag.valueOf(t.getInt("fe")));
        }
    }
}
