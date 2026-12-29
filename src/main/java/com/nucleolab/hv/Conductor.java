package com.nucleolab.hv;

import com.nucleolab.command.PlannedPlacement;
import com.nucleolab.team.Access;
import java.util.List;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public final class Conductor extends Item {
    Conductor(){super(new Properties().stacksTo(16));}
    @Override public InteractionResult useOn(UseOnContext ctx){
        var l=ctx.getLevel();
        var stack=ctx.getItemInHand();
        if(l.isClientSide)return InteractionResult.SUCCESS;
        if(!(ctx.getPlayer() instanceof ServerPlayer user)||!user.isAlive()||!user.mayBuild()||user.isSpectator())
            return InteractionResult.FAIL;
        var world=user.serverLevel();var hit=ctx.getClickedPos();
        if(!world.isLoaded(hit)||!user.canInteractWithBlock(hit,1)||!world.mayInteract(user,hit))return InteractionResult.FAIL;
        if(user.isShiftKeyDown()){
            cancel(stack,user);return InteractionResult.CONSUME;
        }
        var pos=Access.base(world,hit);
        if(!world.isLoaded(pos)||!world.getBlockState(pos).is(HighVoltage.PYLON.get())){
            user.displayClientMessage(HighVoltage.msg("pylon"),true);return InteractionResult.FAIL;
        }
        if(!Access.write(user,pos)||PlannedPlacement.reserved(world,pos))return InteractionResult.FAIL;
        var start=stack.get(HighVoltage.END);
        if(start==null){
            stack.set(HighVoltage.END,GlobalPos.of(world.dimension(),pos.immutable()));
            user.displayClientMessage(HighVoltage.msg("start",pos.getX(),pos.getY(),pos.getZ()),true);
        }else{
            String result=start.dimension()!=world.dimension()?"dimension":
                    LineLedger.get(world).connect(world,start.pos(),pos,user,!user.isCreative());
            if(result.equals("ok")){
                stack.remove(HighVoltage.END);
                if(!user.isCreative())stack.shrink(1);
                HighVoltage.award(user,"span");
            }
            user.displayClientMessage(HighVoltage.msg(result),true);
        }
        return InteractionResult.CONSUME;
    }
    private static void cancel(ItemStack stack,Player p){
        stack.remove(HighVoltage.END);p.displayClientMessage(HighVoltage.msg("cancel"),true);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand hand){
        var stack=p.getItemInHand(hand);
        if(!p.isShiftKeyDown())return InteractionResultHolder.pass(stack);
        if(!l.isClientSide)cancel(stack,p);
        return InteractionResultHolder.sidedSuccess(stack,l.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack,TooltipContext ctx,List<Component> lines,TooltipFlag flag){
        var end=stack.get(HighVoltage.END);
        if(end!=null)lines.add(HighVoltage.msg("start",end.pos().getX(),end.pos().getY(),end.pos().getZ()));
        lines.add(HighVoltage.msg("tip.spool"));
    }
}
