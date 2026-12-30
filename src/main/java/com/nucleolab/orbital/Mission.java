package com.nucleolab.orbital;

import com.nucleolab.detector.*;
import com.nucleolab.physics.detector.DetectorArchetype;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import static com.nucleolab.orbital.Orbit.*;

/** Recipes own their two materials, prices and lengths. Outputs determine the instrument. */
public enum Mission {
    LYSO, NAI, GERMANIUM, WATCH, SPECIMEN;
    public static Mission of(List<ItemStack> items){
        if(items.isEmpty())return null;
        var item=items.getFirst();
        if(item.getCount()!=1)return null;
        if(items.size()==2 && item.is(CHART.get()) && items.get(1).is(DRAWING.get()))return WATCH;
        if(items.size()!=1)return null;
        if(item.is(GE.get()))return GERMANIUM;
        if(item.is(GEM.get()))return SPECIMEN;
        if(!item.is(DetectorContent.SCINTILLATOR_INGOT.get()))return null;
        var crystal=ScintillatorIngotItem.data(item);
        if(!crystal.orbital())return null;
        return crystal.archetype()==DetectorArchetype.LYSO_CE?LYSO:
                crystal.archetype()==DetectorArchetype.NAI_TL?NAI:null;
    }
}
