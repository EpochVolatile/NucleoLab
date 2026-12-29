package com.nucleolab.ocean;

import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.*;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;

/** A short, stationary underwater flash. The scheduled restoration survives a chunk unload. */
public final class DiveLight extends Block {
    DiveLight(){
        super(Properties.of().noCollission().noOcclusion().replaceable().lightLevel(s->15)
                .pushReaction(PushReaction.BLOCK).strength(-1,3600000));
    }
    @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.INVISIBLE;}
    @Override protected FluidState getFluidState(BlockState s){return Fluids.WATER.getSource(false);}
    @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean pushed){
        if(!l.isClientSide)l.scheduleTick(p,this,44);
    }
    @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource r){
        if(l.getBlockState(p).is(this))l.setBlock(p,Blocks.WATER.defaultBlockState(),3);
    }
    static boolean flash(ServerPlayer player,BlockPos at){
        ServerLevel l=player.serverLevel();
        if(!Seafloor.mayWork(player,at)||!Seafloor.raw(l.getBlockState(at)))return false;
        var before=BlockSnapshot.create(l.dimension(),l,at);
        var state=SeaLab.LIGHT.get().defaultBlockState();
        if(!l.setBlock(at,state,2))return false;
        if(EventHooks.onBlockPlace(player,before,Direction.DOWN)){
            if(l.getBlockState(at)==state)before.restore(3);
            return false;
        }
        return l.getBlockState(at)==state;
    }
}
