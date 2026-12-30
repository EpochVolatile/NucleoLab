package com.nucleolab.xfel;

import com.nucleolab.facility.InstrumentMenu;
import net.minecraft.world.entity.player.Inventory;

public final class BeamMenu extends InstrumentMenu {
    public static final int K_MINUS=0,K_PLUS=1,SHORTER=2,LONGER=3,PRESET=4,START=5,REPEAT=6,TAKE=7,RETURN=8;
    public BeamMenu(int id,Inventory inv){this(id,inv,null);}
    BeamMenu(int id,Inventory inv,BeamLine station){
        super(Xfel.MENU.get(),id,inv.player,station,22,15,166);
    }
}
