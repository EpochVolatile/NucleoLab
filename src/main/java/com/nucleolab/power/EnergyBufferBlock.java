package com.nucleolab.power;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** A passive load for the demonstration. The turbine pushes FE and consumers can pull it back out. */
public final class EnergyBufferBlock extends Block implements EntityBlock {
    public EnergyBufferBlock() { super(Properties.ofFullCopy(Blocks.IRON_BLOCK)); }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Entity(pos, state); }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof Entity be) {
            player.displayClientMessage(Component.translatable("power.nucleolab.stored",
                    be.storage.getEnergyStored(), be.storage.getMaxEnergyStored()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static final class Entity extends BlockEntity {
        private final EnergyStorage storage = new EnergyStorage(1_000_000, 512) {
            @Override public int receiveEnergy(int amount, boolean simulate) {
                int accepted = super.receiveEnergy(amount, simulate);
                if (!simulate && accepted > 0) setChanged();
                return accepted;
            }

            @Override public int extractEnergy(int amount, boolean simulate) {
                int extracted = super.extractEnergy(amount, simulate);
                if (!simulate && extracted > 0) setChanged();
                return extracted;
            }
        };

        public Entity(BlockPos pos, BlockState state) { super(PowerContent.BUFFER_ENTITY.get(), pos, state); }
        public IEnergyStorage storage() { return storage; }

        @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
            super.loadAdditional(tag, lookup);
            if (tag.contains("energy")) storage.deserializeNBT(lookup, tag.get("energy"));
        }

        @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
            super.saveAdditional(tag, lookup);
            tag.put("energy", storage.serializeNBT(lookup));
        }
    }
}
