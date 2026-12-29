package com.nucleolab.command;

import com.nucleolab.frontier.ClassroomLayout;
import com.nucleolab.machine.ArcSection;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Project the same bench about its axis without importing a second floor or entry stairs. */
final class ClassroomBay {
    private ClassroomBay(){}
    static void install(Map<BlockPos,BlockState> site,BlockPos axis,Direction forward,MonumentalKind kind){
        project(site,axis,forward,kind,ClassroomLayout.of(kind));
    }
    static void exhibit(Map<BlockPos,BlockState> site,BlockPos axis,Direction forward,MonumentalKind kind){
        project(site,axis,forward,kind,ClassroomLayout.exhibit(kind));
    }
    private static void project(Map<BlockPos,BlockState> site,BlockPos axis,Direction forward,
                                MonumentalKind kind,com.nucleolab.frontier.MonumentalLayout.Plan plan){
        plan.blocks().forEach((p,s)->{
            // The tank floor is instrumented. Its downward array is part of the interlock.
            if(p.getY()==0 && !s.is(Blocks.LIME_GLAZED_TERRACOTTA) && !s.is(Blocks.YELLOW_GLAZED_TERRACOTTA)
                    && com.nucleolab.frontier.MonumentalScanner.matchBit(kind,s.getBlock())<0)return;
            var target=axis.relative(forward.getClockWise(),p.getX()).above(p.getY())
                    .relative(forward,p.getZ()-plan.centerZ());
            var state=s.getBlock() instanceof ArcSection?s.setValue(ArcSection.FACE,forward):s;
            if(p.getY()==0)site.put(target,state);
            else if(site.putIfAbsent(target,state)!=null)throw new IllegalStateException(kind+" obstructed at "+target);
        });
    }
}
