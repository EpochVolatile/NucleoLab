package com.nucleolab.museum;

import com.nucleolab.hv.LineEntity;
import com.nucleolab.hv.LineShape;
import com.nucleolab.medicine.EmergencyDrillBlockEntity;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.team.Access;
import java.util.List;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import static com.nucleolab.museum.Museum.*;

public final class DrillBook extends Item {
    DrillBook(){super(new Properties().stacksTo(1));}
    @Override public void appendHoverText(ItemStack stack,TooltipContext ctx,List<Component> lines,TooltipFlag flags){
        lines.add(text("book.tip"));lines.add(text("book.salt"));lines.add(text("book.bind"));
        for(var key:List.of(PLANT,SALT)){
            var target=stack.get(key.get());
            if(target!=null)lines.add(text(key==PLANT?"book.unit":"book.tank",target.pos().toShortString()));
        }
        lines.add(text("disclaimer"));
    }
    @Override public InteractionResultHolder<ItemStack> use(Level world,Player player,InteractionHand hand){
        var stack=player.getItemInHand(hand);
        if(player.isShiftKeyDown() && !player.isSpectator()){
            stack.remove(PLANT.get());stack.remove(SALT.get());
            if(!world.isClientSide)player.displayClientMessage(text("unlink"),true);
            return InteractionResultHolder.sidedSuccess(stack,world.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }
    @Override public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx){
        var pos=ctx.getClickedPos();
        var world=ctx.getLevel();
        if(ctx.getHand()!=InteractionHand.MAIN_HAND)return InteractionResult.PASS;
        if(world instanceof ServerLevel l)pos=Access.base(l,pos);
        var at=world.getBlockEntity(pos);
        if(at instanceof com.nucleolab.orbital.Helm bridge){
            if(ctx.getPlayer() instanceof ServerPlayer p)bridge.practice(p);
            return InteractionResult.sidedSuccess(world.isClientSide);
        }
        if(!(at instanceof PlantReactorControllerBlockEntity || at instanceof EmergencyDrillBlockEntity
                || at instanceof LineEntity salt && salt.kind()==LineShape.Kind.STORE)
                && !(world.getBlockState(pos).getBlock() instanceof com.nucleolab.hv.LineSection))
            return InteractionResult.PASS;
        if(ctx.getPlayer() instanceof ServerPlayer user && user.canInteractWithBlock(ctx.getClickedPos(),1))
            consult(user,at,stack);
        return InteractionResult.sidedSuccess(world.isClientSide);
    }
    public static void consult(ServerPlayer p,BlockEntity station,ItemStack stack){
        if(station==null || stack!=p.getMainHandItem() || !stack.is(JOURNAL.get()) || !Access.write(p,station)
                || p.serverLevel().getBlockEntity(station.getBlockPos())!=station
                || !(station instanceof LineEntity) && !p.canInteractWithBlock(station.getBlockPos(),1))return;
        if(!drills.getAsBoolean()){p.displayClientMessage(text("disabled"),true);return;}
        var l=p.serverLevel();
        var here=GlobalPos.of(l.dimension(),station.getBlockPos());
        if(station instanceof LineEntity store && store.kind()==LineShape.Kind.STORE) {
            if(!station.getBlockPos().closerThan(p.blockPosition(),16) || !store.intact(l)){p.displayClientMessage(text("salt.invalid"),true);return;}
            stack.set(SALT.get(),here);
            p.displayClientMessage(text("book.tank",here.pos().toShortString()),true);
            return;
        }
        if(station instanceof PlantReactorControllerBlockEntity){
            stack.set(PLANT.get(),here);
            if(p.isShiftKeyDown()){p.displayClientMessage(text("book.unit",here.pos().toShortString()),true);return;}
        }else if(!(station instanceof EmergencyDrillBlockEntity))return;
        var controller=lookup(p,stack.get(PLANT.get()),station.getBlockPos());
        if(!(controller instanceof PlantReactorControllerBlockEntity panel)){
            p.displayClientMessage(text("unit.invalid"),true);return;
        }
        var unit=panel;
        if(panel.remotePanel()!=null){
            if(!(lookup(p,GlobalPos.of(l.dimension(),panel.remotePanel()),panel.getBlockPos())
                    instanceof PlantReactorControllerBlockEntity plant) || plant.remotePanel()!=null){
                p.displayClientMessage(text("unit.invalid"),true);return;
            }
            unit=plant;
        }
        if(!DrillMenu.live(unit) || !panel.isRunning()){
            p.displayClientMessage(text("cold"),true);return;
        }
        LineEntity salt=null;
        if(stack.has(SALT.get())){
            if(!(lookup(p,stack.get(SALT.get()),unit.getBlockPos()) instanceof LineEntity store)
                    || store.kind()!=LineShape.Kind.STORE || !store.intact(l)){
                p.displayClientMessage(text("salt.invalid"),true);return;
            }
            salt=store;
        }
        DrillMenu.open(p,station,panel,unit,salt);
    }
    private static BlockEntity lookup(ServerPlayer p,GlobalPos target,BlockPos origin){
        var l=p.serverLevel();
        if(target==null || !target.dimension().equals(l.dimension()) || !origin.closerThan(target.pos(),193)
                || !l.isLoaded(target.pos()) || !Access.write(p,target.pos()))return null;
        return l.getBlockEntity(target.pos());
    }
}
