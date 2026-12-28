package com.nucleolab.frontier;

import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

/** Local +X is right and +Z is forward, matching MonumentalScanner.nextPart. */
public final class BlueprintLayers {
    public record Layer(int y, Map<BlockPos, Block> cells, Map<Block, Integer> counts) {}
    public final MonumentalKind kind;
    public final BlockPos console;
    public final int minX, maxX, minZ, maxZ;
    public final List<Layer> layers;
    public final Map<Block, Integer> totals;

    public BlueprintLayers(MonumentalKind kind) {
        this.kind = kind;
        var plan = MonumentalLayout.of(kind).blocks();
        console = plan.entrySet().stream().filter(e ->
                e.getValue().getBlock() instanceof net.minecraft.world.level.block.EntityBlock factory
                        && com.nucleolab.nobel.BlueprintScaleInspectorItem.kindFor(
                        factory.newBlockEntity(e.getKey(), e.getValue())) == kind)
                .map(Map.Entry::getKey).findFirst().orElseThrow();
        minX = plan.keySet().stream().mapToInt(BlockPos::getX).min().orElseThrow();
        maxX = plan.keySet().stream().mapToInt(BlockPos::getX).max().orElseThrow();
        minZ = plan.keySet().stream().mapToInt(BlockPos::getZ).min().orElseThrow();
        maxZ = plan.keySet().stream().mapToInt(BlockPos::getZ).max().orElseThrow();
        var slices = new TreeMap<Integer, Map<BlockPos, Block>>();
        var counts = new LinkedHashMap<Block, Integer>();
        plan.forEach((p, state) -> {
            if (state.isAir()) return;
            slices.computeIfAbsent(p.getY(), k -> new LinkedHashMap<>()).put(p, state.getBlock());
            counts.merge(state.getBlock(), 1, Integer::sum);
        });
        totals = Collections.unmodifiableMap(counts);
        var all = new ArrayList<Layer>();
        for (int y = slices.firstKey(); y <= slices.lastKey(); y++) {
            var cells = slices.getOrDefault(y, Map.of());
            var row = new LinkedHashMap<Block, Integer>();
            cells.values().forEach(b -> row.merge(b, 1, Integer::sum));
            all.add(new Layer(y, Collections.unmodifiableMap(cells), Map.copyOf(row)));
        }
        layers = List.copyOf(all);
    }

    public boolean required(Block b) {
        return b == MonumentalLayout.of(kind).blocks().get(console).getBlock()
                || MonumentalScanner.matchBit(kind, b) >= 0;
    }

    public int step(int current, int delta) {
        return Math.floorMod(current + delta, layers.size());
    }
}
