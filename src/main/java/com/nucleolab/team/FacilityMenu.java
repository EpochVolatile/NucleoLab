package com.nucleolab.team;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;

/** Append a display-only word after the existing readings. Server actions still
 * recheck the current player, source and linked controller independently. */
public abstract class FacilityMenu extends AbstractContainerMenu {
    private DataSlot notice;
    protected FacilityMenu(MenuType<?> type,int id){super(type,id);}

    protected final void watch(Player viewer,BlockPos station){
        notice=addDataSlot(new DataSlot(){
            private int value;
            @Override public int get(){
                if(!(viewer instanceof ServerPlayer user) || station==null)return value;
                int mode=Access.right(user,station)==AccessPolicy.Right.WRITE?0:1;
                return Access.waiting(user.serverLevel(),station)?mode|2:mode;
            }
            @Override public void set(int n){value=n;}
        });
    }
    public final boolean readOnly(){return notice!=null && (notice.get()&1)!=0;}
    public final boolean waiting(){return notice!=null && (notice.get()&2)!=0;}
}
