package com.nucleolab.facility;

import com.nucleolab.team.Access;
import com.nucleolab.team.FacilityMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.*;

/** The trays mirror server stacks. No click, hotbar shortcut or quick craft changes them. */
public class InstrumentMenu extends FacilityMenu {
    private final Instrument station;
    private final Player user;
    private final int[] values;
    protected InstrumentMenu(MenuType<?> type,int id,Player player,Instrument station,int count,int x,int y){
        super(type,id);
        this.station=station;user=player;
        var trays=station==null?new ItemStackHandler(4):station.bins;
        for(int index=0;index<4;index++)addSlot(new SlotItemHandler(trays,index,x+index*22+(index>=2?13:0),y){
            @Override public boolean mayPickup(Player p){return false;}
            @Override public boolean mayPlace(ItemStack s){return false;}
        });
        values=new int[count];
        for(int i=0;i<count;i++){
            final int index=i;
            addDataSlot(new DataSlot(){
                @Override public int get(){return word(index);}
                @Override public void set(int v){values[index]=v;}
            });
        }
        watch(player,station==null?null:station.getBlockPos());
    }
    public int word(int index){return station!=null?station.meter(index):values[index];}
    public int wide(int low){return (word(low)&65535)|(word(low+1)<<16);}
    @Override public void clicked(int index,int button,ClickType kind,Player p){}
    @Override public ItemStack quickMoveStack(Player p,int index){return ItemStack.EMPTY;}
    @Override public boolean stillValid(Player p){
        return station==null || user==p && p instanceof ServerPlayer sp && station.near(sp) && Access.view(sp,station);
    }
    @Override public boolean clickMenuButton(Player p,int id){
        return station!=null && p instanceof ServerPlayer sp && p.containerMenu==this && stillValid(p)
                && Access.write(sp,station) && station.button(sp,id);
    }
}
