package com.nucleolab.orbital;

import com.nucleolab.detector.*;
import com.nucleolab.expedition.Rover;
import com.nucleolab.facility.*;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.grid.*;
import com.nucleolab.machine.AutomationPorts;
import com.nucleolab.megascience.MegascienceContent;
import com.nucleolab.museum.*;
import com.nucleolab.physics.climate.Dispatch;
import com.nucleolab.physics.collider.StandardModelParticle;
import com.nucleolab.physics.orbital.*;
import com.nucleolab.physics.orbital.Recovery.Cause;
import com.nucleolab.physics.orbital.SkySurvey.Watch;
import com.nucleolab.physics.orbital.StationKeeping.Phase;
import com.nucleolab.process.ProcessRecipe;
import com.nucleolab.team.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.items.*;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

import static com.nucleolab.orbital.FlightPlan.*;
import static com.nucleolab.orbital.Orbit.*;
import static com.nucleolab.physics.orbital.HeatLoop.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** One authority for ship and science. No remote inventory or global tick listener.
 * A missing chunk freezes the clock, including the xenon meter and thermal loop. */
public final class Helm extends Instrument {
    public enum State { OFF, SITE, STANDBY, COAST, DAMP, RAMP, GROW, WATCH, CHOOSE, FINISHED, FULL, INPUT,
        MISSING, WING, DRAWER, POWER, PROPELLANT, COOLING, SLEEP, DRILL, RESET }
    private final FlightStores pod=new FlightStores(this);
    private final IItemHandler cargo=new AutomationPorts(this,new CombinedInvWrapper(bins,pod),
            i->i==0 || i==1 || i>=4&&i<7, i->i==2||i==3);
    private State state=State.OFF;
    private Recovery recovery=Recovery.CLEAR;
    private boolean online,working,repeat,demo,identified;
    private int arc,faces=FACES,completed,steps,duration,price,serial,drills,grade;
    private long burnTicks;
    private UUID operator,teacher;
    private double kelvin=290;
    private Mission mission;
    private SitePlan.Fault fault;
    private BlockState failedState;
    private Site environment=Site.AIR;
    private Flow last=HeatLoop.step(Site.AIR,290,FACES,0,0,false,false,0);
    private int scanAge;
    private ProcessRecipe recipe;
    private long nextNotice;
    public Helm(BlockPos p,BlockState s){super(UNIT.get(),p,s,Dispatch.STORAGE);}
    static void ports(RegisterCapabilitiesEvent e){
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK,UNIT.get(),(h,side)->h.cargo);
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK,UNIT.get(),(h,side)->h.energyPort());
    }
    @Override public AbstractContainerMenu createMenu(int id,Inventory inv,Player p){return new BridgeMenu(id,inv,this);}
    public FlightPlan plan(){return FlightPlan.of(getBlockState().getValue(HORIZONTAL_FACING).getOpposite());}
    @Override public boolean protect(ServerLevel l,java.util.function.Consumer<BlockPos> mark){
        return plan().protect(l,worldPosition,mark);
    }
    @Override protected boolean loadSupply(ItemStack hand){return pod.load(hand);}
    @Override protected void dropSupplies(){for(int i=0;i<3;i++)pod.release(i,null);}
    @Override public boolean asleep(){return state==State.SLEEP;}
    public State state(){return state;}
    public int progress(){return steps;}
    public int stored(){return pod.energy();}
    public int reserve(){return pod.fuel();}
    public int xenon(){return pod.gas();}
    public int arc(){return arc;}
    public int faces(){return faces;}
    public double kelvin(){return kelvin;}
    public Recovery recovery(){return recovery;}
    public SitePlan.Fault fault(){return fault;}
    public Watch watch(){return new Watch(serial,environment==Site.DEEP);}
    public int completed(){return completed;}
    public boolean powered(){
        return online && last.powered() && !asleep() && !recovery.active() && fault==null
            && getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT);
    }
    public void demonstrate(){
        if(demo || !pod.getStackInSlot(0).isEmpty() || !slot(0).isEmpty())return;
        demo=true;
        var drawer=Grid.PACK.toStack();
        Pack.set(drawer,12000);
        pod.setStackInSlot(0,drawer);
        pod.setStackInSlot(1,FrontierContent.CARBIDE_NTR_FUEL_ROD.toStack(4));
        pod.setStackInSlot(2,MegascienceContent.LIQUID_XENON_BOTTLE.toStack(2));
        bins.setStackInSlot(0,Museum.BLANK.toStack());
        bins.setStackInSlot(1,new ItemStack(Items.AMETHYST_SHARD));
        setChanged();
    }
    private static boolean privileged(ServerPlayer p){return p!=null && (p.isCreative() || Access.operator(p));}
    private boolean teacher(ServerLevel l){
        if(teacher==null)return false;
        var p=l.getServer().getPlayerList().getPlayer(teacher);
        return privileged(p) && p.level()==l && !p.isSpectator() && p.isAlive()
                && Access.right(p,worldPosition)==AccessPolicy.Right.WRITE;
    }
    private Site site(ServerLevel l){
        if(l.dimension()==Level.END)return Site.DEEP;
        return l.dimension()==Level.OVERWORLD && worldPosition.getY()>=Y_LIMIT?Site.ORBIT:Site.AIR;
    }
    private boolean eligible(ServerLevel l){
        return site(l)!=Site.AIR || !altitude.getAsBoolean() || demo || teacher(l);
    }
    private void note(ServerLevel l,Component message){
        if(l.getGameTime()<nextNotice)return;
        nextNotice=l.getGameTime()+20;
        for(var p:l.players())if(worldPosition.closerToCenterThan(p.position(),42) && Access.view(p,this)){
            p.displayClientMessage(message,true);
        }
    }
    private void signal(ServerLevel l,BlockPos offset,int value){
        var pos=worldPosition.offset(offset);
        if(l.isLoaded(pos) && l.getBlockEntity(pos) instanceof Beacon out)out.pulse(value);
    }
    private void show(ServerLevel l,boolean operating,boolean moving,boolean exposure){
        var f=plan();
        signal(l,f.local(0,2,HUB_Z),operating?arc:-1);
        int sample=-1;
        if(operating && mission!=null && mission!=Mission.WATCH && duration>0 && (steps>0 || exposure)){
            // Share the visible growth front at 16 increments, not the inventory
            // or any identity. During a burn the head stops turning at that length.
            sample=mission.ordinal() | Math.min(16,(steps+(exposure?1:0))*16/duration)<<3 | (exposure?0:256);
        }
        signal(l,f.local(-4,3,HUB_Z),sample);
        int glow=exposure && mission==Mission.WATCH?1:-1;
        signal(l,f.local(4,3,HUB_Z),glow);
        for(int side=-1;side<=1;side+=2){
            signal(l,f.local(3*side,3,ENGINE_Z+6),moving?1:-1);
            signal(l,f.local(side*(RING+4),6,HUB_Z),glow);
            signal(l,f.local(3*side,7,ENGINE_Z-2),glow);
            signal(l,f.local(3*side,7,ENGINE_Z+2),glow);
        }
    }
    private boolean pause(State why){
        if(getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)
                && level instanceof ServerLevel l)show(l,false,false,false);
        state=why;
        lit(false);
        return false;
    }
    private void alarm(ServerLevel l,Cause cause,State why){
        boolean newAlarm=recovery.practice() || recovery.cause()!=cause;
        recovery=Recovery.trip(cause,false);
        pause(why);
        if(newAlarm){
            note(l,describe(why).copy().append(" · ").append(second()));
            setChanged();
        }
    }
    private boolean inspect(ServerLevel l,boolean full){
        var layout=plan();
        var out=layout.outside(l,worldPosition);
        if(out!=null){
            fault=new SitePlan.Fault(out,Blocks.AIR,true);
            return pause(State.SLEEP);
        }
        // A replaced or reoriented part is visible the very next tick, without
        // reading the entire downstream network every tick of a long outage.
        if(full || asleep() || fault!=null && l.getBlockState(fault.pos())!=failedState){
            fault=layout.inspect(l,worldPosition);scanAge=0;
            failedState=fault==null || fault.asleep()?null:l.getBlockState(fault.pos());
            faces=fault==null?FACES:layout.exposed(l,worldPosition);
        }
        if(fault==null)return true;
        if(fault.asleep())return pause(State.SLEEP);
        boolean wing=layout.inWing(fault.pos().subtract(worldPosition));
        var why=wing?State.WING:State.MISSING;
        if(online || recovery.practice())alarm(l,wing?Cause.WING:Cause.HARDWARE,why);
        return pause(why);
    }
    private boolean request(ServerLevel l){
        var r=ProcessRecipe.find(l,BRIDGE.get(),slot(0),slot(1));
        var target=r==null?null:Mission.of(r.products());
        if(target==null){
            if(steps==0){duration=price=0;mission=null;recipe=null;}
            return false;
        }
        if(steps!=0 && (mission!=target || r.fe()!=price || r.ticks()!=duration
                || recipe!=null && recipe!=r)){
            steps=0;identified=false;working=false;operator=null;setChanged();
        }
        mission=target;
        recipe=r;
        price=r.fe();
        duration=r.ticks();
        return true;
    }
    private boolean free(ServerLevel l){
        // A privileged instructor may run an empty training model. Never fill an
        // actual drawer for free or transfer simulated electricity to vehicles.
        return teacher(l) && !demo && !pod.hasDrawer();
    }
    private boolean powerRequired(ServerLevel l){return fuel.getAsBoolean() && !free(l);}
    private boolean gasRequired(ServerLevel l){return propellant.getAsBoolean() && !free(l);}
    private void passive(){
        last=HeatLoop.step(environment,kelvin,faces,pod.energy(),0,false,false,0);
        if(!equilibrated(environment,kelvin) && kelvin!=last.nextK()){
            kelvin=last.nextK();
            setChanged();
        }
    }
    private boolean supplied(ServerLevel l,int load){
        if(powerRequired(l)){
            if(!pod.hasDrawer()){alarm(l,Cause.POWER,State.DRAWER);return false;}
            if(com.nucleolab.team.Utility.required(this)&&pod.fuel()==0&&pod.count(1)==0&&!com.nucleolab.team.Utility.adjacent(this)){
                alarm(l,Cause.POWER,State.POWER);return false;
            }
            if(!pod.canSupply(load,charge())){alarm(l,Cause.POWER,State.POWER);return false;}
        }
        if(gasRequired(l) && !pod.canBurn(arc)){
            alarm(l,Cause.XENON,State.PROPELLANT);return false;
        }
        if(kelvin>=TRIP_K || recovery.cause()==Cause.WING && kelvin>RESET_K){
            alarm(l,Cause.WING,State.COOLING);return false;
        }
        return true;
    }
    private boolean clearOutputs(){return slot(2).isEmpty() && slot(3).isEmpty();}
    private boolean tagRequired(){
        return mission==Mission.WATCH && !identified && identification.getAsBoolean() && !repeat;
    }
    private boolean quiet(){
        return mission==Mission.WATCH || !settling.getAsBoolean() ||
                FlightCrystal.qualified(FlightCrystal.defects(StationKeeping.phase(arc),mission==Mission.SPECIMEN));
    }
    private int laboratoryLoad(boolean matched){
        return matched && (working || repeat) && clearOutputs() && quiet() && steps<duration
                ?recipe.specification().debit(steps):0;
    }
    @Override public void tick(ServerLevel l){
        boolean poll=Math.floorMod(l.getGameTime()+worldPosition.asLong(),20)==0;
        environment=site(l);
        // While off, retain the one-second structural poll, but keep the heat
        // clock running between polls. Never advance it across a sleeping wing.
        if(!online && !recovery.active() && !poll){
            if(!asleep() && (last.powered() || faces>0 && !equilibrated(environment,kelvin))
                    && plan().outside(l,worldPosition)==null)passive();
            return;
        }
        boolean check=++scanAge>=5 || !online && !recovery.active()
                || duration>0 && steps+1==duration && (working || repeat)
                || identified || repeat && duration>0 && steps==duration;
        if(!inspect(l,check)){
            if(!asleep())passive();
            return;
        }
        if(!eligible(l)){
            pause(State.SITE);passive();setChanged();return;
        }
        boolean matched=request(l);
        if(!online){
            // Open breakers do not disable thermal radiation. A manual power-off
            // during a hot trip must never strand the ship above the reset limit.
            passive();
            if(recovery.active()){
                if(!supplied(l,HOTEL_FE+(StationKeeping.phase(arc)==Phase.BOOST?JET_FE:0)))return;
            }
            pause(recovery.active()?State.RESET:matched?State.STANDBY:State.OFF);
            return;
        }
        if(powerRequired(l) && pod.hasDrawer()){
            if(pod.energy()<HOTEL_FE*4 && pod.fuel()==0 && pod.count(1)==0)pull(l,2048);
            if(charge()>0)charge(charge()-pod.topUp(charge()));
        }
        var phase=StationKeeping.phase(arc);
        boolean burn=phase==Phase.BOOST;
        boolean quiet=quiet();
        boolean wanted=(working || repeat) && clearOutputs() && matched;
        boolean exposing=wanted && quiet && steps<duration;
        int cost=laboratoryLoad(matched);
        if(!supplied(l,HOTEL_FE+cost+(burn?JET_FE:0))){
            passive();setChanged();return;
        }
        if(recovery.practice() && !Museum.drills.getAsBoolean())recovery=Recovery.CLEAR;
        if(recovery.active()){
            if(recovery.practice() || lockout.getAsBoolean()){
                pause(recovery.practice()?State.DRILL:State.RESET);
                passive();setChanged();return;
            }
            recovery=Recovery.CLEAR;
        }
        var flow=pod.dispatch(environment,kelvin,faces,arc,cost,powerRequired(l),gasRequired(l));
        if(!flow.powered() || flow.hot()){
            alarm(l,flow.hot()?Cause.WING:Cause.POWER,flow.hot()?State.COOLING:State.POWER);
            passive();setChanged();return;
        }
        last=flow;kelvin=flow.nextK();
        if(burn)burnTicks++;
        if(poll || arc==0 || arc==StationKeeping.BURN || arc==StationKeeping.BURN+StationKeeping.SETTLE
                || exposing && (steps==0 || steps+1==duration))show(l,true,burn,exposing);
        arc=(arc+1)%StationKeeping.PERIOD;
        lit(true);
        setChanged();
        if(!clearOutputs()){state=repeat?State.FULL:State.FINISHED;return;}
        if(!matched){state=slot(0).isEmpty() && slot(1).isEmpty()?State.COAST:State.INPUT;return;}
        if(!wanted){state=State.STANDBY;return;}
        if(!quiet){state=burn?State.RAMP:State.DAMP;return;}
        if(exposing){
            if(steps==0 && mission==Mission.WATCH){
                serial=(int)Math.floorMod(l.getGameTime()+completed*127L+worldPosition.getX()*11L+worldPosition.getZ(),1_000_001);
            }
            steps++;
        }
        if(steps<duration){state=mission==Mission.WATCH?State.WATCH:State.GROW;return;}
        if(tagRequired()){state=State.CHOOSE;return;}
        finish(l);
    }
    private void finish(ServerLevel l){
        var results=recipe.produce(slot(0),0,1);
        var first=results.getFirst();
        ServerPlayer user=operator==null?null:l.getServer().getPlayerList().getPlayer(operator);
        if(user!=null && (user.level()!=l || !user.isAlive() || user.isSpectator()
                || Access.right(user,worldPosition)!=AccessPolicy.Right.WRITE))user=null;
        if(mission==Mission.WATCH){
            var event=watch();
            var track=event.track(event.selected());
            first.set(SKY.get(),event);
            stamp(user,first,Piece.BURST,"orbit",event.t90(),track.rigidityGV());
            // Same Standard Model field for e+ and e-. This records observations
            // in the museum, never guesses a collider quiz or invents species 18.
            Archive.particle(user,StandardModelParticle.PHOTON,"burst",event.t90(),event.hardness());
            Archive.particle(user,StandardModelParticle.ELECTRON,"positron",track.rigidityGV(),track.bendRadiusM());
            bins.setStackInSlot(3,results.get(1));
        }else if(mission==Mission.SPECIMEN){
            stamp(user,first,Piece.BOULE,"gem",FlightCrystal.defects(Phase.COAST,true),kelvin);
        }else if(mission==Mission.LYSO || mission==Mission.NAI){
            var group=ScintillatorIngotItem.data(first).archetype();
            first.set(DetectorContent.CRYSTAL_DATA.get(),ScintillatorCrystalComponent.flight(group,l.getGameTime()));
        }
        bins.extractItem(0,1,false);
        bins.extractItem(1,1,false);
        bins.setStackInSlot(2,first);
        steps=0;completed++;working=identified=false;operator=null;
        recipe=null;state=State.FINISHED;
        if(mission!=Mission.WATCH)signal(l,plan().local(-4,3,HUB_Z),-1);
        l.playSound(null,worldPosition,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,.58f,1.23f);
        setChanged();
    }
    private void stamp(ServerPlayer p,ItemStack s,Piece piece,String source,double a,double b){
        if(p!=null)Archive.signed(p,s,piece,source,a,b);
        else if(Museum.collect.getAsBoolean()){
            s.set(Museum.STAMP.get(),new Stamp(piece.id(),source,"",
                    level.getServer().overworld().getGameTime(),a,b,0));
        }
    }
    /** Only the cradle itself can ask. One refitted rover, wheels stopped and
     * the two independent ACLs checked. No passenger removal or teleport. */
    void dock(ServerPlayer p,BlockPos cradle){
        var l=p.serverLevel();
        var offset=cradle.subtract(worldPosition);
        if(!offset.equals(plan().coupler(true)) && !offset.equals(plan().coupler(false)) || !p.canInteractWithBlock(cradle,1)
                || !Access.write(p,this) || !Access.write(p,cradle))return;
        if(!powered() || !inspect(l,true) || !eligible(l)
                || com.nucleolab.command.PlannedPlacement.reserved(l,worldPosition)){
            p.displayClientMessage(text("noLink"),true);return;
        }
        var pad=worldPosition.offset(plan().pad());
        var near=l.getEntitiesOfClass(Rover.class,new AABB(pad).inflate(1.8,1,1.8),
                v->pad.closerToCenterThan(v.position(),2.4) && v.attachmentCount()>0 && v.stationary());
        if(near.size()!=1){p.displayClientMessage(text("park"),true);return;}
        var rover=near.getFirst();
        if(!Access.ride(p,rover,true))return;
        int fe=rover.acceptShorePower(p,Math.clamp(pod.energy()-2400,0,6000));
        pod.debit(fe);
        if(fe>0)signal(l,offset,fe);
        p.displayClientMessage(fe==0?text("berthIdle"):text("docked",fe,rover.charge()),true);
    }
    @Override protected void cancel(){
        working=repeat=identified=false;
        operator=null;recipe=null;mission=null;steps=duration=price=0;
        setChanged();
    }
    public void practice(ServerPlayer p){
        if(!near(p)||!Access.write(p,this))return;
        if(!recovery.active())button(p,BridgeMenu.TRAIN);
        if(recovery.active())p.openMenu(this);
        else p.displayClientMessage(text("practiceHelp"),true);
    }
    private boolean recover(ServerPlayer p,int id){
        var l=p.serverLevel();
        if(!recovery.active())return false;
        var action=Recovery.Action.values()[id-BridgeMenu.SHED];
        boolean needsCheck=action==Recovery.Action.INSPECT || action==Recovery.Action.RESET;
        if(needsCheck && (!inspect(l,true) || !eligible(l) || !supplied(l,HOTEL_FE+laboratoryLoad(request(l))+
                (StationKeeping.phase(arc)==Phase.BOOST?JET_FE:0))))return false;
        var before=recovery;
        recovery=before.press(action,needsCheck);
        if(!recovery.active()){
            if(before.practice()){
                drills++;
                grade=Math.min(3,before.mistakes()+1);
                p.displayClientMessage(text("graded",before.grade(),before.mistakes()),true);
            }
            state=State.STANDBY;
        }
        setChanged();return true;
    }
    @Override public boolean button(ServerPlayer p,int id){
        if(!near(p) || !Access.write(p,this))return false;
        var l=p.serverLevel();
        if(id==BridgeMenu.TAKE){take(p,false);return true;}
        if(id==BridgeMenu.UNLOAD){take(p,true);return true;}
        if(id==BridgeMenu.EJECT){
            if(!pod.hasDrawer())return false;
            pod.release(0,p);
            if(online && fuel.getAsBoolean())alarm(l,Cause.POWER,State.DRAWER);
            return true;
        }
        if(id==BridgeMenu.SERVICE){
            pod.release(1,p);pod.release(2,p);return true;
        }
        if(id>=BridgeMenu.SHED && id<=BridgeMenu.RESET)return recover(p,id);
        if(id==BridgeMenu.TRAIN){
            if(!Museum.drills.getAsBoolean() || !powered() || !inspect(l,true))return false;
            recovery=Recovery.trip(drills%2==0?Cause.WING:Cause.POWER,true);
            pause(State.DRILL);setChanged();return true;
        }
        if(id>=BridgeMenu.TRACK && id<BridgeMenu.TRACK+4){
            if(state!=State.CHOOSE || !working || !tagRequired() || recovery.active())return false;
            if(!watch().track(id-BridgeMenu.TRACK).positron()){
                p.displayClientMessage(text("reject"),true);return false;
            }
            operator=p.getUUID();identified=true;setChanged();return true;
        }
        if(id==BridgeMenu.POWER && online){
            online=working=repeat=false;
            operator=teacher=null;
            if(recovery.practice())recovery=Recovery.CLEAR;
            pause(State.OFF);setChanged();return true;
        }
        if(id==BridgeMenu.START && working || id==BridgeMenu.AUTO && repeat){
            repeat=working=false;operator=null;setChanged();return true;
        }
        if(id!=BridgeMenu.POWER && id!=BridgeMenu.START && id!=BridgeMenu.AUTO)return false;
        if(!inspect(l,true) || recovery.active())return false;
        if(id==BridgeMenu.START && (!request(l) || !clearOutputs())){
            state=clearOutputs()?State.INPUT:State.FULL;return false;
        }
        teacher=privileged(p)?p.getUUID():null;
        if(!eligible(l)){state=State.SITE;return false;}
        online=true;
        if(id!=BridgeMenu.POWER){
            working=id==BridgeMenu.START;
            repeat=id==BridgeMenu.AUTO;
            operator=working?p.getUUID():null;
        }
        setChanged();return true;
    }
    public static Component describe(State s){return text("state."+s.name().toLowerCase(Locale.ROOT));}
    @Override public Component first(){
        if(state==State.DRILL)return text("case."+recovery.cause().ordinal());
        return describe(state);
    }
    public static Component instruction(net.minecraft.world.level.block.Block part,BlockPos where,int facing){
        if(part==Blocks.AIR)return text("clear",where.toShortString());
        if(facing==0)return text("replace",part.getName(),where.toShortString());
        var name=Direction.from2DDataValue(facing-1).getSerializedName();
        return text("orient",part.getName(),text("face."+name),where.toShortString());
    }
    @Override public Component second(){
        if(fault!=null)return fault.asleep()?text("sleep",fault.pos().toShortString())
                :instruction(fault.block(),fault.pos(),plan().repairFace(worldPosition,fault));
        if(recovery.practice())return text("action."+recovery.recommended().ordinal());
        if(recovery.active() && state==State.RESET)return text("repair");
        return text("hud",Math.round(kelvin),pod.energy(),pod.gas()/1000);
    }
    @Override public int meter(int i){
        var pos=fault==null?BlockPos.ZERO:fault.pos();
        return switch(i){
            case 0->state.ordinal();
            case 1->(online?1:0)|(working?2:0)|(repeat?4:0)|(pod.hasDrawer()?8:0)
                    |(recovery.practice()?16:0)|(powered()?32:0);
            case 2->pod.energy();case 3->charge();
            case 4->pod.fuel()&65535;case 5->pod.fuel()>>>16;
            case 6->pod.gas()&65535;case 7->pod.gas()>>>16;
            case 8->arc;case 9->(int)Math.round(kelvin*10);case 10->faces;
            case 11->(int)Math.round(last.sink().convectionW()/1000);
            case 12->(int)Math.round(last.thermalW()/1000);case 13->(int)Math.round(last.generatedW()/1000);
            case 14->(int)Math.round(last.heatW()/1000);case 15->(int)Math.round(last.sink().radiationW()/1000);
            case 16->environment.ordinal();case 17->recovery.cause().ordinal();
            case 18->recovery.step();case 19->recovery.mistakes();
            case 20->mission==null?-1:mission.ordinal();
            case 21->steps&65535;case 22->steps>>>16;
            case 23->duration&65535;case 24->duration>>>16;
            case 25->price&65535;case 26->price>>>16;
            case 27->serial&65535;case 28->serial>>>16;
            case 29->pos.getX()&65535;case 30->pos.getX()>>16;case 31->pos.getY();
            case 32->pos.getZ()&65535;case 33->pos.getZ()>>16;
            case 34->fault==null?0:BuiltInRegistries.BLOCK.getId(fault.block())&65535;
            case 35->fault==null?0:BuiltInRegistries.BLOCK.getId(fault.block())>>>16;
            case 36->completed&32767;case 37->pod.count(1);case 38->pod.count(2);
            case 39->grade;case 40->(int)(burnTicks&65535);case 41->(int)(burnTicks>>>16);
            case 42->fault==null?0:1;
            case 43->drills&32767;case 44->plan().repairFace(worldPosition,fault);
            default->0;
        };
    }

    @Override protected void saveAdditional(CompoundTag n,HolderLookup.Provider r){
        super.saveAdditional(n,r);
        pod.save(n,r);
        n.putBoolean("online",online);n.putBoolean("run",working);n.putBoolean("repeat",repeat);
        n.putBoolean("demo",demo);n.putBoolean("tagged",identified);
        if(operator!=null)n.putUUID("observer",operator);
        if(teacher!=null)n.putUUID("instructor",teacher);
        n.putInt("arc",arc);n.putInt("steps",steps);n.putInt("price",price);n.putInt("duration",duration);
        n.putInt("cycles",completed);n.putInt("serial",serial);
        n.putDouble("radiatorK",kelvin);n.putLong("burn",burnTicks);
        if(mission!=null)n.putString("work",mission.name());
        n.putString("alarm",recovery.cause().name());n.putBoolean("practice",recovery.practice());
        n.putInt("line",recovery.step());n.putInt("errors",recovery.mistakes());
        n.putInt("drills",drills);n.putInt("grade",grade);
    }
    @Override protected void loadAdditional(CompoundTag n,HolderLookup.Provider r){
        super.loadAdditional(n,r);
        pod.load(n,r);
        online=n.getBoolean("online");working=n.getBoolean("run");repeat=n.getBoolean("repeat");
        demo=n.getBoolean("demo");identified=n.getBoolean("tagged");
        operator=n.hasUUID("observer")?n.getUUID("observer"):null;
        teacher=n.hasUUID("instructor")?n.getUUID("instructor"):null;
        arc=Math.clamp(n.getInt("arc"),0,StationKeeping.PERIOD-1);
        duration=Math.clamp(n.getInt("duration"),0,72000);price=Math.clamp(n.getInt("price"),0,160000);
        steps=Math.clamp(n.getInt("steps"),0,duration);
        completed=Math.max(0,n.getInt("cycles"));serial=Math.clamp(n.getInt("serial"),0,1_000_000);
        kelvin=n.getDouble("radiatorK");
        if(!(kelvin>=1 && kelvin<=1200))kelvin=290;
        burnTicks=Math.max(0,n.getLong("burn"));
        mission=null;
        for(var job:Mission.values())if(job.name().equals(n.getString("work")))mission=job;
        recovery=Recovery.CLEAR;
        for(var cause:Cause.values())if(cause!=Cause.NONE && cause.name().equals(n.getString("alarm"))){
            recovery=new Recovery(cause,n.getBoolean("practice"),Math.clamp(n.getInt("line"),0,3),
                    Math.clamp(n.getInt("errors"),0,99));
        }
        drills=Math.max(0,n.getInt("drills"));grade=Math.clamp(n.getInt("grade"),0,3);
        state=State.OFF;fault=null;recipe=null;scanAge=5;
    }
}
