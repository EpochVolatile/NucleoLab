package com.nucleolab.apps;

import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.apps.GeneratorElutionModel;
import com.nucleolab.physics.radiation.DoseBreakdown;
import com.nucleolab.physics.radiation.PointRadiationSource;
import com.nucleolab.radiation.RadiationEmitter;
import com.nucleolab.radiation.RadiationField;
import com.nucleolab.sample.NuclideSampleComponent;
import com.nucleolab.sample.NuclideSampleItem;
import com.nucleolab.sample.SampleContent;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

public final class MedicalGeneratorBlockEntity extends LabMachine implements RadiationEmitter {
    public MedicalGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(AppsContent.MEDICAL_ENTITY.get(), pos, state, AppsContent.MEDICAL_MENU);
    }

    @Override protected void tick(ServerLevel level) {
        if (sample(0) != null && level.getGameTime() % 10 == 0) {
            NuclideSampleItem.update(stack(0), level.getGameTime());
            setChanged();
        }
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        if (button != 0 || !acceptsSample(stack(0), "mo99") || !stack(1).isEmpty()) return false;
        long now = player.level().getGameTime();
        var column = sample(0).atTime(now);
        var batch = GeneratorElutionModel.elute(column.composition(), 1);
        if (batch.collected() < GeneratorElutionModel.MINIMUM_BATCH || batch.column().isEmpty()) return false;
        stack(0).set(SampleContent.COMPONENT.get(),
                new NuclideSampleComponent("mo99", batch.column(), now, column.identified()));
        var tracer = AppsContent.TRACER.toStack();
        tracer.set(SampleContent.COMPONENT.get(),
                new NuclideSampleComponent("tc99m", Map.of("tc99m", batch.collected()), now, true));
        items.setStackInSlot(1, tracer);
        GuideProgress.award(player, Experiment.MEDICAL, 0);
        return true;
    }

    @Override protected int reading(int i) {
        if (sample(0) == null) return 0;
        return (int) Math.floor(sample(0).composition().getOrDefault(i == 0 ? "mo99" : "tc99m", 0.0));
    }

    @Override public Optional<PointRadiationSource> emission() {
        double gamma = sample(0) == null ? 0 : GeneratorElutionModel.externalGamma(sample(0).composition());
        return gamma <= 0 ? Optional.empty() : Optional.of(new PointRadiationSource(
                RadiationField.center(worldPosition), new DoseBreakdown(0, 0, gamma, 0)));
    }
}
