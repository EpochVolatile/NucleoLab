package com.nucleolab.fusion;

import com.nucleolab.physics.fusion.TokamakConfig;
import com.nucleolab.power.PowerContent;
import com.nucleolab.reactor.PoolBlueprint.Part;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.nucleolab.fusion.FusionContent.*;

/** One pattern for survival inspection, demo placement and the three blueprint layers. Front rim is row zero. */
public final class TokamakStructure {
    private static final String[][] MAP = {
            {"IC+CI", "CBBBC", "BBIBB", "CBBBC", "ICBCI"},
            {"CWPWC", "W...W", "W.C.W", "W...W", "CWWWC"},
            {" BWB ", "BWWWB", "WWWWW", "BWWWB", " BWB "}
    };

    private TokamakStructure() {}

    public static BlockPos at(BlockPos panel, Direction front, int x, int y, int z) {
        return panel.relative(front.getCounterClockWise(), x - 2).above(y - 1).relative(front.getOpposite(), z);
    }

    private static Block material(char symbol) {
        return switch (symbol) {
            case 'I' -> Blocks.BLUE_ICE;
            case '+' -> PowerContent.BUFFER.get();
            case 'C' -> COIL.get();
            case 'B' -> BLANKET.get();
            case 'P' -> CONTROLLER.get();
            case 'W' -> WINDOW.get();
            case '.' -> Blocks.AIR;
            default -> throw new IllegalArgumentException("Unrecognized ring part");
        };
    }

    public static List<Part> layer(int y) {
        var parts = new ArrayList<Part>();
        for (int z = 0; z < 5; z++) for (int x = 0; x < 5; x++) {
            char code = MAP[y][z].charAt(x);
            if (code != ' ' && code != '.') parts.add(new Part(x, y, z, material(code)));
        }
        return List.copyOf(parts);
    }

    /** Use the inspection map, including the empty plasma channel. The independent
     * power buffer and the four open roof corners are outside the interlock. */
    public static boolean protectedCells(ServerLevel world, BlockPos panel, Direction front,
                                         java.util.function.Consumer<BlockPos> mark) {
        for (int y=0; y<MAP.length; y++) for (int z=0; z<5; z++) for (int x=0; x<5; x++) {
            char symbol=MAP[y][z].charAt(x);
            if (symbol==' ' || symbol=='+') continue;
            var pos=at(panel,front,x,y,z);
            if (!world.isLoaded(pos)) return false;
            var state=world.getBlockState(pos);
            if (state.isAir() || (symbol=='I' ? cold(state.getBlock()) : state.is(material(symbol))))
                mark.accept(pos);
        }
        return true;
    }

    private static boolean cold(Block b) {
        return b == Blocks.ICE || b == Blocks.PACKED_ICE || b == Blocks.BLUE_ICE;
    }

    private static boolean cooled(ServerLevel level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            var neighbor = pos.relative(side);
            if (level.isLoaded(neighbor) && cold(level.getBlockState(neighbor).getBlock())) return true;
        }
        return false;
    }

    public static TokamakConfig inspect(ServerLevel level, BlockPos panel, Direction front) {
        int coils = 0, blankets = 0;
        boolean sealed = true, cryo = true;
        for (int y = 0; y < 3; y++) for (int z = 0; z < 5; z++) for (int x = 0; x < 5; x++) {
            char code = MAP[y][z].charAt(x);
            if (code == ' ' || code == '+') continue;
            var pos = at(panel, front, x, y, z);
            if (!level.isLoaded(pos)) return new TokamakConfig(coils, blankets, false, false);
            var state = level.getBlockState(pos);
            if (code == 'I') cryo &= cold(state.getBlock());
            else if (code == '.') sealed &= state.isAir();
            else if (!state.is(material(code))) sealed = false;
            else if (code == 'C') {
                coils++;
                cryo &= cooled(level, pos);
            } else if (code == 'B') blankets++;
        }
        return new TokamakConfig(coils, blankets, sealed, cryo);
    }
}
