package com.nucleolab.field;

import com.nucleolab.advanced.AdvancedContent;
import com.nucleolab.process.BatchLine;
import com.nucleolab.process.ProcessRecipe;
import com.nucleolab.team.Access;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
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
    private final BatchLine line;
    private int comparator;
    private int pending,signal,cooldown;
    private boolean loaded;
    private ItemStack source=ItemStack.EMPTY;
    public final Port energy;
    public final class Port extends EnergyStorage {
        Port(boolean generator){super(160000,generator?0:16000,generator?PULSE_FE:0);}
        void add(int fe){energy+=fe;setChanged();}
        @Override public boolean canReceive(){
            if(isRemoved() || !super.canReceive())return false;
            if(kind!=HYDRO.get())return true;
            if(level!=null)for(var r:ProcessRecipe.at(level,kind))if(r.fe()>0)return true;
            return false; // The default heat-only recipe must not drain a cable.
        }
        @Override public int receiveEnergy(int n,boolean sim){
            int result=isRemoved()?0:super.receiveEnergy(Math.max(n,0),sim);
            if(!sim && result>0)setChanged();
            return result;
        }
        @Override public int extractEnergy(int n,boolean sim){
            int result=isRemoved()?0:super.extractEnergy(Math.max(n,0),sim);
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
    private final IItemHandler ports=new com.nucleolab.machine.AutomationPorts(this,slots,i->true,i->false);
    public IItemHandler automation(){return line!=null?line.items:generator()?ports:null;}
    public long utilityUntil=-1;
    public ProcessUnit(BlockPos p,BlockState s){
        super(TYPE.get(),p,s);
        kind=s.getBlock();energy=new Port(generator());
        line=kind==PGNA.get() ? new BatchLine(this,1,false)
                : kind==TOWER.get() || kind==NANO.get() || kind==CDI.get() || kind==RADIO.get() ? new BatchLine(this,4,true)
                : kind==BREED.get() || kind==ISL.get() || kind==HYDRO.get() ? new BatchLine(this,4,false)
                : null;
    }
    public IEnergyStorage port(){
        return generator() || line!=null?energy:null;
    }
    public IFluidHandler fluid(){
        return kind==ISL.get() || kind==HYDRO.get()?line.inlet:null;
    }
    public int water(){return line==null?0:line.water();}
    public int comparator(){
        if(line!=null)return line.signal();
        if(generator())return Math.ceilDiv(15*energy.getEnergyStored(),energy.getMaxEnergyStored());
        return signal;
    }
    private void refreshSignal(){
        int value=comparator();
        if(value!=comparator){comparator=value;level.updateNeighbourForOutputSignal(worldPosition,kind);}
    }
    public boolean generator(){return kind==DEMO.get();}
    public int signal(){return signal;}
    public boolean loaded(){return loaded;}
    public void drop(){
        if(line!=null)line.drop();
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
            utilityUntil=l.getGameTime()+45;
            pending-=pulse;
            ClimateData.get(l).power(pulse,true);
            energy.add(CleanGrid.dispatch(l,worldPosition,pulse));
        }
        for(var dir:Direction.values()){
            var p=worldPosition.relative(dir);
            if(energy.getEnergyStored()==0 || !Access.maySupply(this,p))continue;
            if(l.getBlockEntity(p) instanceof com.nucleolab.hv.LineEntity station){
                energy.extractEnergy(station.generation(this,Math.min(PULSE_FE,energy.getEnergyStored())),false);
                continue;
            }
            var receiver=l.getCapability(Capabilities.EnergyStorage.BLOCK,p,dir.getOpposite());
            if(receiver!=null && receiver.canReceive())
                energy.extractEnergy(receiver.receiveEnergy(Math.min(PULSE_FE,energy.getEnergyStored()),false),false);
        }
    }
    public void tick(){
        if(!(level instanceof ServerLevel l))return;
        if(cooldown>0){cooldown--;if(cooldown==0)setChanged();}
        if(generator()){dispatch(l);refreshSignal();return;}
        if(com.nucleolab.team.Utility.required(this)&&!com.nucleolab.team.Utility.adjacent(this))return;
        if(line!=null) {
            line.tick(l,energy.getEnergyStored(),cost->{if(cost>0)energy.add(-cost);},r->switch(r.mode()){
                case WELL -> leach(l,net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(l));
                case HYDROGEN -> heat(l)!=null;
                case SELECTION,SOURCE -> loaded && !source.isEmpty();
                default -> true;
            });
            refreshSignal();
        }
        if((l.getGameTime()+worldPosition.asLong())%20!=0)return;
        if(line!=null && energy.canReceive()){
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
    }
    private boolean leach(ServerLevel l,ServerPlayer actor){
        if(!adjacent(INJECT.get()))return false;
        var ore=Survey.ore(l,worldPosition);
        if(ore==null || !l.isLoaded(ore) || !Access.write(actor,ore))return false;
        var state=l.getBlockState(ore);
        if(state.hasBlockEntity() || !state.is(RadiationContent.URANINITE.get()))return false;
        var check=new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(l,ore,state,actor);
        if(net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(check).isCanceled()
                || isRemoved() || l.getBlockState(ore)!=state)return false;
        return l.setBlockAndUpdate(ore,Blocks.DEEPSLATE.defaultBlockState());
    }
    public boolean industrialHeat(ServerLevel server){
        var c=heat(server);return c!=null&&com.nucleolab.plant.IndustrialService.hot(c);
    }
    private PlantReactorControllerBlockEntity heat(ServerLevel l){
        if(cooldown!=0)return null;
        for(var be:ClimateEvents.nearby(l,worldPosition,16))
            if(be instanceof PlantReactorControllerBlockEntity c && c.coolant()==CoolantType.HELIUM_GAS
                    && c.classified()!=null && (c.classified().archetype()==com.nucleolab.physics.plant.ReactorArchetype.HTGR_VHTR
                        ||com.nucleolab.team.Progression.routes.getAsBoolean()&&c.classified().archetype()==com.nucleolab.physics.plant.ReactorArchetype.GFR)
                    && !c.standby() && c.isRunning() && c.liveThermalPowerMW()>0
                    && hydrogenEfficiency(c.reactorState().coolantOutletK())>0)return c;
        return null;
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
    static { com.nucleolab.climate.InfoPanelNet.registerHandler("process_unit", ProcessUnit::onUiAction); }

    private static void onUiAction(ServerPlayer p, BlockPos pos, int btn) {
        if (p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) > 100) return;
        if (!(p.serverLevel().getBlockEntity(pos) instanceof ProcessUnit u)) return;
        if (btn == 1 && u.line != null) u.line.collect(p, false);
        else if (btn == 2 && u.line != null) u.line.collect(p, true);
        else if (btn == 2 && u.kind == RELAY.get() && u.loaded) {
            var back = u.source.isEmpty() ? BATTERY.toStack() : u.source;
            u.loaded = false; u.source = ItemStack.EMPTY; u.setChanged(); u.update(0); u.give(p, back);
        }
        u.openPanel(p, null);
    }

    private boolean openPanel(ServerPlayer p, net.minecraft.network.chat.Component note) {
        if (!com.nucleolab.climate.SchoolNet.supportsUi(p)) return false;
        var meters = new java.util.ArrayList<com.nucleolab.climate.InfoPanelNet.Meter>();
        var lines = new java.util.ArrayList<net.minecraft.network.chat.Component>();
        var buttons = new java.util.ArrayList<com.nucleolab.climate.InfoPanelNet.ButtonSpec>();
        int maxFe = Math.max(1, energy.getMaxEnergyStored());
        int fe = energy.getEnergyStored();
        meters.add(new com.nucleolab.climate.InfoPanelNet.Meter(
                net.minecraft.network.chat.Component.translatable("schoolui.nucleolab.meter.energy"),
                net.minecraft.network.chat.Component.literal(fe + " / " + maxFe + " FE"),
                Math.clamp(fe / (float) maxFe, 0f, 1f),
                fe > 0 ? com.nucleolab.climate.InfoPanelNet.CYAN : com.nucleolab.climate.InfoPanelNet.GOLD));
        if (kind == ISL.get() || kind == HYDRO.get()) {
            meters.add(new com.nucleolab.climate.InfoPanelNet.Meter(
                    net.minecraft.network.chat.Component.translatable("stationui.nucleolab.water"),
                    net.minecraft.network.chat.Component.literal(water() + " mB"),
                    Math.clamp(water() / 4000f, 0f, 1f), com.nucleolab.climate.InfoPanelNet.CYAN));
        }
        if (note != null) lines.add(note);
        lines.add(msg("hint." + kind.getDescriptionId()));
        if (kind == RELAY.get() && loaded && level instanceof ServerLevel sl) {
            lines.add(msg("dose", Math.round(RadiationField.at(sl, RadiationField.center(worldPosition)).total() * 1000)));
        }
        if (generator()) {
            lines.add(msg("power", breedingRatio(1), pending));
        }
        if (line != null) {
            buttons.add(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(1, net.minecraft.network.chat.Component.translatable("stationui.nucleolab.take_out"), true, false));
            buttons.add(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(2, net.minecraft.network.chat.Component.translatable("stationui.nucleolab.return_in"), true, false));
        } else if (kind == RELAY.get() && loaded) {
            buttons.add(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(2, net.minecraft.network.chat.Component.translatable("stationui.nucleolab.eject_source"), true, false));
        }
        buttons.add(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(3, net.minecraft.network.chat.Component.translatable("stationui.nucleolab.refresh"), true, false));
        int accent = (loaded || fe > 0 || pending > 0) ? com.nucleolab.climate.InfoPanelNet.GREEN : com.nucleolab.climate.InfoPanelNet.CYAN;
        return com.nucleolab.climate.InfoPanelNet.showInteractive(p, worldPosition, "process_unit",
                kind.getName(), net.minecraft.network.chat.Component.literal(fe + " FE"),
                meters, lines, net.minecraft.network.chat.Component.empty(), accent, buttons);
    }

    private void hint(ServerPlayer p){
        if(!openPanel(p, null)) p.sendSystemMessage(msg("hint."+kind.getDescriptionId()));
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
                if(!openPanel(p, com.nucleolab.isotope.Isotopes.text("field.off")))
                    p.sendSystemMessage(com.nucleolab.isotope.Isotopes.text("field.off"));
                return;
            }
            var dmsg = msg("dose",Math.round(RadiationField.at(l,RadiationField.center(worldPosition)).total()*1000));
            if(!openPanel(p, dmsg)) p.sendSystemMessage(dmsg);
            return;
        }
        if(generator()){
            if(!fuel(in,off)){hint(p);return;}
            var pmsg = msg("power",breedingRatio(1),pending);
            if(!openPanel(p, pmsg)) p.sendSystemMessage(pmsg);
            return;
        }
        if(line!=null) {
            if(in.isEmpty()){
                if(com.nucleolab.climate.SchoolNet.supportsUi(p)){ openPanel(p, null); return; }
                line.collect(p,p.isShiftKeyDown());hint(p);return;
            }
            if(kind==BREED.get() && !loaded){
                var sample=in.get(SampleContent.COMPONENT.get());
                if(sample!=null && sample.primaryNuclideId().equals("co60")){
                    source=in.split(1);loaded=true;setChanged();p.sendSystemMessage(msg("source"));
                }else hint(p);
                return;
            }
            if(!p.isCreative()&&com.nucleolab.team.Utility.required(this)&&!com.nucleolab.team.Utility.adjacent(this)){
                p.displayClientMessage(com.nucleolab.team.Collective.text("weak"),true);return;
            }
            if(kind==RADIO.get()||kind==NANO.get()||kind==CDI.get()){
                boolean neutron=kind==RADIO.get();
                p.sendSystemMessage(msg(neutron?"neutron":"xray",Math.round(transmission(neutron,2,0)*100),
                        Math.round(transmission(neutron,0,2)*100)));
                if(!neutron)p.sendSystemMessage(msg("light",Math.round(HEPS.brightnessIndex(100)/SSRF.brightnessIndex(100))));
                if(neutron && in.is(Items.PISTON)){p.sendSystemMessage(msg("piston"));return;}
            }
            boolean bucket=kind==ISL.get()||kind==HYDRO.get();
            var recipe=ProcessRecipe.find(l,kind,bucket?new ItemStack(Items.BUCKET):in,off);
            if(recipe==null || bucket && (!in.is(Items.WATER_BUCKET) || recipe.water()!=1000)){hint(p);return;}
            if(kind==HYDRO.get()){
                var c=heat(l);
                if(c==null){hint(p);return;}
                if(recipe.fe()>0 && !pay(p,recipe.fe()))return;
                boolean industrial=com.nucleolab.plant.IndustrialService.hot(c);
                cooldown=industrial?Math.max(1,recipe.ticks()/2):recipe.ticks();
                if(industrial)give(p,com.nucleolab.plant.PlantContent.HYDROGEN_CELL.toStack());setChanged();
                p.sendSystemMessage(msg("thermal",Math.round(hydrogenEfficiency(c.reactorState().coolantOutletK())*100)));
            }
            // New logged cores need the powered stage even when fed by hand.
            // Keep the established free teaching scans intact.
            if((kind==NANO.get()||kind==CDI.get())&&in.is(com.nucleolab.expedition.Polar.CHIP.get())
                    &&!pay(p,com.nucleolab.expedition.Polar.cost(this,recipe.fe())))return;
            if(kind==TOWER.get() || kind==PGNA.get() || kind==ISL.get()){
                if(!pay(p,recipe.fe()))return;
                if(kind==ISL.get()&&!leach(l,p)){energy.add(recipe.fe());hint(p);return;}
            }
            var products=recipe.produce(in,l.random.nextDouble(),p.isShiftKeyDown()?.5:1);
            if(!products.isEmpty()&&(kind==NANO.get()||kind==CDI.get()))com.nucleolab.team.Collective.record(p,"beam/heps");
            if(!products.isEmpty()&&(kind==PGNA.get()||kind==BREED.get())&&com.nucleolab.team.Collective.benefit(p,16)
                    &&products.getFirst().isStackable())products.getFirst().grow(1);
            if(kind==ISL.get())give(p,new ItemStack(Items.BUCKET));
            in.shrink(1);
            if(recipe.inputs().size()==2)off.shrink(1);
            for(var product:products)give(p,product);
            if(products.isEmpty())p.sendSystemMessage(msg("miss"));
            return;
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
        if(line!=null)line.save(t,r);
        if(!source.isEmpty())t.put("source",source.save(r));
        t.putBoolean("loaded",loaded);t.putInt("pending",pending);t.putInt("signal",signal);t.putInt("cooldown",cooldown);
    }
    @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider r){
        super.loadAdditional(t,r);
        if(t.contains("energy"))energy.deserializeNBT(r,t.get("energy"));
        if(line!=null)line.load(t,r,kind==PGNA.get());
        if(t.contains("slots") && kind!=PGNA.get())slots.deserializeNBT(r,com.nucleolab.server.SavedValues.fixedSlots(t.getCompound("slots"),slots));
        source=ItemStack.parseOptional(r,t.getCompound("source"));
        loaded=t.getBoolean("loaded");pending=t.getInt("pending");signal=t.getInt("signal");cooldown=t.getInt("cooldown");
    }
}
