package com.nucleolab.machine;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS;

/** Passive hardware and the shells of powered machines share the same drawing. */
public class EquipmentBlock extends Block {
    public final String model;

    public EquipmentBlock(String model, Properties properties) {
        super(properties.noOcclusion());
        this.model = model;
    }

    public static Block part(String id, Properties properties) {
        return switch (id) {
            case "beam_pipe", "srf_cryomodule_block", "neutron_supermirror_guide",
                 "marx_transmission_line", "laser_beamline_port", "fodo_dipole_magnet",
                 "coolant_port", "superconducting_bending_magnet", "nbi_heating_injector",
                 "beam_dump_shield", "muon_storage_magnet" -> new Line(id,properties);
            default -> new EquipmentBlock(id,properties);
        };
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        var face = state.hasProperty(AXIS) ? Direction.fromAxisAndDirection(state.getValue(AXIS),
                Direction.AxisDirection.NEGATIVE) : Direction.NORTH;
        return InstrumentBlock.profile(model,face);
    }

    // Preserve existing attachments, including redstone on the maintenance side.
    @Override protected VoxelShape getBlockSupportShape(BlockState state,BlockGetter world,BlockPos pos) {
        return Shapes.block();
    }

    public static class Line extends EquipmentBlock {
        public Line(String id, Properties properties) {
            super(id, properties);
            registerDefaultState(defaultBlockState().setValue(AXIS,Direction.Axis.Z));
        }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) {
            builder.add(AXIS);
        }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
            return defaultBlockState().setValue(AXIS,c.getClickedFace().getAxis());
        }
        @Override protected BlockState rotate(BlockState state, Rotation rotation) {
            var axis = state.getValue(AXIS);
            return state.setValue(AXIS,rotation.rotate(Direction.fromAxisAndDirection(axis,
                    Direction.AxisDirection.POSITIVE)).getAxis());
        }
    }

    /** Resolve line axes from the complete plan, before any neighbour updates. */
    public static void orient(Map<BlockPos, BlockState> plan) {
        plan.replaceAll((p,s) -> oriented(plan,p,s));
    }

    /** Queued campuses orient one cell at a time against the same complete plan. */
    public static BlockState oriented(Map<BlockPos, BlockState> plan,BlockPos p,BlockState s) {
        if (!(s.getBlock() instanceof Line)) return s;
        int best=0;
        for (var axis:Direction.Axis.values()) {
            int score=0;
            for (int n:new int[]{-1,1}) {
                BlockState next=plan.get(p.relative(axis,n));
                if (next!=null && next.getBlock() instanceof EquipmentBlock)
                    score+=next.is(s.getBlock())?4:next.getBlock() instanceof Line?2:1;
            }
            if (score>best) { s=s.setValue(AXIS,axis); best=score; }
        }
        return s;
    }
}
