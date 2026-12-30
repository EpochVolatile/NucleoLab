package com.nucleolab.engineering;

import com.nucleolab.command.PlannedPlacement;
import com.nucleolab.grid.*;
import com.nucleolab.guide.*;
import com.nucleolab.guide.Survey.Cell;
import com.nucleolab.physics.engineering.SiteWork;
import com.nucleolab.team.Access;
import com.nucleolab.team.AccessPolicy.Right;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.AABB;

/** Persist the work order, never a copy of a campus. On reload walk the real
 * world again so a paid block cannot be charged twice. No construction tickets. */
public final class Project {
    private record Task(Cell root,List<Cell> cells) {}
    private record Schedule(List<Task> ordinary,List<Task> precision) {}
    public final UUID supervisor, engineer;
    public final String drawing;
    public final BlockPos origin;
    public final Direction direction;
    private Survey plan;
    private Schedule schedule;
    private int stage, cursor, seen, paid, tier;
    private boolean certified;

    Project(UUID supervisor,UUID engineer,String drawing,BlockPos origin,Direction direction){
        this.supervisor=supervisor;
        this.engineer=engineer;
        this.drawing=drawing;
        this.origin=origin.immutable();
        this.direction=direction;
    }
    void save(CompoundTag tag) {
        tag.putUUID("Client",supervisor);
        if(engineer!=null)tag.putUUID("Engineer",engineer);
        tag.putString("Drawing",drawing);
        tag.putLong("Origin",origin.asLong());
        tag.putString("Direction",direction.getName());
        tag.putInt("Paid",paid);
        tag.putBoolean("Certified",certified);
    }
    static Project read(CompoundTag tag) {
        if(!tag.hasUUID("Client") || !tag.contains("Origin"))return null;
        var facing=Direction.byName(tag.getString("Direction"));
        String key=tag.getString("Drawing");
        if(facing==null || !facing.getAxis().isHorizontal()
                || ConstructionBook.ALL.stream().noneMatch(s->s.key().equals(key)))return null;
        var p=new Project(tag.getUUID("Client"),tag.hasUUID("Engineer")?tag.getUUID("Engineer"):null,
                key,BlockPos.of(tag.getLong("Origin")),facing);
        p.paid=Math.max(0,tag.getInt("Paid"));
        p.certified=tag.getBoolean("Certified");
        return p;
    }
    public int tier(){prepare();return tier;}
    public int installed(){return paid;}
    public int surveyed(){return seen;}
    public int total(){return plan==null?0:plan.total;}
    public int phase(){return stage;}
    boolean qualifies(){
        prepare();
        if(!com.nucleolab.team.Progression.repair.getAsBoolean())return true;
        return !drawing.startsWith("install_") && tier>0 && certified && paid>=plan.total && plan.total>=5;
    }
    private void prepare(){
        if(schedule!=null)return;
        var sheet=ConstructionBook.get(drawing);
        plan=sheet.layout(direction);
        tier=Precision.tier(sheet,plan);
        schedule=compile(plan,origin);
    }
    /** Assign the free sections of a kit to its actual paid root, regardless of
     * the order in which the artist happened to draw the model. */
    private static Schedule compile(Survey plan,BlockPos origin){
        Map<BlockPos,List<Cell>> parts=new HashMap<>();
        for(Cell c:plan.cells)if(!c.clear()&&c.quantity()==0){
            var root=Installation.parent(c);
            var owner=plan.at(root);
            if(owner==null||owner.quantity()==0)throw new IllegalArgumentException("Unowned assembly "+c);
            parts.computeIfAbsent(root,k->new ArrayList<>()).add(c);
        }
        List<Task> ordinary=new ArrayList<>(),precision=new ArrayList<>();
        for(Cell c:plan.cells){
            if(!c.clear()&&c.quantity()==0)continue;
            var list=parts.get(c.pos());
            if(list!=null)list.addFirst(c);
            var t=new Task(c,list==null?List.of(c):list);
            (Precision.tier(c.state().getBlock())>0?precision:ordinary).add(t);
        }
        // Walk successive columns in opposite directions, each chunk bottom-up.
        if(plan.width>48 || plan.depth>48){
            Comparator<Task> path=Comparator.comparingLong(task->{
                var p=origin.offset(task.root.pos());
                long x=p.getX()>>4,z=p.getZ()>>4;
                return (z<<32)+((z&1)==0?x:-x);
            });
            ordinary.sort(path);
            precision.sort(path);
        }
        return new Schedule(ordinary,precision);
    }
    public static int accountable(Survey plan){
        var s=compile(plan,BlockPos.ZERO);
        return s.ordinary.stream().mapToInt(t->t.cells.size()).sum()+s.precision.stream().mapToInt(t->t.cells.size()).sum();
    }

    private enum Check { PRESENT, EMPTY, WAIT }
    private Check check(Works gun,ServerPlayer player,Task task){
        var l=player.serverLevel();
        int present=0;
        for(var c:task.cells){
            var pos=origin.offset(c.pos());
            if(!l.isInWorldBounds(pos)||!l.getWorldBorder().isWithinBounds(pos)){
                gun.hold("bounds",pos,null);return Check.WAIT;
            }
            if(!l.isLoaded(pos)){gun.hold("chunk",pos,null);return Check.WAIT;}
            var actual=l.getBlockState(pos);
            if(Survey.matches(c.state(),actual)){present++;continue;}
            if(!Installation.vacant(c,actual) || c.clear() || l.getBlockEntity(pos)!=null){
                gun.hold("occupied",pos,c.item());return Check.WAIT;
            }
            if(!l.mayInteract(player,pos) || Access.right(player,pos)!=Right.WRITE
                    || PlannedPlacement.reserved(l,pos)){
                gun.hold("locked",pos,null);return Check.WAIT;
            }
            if(c.item()==Items.WATER_BUCKET && l.dimensionType().ultraWarm()){
                gun.hold("dry",pos,null);return Check.WAIT;
            }
            if(c.state().getBlock() instanceof AnchorBlock && !AnchorBook.get(player.server).space(l,player.getUUID())){
                gun.hold("quota",pos,null);return Check.WAIT;
            }
            if(!l.isUnobstructed(null,c.state().getCollisionShape(l,pos).move(pos.getX(),pos.getY(),pos.getZ()))
                    || !l.getEntitiesOfClass(LivingEntity.class,new AABB(pos),e->e.isAlive()&&!e.isSpectator()).isEmpty()){
                gun.hold("people",pos,null);return Check.WAIT;
            }
        }
        if(present==task.cells.size())return Check.PRESENT;
        if(present==0)return Check.EMPTY;
        gun.hold("partial",origin.offset(task.root.pos()),task.root.item());
        return Check.WAIT;
    }

    /** Re-inspect structural members before signing any precision unit. HEPS
     * spans several view distances. A pause at one hutch does not invalidate
     * other signed hutches. Finished installations retain their own interlocks. */
    void advance(Works gun,ServerPlayer player,int budget){
        prepare();
        if(!Precision.permitted(player,this)){gun.hold("locked",origin,null);return;}
        int inspected=0;
        var stock=gun.materials(player);
        while(inspected++<384){
            var list=stage<2?schedule.ordinary:schedule.precision;
            if(cursor>=list.size()){
                if(stage<2){stage++;cursor=0;if(stage==1)seen=0;continue;}
                if(paid==0){gun.finish(player,false);return;}
                if(!certified){
                    if(gun.charge()<SiteWork.CALIBRATION_FE){gun.hold("power",null,null);return;}
                    gun.spend(SiteWork.CALIBRATION_FE);
                    gun.sign(player,origin,null,paid);
                }
                gun.finish(player,true);
                return;
            }
            if(budget<=0)break;
            var task=list.get(cursor);
            var target=origin.offset(task.root.pos());
            var status=check(gun,player,task);
            if(status==Check.WAIT)return;
            if(status==Check.EMPTY){
                // A site may span multiple chunks. Commission each precision assembly
                // in its own paid operation, even if the next hutch is asleep.
                if(stage==2&&drawing.startsWith("commission_")){
                    for(var support:schedule.ordinary)if(check(gun,player,support)!=Check.PRESENT){
                        gun.hold("partial",origin.offset(support.root.pos()),support.root.item());return;
                    }
                }
                int cost=SiteWork.UNIT_FE*task.cells.size()+(stage==2?SiteWork.CALIBRATION_FE:0);
                if(gun.charge()<cost){gun.hold("power",target,null);return;}
                var bill=new Stores.Bill(stock);
                if(!bill.cover(task.root)){
                    gun.hold("supply",target,task.root.item());return;
                }
                if(!bill.lockDuring(()->Installation.assemble(gun,player,origin,task.cells,engineer,drawing,bill))){
                    gun.hold("veto",target,null);return;
                }
                paid+=task.cells.size();
                gun.spend(cost);
                if(stage==2){
                    gun.sign(player,target,task.root.item(),task.cells.size());
                    certified=true;
                }
                gun.shoot(target);
                budget-=task.cells.size();
            }
            if(!task.root.clear())seen+=task.cells.size();
            cursor++;
        }
        gun.hold(stage==1?"inspect":"working",null,null);
    }
}
