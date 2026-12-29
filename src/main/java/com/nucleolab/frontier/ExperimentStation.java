package com.nucleolab.frontier;

import com.nucleolab.applied.IndustrialIrradiatorBlockEntity;
import com.nucleolab.cosmos.AntimatterTrapBlockEntity;
import com.nucleolab.engfrontier.DivertorPlasmaBlockEntity;
import com.nucleolab.engfrontier.MsrChemistryBlockEntity;
import com.nucleolab.grand20.DoubleBetaBlockEntity;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.history.AmsSpectrometerSimulator.AmsIsotope;
import com.nucleolab.physics.precision.SpecimenReadings;
import com.nucleolab.precision.NeutronOpticsBlockEntity;
import com.nucleolab.quantum.PenningTrapBlockEntity;
import com.nucleolab.quantumbio.RadiobiologyLabBlockEntity;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import static net.minecraft.world.level.block.Blocks.*;
import static com.nucleolab.engfrontier.EngFrontierContent.*;

/** State local to a physical instrument, shared by local and remote operators.
 * Samples leave in the same holder with a traceable measurement, never a second item. */
final class ExperimentStation {
    static final int[] DX={0,1,1,1,0,-1,-1,-1},DY={1,1,0,-1,-1,-1,0,1};
    private static final int[] STRINGS={-3,-1,1,3};
    static final int TRAP=21,WU=22,BOTTLE=23,ALPHA=24,CELLS=25,CLOCK=26,
            AMS=27,BUBBLE=28,SANS=29,GAMMA=30,TILE=31,SALT=32,GE=33;
    static int type(MonumentalKind k) {
        return switch(k) {
            case PENNING_TRAP_1TO1 -> TRAP;
            case WU_CRYOSTAT_1TO1 -> WU;
            case UCN_BOTTLE_1TO1 -> BOTTLE;
            case ALPHA_G_TOWER_1TO1 -> ALPHA;
            case RADIOBIOLOGY_LAB_1TO1 -> CELLS;
            case TH229_NUCLEAR_CLOCK_1TO1 -> CLOCK;
            case AMS_FACILITY_1TO1 -> AMS;
            case BUBBLE_CHAMBER_1TO1 -> BUBBLE;
            case NEUTRON_SANS_1TO1 -> SANS;
            case GAMMA_BUNKER_1TO1 -> GAMMA;
            case DIVERTOR_TESTBED_1TO1 -> TILE;
            case MSR_CHEMISTRY_LOOP_1TO1 -> SALT;
            case LEGEND_GE76_1TO1 -> GE;
            default -> 0;
        };
    }
    final int type;
    private final HallConsole owner;
    private final ServerLevel level;
    private final BlockPos origin;
    private final Direction facing;
    private int selection, event, lastKind, lastField, lastTemp;
    private long flash;
    private int a,b,c,alarm,mask;
    private boolean replay, unsafe;
    ExperimentStation(HallConsole owner,ServerLevel level,Direction facing,MonumentalKind kind,CompoundTag saved) {
        this.type=type(kind);
        this.owner=owner;
        this.level=level;
        this.facing=facing;
        origin=owner.getBlockPos().below().relative(facing,type==GAMMA?-2:-3);
        if(saved!=null) {
            selection=Math.floorMod(saved.getInt("Select"),type==AMS?8:type==SANS?3:2);
            event=saved.getInt("Event");lastKind=saved.getInt("Kind");
            lastField=saved.getInt("Field");lastTemp=saved.getInt("Temperature");
        }
    }
    CompoundTag save() {
        var tag=new CompoundTag();
        tag.putInt("Select",selection);
        if(type==BUBBLE){
            tag.putInt("Event",event);tag.putInt("Kind",lastKind);
            tag.putInt("Field",lastField);tag.putInt("Temperature",lastTemp);
        }
        return tag;
    }
    private BlockPos at(int x,int y,int z) {return origin.relative(facing,z).relative(facing.getClockWise(),x).above(y);}
    private ItemStack stack(int i){return owner.inventory().getStackInSlot(i);}
    boolean selectsOtherMethod(BlockPos desk) {
        return type==BOTTLE&&desk.equals((mode()&1)==0?at(9,1,5):at(-5,1,4));
    }
    private int mode(){return owner.setting(0);}
    private void lamp(int x,int y,int z,boolean on) {
        var pos=at(x,y,z);
        if(!level.isLoaded(pos))return;
        var state=level.getBlockState(pos);
        if(state.is(WAXED_EXPOSED_COPPER_BULB)&&state.getValue(BlockStateProperties.LIT)!=on)
            level.setBlock(pos,state.setValue(BlockStateProperties.LIT,on),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
    }

    static Map<BlockPos,Block> carriage(int x) {
        return Map.of(new BlockPos(x,2,10),AMETHYST_BLOCK,new BlockPos(x,3,10),TINTED_GLASS,
                new BlockPos(x,2,9),CYAN_CONCRETE,new BlockPos(x,3,9),SEA_LANTERN);
    }
    private BlockPos project(BlockPos p){return at(p.getX(),p.getY(),p.getZ());}
    private HallAssembly.Fault carriageFault(int x) {
        for(var entry:carriage(x).entrySet()){
            var p=project(entry.getKey());
            boolean unloaded=!level.isLoaded(p);
            if(unloaded||!level.getBlockState(p).is(entry.getValue()))
                return new HallAssembly.Fault(new HallAssembly.Member(p,entry.getValue()),unloaded);
        }
        return null;
    }
    private boolean slide(ServerPlayer player) {
        int from=4+4*selection,to=from==12?4:from+4;
        for(int x=Math.min(from,to);x<=Math.max(from,to);x++)for(var k:carriage(x).keySet()) {
            var p=project(k);
            if(!level.isLoaded(p)||!level.mayInteract(player,p)||x!=from&&!level.isEmptyBlock(p)
                    ||!level.noCollision(new AABB(p))&&x!=from
                    ||!level.getEntities((net.minecraft.world.entity.Entity)null,new AABB(p),e->!e.isSpectator()).isEmpty())return false;
        }
        if(carriageFault(from)!=null)return false;
        carriage(from).keySet().forEach(p->level.setBlock(project(p),AIR.defaultBlockState(),18));
        carriage(to).forEach((p,block)->level.setBlock(project(p),block.defaultBlockState(),18));
        selection=to/4-1;
        return true;
    }

    /** A measurement stays on the original stack. A replaced sample has its own identity. */
    private CompoundTag record() {
        var tag=stack(0).get(DataComponents.CUSTOM_DATA);
        return tag==null?new CompoundTag():tag.copyTag().getCompound("NucleoLabMeasurement");
    }
    private void write(String result,int value) {
        var item=stack(0).copy();
        var record=record();
        if(!record.hasUUID("Id"))record.putUUID("Id",UUID.randomUUID());
        if(type==TILE)record.putInt("Before",a);
        record.putInt("Station",type);record.putInt("Value",value);
        record.putString("Reading",result);record.putLong("Time",level.getGameTime());
        if(type==AMS){record.putInt("Wheel",selection+1);record.putString("Channel",isotope().id);}
        int id=number(record);
        CustomData.update(DataComponents.CUSTOM_DATA,item,t->t.put("NucleoLabMeasurement",record));
        var lore=item.getOrDefault(DataComponents.LORE,ItemLore.EMPTY);
        var entries=new java.util.ArrayList<>(lore.lines());
        int previous=record.contains("Line")?record.getInt("Line"):-1;
        var line=Component.translatable("lab.nucleolab.record",String.format(Locale.ROOT,"%06x",id),result);
        if(previous>=0&&previous<entries.size()&&entries.get(previous).getContents() instanceof
                net.minecraft.network.chat.contents.TranslatableContents t && t.getKey().equals("lab.nucleolab.record"))
            entries.set(previous,line);
        else if(entries.size()<256) {
            record.putInt("Line",entries.size());entries.add(line);
            CustomData.update(DataComponents.CUSTOM_DATA,item,t->t.put("NucleoLabMeasurement",record));
        }
        if(type==GE&&!item.has(DataComponents.CUSTOM_NAME))item.set(DataComponents.CUSTOM_NAME,Component.translatable("lab.nucleolab.string"));
        item.set(DataComponents.LORE,new ItemLore(List.copyOf(entries)));
        owner.inventory().setStackInSlot(0,item);
        c=id;
    }
    private static int number(CompoundTag n){return n.hasUUID("Id")?(int)(n.getUUID("Id").getMostSignificantBits()>>>40):0;}
    private AmsIsotope isotope(){return AmsIsotope.values()[owner.setting(1)];}
    private boolean compatible() {
        var s=stack(0);
        return LabMachine.acceptsSample(s,isotope().id)||switch(isotope()) {
            case C14_RADIOCARBON -> s.is(Items.CHARCOAL)||s.is(com.nucleolab.advancedeng.AdvancedEngContent.ANCIENT_FOSSIL_SPECIMEN.get());
            case AL26_SOLAR_CLOCK,BE10_QUARTZ -> s.is(Items.QUARTZ);
            case PU244_KILONOVA -> s.is(com.nucleolab.history.HistoryContent.GABON_URANINITE_CORE.get());
        };
    }
    private boolean material() {
        var item=stack(0);
        return switch(type) {
            case TRAP -> LabMachine.acceptsSample(item,"li11","sn132")
                    ||item.is(com.nucleolab.cosmos.CosmosContent.ANTIMATTER_CONTAINMENT_FLASK.get());
            case WU -> LabMachine.acceptsSample(item,"co60")&&stack(1).is(com.nucleolab.quantum.QuantumContent.CMN_CRYO_CRYSTAL.get());
            case BOTTLE -> item.is(Items.BLUE_ICE);
            case ALPHA -> item.is(com.nucleolab.cosmos.CosmosContent.ANTIMATTER_CONTAINMENT_FLASK.get());
            case CELLS -> item.is(Items.GLASS_BOTTLE)||LabMachine.acceptsSample(item,"c12");
            case CLOCK -> item.is(com.nucleolab.quantumbio.QuantumBioContent.TH229_CAF2_CRYSTAL.get());
            case AMS -> compatible();
            case BUBBLE -> item.is(com.nucleolab.frontier.FrontierContent.LIQUID_HYDROGEN_TANK.get());
            case SANS -> item.is(com.nucleolab.precision.PrecisionContent.NI58_SUPERMIRROR_WAFER.get())
                    && ((NeutronOpticsBlockEntity)owner).holder()!=null;
            case GAMMA -> item.is(switch(mode()){case 0->Items.APPLE;case 1->Items.GLASS_BOTTLE;default->Items.PAPER;});
            case TILE -> item.is(TUNGSTEN_MONOBLOCK_TILE.asItem());
            case SALT -> item.is(FLIBE_ENRICHED_SALT.get());
            case GE -> item.is(com.nucleolab.grand20.Grand20Content.ENRICHED_GE76_BOULE.get());
            default -> true;
        };
    }

    boolean startAllowed(){return accepted() && !(type==GAMMA && b>0 || type==TILE&&b>=100);}
    boolean accepted(){return alarm==0 && !unsafe;}
    int value(int i) {
        return switch(i) {
            case 7 -> type;
            case 8 -> type==BUBBLE?(replay?lastKind+1:0):selection;
            case 9 -> a; case 10 -> b; case 11 -> c; case 12 -> alarm;
            case 13 -> type==BUBBLE?lastField:mask;
            case 14 -> lastTemp;
            default -> 0;
        };
    }
    void changed() {
        replay=false;
        if(type==GAMMA)flash=0;
        inspect(null);
        signal(false);
    }
    HallAssembly.Fault inspect(HallAssembly.Fault fault) {
        if(type==SANS&&fault==null)fault=carriageFault(4+4*selection);
        if (fault!=null && fault.unloaded()) return fault;
        unsafe=fault!=null;
        alarm=material()?0:type;
        var rec=record();
        int prior=rec.getInt("Station")==type?rec.getInt("Value"):0;
        c=number(rec);
        switch(type){
            case TRAP -> {
                var trap=(PenningTrapBlockEntity)owner;
                a=trap.ion().ordinal();
                b=alarm==0?(int)Math.round(trap.evaluate().cyclotronFreqMHz()*1e6):0;
            }
            case WU -> {a=owner.setting(0);b=owner.setting(4);}
            case BOTTLE -> a=mode()&1;
            case ALPHA -> {
                a=mode()&1;
                var r=((AntimatterTrapBlockEntity)owner).evaluate();
                b=a==0?(int)Math.round(r.trappedAntihydrogenAtoms()*r.downwardEscapeFraction()):0;
                c=a==0?r.trappedAntihydrogenAtoms()-b:0;
            }
            case CELLS -> {a=mode()&3;b=prior;}
            case CLOCK -> a=prior;
            case AMS -> {a=owner.setting(1);b=rec.getString("Channel").equals(isotope().id)&&
                    rec.getInt("Wheel")==selection+1?prior:0;}
            case BUBBLE -> {a=event;b=lastKind;c=(int)Math.clamp(flash-level.getGameTime(),0,16);}
            case SANS -> {
                a=unsafe?0:4+4*selection;
                double wavelength=((NeutronOpticsBlockEntity)owner).evaluate().deBroglieAngstrom();
                b=(int)Math.round(1e5*SpecimenReadings.q(wavelength,a,.035));
                c=(int)Math.round(1e5*SpecimenReadings.q(wavelength,a,.495));
            }
            case GAMMA -> {a=mode();b=prior; if(prior>0&&!owner.displayingResult())alarm=34;}
            case TILE -> {a=rec.getInt("Before");b=prior;if(b>=100&&!owner.displayingResult())alarm=35;}
            case SALT -> {
                var sample=((MsrChemistryBlockEntity)owner).evaluate();
                a=(int)Math.round(sample.uf4Uf3Ratio());b=(int)Math.round(sample.xe135PoisonPcm());
            }
            case GE -> {
                mask=0;
                for(int i=0;i<STRINGS.length;i++){
                    var p=at(STRINGS[i],2,10);
                    if(level.isLoaded(p)&&level.getBlockState(p).is(WAXED_COPPER_GRATE))mask|=1<<i;
                }
                if(prior!=1)alarm=GE;
                else if(mask==0)alarm=36;
                a=alarm==0?4*Integer.bitCount(mask):0;
                b=(int)Math.round(((DoubleBetaBlockEntity)owner).evaluate().backgroundIndexCtsKeVKgYr()*1e6);
            }
        }
        return fault;
    }
    boolean select(ServerPlayer player) {
        switch(type) {
            case AMS -> selection=(selection+1)%8;
            case CELLS -> selection=1-selection;
            case SANS -> {if(!slide(player))return false;}
            case BUBBLE -> {if(event==0)return false;replay=!replay;}
            case GE -> {
                if(!material()||record().getInt("Station")==GE)return false;
                write("76Ge · 4 × 4 · HPGe",1);
            }
            default -> {return false;}
        }
        return true;
    }
    void completed(){
        switch(type) {
            case CELLS -> {
                var result=((RadiobiologyLabBlockEntity)owner).evaluate();
                write(String.format(Locale.ROOT,"%s%d · LET %.1f keV/µm · RBE %.2f · OER %.2f",
                        selection==0?"A":"B",a+1,result.letKeVPerUm(),result.rbe(),result.effectiveOer()),a+1);
            }
            case CLOCK -> write("229Th:CaF2 · 148.3821 nm · 2020 THz",1);
            case AMS -> {
                // Known remaining fractions on the classroom standards. The same sample
                // gives the same age on another wheel; wheel position identifies the run.
                double fraction=stack(0).is(Items.CHARCOAL)?.5:stack(0).is(Items.QUARTZ)?.875:.75;
                double half=switch(isotope()){
                    case C14_RADIOCARBON -> 5730;
                    case AL26_SOLAR_CLOCK -> 717000;
                    case BE10_QUARTZ -> 1387000;
                    case PU244_KILONOVA -> 8.0e7;
                };
                b=SpecimenReadings.ageYears(half,fraction);
                write(String.format(Locale.ROOT,"AMS W%02d · %s · %.3f N₀ · %d a",selection+1,isotope().label,fraction,b),b);
            }
            case BUBBLE -> {
                replay=false;lastKind=mode();lastField=owner.setting(2);lastTemp=owner.setting(1);
                a=++event;b=lastKind;flash=level.getGameTime()+16;
            }
            case GAMMA -> {
                if(b==0) {
                    b=owner.setting(4);flash=level.getGameTime()+40;
                    write(String.format(Locale.ROOT,"γ · %.1f kGy",b/10.),b);
                }
            }
            case TILE -> {
                var result=((DivertorPlasmaBlockEntity)owner).evaluate();
                a=b;b=Math.min(100,b+SpecimenReadings.pulseDamage(result.surfaceTempC(),result.steadyHeatFluxMWm2()));
                write(String.format(Locale.ROOT,"W · %.1f MW/m² · %d → %d%%",result.steadyHeatFluxMWm2(),a,b),b);
            }
            case SALT -> write(String.format(Locale.ROOT,"FLiBe · U(IV)/U(III) %d · Xe %d pcm",a,b),1);
        }
        owner.setChanged();
    }

    boolean moving(){return type==BUBBLE||type==GAMMA;}
    boolean replaying(){return type==BUBBLE && replay && !unsafe && event>0;}
    int eventField(){return lastField;}
    long sceneEnd(){return flash;}
    int sceneSignal(){
        if(unsafe)return 0;
        if(type==BUBBLE)return (replay||owner.running())&&event>0?lastKind+1:0;
        return type==GAMMA&&b>0&&owner.running()?1:0;
    }
    void signal(boolean live) {
        long ticks=flash-level.getGameTime();
        switch(type) {
            case BOTTLE -> {lamp(-6,3,5,live&&a==0);lamp(8,5,8,live&&a==1);}
            case ALPHA -> {lamp(-2,2,7,live&&a==0);lamp(-2,13,7,live&&a==0);}
            case CELLS -> lamp(0,4,8,live);
            case CLOCK -> lamp(5,5,6,live);
            case AMS -> {for(int i=0;i<8;i++)lamp(-15+DX[i],3+DY[i],8,i==selection&&!unsafe);}
            case BUBBLE -> {
                lamp(0,9,7,live&&ticks>6);
                for(int s:new int[]{-5,5})lamp(s,6,5,live&&ticks>0&&ticks<=11);
                for(int j=0;j<4;j++)lamp(-3,j+2,1,(live||replay)&&j==lastKind);
            }
            case SANS -> {for(int x:new int[]{4,8,12})lamp(x,1,9,x==a);}
            case GAMMA -> {
                int step=(int)Math.clamp((40-ticks)/3,0,12);
                boolean present=!stack(0).isEmpty()&&!unsafe;
                lamp(-5,1,6,present&&b==0);lamp(2,1,11,present&&b>0&&step>=12);
                for(int i=0;i<13;i++)lamp(i<=7?i-5:2,5,i<=7?6:i-1,present&&b>0&&i==step);
            }
            case TILE -> {
                int pitch=level.getBlockState(owner.getBlockPos().below()).is(WHITE_GLAZED_TERRACOTTA)?5:4;
                for(int i=0;i<3;i++)lamp(pitch*(i-1),2,8,!unsafe&&b>33*i);
            }
            case SALT -> {lamp(-5,3,5,!unsafe&&alarm==0&&(mode()&3)==1);lamp(5,3,5,!unsafe&&alarm==0&&(mode()&8)!=0);}
            case GE -> {for(int i=0;i<4;i++)lamp(STRINGS[i],8,9,live&&(mask&(1<<i))!=0);}
        }
    }
}
