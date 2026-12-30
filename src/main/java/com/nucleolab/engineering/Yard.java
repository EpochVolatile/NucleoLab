package com.nucleolab.engineering;

import com.nucleolab.machine.Vault;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.Blocks.*;

/** A covered survey bench set behind a clear firing apron. Positive z points
 * into the drawing. The open side can face a second, much larger project. */
public final class Yard {
    private Yard() {}
    public static void draw(Direction d, Map<BlockPos,BlockState> out) {
        var v=new Vault(d,(x,y,z,s)->out.put(BlockPos.ZERO.relative(d,z).relative(d.getClockWise(),x).above(y),s));
        var trim=new Vault.Finish(SMOOTH_STONE,WAXED_CUT_COPPER,LIGHT_BLUE_STAINED_GLASS);
        for(int x=-5;x<=5;x++)for(int z=0;z<=11;z++) {
            double r=Math.hypot(x,z-6);
            if (r>5.2 && (Math.abs(x)>2||z>4)) continue;
            v.set(x,0,z,r>4.2?WAXED_CUT_COPPER:Math.abs(x)==2&&z<5?YELLOW_TERRACOTTA:STONE_BRICKS);
            if (r>4.18&&r<4.95&&z>=6) {
                v.set(x,1,z,DEEPSLATE_BRICKS);
                for(int h=2;h<=3;h++)v.set(x,h,z,CYAN_STAINED_GLASS);
            }
        }
        for(int sign:new int[]{-1,1}){
            v.column(4*sign,6,1,4,trim);
            v.column(3*sign,9,1,4,trim);
            v.column(3*sign,4,1,4,trim);
        }
        v.lantern(0,4,7,5,4,3,1,8,0,trim);
        v.ring(0,4,7,5.08,4.1);
        v.set(0,7,7,SEA_LANTERN);
        v.bow(0,1,4,3,3.2,false,false);
        v.set(-2,1,8,BOOKSHELF);
        v.set(-1,1,8,CARTOGRAPHY_TABLE);
        v.set(2,1,8,CRAFTING_TABLE);
        v.pen().put(1,1,8,Precision.face(Engineering.TABLE.get().defaultBlockState(),d.getOpposite()));
        v.pen().put(0,1,2,Precision.face(Engineering.CANNON.get().defaultBlockState(),d.getOpposite()));
        v.pen().put(-1,1,2,Precision.face(Engineering.STORES.get().defaultBlockState(),d.getOpposite()));
        v.set(1,1,2,com.nucleolab.power.PowerContent.BUFFER.get());
    }
}
