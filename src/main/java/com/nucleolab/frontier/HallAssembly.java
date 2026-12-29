package com.nucleolab.frontier;

import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Project a drawing into world coordinates once. Only coordinates and block
 * types survive the scan, never chunks, levels or neighbouring entities. */
final class HallAssembly {
    record Member(BlockPos pos, Block block, MonumentalScanner.Part drawing) {
        Member(BlockPos pos,Block block) {this(pos,block,null);}
    }
    record Fault(Member member, boolean unloaded) {}
    private record Section(ChunkPos chunk, List<Member> members) {}
    private final List<Section> sections;
    private final Direction forward;
    private final Block plinth;
    private final BlockPos indicator;
    final int size;

    HallAssembly(MonumentalKind kind, BlockPos center, Block controller, Direction forward,
                 Block plinth, boolean variant, boolean previous) {
        this.forward = forward;
        this.plinth = plinth;
        var drawing = MonumentalScanner.assembly(kind, plinth, variant, previous);
        var origin = drawing.consoles().stream().filter(c -> c.block() == controller)
                .findFirst().orElseThrow().position();
        var indexed = new LinkedHashMap<ChunkPos, List<Member>>();
        var right = forward.getClockWise();
        var parts = new ArrayList<>(drawing.parts());
        if (plinth == null) {
            // Compact scans formerly counted only subsystem materials.
            for (var c : drawing.consoles()) if (!parts.contains(c)) parts.add(c);
        }
        BlockPos lamp = null;
        for (var part : parts) {
            var d = part.position().subtract(origin);
            var p = center.relative(right,d.getX()).relative(forward,d.getZ()).above(d.getY());
            if (part.block() == Blocks.WAXED_COPPER_BULB && !((plinth==Blocks.MAGENTA_GLAZED_TERRACOTTA || plinth==Blocks.WHITE_GLAZED_TERRACOTTA)
                    && controller==com.nucleolab.accelerator.AcceleratorContent.TANDEM_LINAC_INJECTOR.get())) lamp = p;
            indexed.computeIfAbsent(new ChunkPos(p), ignored -> new ArrayList<>()).add(new Member(p,part.block(),part));
        }
        sections = indexed.entrySet().stream().map(e -> new Section(e.getKey(),e.getValue())).toList();
        size = parts.size();
        indicator = lamp;
    }

    /** The instrument-side pilot is part of the drawing. Never write through
     * a replacement block or keep a remote chunk loaded for an indicator. */
    void indicate(ServerLevel level, boolean live) {
        if (indicator == null || !level.isLoaded(indicator)) return;
        var light = level.getBlockState(indicator);
        if (light.is(Blocks.WAXED_COPPER_BULB) && light.getValue(BlockStateProperties.LIT) != live)
            level.setBlock(indicator,light.setValue(BlockStateProperties.LIT,live),indicatorFlags(indicator,level::isLoaded));
    }

    // Changing LIT does not change the shape. Vanilla neighbour propagation
    // reads one block out, and comparators can read through a second block.
    // Neither may bring an unavailable section back online during a trip.
    static int indicatorFlags(BlockPos pos, Predicate<BlockPos> loaded) {
        for (var direction : Direction.Plane.HORIZONTAL) {
            if (!loaded.test(pos.relative(direction,2))) return Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
        }
        return Block.UPDATE_ALL;
    }

    void interlocks(java.util.function.Consumer<BlockPos> output) {
        for(var section:sections)for(var member:section.members())output.accept(member.pos());
    }

    Fault inspect(ServerLevel level) {
        // A partial view cannot distinguish an in-flight load from physical damage.
        for (var section : sections) {
            var key = section.chunk;
            if (level.getChunkSource().getChunkNow(key.x,key.z) == null)
                return new Fault(section.members.getFirst(),true);
        }
        for (var section : sections) {
            var p = section.chunk;
            var chunk = level.getChunkSource().getChunkNow(p.x,p.z);
            if (chunk == null) return new Fault(section.members.getFirst(),true);
            for (var member : section.members) {
                var actual = chunk.getBlockState(member.pos);
                if (!member.drawing.matches(actual,forward) || (member.block == plinth
                        && actual.getValue(BlockStateProperties.HORIZONTAL_FACING) != forward))
                    return new Fault(member,false);
            }
        }
        return null;
    }
}
