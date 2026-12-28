package com.nucleolab.machine;

import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Zero retains the compact housing in old palettes. Multi-cell floor machines keep their original footprint. */
public final class LabFixtures {
    private LabFixtures() {}
    public static final IntegerProperty HEAD=IntegerProperty.create("fixture",0,3);
    public static final IntegerProperty ASSAY=IntegerProperty.create("assay",0,4);
    public static final DirectionProperty FRONT=DirectionProperty.create("operator",Direction.Plane.HORIZONTAL);

    public static String model(String id,int variant) {
        if(variant==0)return id;
        return switch(id) {
            case "gas_detector_test_bench" -> switch(variant){case 1 -> "farmer_jig";case 2 -> "p10_jig";default -> "gm_jig";};
            case "semiconductor_test_bench" -> switch(variant){case 1 -> "sbd_jig";case 2 -> "pin_jig";default -> "diamond_jig";};
            case "nim_electronics_crate" -> switch(variant){case 1 -> "nim_shaper";case 2 -> "nim_pair";default -> "nim_veto";};
            case "mca_spectrometer_controller" -> switch(variant){case 1 -> "mca_nai";case 2 -> "mca_ore";case 3 -> "mca_vial";default -> "mca_alpha";};
            default -> throw new IllegalArgumentException(id);
        };
    }

    public static void select(ServerLevel level,BlockEntity machine,int head) {
        var s=machine.getBlockState();
        if(!s.hasProperty(HEAD)||s.getValue(HEAD)==head||machine.isRemoved())return;
        if(s.hasProperty(FloorInstrumentBlock.MODE)&&s.getValue(FloorInstrumentBlock.MODE).front!=null)return;
        if(level.getBlockEntity(machine.getBlockPos())==machine)
            level.setBlock(machine.getBlockPos(),s.setValue(HEAD,head),Block.UPDATE_CLIENTS);
    }

    public static final class Bench extends FloorInstrumentBlock {
        public Bench(BiFunction<BlockPos,BlockState,? extends LabMachine> factory) {
            super(factory);
            registerDefaultState(defaultBlockState().setValue(HEAD,0).setValue(FRONT,Direction.NORTH));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
            super.createBlockStateDefinition(b);b.add(FRONT,HEAD);
        }
        @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
            var s=super.getStateForPlacement(ctx);
            return s.getValue(MODE).front==null?s.setValue(FRONT,ctx.getHorizontalDirection().getOpposite()):s;
        }
        @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c) {
            if(s.getValue(MODE).front!=null)return super.getShape(s,l,p,c);
            return profile(model(equipmentId(),s.getValue(HEAD)),s.getValue(FRONT));
        }
        @Override protected BlockState rotate(BlockState s,Rotation rot){return s.setValue(FRONT,rot.rotate(s.getValue(FRONT)));}
        @Override protected BlockState mirror(BlockState s,Mirror m){return s.setValue(FRONT,m.mirror(s.getValue(FRONT)));}
    }

    public static final class Bin extends MachineBlock {
        public Bin(BiFunction<BlockPos,BlockState,? extends LabMachine> factory) {
            super(factory);
            registerDefaultState(defaultBlockState().setValue(HEAD,0).setValue(FRONT,Direction.NORTH));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT,HEAD);}
        @Override public BlockState getStateForPlacement(BlockPlaceContext ctx){
            return defaultBlockState().setValue(FRONT,ctx.getHorizontalDirection().getOpposite());
        }
        @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c) {
            return profile(model("nim_electronics_crate",s.getValue(HEAD)),s.getValue(FRONT));
        }
        @Override protected BlockState rotate(BlockState s,Rotation rot){return s.setValue(FRONT,rot.rotate(s.getValue(FRONT)));}
        @Override protected BlockState mirror(BlockState s,Mirror m){return s.setValue(FRONT,m.mirror(s.getValue(FRONT)));}
    }
}
