package com.nucleolab.grid;

import com.nucleolab.climate.ClimateUnit;
import com.nucleolab.server.Operations;
import com.nucleolab.team.Access;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
import static com.nucleolab.grid.AnchorPolicy.State;

/** Normal cables prepay one tick. A priority tap settles ten ticks at a time. */
public final class AnchorEntity extends BlockEntity {
    private State state=State.NO_POWER;
    private int buffer,credit;
    private long paidAt=Long.MIN_VALUE;
    private final IEnergyStorage cable=new Intake(false),branch=new Intake(true);
    public AnchorEntity(BlockPos p,BlockState s){super(Grid.ANCHOR_ENTITY.get(),p,s);}
    public State state(){return state;}
    public int reserve(){return credit+buffer;}
    public IEnergyStorage input(Direction side){return cable;}
    IEnergyStorage gridPort(){return branch;}
    private final class Intake implements IEnergyStorage {
        private final boolean grid;
        Intake(boolean large){grid=large;}
        @Override public boolean canReceive(){
            if(isRemoved() || !(level instanceof ServerLevel l)||!Operations.anchors.getAsBoolean())return false;
            var entry=AnchorBook.get(l.getServer()).registration(l,worldPosition);
            return entry!=null && entry.permission==State.ACTIVE;
        }
        @Override public int receiveEnergy(int max,boolean simulate) {
            if(max<=0 || !canReceive())return 0;
            int amount=Math.clamp(max,0,Math.max(0,getMaxEnergyStored()-getEnergyStored()));
            if(!simulate && amount>0){
                if(grid)credit+=amount;else buffer+=amount;
                setChanged();
            }
            return amount;
        }
        @Override public int extractEnergy(int max,boolean simulate){return 0;}
        @Override public boolean canExtract(){return false;}
        @Override public int getEnergyStored(){return grid?credit:buffer;}
        @Override public int getMaxEnergyStored(){
            return Operations.consumption.getAsInt()*(grid?com.nucleolab.physics.climate.Dispatch.PERIOD:1);
        }
    }
    private boolean connected(ServerLevel l) {
        return l.getBlockEntity(worldPosition.above()) instanceof Branch tap
                && !tap.loadBank() && tap.priority(l)<3;
    }
    private boolean pay(ServerLevel l){
        int need=Operations.consumption.getAsInt();
        int fromTap=credit>0 && connected(l)?Math.min(credit,need):0;
        if(fromTap+buffer<need){
            for(var d:Direction.values()){
                var near=worldPosition.relative(d);
                if(!l.isLoaded(near) || !Access.mayConnect(this,near))continue;
                var supply=ClimateUnit.turbine(l.getBlockEntity(near));
                if(supply==null)continue;
                int ask=need-buffer-fromTap;
                if(supply.extractEnergy(ask,true)<ask)continue;
                buffer+=Math.clamp(supply.extractEnergy(ask,false),0,ask);
                setChanged();
                if(fromTap+buffer>=need)break;
            }
        }
        if(fromTap+buffer<need)return false;
        credit-=fromTap;buffer-=need-fromTap;setChanged();
        return true;
    }
    /** A retrieved chunk is readable but does not yet run scheduled ticks. If
     * the last grid instalment ended exactly at logout, use one normal, metered
     * dispatch. No provisional ticket, no search through unloaded neighbours. */
    void resume(ServerLevel l) {
        if(reserve()<Operations.consumption.getAsInt() && connected(l)) {
            var hub=GridTopology.feeder(l,worldPosition.above(2));
            if(hub!=null)hub.wake(l);
        }
        tick(l);
    }

    void tick(ServerLevel l) {
        if(isRemoved() || paidAt==l.getGameTime())return;
        var registration=AnchorBook.get(l.getServer()).registration(l,worldPosition);
        if(registration==null || !registration.owner.equals(Access.holder(this))){
            signal(l,State.CLEARED);return;
        }
        var next=Operations.anchors.getAsBoolean()?registration.permission:State.DISABLED;
        if(next==State.ACTIVE) {
            paidAt=l.getGameTime();
            if(!pay(l))next=State.NO_POWER;
        }
        registration.lease(l,next==State.ACTIVE?Operations.radius.getAsInt():-1);
        signal(l,next);
    }
    void signal(ServerLevel l,State next) {
        state=next;
        boolean active=next==State.ACTIVE;
        if(getBlockState().getValue(LIT)!=active)
            l.setBlock(worldPosition,getBlockState().setValue(LIT,active),Block.UPDATE_ALL);
    }
    static {
        com.nucleolab.climate.InfoPanelNet.registerHandler("chunk_anchor", (p, pos, btn) -> {
            if (p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= 100
                    && p.serverLevel().getBlockEntity(pos) instanceof AnchorEntity a) {
                if (btn == 1 && p.mayBuild()) {
                    var book = AnchorBook.get(p.server);
                    if (book.registration(p.serverLevel(), pos) == null && p.getUUID().equals(Access.holder(a))
                            && book.arm(p.serverLevel(), pos, p)) {
                        a.signal(p.serverLevel(), State.NO_POWER);
                    }
                }
                a.openPanel(p);
            }
        });
    }

    private boolean openPanel(ServerPlayer p) {
        if (!com.nucleolab.climate.SchoolNet.supportsUi(p)) return false;
        var book = AnchorBook.get(p.server);
        int need = Math.max(1, Operations.consumption.getAsInt());
        int cap = need * com.nucleolab.physics.climate.Dispatch.PERIOD;
        int res = reserve();
        boolean canArm = book.registration(p.serverLevel(), worldPosition) == null && p.mayBuild()
                && p.getUUID().equals(Access.holder(this));
        var meters = java.util.List.of(new com.nucleolab.climate.InfoPanelNet.Meter(
                net.minecraft.network.chat.Component.translatable("schoolui.nucleolab.meter.energy"),
                net.minecraft.network.chat.Component.literal(res + " / " + cap + " FE"),
                Math.clamp(res / (float) cap, 0f, 1f),
                state == State.ACTIVE ? com.nucleolab.climate.InfoPanelNet.GREEN : com.nucleolab.climate.InfoPanelNet.GOLD));
        var lines = java.util.List.<net.minecraft.network.chat.Component>of(
                AnchorBook.msg("inspect", AnchorBook.status(state), need, book.tickets(p.serverLevel(), worldPosition)),
                AnchorBook.msg("tip"));
        var btns = new java.util.ArrayList<com.nucleolab.climate.InfoPanelNet.ButtonSpec>();
        if (canArm) btns.add(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(1,
                net.minecraft.network.chat.Component.translatable("stationui.nucleolab.arm_anchor"), true, false));
        btns.add(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(2,
                net.minecraft.network.chat.Component.translatable("stationui.nucleolab.refresh"), true, false));
        int accent = state == State.ACTIVE ? com.nucleolab.climate.InfoPanelNet.GREEN
                : state == State.NO_POWER ? com.nucleolab.climate.InfoPanelNet.GOLD : com.nucleolab.climate.InfoPanelNet.ALERT;
        return com.nucleolab.climate.InfoPanelNet.showInteractive(p, worldPosition, "chunk_anchor",
                getBlockState().getBlock().getName(), AnchorBook.status(state), meters, lines,
                net.minecraft.network.chat.Component.empty(), accent, btns);
    }

    void inspect(ServerPlayer p) {
        if (openPanel(p)) return;
        var book=AnchorBook.get(p.server);
        if(p.isShiftKeyDown() && book.registration(p.serverLevel(),worldPosition)==null && p.mayBuild()){
            if(!p.getUUID().equals(Access.holder(this))){p.displayClientMessage(Access.text("access.owner"),true);return;}
            if(!book.arm(p.serverLevel(),worldPosition,p))return;
            signal(p.serverLevel(),State.NO_POWER);
        }
        p.displayClientMessage(AnchorBook.msg("inspect",AnchorBook.status(state),Operations.consumption.getAsInt(),
                book.tickets(p.serverLevel(),worldPosition)),true);
    }
    @Override protected void saveAdditional(CompoundTag t,HolderLookup.Provider lookup){
        super.saveAdditional(t,lookup);t.putInt("feed",buffer);t.putInt("grid",credit);
    }
    @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider lookup){
        super.loadAdditional(t,lookup);buffer=Math.clamp(t.getInt("feed"),0,4096);
        credit=Math.clamp(t.getInt("grid"),0,4096*com.nucleolab.physics.climate.Dispatch.PERIOD);
    }
}
