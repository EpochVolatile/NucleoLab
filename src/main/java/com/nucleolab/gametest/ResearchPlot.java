package com.nucleolab.gametest;

import com.nucleolab.facility.SitePlan;
import com.nucleolab.guide.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;

/** Disposable air layer above the GameTest template. Only the test requests chunks. */
final class ResearchPlot implements AutoCloseable {
    final BlockPos base;
    final ServerLevel level;
    final Map<BlockPos,BlockState> cells=new LinkedHashMap<>();
    final Survey paper;
    ResearchPlot(GameTestHelper h,LabTestPlayer user,String key,SitePlan design,int y){
        level=h.getLevel();
        var d=design.forward;
        base=h.absolutePos(new BlockPos(3,1,3)).atY(y);
        paper=ConstructionBook.get(key).layout(d);
        user.setPos(base.relative(d.getOpposite(),2).getBottomCenter());
        user.setYRot(d.toYRot());
        design.copy(base,cells);
        var box=BoundingBox.encapsulatingPositions(cells.keySet()).orElseThrow();
        for(int x=box.minX()>>4;x<=box.maxX()>>4;x++)
            for(int z=box.minZ()>>4;z<=box.maxZ()>>4;z++)level.getChunk(x,z);
        var edge=cells.keySet().stream().max(Comparator.comparingDouble(p->p.distSqr(base))).orElseThrow();
        String command="scale "+key;
        h.assertTrue(run(user,command+" size")==1 && level.isEmptyBlock(edge),"Size wrote blocks "+d);
        level.setBlock(edge,Blocks.CHEST.defaultBlockState(),18);
        var chest=level.getBlockEntity(edge);
        try {
            h.assertTrue(run(user,command)==0 && chest!=null && level.getBlockEntity(edge)==chest
                    && cells.keySet().stream().allMatch(p->p.equals(edge)||level.isEmptyBlock(p)),"Unsafe plot "+key+" "+d);
        }finally{level.setBlock(edge,Blocks.AIR.defaultBlockState(),18);}
        h.assertTrue(run(user,command)==1,"Scale command "+key+" "+d);
    }
    void matches(GameTestHelper h){
        long mismatches=paper.cells.stream().filter(c->!Survey.matches(c.state(),level.getBlockState(base.offset(c.pos())))).count();
        h.assertTrue(mismatches==0 && cells.size()==paper.cells.size(),"Plan diverged by "+mismatches+" cells");
    }
    @Override public void close(){
        for(var p:cells.keySet())if(!level.isEmptyBlock(p)){
            level.removeBlockEntity(p);
            level.setBlock(p,Blocks.AIR.defaultBlockState(),18);
        }
    }
}
