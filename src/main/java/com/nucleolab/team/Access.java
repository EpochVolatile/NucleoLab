package com.nucleolab.team;

import com.nucleolab.NucleoLab;
import com.nucleolab.expedition.*;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.grid.*;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.reactor.*;
import com.nucleolab.server.Operations;
import com.nucleolab.team.AccessPolicy.Right;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.registries.DeferredItem;

/** Authoritative checks shared by use events, menus, packets, seats and server telemetry. */
public final class Access {
    private Access() {}
    public static final DeferredItem<Keycard> CARD=NucleoLab.ITEMS.register("facility_card",Keycard::new);
    private static final String OWNER="nucleolab:owner",LABEL="nucleolab:owner_name",MODE="nucleolab:access";
    public static void register(){AccessEvents.listen();}
    public static Component text(String key,Object... args){return Component.translatable("ops.nucleolab."+key,args);}
    public static boolean operator(Player p){return p.hasPermissions(Operations.operator.getAsInt());}
    public static boolean equipment(BlockEntity be) {
        return be!=null && BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType()).getNamespace().equals(NucleoLab.MODID);
    }
    private static UUID owner(CompoundTag data){return data.hasUUID(OWNER)?data.getUUID(OWNER):null;}
    private static void identify(CompoundTag tag,ServerPlayer p){
        tag.putUUID(OWNER,p.getUUID());tag.putString(LABEL,p.getGameProfile().getName());
    }
    public static void placed(BlockEntity be,ServerPlayer p) {
        if(!equipment(be)||owner(be.getPersistentData())!=null)return;
        identify(be.getPersistentData(),p);be.setChanged();
    }
    public static void placed(Rover rover,ServerPlayer p){placedVehicle(rover,p);}
    public static void placed(com.nucleolab.ocean.Icebreaker rover,ServerPlayer p){placedVehicle(rover,p);}
    private static void placedVehicle(net.minecraft.world.entity.Entity rover,ServerPlayer p) {
        if(owner(rover.getPersistentData())==null)identify(rover.getPersistentData(),p);
    }
    public static UUID holder(BlockEntity be){return owner(be.getPersistentData());}

    public record View(AccessPolicy policy,UUID owner,String label,String team,Right right) {
        public Component name(){return text("access."+(policy==AccessPolicy.PRIVATE?"private_label":policy.name().toLowerCase(Locale.ROOT)));}
        public Component who(){return owner==null?text("access.unassigned"):Component.literal(label);}
        public Component group(){return team.isEmpty()?text("access.solo"):Component.literal(team);}
        Component details(){return text("access.set",name(),who(),group());}
    }
    static View describe(ServerPlayer p,AccessPolicy policy,UUID id,String label){
        var t=id==null?null:ResearchData.get(p.serverLevel()).roster.team(id);
        return new View(policy,id,label,t==null?"":t.name(),
                policy.right(id,p.getUUID(),t!=null && t.members().containsKey(p.getUUID()),operator(p)));
    }
    private static AccessPolicy vehicleMode(CompoundTag tag) {
        if(!tag.contains(MODE))return AccessPolicy.PUBLIC;
        try {return AccessPolicy.valueOf(tag.getString(MODE));}
        catch(IllegalArgumentException unknown){return AccessPolicy.PRIVATE;}
    }
    public static View inspect(ServerPlayer p,Rover rover){return inspectVehicle(p,rover);}
    public static View inspect(ServerPlayer p,com.nucleolab.ocean.Icebreaker rover){return inspectVehicle(p,rover);}
    private static View inspectVehicle(ServerPlayer p,net.minecraft.world.entity.Entity rover){
        var tag=rover.getPersistentData();
        return describe(p,vehicleMode(tag),owner(tag),tag.getString(LABEL));
    }
    public static BlockPos base(ServerLevel l,BlockPos pos) {
        if(!l.isLoaded(pos))return pos;
        return base(l.getBlockState(pos),pos);
    }
    public static BlockPos base(net.minecraft.world.level.block.state.BlockState state,BlockPos pos) {
        if(state.getBlock() instanceof com.nucleolab.machine.InstrumentSection)
            return com.nucleolab.machine.InstrumentSection.root(state,pos);
        if(state.getBlock() instanceof com.nucleolab.metrology.ReferenceHeadBlock head)
            return head.console(state,pos);
        if(state.getBlock() instanceof com.nucleolab.ocean.Mooring.Riser)return com.nucleolab.ocean.Mooring.origin(state,pos);
        if(state.getBlock() instanceof com.nucleolab.hv.LineSection)return com.nucleolab.hv.LineSection.root(state,pos);
        return state.is(NucleoLab.STATION_TOP.get())?pos.below():pos;
    }
    private static BlockPos link(BlockEntity be) {
        if(be instanceof HallConsole hall)return hall.linkedFacility();
        if(be instanceof PlantReactorControllerBlockEntity reactor)return reactor.linkedFacility();
        return null;
    }
    /** A signal lead and an auxiliary actuator are not a second way into a locked core. */
    private static BlockPos controlled(BlockEntity be) {
        if(be instanceof com.nucleolab.ic.ControlRoomConsoleBlockEntity room)return room.linkedFacility();
        if(be instanceof com.nucleolab.ic.RpsVotingCabinetBlockEntity rps)return rps.linkedFacility();
        if(be instanceof com.nucleolab.ic.AutoCrdmControllerBlockEntity pid)return pid.linkedReactor();
        return link(be);
    }
    public static boolean waiting(ServerLevel l,BlockPos pos){
        for(int i=0;i<3 && pos!=null;i++){
            if(!l.isLoaded(pos))return true;
            var be=l.getBlockEntity(pos);
            if(be instanceof com.nucleolab.ic.ControlRoomConsoleBlockEntity
                    || be instanceof com.nucleolab.ic.AutoCrdmControllerBlockEntity
                    || be instanceof com.nucleolab.ic.RpsVotingCabinetBlockEntity){
                pos=controlled(be);
                continue;
            }
            return be instanceof com.nucleolab.facility.Instrument station && station.asleep()
                    || be instanceof com.nucleolab.hv.LineEntity unit && unit.standby()
                    || be instanceof HallConsole h && h.standby()
                    || be instanceof PlantReactorControllerBlockEntity plant && plant.standby()
                    || be instanceof PoolReactorControllerBlockEntity pool && pool.standby()
                    || be instanceof com.nucleolab.fusionlab.FusionConsole fusion && fusion.standby()
                    || be instanceof com.nucleolab.fusion.TokamakControllerBlockEntity tokamak && tokamak.standby()
                    || be instanceof Inverter hub && hub.standby()
                    || be instanceof com.nucleolab.light.Feed panel && panel.standby()
                    || be instanceof com.nucleolab.climate.ClimateUnit climate && climate.standby();
        }
        return pos!=null;
    }
    static ResearchData.Lock lookup(ServerLevel l,BlockPos pos) {
        var data=ResearchData.get(l);
        var lock=data.at(l,pos);
        if(lock==null)return null;
        var host=BlockPos.of(lock.host());
        if(l.isLoaded(host)){
            var be=l.getBlockEntity(host);
            if(!equipment(be)||!lock.owner().equals(holder(be))){
                data.remove(lock);return null;
            }
        }
        return lock;
    }
    static ResearchData.Lock effective(ServerLevel l,BlockPos pos) {
        var lock=lookup(l,pos);
        if(lock!=null||!l.isLoaded(pos))return lock;
        var remote=controlled(l.getBlockEntity(pos));
        if(remote==null)return null;
        var target=lookup(l,remote);
        if(target!=null||!l.isLoaded(remote))return target;
        var core=link(l.getBlockEntity(remote));
        return core==null?null:lookup(l,core);
    }
    public static View inspect(ServerPlayer p,BlockPos origin){
        var l=p.serverLevel();
        var pos=base(l,origin);
        var info=effective(l,pos);
        if(info!=null)return describe(p,info.policy(),info.owner(),info.label());
        var be=l.isLoaded(pos)?l.getBlockEntity(pos):null;
        return describe(p,AccessPolicy.PUBLIC,equipment(be)?holder(be):null,equipment(be)?be.getPersistentData().getString(LABEL):"");
    }
    public static Right right(ServerPlayer p,BlockPos origin){
        var l=p.serverLevel();
        var pos=base(l,origin);
        var result=Right.WRITE;
        // SCADA -> remote desk -> physical reactor. Both local and target ACLs apply.
        for(int i=0;i<3 && pos!=null;i++){
            var lock=lookup(l,pos);
            if(lock!=null){
                var r=lock.policy().right(lock.owner(),p.getUUID(),
                        ResearchData.get(l).roster.together(lock.owner(),p.getUUID()),operator(p));
                if(r==Right.HIDDEN)return r;
                if(r==Right.READ)result=r;
            }
            if(!l.isLoaded(pos))break;
            pos=controlled(l.getBlockEntity(pos));
        }
        return result;
    }
    /** For anonymous external ports, never inherit the authority of a nearby player. */
    public static boolean exposed(BlockEntity be){
        if(be.isRemoved())return false;
        if(!(be.getLevel() instanceof ServerLevel l))return true;
        var p=be.getBlockPos();
        return l.isLoaded(p) && l.getBlockEntity(p)==be && effective(l,p)==null
                && !com.nucleolab.command.PlannedPlacement.reserved(l,p);
    }
    public static boolean mayConnect(BlockEntity actor,BlockPos pos){
        if(!(actor.getLevel() instanceof ServerLevel l)||!l.isLoaded(pos))return false;
        return permits(l,effective(l,pos),actor);
    }
    /** Producers can also push FE themselves. Apply the same rule on this path
     * as on a cached public extraction port. A locked source may feed a peer
     * owned by its operator, or a teammate in visitor mode. */
    public static boolean maySupply(BlockEntity source,BlockPos receiver) {
        if(!(source.getLevel() instanceof ServerLevel l)||!l.isLoaded(receiver))return false;
        var lock=effective(l,source.getBlockPos());
        return lock==null || permits(l,lock,l.getBlockEntity(receiver));
    }
    private static boolean permits(ServerLevel level,ResearchData.Lock lock,BlockEntity actor) {
        if(lock==null)return true;
        if(!equipment(actor) || actor.isRemoved())return false;
        var id=holder(actor);
        return id!=null && lock.policy().right(lock.owner(),id,
                ResearchData.get(level).roster.together(lock.owner(),id),false)==Right.WRITE;
    }
    public static boolean view(Player p,BlockEntity be){
        return !(p instanceof ServerPlayer user) || (user.isAlive() && !user.isRemoved() && be!=null && be.getLevel()==user.level()
                && !be.isRemoved() && right(user,be.getBlockPos())!=Right.HIDDEN);
    }
    public static boolean write(Player p,BlockEntity be){
        return !(p instanceof ServerPlayer user) || be!=null && be.getLevel()==p.level() && !be.isRemoved()
                && write(user,be.getBlockPos());
    }
    public static boolean write(ServerPlayer p,BlockPos pos) {
        var l=p.serverLevel();
        if(!p.isAlive() || p.isSpectator() || !allow(p,right(p,pos)))return false;
        for(int i=0;i<3 && pos!=null;i++){
            if(!l.isLoaded(pos)){p.displayClientMessage(text("standby"),true);return false;}
            if(!l.mayInteract(p,pos))return false;
            pos=controlled(l.getBlockEntity(pos));
        }
        return true;
    }
    static boolean allow(ServerPlayer p,Right right){
        if(right==Right.WRITE)return true;
        p.displayClientMessage(text(right==Right.READ?"access.read":"access.private"),true);
        return false;
    }
    public static boolean ride(ServerPlayer p,Rover rover,boolean tell){return rideVehicle(p,rover,tell);}
    public static boolean ride(ServerPlayer p,com.nucleolab.ocean.Icebreaker rover,boolean tell){return rideVehicle(p,rover,tell);}
    private static boolean rideVehicle(ServerPlayer p,net.minecraft.world.entity.Entity rover,boolean tell){
        if(rover.level()!=p.level()||!p.serverLevel().mayInteract(p,rover.blockPosition()))return false;
        var r=inspectVehicle(p,rover).right();
        return tell?allow(p,r):r==Right.WRITE;
    }
    public static boolean protectedVehicle(Rover r){return secured(r);}
    public static boolean protectedVehicle(com.nucleolab.ocean.Icebreaker r){return secured(r);}
    private static boolean secured(net.minecraft.world.entity.Entity r){return vehicleMode(r.getPersistentData())!=AccessPolicy.PUBLIC;}
    private static boolean mayKey(ServerPlayer p,UUID id){
        if(!p.mayBuild()||p.isSpectator())return false;
        if(operator(p)||p.getUUID().equals(id))return true;
        if(id==null && (p.server.isSingleplayerOwner(p.getGameProfile())||Operations.claimUnowned.getAsBoolean()))return true;
        p.displayClientMessage(text(id==null?"access.legacy":"access.owner"),true);
        return false;
    }
    public static boolean key(ServerPlayer p,Rover rover){return keyVehicle(p,rover);}
    public static boolean key(ServerPlayer p,com.nucleolab.ocean.Icebreaker rover){return keyVehicle(p,rover);}
    private static boolean keyVehicle(ServerPlayer p,net.minecraft.world.entity.Entity rover){
        if(!p.serverLevel().mayInteract(p,rover.blockPosition())||rover.level()!=p.level())return false;
        var tag=rover.getPersistentData();
        if(p.isShiftKeyDown()){
            if(!mayKey(p,owner(tag)))return false;
            placedVehicle(rover,p);
            tag.putString(MODE,vehicleMode(tag).next().name());
        }
        p.displayClientMessage(inspectVehicle(p,rover).details(),true);return true;
    }
    public static boolean key(ServerPlayer p,BlockPos origin){
        var l=p.serverLevel();
        var pos=base(l,origin);
        if(!l.isLoaded(pos)||!l.mayInteract(p,pos))return false;
        if(!p.isShiftKeyDown()){
            p.displayClientMessage(inspect(p,pos).details(),true);return true;
        }
        var local=l.getBlockEntity(pos);
        var target=link(local);
        if(target!=null){
            if(!l.isLoaded(target)||!l.mayInteract(p,target)) {
                p.displayClientMessage(text("standby"),true);return false;
            }
            pos=target;
        }
        var be=l.getBlockEntity(pos);
        var old=lookup(l,pos);
        if(old!=null && old.host()!=pos.asLong()){
            p.displayClientMessage(text("access.conflict"),true);return false;
        }
        if(!equipment(be)){
            p.displayClientMessage(text("access.missing"),true);return false;
        }
        if(!mayKey(p,holder(be)))return false;
        placed(be,p);
        var policy=old==null?AccessPolicy.TEAM_VISITOR_READONLY:old.policy().next();
        var coverage=policy==AccessPolicy.PUBLIC?new Coverage(new long[0],true):survey(l,be);
        // A partial survey cannot replace a saved lock. In particular a loaded
        // spur may run through an unloaded chunk and return on the other side.
        if(!coverage.complete() || policy!=AccessPolicy.PUBLIC && old!=null
                && Arrays.stream(old.members()).anyMatch(cell->!l.isLoaded(BlockPos.of(cell)))){
            p.displayClientMessage(text("standby"),true);
            return false;
        }
        var next=new ResearchData.Lock(ResearchData.dimension(l),pos.asLong(),holder(be),
                be.getPersistentData().getString(LABEL),policy,coverage.members());
        if(!operator(p) && policy!=AccessPolicy.PUBLIC && (be instanceof Inverter || be instanceof com.nucleolab.expedition.KiloDock
                || be instanceof com.nucleolab.facility.Instrument)){
            // A board placed beside another player's independent rack is not a claim on that rack.
            for(long member:next.members()){
                var pt=BlockPos.of(member);
                if(!l.isLoaded(pt))continue;
                var device=l.getBlockEntity(pt);
                if(!(be instanceof com.nucleolab.expedition.KiloDock || be instanceof com.nucleolab.facility.Instrument
                        || device instanceof Frame || device instanceof Branch))continue;
                if(!equipment(device))continue;
                var owner=holder(device);
                if(owner!=null && !owner.equals(p.getUUID()) && !ResearchData.get(l).roster.together(owner,p.getUUID())){
                    p.displayClientMessage(text("access.conflict"),true);return false;
                }
            }
        }
        if(!ResearchData.get(l).update(old,next)){
            p.displayClientMessage(text("access.conflict"),true);return false;
        }
        p.displayClientMessage(inspect(p,pos).details(),true);
        return true;
    }
    /** Early team locks covered only the classroom panel. Expand such a lock
     * on the first full inspection. Never seize a conflicting independent lock. */
    public static void restoreRing(ServerLevel world,com.nucleolab.fusion.TokamakControllerBlockEntity ring) {
        if(holder(ring)==null || ring.isRemoved())return;
        var data=ResearchData.get(world);
        var pos=ring.getBlockPos();
        var old=data.at(world,pos);
        if(old==null || old.host()!=pos.asLong() || old.members().length!=0 || !old.owner().equals(holder(ring)))return;
        var coverage=survey(world,ring);
        if(coverage.complete())data.update(old,new ResearchData.Lock(old.world(),old.host(),old.owner(),
                old.label(),old.policy(),coverage.members()));
    }

    private record Coverage(long[] members,boolean complete) {}
    static long[] members(ServerLevel l,BlockEntity be){return survey(l,be).members();}
    private static Coverage survey(ServerLevel l,BlockEntity be){
        boolean complete=true;
        var set=new LongOpenHashSet();
        var p=be.getBlockPos();
        java.util.function.Consumer<BlockPos> mark=pt->set.add(pt.asLong());
        if(be instanceof com.nucleolab.facility.Instrument lab)complete=lab.protect(l,mark);
        if(be instanceof com.nucleolab.expedition.KiloDock dock){
            var map=new java.util.LinkedHashMap<BlockPos,net.minecraft.world.level.block.state.BlockState>();
            var plan=com.nucleolab.expedition.DockPlan.of(dock.getBlockState().getValue(
                    net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).getOpposite());
            if(!plan.inspect(l,p).complete())return new Coverage(new long[0],false);
            plan.draw(p,map);
            map.keySet().forEach(mark);
        }
        if(be instanceof com.nucleolab.hv.LineEntity unit){
            for(var cell:com.nucleolab.hv.LineShape.cells(unit.kind())){
                var part=p.offset(cell.delta(unit.front()));
                if(!l.isLoaded(part))complete=false;
                mark.accept(part);
            }
        }
        if(be instanceof HallConsole hall)hall.interlocks(mark);
        if(be instanceof PlantReactorControllerBlockEntity plant)plant.interlocks(mark);
        if(be instanceof com.nucleolab.fusionlab.FusionConsole fusion && fusion.installation()!=null)
            fusion.installation().parts().forEach(x->mark.accept(x.pos()));
        if(be instanceof com.nucleolab.fusion.TokamakControllerBlockEntity ring)
            complete=com.nucleolab.fusion.TokamakStructure.protectedCells(l,p,ring.front(),mark);
        if(be instanceof PoolReactorControllerBlockEntity panel) {
            if(GalleryPool.large(l,p)){
                for(var part:GalleryPool.parts())mark.accept(GalleryPool.at(p,panel.front(),part.x(),part.y(),part.z()));
                mark.accept(p.below());
            }else{
                var pool=panel.inspect();
                complete=pool.fault()!=PoolStructure.Fault.UNLOADED;
                var n=pool.size();
                for(int x=0;x<n;x++)for(int y=0;y<n;y++)for(int z=0;z<n;z++)
                    mark.accept(PoolStructure.at(p,panel.front(),n,x,y,z));
            }
        }
        if(be instanceof Inverter) {
            var slot=p.relative(be.getBlockState().getValue(GridBlock.FACE).getCounterClockWise());
            complete=l.isLoaded(slot);
            mark.accept(slot);
            var paths=new ArrayDeque<BlockPos>();paths.add(p.above());
            while(!paths.isEmpty()&&set.size()<160){
                var trunk=paths.removeFirst();
                if(!l.isLoaded(trunk)){complete=false;continue;}
                if(!l.getBlockState(trunk).is(Grid.BUS.get())||!set.add(trunk.asLong()))continue;
                if(l.getBlockState(trunk.below()).is(Grid.TAP.get()))mark.accept(trunk.below());
                for(var dir:net.minecraft.core.Direction.values())paths.add(trunk.relative(dir));
            }
            if(!paths.isEmpty())complete=false;
        }
        set.remove(p.asLong());
        return new Coverage(set.toLongArray(),complete);
    }
}
