package com.nucleolab.team;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

public final class Keycard extends Item {
    public Keycard(){super(new Properties().stacksTo(1));}
    @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> tips,TooltipFlag flags){
        tips.add(Access.text("access.hint"));
    }
}
