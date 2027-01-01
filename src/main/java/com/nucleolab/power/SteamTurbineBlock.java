package com.nucleolab.power;

import com.nucleolab.team.Access;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public final class SteamTurbineBlock extends com.nucleolab.machine.EquipmentBlock implements EntityBlock {
    @Override protected boolean hasAnalogOutputSignal(BlockState state){return true;}
    @Override protected int getAnalogOutputSignal(BlockState state,Level level,BlockPos pos){
        if(!(level.getBlockEntity(pos) instanceof Entity be))return 0;
        var port=be.output();
        return (int)Math.ceilDiv(15L*port.getEnergyStored(),Math.max(1,port.getMaxEnergyStored()));
    }
    public SteamTurbineBlock() { super("steam_turbine", Properties.ofFullCopy(Blocks.IRON_BLOCK)); }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Entity(pos, state); }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != PowerContent.TURBINE_ENTITY.get()) return null;
        return (world, pos, block, entity) -> ((Entity) entity).push();
    }

    static {
        com.nucleolab.climate.InfoPanelNet.registerHandler("steam_turbine", (p, pos, btn) -> {
            if (p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= 100
                    && p.serverLevel().getBlockEntity(pos) instanceof Entity be) openPanel(p, pos, be);
        });
    }

    private static boolean openPanel(net.minecraft.server.level.ServerPlayer p, BlockPos pos, Entity be) {
        int fe = be.output().getEnergyStored(), max = Math.max(1, be.output().getMaxEnergyStored());
        var meters = java.util.List.of(new com.nucleolab.climate.InfoPanelNet.Meter(
                Component.translatable("schoolui.nucleolab.meter.energy"),
                Component.literal(fe + " / " + max + " FE"), fe / (float) max,
                fe > 0 ? com.nucleolab.climate.InfoPanelNet.GREEN : com.nucleolab.climate.InfoPanelNet.CYAN));
        var lines = java.util.List.<Component>of(Component.translatable("power.nucleolab.stored", fe, max));
        var btns = java.util.List.of(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(1,
                Component.translatable("stationui.nucleolab.refresh"), true, false));
        return com.nucleolab.climate.InfoPanelNet.showInteractive(p, pos, "steam_turbine",
                be.getBlockState().getBlock().getName(), Component.literal(fe + " FE"),
                meters, lines, Component.empty(), fe > 0 ? com.nucleolab.climate.InfoPanelNet.GREEN : com.nucleolab.climate.InfoPanelNet.CYAN, btns);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof Entity be) {
            if (player instanceof net.minecraft.server.level.ServerPlayer sp && openPanel(sp, pos, be))
                return InteractionResult.CONSUME;
            player.displayClientMessage(Component.translatable("power.nucleolab.stored",
                    be.output().getEnergyStored(), be.output().getMaxEnergyStored()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static final class Entity extends BlockEntity {
        private final Generator output = new Generator();
        private int load;
        private long lastWork = -1;
        public int electricalLoad(){return load;}

        private void setLoad(int next) {
            if (load==next) return;
            load=next;
            level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),Block.UPDATE_CLIENTS);
        }

        @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
            var tag=new CompoundTag();
            tag.putInt("AudioLoad",load);
            return tag;
        }
        @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket(){
            return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
        }

        public Entity(BlockPos pos, BlockState state) { super(PowerContent.TURBINE_ENTITY.get(), pos, state); }

        public IEnergyStorage output() { return output; }
        int space() { return output.getMaxEnergyStored() - output.getEnergyStored(); }
        int generate(int amount) {
            if(!(level instanceof net.minecraft.server.level.ServerLevel s))return output.generate(amount);
            int spare=com.nucleolab.climate.CleanGrid.dispatch(s,worldPosition,amount);
            int n=amount-spare+output.generate(spare);
            if(n>0){
                com.nucleolab.climate.ClimateData.get(s).power(n,true);
                lastWork=s.getGameTime();
                setLoad(com.nucleolab.physics.feedback.Drive.load(n,2560));
            }
            return n;
        }

        private void push() {
            if (level == null) return;
            if (load>0 && level.getGameTime()-lastWork>10) setLoad(0);
            if (output.getEnergyStored() == 0) return;
            int budget = output.extractEnergy(512, true);
            for (Direction dir : Direction.values()) {
                if (budget == 0) break;
                BlockPos next = worldPosition.relative(dir);
                if (!Access.maySupply(this,next)) continue;
                if(level.getBlockEntity(next) instanceof com.nucleolab.hv.LineEntity station){
                    budget-=output.extractEnergy(station.generation(this,budget),false);
                    continue;
                }
                var receiver = level.getCapability(Capabilities.EnergyStorage.BLOCK, next, dir.getOpposite());
                if (receiver == null || !receiver.canReceive()) continue;
                int accepted = receiver.receiveEnergy(budget, false);
                budget -= output.extractEnergy(accepted, false);
            }
        }

        private final class Generator extends EnergyStorage {
            Generator() { super(120000, 0, 512); }

            int generate(int amount) {
                int accepted = Math.clamp(amount, 0, capacity - energy);
                if (accepted > 0) {
                    energy += accepted;
                    setChanged();
                }
                return accepted;
            }

            @Override public int extractEnergy(int amount, boolean simulate) {
                int extracted = super.extractEnergy(amount, simulate);
                if (!simulate && extracted > 0) setChanged();
                return extracted;
            }
        }

        @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
            super.loadAdditional(tag, lookup);
            load=Math.clamp(tag.getInt("AudioLoad"),0,16);
            if (tag.contains("energy")) output.deserializeNBT(lookup, tag.get("energy"));
        }

        @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
            super.saveAdditional(tag, lookup);
            tag.put("energy", output.serializeNBT(lookup));
        }
    }
}
