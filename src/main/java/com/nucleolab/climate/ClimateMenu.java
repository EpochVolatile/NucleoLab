package com.nucleolab.climate;

import com.nucleolab.team.FacilityMenu;
import com.nucleolab.physics.climate.Atmosphere;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class ClimateMenu extends FacilityMenu {
    private final ContainerData values;
    private final BlockPos origin;
    private final Player viewer;
    public ClimateMenu(int id,Inventory inv){this(id,inv,null);}
    public ClimateMenu(int id,Inventory inv,BlockPos pos){
        super(ClimateContent.MENU.get(),id);origin=pos;viewer=inv.player;
        values=new SimpleContainerData(6);addDataSlots(values);
        watch(inv.player,pos);
        if(pos!=null){
            var level=(ServerLevel)inv.player.level();
            var d=ClimateData.get(level);
            this.level=level;this.data=d;
            sample();
        }
    }
    private ServerLevel level;
    private ClimateData data;
    private void sample(){
        values.set(0,(int)Math.round(data.ppm()*10));
        values.set(1,(int)Math.round(Atmosphere.warming(data.ppm())*100));
        values.set(2,(int)Math.round(data.pm(level,origin)));
        values.set(3,(int)Math.round(data.share()));
        values.set(4,data.stage().ordinal());values.set(5,!ClimateData.enabled()?2:data.harvest()?1:0);
    }
    public int at(int index){return values.get(index);}
    @Override public void broadcastChanges(){if(level!=null && level.getGameTime()%10==0)sample();super.broadcastChanges();}
    public static void open(ServerPlayer p,BlockPos pos){
        p.openMenu(new SimpleMenuProvider((id,inv,user)->new ClimateMenu(id,inv,pos),ClimateContent.Kind.OBSERVER.get().getName()));
    }
    @Override public boolean stillValid(Player p){
        return origin==null || p==viewer && p.isAlive() && !p.isRemoved() && p.level()==level && level.isLoaded(origin) && p.blockPosition().closerThan(origin,9)
            && p instanceof ServerPlayer viewer && com.nucleolab.team.Access.right(viewer,origin)!=com.nucleolab.team.AccessPolicy.Right.HIDDEN
            && level.getBlockState(origin).is(ClimateContent.Kind.OBSERVER.get());
    }
    @Override public ItemStack quickMoveStack(Player p,int i){return ItemStack.EMPTY;}
}
