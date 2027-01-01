package com.nucleolab.climate;
import com.nucleolab.team.*;

import com.nucleolab.team.Access;
import com.nucleolab.server.Performance;
import com.nucleolab.process.ProcessRecipe;

import com.nucleolab.climate.ClimateContent.Kind;
import com.nucleolab.physics.climate.Atmosphere;
import com.nucleolab.plant.GiantTurbineControllerBlockEntity;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.power.SteamTurbineBlock;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.Containers;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.*;
import net.neoforged.neoforge.items.*;

import static com.nucleolab.climate.ClimateContent.Kind.*;
import static com.nucleolab.climate.School.say;

public final class ClimateUnit extends BlockEntity {
    public static final int SMELT_FE=1600,SMELT_TICKS=40;
    static { InfoPanelNet.registerHandler("climate_unit", ClimateUnit::onUiAction); }
    public final Kind kind;
    private final ItemStackHandler slots=new ItemStackHandler(2){
        @Override public boolean isItemValid(int index,ItemStack stack){
            return index==1 || index==0 && valid(stack);
        }
        @Override protected void onContentsChanged(int index){
            if(index==0 && getStackInSlot(0).isEmpty())progress=0;
            setChanged();
        }
    };
    private final IItemHandler io=new com.nucleolab.machine.AutomationPorts(this,slots,i->i==0,i->i==1);
    private int unverified;
    private final Battery battery;
    private final class Battery extends EnergyStorage {
        Battery(boolean input,boolean generator){super(64000,input?2048:0,generator?200:0);}
        void add(int n){energy+=n;setChanged();}
        @Override public int receiveEnergy(int n,boolean simulate){
            if(isRemoved() || standby() || (kind==KILN||kind==DAC) && cable!=null)return 0;
            int accepted=super.receiveEnergy(Math.max(0,n),simulate);
            if(!simulate && accepted>0){
                if(kind==DAC||kind==FURNACE)unverified+=accepted;
                setChanged();
            }
            return accepted;
        }
        @Override public int extractEnergy(int n,boolean simulate){
            int taken=isRemoved()?0:super.extractEnergy(Math.max(0,n),simulate);
            if(!simulate && taken>0)setChanged();
            return taken;
        }
    }
    private BlockPos cable,boiler;
    private boolean hired=true,hydrogen;
    public void invite(){hired=false;setChanged();}
    private int progress,burn,cycles;
    private long supplied,waterUntil;
    public long irrigation(){
        if(kind!=PODIUM||level==null)return 0;
        return Math.clamp(waterUntil-level.getGameTime(),0L,(long)com.nucleolab.physics.climate.TownEvolution.IRRIGATION_TICKS);
    }
    public void receiveWater(){
        if(kind!=PODIUM||!(level instanceof ServerLevel))return;
        long until=level.getGameTime()+com.nucleolab.physics.climate.TownEvolution.IRRIGATION_TICKS;
        if(waterUntil!=until){waterUntil=until;setChanged();}
    }
    public ClimateUnit(BlockPos p,BlockState state){
        super(ClimateContent.TYPE.get(),p,state);
        kind=((ScienceBlock)state.getBlock()).kind;
        battery=new Battery(kind==FURNACE || kind==KILN || kind==DAC,kind==GENERATOR);
    }
    public IItemHandler automation(){return kind==GENERATOR||kind==DAC||kind==FURNACE||kind==KILN?io:null;}
    // Anonymous FE can drive the machinery. Only a metered clean feed earns restoration credit.
    public IEnergyStorage automationEnergy(){return kind==KILN||kind==DAC?battery:port();}
    public IEnergyStorage port(){return kind==GENERATOR||kind==FURNACE?battery:null;}
    public int comparator(){
        if(standby())return 0;
        if(!slots.getStackInSlot(1).isEmpty())return 15;
        if(progress>0)return 8;
        return kind==GENERATOR || kind==GRID?Math.ceilDiv(15*energy(),64000):slots.getStackInSlot(0).isEmpty()?0:1;
    }
    private long firmUntil=-1;
    public boolean formal(){
        return heated()&&(!Progression.grid.getAsBoolean()||firmUntil>=level.getGameTime());
    }
    void receipt(BlockPos source,int amount){
        if(amount>0&&level.isLoaded(source)&&Utility.live(level.getBlockEntity(source)))firmUntil=level.getGameTime()+45;
    }
    public boolean heated(){return level!=null && supplied>level.getGameTime();}
    public boolean burning(){return !hydrogen && burn>0 && energy()<64000;}
    public int energy(){return battery.getEnergyStored();}
    public static IEnergyStorage turbine(BlockEntity be){
        if(be instanceof com.nucleolab.hv.LineEntity u)return u.cleanOutput();
        if(be instanceof com.nucleolab.field.ProcessUnit u && u.generator())return u.energy;
        if(be instanceof SteamTurbineBlock.Entity t)return t.output();
        if(be instanceof GiantTurbineControllerBlockEntity t)return t.energy();
        return null;
    }
    public boolean connect(BlockPos p){
        if(!kind.consumer() || !level.isLoaded(p) || !worldPosition.closerThan(p,129)||!Access.mayConnect(this,p)||turbine(level.getBlockEntity(p))==null)return false;
        if(cable!=null)level.getData(CleanGrid.INDEX).remove(cable,this);
        cable=p.immutable();
        level.getData(CleanGrid.INDEX).add(cable,this);
        setChanged();return true;
    }
    private int draw(BlockPos p,int limit){
        if(!level.isLoaded(p)||!Access.mayConnect(this,p))return 0;
        var supply=turbine(level.getBlockEntity(p));
        if(supply==null)return 0;
        int n=supply.extractEnergy(limit,false);
        if(n>0){battery.add(n);receipt(p,n);}
        return n;
    }
    @Override public void onLoad(){
        super.onLoad();
        if(cable!=null && level instanceof ServerLevel l)l.getData(CleanGrid.INDEX).add(cable,this);
    }
    private void unplug(){
        if(cable!=null && level instanceof ServerLevel l && l.hasData(CleanGrid.INDEX))l.getData(CleanGrid.INDEX).remove(cable,this);
    }
    @Override public void onChunkUnloaded(){
        if(kind==PODIUM&&level instanceof ServerLevel l)com.nucleolab.town.TownBook.get(l).remove(worldPosition,false);
        unplug();super.onChunkUnloaded();
    }
    @Override public void setRemoved(){unplug();super.setRemoved();}
    int accept(int offer){
        int n=Math.min(offer,demand());
        if(n>0)battery.add(n);
        return n;
    }
    public boolean standby(){
        return level!=null && (cable!=null && !level.isLoaded(cable)
                || kind==GRID && boiler!=null && !level.isLoaded(boiler));
    }
    int demand(){
        if(isRemoved() || !kind.consumer() || standby() || cable!=null && !Access.mayConnect(this,cable))return 0;
        int target=switch(kind){
            case GRID -> 1200;
            case FURNACE -> 3200;
            case DAC -> Atmosphere.DAC_FE;
            default -> fuel(slots.getStackInSlot(0))==10?64000:6400;
        };
        if(kind!=GRID && (kind==DAC || !slots.getStackInSlot(0).isEmpty())){
            var current=ProcessRecipe.find(level,kind.get(),slots.getStackInSlot(0));
            if(current!=null)target=Math.max(target,current.fe());
        }
        return Math.max(0,target-energy());
    }
    private void charge(){
        int limit=Math.min(2000,demand());
        if(limit<=0)return;
        if(cable!=null){draw(cable,limit);return;}
        for(var dir:Direction.values())if(draw(worldPosition.relative(dir),limit)>0)break;
    }
    public static int fuel(ItemStack s){
        return s.is(Items.COAL_BLOCK)?10:s.is(Items.COAL)||s.is(Items.CHARCOAL)?1:0;
    }
    private ItemStack smelt(ItemStack s){
        if(s.isEmpty() || level==null || s.hasCraftingRemainingItem())return ItemStack.EMPTY;
        var input=new SingleRecipeInput(s.copyWithCount(1));
        return level.getRecipeManager().getRecipeFor(RecipeType.SMELTING,input,level)
            .map(h->h.value().assemble(input,level.registryAccess())).orElse(ItemStack.EMPTY);
    }
    private boolean valid(ItemStack s){
        return switch(kind){
            case GENERATOR->fuel(s)>0 || s.is(com.nucleolab.field.Field.H2.get());
            case KILN->ProcessRecipe.allowed(level,kind.get(),0,s);
            case FURNACE->ProcessRecipe.allowed(level,kind.get(),0,s) || !smelt(s).isEmpty();
            default->false;
        };
    }
    public void drop(){
        if(level==null||level.isClientSide)return;
        for(int i=0;i<2;i++)Containers.dropItemStack(level,worldPosition.getX()+.5,worldPosition.getY()+.5,
                worldPosition.getZ()+.5,slots.extractItem(i,64,false));
    }
    private static void onUiAction(ServerPlayer p, BlockPos pos, int btn) {
        if (p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) > 100) return;
        if (!(p.serverLevel().getBlockEntity(pos) instanceof ClimateUnit u)) return;
        if (!Access.view(p, u)) return;
        if (btn == 1 && u.automation() != null && Access.write(p, u)) {
            ItemStack out = u.slots.extractItem(1, 64, false);
            if (!out.isEmpty()) {
                ItemHandlerHelper.giveItemToPlayer(p, out);
                if (u.kind != GENERATOR) School.award(p, u.kind == KILN ? "graphite" : u.kind == DAC ? "capture" : "smelt");
            }
        } else if (btn == 2 && u.automation() != null && Access.write(p, u)) {
            ItemStack in = u.slots.extractItem(0, 64, false);
            if (!in.isEmpty()) ItemHandlerHelper.giveItemToPlayer(p, in);
            u.progress = 0;
        } else if (btn == 3 && u.kind == GRID && Access.write(p, u)) {
            u.linkBoiler(p);
            return;
        }
        u.openPanel(p, null);
    }

    private void linkBoiler(ServerPlayer p) {
        var nearest=ClimateEvents.nearby(p.serverLevel(),worldPosition,32).stream()
            .filter(u->u instanceof ClimateUnit m && m.kind==BOILER)
            .min(java.util.Comparator.comparingDouble(u->u.getBlockPos().distSqr(worldPosition)));
        if(nearest.isEmpty()){
            if(!openPanel(p, School.text("no_boiler"))) say(p,"no_boiler");
            return;
        }
        boiler=nearest.get().getBlockPos();setChanged();charge();
        boolean ok = supply((ServerLevel)level) && (!Progression.grid.getAsBoolean()||firmUntil>=level.getGameTime()||p.isCreative());
        if(ok) School.rewardGrid(p,boiler);
        if(!openPanel(p, School.text(ok?"district":"power"))) say(p, ok?"district":"power");
    }

    private boolean openPanel(ServerPlayer p, net.minecraft.network.chat.Component note) {
        if (!SchoolNet.supportsUi(p)) return false;
        var meters = new java.util.ArrayList<InfoPanelNet.Meter>();
        var lines = new java.util.ArrayList<net.minecraft.network.chat.Component>();
        var buttons = new java.util.ArrayList<InfoPanelNet.ButtonSpec>();
        int accent = InfoPanelNet.CYAN;
        net.minecraft.network.chat.Component sub = net.minecraft.network.chat.Component.literal(energy() + " FE");

        if (kind == GRID) {
            meters.add(new InfoPanelNet.Meter(net.minecraft.network.chat.Component.translatable("schoolui.nucleolab.meter.energy"),
                    net.minecraft.network.chat.Component.literal(energy() + " / 64000 FE"),
                    Math.clamp(energy() / 64000f, 0f, 1f), energy() >= 120 ? InfoPanelNet.GREEN : InfoPanelNet.GOLD));
            lines.add(note != null ? note : School.text(boiler != null ? "district" : "power"));
            if (boiler != null) lines.add(net.minecraft.network.chat.Component.literal("XYZ " + boiler.toShortString()));
            accent = energy() >= 120 && boiler != null ? InfoPanelNet.GREEN : InfoPanelNet.GOLD;
            buttons.add(new InfoPanelNet.ButtonSpec(3, net.minecraft.network.chat.Component.translatable("stationui.nucleolab.link_boiler"), true, false));
            buttons.add(new InfoPanelNet.ButtonSpec(4, net.minecraft.network.chat.Component.translatable("stationui.nucleolab.refresh"), true, false));
        } else if (kind == BOILER) {
            boolean clean = heated();
            sub = School.text(clean ? "plaque" : "stage2");
            accent = clean ? InfoPanelNet.GREEN : InfoPanelNet.GOLD;
            lines.add(School.text(clean ? "district" : "boiler"));
            if (clean && !formal()) lines.add(Collective.text("weak"));
            else if (!clean) lines.add(School.text("scan"));
            buttons.add(new InfoPanelNet.ButtonSpec(4, net.minecraft.network.chat.Component.translatable("stationui.nucleolab.refresh"), true, false));
        } else {
            int maxFe = 64000;
            meters.add(new InfoPanelNet.Meter(net.minecraft.network.chat.Component.translatable("schoolui.nucleolab.meter.energy"),
                    net.minecraft.network.chat.Component.literal(energy() + " / " + maxFe + " FE"),
                    Math.clamp(energy() / (float) maxFe, 0f, 1f), energy() > 0 ? InfoPanelNet.CYAN : InfoPanelNet.GOLD));
            int maxTicks = kind == FURNACE ? SMELT_TICKS : 80;
            meters.add(new InfoPanelNet.Meter(net.minecraft.network.chat.Component.translatable("stationui.nucleolab.progress"),
                    net.minecraft.network.chat.Component.literal(progress + " / " + maxTicks + " t"),
                    Math.clamp(progress / (float) maxTicks, 0f, 1f), InfoPanelNet.GREEN));
            var inStack = slots.getStackInSlot(0);
            var outStack = slots.getStackInSlot(1);
            lines.add(School.text("unit", energy(), inStack.getCount(), outStack.getCount(), progress));
            if (kind.consumer() && energy() == 0) lines.add(School.text("power"));
            if (note != null) lines.add(note);
            accent = energy() > 0 ? InfoPanelNet.GREEN : InfoPanelNet.GOLD;
            buttons.add(new InfoPanelNet.ButtonSpec(1, net.minecraft.network.chat.Component.translatable("stationui.nucleolab.take_out"), !outStack.isEmpty(), false));
            buttons.add(new InfoPanelNet.ButtonSpec(2, net.minecraft.network.chat.Component.translatable("stationui.nucleolab.return_in"), !inStack.isEmpty(), false));
            buttons.add(new InfoPanelNet.ButtonSpec(4, net.minecraft.network.chat.Component.translatable("stationui.nucleolab.refresh"), true, false));
        }
        return InfoPanelNet.showInteractive(p, worldPosition, "climate_unit", getBlockState().getBlock().getName(),
                sub, meters, lines, net.minecraft.network.chat.Component.empty(), accent, buttons);
    }

    public void use(ServerPlayer p,ItemStack hand){
        if(kind==OBSERVER){ClimateMenu.open(p,worldPosition);return;}
        if(kind==GRID){
            linkBoiler(p);
            return;
        }
        if(kind==BOILER){
            if(openPanel(p, null)) return;
            Community.status(p,worldPosition);if(heated()&&!formal())p.sendSystemMessage(Collective.text("weak"));say(p,heated()?"district":"scan");return;
        }
        if(kind==PODIUM) {
            com.nucleolab.town.Town.desk(p,this,hand);
            if(hand.is(com.nucleolab.town.Town.PLAN.get()))return;
        }
        if(automation()==null){School.lesson(p,this);return;}
        if(!hand.isEmpty() && valid(hand)){
            var rest=slots.insertItem(0,hand.copy(),false);
            hand.setCount(rest.getCount());
            if(openPanel(p, null)) return;
        }else if(hand.isEmpty()){
            if(SchoolNet.supportsUi(p)){
                openPanel(p, null);
                return;
            }
            int i=p.isShiftKeyDown()?0:1;
            ItemStack out=slots.extractItem(i,64,false);
            if(!out.isEmpty()){
                ItemHandlerHelper.giveItemToPlayer(p,out);
                if(i==1 && kind!=GENERATOR)School.award(p,kind==KILN?"graphite":kind==DAC?"capture":"smelt");
            }
            if(i==0)progress=0;
        } else if (openPanel(p, null)) {
            return;
        }
        say(p,"unit",energy(),slots.getStackInSlot(0).getCount(),slots.getStackInSlot(1).getCount(),progress);
        if(kind.consumer() && energy()==0)say(p,"power");
    }
    private boolean supply(ServerLevel l){
        if(boiler==null || !l.isLoaded(boiler)||!(l.getBlockEntity(boiler) instanceof ClimateUnit m)||m.kind!=BOILER)return false;
        if(m.heated() && m.supplied-l.getGameTime()>25)return true;
        if(energy()<120)return false;
        battery.add(-120);
        boolean start=!m.heated();
        m.supplied=l.getGameTime()+45;m.setChanged();
        m.firmUntil=firmUntil;
        if(m.formal())Community.takeover(l,boiler);
        if(start)ClimateEvents.celebrate(l,boiler);
        return true;
    }
    private void generate(ServerLevel l){
        ItemStack in=slots.getStackInSlot(0);
        if(burn==0 && in.is(com.nucleolab.field.Field.H2.get()) && energy()<64000 && slots.getStackInSlot(1).isEmpty()){
            hydrogen=true;
            burn=Atmosphere.FE_PER_COAL*8;
            slots.extractItem(0,1,false);
            slots.setStackInSlot(1,new ItemStack(Items.BUCKET));
        }
        if(burn==0 && fuel(in)>0 && energy()<64000){
            hydrogen=false;
            burn=Atmosphere.FE_PER_COAL*fuel(in);
            slots.extractItem(0,1,false);
        }
        if(burn>0 && energy()<64000){
            int n=Math.min(Math.min(64000-energy(),burn),400);
            burn-=n;battery.add(n);
            var data=ClimateData.get(l);
            data.power(n,hydrogen);
            if(!hydrogen){data.emit(l,worldPosition,Atmosphere.grams(n,false));smoke(l);}
        }
        for(var dir:Direction.values()){
            if(energy()==0)break;
            BlockPos p=worldPosition.relative(dir);
            if(!Access.maySupply(this,p))continue;
            var receiver=l.getCapability(Capabilities.EnergyStorage.BLOCK,p,dir.getOpposite());
            if(receiver!=null && receiver.canReceive())
                battery.extractEnergy(receiver.receiveEnergy(Math.min(200,energy()),false),false);
        }
    }
    private boolean wasteHeat(){
        for(Direction dir:Direction.values()){
            var p=worldPosition.relative(dir);
            if(level.isLoaded(p) && level.getBlockEntity(p) instanceof PlantReactorControllerBlockEntity c
                    && (Progression.routes.getAsBoolean()?com.nucleolab.plant.IndustrialService.hot(c):
                       !c.standby() && c.isRunning() && c.liveThermalPowerMW()>0 && c.liveCoreTempK()>=750))return true;
        }
        return false;
    }
    private void process(ServerLevel l){
        ItemStack in=slots.getStackInSlot(0);
        boolean capture=kind==DAC;
        var r=ProcessRecipe.find(l,kind.get(),in);
        if(r==null && kind!=FURNACE)return;
        int cost=r==null?SMELT_FE:r.fe();
        if(energy()<cost || (capture && (!ClimateData.enabled()||ClimateData.get(l).ppm()<=Atmosphere.MIN)))return;
        if(!capture && in.isEmpty())return;
        int duration=r==null?SMELT_TICKS:r.ticks();
        ItemStack result=r==null?smelt(in):r.products().getFirst().copy();
        boolean ore=kind==FURNACE && in.is(net.neoforged.neoforge.common.Tags.Items.RAW_MATERIALS)
                && result.is(net.neoforged.neoforge.common.Tags.Items.INGOTS) && result.getCount()==1;
        if(ore && unverified==0 && progress+5>=duration && l.random.nextDouble()<Progression.refining.getAsDouble()
                && slots.insertItem(1,result.copyWithCount(2),true).isEmpty())result.grow(1);
        if(result.isEmpty() || !slots.insertItem(1,result,true).isEmpty())return;
        progress+=capture && wasteHeat()?(Progression.routes.getAsBoolean()?15:10):5;setChanged();
        if(progress<duration)return;
        if(capture){
            if(unverified>0)unverified-=Math.min(cost,unverified);
            else if(!ClimateData.get(l).remove(Atmosphere.netCapture(cost,true),true))return;
        }
        battery.add(-cost);
        if(!capture)slots.extractItem(0,1,false);
        slots.insertItem(1,result,false);progress=0;
        if(kind==FURNACE)unverified=Math.max(0,unverified-cost);
        l.sendParticles(ParticleTypes.END_ROD,worldPosition.getX()+.5,worldPosition.getY()+1.15,worldPosition.getZ()+.5,5,.25,.14,.25,.005);
    }
    // A standalone unit vents locally. Only use a connected, already loaded stack.
    private BlockPos exhaust(ServerLevel l){
        var axis=getBlockState().getValue(ScienceBlock.AXIS);
        var right=axis.getClockWise();
        var stack=worldPosition.relative(axis,kind==BOILER?1:2).relative(right,kind==BOILER?1:-2);
        if(!l.isLoaded(stack)||!l.isLoaded(worldPosition.relative(axis)))return worldPosition;
        if(kind==BOILER){
            var collar=l.getBlockState(worldPosition.above());
            if(!(collar.getBlock() instanceof com.nucleolab.machine.ArcSection)
                    ||!com.nucleolab.machine.ArcSection.key(collar).equals("steam_flue")
                    ||collar.getValue(com.nucleolab.machine.ArcSection.FACE)!=axis
                    ||!l.getBlockState(worldPosition.above().relative(axis)).is(Blocks.POLISHED_BLACKSTONE))
                return worldPosition;
        }else{
            var pipe=worldPosition.relative(axis).relative(right,-1).above();
            if(!l.isLoaded(pipe)||!l.getBlockState(pipe).is(Blocks.WAXED_CUT_COPPER))
                return worldPosition;
        }
        for(int y=0;y<6;y++){
            var s=l.getBlockState(stack.above(y));
            if(y==5&&s.isAir()&&kind==BOILER)return stack.above(4);
            if(!s.is(Blocks.POLISHED_BLACKSTONE)
                    &&!s.is(kind==BOILER?Blocks.BRICKS:
                    Blocks.ORANGE_TERRACOTTA))return worldPosition;
        }
        return stack.above(5);
    }
    private void smoke(ServerLevel l){
        if(!ClimateData.enabled())return;
        var d=ClimateData.get(l);
        var outlet=exhaust(l);
        int extra=ClimateData.effects()?d.stage().ordinal():0;
        l.sendParticles(ParticleTypes.LARGE_SMOKE,outlet.getX()+.5,outlet.getY()+1.12,
            outlet.getZ()+.5,3+extra*3,.14,.14,.14,.045);
        l.sendParticles(ParticleTypes.SQUID_INK,outlet.getX()+.5,outlet.getY()+1.4,
            outlet.getZ()+.5,2+extra,.09,.28,.09,.015);
        l.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,outlet.getX()+.5,outlet.getY()+1.18,
            outlet.getZ()+.5,1+extra,.09,.13,.09,.02);
    }
    // Current referrals are recomputed locally. Do not add them to the saved school inventory.
    private String referral="",scan="";
    private int village;
    public int village(){return village;}
    public String referral(){return referral;}
    public String requestedScan(){return scan;}
    public void updateBoard(ServerLevel l){
        var requests=l.getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class,
                new net.minecraft.world.phys.AABB(worldPosition).inflate(48),v->{
                    var h=v.getData(com.nucleolab.oncology.Clinic.HEALTH);
                    return h.stage()>0 && h.screened();
                });
        String next="",mode="";
        if(!requests.isEmpty()){
            var v=requests.get(Math.floorMod(l.getGameTime()/100,requests.size()));
            next=v.getStringUUID().substring(0,6);
            mode=v.getData(com.nucleolab.oncology.Clinic.HEALTH).lesion().imaging();
        }
        if(!referral.equals(next)||!scan.equals(mode)){
            referral=next;scan=mode;
            l.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),2);
        }
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r){
        var t=super.getUpdateTag(r);
        if(kind==PODIUM)t.putInt("townDisplay",village);
        if(kind==BOARD){t.putString("referral",referral);t.putString("scan",scan);}
        return t;
    }
    @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket(){
        return kind==BOARD||kind==PODIUM?net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this):null;
    }
    public void tick(){
        if(!(level instanceof ServerLevel l))return;
        long step=l.getGameTime()+worldPosition.asLong();
        if(Math.floorMod(step,5)!=0)return;
        long perfStart=Performance.begin(l,Performance.Part.CLIMATE,worldPosition.asLong());
        try {
            if(kind==BOARD && Math.floorMod(step,100)==0)updateBoard(l);
            if(kind==PODIUM && l.dimension()==net.minecraft.world.level.Level.OVERWORLD
                    &&Math.floorMod(step,com.nucleolab.physics.climate.TownEvolution.INTERVAL)==0){
                int grade=com.nucleolab.town.TownBook.get(l).inspect(l,this).active().ordinal();
                if(grade!=village){
                    village=grade;
                    l.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),2);
                }
            }
            if(kind==PODIUM && Math.floorMod(step,40)==0){
                if(!hired){hired=School.hire(l,worldPosition);if(hired)setChanged();}
                School.keepNearby(l,worldPosition);
            }
            if(kind==BOILER){
                var state=getBlockState();
                boolean clean=heated()&&(formal()||!Community.residential(l,worldPosition));
                if(state.getValue(ScienceBlock.Boiler.CLEAN)!=clean)
                    l.setBlockAndUpdate(worldPosition,state.setValue(ScienceBlock.Boiler.CLEAN,clean));
                if(!clean && Math.floorMod(step,100)==0){ClimateData.get(l).emit(l,worldPosition,Atmosphere.boiler());smoke(l);}
                if(clean && Math.floorMod(step,40)==0)l.sendParticles(ParticleTypes.HAPPY_VILLAGER,worldPosition.getX()+.5,worldPosition.getY()+1.2,worldPosition.getZ()+.5,3,.35,.2,.35,0);
            }else if(kind==GENERATOR)generate(l);
            else if(kind.consumer() && !standby()){
                charge();
                if(kind==GRID){if(boiler!=null && Math.floorMod(step,20)==0)supply(l);}
                else process(l);
            }
        } finally {Performance.end(l,Performance.Part.CLIMATE,perfStart);}

    }
    @Override protected void saveAdditional(CompoundTag t,HolderLookup.Provider lookup){
        super.saveAdditional(t,lookup);t.put("cargo",slots.serializeNBT(lookup));t.put("energy",battery.serializeNBT(lookup));
        t.putInt("progress",progress);t.putInt("cycles",cycles);t.putInt("burn",burn);t.putBoolean("invite",!hired);
        if(unverified>0)t.putInt("unverifiedFE",unverified);
        if(hydrogen)t.putBoolean("cleanFuel",true);
        t.putLong("supplied",supplied);
        if(kind==PODIUM&&waterUntil>0)t.putLong("irrigationUntil",waterUntil);
        if(boiler!=null)t.putLong("boiler",boiler.asLong());
        if(cable!=null)t.putLong("cable",cable.asLong());
    }
    @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider lookup){
        super.loadAdditional(t,lookup);
        if(t.contains("townDisplay")){village=Math.clamp(t.getInt("townDisplay"),0,2);return;}
        if(t.contains("referral")){referral=t.getString("referral");scan=t.getString("scan");return;}
        if(t.contains("cargo"))slots.deserializeNBT(lookup,com.nucleolab.server.SavedValues.fixedSlots(t.getCompound("cargo"),slots));
        if(t.contains("energy"))battery.deserializeNBT(lookup,net.minecraft.nbt.IntTag.valueOf(Math.clamp(t.getInt("energy"),0,battery.getMaxEnergyStored())));
        progress=Math.max(0,t.getInt("progress"));cycles=Math.max(0,t.getInt("cycles"));burn=Math.max(0,t.getInt("burn"));
        unverified=Math.clamp(t.getInt("unverifiedFE"),0,energy());
        hydrogen=t.getBoolean("cleanFuel");
        waterUntil=Math.max(0,t.getLong("irrigationUntil"));
        hired=!t.getBoolean("invite");supplied=Math.max(0,t.getLong("supplied"));
        boiler=t.contains("boiler")?BlockPos.of(t.getLong("boiler")):null;
        cable=t.contains("cable")?BlockPos.of(t.getLong("cable")):null;
    }
}
