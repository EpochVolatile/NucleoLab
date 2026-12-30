package com.nucleolab.orbital;

import com.nucleolab.facility.InstrumentMenu;
import net.minecraft.world.entity.player.Inventory;

public final class BridgeMenu extends InstrumentMenu {
    public static final int POWER=0,START=1,AUTO=2,TAKE=3,UNLOAD=4,EJECT=5,SERVICE=6,TRAIN=7,
            SHED=8,RESERVE=9,INSPECT=10,RESET=11,TRACK=12;
    public BridgeMenu(int id,Inventory inv){this(id,inv,null);}
    BridgeMenu(int id,Inventory inv,Helm station){
        super(Orbit.MENU.get(),id,inv.player,station,45,14,176);
    }
}
