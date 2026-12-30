package com.nucleolab.engineering;

import com.nucleolab.guide.Survey;
import com.nucleolab.machine.ArcSection;
import com.nucleolab.team.Access;
import java.util.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/** A physical six-row stores bin. A human operator can always recover supplies.
 * Anonymous automation can recover empty buckets, never the building stock. */
final class Stores extends SimpleContainer {
    final Works owner;
    Stores(Works owner){
        super(54);
        this.owner=owner;
        addListener(c->owner.setChanged());
    }
    @Override public boolean stillValid(Player p){
        return !owner.isRemoved() && owner.getLevel()==p.level() && p.isAlive() && !p.isSpectator()
                && p.canInteractWithBlock(owner.getBlockPos(),1) && Access.write(p,owner);
    }
    static boolean buildingMaterial(ItemStack stack) {
        if (stack.isEmpty() || stack.has(DataComponents.BLOCK_ENTITY_DATA)) return false;
        // Never erase someone's labelled chest, a filled container or a loaded battery.
        if (!stack.getComponentsPatch().isEmpty() && !(stack.getComponentsPatch().size()==1
                && stack.has(DataComponents.BLOCK_STATE) && stack.getItem() instanceof BlockItem item
                && item.getBlock() instanceof ArcSection)) return false;
        return stack.getItem() instanceof BlockItem || stack.is(Items.WATER_BUCKET) || stack.is(Items.LAVA_BUCKET);
    }
    @Override public boolean canPlaceItem(int slot,ItemStack stack){return buildingMaterial(stack);}
    final IItemHandler pipe=new IItemHandler(){
        private final InvWrapper inventory=new InvWrapper(Stores.this);
        private boolean available(int slot){return slot>=0 && slot<getSlots() && !busy && Access.exposed(owner);}
        @Override public int getSlots(){return getContainerSize();}
        @Override public int getSlotLimit(int slot){return 64;}
        @Override public ItemStack getStackInSlot(int slot){return available(slot)?getItem(slot).copy():ItemStack.EMPTY;}
        @Override public boolean isItemValid(int slot,ItemStack stack){return available(slot) && buildingMaterial(stack);}
        @Override public ItemStack insertItem(int slot,ItemStack stack,boolean simulate){
            return isItemValid(slot,stack)?inventory.insertItem(slot,stack.copy(),simulate):stack;
        }
        @Override public ItemStack extractItem(int slot,int n,boolean simulate){
            if(!available(slot)||n<=0||!getItem(slot).is(Items.BUCKET))return ItemStack.EMPTY;
            return inventory.extractItem(slot,n,simulate).copy();
        }
    };
    private boolean busy;
    private void returnBucket(int freed){
        for(int slot=0;slot<getContainerSize();slot++){
            var current=getItem(slot);
            if(current.is(Items.BUCKET) && current.getComponentsPatch().isEmpty() &&
                    current.getCount()<current.getMaxStackSize()){
                current.grow(1);setChanged();return;
            }
        }
        // A full bucket consumes the whole slot. Never lose the last empty one.
        setItem(freed,new ItemStack(Items.BUCKET));
    }

    /** Build the debit before touching any stack, including allocations across two
     * slots for a double slab. Commit only after all its world cells were installed. */
    static final class Bill {
        private record Source(Stores bin,int slot,ItemStack quoted) {}
        private final Map<Source,Integer> debits=new LinkedHashMap<>();
        private final List<Stores> stores;
        Bill(List<Stores> stores){this.stores=stores;}
        boolean cover(Survey.Cell cell) {
            int left = cell.quantity();
            if(left==0)return true;
            for(var box:stores){
                if(box.busy||box.owner.isRemoved())continue;
                for(int i=0;i<box.getContainerSize();i++){
                    var stack=box.getItem(i);
                    if(!stack.is(cell.item()) || !buildingMaterial(stack)) continue;
                    var src=new Source(box,i,stack);
                    int available=stack.getCount()-debits.getOrDefault(src,0);
                    if(available<=0)continue;
                    int n=Math.min(available,left);
                    debits.merge(src,n,Integer::sum);
                    left-=n;
                    if(left==0)return true;
                }
            }
            return false;
        }
        boolean lockDuring(java.util.function.BooleanSupplier install){
            if(stores.stream().anyMatch(b->b.busy||b.owner.isRemoved()))return false;
            for(var bin:stores)bin.busy=true;
            try{
                return install.getAsBoolean();
            }finally{for(var bin:stores)bin.busy=false;}
        }

        // A claim/mod callback can remove the stores during the placement event.
        // Revalidate all sources at once before committing any of the debits.
        boolean debit(ServerPlayer player){
            for(var e:debits.entrySet()){
                var src=e.getKey();
                var box=src.bin;
                var current=box.getItem(src.slot);
                if(!box.busy||box.owner.isRemoved()||!Access.write(player,box.owner)
                        ||current!=src.quoted||current.getCount()<e.getValue()||!buildingMaterial(current))return false;
            }
            for(var e:debits.entrySet()){
                var src=e.getKey();
                var used=src.bin.removeItem(src.slot,e.getValue());
                if(used.is(Items.WATER_BUCKET)||used.is(Items.LAVA_BUCKET))src.bin.returnBucket(src.slot);
            }
            return true;
        }
    }
}
