package com.nucleolab.museum;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import static com.nucleolab.museum.Museum.*;

public final class Specimen extends Item {
    Specimen(){super(new Properties().stacksTo(1));}
    @Override public Component getName(ItemStack s){
        var stamp=s.get(STAMP.get());
        return stamp!=null && stamp.valid()?stamp.title():super.getName(s);
    }
    @Override public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> lines, TooltipFlag flags) {
        var stamp=Stamp.read(s);
        if(stamp==null)return;
        lines.add(stamp.credit().copy().withStyle(ChatFormatting.AQUA));
        lines.add(stamp.values().copy().withStyle(ChatFormatting.GRAY));
        if(stamp.piece()==Piece.HONOUR)lines.add(text("disclaimer").withStyle(ChatFormatting.GOLD));
    }
    @Override public boolean isFoil(ItemStack s){return s.is(MEDAL.get()) || super.isFoil(s);}
}
