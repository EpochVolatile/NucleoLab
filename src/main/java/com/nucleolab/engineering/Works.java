package com.nucleolab.engineering;
import com.nucleolab.team.*;

import com.nucleolab.LabSounds;
import com.nucleolab.guide.ConstructionBook;
import com.nucleolab.physics.engineering.SiteWork;
import com.nucleolab.physics.engineering.SiteWork.Shift;
import com.nucleolab.power.EnergyBufferBlock;
import com.nucleolab.process.BatchLine;
import com.nucleolab.team.Access;
import com.nucleolab.team.AccessPolicy.Right;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import static com.nucleolab.engineering.Engineering.*;
import static com.nucleolab.engineering.WorksBlock.Design;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

public final class Works extends BlockEntity {
    private final Stores stores;
    private final BatchLine slip;
    private Project job;
    private int energy, cooldown;
    private String status="idle";
    private BlockPos trouble;
    private Item shortage;
    private Shift duty=Shift.CLEAR;
    private BlockPos lastShot, previous;
    private long flash=-100;
    public Works(BlockPos pos,BlockState state){
        super(WORKS.get(),pos,state);
        stores=design()==Design.STORES?new Stores(this):null;
        slip=design()==Design.SLIP?new BatchLine(this,1,false):null;
    }
    public WorksBlock.Design design(){return ((WorksBlock)getBlockState().getBlock()).design;}
    public Project project(){return job;}
    public int charge(){return energy;}
    public String status(){return status;}
    public BlockPos trouble(){return trouble;}
    public BlockPos seat(){return worldPosition.relative(getBlockState().getValue(HORIZONTAL_FACING).getOpposite());}
    public BlockPos lastShot(){return lastShot;}
    public BlockPos previous(){return previous;}
    public long flash(){return flash;}

    static void ports(RegisterCapabilitiesEvent e){
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK,WORKS.get(),
                (be,side)->be.design()==Design.CANNON||be.slip!=null?be.port:null);
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK,WORKS.get(),
                (be,side)->be.stores!=null?be.stores.pipe:be.slip!=null?be.slip.items:null);
    }
    private final IEnergyStorage port=new IEnergyStorage(){
        @Override public int getEnergyStored(){return Access.exposed(Works.this)?energy:0;}
        @Override public int getMaxEnergyStored(){return SiteWork.BUFFER;}
        @Override public boolean canReceive(){return Access.exposed(Works.this);}
        @Override public boolean canExtract(){return false;}
        @Override public int extractEnergy(int n,boolean simulate){return 0;}
        @Override public int receiveEnergy(int n,boolean simulate){
            if(n<=0||!canReceive())return 0;
            int k=Math.min(SiteWork.BUFFER-energy,n);
            if(!simulate&&k>0){energy+=k;setChanged();}
            return k;
        }
    };
    void spend(int cost){
        if(cost<0||cost>energy)throw new IllegalStateException("Site work overdraw");
        energy-=cost;setChanged();
    }
    private void topUp(ServerLevel l){
        if(energy>=SiteWork.BUFFER)return;
        for(var d:Direction.values()){
            var q=worldPosition.relative(d);
            if(!l.isLoaded(q)||!(l.getBlockEntity(q) instanceof EnergyBufferBlock.Entity buffer)||!Access.mayConnect(this,q))continue;
            int k=buffer.storage().extractEnergy(Math.min(512,SiteWork.BUFFER-energy),false);
            if(k>0){energy+=k;setChanged();break;}
        }
    }
    List<Stores> materials(ServerPlayer p) {
        List<Stores> bins=new ArrayList<>();
        var l=p.serverLevel();
        for(var d:Direction.values()){
            var q=worldPosition.relative(d);
            if(l.isLoaded(q) && l.getBlockEntity(q) instanceof Works w && w.stores!=null
                    && Access.right(p,q)==Right.WRITE && l.mayInteract(p,q)
                    && !com.nucleolab.command.PlannedPlacement.reserved(l,q))bins.add(w.stores);
        }
        return bins;
    }
    public Component first(){
        if(design()==Design.TABLE)return msg("recruit");
        if(stores!=null)return msg("stock",stores.getItems().stream().mapToInt(ItemStack::getCount).sum());
        if(slip!=null)return msg("dock_status",energy,slip.signal());
        return msg("progress",energy,job==null?0:job.surveyed(),job==null?0:job.total());
    }
    public Component second(){
        if(stores!=null)return msg("storage");
        if(slip!=null)return msg("dock_tip");
        if(design()==Design.TABLE)return msg("board_tip");
        var line=msg("state."+status);
        if(shortage!=null&&shortage!=Items.AIR)line.append(" · ").append(shortage.getDescription());
        if(trouble!=null)line.append(" · "+trouble.toShortString());
        if(duty==Shift.LIGHT||duty==Shift.RECOVERED)line.append(" · ").append(msg("shift."+duty.name()));
        return line;
    }
    static {
        com.nucleolab.climate.InfoPanelNet.registerHandler("works_cannon", (p, pos, btn) -> {
            if (p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= 100
                    && p.serverLevel().getBlockEntity(pos) instanceof Works w) {
                if (btn == 1 && w.job != null && Access.write(p, w)) w.cancel(p);
                w.explain(p);
            }
        });
    }

    public void explain(ServerPlayer p){
        if(!Access.view(p,this))return;
        var meters=new java.util.ArrayList<com.nucleolab.climate.InfoPanelNet.Meter>();
        meters.add(new com.nucleolab.climate.InfoPanelNet.Meter(
                Component.translatable("schoolui.nucleolab.meter.energy"),
                Component.literal(energy+" FE"), Math.clamp(energy/64000f,0f,1f),
                energy>0?com.nucleolab.climate.InfoPanelNet.CYAN:com.nucleolab.climate.InfoPanelNet.GOLD));
        if(job!=null&&job.total()>0){
            meters.add(new com.nucleolab.climate.InfoPanelNet.Meter(
                    Component.translatable("stationui.nucleolab.progress"),
                    Component.literal(job.surveyed()+" / "+job.total()),
                    Math.clamp(job.surveyed()/(float)job.total(),0f,1f), com.nucleolab.climate.InfoPanelNet.GREEN));
        }
        var lines=new java.util.ArrayList<Component>();
        lines.add(second());
        if(job!=null){
            lines.add(msg("site",ConstructionBook.get(job.drawing).title(),job.origin.toShortString(),job.installed()));
            if(job.engineer!=null&&p.serverLevel().getEntity(job.engineer) instanceof Villager v)
                lines.add(Crew.title(v));
        }
        var btns=new java.util.ArrayList<com.nucleolab.climate.InfoPanelNet.ButtonSpec>();
        if(job!=null&&Access.write(p,this))
            btns.add(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(1,Component.translatable("stationui.nucleolab.cancel_job"),true,true));
        btns.add(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(2,Component.translatable("stationui.nucleolab.refresh"),true,false));
        int accent=job==null?com.nucleolab.climate.InfoPanelNet.CYAN:shortage!=null&&shortage!=Items.AIR
                ?com.nucleolab.climate.InfoPanelNet.ALERT:com.nucleolab.climate.InfoPanelNet.GREEN;
        if(com.nucleolab.climate.InfoPanelNet.showInteractive(p,worldPosition,"works_cannon",
                getBlockState().getBlock().getName(),first(),meters,lines,Component.empty(),accent,btns))return;
        p.sendSystemMessage(first());p.sendSystemMessage(second());
        if(job!=null){
            say(p,"site",ConstructionBook.get(job.drawing).title(),job.origin.toShortString(),job.installed());
            if(job.engineer!=null&&p.serverLevel().getEntity(job.engineer) instanceof Villager v)
                p.sendSystemMessage(Crew.title(v));
        }
    }
    void use(ServerPlayer p){
        if(!Access.write(p,this)||!p.canInteractWithBlock(worldPosition,1))return;
        if(stores!=null){
            p.openMenu(new SimpleMenuProvider((id,inventory,user)->ChestMenu.sixRows(id,inventory,stores),
                    getBlockState().getBlock().getName()));
        }else if(slip!=null){
            if(p.getMainHandItem().isEmpty())slip.collect(p,p.isShiftKeyDown());
            else if(!slip.feedByHand(p,p.getMainHandItem()))say(p,"dock_tip");
        }else explain(p);
    }
    public boolean accept(ServerPlayer p,WorkOrder choice){
        if(design()!=Design.CANNON||!choice.cannon().equals(worldPosition)||p.level()!=level||!choice.allowed(p)
                ||isRemoved()||p.serverLevel().getBlockEntity(worldPosition)!=this)return false;
        if(job!=null){explain(p);return false;}
        var id=p.getMainHandItem().get(EMPLOYEE.get());
        Villager v=id!=null && p.serverLevel().getEntity(id) instanceof Villager villager?villager:null;
        if((id!=null || required()&&!p.isCreative())&&v==null){say(p,"find");return false;}
        var next=new Project(p.getUUID(),id,choice.sheet(),choice.origin(),choice.bearing());
        if(!Precision.permitted(p,next)){
            p.sendSystemMessage(com.nucleolab.team.Collective.text("repair"));return false;
        }
        int need=next.tier();
        if(v!=null){
            if(required()&&!p.isCreative()&&Crew.service(v).grade()<need){say(p,"grade",need);return false;}
            if(!Crew.post(p,v,this)){say(p,"find");return false;}
        }
        job=next;
        cooldown=0;
        hold("called",seat(),null);
        say(p,"start",ConstructionBook.get(job.drawing).title(),need,seat().toShortString());
        setChanged();return true;
    }
    public void cancel(ServerPlayer p){
        if(job==null){explain(p);return;}
        if(!Access.write(p,this) || !Crew.allowed(p,job.supervisor) && !p.getUUID().equals(Access.holder(this))){
            say(p,"team");return;
        }
        Crew.retire(this);job=null;duty=Shift.CLEAR;
        hold("idle",null,null);setChanged();say(p,"cancelled");
    }
    void hold(String code,BlockPos p,Item item){
        status=code;trouble=p;shortage=item;
    }
    void shoot(BlockPos target){
        long now=level.getGameTime();
        if(now-flash<4)return;
        previous=lastShot;lastShot=target;flash=now;
        level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),2);
        level.playSound(null,worldPosition,LabSounds.RIVET.get(),SoundSource.BLOCKS,.32f,1.03f+level.random.nextFloat()*.16f);
    }
    void sign(ServerPlayer p,BlockPos location,Item core,int count){
        var name=job.engineer!=null&&p.serverLevel().getEntity(job.engineer) instanceof Villager v
                ?Crew.name(v):p.getName();
        var certificate=PROOF.toStack();
        List<Component> lines=new ArrayList<>();
        lines.add(ConstructionBook.get(job.drawing).title());
        if(core!=null)lines.add(core.getDescription());
        lines.add(msg("sign",name,job.tier()));
        lines.add(Component.literal(level.dimension().location()+" · "+location.toShortString()));
        lines.add(msg("receipt",level.getGameTime(),count));
        certificate.set(DataComponents.LORE,new ItemLore(List.copyOf(lines)));
        ItemHandlerHelper.giveItemToPlayer(p,certificate);
    }
    void finish(ServerPlayer p,boolean success){
        Villager v=job.engineer!=null&&p.serverLevel().getEntity(job.engineer) instanceof Villager employee?employee:null;
        if(success){
            var title=ConstructionBook.get(job.drawing).title();
            if(v!=null && job.tier()<=Crew.service(v).grade()){
                Crew.complete(v,job,p);
                if(job.qualifies())com.nucleolab.team.Collective.record(p,"works/"+job.drawing);
                p.sendSystemMessage(Crew.title(v));
            }
            LabSounds.play(this,LabSounds.CALIBRATED);
            say(p,"completed",title);if(!job.drawing.startsWith("install_"))award(p,"commission");
            if(v!=null&&Crew.service(v).grade()==3)award(p,"master");
        }else say(p,"no_work");
        Crew.retire(this);
        if(success&&v!=null)Escort.recall(v,p);
        job=null;duty=Shift.CLEAR;
        hold(success?"complete":"idle",null,null);setChanged();
    }
    void tick(){
        if(!(level instanceof ServerLevel l)||isRemoved())return;
        var time=l.getGameTime();
        if((time+worldPosition.asLong())%4==0)topUp(l);
        boolean active;
        if(slip!=null){
            if(slip.tick(l,energy,this::spend,r->true))LabSounds.play(this,LabSounds.CALIBRATED);
            active=slip.signal()>0;
        }else{
            if(job!=null&&cooldown--<=0){
                cooldown=9;
                var p=l.getServer().getPlayerList().getPlayer(job.supervisor);
                work(p);
            }
            active=job!=null && time-flash<12;
        }
        if(getBlockState().getValue(LIT)!=active)l.setBlock(worldPosition,getBlockState().setValue(LIT,active),2);
    }
    public void work(ServerPlayer p) {
        if(job==null || !(level instanceof ServerLevel l) || isRemoved())return;
        Villager v=job.engineer!=null&&l.getEntity(job.engineer) instanceof Villager worker?worker:null;
        if(p==null || p.level()!=level || !p.getUUID().equals(job.supervisor) || !p.isAlive() || p.isSpectator()
                || !p.mayBuild() || Access.right(p,worldPosition)!=Right.WRITE || !l.mayInteract(p,worldPosition)
                || com.nucleolab.command.PlannedPlacement.reserved(l,worldPosition)){
            if(v!=null)Crew.standDown(v);
            hold("owner",null,null);return;
        }
        if(!l.getBlockState(worldPosition.above()).is(com.nucleolab.NucleoLab.STATION_TOP.get())){
            if(v!=null)Crew.standDown(v);
            hold("occupied",worldPosition.above(),null);return;
        }
        if(l.hasNeighborSignal(worldPosition)){
            if(v!=null)Crew.standDown(v);
            hold("redstone",null,null);return;
        }
        boolean need=required()&&!p.isCreative();
        if(v==null&&(need||job.engineer!=null)){
            hold("absent",seat(),null);return;
        }
        int grade=3;
        if(v!=null){
            if(!Crew.engineer(v)||!Crew.at(v,this)||!Crew.allowed(p,v)||!v.isAlive()){
                Crew.standDown(v);hold("absent",seat(),null);return;
            }
            grade=Crew.service(v).grade();
            if(need&&grade<job.tier()){
                Crew.standDown(v);hold("grade",null,null);return;
            }
            if(!l.isLoaded(seat())){Crew.standDown(v);hold("chunk",seat(),null);return;}
            duty=Crew.shift(l,this,v,p);
            if(duty==Shift.SHELTER||duty==Shift.MEDICAL){
                hold(duty==Shift.SHELTER?"danger":"leave",null,null);return;
            }
            if(!Crew.stationed(v,this)){
                hold("called",seat(),null);return;
            }
        }
        if(Progression.grid.getAsBoolean()&&!p.isCreative()&&java.util.Set.of("heps_ring","xfel_facility","orbital_station").contains(job.drawing)
                &&!Utility.adjacent(this)){
            hold("power",null,null);p.displayClientMessage(Collective.text("weak"),true);return;
        }
        var pace=SiteWork.pace(grade,energy,duty);
        if(pace.panels()==0){hold("power",null,null);return;}
        boolean sick=Community.overdue(l,worldPosition);
        boolean fast=Collective.benefit(p,8);
        boolean assistance=Collective.ledger(l,p.getUUID()).rank()>=2;
        pace=SiteWork.support(pace,sick,fast,assistance);
        cooldown=pace.interval()-1;
        if(sick&&l.getGameTime()%40<5)p.displayClientMessage(Collective.text("case"),true);
        job.advance(this,p,pace.panels());
    }
    void removeContents(){
        Crew.retire(this);
        if(stores!=null)Containers.dropContents(level,worldPosition,stores);
        if(slip!=null)slip.drop();
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider r){
        super.saveAdditional(tag,r);
        if(stores!=null)ContainerHelper.saveAllItems(tag,stores.getItems(),r);
        if(slip!=null)slip.save(tag,r);
        if(energy>0)tag.putInt("ReserveFE",energy);
        if(job!=null){var n=new CompoundTag();job.save(n);tag.put("Project",n);}
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider r){
        super.loadAdditional(tag,r);
        if(stores!=null)ContainerHelper.loadAllItems(tag,stores.getItems(),r);
        if(slip!=null)slip.load(tag,r,false);
        energy=Math.clamp(tag.getInt("ReserveFE"),0,SiteWork.BUFFER);
        job=design()==Design.CANNON?Project.read(tag.getCompound("Project")):null;
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r){
        var n=new CompoundTag();
        if(lastShot!=null){n.putLong("Aim",lastShot.asLong());n.putLong("Strike",flash);}
        return n;
    }
    @Override public void handleUpdateTag(CompoundTag tag,HolderLookup.Provider r){
        if(tag.contains("Aim")){
            previous=lastShot;lastShot=BlockPos.of(tag.getLong("Aim"));
            flash=tag.getLong("Strike");
        }
    }
    @Override public void onDataPacket(net.minecraft.network.Connection connection, ClientboundBlockEntityDataPacket packet,
            HolderLookup.Provider lookup){handleUpdateTag(packet.getTag(),lookup);}
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
}
