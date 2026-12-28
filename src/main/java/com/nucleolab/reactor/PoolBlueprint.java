package com.nucleolab.reactor;

import com.nucleolab.power.PowerContent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.nucleolab.reactor.ReactorContent.*;

/** Local coordinates use the same top-down orientation as PoolStructure.at and the console grid. */
public final class PoolBlueprint {
    public record Part(int x, int y, int z, Block block) {}

    private PoolBlueprint() {}

    public static List<Part> layer(int page) {
        if (page == 3) return List.of(new Part(1, 2, -1, PowerContent.EXCHANGER.get()),
                new Part(2, 2, -1, PowerContent.TURBINE.get()),
                new Part(3, 2, -1, PowerContent.BUFFER.get()));
        var parts = new ArrayList<Part>();
        for (int z = 0; z < 3; z++) for (int x = 0; x < 3; x++) {
            Block block = switch (page) {
                case 0 -> GRID.get();
                case 1 -> switch (PoolStructure.REFERENCE.cell(x, z)) {
                    case LEU_FUEL_ROD -> FUEL.get();
                    case GRAPHITE_MODERATOR -> GRAPHITE.get();
                    case CONTROL_ROD -> CONTROL.get();
                    case REFLECTOR -> WALL.get();
                    case WATER_COOLANT -> Blocks.WATER;
                    case EMPTY -> Blocks.AIR;
                };
                case 2 -> x == 1 && z == 0 ? CONTROLLER.get() : x == 1 && z == 1 ? Blocks.WATER : WALL.get();
                default -> throw new IllegalArgumentException("Unknown blueprint page " + page);
            };
            parts.add(new Part(x, page, z, block));
        }
        return List.copyOf(parts);
    }
}
