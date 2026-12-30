package com.nucleolab.museum;

import com.nucleolab.team.Access;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.items.*;
import static com.nucleolab.museum.Museum.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

/** Only the silhouette is public. Attribution and measurements use the protected HUD and menu. */
public final class Cabinet extends BlockEntity {
    private ItemStack object=ItemStack.EMPTY;
    private Stamp presentation;
    private boolean outgoing;
    private final Port port=new Port();

    public Cabinet(BlockPos p,BlockState s){super(CABINET.get(),p,s);}
    public boolean wall(){return ((Showcase)getBlockState().getBlock()).wall;}
    /** An opt-in exhibition dais. Do not probe or ticket absent neighbouring chunks. */
    public boolean dais(){
        if(level==null || wall())return false;
        var below=worldPosition.below();
        if(!level.getBlockState(below).is(net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE))return false;
        for(var d:Direction.Plane.HORIZONTAL){
            var at=below.relative(d);
            var corner=at.relative(d.getClockWise());
            if(!level.isLoaded(at) || !level.isLoaded(corner)
                    || !level.getBlockState(at).is(net.minecraft.world.level.block.Blocks.SEA_LANTERN)
                    || !level.getBlockState(corner).is(net.minecraft.world.level.block.Blocks.WAXED_CUT_COPPER))return false;
        }
        return true;
    }
    // A film changes the public silhouette only. Do not broadcast per-shot settings or attribution.
    private int filmShape;
    public int filmShape(){
        var shot=object.get(com.nucleolab.xfel.Xfel.SHOT.get());
        return shot==null?filmShape:shot.material().ordinal();
    }
    // Only the protected page of a mounted original carries a replay. Study prints
    // retain catalogue data but cannot reconstruct or grant the observation.
    com.nucleolab.physics.orbital.SkySurvey.Watch watch(){
        return Piece.original(object)==Piece.BURST?object.get(com.nucleolab.orbital.Orbit.SKY.get()):null;
    }
    public Stamp label(){return presentation;}
    public boolean occupied(){return !object.isEmpty();}
    public boolean outgoing(){return outgoing;}
    public Component first(){return presentation==null?text(dais()?"dais":"empty"):presentation.title().copy().append("  ").append(presentation.credit());}
    public Component second(){return presentation==null?text("invite"):outgoing?text("outgoing"):presentation.values();}
    boolean near(ServerPlayer p){
        return !isRemoved() && level==p.level() && p.isAlive() && level.isLoaded(worldPosition)
                && level.getBlockEntity(worldPosition)==this && p.canInteractWithBlock(worldPosition,1)
                && !com.nucleolab.command.PlannedPlacement.reserved(p.serverLevel(),worldPosition);
    }
    public void visit(ServerPlayer p){if(near(p) && Access.view(p,this)){com.nucleolab.team.Collective.info(p);ExhibitMenu.open(p,this);}}
    public boolean offer(ServerPlayer p,ItemStack stack){
        if(!near(p) || !Access.write(p,this) || stack!=p.getMainHandItem() && stack!=p.getOffhandItem()
                || Stamp.read(stack)==null)return false;
        if(occupied()){visit(p);return false;}
        set(stack.split(1));
        congratulate(p);
        return true;
    }
    private void record(ServerPlayer p){
        if(presentation!=null&&presentation.acquired()>=0&&!"study".equals(presentation.source())){
            var kind=presentation.piece();
            var book=com.nucleolab.team.Collective.refresh(p);
            if(Archive.entry(p,kind)!=null || book.has("collection/"+kind.id())
                    || kind==Piece.HONOUR && com.nucleolab.physics.safety.Defence.CASES.stream()
                        .anyMatch(c->c.ordinal()==presentation.mode()&&book.has("drill/"+c.id()+"/3")))
                com.nucleolab.team.Collective.record(p,"show/"+(kind.particle()?"particle":kind.id()));
        }
    }
    private void congratulate(ServerPlayer p){
        record(p);
        if(presentation!=null && presentation.acquired()>=0)Archive.award(p,"curator");
        p.displayClientMessage(text("mounted",presentation==null?object.getHoverName():presentation.title()),true);
    }
    void copy(ServerPlayer p,Stamp stamp){
        if(!occupied()){set(stamp.item());congratulate(p);}
    }
    void take(ServerPlayer p){
        var item=object;
        set(ItemStack.EMPTY);
        ItemHandlerHelper.giveItemToPlayer(p,item);
    }
    void release(){outgoing=!outgoing;setChanged();}
    void eject(){
        if(!occupied())return;
        var drop=object;
        object=ItemStack.EMPTY;
        presentation=null;
        outgoing=false;
        Block.popResource(level,worldPosition,drop);
    }
    /** Pre-labelled models for the museum tour carry no measurement or discovery. */
    public void study(Piece piece){
        if(!occupied() && level!=null && !level.isClientSide)set(Stamp.study(piece).item());
    }
    private void set(ItemStack item){
        object=item;
        outgoing=false;
        presentation=Stamp.read(item);
        setChanged();
        var s=getBlockState();
        var update=s.setValue(LIT,presentation!=null);
        if(s!=update)level.setBlock(worldPosition,update,Block.UPDATE_ALL);
        else level.sendBlockUpdated(worldPosition,s,s,Block.UPDATE_CLIENTS);
    }
    static void ports(RegisterCapabilitiesEvent e){
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK,CABINET.get(),(cabinet,side)->cabinet.port);
    }
    /** Holding a cached handler never bypasses a newly keyed case. No extraction until explicitly released. */
    private final class Port implements IItemHandler {
        private boolean active(){return level instanceof net.minecraft.server.level.ServerLevel && Access.exposed(Cabinet.this);}
        public int getSlots(){return 1;}
        public int getSlotLimit(int slot){return slot==0?1:0;}
        public boolean isItemValid(int slot,ItemStack s){return slot==0 && Stamp.read(s)!=null;}
        public ItemStack getStackInSlot(int slot){return slot==0 && active()?object.copy():ItemStack.EMPTY;}
        public ItemStack insertItem(int slot,ItemStack s,boolean simulate){
            if(!active() || occupied() || !isItemValid(slot,s))return s;
            if(!simulate)set(s.copyWithCount(1));
            return s.copyWithCount(s.getCount()-1);
        }
        public ItemStack extractItem(int slot,int amount,boolean simulate){
            if(slot!=0 || amount<1 || !active() || !outgoing || !occupied())return ItemStack.EMPTY;
            var one=object.copyWithCount(1);
            if(!simulate)set(object.copyWithCount(object.getCount()-1));
            return one;
        }
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider r){
        super.saveAdditional(tag,r);
        if(occupied())tag.put("Display",object.save(r));
        if(outgoing)tag.putBoolean("Release",true);
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider r){
        super.loadAdditional(tag,r);
        object=ItemStack.parseOptional(r,tag.getCompound("Display"));
        presentation=Stamp.read(object);
        outgoing=occupied() && tag.getBoolean("Release");
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r){
        var t=new CompoundTag();
        if(presentation!=null){
            t.putString("Silhouette",presentation.kind());
            if(presentation.piece()==Piece.MOVIE)t.putByte("Model",(byte)filmShape());
        }
        return t;
    }
    @Override public void handleUpdateTag(CompoundTag t,HolderLookup.Provider r){
        var piece=Piece.find(t.getString("Silhouette"));
        presentation=piece==null?null:Stamp.study(piece);
        filmShape=piece==Piece.MOVIE?Math.clamp(t.getByte("Model"),0,2):0;
    }
    @Override public void onDataPacket(net.minecraft.network.Connection c,ClientboundBlockEntityDataPacket packet,
                                        HolderLookup.Provider r){handleUpdateTag(packet.getTag(),r);}
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
}
