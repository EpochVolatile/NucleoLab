package com.nucleolab.geometry;

import com.nucleolab.NucleoLab;
import com.nucleolab.frontier.MonumentalScanner;
import com.nucleolab.nobel.BlueprintScaleInspectorItem;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Per-level transient spatial index. No auxiliary blocks or entities are saved.
 * Only changes in nearby chunks request a new scan. The movement path reads
 * completed cell shapes without looking up block entities or opening chunks. */
@EventBusSubscriber(modid = NucleoLab.MODID)
public final class FittingIndex {
    private static final class Mount {
        final BlockEntity be;
        final MonumentalKind kind;
        MonumentalScanner.Match match;
        BlockPos axis;
        Map<BlockPos,VoxelShape> cells = Map.of();

        Mount(BlockEntity be, MonumentalKind kind) {
            this.be = be;
            this.kind = kind;
        }

        void scan(Level level) {
            var hit = MonumentalScanner.locate(level, be.getBlockPos(), kind);
            if (hit.physical() || hit.forward() == null || !hit.summary().fullOneToOneScale()) {
                match = null;
                cells = Map.of();
                return;
            }
            axis = be.getBlockPos().offset(hit.offset());
            // The injector has its own animation. Only the ring console draws the housing.
            cells = be instanceof com.nucleolab.accelerator.TandemLinacBlockEntity
                    || hit.variant() && com.nucleolab.frontier.ClassroomLayout.revised(kind)
                    ? Map.of() : FittingVoxels.of(kind, hit.variant(), hit.forward());
            match = hit;
        }
    }

    private final Map<BlockEntity,Mount> owners = new java.util.IdentityHashMap<>();
    private final Long2ObjectOpenHashMap<List<Mount>> nearby = new Long2ObjectOpenHashMap<>();
    private final Set<Mount> dirty = new HashSet<>();

    public static void loaded(BlockEntity be) {
        var kind = BlueprintScaleInspectorItem.kindFor(be);
        if (kind == null || be.isRemoved() || be.getLevel() == null) return;
        var index = be.getLevel().getData(NucleoLab.FITTINGS);
        if (index.owners.containsKey(be)) return;
        var mount = new Mount(be,kind);
        index.owners.put(be,mount);
        index.watch(mount, true);
        index.dirty.add(mount);
    }

    public static void removed(BlockEntity be) {
        if (be.getLevel() == null) return;
        var index = be.getLevel().getExistingDataOrNull(NucleoLab.FITTINGS);
        if (index == null) return;
        var mount = index.owners.remove(be);
        if (mount != null) {
            index.watch(mount, false);
            index.dirty.remove(mount);
        }
    }

    private void watch(Mount mount, boolean add) {
        var p = mount.be.getBlockPos();
        for (int x = (p.getX()-24)>>4; x <= (p.getX()+24)>>4; x++) {
            for (int z = (p.getZ()-24)>>4; z <= (p.getZ()+24)>>4; z++) {
                long k = ChunkPos.asLong(x,z);
                if (add) nearby.computeIfAbsent(k, a -> new ArrayList<>()).add(mount);
                else {
                    var list = nearby.get(k);
                    list.remove(mount);
                    if (list.isEmpty()) nearby.remove(k);
                }
            }
        }
    }

    public static void changed(Level level, long chunk, BlockState before, BlockState next) {
        var index = level.getExistingDataOrNull(NucleoLab.FITTINGS);
        if (index == null || !index.nearby.containsKey(chunk)) return;
        if (NucleoLab.MODID.equals(BuiltInRegistries.BLOCK.getKey(before.getBlock()).getNamespace())
                || NucleoLab.MODID.equals(BuiltInRegistries.BLOCK.getKey(next.getBlock()).getNamespace())) {
            index.dirty.addAll(index.nearby.get(chunk));
        }
    }

    private static void changed(Level level, long chunk) {
        var index = level.getExistingDataOrNull(NucleoLab.FITTINGS);
        if (index == null) return;
        var list = index.nearby.get(chunk);
        if (list != null) index.dirty.addAll(list);
    }

    @SubscribeEvent public static void chunkLoaded(ChunkEvent.Load event) { chunk(event); }
    @SubscribeEvent public static void chunkUnloaded(ChunkEvent.Unload event) { chunk(event); }

    private static void chunk(ChunkEvent event) {
        if (event.getLevel() instanceof Level level) changed(level, event.getChunk().getPos().toLong());
    }

    @SubscribeEvent public static void tick(LevelTickEvent.Post event) {
        var level = event.getLevel();
        var index = level.getExistingDataOrNull(NucleoLab.FITTINGS);
        if (index == null || index.dirty.isEmpty()) return;
        for (var mount : List.copyOf(index.dirty)) {
            index.dirty.remove(mount);
            if (mount.be.isRemoved() || !level.isLoaded(mount.be.getBlockPos())
                    || level.getBlockEntity(mount.be.getBlockPos()) != mount.be) removed(mount.be);
            else mount.scan(level);
        }
    }

    public static MonumentalScanner.Match match(BlockEntity be) {
        if (be.getLevel() == null) return null;
        var index = be.getLevel().getExistingDataOrNull(NucleoLab.FITTINGS);
        var mount = index == null ? null : index.owners.get(be);
        return mount == null ? null : mount.match;
    }

    public static VoxelShape shape(BlockGetter world, BlockPos pos) {
        if (!(world instanceof Level level)) return Shapes.empty();
        var index = level.getExistingDataOrNull(NucleoLab.FITTINGS);
        if (index == null) return Shapes.empty();
        var list = index.nearby.get(ChunkPos.asLong(pos));
        if (list == null) return Shapes.empty();
        VoxelShape shape = Shapes.empty();
        for (int i=0; i<list.size(); i++) {
            var mount = list.get(i);
            if (mount.match == null || !mount.axis.closerThan(pos, 24)) continue;
            var part = mount.cells.get(pos.subtract(mount.axis));
            if (part != null && part != shape) shape = shape.isEmpty() ? part : Shapes.or(shape,part);
        }
        return shape;
    }

    /** A console or inventory remains usable along the original unobstructed
     * vanilla ray. Never redirect a click to a remote controller through a wall. */
    public static VoxelShape outline(BlockGetter world, BlockPos pos, CollisionContext context) {
        var shape = shape(world,pos);
        if (shape.isEmpty() || !(context instanceof EntityCollisionContext c) || !(c.getEntity() instanceof Player player))
            return shape;
        if (player.isShiftKeyDown()) return Shapes.empty();
        var from = player.getEyePosition();
        var to = from.add(player.getLookAngle().scale(player.blockInteractionRange()));
        var hit = world.clip(new ClipContext(from,to,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,player) {
            @Override public VoxelShape getBlockShape(BlockState state, BlockGetter view, BlockPos p) {
                return state.isAir() ? Shapes.empty() : super.getBlockShape(state,view,p);
            }
        });
        return hit.getType() == HitResult.Type.BLOCK && world.getBlockState(hit.getBlockPos()).hasBlockEntity()
                ? Shapes.empty() : shape;
    }
}
