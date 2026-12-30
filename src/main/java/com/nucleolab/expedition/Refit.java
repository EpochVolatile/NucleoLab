package com.nucleolab.expedition;

import com.nucleolab.physics.expedition.RadiantBus;
import com.nucleolab.team.Access;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import static com.nucleolab.expedition.Polar.*;

/** Physical inventory in installation order. A dish stores an address, never a world reference. */
final class Refit {
    private final LinkedHashMap<Gear,ItemStack> rack=new LinkedHashMap<>();
    private BlockPos address,boring;
    private ResourceLocation dimension;
    private int ticks;

    int mask(){
        int n=0;
        for(var g:rack.keySet())n|=g.bit();
        return n;
    }
    boolean add(Rover car,ItemStack held){
        var gear=Gear.of(held);
        if(gear==null||rack.containsKey(gear)||!RunningGear.clearFor(car,gear))return false;
        rack.put(gear,held.split(1));
        return true;
    }
    ItemStack remove(){
        if(rack.isEmpty())return ItemStack.EMPTY;
        var slot=rack.pollLastEntry();
        if(slot.getKey()==Gear.DISH){address=null;dimension=null;}
        if(slot.getKey()==Gear.ARM)reset();
        return slot.getValue();
    }
    void pair(Level l,BlockPos pos){
        address=pos.immutable();
        dimension=l.dimension().location();
    }
    void transmit(ServerPlayer user,Transect.Point spot){
        var l=user.serverLevel();
        if(!rack.containsKey(Gear.DISH))return;
        boolean ok=address!=null&&l.dimension().location().equals(dimension)&&l.isLoaded(address)
                &&l.getBlockEntity(address) instanceof KiloDock dock&&dock.receive(user,spot);
        user.sendSystemMessage(msg(ok?"sent":"unsent"));
    }
    void reset(){ticks=0;boring=null;}
    boolean spinning(){return ticks>0&&ticks<RadiantBus.DRILL_TICKS;}
    private static boolean suitable(ServerLevel l,BlockState s){
        if(l.dimension()==Level.NETHER)return s.is(Blocks.NETHERRACK)||s.is(Blocks.BASALT)||s.is(Blocks.BLACKSTONE);
        if(l.dimension()==Level.END)return s.is(Blocks.END_STONE);
        return l.dimension()==Level.OVERWORLD&&(s.is(BlockTags.BASE_STONE_OVERWORLD)||s.is(Blocks.COBBLED_DEEPSLATE)
                ||s.is(Blocks.GRASS_BLOCK)||s.is(Blocks.DIRT));
    }
    void drill(Rover car,Cells cells){
        if(!rack.containsKey(Gear.ARM)||!car.stationary()||car.isInWater()||car.isInLava()
                ||!(car.getFirstPassenger() instanceof ServerPlayer p)||p.isSpectator()||!p.mayBuild()||!p.isAlive()
                ||p.containerMenu!=p.inventoryMenu||car.status()==Rover.Status.BORDER){reset();return;}
        // Tip is at the nose. Recheck terrain and permission at settlement, never break terrain.
        var tip=BlockPos.containing(car.position().add(RunningGear.offset(0,-.04,1.68,car.getYRot())));
        var l=p.serverLevel();
        if(!tip.equals(boring)){boring=tip;ticks=0;}
        if(ticks>=RadiantBus.DRILL_TICKS||!l.isLoaded(tip))return;
        if(ticks==0){
            if(!suitable(l,l.getBlockState(tip)))return;
            if(l.getChunkAt(tip).getData(SAMPLED)){
                ticks=RadiantBus.DRILL_TICKS;
                p.displayClientMessage(msg("spent"),true);
                return;
            }
        }
        if(++ticks<RadiantBus.DRILL_TICKS)return;
        var chunk=l.getChunkAt(tip);
        var rock=l.getBlockState(tip);
        if(chunk.getData(SAMPLED)||!suitable(l,rock)||!l.getWorldBorder().isWithinBounds(tip)
                ||!Access.ride(p,car,false)||!Access.write(p,tip))return;
        if(cells.charge()<RadiantBus.DRILL_FE){p.displayClientMessage(msg("drain"),true);ticks=0;return;}
        boolean hot=l.dimension()==Level.NETHER;
        if(hot&&!car.has(Gear.SHELL)){p.displayClientMessage(msg("hot"),true);return;}
        ItemStack sample;
        if(l.dimension()==Level.OVERWORLD){
            sample=CHIP.toStack();
            var strata=new ArrayList<net.minecraft.network.chat.Component>();
            strata.add(msg("location",tip.toShortString()));
            for(int i=0;i<=6;i+=2){
                var q=tip.below(i);
                if(l.isOutsideBuildHeight(q))break;
                var stone=l.getBlockState(q);
                // A bore log must not disclose buried machines or containers.
                if(stone.hasBlockEntity()||!Access.write(p,q))break;
                var material=com.nucleolab.field.Survey.layer(stone);
                if(!stone.isAir())strata.add(msg("layer",i,stone.getBlock().getName(),material.response));
            }
            sample.set(DataComponents.LORE,new ItemLore(strata));
        }else{
            var type=hot?CORE:PLATE;
            var rack=p.getInventory();
            ItemStack mount=ItemStack.EMPTY;
            for(int i=0;i<rack.getContainerSize();i++){
                var next=rack.getItem(i);
                if(next.is(type.asItem())&&!full(next)){mount=next;break;}
            }
            if(mount.isEmpty()){
                p.displayClientMessage(msg(hot?"huntHot":"huntEnd"),true);
                ticks=0;
                return;
            }
            sample=seal(mount.split(1));
            if(l.dimension()==Level.END)com.nucleolab.museum.Archive.signed(p,sample,com.nucleolab.museum.Piece.POLAR,"polar",tip.getY(),RadiantBus.DRILL_FE);
        }
        chunk.setData(SAMPLED,true);
        chunk.setUnsaved(true);
        cells.pay(RadiantBus.DRILL_FE);
        if(!p.addItem(sample))p.drop(sample,false);
        if(l.dimension()!=Level.OVERWORLD)Expedition.award(p,hot?"alloy":"cosmic");
        p.displayClientMessage(msg(l.dimension()==Level.OVERWORLD?"chip":hot?"alloy":"cosmic",tip.toShortString()),true);
    }

    void save(CompoundTag tag,HolderLookup.Provider registry){
        if(rack.isEmpty())return;
        var items=new ListTag();
        for(var stack:rack.values())items.add(stack.save(registry));
        tag.put("refit",items);
        if(address!=null&&dimension!=null&&rack.containsKey(Gear.DISH)){
            tag.putString("dockWorld",dimension.toString());
            tag.putLong("dockAt",address.asLong());
        }
    }
    void load(CompoundTag tag,HolderLookup.Provider registry){
        rack.clear();
        address=null;
        dimension=null;
        reset();
        var list=tag.getList("refit",Tag.TAG_COMPOUND);
        for(int i=0;i<Math.min(4,list.size());i++){
            var item=ItemStack.parseOptional(registry,list.getCompound(i));
            var gear=Gear.of(item);
            if(gear!=null&&item.getCount()==1)rack.putIfAbsent(gear,item);
        }
        if(rack.containsKey(Gear.DISH)&&tag.contains("dockAt")){
            address=BlockPos.of(tag.getLong("dockAt"));
            dimension=ResourceLocation.tryParse(tag.getString("dockWorld"));
        }
    }
}
