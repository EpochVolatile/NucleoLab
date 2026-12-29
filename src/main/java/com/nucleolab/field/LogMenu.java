package com.nucleolab.field;

import com.nucleolab.team.FacilityMenu;
import com.nucleolab.physics.field.FieldPhysics.Layer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

/** Snapshot, one code per metre, using the existing container synchronization. */
public final class LogMenu extends FacilityMenu {
    private final ContainerData data;
    private final BlockPos origin;
    public LogMenu(int id,Inventory inv){this(id,inv,null);}
    public LogMenu(int id,Inventory inv,BlockPos p){
        super(Field.LOG_MENU.get(),id);
        origin=p;
        var l=inv.player.level();
        data=new SimpleContainerData(l.getHeight()+2);
        if(p!=null){
            data.set(0,p.getY()-1);
            data.set(1,l.getMinBuildHeight());
            for(int y=top();y>=bottom();y--)data.set(2+top()-y,Survey.layer(l.getBlockState(p.atY(y))).ordinal());
        }
        addDataSlots(data);
        watch(inv.player,p);
    }
    public int top(){return data.get(0);}
    public int bottom(){return data.get(1);}
    public Layer layer(int y){return Layer.values()[data.get(2+top()-y)];}
    public static void open(ServerPlayer p,BlockPos pos){
        p.openMenu(new SimpleMenuProvider((id,inv,user)->new LogMenu(id,inv,pos),Field.RIG.get().getName()));
    }
    @Override public boolean stillValid(Player p){
        return origin==null || p.blockPosition().closerThan(origin,9) && p.level().isLoaded(origin)
                && p.level().getBlockState(origin).is(Field.RIG.get()) && p instanceof ServerPlayer viewer
                && com.nucleolab.team.Access.right(viewer,origin)!=com.nucleolab.team.AccessPolicy.Right.HIDDEN;
    }
    @Override public ItemStack quickMoveStack(Player p,int i){return ItemStack.EMPTY;}
}
