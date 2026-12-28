package com.nucleolab.particle;

import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.PoweredMachine;
import com.nucleolab.physics.particle.CyclotronModel;
import com.nucleolab.physics.particle.CyclotronModel.Ion;
import com.nucleolab.physics.particle.CyclotronModel.Target;
import com.nucleolab.sample.SampleContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class CyclotronBlockEntity extends PoweredMachine {
    public static final int CYCLE = 80;
    public static final int COST = 40;
    private Ion ion = Ion.PROTON;
    private int deciTesla = 10;
    private int radioKHz = 14000;
    private int progress;

    public CyclotronBlockEntity(BlockPos pos, BlockState state) {
        super(ParticleContent.CYCLOTRON_ENTITY.get(), pos, state, ParticleContent.CYCLOTRON_MENU);
    }

    public CyclotronModel.Beam beam() { return CyclotronModel.beam(ion, deciTesla / 10.0, radioKHz / 1000.0); }

    private Target target() { return stack(0).getItem() instanceof TargetItem item ? item.target : null; }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> ion = Ion.values()[(ion.ordinal() + 1) % Ion.values().length];
            case 1, 2 -> deciTesla = Math.clamp(deciTesla + (button == 1 ? -1 : 1), 4, 16);
            case 3, 4, 5, 6 -> radioKHz = Math.clamp(radioKHz + switch (button) {
                case 3 -> -1000;
                case 4 -> -50;
                case 5 -> 50;
                default -> 1000;
            }, 1000, 26000);
            default -> { return false; }
        }
        progress = 0;
        return true;
    }

    @Override protected void slotChanged(int slot) { progress = 0; }

    @Override protected void work(ServerLevel world) {
        if (target() == null || !stack(1).isEmpty()) return;
        var product = beam().product(target());
        if (product.isEmpty() || !spend(COST)) return;
        if (++progress < CYCLE) return;
        var sample = SampleContent.sample(product.get());
        sample.set(SampleContent.COMPONENT.get(), sample.get(SampleContent.COMPONENT.get()).identify());
        items.setStackInSlot(0, ItemStack.EMPTY);
        items.setStackInSlot(1, sample);
    }

    @Override protected void observe(ServerPlayer player) {
        if (sample(1) != null) GuideProgress.award(player, Experiment.CYCLOTRON, 0);
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> ion.ordinal();
            case 1 -> deciTesla;
            case 2 -> radioKHz;
            case 3 -> progress;
            default -> input().getEnergyStored();
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putString("ion", ion.name());
        tag.putInt("field", deciTesla);
        tag.putInt("rf", radioKHz);
        tag.putInt("progress", progress);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        for (Ion value : Ion.values()) if (value.name().equals(tag.getString("ion"))) ion = value;
        if (tag.contains("field")) deciTesla = Math.clamp(tag.getInt("field"), 4, 16);
        if (tag.contains("rf")) radioKHz = Math.clamp(tag.getInt("rf"), 1000, 26000);
        progress = Math.clamp(tag.getInt("progress"), 0, CYCLE - 1);
    }
}
