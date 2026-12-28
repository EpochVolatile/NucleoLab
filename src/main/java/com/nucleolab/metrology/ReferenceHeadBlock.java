package com.nucleolab.metrology;

import java.util.EnumMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Physical end of one measuring chain. All items stay in the linked desk's inventory. */
public final class ReferenceHeadBlock extends Block {
    public final ReferenceStation station;
    public final ReferenceFrame frame;
    private final EnumMap<Direction,VoxelShape> shapes=new EnumMap<>(Direction.class);
    public ReferenceHeadBlock(ReferenceStation station) {
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion().pushReaction(PushReaction.BLOCK));
        this.station=station;
        this.frame=new ReferenceFrame(station);
        for (var forward:Direction.Plane.HORIZONTAL) {
            var shape=frame.shape(forward);
            if (station==ReferenceStation.BATH)
                shape=Shapes.or(shape,Shapes.box(.07,.2,.07,.93,.8,.93),Shapes.box(.23,.08,.23,.77,.92,.77));
            shapes.put(forward,shape);
        }
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
        b.add(BlockStateProperties.HORIZONTAL_FACING);
    }

    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos pos,CollisionContext ctx) {
        return shapes.get(s.getValue(BlockStateProperties.HORIZONTAL_FACING));
    }

    public BlockState facing(Direction forward) {
        return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,forward);
    }

    private StandardsBench owner(Level level,BlockPos pos,Direction forward) {
        BlockPos console=StandardsRoom.at(pos,forward,station.head.multiply(-1));
        if (level.isLoaded(console) && level.getBlockEntity(console) instanceof StandardsBench desk
                && desk.station()==station && desk.forward()==forward) return desk;
        return null;
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        for (Direction f:Direction.Plane.HORIZONTAL)
            if (owner(ctx.getLevel(),ctx.getClickedPos(),f)!=null) return facing(f);
        return facing(ctx.getHorizontalDirection());
    }

    @Override protected ItemInteractionResult useItemOn(ItemStack held,BlockState state,Level level,BlockPos pos,
                                                         Player player,InteractionHand hand,BlockHitResult hit) {
        if (hand!=InteractionHand.MAIN_HAND || held.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (held.getItem() instanceof net.minecraft.world.item.BlockItem) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        act(state,level,pos,player);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit) {
        act(state,level,pos,player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void act(BlockState state,Level level,BlockPos pos,Player player) {
        if (!(player instanceof ServerPlayer user) || !player.mayBuild() || player.isSpectator()
                || !level.mayInteract(player,pos) || !player.canInteractWithBlock(pos,0)) return;
        var desk=owner(level,pos,state.getValue(BlockStateProperties.HORIZONTAL_FACING));
        if (desk!=null && level.mayInteract(user,desk.getBlockPos())) desk.handleHead(user);
        else user.displayClientMessage(net.minecraft.network.chat.Component.translatable("met.nucleolab.head.offline"),true);
    }
}
