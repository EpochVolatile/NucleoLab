package com.nucleolab.orbital;

import com.nucleolab.facility.Sculpture;
import com.nucleolab.light.LightMesh;
import com.nucleolab.team.Access;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import static com.nucleolab.orbital.Orbit.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** Short cosmetic pulses. No inventory, independent ticker, tickets or persistent link to another machine. */
public final class Beacon extends BlockEntity {
    public static final class Block extends Sculpture implements EntityBlock {
        Block(LightMesh.Build mesh){super(mesh);}
        private Helm find(ServerLevel level,BlockPos pad,Direction direction,boolean port){
            var plan=FlightPlan.of(direction);
            var pos=pad.subtract(plan.coupler(port));
            return level.isLoaded(pos) && level.getBlockEntity(pos) instanceof Helm h && h.plan()==plan?h:null;
        }
        @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new Beacon(p,s);}
        @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState state,Level l,BlockPos pos,
                                                            Player player,InteractionHand hand,BlockHitResult hit){
            if(this!=DOCK.get() || hand!=InteractionHand.MAIN_HAND || !stack.isEmpty())
                return super.useItemOn(stack,state,l,pos,player,hand,hit);
            if(l instanceof ServerLevel world && player instanceof ServerPlayer p && p.canInteractWithBlock(pos,1)
                    && Access.write(p,pos)){
                // Opposing seats each have a clear line of sight to the adjacent receptacle.
                // A shared or ambiguous berth must not debit a neighbouring bridge.
                var front=state.getValue(HORIZONTAL_FACING);
                var left=find(world,pos,front.getClockWise(),true);
                var right=find(world,pos,front.getCounterClockWise(),false);
                if((left!=null)==(right!=null))p.displayClientMessage(text("noLink"),true);
                else (left!=null?left:right).dock(p,pos);
            }
            return ItemInteractionResult.sidedSuccess(l.isClientSide);
        }
    }
    private int hue;
    private long until;
    Beacon(BlockPos p,BlockState s){super(SIGNAL.get(),p,s);}
    public boolean active(){return level!=null && level.getGameTime()<until;}
    public int signal(){return hue;}
    void pulse(int value){
        if(value<0 && !active())return;
        until=value<0?0:level.getGameTime()+23;
        hue=value;
        level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),
                net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup){
        var t=new CompoundTag();
        if(active()){t.putInt("colour",hue);t.putLong("until",until);}
        return t;
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
    @Override protected void loadAdditional(CompoundTag n,HolderLookup.Provider registry){
        super.loadAdditional(n,registry);
        hue=n.getInt("colour");until=n.getLong("until");
    }
}
