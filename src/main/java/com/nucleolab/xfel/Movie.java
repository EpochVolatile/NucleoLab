package com.nucleolab.xfel;

import com.mojang.serialization.Codec;
import com.nucleolab.server.SavedValues;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nucleolab.physics.xfel.FreeElectronLaser.Sample;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.NeoForge;

/** Acquisition settings are public. A film never contains a medical report. */
public final class Movie extends Item {
    Movie(){super(new Properties().stacksTo(1));}
    public record Shot(Sample material,int k,int fs){
        public static final Codec<Shot> CODEC=RecordCodecBuilder.create(i->i.group(
                SavedValues.enumName(Sample.class).fieldOf("material").forGetter(Shot::material),
                Codec.intRange(100,235).fieldOf("k").forGetter(Shot::k),
                Codec.intRange(10,80).fieldOf("fs").forGetter(Shot::fs)
        ).apply(i,Shot::new));
    }
    public static final class Open extends Event {
        public final Shot shot;
        Open(Shot shot){this.shot=shot;}
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        var item=player.getItemInHand(hand);
        var shot=item.get(Xfel.SHOT.get());
        if(shot==null)return InteractionResultHolder.pass(item);
        if(level.isClientSide)NeoForge.EVENT_BUS.post(new Open(shot));
        return InteractionResultHolder.sidedSuccess(item,level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack s,TooltipContext context,java.util.List<Component> lines,TooltipFlag flag){
        var shot=s.get(Xfel.SHOT.get());
        if(shot==null)return;
        lines.add(Xfel.text("sample."+shot.material().ordinal()).append(" · "+shot.fs()+" fs"));
        lines.add(Xfel.text("play").withStyle(net.minecraft.ChatFormatting.AQUA));
    }
}
