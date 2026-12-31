package com.nucleolab.apps;

import com.nucleolab.team.Access;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.apps.RtgModel;
import com.nucleolab.physics.radiation.PointRadiationSource;
import com.nucleolab.radiation.RadiationEmitter;
import com.nucleolab.radiation.RadiationField;
import com.nucleolab.sample.NuclideSampleItem;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public final class RtgBlockEntity extends LabMachine implements RadiationEmitter {
    private final Generator energy = new Generator();
    private double fractional;

    public RtgBlockEntity(BlockPos pos, BlockState state) {
        super(AppsContent.RTG_ENTITY.get(), pos, state, AppsContent.RTG_MENU);
    }

    public IEnergyStorage output() { return energy; }

    private RtgModel.Output power() {
        return AppsContent.acceptsCore(stack(0))
                ? RtgModel.output(sample(0).primaryNuclideId(), sample(0).remainingFraction())
                : RtgModel.output("pu238", 0);
    }

    private int core() {
        return !AppsContent.acceptsCore(stack(0)) ? 0 : sample(0).primaryNuclideId().equals("pu238") ? 1 : 2;
    }

    @Override protected void tick(ServerLevel level) {
        if (core() != 0) {
            long now = level.getGameTime();
            if (now - sample(0).lastUpdatedGameTime() >= 20) NuclideSampleItem.update(stack(0), now);
            fractional += power().fePerTick();
            energy.generate((int) fractional);
            fractional -= (int) fractional;
            setChanged();
        }
        int budget = energy.extractEnergy(64, true);
        for (Direction dir : Direction.values()) {
            if (budget == 0) return;
            var next = worldPosition.relative(dir);
            if (!Access.maySupply(this,next)) continue;
            var receiver = level.getCapability(Capabilities.EnergyStorage.BLOCK, next, dir.getOpposite());
            if (receiver != null && receiver.canReceive()) {
                budget -= energy.extractEnergy(receiver.receiveEnergy(budget, false), false);
            }
        }
    }

    @Override protected void observe(ServerPlayer player) {
        if (power().fePerTick() > 0) GuideProgress.award(player, Experiment.RTG, core() - 1);
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> core();
            case 1 -> (int) Math.round(power().heat() * 10);
            case 2 -> (int) Math.round(power().fePerTick() * 100);
            case 3 -> (int) Math.round(power().external().gamma() * 1000);
            case 4 -> energy.getEnergyStored();
            default -> energy.getMaxEnergyStored();
        };
    }

    @Override public Optional<PointRadiationSource> emission() {
        var field = power().external();
        return field.total() <= 0 ? Optional.empty()
                : Optional.of(new PointRadiationSource(RadiationField.center(worldPosition), field));
    }

    private final class Generator extends EnergyStorage {
        private Generator() { super(24000, 0, 64); }
        void generate(int amount) { energy = Math.min(capacity, energy + amount); }

        @Override public int extractEnergy(int amount, boolean simulate) {
            int taken = super.extractEnergy(amount, simulate);
            if (taken > 0 && !simulate) setChanged();
            return taken;
        }
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        tag=com.nucleolab.server.SavedValues.finiteReadings(tag);
        super.loadAdditional(tag, lookup);
        if (tag.contains("energy")) energy.deserializeNBT(lookup, tag.get("energy"));
        fractional = tag.getDouble("fractional");
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.put("energy", energy.serializeNBT(lookup));
        tag.putDouble("fractional", fractional);
    }
}
