package com.nucleolab.facility;

import com.nucleolab.light.LightMesh;
import net.minecraft.core.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

/** A metre of hardware. The visible cuboids also define collision and selection. */
public class Sculpture extends com.nucleolab.machine.InstrumentBlock {
    private final LightMesh[] meshes=new LightMesh[4];

    public Sculpture(LightMesh.Build part){this(part,0);}
    /** Static marker lamps use a crafted sea lantern. No light updates on a timer. */
    public Sculpture(LightMesh.Build part,int marker){
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(2.5f,8).noOcclusion()
                .pushReaction(PushReaction.BLOCK).lightLevel(s->s.getValue(LIT)?Math.max(marker,10):marker));
        for(int i=0;i<4;i++)meshes[i]=part.draw(i);
        registerDefaultState(defaultBlockState().setValue(HORIZONTAL_FACING,Direction.NORTH).setValue(LIT,false));
    }
    public final LightMesh mesh(Direction front){return meshes[LightMesh.orientation(front)];}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
        b.add(HORIZONTAL_FACING,LIT);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){
        return defaultBlockState().setValue(HORIZONTAL_FACING,c.getHorizontalDirection().getOpposite());
    }
    @Override protected BlockState rotate(BlockState s,Rotation r){
        return s.setValue(HORIZONTAL_FACING,r.rotate(s.getValue(HORIZONTAL_FACING)));
    }
    @Override protected BlockState mirror(BlockState s,Mirror m){
        return rotate(s,m.getRotation(s.getValue(HORIZONTAL_FACING)));
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return mesh(s.getValue(HORIZONTAL_FACING)).shape();
    }
}
