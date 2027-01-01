package com.nucleolab.power;

import com.nucleolab.detector.CrystalFurnaceControllerBlockEntity;
import com.nucleolab.detector.SampleHandoff;
import net.minecraft.server.level.ServerPlayer;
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

    static {
        com.nucleolab.climate.InfoPanelNet.registerHandler("energy_buffer", (p, pos, btn) -> {
            if (p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= 100
                    && p.serverLevel().getBlockEntity(pos) instanceof Entity be) openPanel(p, pos, be);
        });
    }

    private static boolean openPanel(ServerPlayer p, BlockPos pos, Entity be) {
        int fe = be.storage.getEnergyStored(), max = Math.max(1, be.storage.getMaxEnergyStored());
        var meters = java.util.List.of(new com.nucleolab.climate.InfoPanelNet.Meter(
                Component.translatable("schoolui.nucleolab.meter.energy"),
                Component.literal(fe + " / " + max + " FE"), fe / (float) max,
                fe > 0 ? com.nucleolab.climate.InfoPanelNet.GREEN : com.nucleolab.climate.InfoPanelNet.CYAN));
        var lines = java.util.List.<Component>of(Component.translatable("power.nucleolab.stored", fe, max));
        var btns = java.util.List.of(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(1,
                Component.translatable("stationui.nucleolab.refresh"), true, false));
        return com.nucleolab.climate.InfoPanelNet.showInteractive(p, pos, "energy_buffer",
                be.getBlockState().getBlock().getName(), Component.literal(fe + " FE"),
                meters, lines, Component.empty(), fe > 0 ? com.nucleolab.climate.InfoPanelNet.GREEN : com.nucleolab.climate.InfoPanelNet.CYAN, btns);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof Entity be) {
            // Before 24.28 the classroom's power supply covered the only exposed controller face.
            // Only its outward face acts as a panel. The top and sides still read the buffer.
            var front = hit.getDirection();
            var panel = pos.relative(front.getOpposite());
            if (front.getAxis().isHorizontal() && player instanceof ServerPlayer user
                    && player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty()
                    && level.isLoaded(panel) && level.getBlockEntity(panel) instanceof CrystalFurnaceControllerBlockEntity furnace
                    && furnace.front() == front && SampleHandoff.reachable(user, furnace)) {
                if (!SampleHandoff.collect(user, furnace)) user.openMenu(furnace, panel);
                return InteractionResult.CONSUME;
            }
            if (player instanceof ServerPlayer sp && openPanel(sp, pos, be)) return InteractionResult.CONSUME;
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
