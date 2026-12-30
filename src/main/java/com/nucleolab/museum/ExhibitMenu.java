package com.nucleolab.museum;

import com.nucleolab.physics.orbital.SkySurvey.Watch;
import com.nucleolab.team.Access;
import com.nucleolab.team.AccessPolicy;
import com.nucleolab.team.FacilityMenu;
import java.util.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.ItemStack;
import static com.nucleolab.museum.Museum.*;

public final class ExhibitMenu extends FacilityMenu {
    public static final int PRICE=8, TAKE=0, RELEASE=1, GLASS=2, GRANT=2+64;
    public record Page(boolean mounted,boolean outgoing,boolean curator,boolean copying,int credits,int plates,
                       List<Stamp> items,Watch watch){
        public Page(boolean mounted,boolean outgoing,boolean curator,boolean copying,int credits,int plates,List<Stamp> items){
            this(mounted,outgoing,curator,copying,credits,plates,items,null);
        }
        private static boolean chart(boolean mounted,List<Stamp> items){
            return mounted && items.size()==1 && items.getFirst().piece()==Piece.BURST;
        }
        void write(RegistryFriendlyByteBuf b){
            b.writeBoolean(mounted);b.writeBoolean(outgoing);b.writeBoolean(curator);b.writeBoolean(copying);
            b.writeVarInt(credits);b.writeVarInt(plates);b.writeVarInt(items.size());
            for(var item:items)Stamp.STREAM.encode(b,item);
            if(chart(mounted,items)){
                b.writeBoolean(watch!=null);
                if(watch!=null){b.writeVarInt(watch.number());b.writeBoolean(watch.deep());}
            }
        }
        static Page read(RegistryFriendlyByteBuf b){
            boolean mounted=b.readBoolean(), outgoing=b.readBoolean(), curator=b.readBoolean(), copying=b.readBoolean();
            int credits=b.readVarInt(), plates=b.readVarInt(), n=b.readVarInt();
            if(n<0 || n>(mounted?1:Piece.ALL.size()))throw new IllegalArgumentException("Invalid gallery page");
            var items=new ArrayList<Stamp>();
            for(int i=0;i<n;i++){
                var record=Stamp.STREAM.decode(b);
                if(record.valid())items.add(record);
            }
            var watch=chart(mounted,items) && b.readBoolean()?new Watch(b.readVarInt(),b.readBoolean()):null;
            return new Page(mounted,outgoing,curator,copying,credits,plates,List.copyOf(items),watch);
        }
    }
    public final Page page;
    private final Cabinet stand;
    private final Stamp initial;
    private final Player viewer;
    public ExhibitMenu(int id,Inventory inv,RegistryFriendlyByteBuf buffer){this(id,inv,null,Page.read(buffer));}
    private ExhibitMenu(int id,Inventory inv,Cabinet stand,Page page){
        super(CARD.get(),id);
        this.stand=stand;
        this.page=page;
        this.viewer=inv.player;
        initial=stand==null?null:stand.label();
        watch(viewer,stand==null?null:stand.getBlockPos());
    }
    private static int suitable(ServerPlayer p,Cabinet c){
        var jobs=com.nucleolab.process.ProcessRecipe.at(p.level(),c.getBlockState().getBlock());
        var inv=p.getInventory();
        int total=0;
        for(int i=0;i<inv.getContainerSize();i++){
            var candidate=inv.getItem(i);
            if(jobs.stream().anyMatch(r->r.accepts(0,candidate,p.level().getGameTime())))total+=candidate.getCount();
        }
        return total;
    }
    static void open(ServerPlayer p,Cabinet c){
        boolean curator=!p.isSpectator() && Access.right(p,c.getBlockPos())==AccessPolicy.Right.WRITE;
        var entries=c.label()!=null?List.of(c.label()):curator?Archive.list(p):List.<Stamp>of();
        var page=new Page(c.occupied(),c.outgoing(),curator,collect.getAsBoolean(),Archive.balance(p),
                suitable(p,c),entries,c.watch());
        p.openMenu(new SimpleMenuProvider((id,inv,who)->new ExhibitMenu(id,inv,c,page),
                c.dais()?text("dais"):c.getBlockState().getBlock().getName()),page::write);
    }
    @Override public boolean stillValid(Player p){
        if(stand==null)return true;
        return p==viewer && p instanceof ServerPlayer user && stand.near(user) && Access.view(user,stand)
                && initial==stand.label() && stand.occupied()==page.mounted && stand.outgoing()==page.outgoing;
    }
    @Override public ItemStack quickMoveStack(Player p,int slot){return ItemStack.EMPTY;}
    @Override public boolean clickMenuButton(Player player,int id){
        if(stand==null || !(player instanceof ServerPlayer p) || p.containerMenu!=this
                || !stillValid(p) || !page.curator || !Access.write(p,stand))return false;
        if(page.mounted){
            if(id==TAKE)stand.take(p);
            else if(id==RELEASE)stand.release();
            else return false;
        }else{
            if(!page.copying || !collect.getAsBoolean() || id<GLASS)return false;
            boolean grant=id>=GRANT;
            int index=id-(grant?GRANT:GLASS);
            if(index<0 || index>=page.items.size())return false;
            var stamp=page.items.get(index);
            if(stamp.piece()==Piece.HONOUR || !stamp.equals(Archive.entry(p,stamp.piece())))return false;
            var jobs=com.nucleolab.process.ProcessRecipe.at(p.level(),stand.getBlockState().getBlock()).stream()
                    .filter(r->r.mode()==com.nucleolab.process.ProcessSpec.Mode.EXHIBIT
                            && r.products().getFirst().is(stamp.piece().blank().getItem())).toList();
            if(jobs.isEmpty()){p.displayClientMessage(text("no.recipe"),true);return false;}
            if(!p.isCreative()){
                if(grant){
                    if(!Archive.spend(p,PRICE))return false;
                }else{
                    var inv=p.getInventory();
                    int i=0;
                    while(i<inv.getContainerSize()){
                        var candidate=inv.getItem(i);
                        if(jobs.stream().anyMatch(job->job.accepts(0,candidate,p.level().getGameTime())))break;
                        i++;
                    }
                    if(i==inv.getContainerSize()){p.displayClientMessage(text("no.plate"),true);return false;}
                    inv.removeItem(i,1);
                }
            }
            stand.copy(p,stamp);
        }
        p.closeContainer();
        return true;
    }
}
