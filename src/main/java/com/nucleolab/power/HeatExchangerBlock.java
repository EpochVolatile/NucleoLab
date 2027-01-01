package com.nucleolab.power;

import com.nucleolab.physics.reactor.HeatCycle;
import com.nucleolab.physics.reactor.ReactorState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class HeatExchangerBlock extends com.nucleolab.machine.EquipmentBlock implements EntityBlock {
    public HeatExchangerBlock() { super("heat_exchanger", Properties.ofFullCopy(Blocks.IRON_BLOCK)); }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Entity(pos, state); }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                               Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.WATER_BUCKET) && !stack.is(Items.BUCKET)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection());
            showWater(level, pos, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) showWater(level, pos, player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    static {
        com.nucleolab.climate.InfoPanelNet.registerHandler("heat_exchanger", (p, pos, btn) -> {
            if (p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= 100
                    && p.serverLevel().getBlockEntity(pos) instanceof Entity be) openPanel(p, pos, be);
        });
    }

    private static boolean openPanel(net.minecraft.server.level.ServerPlayer p, BlockPos pos, Entity be) {
        int mb = be.tank.getFluidAmount(), cap = Math.max(1, be.tank.getCapacity());
        var meters = java.util.List.of(new com.nucleolab.climate.InfoPanelNet.Meter(
                Component.translatable("stationui.nucleolab.water"),
                Component.literal(mb + " / " + cap + " mB"), mb / (float) cap,
                mb >= HeatCycle.WATER_CHARGE_MB ? com.nucleolab.climate.InfoPanelNet.CYAN : com.nucleolab.climate.InfoPanelNet.GOLD));
        var lines = java.util.List.<Component>of(Component.translatable("power.nucleolab.water", mb, cap));
        var btns = java.util.List.of(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(1,
                Component.translatable("stationui.nucleolab.refresh"), true, false));
        return com.nucleolab.climate.InfoPanelNet.showInteractive(p, pos, "heat_exchanger",
                be.getBlockState().getBlock().getName(), Component.literal(mb + " mB"),
                meters, lines, Component.empty(), mb >= HeatCycle.WATER_CHARGE_MB ? com.nucleolab.climate.InfoPanelNet.CYAN : com.nucleolab.climate.InfoPanelNet.GOLD, btns);
    }

    private static void showWater(Level level, BlockPos pos, Player player) {
        if (level.getBlockEntity(pos) instanceof Entity be) {
            if (player instanceof net.minecraft.server.level.ServerPlayer sp && openPanel(sp, pos, be)) return;
            player.displayClientMessage(Component.translatable("power.nucleolab.water", be.tank.getFluidAmount(),
                    be.tank.getCapacity()), true);
        }
    }

    /** One connected heat sink per controller step. The water returns from the condenser. */
    public static Link find(ServerLevel level, BlockPos controller) {
        for (Direction side : Direction.values()) {
            var adjacent = controller.relative(side);
            if (!level.isLoaded(adjacent) || !(level.getBlockEntity(adjacent) instanceof Entity heat)
                    || heat.tank.getFluidAmount() < HeatCycle.WATER_CHARGE_MB) continue;
            for (Direction exit : Direction.values()) {
                var output = adjacent.relative(exit);
                if (level.isLoaded(output) && level.getBlockEntity(output) instanceof SteamTurbineBlock.Entity turbine
                        && turbine.space() > 0) return new Link(heat, turbine);
            }
        }
        return null;
    }

    public record Link(Entity exchanger, SteamTurbineBlock.Entity turbine) {
        public double cooling(ReactorState core) {
            return HeatCycle.cooling(core, exchanger.tank.getFluidAmount(), turbine.space());
        }

        public int transfer(ReactorState before, ReactorState after, double cooling, double seconds) {
            int amount = HeatCycle.generated(before, after, cooling, seconds, Integer.MAX_VALUE);
            if(com.nucleolab.team.Progression.pool.getAsBoolean())
                amount=HeatCycle.teaching(amount,seconds);
            return turbine.generate(Math.min(turbine.space(),amount));
        }
    }

    public static final class Entity extends BlockEntity {
        private final FluidTank tank = new FluidTank(4000, fluid -> fluid.is(Fluids.WATER)) {
            @Override protected void onContentsChanged() { setChanged(); }
        };

        public Entity(BlockPos pos, BlockState state) { super(PowerContent.HEAT_ENTITY.get(), pos, state); }

        public FluidTank tank() { return tank; }

        @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
            super.loadAdditional(tag, lookup);
            tank.readFromNBT(lookup, tag.getCompound("coolant"));
        }

        @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
            super.saveAdditional(tag, lookup);
            tag.put("coolant", tank.writeToNBT(lookup, new CompoundTag()));
        }
    }
}
