package com.nucleolab.fuel;

import com.nucleolab.physics.radiation.PointRadiationSource;
import com.nucleolab.physics.reactor.DecayHeatModel;
import com.nucleolab.radiation.RadiationEmitter;
import com.nucleolab.radiation.RadiationField;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class VitrifiedWasteBlock extends Block implements EntityBlock {
    VitrifiedWasteBlock() { super(Properties.ofFullCopy(Blocks.IRON_BLOCK)); }

    @Override protected void onPlace(BlockState s,net.minecraft.world.level.Level level,BlockPos p,BlockState old,boolean moving){
        if(level instanceof net.minecraft.server.level.ServerLevel l && l.canSeeSky(p.above()))
            for(var user:l.players())if(user.blockPosition().closerThan(p,24))
                user.sendSystemMessage(com.nucleolab.field.Field.msg("waste",p.toShortString()));
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Sealed(pos, state); }

    public static final class Sealed extends BlockEntity implements RadiationEmitter {
        Sealed(BlockPos pos, BlockState state) { super(FuelContent.WASTE_ENTITY.get(), pos, state); }

        @Override public Optional<PointRadiationSource> emission() {
            return Optional.of(new PointRadiationSource(RadiationField.center(worldPosition), DecayHeatModel.SEALED_WASTE));
        }
    }
}
