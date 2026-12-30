package com.nucleolab.hv;
import com.nucleolab.team.*;

import com.nucleolab.command.PlannedPlacement;
import com.nucleolab.grid.Grid;
import com.nucleolab.hv.LineShape.Kind;
import com.nucleolab.physics.hvgrid.*;
import com.nucleolab.team.Access;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.energy.IEnergyStorage;
import static com.nucleolab.hv.HighVoltage.msg;
import static com.nucleolab.physics.hvgrid.Transmission.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

/** The only two electrical inventories are the terminals. Neither towers nor the ledger bank FE. */
public final class LineEntity extends BlockEntity {
    private final Kind kind;
    private final Socket external=new Socket(false), certified=new Socket(true);
    private boolean commissioned,low,mixed;
    private int energy,round;
    private long heat,lastVoltage=-1,lastSample=-1,lastFlow=-1,lastHeat=-1,lastStep=-1,lastWarning=-1;
    private int delivered,route;
    private String status="open";
    private Reading meter=Transmission.read(0,0,true);
    private int lastSignal=-1, gauge=-1;
    private List<Span> visible=List.of();

    public LineEntity(BlockPos p,BlockState s){
        super(HighVoltage.UNIT.get(),p,s);
        kind=((LineBlock)s.getBlock()).kind;
    }
    public Kind kind(){return kind;}
    public Direction front(){return getBlockState().getValue(LineBlock.FACE);}
    public int energy(){return energy;}
    public long joules(){return heat;}
    public int gauge(){return Math.max(0,gauge);}
    public List<Span> visible(){return visible;}
    public boolean standby(){return status.equals("sleep");}
    public String status(){return status;}
    public int delivered(){return delivered;}
    public Reading meter(){return meter;}
    public boolean clean(){return !mixed;}
    public boolean low(){return low;}
    public int signal(){
        return switch(kind){
            case STORE->(int)Math.ceil(15*SensibleHeat.fraction(heat));
            case PYLON->live()?15:0;
            default->Math.ceilDiv(15*energy,BATCH);
        };
    }
    private boolean recent(long when){
        return when>=0 && level!=null && level.getGameTime()-when>=0 && level.getGameTime()-when<=PERIOD;
    }
    private boolean live(){return recent(lastFlow)||kind==Kind.PYLON&&recent(lastVoltage);}
    public void commission(){commissioned=true;setChanged();}
    @Override public void onLoad(){
        super.onLoad();
        if(level instanceof ServerLevel world)world.scheduleTick(worldPosition,getBlockState().getBlock(),1);
    }
    private String check(ServerLevel l){
        if(isRemoved()||!l.isLoaded(worldPosition)||l.getBlockEntity(worldPosition)!=this)return "open";
        for(var c:LineShape.cells(kind)){
            if(c.offset.equals(BlockPos.ZERO))continue;
            var p=worldPosition.offset(c.delta(front()));
            if(!l.isLoaded(p))return "sleep";
            if(l.getBlockState(p)!=LineShape.state(c,front()))return "open";
        }
        return "ok";
    }
    public boolean intact(ServerLevel world){return check(world).equals("ok");}
    private boolean assembled(){
        return commissioned&&level instanceof ServerLevel world&&!PlannedPlacement.reserved(world,worldPosition)&&intact(world);
    }
    public IEnergyStorage port(Direction unused){
        return kind==Kind.BOOST||kind==Kind.DROP?external:null;
    }
    /** Called only from the existing authenticated climate link, after its actor check. */
    public IEnergyStorage cleanOutput(){return kind==Kind.DROP&&!mixed?certified:null;}
    /** Ordinary FE has no provenance. Only the producing turbine or fusion bus can attest its own push. */
    public long utilityUntil=-1;
    // A live receipt expires during an outage. Provenance of the remaining
    // balance does not. Count only the uninterrupted tail of main-grid FE.
    // Spending consumes the older, unverified part first.
    private int utilityReserve;
    public int generation(BlockEntity source,int offer){
        if(source.getLevel()!=level||source.isRemoved()||kind!=Kind.BOOST
                ||com.nucleolab.climate.ClimateUnit.turbine(source)==null||source instanceof LineEntity
                ||!Access.mayConnect(source,worldPosition)||!Access.maySupply(source,worldPosition)||!assembled())return 0;
        int accepted=credit(offer,true);
        if(accepted>0){
            utilityReserve=!mixed&&Utility.live(source)?utilityReserve+accepted:0;
            utilityUntil=utilityReserve==energy?level.getGameTime()+60:-1;
        }
        return accepted;
    }
    private int credit(int offer,boolean clean){
        int n=Math.clamp(offer,0,BATCH-energy);
        if(n>0){
            if(!clean){utilityUntil=-1;utilityReserve=0;}
            mixed=!clean||energy>0&&mixed;
            energy+=n;setChanged();
        }
        return n;
    }
    private void debit(int n){
        energy-=n;
        utilityReserve=Math.min(utilityReserve,energy);
        if(energy==0)mixed=false;
        setChanged();
    }
    private final class Socket implements IEnergyStorage {
        private final boolean reliable;
        Socket(boolean reliable){this.reliable=reliable;}
        @Override public boolean canReceive(){return !reliable&&kind==Kind.BOOST&&Access.exposed(LineEntity.this)&&assembled();}
        @Override public boolean canExtract(){
            return kind==Kind.DROP&&(reliable?!mixed:Access.exposed(LineEntity.this))&&assembled();
        }
        @Override public int getEnergyStored(){return (canReceive()||canExtract())?energy:0;}
        @Override public int getMaxEnergyStored(){return BATCH;}
        @Override public int receiveEnergy(int max,boolean simulate){
            if(max<=0||!canReceive())return 0;
            return simulate?Math.min(max,BATCH-energy):credit(max,false);
        }
        @Override public int extractEnergy(int max,boolean simulate){
            if(max<=0||!canExtract())return 0;
            int n=Math.min(energy,max);
            if(!simulate&&n>0)debit(n);
            return n;
        }
    }

    private boolean matches(LineEntity other){
        return Access.mayConnect(this,other.worldPosition)&&Access.mayConnect(other,worldPosition);
    }
    private static boolean isolated(ServerLevel l,BlockPos p){
        for(var face:Direction.values()){
            var q=p.relative(face);
            if(l.isLoaded(q)&&l.getBlockState(q).getSignal(l,q,face)>0)return true;
        }
        return false;
    }
    /** A straight, short bus from either side of the receiving terminal is the heat connection. */
    private LineEntity store(ServerLevel l){
        for(var d:List.of(front().getClockWise(),front().getCounterClockWise())){
            for(int i=1;i<=8;i++){
                var next=worldPosition.relative(d,i);
                if(!l.isLoaded(next)||!Access.mayConnect(this,next))break;
                if(l.getBlockState(next).is(Grid.BUS.get()))continue;
                if(l.getBlockEntity(next) instanceof LineEntity salt && salt.kind==Kind.STORE
                        &&salt.assembled()&&matches(salt)&&!isolated(l,next))return salt;
                break;
            }
        }
        return null;
    }
    private void pulse(long time,String condition,int fe,Reading sample,int length){
        lastSample=time;status=condition;route=length;meter=sample;delivered=fe;
        if(fe>0)lastFlow=time;
        else if(kind!=Kind.DROP||lastFlow<time-PERIOD+1)lastFlow=-1;
        display();
    }
    private void salt(long now,int n,boolean charging,boolean clean){
        if(n<=0)return;
        if(charging)mixed=!clean||heat>0&&mixed;
        heat=charging?SensibleHeat.charge(heat,n):SensibleHeat.release(heat,n);
        if(heat==0)mixed=false;
        lastHeat=now;setChanged();
        pulse(now,charging?"charging":"peak",n,meter,0);
    }
    private boolean free(long time){return lastHeat<0||lastHeat/PERIOD!=time/PERIOD;}
    private void backup(ServerLevel world,long now){
        if(energy>=BATCH||isolated(world,worldPosition))return;
        var reserve=store(world);
        if(reserve==null||!reserve.free(now))return;
        int n=Math.min(SensibleHeat.reserve(reserve.heat),BATCH-energy);
        if(n==0)return;
        utilityUntil=-1;credit(n,!reserve.mixed);reserve.salt(now,n,false,false);
        pulse(now,"peak",n,live()?meter:Transmission.read(0,0,true),route);
    }
    /** Discover and authorize the entire loaded path before touching a single joule. */
    private String send(ServerLevel world,long now){
        var ledger=LineLedger.get(world);
        var first=worldPosition.relative(front().getOpposite());
        if(!world.isLoaded(first))return "sleep";
        if(!world.getBlockState(first).is(HighVoltage.PYLON.get()))return "open";
        var nodes=new ArrayList<LineEntity>();
        var sinks=new ArrayList<LineEntity>();
        double length=0;
        for(var p:ledger.circuit(first)){
            if(!world.isLoaded(p))return "sleep";
            if(!(world.getBlockEntity(p) instanceof LineEntity tower)||tower.kind!=Kind.PYLON)return "open";
            if(!matches(tower))return "denied";
            if(!tower.assembled())return "sleep";
            nodes.add(tower);
            for(var arc:ledger.links(p))if(arc.a.equals(p)){
                String test=arc.inspect(world);
                if(!test.equals("ok"))return test;
                length+=arc.length;
            }
            for(var d:Direction.Plane.HORIZONTAL){
                var q=p.relative(d);
                if(!world.isLoaded(q))return "sleep";
                if(!(world.getBlockEntity(q) instanceof LineEntity unit)||unit.front()!=d||unit==this)continue;
                if(unit.kind==Kind.BOOST)return "duplicate";
                if(unit.kind!=Kind.DROP||p.equals(first))continue;
                if(!matches(unit))return "denied";
                if(!unit.assembled())return "sleep";
                if(!isolated(world,q))sinks.add(unit);
            }
        }
        if(nodes.size()<2||sinks.isEmpty())return "open";
        var reserves=new LinkedHashSet<LineEntity>();
        for(var tap:sinks){
            var tank=tap.store(world);
            if(tank!=null && tank.free(now)&&matches(tank))reserves.add(tank);
        }
        int[] loads=sinks.stream().mapToInt(x->BATCH-x.energy).toArray();
        int[] excess=reserves.stream().mapToInt(x->SensibleHeat.room(x.heat)).toArray();
        int demand=Arrays.stream(loads).sum()+Arrays.stream(excess).sum();
        var transfer=Transmission.dispatch(energy,demand,length,!low);
        int paid=transfer.delivered();
        int[] shares=Transmission.divide(paid,loads,round);
        int[] surplus=Transmission.divide(paid-Arrays.stream(shares).sum(),excess,round);
        int metres=(int)Math.round(length);
        boolean clean=!mixed;
        if(paid>0){debit(transfer.spent());round=(round+1)%360360;}
        String state=paid>0?"active":demand>0?"starved":"fullLoad";
        int i=0;
        for(var tap:sinks){
            int amount=shares[i++];
            tap.credit(amount,clean);
            if(amount>0)tap.utilityUntil=clean&&!low&&utilityUntil>=now?now+60:-1;
            tap.pulse(now,state,amount,transfer.meter(),metres);
        }
        i=0;
        for(var tank:reserves)tank.salt(now,surplus[i++],true,clean);
        for(var node:nodes){
            // Voltage may still be present with a full receiving buffer and zero metered current.
            node.lastVoltage=energy>0||paid>0?now:-1;
            node.pulse(now,state,paid,transfer.meter(),metres);
        }
        pulse(now,state,paid,transfer.meter(),metres);
        return "ok";
    }
    public void service(ServerLevel l){
        long now=l.getGameTime();
        // Fixed phases: grid first, then peak reserve, standby loss, then supports.
        int phase=switch(kind){case BOOST->0;case DROP->1;case STORE->2;case PYLON->3;};
        int until=Math.floorMod(phase-now,PERIOD);
        l.scheduleTick(worldPosition,getBlockState().getBlock(),until==0?PERIOD:until);
        if(until!=0||lastStep==now)return;
        lastStep=now;
        if(PlannedPlacement.reserved(l,worldPosition))return;
        String health=check(l);
        if(!health.equals("ok")){
            if(commissioned&&health.equals("open"))l.destroyBlock(worldPosition,true);
            else {status="sleep";lastFlow=lastVoltage=lastSample=-1;delivered=0;}
            return;
        }
        if(!commissioned)commission();
        if(kind==Kind.BOOST){
            String result=isolated(l,worldPosition)?"off":send(l,now);
            if(!result.equals("ok"))pulse(-1,result,0,Transmission.read(0,0,!low),0);
        }else{
            if(!recent(lastSample)){
                status=kind==Kind.STORE?"holding":"open";delivered=0;route=0;meter=Transmission.read(0,0,true);
            }
            if(kind==Kind.DROP)backup(l,now);
            if(kind==Kind.STORE&&heat>0){
                heat=SensibleHeat.hold(heat,PERIOD);
                if(heat==0)mixed=false;
                setChanged();
            }
            if(kind==Kind.PYLON&&live()&&(lastWarning<0||now-lastWarning>=40)){
                warn(l);lastWarning=now;
            }
            display();
        }
    }
    private void warn(ServerLevel l){
        var box=new AABB(worldPosition).inflate(7,0,7).expandTowards(0,17,0);
        for(var p:l.getEntitiesOfClass(ServerPlayer.class,box)){
            for(var pin:LineShape.PINS)if(pin.x()!=0&&p.getEyePosition().closerThan(Span.pin(worldPosition,front(),pin),2.75)){
                p.displayClientMessage(msg("warning"),true);break;
            }
        }
    }
    private void display(){
        if(!(level instanceof ServerLevel l))return;
        boolean lit=live();
        var s=getBlockState();
        if(s.getValue(LIT)!=lit)l.setBlock(worldPosition,s.setValue(LIT,lit),Block.UPDATE_CLIENTS);
        int next=signal();
        if(next!=lastSignal){
            lastSignal=next;
            l.updateNeighbourForOutputSignal(worldPosition,s.getBlock());
        }
        if(kind==Kind.STORE){
            int height=(int)Math.round(46*SensibleHeat.fraction(heat));
            if(height!=gauge){gauge=height;refresh();}
        }
    }
    public void refresh(){
        if(level instanceof ServerLevel l)l.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),Block.UPDATE_CLIENTS);
    }
    public Component first(){
        if(kind==Kind.STORE)return msg("heat",number(SensibleHeat.meanCelsius(heat)),number(SensibleHeat.fraction(heat)*100));
        return msg("meter",meter.volts(),number(meter.amps()),number(meter.percentLost()));
    }
    private static String number(double n){return String.format(Locale.ROOT,"%.1f",n);}
    public Component second(){
        if(kind==Kind.STORE)return msg("reserve",msg(status),heat/1000000,SensibleHeat.CAPACITY/1000000);
        return msg("flow",msg(status),route,delivered);
    }
    public void inspect(ServerPlayer p){
        if(!Access.view(p,this))return;
        if(kind==Kind.BOOST&&p.isShiftKeyDown()){
            if(!Access.write(p,this))return;
            low=!low;setChanged();p.displayClientMessage(msg(low?"low":"high"),true);return;
        }
        if(live()&&delivered>0&&Access.right(p,worldPosition)==com.nucleolab.team.AccessPolicy.Right.WRITE){
            if(status.equals("peak"))HighVoltage.award(p,"backup");
            else if(route>0&&meter.volts()==HIGH)HighVoltage.award(p,"power");
        }
        p.displayClientMessage(first().copy().append(" · ").append(second()),true);
    }
    @Override protected void saveAdditional(CompoundTag n,HolderLookup.Provider r){
        super.saveAdditional(n,r);n.putInt("fe",energy);n.putLong("heat",heat);
        if(utilityReserve>0)n.putInt("utilityReserve",utilityReserve);
        n.putBoolean("mixed",mixed);n.putBoolean("low",low);n.putBoolean("built",commissioned);
        n.putInt("rotation",round);n.putLong("transfer",lastHeat);
    }
    @Override protected void loadAdditional(CompoundTag n,HolderLookup.Provider r){
        super.loadAdditional(n,r);
        if(n.contains("visual")){readVisual(n);return;}
        energy=Math.clamp(n.getInt("fe"),0,BATCH);
        heat=SensibleHeat.safe(n.getLong("heat"));mixed=n.getBoolean("mixed");
        // Loading alone cannot restore a live receipt. Old saves have no
        // provenance record, so their stored FE must turn over first.
        utilityUntil=-1;
        utilityReserve=kind==Kind.BOOST&&!mixed?Math.clamp(n.getInt("utilityReserve"),0,energy):0;
        low=n.getBoolean("low");commissioned=n.getBoolean("built");
        round=Math.floorMod(n.getInt("rotation"),360360);
        lastHeat=n.contains("transfer")?n.getLong("transfer"):-1;
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r){
        var n=new CompoundTag();n.putBoolean("visual",true);
        if(kind==Kind.PYLON && level instanceof ServerLevel l){
            var arcs=new ListTag();
            for(var s:LineLedger.get(l).links(worldPosition)){
                var a=new CompoundTag();a.putLong("anchor",s.other(worldPosition).asLong());
                a.putInt("face",(s.a.equals(worldPosition)?s.second:s.first).get2DDataValue());
                arcs.add(a);
            }
            n.put("wires",arcs);
        }
        if(kind==Kind.STORE)n.putInt("fill",(int)Math.round(46*SensibleHeat.fraction(heat)));
        return n;
    }
    private void readVisual(CompoundTag n){
        var arcs=new ArrayList<Span>();
        for(var e:n.getList("wires",Tag.TAG_COMPOUND)){
            var a=(CompoundTag)e;
            var arc=new Span(worldPosition,BlockPos.of(a.getLong("anchor")),front(),
                    Direction.from2DDataValue(a.getInt("face")),false);
            if(arc.inRange()&&arc.aligned())arcs.add(arc);
        }
        visible=List.copyOf(arcs);gauge=Math.clamp(n.getInt("fill"),0,46);
    }
    @Override public void handleUpdateTag(CompoundTag n,HolderLookup.Provider r){readVisual(n);}
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
}
