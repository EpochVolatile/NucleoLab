package com.nucleolab.expedition;

import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.physics.expedition.RadiantBus;
import com.nucleolab.team.Access;
import java.util.List;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import static com.nucleolab.expedition.Polar.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

/** A demand-following island generator. The adjacent field terminal owns the only FE store. */
public final class KiloDock extends BlockEntity {
    private int fuel,output,kelvin,faces,stored;
    private long settled=-1,generated;
    private String status="waiting";
    private DockPlan.Check check;
    private Transect.Point last;
    KiloDock(BlockPos p,BlockState s){super(STATION.get(),p,s);}
    private DockPlan plan(){return DockPlan.of(getBlockState().getValue(HORIZONTAL_FACING).getOpposite());}
    public BlockPos terminal(){return worldPosition.offset(plan().hub());}
    public BlockPos garage(){return worldPosition.offset(plan().garage());}
    public int output(){return output;}
    public int fuel(){return fuel;}
    public long generated(){return generated;}
    public Transect.Point lastPoint(){return last;}
    public int faces(){return faces;}
    public String state(){return status;}
    @Override public void onLoad(){
        super.onLoad();
        if(level instanceof ServerLevel l)l.scheduleTick(worldPosition,getBlockState().getBlock(),1);
    }
    private Outpost connected(ServerLevel l){
        check=plan().inspect(l,worldPosition);
        faces=check.faces();
        if(!check.complete()){status=check.expected()==null?"sleep":"gap";return null;}
        if(!(l.getBlockEntity(terminal()) instanceof Outpost hub)||!hub.installed()){
            status="drawer";return null;
        }
        if(!hub.accepts(this)){status="locked";return null;}
        return hub;
    }
    void dispatch(ServerLevel l){
        if(isRemoved())return;
        long now=l.getGameTime();
        if(settled>=0&&now>=settled&&now-settled<RadiantBus.INTERVAL){
            l.scheduleTick(worldPosition,getBlockState().getBlock(),(int)(RadiantBus.INTERVAL-(now-settled)));
            return;
        }
        settled=now;
        output=kelvin=stored=0;
        var hub=connected(l);
        if(hub!=null){
            int room=hub.headroom(this);
            var flow=RadiantBus.settle(climate(l),faces,fuel,Math.max(0,room));
            if(flow.fe()>0&&hub.deposit(this,flow.fe())){
                generated+=flow.fe();
                fuel-=flow.fe();
                output=flow.watts();
                kelvin=(int)Math.round(flow.temperature());
                status=faces<RadiantBus.FACES?"derate":"live";
                setChanged();
            }else status=fuel==0?"empty":room<=0?"full":"blocked";
            stored=hub.charge();
        }
        boolean online=hub!=null&&stored>0;
        var state=getBlockState();
        if(state.getValue(LIT)!=online)l.setBlock(worldPosition,state.setValue(LIT,online),Block.UPDATE_ALL);
        l.scheduleTick(worldPosition,state.getBlock(),RadiantBus.INTERVAL);
    }
    public Component first(){return msg("flow",output,kelvin>0?Integer.toString(kelvin):"—",faces);}
    public Component second(){return msg("state",msg(status),stored);}
    static {
        com.nucleolab.climate.InfoPanelNet.registerHandler("kilo_dock", (p, pos, btn) -> {
            if (p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= 100
                    && p.serverLevel().getBlockEntity(pos) instanceof KiloDock dock) dock.report(p);
        });
    }

    void report(ServerPlayer p){
        var meters=new java.util.ArrayList<com.nucleolab.climate.InfoPanelNet.Meter>();
        meters.add(new com.nucleolab.climate.InfoPanelNet.Meter(
                Component.translatable("stationui.nucleolab.fuel"),
                Component.literal(fuel+" / "+RadiantBus.ROD_FE+" FE"),
                Math.clamp(fuel/(float)Math.max(1,RadiantBus.ROD_FE),0f,1f),
                fuel>0?com.nucleolab.climate.InfoPanelNet.GREEN:com.nucleolab.climate.InfoPanelNet.GOLD));
        meters.add(new com.nucleolab.climate.InfoPanelNet.Meter(
                Component.translatable("schoolui.nucleolab.meter.energy"),
                Component.literal(stored+" / "+com.nucleolab.physics.expedition.FieldPower.CAPACITY+" FE"),
                Math.clamp(stored/(float)com.nucleolab.physics.expedition.FieldPower.CAPACITY,0f,1f),
                stored>0?com.nucleolab.climate.InfoPanelNet.CYAN:com.nucleolab.climate.InfoPanelNet.GOLD));
        var lines=new java.util.ArrayList<Component>();
        lines.add(second());
        lines.add(msg("budget",fuel,generated));
        if(check!=null){
            if(check.problem()!=null)lines.add(msg("missing",check.expected()==null?msg("sleep"):
                    check.expected().getBlock().getName(),check.problem().toShortString()));
            if(check.obstructed()!=null)lines.add(msg("shadow",check.obstructed().toShortString()));
        }
        if(last!=null)lines.add(msg("log",last.pos().toShortString(),FieldSlate.format(last.rate()),
                Math.max(0,p.level().getGameTime()-last.tick())/20));
        var btns=java.util.List.of(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(1,
                Component.translatable("stationui.nucleolab.refresh"),true,false));
        int accent="live".equals(status)?com.nucleolab.climate.InfoPanelNet.GREEN
                :"derate".equals(status)||"full".equals(status)?com.nucleolab.climate.InfoPanelNet.GOLD
                :com.nucleolab.climate.InfoPanelNet.ALERT;
        if(com.nucleolab.climate.InfoPanelNet.showInteractive(p,worldPosition,"kilo_dock",
                getBlockState().getBlock().getName(),first(),meters,lines,msg("tips"),accent,btns))return;
        p.sendSystemMessage(first().copy().append("   ").append(second()));
        p.sendSystemMessage(msg("budget",fuel,generated));
        if(check!=null){
            if(check.problem()!=null)p.sendSystemMessage(msg("missing",check.expected()==null?msg("sleep"):
                    check.expected().getBlock().getName(),check.problem().toShortString()));
            if(check.obstructed()!=null)p.sendSystemMessage(msg("shadow",check.obstructed().toShortString()));
        }
        if(last!=null)p.sendSystemMessage(msg("log",last.pos().toShortString(),FieldSlate.format(last.rate()),
                Math.max(0,p.level().getGameTime()-last.tick())/20));
        p.sendSystemMessage(msg("tips"));
    }
    public boolean prime(ItemStack stack){
        if(isRemoved()||!(level instanceof ServerLevel l)||fuel>0||!stack.is(FrontierContent.CARBIDE_NTR_FUEL_ROD.get())
                ||connected(l)==null)return false;
        stack.shrink(1);
        fuel=RadiantBus.ROD_FE;
        setChanged();
        return true;
    }
    static boolean tool(ItemStack stack){
        return stack.is(FrontierContent.CARBIDE_NTR_FUEL_ROD.get())||Gear.of(stack)!=null||stack.is(Expedition.SLATE.get());
    }
    /** Servicing is local to the console. Driver, vehicle and both terminal permissions are independent. */
    public boolean service(ServerPlayer user,ItemStack held){
        if(!(level instanceof ServerLevel l)||isRemoved()||!user.mayBuild()||!user.canInteractWithBlock(worldPosition,1)
                ||!Access.write(user,this)||!Access.write(user,terminal()))return false;
        if(held.is(FrontierContent.CARBIDE_NTR_FUEL_ROD.get())){
            if(prime(held)){user.displayClientMessage(msg("primed"),true);return true;}
            user.displayClientMessage(msg(fuel>0?"busy":status),true);
            return false;
        }
        var out=connected(l);
        if(out==null||out.charge()<100){
            user.displayClientMessage(msg(out==null?status:"low"),true);return false;
        }
        var bay=garage();
        List<Rover> cars=l.getEntitiesOfClass(Rover.class,new AABB(bay).inflate(1,.2,1),
                r->!r.isRemoved()&&r.position().distanceToSqr(bay.getBottomCenter())<=1.5);
        if(cars.size()!=1||!cars.getFirst().stationary()||cars.getFirst().isVehicle()){
            user.displayClientMessage(msg("park"),true);return false;
        }
        var car=cars.getFirst();
        if(!Access.ride(user,car,true))return false;
        if(held.is(Expedition.SLATE.get())){
            if(!car.has(Gear.DISH)){user.displayClientMessage(msg("needDish"),true);return false;}
            car.terminal(worldPosition);
            user.displayClientMessage(msg("link",worldPosition.toShortString()),true);
            return true;
        }
        if(held.isEmpty()){
            var item=car.removeGear();
            if(item.isEmpty()){user.displayClientMessage(msg("none"),true);return false;}
            user.displayClientMessage(msg("removed",item.getHoverName()),true);
            if(!user.addItem(item))user.drop(item,false);
            return true;
        }
        var gear=Gear.of(held);
        if(gear==null||!car.addGear(held)){
            user.displayClientMessage(msg("occupied"),true);return false;
        }
        if(gear==Gear.DISH)car.terminal(worldPosition);
        out.drawDock(100);
        user.displayClientMessage(msg("fitted",gear.item.get().getDescription(),car.attachmentCount()),true);
        Expedition.award(user,"refit");
        return true;
    }

    /** No new tickets or second physical slate. Only a recent observation is sent to the terminal. */
    boolean receive(ServerPlayer p,Transect.Point point){
        if(!(level instanceof ServerLevel l)||isRemoved()||!Access.write(p,this)||!Access.write(p,terminal()))return false;
        var out=connected(l);
        if(out==null||out.charge()<RadiantBus.LINK_FE)return false;
        out.drawDock(RadiantBus.LINK_FE);
        last=point;
        setChanged();
        Expedition.award(p,"uplink");
        for(var user:l.players())if(worldPosition.closerToCenterThan(user.position(),10)&&Access.view(user,this))
            user.displayClientMessage(msg("log",point.pos().toShortString(),FieldSlate.format(point.rate()),0),true);
        return true;
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider r){
        super.saveAdditional(tag,r);
        tag.putInt("reserve",fuel);
        tag.putLong("generated",generated);
        tag.putLong("settled",settled);
        if(last!=null){
            tag.putLong("site",last.pos().asLong());
            tag.putLong("at",last.tick());
            tag.putDouble("rate",last.rate());
        }
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider r){
        super.loadAdditional(tag,r);
        fuel=Math.clamp(tag.getInt("reserve"),0,RadiantBus.ROD_FE);
        generated=Math.max(0,tag.getLong("generated"));
        settled=tag.contains("settled")?tag.getLong("settled"):-1;
        last=null;
        double rate=tag.getDouble("rate");
        if(tag.contains("site")&&Double.isFinite(rate)&&rate>=0)
            last=new Transect.Point(BlockPos.of(tag.getLong("site")),Math.max(0,tag.getLong("at")),rate);
    }
}
