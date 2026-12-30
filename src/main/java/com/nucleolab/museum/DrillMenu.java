package com.nucleolab.museum;

import com.nucleolab.hv.LineEntity;
import com.nucleolab.physics.hvgrid.SensibleHeat;
import com.nucleolab.physics.safety.Defence;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.team.Access;
import com.nucleolab.team.FacilityMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import static com.nucleolab.museum.Museum.*;

/** Each operator owns their exercise. Only a short immutable record crosses into the model. */
public final class DrillMenu extends FacilityMenu {
    public static final int CASE=0, TURN=1, OUTCOME=2, MARGIN=3, SWING=4, RELEASE=5, FLAGS=6, RESERVE=7,
            DELTA=8, CREDITS=9, PAUSED=10, STORAGE=11, STABLE=12, ERROR=13, REWARD=14, BURDEN=15,
            BEST=16, POWER=21, CORE=22, PRESSURE=23, TRACE=24;
    private final SimpleContainerData values=new SimpleContainerData(TRACE+17*3);
    private final ServerPlayer operator;
    private final BlockEntity desk;
    private final PlantReactorControllerBlockEntity panel, reactor;
    private final LineEntity tank;
    private Defence.Trial trial;
    private long lastProbe=Long.MIN_VALUE;

    public DrillMenu(int id,Inventory inv){this(id,inv,null,null,null,null);}
    private DrillMenu(int id,Inventory inv,BlockEntity station,PlantReactorControllerBlockEntity control,
                      PlantReactorControllerBlockEntity unit,LineEntity store){
        super(DRILL.get(),id);
        desk=station;
        panel=control;
        reactor=unit;
        tank=store;
        operator=inv.player instanceof ServerPlayer p?p:null;
        addDataSlots(values);
        watch(inv.player,desk==null?null:desk.getBlockPos());
        if(operator!=null && desk!=null)publish();
    }
    static void open(ServerPlayer p,BlockEntity station,PlantReactorControllerBlockEntity panel,
                     PlantReactorControllerBlockEntity unit,LineEntity salt){
        p.openMenu(new SimpleMenuProvider((id,inv,who)->new DrillMenu(id,inv,station,panel,unit,salt),text("training")));
    }
    public int v(int index){return values.get(index);}
    public int trace(int turn,int channel){return v(TRACE+turn*3+channel);}
    static boolean live(PlantReactorControllerBlockEntity plant){
        return plant.remotePanel()==null && plant.isRunning() && !plant.standby() && plant.fault()==null
                && plant.lastScan()!=null && plant.classified()!=null && plant.classified().operable()
                && plant.liveThermalPowerMW()>0 && plant.liveCoreTempK()>0 && plant.livePressureMPa()>=0
                && Double.isFinite(plant.liveThermalPowerMW()+plant.liveCoreTempK()+plant.livePressureMPa());
    }
    private boolean present(BlockEntity be){
        var l=operator.serverLevel();
        return be!=null && !be.isRemoved() && be.getLevel()==l && l.isLoaded(be.getBlockPos())
                && l.getBlockEntity(be.getBlockPos())==be;
    }
    private boolean linked(boolean decision){
        if(!drills.getAsBoolean() || !stillValid(operator) || !present(panel) || !present(reactor)
                || panel!=reactor && !reactor.getBlockPos().equals(panel.remotePanel())
                || !live(reactor) || !panel.isRunning())return false;
        for(var be:new BlockEntity[]{desk,panel,reactor,tank}){
            if(be==null)continue;
            if(!present(be) || Access.right(operator,be.getBlockPos())!=com.nucleolab.team.AccessPolicy.Right.WRITE
                    || decision && !Access.write(operator,be))return false;
        }
        return (tank==null || tank.intact(operator.serverLevel())) && (!decision || reactor.intactForExercise());
    }
    private int percent(double fraction){return (int)Math.round(fraction*100);}
    private void publish(){
        values.set(CREDITS,Archive.balance(operator));
        for(var c:Defence.CASES)values.set(BEST+c.ordinal(),com.nucleolab.team.Collective.best(operator,c));
        values.set(REWARD,awards.getAsBoolean()?1:0);
        if(trial==null){
            values.set(CASE,0);
            values.set(OUTCOME,0);
            return;
        }
        values.set(CASE,trial.event().ordinal()+1);
        values.set(TURN,trial.turn());
        values.set(OUTCOME,trial.done()?trial.grade().ordinal()+1:0);
        values.set(MARGIN,percent(trial.margin()));
        values.set(SWING,percent(trial.pressureSwing()));
        values.set(RELEASE,trial.release()?1:0);
        values.set(FLAGS,trial.actions());
        values.set(RESERVE,percent(trial.reserve()));
        values.set(STABLE,trial.stable());
        values.set(ERROR,percent(trial.error()));
        values.set(BURDEN,percent(trial.burden()));
        int base=TRACE+trial.turn()*3;
        values.set(base,percent(trial.load()));
        values.set(base+1,percent(trial.heat()));
        values.set(base+2,percent(trial.pressure()));
    }
    @Override public void broadcastChanges(){
        if(operator!=null && desk!=null && operator.serverLevel().getGameTime()>=lastProbe){
            lastProbe=operator.serverLevel().getGameTime()+10;
            boolean ready=linked(false);
            values.set(PAUSED,ready?0:1);
            if(ready && trial==null){
                values.set(POWER,(int)Math.round(Math.min(32767,reactor.liveThermalPowerMW())));
                values.set(CORE,(int)Math.round(Math.min(32767,reactor.liveCoreTempK())));
                values.set(PRESSURE,(int)Math.round(Math.min(32767,reactor.livePressureMPa()*100)));
            }
            values.set(STORAGE,!ready || tank==null?-1:percent(1-SensibleHeat.fraction(tank.joules())));
        }
        super.broadcastChanges();
    }
    @Override public boolean clickMenuButton(Player user,int button){
        if(user!=operator || operator==null || operator.containerMenu!=this || !stillValid(operator)
                || button<0 || button>9)return false;
        if(button==9 && trial!=null){
            trial=null;publish();return true;
        }
        if(trial==null?button>=5:trial.done() || button<5 || button>8)return false;
        if(!linked(true)){values.set(PAUSED,1);return false;}
        values.set(PAUSED,0);
        if(trial==null){
            var snapshot=new Defence.Snapshot(reactor.liveThermalPowerMW(),reactor.liveCoreTempK(),
                    reactor.livePressureMPa(),tank==null?0:1-SensibleHeat.fraction(tank.joules()));
            trial=Defence.start(Defence.CASES.get(button),snapshot);
            values.set(DELTA,0);
        }else{
            trial=Defence.next(trial,Defence.Move.values()[button-5]);
            if(trial.done())values.set(DELTA,Archive.score(operator,reactor,trial));
        }
        publish();
        return true;
    }
    @Override public boolean stillValid(Player p){
        if(operator==null)return true;
        return p==operator && operator.isAlive() && !operator.isSpectator() && present(desk)
                && operator.getMainHandItem().is(JOURNAL.get())
                && operator.canInteractWithBlock(desk.getBlockPos(),2);
    }
    @Override public ItemStack quickMoveStack(Player p,int slot){return ItemStack.EMPTY;}
}
