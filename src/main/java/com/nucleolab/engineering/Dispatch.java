package com.nucleolab.engineering;

import com.nucleolab.team.Access;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import static com.nucleolab.engineering.Engineering.*;

public final class Dispatch extends Item {
    Dispatch(){super(new Properties().stacksTo(1));}
    @Override public void appendHoverText(ItemStack s,TooltipContext ctx,List<Component> tips,TooltipFlag flags){
        tips.add(msg("board_tip"));
        tips.add(msg("training1"));
        tips.add(msg("training2"));
        if(s.has(EMPLOYEE.get()))tips.add(msg("bound",s.get(EMPLOYEE.get()).toString().substring(0,6)));
    }
    @Override public InteractionResult useOn(UseOnContext ctx){
        var base=Trunnion.base(ctx.getLevel(),ctx.getClickedPos());
        if(ctx.getHand()!=InteractionHand.MAIN_HAND || !(ctx.getLevel().getBlockEntity(base) instanceof Works unit))
            return InteractionResult.PASS;
        if(ctx.getPlayer() instanceof ServerPlayer p && p.mayBuild() && p.canInteractWithBlock(ctx.getClickedPos(),1)
                && Access.write(p,unit)){
            if(unit.design()==WorksBlock.Design.TABLE)Crew.hire(p,unit);
            else if(unit.design()==WorksBlock.Design.CANNON){
                var order=WorkOrder.take(p,base);
                if(p.isShiftKeyDown())unit.cancel(p);
                else if(order!=null)unit.accept(p,order);
                else unit.explain(p);
            }else unit.explain(p);
        }
        return InteractionResult.sidedSuccess(ctx.getLevel().isClientSide);
    }
}
