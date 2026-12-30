package com.nucleolab.orbital;

import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.grid.*;
import com.nucleolab.megascience.MegascienceContent;
import com.nucleolab.physics.climate.Dispatch;
import com.nucleolab.physics.expedition.RadiantBus;
import com.nucleolab.physics.orbital.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.*;
import static com.nucleolab.physics.orbital.StationKeeping.*;

/** Slot 0 is the physical removable drawer. Only unopened rods and xenon
 * doses are returnable. Active fuel and gas belong to this power pod. */
final class FlightStores extends ItemStackHandler {
    private final Helm helm;
    private int fuel,gas;
    FlightStores(Helm helm){super(3);this.helm=helm;}
    @Override protected void onContentsChanged(int index){helm.setChanged();}
    @Override public int getSlotLimit(int i){return i==0?1:64;}
    @Override public boolean isItemValid(int i,ItemStack s){
        return switch(i){
            case 0->s.is(Grid.PACK.get());
            case 1->s.is(FrontierContent.CARBIDE_NTR_FUEL_ROD.get());
            case 2->s.is(MegascienceContent.LIQUID_XENON_BOTTLE.get());
            default->false;
        };
    }
    int count(int i){return getStackInSlot(i).getCount();}
    boolean load(ItemStack s){
        for(int i=0;i<3;i++)if(isItemValid(i,s) && insertItem(i,s.copyWithCount(1),false).isEmpty()){
            s.shrink(1);return true;
        }
        return false;
    }
    void release(int i,ServerPlayer user){
        var drop=extractItem(i,64,false);
        if(drop.isEmpty())return;
        if(user!=null)ItemHandlerHelper.giveItemToPlayer(user,drop);
        else{
            var p=helm.getBlockPos();
            Containers.dropItemStack(helm.getLevel(),p.getX()+.5,p.getY()+.5,p.getZ()+.5,drop);
        }
    }
    int energy(){return Pack.charge(getStackInSlot(0));}
    int fuel(){return fuel;}
    int gas(){return gas;}
    boolean hasDrawer(){return isItemValid(0,getStackInSlot(0));}
    void debit(int amount){
        if(amount==0)return;
        if(amount<0||amount>energy())throw new IllegalArgumentException("Dock budget");
        Pack.set(getStackInSlot(0),energy()-amount);
        helm.setChanged();
    }
    int topUp(int amount){
        if(!hasDrawer())return 0;
        int paid=Math.min(amount,Dispatch.STORAGE-energy());
        if(paid>0)Pack.set(getStackInSlot(0),energy()+paid);
        return paid;
    }
    boolean canBurn(int phase){return gas>=propellant(phase) || count(2)>0;}
    boolean canSupply(int need,int inlet){
        return hasDrawer() && energy()+Math.min(inlet,Dispatch.STORAGE-energy())
                + Math.min(HeatLoop.CAPACITY,fuel+(count(1)>0?RadiantBus.ROD_FE:0))>=need;
    }
    HeatLoop.Flow dispatch(HeatLoop.Site site,double kelvin,int faces,int phase,int cost,boolean usePower,boolean useXenon){
        boolean boost=phase(phase)==Phase.BOOST;
        // Quote a fresh element, but only open it on the first successful
        // tick that actually draws on it. A hot trip must leave stores intact.
        int offered=fuel+(count(1)>0?RadiantBus.ROD_FE:0);
        var flow=HeatLoop.step(site,kelvin,faces,usePower?energy():Dispatch.STORAGE,
                usePower?offered:HeatLoop.CAPACITY,true,boost,cost);
        if(!flow.powered() || flow.hot())return flow;
        if(usePower){
            if(flow.fuelUsed()>fuel){
                extractItem(1,1,false);
                fuel+=RadiantBus.ROD_FE;
            }
            fuel-=flow.fuelUsed();
            Pack.set(getStackInSlot(0),flow.stored());
        }
        if(boost && useXenon){
            int used=propellant(phase);
            if(gas<used){
                if(count(2)==0)throw new IllegalStateException("No xenon");
                extractItem(2,1,false);
                gas+=TANK_UG;
            }
            gas-=used;
        }
        return flow;
    }
    void save(CompoundTag n,HolderLookup.Provider registry){
        n.put("pod",serializeNBT(registry));
        n.putInt("rodFE",fuel);n.putInt("xenonUg",gas);
    }
    void load(CompoundTag n,HolderLookup.Provider registry){
        var stacks=n.getCompound("pod").copy();
        stacks.putInt("Size",3);
        deserializeNBT(registry,stacks);
        fuel=Math.clamp(n.getInt("rodFE"),0,RadiantBus.ROD_FE+HeatLoop.CAPACITY-1);
        gas=Math.clamp(n.getInt("xenonUg"),0,TANK_UG+propellant(0));
    }
}
