package com.nucleolab.machine;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The vanilla collision and outline queries both use this shape. */
public abstract class InstrumentBlock extends Block {
    private record Profile(String name, Direction front) {}
    private static final Map<Profile, VoxelShape> SHAPES = new ConcurrentHashMap<>();
    private volatile VoxelShape fixed;

    // Non-cubic instruments still exclude flowing fluid. This legacy material
    // flag does not fill the collision, selection or light-occlusion shape.
    protected InstrumentBlock(Properties settings) { super(settings.forceSolidOn()); }

    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tips,
                                          TooltipFlag flag) {
        super.appendHoverText(stack, context, tips, flag);
        if (this instanceof FloorInstrumentBlock machine) {
            var cells = InstrumentLayout.of(machine.equipmentId()).keySet();
            int x = 0, y = 0, z = 0;
            for (var p : cells) {
                x = Math.max(x, Math.abs(p.getX()));
                y = Math.max(y, p.getY());
                z = Math.max(z, p.getZ());
            }
            tips.add(Component.translatable("tooltip.nucleolab.install", 2*x+1, y+1, z+1));
            tips.add(Component.translatable("tooltip.nucleolab.fold"));
        } else if (defaultBlockState().hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            tips.add(Component.translatable("tooltip.nucleolab.embedded"));
        }
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        var facing = BlockStateProperties.HORIZONTAL_FACING;
        if (state.hasProperty(facing)) {
            return SHAPES.computeIfAbsent(new Profile(BuiltInRegistries.BLOCK.getKey(this).getPath(), state.getValue(facing)), InstrumentBlock::create);
        }
        if (fixed == null) {
            String id = BuiltInRegistries.BLOCK.getKey(this).getPath();
            fixed = SHAPES.computeIfAbsent(new Profile(id, Direction.NORTH), InstrumentBlock::create);
        }
        return fixed;
    }

    // Retain attachment support for existing redstone, levers and signage.
    @Override protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter world, BlockPos pos) {
        return Shapes.block();
    }

    protected static VoxelShape profile(String name, Direction facing) {
        return SHAPES.computeIfAbsent(new Profile(name,facing),InstrumentBlock::create);
    }

    private static VoxelShape create(Profile p) {
        var builder = new InstrumentGeometry.Parts() {
            VoxelShape shape = Shapes.empty();

            void add(double x, double y, double z, double u, double v, double w) {
                VoxelShape piece = switch (p.front) {
                    case DOWN -> box(x,z,16-v,u,w,16-y);
                    case EAST -> box(16-w,y,x,16-z,v,u);
                    case SOUTH -> box(16-u,y,16-w,16-x,v,16-z);
                    case WEST -> box(z,y,16-u,w,v,16-x);
                    default -> box(x,y,z,u,v,w);
                };
                shape = Shapes.joinUnoptimized(shape, piece, BooleanOp.OR);
            }

            @Override public void part(float x, float y, float z, float u, float v, float w, String finish, float tilt) {
                if (tilt == 0) {
                    add(x,y,z,u,v,w);
                    return;
                }
                // The console's two keyboards tilt about their lower centre. Sample the
                // rotated cross section at quarter-pixel intervals, including its end faces.
                double a = Math.toRadians(tilt), c = Math.cos(a), s = Math.sin(a);
                double mid = (z+w)/2, half = (w-z)/2;
                double start = -half*c + Math.min(0,(v-y)*s);
                double end = half*c + Math.max(0,(v-y)*s);
                for (double t = start; t < end; t += .25) {
                    double next = Math.min(t+.25, end);
                    double q = (t+next)/2;
                    double low = Math.max(-q*s/c, (-half+q*c)/s);
                    double high = Math.min((v-y-q*s)/c, (half+q*c)/s);
                    if (s < 0) {
                        low = Math.max(-q*s/c, (half+q*c)/s);
                        high = Math.min((v-y-q*s)/c, (-half+q*c)/s);
                    }
                    if (high > low) add(x,y+low,mid+t,u,y+high,mid+next);
                }
            }
        };
        InstrumentGeometry.describe(p.name, builder);
        return builder.shape.optimize();
    }
}
