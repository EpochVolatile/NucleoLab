package com.nucleolab.fusionlab;

import com.nucleolab.NucleoLab;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.registries.DeferredBlock;

/** Local isolators. A service switch belongs to the individual block, not to a menu viewer. */
public final class FusionAuxiliary extends Block {
    public enum Port {
        BEAM("NBI neutral beam head","NBI 中性束加热头",Items.ARROW),
        LH("LHCD launcher","LHCD 低杂波发射器",Items.COPPER_INGOT),
        EC("ECRH waveguide","ECRH 电子回旋波导",Items.GOLD_INGOT),
        RF("ICRF strap antenna","ICRF 离子回旋天线",Items.REDSTONE_TORCH),
        HELIUM("4.5 K distribution box","4.5 K 低温分配阀箱",Items.BLUE_ICE),
        COOLER("20 K cryocooler","20 K 闭式冷头",Items.PACKED_ICE),
        PROBE("Magnetic probe rack","磁测量探针架",Items.COMPASS),
        OPTICS("Thomson scattering optics","汤姆逊散射光学架",Items.SPYGLASS),
        NEUTRON("D–T neutron diagnostics","D–T 中子诊断架",Items.QUARTZ),
        SPECTRUM("Laser diagnostic station","激光诊断席",Items.TINTED_GLASS),
        LASER("Final optics assembly","末级激光光学端口",Items.AMETHYST_SHARD),
        TARGET("Hohlraum positioner","黑腔靶定位臂",Items.PISTON),
        REMOTE("Remote handling arm","遥操作维护臂",Items.STICKY_PISTON),
        TBM("Test blanket interface","试验包层接口",Items.BRICK),
        EB("Heat load electron gun","热负荷电子束试验头",Items.BLAZE_ROD);
        public final String en,zh;
        public final Item component;
        public final DeferredBlock<FusionAuxiliary> block;
        Port(String en,String zh,Item part) {
            this.en=en; this.zh=zh; component=part;
            block=NucleoLab.block("fusion_aux_"+name().toLowerCase(java.util.Locale.ROOT),()->new FusionAuxiliary(this));
        }
    }

    public record Box(int x,int y,int z,int u,int v,int w,String finish) {}
    public final Port port;
    private final List<Box> parts=new ArrayList<>();
    private final EnumMap<Direction,VoxelShape> shapes=new EnumMap<>(Direction.class);
    public List<Box> parts() { return List.copyOf(parts); }
    private void part(int x,int y,int z,int u,int v,int w,String name) { parts.add(new Box(x,y,z,u,v,w,name)); }

    private FusionAuxiliary(Port kind) {
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion().pushReaction(PushReaction.BLOCK));
        port=kind;
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.ENABLED,true));
        part(1,0,2,15,2,15,"carbon");
        part(2,2,3,14,3,14,"iron");
        part(5,1,1,11,2,2,"indicator");
        switch(kind) {
            case BEAM -> {
                part(3,3,6,13,14,15,"cobalt");
                for(int z:new int[]{2,5,8,11}) part(2,4,z,14,13,z+1,"iron");
                part(4,5,1,12,12,8,"brass"); part(5,6,1,11,11,2,"carbon");
                part(6,7,0,10,10,1,"teal");
            }
            case LH -> {
                part(2,3,8,14,13,14,"alloy");
                for(int x=2;x<14;x+=3) for(int y:new int[]{4,9}) {
                    part(x,y,2,x+3,y+4,9,"brass"); part(x+1,y+1,1,x+2,y+3,2,"carbon");
                }
            }
            case EC -> {
                part(3,3,8,13,12,15,"cobalt"); part(5,7,1,11,13,12,"brass");
                for(int z:new int[]{2,6,10}) part(4,6,z,12,14,z+1,"iron");
                part(6,8,0,10,12,1,"carbon");
            }
            case RF -> {
                part(2,3,10,14,15,14,"carbon");
                for(int x:new int[]{3,7,11}) {
                    part(x,4,2,x+2,14,4,"brass");
                    for(int y:new int[]{4,12}) part(x,y,4,x+2,y+2,10,"oxide");
                }
            }
            case HELIUM,COOLER -> {
                boolean cold=kind==Port.HELIUM;
                part(2,3,6,14,cold?12:9,14,cold?"ceramic":"cobalt");
                for(int x:new int[]{4,10}) {
                    part(x,4,2,x+2,15,5,"teal"); part(x-1,12,1,x+3,14,7,"iron");
                    part(x,13,0,x+2,15,2,cold?"cobalt":"oxide");
                }
                if(!cold) for(int y=9;y<=15;y+=2) part(3,y,7,13,y+1,14,"alloy");
                else part(5,9,4,11,12,6,"window");
            }
            case OPTICS,PROBE -> {
                part(2,3,8,5,15,13,"carbon"); part(11,3,8,14,15,13,"carbon");
                part(3,4,7,13,8,14,"alloy"); part(4,5,6,12,7,7,"teal");
                part(2,13,7,14,15,14,"iron");
                if(kind==Port.OPTICS) {
                    part(5,8,2,11,14,15,"cobalt"); part(6,9,0,10,13,2,"window");
                } else for(int x:new int[]{4,7,10}) {
                    part(x,10,0,x+1,11,12,"gold");part(x,9,2,x+1,12,4,"oxide");
                }
            }
            case NEUTRON -> {
                part(2,3,8,14,6,14,"iron");
                for(int x:new int[]{3,9}) {
                    part(x,6,4,x+4,14,14,"alloy");
                    part(x,7,2,x+4,13,4,"ceramic");
                    part(x+1,8,1,x+3,12,2,"gold");
                }
                part(1,14,5,15,15,13,"amber");
            }
            case SPECTRUM -> {
                part(1,3,4,15,6,15,"alloy");
                part(2,6,10,14,15,14,"carbon");
                part(3,7,9,13,14,10,"window");
                for(int x=4;x<12;x+=2)part(x,8,8,x+1,9+(x%3)*2,9,"teal");
                part(3,6,2,13,7,7,"iron");
                part(4,7,3,11,8,5,"gold");
            }
            case LASER,EB -> {
                part(4,3,6,12,7,13,"iron");part(3,5,4,13,14,15,"carbon");
                part(2,4,2,14,15,4,kind==Port.EB?"brass":"ceramic");
                part(4,6,1,12,13,2,"window");part(6,8,0,10,11,1,kind==Port.EB?"oxide":"teal");
                if(kind==Port.EB) for(int z=6;z<14;z+=2)part(2,5,z,14,14,z+1,"alloy");
            }
            case TARGET,REMOTE -> {
                boolean robot=kind==Port.REMOTE;
                part(4,3,6,12,6,14,"alloy");part(6,6,9,10,14,13,robot?"amber":"iron");
                part(4,11,8,12,15,14,"carbon");part(6,12,2,11,14,9,robot?"amber":"ceramic");
                part(6,8,2,10,12,5,"iron");
                if(robot) for(int x:new int[]{5,10}) part(x,6,0,x+1,10,5,"brass");
                else {part(7,9,0,9,10,3,"gold");part(7,8,0,9,11,1,"oxide");}
            }
            case TBM -> {
                part(2,3,7,14,14,14,"alloy");
                for(int y=4;y<=12;y+=3) part(3,y,2,13,y+2,7,"oxide");
                for(int x:new int[]{4,11}) part(x,4,1,x+1,15,2,"brass");
            }
        }
        for(var f:Direction.Plane.HORIZONTAL) {
            VoxelShape shape=Shapes.empty();
            for(var b:parts) shape=Shapes.joinUnoptimized(shape,switch(f){
                case EAST -> box(16-b.w,b.y,b.x,16-b.z,b.v,b.u);
                case SOUTH -> box(16-b.u,b.y,16-b.w,16-b.x,b.v,16-b.z);
                case WEST -> box(b.z,b.y,16-b.u,b.w,b.v,16-b.x);
                default -> box(b.x,b.y,b.z,b.u,b.v,b.w);
            },BooleanOp.OR);
            shapes.put(f,shape.optimize());
        }
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
        b.add(BlockStateProperties.HORIZONTAL_FACING,BlockStateProperties.ENABLED);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,c.getHorizontalDirection().getOpposite());
    }
    @Override protected VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext ctx) {
        return shapes.get(state.getValue(BlockStateProperties.HORIZONTAL_FACING));
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit) {
        if (!player.mayBuild() || player.isSpectator() || !l.mayInteract(player,p)) return InteractionResult.FAIL;
        if (!l.isClientSide) {
            var next=s.cycle(BlockStateProperties.ENABLED);
            l.setBlockAndUpdate(p,next);
            player.displayClientMessage(Component.translatable(next.getValue(BlockStateProperties.ENABLED)?
                    "fusionlab.nucleolab.aux.on":"fusionlab.nucleolab.aux.off",getName()),true);
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
