package com.nucleolab.machine;

import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

/** Readable models. The same local offset convention is used for every campus rotation. */
public final class ScaleReference {
    private ScaleReference() {}

    public static String instrument(MonumentalKind kind) {
        return switch (kind) {
            case ALPHA_G_TOWER_1TO1 -> "gravity";
            case BUBBLE_CHAMBER_1TO1 -> "port";
            case MUOGRAPHY_TELESCOPE_1TO1 -> "tracker";
            case OKLO_REACTOR_1TO1 -> "lens";
            case PENNING_TRAP_1TO1 -> "ions";
            case RADIOBIOLOGY_LAB_1TO1 -> "specimen";
            case TH229_NUCLEAR_CLOCK_1TO1 -> "clock";
            case UCN_BOTTLE_1TO1 -> "basin";
            case WU_CRYOSTAT_1TO1 -> "parity";
            default -> null;
        };
    }

    public static Component label(String key) {
        return Component.translatable("scale.nucleolab.metric"+key);
    }

    public static void install(Map<BlockPos,BlockState> blocks, BlockPos base, Direction forward, String key) {
        FieldMeshes.draw("metric"+key,forward,(off,state)->{
            var site=base.relative(forward,off.getZ()).relative(forward.getClockWise(),off.getX()).above(off.getY());
            var previous=blocks.get(site);
            if(previous!=null&&!previous.isAir())
                throw new IllegalStateException("Overlapping "+key+" at "+site+" with "+previous);
            blocks.put(site,state);
        });
    }
}
