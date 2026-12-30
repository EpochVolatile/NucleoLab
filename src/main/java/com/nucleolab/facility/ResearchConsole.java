package com.nucleolab.facility;

import com.nucleolab.light.LightMesh;
import com.nucleolab.team.Access;
import java.util.function.Supplier;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class ResearchConsole extends Sculpture implements EntityBlock {
    private final Supplier<? extends BlockEntityType<? extends Instrument>> type;
    public ResearchConsole(LightMesh.Build mesh,Supplier<? extends BlockEntityType<? extends Instrument>> type){
        super(mesh);this.type=type;
    }
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return type.get().create(p,s);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState s,BlockEntityType<T> t){
        return l.isClientSide || t!=type.get()?null:(world,pos,state,be)->((Instrument)be).tick((ServerLevel)world);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level l,BlockPos pos,
                                                       Player player,InteractionHand hand,BlockHitResult hit){
        if(hand==InteractionHand.MAIN_HAND && player instanceof ServerPlayer p && l.getBlockEntity(pos) instanceof Instrument lab
                && lab.near(p) && Access.view(p,lab)){
            if(stack.isEmpty()){
                if(p.isShiftKeyDown())lab.take(p,false);
                else p.openMenu(lab);
            }else if(lab.offer(p,stack)){
                p.displayClientMessage(Component.translatable("xfel.nucleolab.loaded",lab.getDisplayName()),true);
            }else p.openMenu(lab);
        }
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected void onRemove(BlockState s,Level l,BlockPos pos,BlockState to,boolean moved){
        if(!s.is(to.getBlock()) && !l.isClientSide && l.getBlockEntity(pos) instanceof Instrument lab)lab.eject();
        super.onRemove(s,l,pos,to,moved);
    }
}
