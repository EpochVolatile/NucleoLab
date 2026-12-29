package com.nucleolab.frontier;

import com.nucleolab.accelerator.ClinicalBatch;
import com.nucleolab.accelerator.TandemLinacBlockEntity;
import com.nucleolab.physics.megascience.SpallationSourceSimulator;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.quantumbio.NuclearMriBlockEntity;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.machine.ArcSection;
import com.nucleolab.machine.ClinicMeshes.Unit;
import net.minecraft.world.level.block.state.BlockState;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

/** State local to the working console. The courtyard has no copy of a sample or signal. */
final class FacilityPanel {
    static final int PET=1,MRI=2,CAMERA=3,GANTRY=4,INJECT=5,RING=6,VAULT=7,TOF=8,
            LIGHT=9,DOME=10,CASK=11;
    final int type;
    private final HallConsole owner;
    private final Direction f;
    private final ServerLevel level;
    private int setting,alarm,a,b,c;
    private long fill;
    private BlockPos reactor;
    private Map<BlockPos,BlockState> home, engaged;

    FacilityPanel(HallConsole owner,ServerLevel level,Direction f,int type,CompoundTag old) {
        this.owner=owner; this.f=f; this.level=level; this.type=type;
        if(owner.clinicalFloor()) {
            Unit unit=switch(type) {
                case PET -> Unit.PET;
                case MRI -> Unit.MRI;
                case CAMERA -> Unit.SPECT;
                default -> Unit.PROTON;
            };
            home=project(unit,0);
            engaged=type==PET||type==CAMERA?project(unit,1):home;
        }
        if(old==null || old.isEmpty()) {
            if(type==PET||type==CAMERA||type==CASK) {
                if(home!=null) {
                    if(check(engaged)==null)setting=1;
                } else if(head(1).entrySet().stream().allMatch(e->level.isLoaded(e.getKey())&&level.getBlockState(e.getKey()).is(e.getValue())))
                    setting=1;
            }
        } else {
            setting=old.getInt("Mode"); fill=old.getLong("Fill"); c=old.getInt("Lot");
            if(old.contains("Plant"))reactor=BlockPos.of(old.getLong("Plant"));
        }
    }
    CompoundTag save() {
        var n=new CompoundTag();
        n.putInt("Mode",setting); n.putLong("Fill",fill); n.putInt("Lot",c);
        if(reactor!=null)n.putLong("Plant",reactor.asLong());
        return n;
    }
    int value(int index) {
        return switch(index) {
            case 7 -> type;
            case 8 -> setting;
            case 9 -> a;
            case 10 -> b;
            case 11 -> c;
            case 12 -> alarm;
            default -> 0;
        };
    }
    private BlockPos at(int x,int y,int z) {
        return owner.getBlockPos().relative(f,z).relative(f.getClockWise(),x).above(y);
    }
    private void light(int x,int y,int z,boolean on) {
        var p=at(x,y,z);
        if(!level.isLoaded(p))return;
        var s=level.getBlockState(p);
        if((s.is(WAXED_EXPOSED_COPPER_BULB)||s.is(WAXED_WEATHERED_COPPER_BULB)) && s.getValue(BlockStateProperties.LIT)!=on)
            level.setBlock(p,s.setValue(BlockStateProperties.LIT,on),18);
    }
    void signal(boolean on) {
        switch(type) {
            case PET -> {
                for(int z=4;z<=12;z+=2) light(home==null?0:-1,home==null?0:-1,z,on);
            }
            case GANTRY -> {
                light(0,home==null?0:4,3,setting>=1);
                int quadrant=on?(int)(level.getGameTime()/20%4):-1;
                for(int i=0;i<4;i++)light(i==1?5:i==3?-5:0,i==0?11:i==2?1:6,5,i==quadrant);
            }
            case INJECT -> light(-3,1,0,on);
            case RING -> light(-3,1,0,on);
            case VAULT -> light(5,4,7,on && c!=0);
            case LIGHT -> {
                light(-69,2,45,on && setting==0);
                light(69,2,45,on && setting==1);
            }
            case CASK -> light(3,4,3,setting!=0);
        }
    }
    void reset() {
        if(type==GANTRY) setting=0;
        if(type==CASK)c=0;
        if(type==VAULT)c=0;
    }
    void record(ClinicalBatch batch) {
        c=Integer.parseInt(batch.id().toString().substring(0,7),16);
    }
    boolean bind(BlockPos pos) {
        if(type!=DOME || pos.distSqr(owner.getBlockPos())>96*96 || !level.isLoaded(pos)
                || !(level.getBlockEntity(pos) instanceof PlantReactorControllerBlockEntity plant)
                || plant.reference()==null || plant.remotePanel()!=null)return false;
        reactor=pos;
        owner.setChanged();
        return true;
    }

    private Map<BlockPos,Block> head(int angle) {
        if(type==PET)return Map.of(at(1,2,angle==0?6:8),LIGHT_BLUE_STAINED_GLASS);
        if(type==CASK)return Map.of(at(2+angle,4,3),WAXED_EXPOSED_COPPER_BULB,
                at(2+angle,5,3),CHAIN,at(2+angle,6,3),CHAIN);
        Map<BlockPos,Block> cells=new LinkedHashMap<>();
        for(int x=1;x<=2;x++) for(int y=3;y<=5;y++) for(int z=8;z<=9;z++)
            cells.put(angle==0?at(x,y-1,z-3):at(y-4,x+4,z-3),
                    x==1?WAXED_COPPER_GRATE:RadiationContent.LEAD.get());
        return cells;
    }

    private Map<BlockPos,BlockState> project(Unit unit,int pose) {
        var result=new LinkedHashMap<BlockPos,BlockState>();
        ClinicalRooms.equipment(unit,pose).forEach((p,s)->result.put(at(p.getX(),p.getY()-1,p.getZ()-3),
                s.setValue(ArcSection.FACE,f)));
        return result;
    }

    private HallAssembly.Fault check(Map<BlockPos,BlockState> pose) {
        for(var e:pose.entrySet())
            if(!level.isLoaded(e.getKey())||level.getBlockState(e.getKey())!=e.getValue())
                return missing(e.getKey(),e.getValue().getBlock());
        return null;
    }

    private boolean move(ServerPlayer player) {
        var from=setting==0?home:engaged;
        var to=setting==0?engaged:home;
        if(check(from)!=null)return false;
        var edits=new LinkedHashMap<BlockPos,BlockState>();
        for(var p:from.keySet())if(!to.containsKey(p))edits.put(p,AIR.defaultBlockState());
        for(var e:to.entrySet()) {
            var p=e.getKey();
            if(e.getValue()==from.get(p))continue;
            if(!level.isLoaded(p)||(!from.containsKey(p)&&!level.isEmptyBlock(p)))return false;
            for(var box:e.getValue().getCollisionShape(level,p).toAabbs())
                if(!level.isUnobstructed(null,net.minecraft.world.phys.shapes.Shapes.create(box.move(p))))return false;
            edits.put(p,e.getValue());
        }
        for(var p:edits.keySet())if(!level.mayInteract(player,p))return false;
        edits.forEach((p,s)->level.setBlock(p,s,18));
        setting=1-setting;
        owner.setChanged();
        return true;
    }

    boolean change(ServerPlayer player) {
        switch(type) {
            case CAMERA,CASK,PET -> {
                if(home!=null)return move(player);
                var next=head(1-setting);
                for(var p:next.keySet()) {
                    if(!level.isLoaded(p) || !level.getBlockState(p).isAir() || !level.mayInteract(player,p)
                            || !level.noCollision(new AABB(p)))return false;
                }
                var previous=head(setting);
                for(var p:previous.keySet())if(!level.mayInteract(player,p))return false;
                previous.keySet().forEach(p->level.setBlock(p,AIR.defaultBlockState(),18));
                next.forEach((p,b)->level.setBlock(p,b.defaultBlockState(),18));
                setting=1-setting;
            }
            case GANTRY -> { if(alarm==10)return false; setting=(setting+1)%3; }
            case TOF,LIGHT -> setting=1-setting;
            case DOME -> { if(reactor==null)return false; reactor=null; }
            default -> { return false; }
        }
        owner.setChanged();
        return true;
    }

    private HallAssembly.Fault missing(BlockPos p,Block block) {
        return new HallAssembly.Fault(new HallAssembly.Member(p,block),!level.isLoaded(p));
    }

    private HallAssembly.Fault paths() {
        for(int branch=0;branch<=1;branch++) {
            int max=branch==0?16:27;
            for(int i=15;i<=max;i++) {
                var p=at(branch==0?i:0,4,46+(branch==0?0:i));
                if(!level.isLoaded(p))return missing(p,AMETHYST_BLOCK);
                var s=level.getBlockState(p);
                if(s.is(AMETHYST_BLOCK)) {
                    if(branch==setting) {
                        a=i;
                        double lambda=((com.nucleolab.megascience.SpallationSourceBlockEntity)owner)
                                .evaluate().peakTofWavelengthAngstrom();
                        b=(int)Math.round(SpallationSourceSimulator.flightUs(i,lambda));
                        c=lambda<=0?0:(int)Math.round(1e6*SpallationSourceSimulator.fractionalWidth(i,lambda,50));
                    }
                    break;
                }
                if(i==max || !s.is(TINTED_GLASS))return missing(p,i==max?AMETHYST_BLOCK:TINTED_GLASS);
            }
        }
        return null;
    }
    private boolean sealed(int x,int z) {
        for(int y=0;y<2;y++) {
            var s=level.getBlockState(at(x,y,z));
            // Vertical leaves close the passage. Horizontal leaves leave it open.
            if(!s.is(WAXED_COPPER_TRAPDOOR) || !s.getValue(BlockStateProperties.OPEN)
                    || s.getValue(BlockStateProperties.HORIZONTAL_FACING)!=f)return false;
        }
        return true;
    }

    private boolean metal() {
        var room=AABB.encapsulatingFullBlocks(at(-6,0,5),at(5,5,15));
        for(var p:level.players()) {
            if(!room.intersects(p.getBoundingBox())||p.isSpectator())continue;
            var inv=p.getInventory();
            for(int i=0;i<inv.getContainerSize();i++) {
                var stack=inv.getItem(i);
                if(stack.is(Items.IRON_BLOCK)||stack.is(Items.IRON_INGOT)||stack.is(Items.IRON_PICKAXE)
                        ||stack.is(Items.IRON_SWORD)||stack.is(Items.IRON_CHESTPLATE)||stack.is(Items.IRON_HELMET)
                        ||stack.is(Items.IRON_BOOTS)||stack.is(Items.IRON_LEGGINGS))return true;
            }
        }
        return false;
    }

    HallAssembly.Fault inspect() {
        var dependency=switch(type) {
            case DOME -> reactor;
            case GANTRY -> at(-4,0,1);
            case MRI -> at(-5,0,3);
            case RING -> at(0,0,-5);
            default -> null;
        };
        if(dependency!=null && !level.isLoaded(dependency)) return missing(dependency,AIR);
        if(type==DOME && reactor!=null && level.getBlockEntity(reactor) instanceof PlantReactorControllerBlockEntity plant
                && plant.standby())return new HallAssembly.Fault(new HallAssembly.Member(reactor,AIR),true);
        if(home!=null) {
            var fault=check(setting==0?home:engaged);
            if(fault!=null)return fault;
        } else if(type==PET||type==CAMERA||type==CASK)for(var e:head(setting).entrySet())
            if(!level.isLoaded(e.getKey())||!level.getBlockState(e.getKey()).is(e.getValue()))
                return missing(e.getKey(),e.getValue());
        alarm=0;
        switch(type) {
            case TOF -> { return paths(); }
            case CAMERA,PET -> {

                alarm=4; a=0; b=0; c=0;
                for(int i=0;i<2;i++) {
                    var item=owner.inventory().getStackInSlot(i);
                    var lot=ClinicalBatch.read(item);
                    if(lot!=null && lot.matches(item) && lot.stage()==ClinicalBatch.CHECKED
                            && lot.isotope().equals(type==PET?"f18":"tc99m") && lot.activity(level.getGameTime())>=.01) {
                        a=(int)Math.round(100*lot.activity(level.getGameTime()));
                        b=(int)((level.getGameTime()-lot.epoch())/20);
                        alarm=0;record(lot);
                        if(home==null && type==PET && setting==0 && !level.isEmptyBlock(at(1,2,8)))alarm=11;
                        break;
                    }
                }
            }
            case MRI -> {
                alarm=((NuclearMriBlockEntity)owner).interlock();
                if(!sealed(-5,3))alarm=2;
                if(alarm==0 && metal())alarm=3;
            }
            case GANTRY -> {
                if(!sealed(-4,1)) { alarm=10;setting=0; }
                else if(setting<2)alarm=5+setting;
            }
            case RING -> {
                var p=at(0,0,-5);
                if(level.isLoaded(p) && level.getBlockEntity(p) instanceof TandemLinacBlockEntity linac
                        && linac.linacMode() && ((HallConsole)linac).verifyLive()) {
                    a=(int)Math.round(linac.evaluateLinac().outputEnergyMeV());
                    b=linac.inventory().getStackInSlot(0).getCount()*10;
                } else { alarm=7;a=0;b=0; }
            }
            case INJECT -> {
                var linac=(TandemLinacBlockEntity)owner;
                a=linac.linacMode()?(int)Math.round(linac.evaluateLinac().outputEnergyMeV()):0;
                b=owner.running()?linac.inventory().getStackInSlot(0).getCount()*10:0;
            }
            case VAULT -> {
                var machine=(com.nucleolab.engfrontier.MedicalCyclotronBlockEntity)owner;
                a=machine.target().ordinal();
                b=owner.inventory().getStackInSlot(0).isEmpty()?0:1;
                if(b!=0 && !machine.acceptsTarget())alarm=12;
            }
            case LIGHT -> {
                // Demonstration lifetime, shortened simulation clock. Current decays after injection.
                a=owner.running()?(int)Math.round(10*com.nucleolab.physics.megascience.SynchrotronLightSimulator.storedCurrentMa(level.getGameTime()-fill)):0;
                b=1200;
            }
            case DOME -> {
                a=0;b=0;
                if(reactor!=null) {
                    if(level.isLoaded(reactor) && level.getBlockEntity(reactor) instanceof PlantReactorControllerBlockEntity plant
                            && plant.reference()!=null && plant.remotePanel()==null && plant.isRunning() && plant.fault()==null) {
                        a=1;b=(int)Math.round(plant.liveThermalPowerMW());
                    } else alarm=8;
                }
            }
            case CASK -> { if(setting==0)alarm=9; }
        }
        return null;
    }
    boolean permitted() { return alarm==0; }
    void completed() {
        if(type==LIGHT)fill=level.getGameTime();
        if(type==CASK && !owner.inventory().getStackInSlot(2).isEmpty()) {
            var product=owner.inventory().getStackInSlot(2);
            c=1+level.random.nextInt(99999999);
            product.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
                    net.minecraft.network.chat.Component.translatable("facility.nucleolab.cask",product.getItem().getDescription(),c));
        }
    }
}
