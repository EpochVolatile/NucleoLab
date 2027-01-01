package com.nucleolab.town;

import com.mojang.serialization.Codec;
import com.nucleolab.climate.*;
import com.nucleolab.oncology.Screening;
import com.nucleolab.physics.climate.TownEvolution.*;
import com.nucleolab.team.Access;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.*;
import static com.nucleolab.NucleoLab.*;

public final class Town {
    private Town(){}
    public static final DeferredBlock<Memorial> PLINTH=block("town_plinth",()->new Memorial(false));
    public static final DeferredBlock<Memorial> ORBIT=block("science_memorial",()->new Memorial(true));
    public static final DeferredItem<Plan> PLAN=ITEMS.register("community_plan",Plan::new);
    public static final Supplier<DataComponentType<Integer>> STAMP=COMPONENTS.register("town_stamp",
            ()->DataComponentType.<Integer>builder().persistent(Codec.intRange(0,2)).networkSynchronized(ByteBufCodecs.VAR_INT).build());
    public static void register(){NeoForge.EVENT_BUS.addListener(Town::counter);}
    public static Component text(String name,Object... args){return Component.translatable("town.nucleolab."+name,args);}
    public static Component grade(Grade rank){return text("grade."+rank.ordinal());}
    public static void award(ServerPlayer player,String code){
        var a=player.server.getAdvancements().get(id("town/"+code));
        if(a!=null&&!player.getAdvancements().getOrStartProgress(a).isDone())player.getAdvancements().award(a,"done");
    }
    static void recognize(ServerPlayer player,Grade grade){
        if(grade!=Grade.VILLAGE)award(player,"village");
        if(grade==Grade.SCIENCE)award(player,"science");
    }
    public static int stamp(ItemStack s){return Math.clamp(s.getOrDefault(STAMP.get(),0),0,2);}
    public static void desk(ServerPlayer user,ClimateUnit unit,ItemStack held){
        var level=user.serverLevel();
        if(!Access.view(user,unit))return;
        if(level.dimension()!=Level.OVERWORLD){user.sendSystemMessage(text("overworld"));return;}
        var reading=TownBook.get(level).reading(level,unit.getBlockPos());
        var facts=reading.services();
        if(reading.need()!=Need.SLEEP)recognize(user,reading.active());
        Component footer=text("hint");
        if(held.is(PLAN.get())&&Access.write(user,unit)&&!user.isSpectator()){
            var book=com.nucleolab.team.Collective.refresh(user);
            int local=reading.active().ordinal();
            if(local>0)com.nucleolab.team.Collective.record(user,"plan/"+local);
            int rank=Math.max(local,book.has("plan/2")?2:book.has("plan/1")?1:0);
            if(rank>stamp(held)){
                held.set(STAMP.get(),rank);
                footer=text("signed",grade(Grade.values()[rank]));
            }else footer=text("plan.use");
        }
        var lines=new java.util.ArrayList<Component>();
        lines.add(reading.second());
        if(!reading.services().heated())lines.add(com.nucleolab.team.Collective.text("weak"));
        lines.add(unit.irrigation()>0?text("water",Math.ceilDiv(unit.irrigation(),20)):text("water.tip"));
        if(reading.need()!=Need.SLEEP)lines.add(text("score",tick(facts.heated()),tick(facts.clean()),tick(facts.care()),tick(facts.lights())));
        int accent=reading.active()==Grade.SCIENCE?com.nucleolab.climate.InfoPanelNet.GREEN
                :reading.active()!=Grade.VILLAGE?com.nucleolab.climate.InfoPanelNet.CYAN:com.nucleolab.climate.InfoPanelNet.GOLD;
        if(com.nucleolab.climate.InfoPanelNet.show(user,unit.getBlockState().getBlock().getName(),reading.first(),lines,footer,accent))return;
        user.sendSystemMessage(reading.first());
        user.sendSystemMessage(reading.second());
        com.nucleolab.team.Community.status(user,unit.getBlockPos());
        if(!reading.services().heated())user.sendSystemMessage(com.nucleolab.team.Collective.text("weak"));
        if(unit.irrigation()>0)user.sendSystemMessage(text("water",Math.ceilDiv(unit.irrigation(),20)));
        else user.sendSystemMessage(text("water.tip"));
        if(reading.need()!=Need.SLEEP)user.sendSystemMessage(text("score",tick(facts.heated()),tick(facts.clean()),tick(facts.care()),tick(facts.lights())));
        user.sendSystemMessage(footer);
    }
    private static Component tick(boolean ready){
        return Component.literal(ready?"+":"−").withStyle(ready?ChatFormatting.GREEN:ChatFormatting.GOLD);
    }
    public static final class Plan extends Item {
        Plan(){super(new Properties().stacksTo(1));}
        @Override public InteractionResultHolder<ItemStack> use(Level world,Player player,InteractionHand hand){
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand),world.isClientSide);
        }
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> list,TooltipFlag flag){
            list.add(text("folio",grade(Grade.values()[stamp(s)])));
            list.add(text("plan.use"));
        }
    }
    private static void counter(PlayerInteractEvent.EntityInteract e){
        if(e.getHand()!=InteractionHand.MAIN_HAND||!e.getItemStack().is(PLAN.get())
                ||!(e.getTarget() instanceof Villager v)||v.isBaby()||!(School.mentor(v)||Screening.doctor(v)))return;
        if(e.getEntity() instanceof ServerPlayer user)Exchange.open(user,v);
        e.setCancellationResult(InteractionResult.sidedSuccess(v.level().isClientSide));e.setCanceled(true);
    }
}
