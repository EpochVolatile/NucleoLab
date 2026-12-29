package com.nucleolab.fuel;

import com.nucleolab.guide.GuideProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

public final class GasCentrifugeBlockEntity extends FuelProcessor {
    public static final int TICKS = 80, COST = 24;

    GasCentrifugeBlockEntity(BlockPos pos, BlockState state) {
        super(FuelContent.CENTRIFUGE_ENTITY.get(), pos, state, FuelContent.CENTRIFUGE_MENU, 1);
    }

    private boolean drum;
    public boolean driven() { return drum; }

    @Override protected void drive(net.minecraft.server.level.ServerLevel world,boolean paid) {
        if (drum == paid) return;
        drum = paid;
        world.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
    }

    @Override public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider lookup) {
        var tag = new net.minecraft.nbt.CompoundTag();
        tag.putBoolean("Drum",drum);
        return tag;
    }

    @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void loadAdditional(net.minecraft.nbt.CompoundTag tag,net.minecraft.core.HolderLookup.Provider r) {
        super.loadAdditional(tag,r);
        drum = tag.getBoolean("Drum");
    }

    @Override protected void observe(ServerPlayer player) {
        if (stack(1).is(FuelContent.PELLET.get()) || stack(2).is(FuelContent.DEPLETED.get())) {
            GuideProgress.observeFuel(player, 0);
        }
    }
}
