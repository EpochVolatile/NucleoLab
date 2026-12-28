package com.nucleolab.frontier;

import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.machine.Vault;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import static net.minecraft.world.level.block.Blocks.*;

/** Service equipment in the reserved apron. Keep the original sensors and functional blocks. */
final class PowerExhibits {
    private PowerExhibits() {}

    private static Vault pen(Map<BlockPos,BlockState> cells){
        return new Vault(Direction.SOUTH,(x,y,z,s)->cells.putIfAbsent(new BlockPos(x,y,z),s));
    }

    private static void mesh(Map<BlockPos,BlockState> cells,String name,int x,int y,int z){
        FieldMeshes.draw(name,Direction.SOUTH,(p,s)->cells.putIfAbsent(p.offset(x,y,z),s));
    }

    static MonumentalLayout.Plan stand(MonumentalLayout.Plan old){
        var cells=new LinkedHashMap<>(old.blocks());
        var v=pen(cells);
        mesh(cells,"bell",0,2,7);
        for(int s:new int[]{-1,1}){
            for(int y:new int[]{1,6}){
                v.strut(3*s,y,4,3*s,y+5,10,RED_TERRACOTTA);
                v.strut(3*s,y,10,3*s,y+5,4,RED_TERRACOTTA);
            }
            v.strut(s,8,7,3*s,10,7,IRON_BLOCK);
            v.strut(3*s,11,4,3*s,11,10,RED_CONCRETE);
            v.strut(3*s,11,7,s,11,7,WAXED_CUT_COPPER);
            v.set(3*s,11,5,SEA_LANTERN);
            v.strut(2*s,6,7,s,6,7,IRON_BLOCK);
        }
        return new MonumentalLayout.Plan(Collections.unmodifiableMap(cells),old.centerZ());
    }

    static void standFull(Map<BlockPos,BlockState> cells){
        var v=pen(cells);
        for(int z:new int[]{8,12}){
            v.strut(-4,11,z,4,11,z,RED_CONCRETE);
            for(int s:new int[]{-1,1}){
                v.strut(4*s,8,z,2*s,11,z,POLISHED_ANDESITE);
                v.strut(2*s,11,z,s,9,10,WAXED_CUT_COPPER);
                v.set(4*s,11,z+1,SEA_LANTERN);
            }
        }
        for(int s:new int[]{-1,1}){
            v.strut(4*s,1,8,4*s,5,12,RED_TERRACOTTA);
            v.strut(4*s,5,8,4*s,1,12,RED_TERRACOTTA);
            v.strut(4*s,8,12,4*s,11,8,RED_TERRACOTTA);
        }
        mesh(cells,"metrestick",-3,1,6);
    }

    static void chamber(Map<BlockPos,BlockState> cells){
        var v=pen(cells);
        mesh(cells,"rolllid",0,15,18);
        for(int s:new int[]{-1,1}){
            v.strut(5*s,14,10,5*s,14,22,WAXED_CUT_COPPER);
            v.strut(5*s,14,15,3*s,14,15,IRON_BLOCK);
            v.strut(5*s,14,20,3*s,14,20,IRON_BLOCK);
            v.strut(6*s,1,21,6*s,13,21,POLISHED_ANDESITE);
            v.strut(6*s,13,18,6*s,13,22,IRON_BLOCK);
            v.strut(6*s,7,21,6*s,12,18,CYAN_TERRACOTTA);
            v.strut(6*s,12,10,6*s,8,14,CYAN_TERRACOTTA);
        }
        mesh(cells,"metrestick",2,1,9);
    }

    static void thrust(Map<BlockPos,BlockState> cells){
        var v=pen(cells);
        mesh(cells,"testport",0,3,5);
        for(int s:new int[]{-1,1}){
            mesh(cells,"cryopump",s*5,3,20);
            v.strut(5*s,1,20,5*s,2,20,POLISHED_DEEPSLATE);
            v.strut(3*s,4,20,4*s,4,20,WAXED_CUT_COPPER);
            v.strut(5*s,1,17,5*s,1,23,CYAN_TERRACOTTA);
            v.strut(5*s,1,23,3*s,1,23,IRON_BLOCK);
            v.strut(s,1,5,s,3,5,POLISHED_ANDESITE);
        }
        mesh(cells,"metrestick",-2,1,5);
    }
}
