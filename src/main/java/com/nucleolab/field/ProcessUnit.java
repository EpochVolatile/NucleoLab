package com.nucleolab.field;

import com.nucleolab.advanced.AdvancedContent;
import com.nucleolab.climate.*;
import com.nucleolab.fuel.FuelContent;
import com.nucleolab.fusion.FusionContent;
import com.nucleolab.physics.field.FieldPhysics;
import com.nucleolab.physics.plant.CoolantType;
import com.nucleolab.physics.radiation.PointRadiationSource;
import com.nucleolab.physics.reactor.DecayHeatModel;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.radiation.*;
import com.nucleolab.reactor.ReactorContent;
import com.nucleolab.sample.SampleContent;
import java.util.Optional;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.Containers;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.*;
import net.neoforged.neoforge.items.*;
import static com.nucleolab.field.Field.*;
import static com.nucleolab.physics.field.FieldPhysics.*;

public final class ProcessUnit extends BlockEntity implements RadiationEmitter {
    private final Block kind;
    private int pending,signal,cooldown;
    private boolean loaded;
    private ItemStack source=ItemStack.EMPTY;
    public final Port energy;
    public final class Port extends EnergyStorage {
        Port(boolean generator){super(160000,generator?0:16000,generator?PULSE_FE:0);}
        void add(int fe){energy+=fe;setChanged();}
        @Override public int receiveEnergy(int n,boolean sim){
            int result=super.receiveEnergy(Math.max(n,0),sim);
            if(!sim && result>0)setChanged();
            return result;
        }
        @Override public int extractEnergy(int n,boolean sim){
            int result=super.extractEnergy(Math.max(n,0),sim);
            if(!sim && result>0)setChanged();
            return result;
        }
    }
    private final ItemStackHandler slots=new ItemStackHandler(2){
        @Override protected void onContentsChanged(int i){setChanged();}
        @Override public boolean isItemValid(int i,ItemStack s){if(generator())return i==0?s.is(FusionContent.DEUTERIUM.get()):i==1 && s.is(LI6.get());
            return i==0 && feed(s);}
        @Override public ItemStack extractItem(int i,int n,boolean sim){
            return !generator() && i==1?super.extractItem(i,n,sim):ItemStack.EMPTY;
        }
    };
    private final IItemHandler ports=new IItemHandler(){
        public int getSlots(){return slots.getSlots();}
        public ItemStack getStackInSlot(int i){return slots.getStackInSlot(i).copy();}
        public int getSlotLimit(int i){return slots.getSlotLimit(i);}
        public boolean isItemValid(int i,ItemStack stack){return slots.isItemValid(i,stack);}
        public ItemStack insertItem(int i,ItemStack stack,boolean simulate){
            return slots.insertItem(i,stack.copy(),simulate);
        }
        public ItemStack extractItem(int i,int count,boolean simulate){
            return slots.extractItem(i,count,simulate);
        }
    };
    public IItemHandler automation(){return kind==PGNA.get()||generator()?ports:null;}
    public ProcessUnit(BlockPos p,BlockState s){
        super(TYPE.get(),p,s);
        kind=s.getBlock();energy=new Port(generator());
    }
    public IEnergyStorage port(){
        return generator()||kind==TOWER.get()||kind==PGNA.get()||kind==ISL.get()?energy:null;
    }
    public boolean generator(){return kind==DEMO.get();}
    public int signal(){return signal;}
    public boolean loaded(){return loaded;}
    public void drop(){
        for(int i=0;i<2;i++)drop(slots.getStackInSlot(i));
        if(loaded)drop(kind==REPO.get()?CAN.toStack():kind==RELAY.get() && source.isEmpty()?BATTERY.toStack():source);
    }
    private void drop(ItemStack s){
        if(!s.isEmpty())Containers.dropItemStack(level,worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5,s);
    }
    private void update(int value){
        if(value==signal)return;
        signal=value;setChanged();level.updateNeighborsAt(worldPosition,kind);
    }
    private boolean fuel(ItemStack deuterium,ItemStack blanket){
        if(pending!=0 || energy.getEnergyStored()>=energy.getMaxEnergyStored() ||
            !deuterium.is(FusionContent.DEUTERIUM.get()) || !blanket.is(LI6.get()) || breedingRatio(1)<1)return false;
        deuterium.shrink(1);blanket.shrink(1);pending=FUSION_FE;setChanged();return true;
    }
    private void dispatch(ServerLevel l){
        fuel(slots.getStackInSlot(0),slots.getStackInSlot(1));
        int pulse=Math.min(Math.min(PULSE_FE,pending),energy.getMaxEnergyStored()-energy.getEnergyStored());
        if(pulse>0){
            pending-=pulse;
            ClimateData.get(l).power(pulse,true);
            energy.add(CleanGrid.dispatch(l,worldPosition,pulse));
        }
        for(var dir:Direction.values()){
            var p=worldPosition.relative(dir);
            if(!l.isLoaded(p)||energy.getEnergyStored()==0)continue;
            var receiver=l.getCapability(Capabilities.EnergyStorage.BLOCK,p,dir.getOpposite());
            if(receiver!=null && receiver.canReceive())
                energy.extractEnergy(receiver.receiveEnergy(Math.min(PULSE_FE,energy.getEnergyStored()),false),false);
        }
    }
    public void tick(){
        if(!(level instanceof ServerLevel l))return;
        if(cooldown>0){cooldown--;if(cooldown==0)setChanged();}
        if(generator()){dispatch(l);return;}
        if((l.getGameTime()+worldPosition.asLong())%20!=0)return;
        if(kind==TOWER.get()||kind==PGNA.get()||kind==ISL.get()){
            for(var d:Direction.values()){
                var pos=worldPosition.relative(d);
                if(!l.isLoaded(pos))continue;
                var supplier=l.getCapability(Capabilities.EnergyStorage.BLOCK,pos,d.getOpposite());
                if(supplier!=null && supplier.canExtract())
                    energy.receiveEnergy(supplier.extractEnergy(energy.receiveEnergy(2000,true),false),false);
            }
        }
        if(kind==REPO.get() && loaded)update(safe()?15:0);
        if(kind==RELAY.get() && loaded) {
            if(!source.isEmpty() && !com.nucleolab.isotope.Isotopes.portable(source,l.getGameTime())) update(0);
            else update(RadiationField.at(l,RadiationField.center(worldPosition)).total()>com.nucleolab.physics.radiation.DoseBreakdown.BACKGROUND.total()+.005?15:1);
        }
        if(kind==PGNA.get() && energy.getEnergyStored()>=600 && !slots.getStackInSlot(0).isEmpty() && slots.getStackInSlot(1).isEmpty()){
            var input=slots.getStackInSlot(0);
            var output=sort(input,l.random.nextDouble());
            slots.setStackInSlot(1,output);
            input.shrink(1);energy.add(-600);
        }
    }
    private boolean feed(ItemStack s){
        return s.is(Items.DEEPSLATE)||s.is(Items.COBBLED_DEEPSLATE)||s.is(TAIL.get());
    }
    public static ItemStack sort(ItemStack s,double roll){
        return switch(pgna(roll,s.is(TAIL.get()))){
            case RARE_EARTH->RARE.toStack();
            case URANIUM->DUST.toStack(2);
            case GERMANIUM->AdvancedContent.HPGE_12N_INGOT.toStack();
            case GOLD->new ItemStack(Items.GOLD_INGOT);
            case GANGUE->new ItemStack(Items.GRAVEL);
        };
    }
    private boolean adjacent(Block block){
        for(var dir:Direction.values()){
            var q=worldPosition.relative(dir);
            if(level.isLoaded(q)&&level.getBlockState(q).is(block))return true;
        }
        return false;
    }
    public boolean safe(){
        int buffer=0,rock=0;
        for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++){
            var q=worldPosition.offset(x,-1,z);
            if(!level.isLoaded(q))return false;
            if(level.getBlockState(q).is(CLAY.get()))buffer++;
            if(level.getBlockState(q.below()).is(Blocks.GRANITE))rock++;
        }
        return contained(worldPosition.getY(),buffer,rock,adjacent(WELL.get()));
    }
    @Override public Optional<PointRadiationSource> emission(){
        if(kind==REPO.get() && loaded && !safe())
            return Optional.of(new PointRadiationSource(RadiationField.center(worldPosition),DecayHeatModel.SEALED_WASTE));
        return Optional.empty();
    }
    private boolean pay(ServerPlayer p,int n){
        if(energy.getEnergyStored()<n){
            p.sendSystemMessage(msg("energy",energy.getEnergyStored(),n));return false;
        }
        energy.add(-n);return true;
    }
    private void give(ServerPlayer p,ItemStack s){ItemHandlerHelper.giveItemToPlayer(p,s);}
    private void hint(ServerPlayer p){p.sendSystemMessage(msg("hint."+kind.getDescriptionId()));}
    private void replace(ServerPlayer p,ItemStack in,ItemLike out){
        in.shrink(1);give(p,new ItemStack(out));
    }
    public void use(ServerPlayer p,ItemStack in,ItemStack off){
        var l=(ServerLevel)level;
        if(kind==RIG.get()){LogMenu.open(p,worldPosition);return;}
        if(kind==RELAY.get() && loaded){
            if(in.isEmpty() && p.isShiftKeyDown()) {
                var back=source.isEmpty()?BATTERY.toStack():source;
                loaded=false;
                source=ItemStack.EMPTY;
                setChanged();
                update(0);
                give(p,back);
                return;
            }
            if(!source.isEmpty() && !com.nucleolab.isotope.Isotopes.portable(source,l.getGameTime())){
                p.sendSystemMessage(com.nucleolab.isotope.Isotopes.text("field.off"));
                return;
            }
            p.sendSystemMessage(msg("dose",Math.round(RadiationField.at(l,RadiationField.center(worldPosition)).total()*1000)));return;
        }
        if(kind==TOWER.get()){
            var batchSample=in.get(SampleContent.COMPONENT.get());
            if(batchSample!=null && batchSample.primaryNuclideId().equals("th232") &&
                    off.is(com.nucleolab.engfrontier.EngFrontierContent.FLIBE_ENRICHED_SALT.get())){
                if(pay(p,400)){
                    off.shrink(1);in.shrink(1);give(p,com.nucleolab.plant.PlantContent.FUEL_THORIUM_SALT.toStack(4));
                }
                return;
            }
            if(!in.is(MONAZITE.asItem())&&!in.is(ZIRCON.asItem())&&!in.is(BRINE.asItem())&&!in.is(FLUOR.asItem())){hint(p);return;}
            if(!pay(p,400))return;
            if(in.is(MONAZITE.asItem())){
                give(p,SampleContent.sample("th232"));give(p,RARE.toStack(2));give(p,YB.toStack());
            }else if(in.is(ZIRCON.asItem())){
                var batch=separate(1);give(p,CLAD.toStack(batch.zirconium()));give(p,HAF.toStack(batch.hafnium()));
            }else if(in.is(BRINE.asItem())){
                give(p,LI6.toStack());give(p,LI7.toStack(2));
            }else{
                give(p,com.nucleolab.quantumbio.QuantumBioContent.TH229_CAF2_CRYSTAL.toStack());
            }
            in.shrink(1);give(p,TAIL.toStack());return;
        }
        if(kind==PGNA.get()){
            if(in.isEmpty()){give(p,slots.extractItem(1,64,false));hint(p);return;}
            if(!feed(in)){hint(p);return;}
            if(pay(p,600)){var out=sort(in,l.random.nextDouble());in.shrink(1);give(p,out);}
            return;
        }
        if(kind==ISL.get()){
            var ore=Survey.ore(l,worldPosition);
            if(!in.is(Items.WATER_BUCKET)||!adjacent(INJECT.get())||ore==null||!l.mayInteract(p,ore)){hint(p);return;}
            if(!pay(p,2400))return;
            if(!l.setBlockAndUpdate(ore,Blocks.DEEPSLATE.defaultBlockState())){energy.add(2400);return;}
            replace(p,in,Items.BUCKET);give(p,CAKE.toStack(3));return;
        }
        if(kind==BREED.get()){
            var sample=in.get(SampleContent.COMPONENT.get());
            if(!loaded && sample!=null && sample.primaryNuclideId().equals("co60")){
                source=in.split(1);loaded=true;setChanged();p.sendSystemMessage(msg("source"));return;
            }
            if(!loaded){hint(p);return;}
            if(in.is(Items.BREAD)||in.is(Items.COOKED_BEEF)){replace(p,in,RATION);return;}
            var seed=in.is(Items.WHEAT_SEEDS)||in.is(Items.WHEAT)?GRAIN:in.is(Items.POTATO)?TUBER:
                in.is(Items.CARROT)?ROOT:in.is(net.minecraft.tags.ItemTags.SAPLINGS)?TREE:null;
            if(seed==null){hint(p);return;}
            double dose=p.isShiftKeyDown()?.5:1;
            in.shrink(1);
            if(l.random.nextDouble()<selection(dose))give(p,seed.toStack(2));
            else p.sendSystemMessage(msg("miss"));
            return;
        }
        if(kind==RADIO.get()||kind==NANO.get()||kind==CDI.get()){
            boolean neutron=kind==RADIO.get();
            p.sendSystemMessage(msg(neutron?"neutron":"xray",Math.round(transmission(neutron,2,0)*100),
                Math.round(transmission(neutron,0,2)*100)));
            if(!neutron)p.sendSystemMessage(msg("light",Math.round(HEPS.brightnessIndex(100)/SSRF.brightnessIndex(100))));
            if(in.is(CASE.get()))replace(p,in,OPEN);
            else if(in.is(OPEN.get())){replace(p,in,CORE);give(p,PLAN.toStack());give(p,new ItemStack(Items.DIAMOND,2));}
            else if(!neutron && (in.is(DAMAGED.get())||in.is(ReactorContent.FUEL.asItem())))replace(p,in,SCANNED);
            else if(!neutron && in.is(SCANNED.get()) && off.is(CLAD.get())){off.shrink(1);replace(p,in,REPAIRED);}
            else if(!neutron && in.is(AdvancedContent.HPGE_12N_INGOT.get()))replace(p,in,com.nucleolab.detector.DetectorContent.HPGE_CRYSTAL_CORE);
            else if(neutron && in.is(BROKEN.get()))replace(p,in,com.nucleolab.oncology.Clinic.MONITOR);
            else if(neutron && in.is(Items.PISTON))p.sendSystemMessage(msg("piston"));
            else hint(p);
            return;
        }
        if(generator()){
            if(!fuel(in,off)){hint(p);return;}
            p.sendSystemMessage(msg("power",breedingRatio(1),pending));return;
        }
        if(kind==HYDRO.get()){
            if(in.is(Items.WATER_BUCKET)&&cooldown==0)
                for(var be:ClimateEvents.nearby(l,worldPosition,16))
                    if(be instanceof PlantReactorControllerBlockEntity c && c.coolant()==CoolantType.HELIUM_GAS
                        && c.classified().archetype()==com.nucleolab.physics.plant.ReactorArchetype.HTGR_VHTR
                        && c.isRunning() && c.liveThermalPowerMW()>0 && hydrogenEfficiency(c.reactorState().coolantOutletK())>0){
                        replace(p,in,H2);cooldown=200;setChanged();
                        p.sendSystemMessage(msg("thermal",Math.round(hydrogenEfficiency(c.reactorState().coolantOutletK())*100)));return;
                    }
            hint(p);return;
        }
        if(kind==REPO.get()){
            if(!safe()){update(0);hint(p);return;}
            if(loaded){p.sendSystemMessage(msg("sealed"));return;}
            if(in.is(CAN.get())){
                loaded=true;in.shrink(1);update(15);setChanged();award(p,"keeper");p.sendSystemMessage(msg("sealed"));return;
            }
        }
        if(kind==RELAY.get() && !loaded && com.nucleolab.isotope.Isotopes.portable(in,l.getGameTime())){
            source=in.split(1);loaded=true;setChanged();update(1);return;
        }
        hint(p);
    }
    @Override protected void saveAdditional(CompoundTag t,HolderLookup.Provider r){
        super.saveAdditional(t,r);t.put("energy",energy.serializeNBT(r));t.put("slots",slots.serializeNBT(r));
        if(!source.isEmpty())t.put("source",source.save(r));
        t.putBoolean("loaded",loaded);t.putInt("pending",pending);t.putInt("signal",signal);t.putInt("cooldown",cooldown);
    }
    @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider r){
        super.loadAdditional(t,r);
        if(t.contains("energy"))energy.deserializeNBT(r,t.get("energy"));
        if(t.contains("slots"))slots.deserializeNBT(r,t.getCompound("slots"));
        source=ItemStack.parseOptional(r,t.getCompound("source"));
        loaded=t.getBoolean("loaded");pending=t.getInt("pending");signal=t.getInt("signal");cooldown=t.getInt("cooldown");
    }
}
