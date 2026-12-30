package com.nucleolab.orbital;

import com.nucleolab.physics.orbital.SkySurvey.Watch;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.NeoForge;
import static com.nucleolab.orbital.Orbit.*;

public final class StarChart extends Item {
    StarChart(){super(new Properties().stacksTo(1));}
    public static final class Open extends Event {
        public final Watch watch;
        Open(Watch watch){this.watch=watch;}
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        var item=player.getItemInHand(hand);
        var watch=item.get(SKY.get());
        if(watch==null)return InteractionResultHolder.pass(item);
        if(level.isClientSide)NeoForge.EVENT_BUS.post(new Open(watch));
        return InteractionResultHolder.sidedSuccess(item,level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack s,TooltipContext context,java.util.List<Component> lines,TooltipFlag flag){
        var data=s.get(SKY.get());
        if(data==null){lines.add(text("emptyChart"));return;}
        lines.add(text(data.deep()?"deep":"orbit").append(" · GRB "+data.number()));
        lines.add(text("chart",Math.round(data.t90()*1000),(int)data.track(data.selected()).rigidityGV()));
        lines.add(text("open").withStyle(net.minecraft.ChatFormatting.AQUA));
    }
}
