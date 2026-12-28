package com.nucleolab.gametest;

import com.nucleolab.guide.Experiment;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.particle.CyclotronBlockEntity;
import com.nucleolab.particle.RutherfordBenchBlockEntity;
import com.nucleolab.physics.particle.CyclotronModel;
import com.nucleolab.physics.particle.CyclotronModel.Ion;
import com.nucleolab.physics.particle.RutherfordScatteringModel;
import com.nucleolab.power.PowerContent;
import com.nucleolab.sample.SampleContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.GuideGameTests.earned;
import static com.nucleolab.particle.ParticleContent.*;
import static com.nucleolab.physics.particle.RutherfordScatteringModel.PULSE_SIZE;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class ParticleLabGameTests {
    private static final BlockPos BASE = new BlockPos(3, 2, 4);

    static void tune(LabTestPlayer player, MachineMenu menu, Ion ion) {
        for (int n = 0; menu.value(0) != ion.ordinal() && n < 3; n++) menu.clickMenuButton(player, 0);
        int target = (int) Math.round(CyclotronModel.frequencyMHz(ion, menu.value(1) / 10.0) * 20) * 50;
        for (int n = 0; n < 48 && menu.value(2) != target; n++) {
            int delta = target - menu.value(2);
            int button = delta >= 1000 ? 6 : delta <= -1000 ? 3 : delta > 0 ? 5 : 4;
            if (!menu.clickMenuButton(player, button)) throw new IllegalStateException("RF adjustment rejected");
        }
    }

    private static CyclotronBlockEntity instrument(GameTestHelper h, int index, ItemStack target, boolean powered) {
        var pos = BASE.east(index * 3);
        h.setBlock(pos, CYCLOTRON.get());
        CyclotronBlockEntity machine = h.getBlockEntity(pos);
        var cap = Capabilities.EnergyStorage.BLOCK;
        var sink = h.getLevel().getCapability(cap, machine.getBlockPos(), Direction.UP);
        h.assertTrue(sink != null && sink.canReceive() && !sink.canExtract(), "Cyclotron must accept FE");
        if (powered) {
            h.setBlock(pos.below(), PowerContent.BUFFER.get());
            var buffer = h.getLevel().getCapability(cap, machine.getBlockPos().below(), Direction.UP);
            for (int i = 0; i < 10; i++) buffer.receiveEnergy(512, false);
        }
        h.assertTrue(machine.inventory().insertItem(0, target, false).isEmpty(), "Rejected target");
        return machine;
    }

    @GameTest(template = "lab", timeoutTicks = 145)
    public static void tunePoweredCyclotronsForAllFourSamples(GameTestHelper h) {
        var player = new LabTestPlayer(h.getLevel());
        var targets = List.of(O18, NE22, MO98, CO59);
        var machines = new CyclotronBlockEntity[4];
        for (int i = 0; i < 4; i++) {
            var target = targets.get(i);
            machines[i] = instrument(h, i, target.toStack(), true);
            var menu = player.inspect(machines[i]);
            tune(player, menu, target.get().target.ion);
            h.assertTrue(machines[i].beam().efficiency() > .99, "Not at resonance");
        }
        h.runAfterDelay(110, () -> {
            for (int i = 0; i < 4; i++) {
                var machine = machines[i];
                var result = machine.inventory().getStackInSlot(1);
                var product = result.get(SampleContent.COMPONENT.get());
                h.assertTrue(machine.inventory().getStackInSlot(0).isEmpty() && result.is(SampleContent.SAMPLE.get())
                        && product != null && product.primaryNuclideId().equals(targets.get(i).get().target.output)
                        && product.lastUpdatedGameTime() >= 0, "Missing real sample " + i);
                h.assertTrue(machine.input().getEnergyStored() == 5120 - CyclotronBlockEntity.COST * CyclotronBlockEntity.CYCLE,
                        "Energy balance incorrect");
                player.inspect(machine);
            }
            h.assertTrue(earned(player, Experiment.CYCLOTRON), "No resonance award");
            player.close();
            h.succeed();
        });
    }

    @GameTest(template = "lab", timeoutTicks = 145)
    public static void detunedUnpoweredAndWrongIonRetainTheirTargets(GameTestHelper h) {
        var off = instrument(h, 0, O18.toStack(), true);
        var empty = instrument(h, 1, O18.toStack(), false);
        var wrong = instrument(h, 2, MO98.toStack(), true);
        var low = instrument(h, 3, NE22.toStack(), true);
        var player = new LabTestPlayer(h.getLevel());
        var dial = player.inspect(off);
        for (int i = 0; i < 6; i++) dial.clickMenuButton(player, 3);
        tune(player, player.inspect(empty), Ion.PROTON);
        tune(player, player.inspect(wrong), Ion.PROTON);
        var weak = player.inspect(low);
        for (int i = 0; i < 6; i++) weak.clickMenuButton(player, 1);
        tune(player, weak, Ion.PROTON);
        h.runAfterDelay(114, () -> {
            h.assertTrue(off.beam().efficiency() < .01 && low.beam().efficiency() > .99,
                    "Expected a detuned beam and a resonant low-energy beam");
            for (var machine : List.of(off, empty, wrong, low)) {
                h.assertTrue(machine.inventory().getStackInSlot(1).isEmpty() && !machine.inventory().getStackInSlot(0).isEmpty()
                        && machine.input().getEnergyStored() == (machine == empty ? 0 : 5120),
                        "Invalid cycle consumed FE or produced a sample");
            }
            h.assertTrue(!earned(player, Experiment.CYCLOTRON), "Spurious synthesis");
            player.close();
            h.succeed();
        });
    }

    @GameTest(template = "lab")
    public static void emptyBeamGoldBackscatterAndFreshFoils(GameTestHelper h) {
        h.setBlock(BASE, BENCH.get());
        RutherfordBenchBlockEntity bench = h.getBlockEntity(BASE);
        var items = bench.inventory();
        try (var player = new LabTestPlayer(h.getLevel())) {
            var menu = player.inspect(bench);
            h.assertTrue(!menu.clickMenuButton(player, 0)
                    && !items.insertItem(0, SampleContent.sample("sr90"), false).isEmpty(), "Missing alpha constraint");
            items.insertItem(0, SampleContent.sample("u238"), false);
            h.assertTrue(menu.clickMenuButton(player, 0) && bench.forward() == PULSE_SIZE && bench.backscatter() == 0
                    && !earned(player, Experiment.RUTHERFORD), "No-foil control failed");
            items.insertItem(1, new ItemStack(Items.GOLD_INGOT), false);
            h.assertTrue(bench.incident() == 0 && menu.clickMenuButton(player, 0), "Mixed two targets");
            var pulse = RutherfordScatteringModel.sample(RutherfordScatteringModel.Foil.GOLD, 5, PULSE_SIZE, 1911);
            h.assertTrue(bench.backscatter() == pulse.backscatter() && menu.value(3) > 90
                    && bench.forward() > PULSE_SIZE * .8 && earned(player, Experiment.RUTHERFORD), "Gold comparison failed");
            for (int i = 0; i < 10; i++) menu.clickMenuButton(player, 0);
            h.assertTrue(menu.value(1) == PULSE_SIZE * 11 && menu.value(4) > 65535, "Large histogram counters truncated");
            var save = bench.saveWithFullMetadata(h.getLevel().registryAccess());
            menu.clickMenuButton(player, 1);
            h.assertTrue(bench.incident() == 0, "Reset failed");
            bench.loadWithComponents(save, h.getLevel().registryAccess());
            h.assertTrue(bench.incident() == PULSE_SIZE * 11, "Histogram not restored");
            items.extractItem(1, 1, false);
            for (var foil : List.of(Items.IRON_INGOT, Items.COPPER_INGOT)) {
                items.insertItem(1, new ItemStack(foil), false);
                h.assertTrue(bench.incident() == 0 && menu.clickMenuButton(player, 0) && bench.incident() == PULSE_SIZE,
                        "Switching foils did not isolate results");
                items.extractItem(1, 1, false);
            }
        }
        h.succeed();
    }
}
