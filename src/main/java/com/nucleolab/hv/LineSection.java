package com.nucleolab.hv;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import static com.nucleolab.hv.LineBlock.FACE;

/** Non-inventory bearing sections. Stable cell names are drawn from the actual CAD coordinates. */
public final class LineSection extends Block {
    public static final Property<String> PART=new Property<>("part",String.class){
        @Override public Collection<String> getPossibleValues(){return LineShape.sections().keySet();}
        @Override public String getName(String name){return name;}
        @Override public Optional<String> getValue(String text){
            return Optional.ofNullable(LineShape.sections().get(text)).map(c->c.key);
        }
    };
    LineSection(){
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion().dynamicShape().forceSolidOn()
                .pushReaction(PushReaction.BLOCK).strength(2.5f));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACE,PART);}
    public static LineShape.Cell cell(BlockState s){return LineShape.sections().get(s.getValue(PART));}
    public static BlockPos root(BlockState s,BlockPos p){return p.subtract(cell(s).delta(s.getValue(FACE)));}
    private static boolean present(LevelReader l,BlockPos base,BlockState s){
        if(!l.hasChunkAt(base))return false;
        var owner=l.getBlockState(base);
        return owner.is(HighVoltage.block(cell(s).kind))&&owner.getValue(FACE)==s.getValue(FACE);
    }
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACE,r.rotate(s.getValue(FACE)));}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return cell(s).shape(s.getValue(FACE));
    }
    @Override public ItemStack getCloneItemStack(LevelReader l,BlockPos p,BlockState s){
        return present(l,root(s,p),s)?new ItemStack(HighVoltage.block(cell(s).kind)):ItemStack.EMPTY;
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player user,BlockHitResult hit){
        var base=root(s,p);
        if(!present(l,base,s)||!l.mayInteract(user,base))return InteractionResult.PASS;
        return l.getBlockState(base).useWithoutItem(l,user,hit.withPosition(base));
    }
    @Override public BlockState playerWillDestroy(Level l,BlockPos p,BlockState s,Player player){
        if(!l.isClientSide&&player.isCreative()&&present(l,root(s,p),s))l.destroyBlock(root(s,p),false);
        return super.playerWillDestroy(l,p,s,player);
    }
    @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){
        if(!l.isClientSide&&!l.restoringBlockSnapshots&&s!=next&&present(l,root(s,p),s))
            l.destroyBlock(root(s,p),true);
        super.onRemove(s,l,p,next,moving);
    }
    @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moving){
        var base=root(s,p);
        if(!l.isClientSide&&((base.getX()>>4)!=(p.getX()>>4)||(base.getZ()>>4)!=(p.getZ()>>4)))
            l.scheduleTick(p,this,100);
    }
    @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource random){
        var base=root(s,p);
        if(l.isLoaded(base)&&!present(l,base,s))l.removeBlock(p,false);
        else l.scheduleTick(p,this,120);
    }
}
