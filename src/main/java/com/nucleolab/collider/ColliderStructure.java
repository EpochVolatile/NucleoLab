package com.nucleolab.collider;

import com.nucleolab.reactor.PoolBlueprint.Part;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

import static com.nucleolab.collider.ColliderContent.*;

/** The controller and interaction point are opposite each other on the rim. */
public final class ColliderStructure {
    private static final List<Part> RING = build();

    private ColliderStructure() {}

    private static List<Part> build() {
        var parts = new ArrayList<Part>();
        for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) {
            if (x != 1) parts.add(new Part(x, 0, z, PIPE.get()));
            else if (z != 1) parts.add(new Part(x, 0, z, z == 0 ? CONTROLLER.get() : DETECTOR.get()));
        }
        return List.copyOf(parts);
    }

    public static List<Part> layer() { return RING; }

    public static BlockPos at(BlockPos panel, Direction front, Part part) {
        return panel.relative(front.getCounterClockWise(), part.x() - 1).relative(front.getOpposite(), part.z());
    }

    public static boolean assembled(ServerLevel world, BlockPos panel, Direction front) {
        for (var part : RING) {
            var pos = at(panel, front, part);
            if (!world.isLoaded(pos) || !world.getBlockState(pos).is(part.block())) return false;
        }
        return true;
    }
}
