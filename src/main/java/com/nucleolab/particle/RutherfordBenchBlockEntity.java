package com.nucleolab.particle;

import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.nuclide.DecayMode;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.particle.RutherfordScatteringModel;
import com.nucleolab.physics.particle.RutherfordScatteringModel.Foil;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.sample.NuclideSampleItem;
import com.nucleolab.sample.SampleContent;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.physics.particle.RutherfordScatteringModel.*;

public final class RutherfordBenchBlockEntity extends LabMachine {
    private final int[] counts = new int[BINS];
    private int lastAngle;

    public RutherfordBenchBlockEntity(BlockPos pos, BlockState state) {
        super(ParticleContent.BENCH_ENTITY.get(), pos, state, ParticleContent.BENCH_MENU);
    }

    public static boolean alphaSource(ItemStack stack) {
        if (stack.is(RadiationContent.ALPHA.get().asItem())) return true;
        var sample = stack.get(SampleContent.COMPONENT.get());
        return stack.is(SampleContent.SAMPLE.get()) && sample != null
                && NuclideRegistry.require(sample.primaryNuclideId()).branches().stream()
                        .anyMatch(b -> b.mode() == DecayMode.ALPHA);
    }

    public static Foil foil(ItemStack stack) {
        if (stack.is(Items.GOLD_INGOT)) return Foil.GOLD;
        if (stack.is(Items.COPPER_INGOT)) return Foil.COPPER;
        if (stack.is(Items.IRON_INGOT)) return Foil.IRON;
        return Foil.NONE;
    }

    public int backscatter() { return Arrays.stream(counts, 10, BINS).sum(); }
    public int forward() { return counts[0]; }
    public int incident() { return Arrays.stream(counts).sum(); }

    @Override protected void slotChanged(int slot) { reset(); }

    private void reset() {
        Arrays.fill(counts, 0);
        lastAngle = 0;
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        if (button == 1) {
            reset();
            return true;
        }
        if (button != 0 || !alphaSource(stack(0))) return false;
        NuclideSampleItem.update(stack(0), player.level().getGameTime());
        if (sample(0) != null && sample(0).composition().getOrDefault(sample(0).primaryNuclideId(), 0.0) < 1) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable("rutherford.nucleolab.spent"), true);
            return false;
        }
        if (incident() > Integer.MAX_VALUE - PULSE_SIZE) reset();
        var target = foil(stack(1));
        long seed = 1911L + incident() / PULSE_SIZE;
        var pulse = RutherfordScatteringModel.sample(target, ALPHA_MEV, PULSE_SIZE, seed);
        lastAngle = 0;
        for (int i = 0; i < BINS; i++) {
            int hits = pulse.counts().get(i);
            counts[i] += hits;
            if (hits > 0) lastAngle = 10 * i;
        }
        if (target == Foil.GOLD && backscatter() > 0 && forward() > 0) {
            GuideProgress.award(player, Experiment.RUTHERFORD, 0);
        }
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> foil(stack(1)).ordinal();
            case 1 -> incident();
            case 2 -> backscatter();
            case 3 -> lastAngle;
            default -> counts[i - 4];
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putIntArray("counts", counts.clone());
        tag.putInt("lastAngle", lastAngle);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        var saved = tag.getIntArray("counts");
        if (saved.length == BINS) System.arraycopy(saved, 0, counts, 0, BINS);
        lastAngle = tag.getInt("lastAngle");
    }
}
