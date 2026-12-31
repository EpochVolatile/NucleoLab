package com.nucleolab.apps;

import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.apps.IrradiatorModel;
import com.nucleolab.physics.apps.IrradiatorModel.Product;
import com.nucleolab.physics.radiation.DoseBreakdown;
import com.nucleolab.physics.radiation.PointRadiationSource;
import com.nucleolab.radiation.RadiationEmitter;
import com.nucleolab.radiation.RadiationField;
import com.nucleolab.sample.NuclideSampleItem;
import com.nucleolab.sample.SampleContent;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class GammaIrradiatorBlockEntity extends LabMachine implements RadiationEmitter {
    private double dose;
    private boolean closed;

    public GammaIrradiatorBlockEntity(BlockPos pos, BlockState state) {
        super(AppsContent.IRRADIATOR_ENTITY.get(), pos, state, AppsContent.IRRADIATOR_MENU);
    }

    public static boolean accepts(ItemStack load) {
        return !load.has(AppsContent.IRRADIATED_FOOD.get()) && !load.has(SampleContent.COMPONENT.get())
                && (load.has(DataComponents.FOOD) || SelectedSeedsItem.Crop.of(load).isPresent());
    }

    private Product product() {
        return SelectedSeedsItem.Crop.of(stack(1)).isPresent() ? Product.SEED : Product.FOOD;
    }

    private double cobalt() {
        return sample(0) == null ? 0 : sample(0).composition().getOrDefault("co60", 0.0);
    }

    private boolean ready() {
        return acceptsSample(stack(0), "co60") && cobalt() > 0 && accepts(stack(1)) && stack(2).isEmpty();
    }

    @Override protected boolean accessible(int slot) { return !closed; }

    @Override protected void slotChanged(int slot) {
        closed = false;
        if (slot != 0) dose = 0;
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        if (button != 0 || !closed && !ready()) return false;
        NuclideSampleItem.update(stack(0), player.level().getGameTime());
        closed = !closed;
        return true;
    }

    @Override protected void tick(ServerLevel level) {
        if (!closed) return;
        if (!ready()) {
            closed = false;
            setChanged();
            return;
        }
        // Charge only for loaded ticks. The source itself ages even while unloaded.
        long now = level.getGameTime();
        NuclideSampleItem.update(stack(0), now - 1);
        var exposure = IrradiatorModel.step(dose, cobalt(), true, product(), 0.05);
        dose = exposure.dose();
        if (exposure.complete()) {
            closed = false;
            var result = process(stack(1));
            items.setStackInSlot(1, ItemStack.EMPTY);
            items.setStackInSlot(2, result);
        }
        setChanged();
    }

    private static ItemStack process(ItemStack load) {
        var crop = SelectedSeedsItem.Crop.of(load);
        if (crop.isPresent()) {
            var seeds = AppsContent.SEEDS.toStack();
            seeds.set(AppsContent.SEED_CROP.get(), crop.get());
            return seeds;
        }
        var result = load.copyWithCount(1);
        FoodProperties food = load.get(DataComponents.FOOD);
        result.set(DataComponents.FOOD, new FoodProperties(food.nutrition(), food.saturation() + 2.0f,
                food.canAlwaysEat(), food.eatSeconds(), food.usingConvertsTo(), food.effects()));
        result.set(AppsContent.IRRADIATED_FOOD.get(), true);
        return result;
    }

    @Override protected void observe(ServerPlayer player) {
        if (!stack(2).isEmpty()) GuideProgress.award(player, Experiment.IRRADIATION, 0);
    }

    private IrradiatorModel.Exposure beam() {
        return IrradiatorModel.step(dose, cobalt(), closed && ready(), product(), 0);
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> closed ? 1 : 0;
            case 1 -> (int) Math.round(dose * 1000);
            case 2 -> (int) Math.round(product().goal * 1000);
            case 3 -> (int) Math.round(beam().beamRate() * 1000);
            default -> ready() ? 1 : 0;
        };
    }

    @Override public Optional<PointRadiationSource> emission() {
        double gamma = beam().externalGamma();
        return gamma <= 0 ? Optional.empty() : Optional.of(new PointRadiationSource(
                RadiationField.center(worldPosition), new DoseBreakdown(0, 0, gamma, 0)));
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        tag=com.nucleolab.server.SavedValues.finiteReadings(tag);
        super.loadAdditional(tag, registries);
        dose = tag.getDouble("dose");
        closed = tag.getBoolean("closed") && ready();
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("dose", dose);
        tag.putBoolean("closed", closed);
    }
}
