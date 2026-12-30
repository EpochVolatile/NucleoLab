package com.nucleolab.oncology;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.Event;
import static com.nucleolab.oncology.Clinic.*;

public final class ClinicalItem extends Item {
    public ClinicalItem(){super(new Properties().stacksTo(1));}
    public static final class Open extends Event {
        public final ItemStack document;
        Open(ItemStack stack){document=stack;}
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player user,InteractionHand hand){
        var stack=user.getItemInHand(hand);
        if(stack.is(MONITOR.get()) && user.isShiftKeyDown()){
            if(user instanceof ServerPlayer p){stack.remove(PATIENT.get());say(p,"self");}
        }else if(stack.is(MONITOR.get()) || stack.has(RECORD.get())){
            if(level.isClientSide)NeoForge.EVENT_BUS.post(new Open(stack));
            if(user instanceof ServerPlayer p && stack.is(MONITOR.get()))Screening.measure(p,true);
        }else if(user instanceof ServerPlayer p)Treatment.medicate(p,stack);
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> lines,TooltipFlag flag){
        if(stack.getOrDefault(com.nucleolab.xfel.Xfel.GUIDED.get(),false))
            lines.add(com.nucleolab.xfel.Xfel.text("targeted").withStyle(net.minecraft.ChatFormatting.AQUA));
        var record=stack.get(RECORD.get());
        if(record!=null){
            lines.add(Component.literal(record.name()));
            lines.add(msg("finding",msg(record.lesion().name()),msg("stage"+record.stage())));
            lines.add(msg(record.treatment().isEmpty()?"path."+record.lesion().name():record.treatment()));
        }else if(stack.is(MONITOR.get())){
            lines.add(msg("bind"));
            if(stack.has(PATIENT.get()))lines.add(msg("escort",stack.get(PATIENT.get()).toString().substring(0,6)));
        }else lines.add(msg("use"));
    }
}
