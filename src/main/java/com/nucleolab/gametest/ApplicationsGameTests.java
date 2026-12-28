package com.nucleolab.gametest;

import com.nucleolab.guide.Experiment;
import com.nucleolab.apps.GammaIrradiatorBlockEntity;
import com.nucleolab.apps.MedicalGeneratorBlockEntity;
import com.nucleolab.apps.RtgBlockEntity;
import com.nucleolab.apps.SelectedSeedsItem;
import com.nucleolab.physics.radiation.DoseBreakdown;
import com.nucleolab.power.PowerContent;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.radiation.RadiationField;
import com.nucleolab.sample.SampleContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.apps.AppsContent.*;
import static com.nucleolab.gametest.GuideGameTests.earned;
import static com.nucleolab.sample.SampleContent.COMPONENT;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class ApplicationsGameTests {
    private static final BlockPos ORIGIN = new BlockPos(6, 2, 6);

    @GameTest(template = "lab")
    public static void demoAndServerControlledMenus(GameTestHelper h) {
        var level = h.getLevel();
        try (var player = new LabTestPlayer(level)) {
            var origin = h.absolutePos(ORIGIN);
            player.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(origin));
            player.setYRot(0);
            h.assertTrue(EndToEndMvpGameTests.run(player, "demo nuclear_apps") == 1, "Application demo missing");
            var pos = origin.south(3).above();
            var machine = (GammaIrradiatorBlockEntity) level.getBlockEntity(pos);
            h.assertTrue(machine != null && level.getBlockEntity(pos.above()) instanceof
                    net.minecraft.world.level.block.entity.SignBlockEntity sign && sign.getFrontText().hasGlowingText()
                    && sign.getBackText().hasGlowingText(), "Demo sign is dark");
            h.assertTrue(EndToEndMvpGameTests.run(player, "demo nuclear_apps") == 0
                    && level.getBlockEntity(pos) == machine, "Repeated demo overwrote an instrument");
            var menu = player.inspect(machine);
            h.assertTrue(!menu.clickMenuButton(player, 37), "Unknown action accepted");
            player.setPos(pos.north(18).getCenter());
            h.assertTrue(!menu.clickMenuButton(player, 0), "Remote operation accepted");
            player.setPos(pos.north().getCenter());
            h.assertTrue(menu.clickMenuButton(player, 0), "Local operation failed");
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            h.assertTrue(!menu.clickMenuButton(player, 0), "Operated a removed machine");
        }
        h.succeed();
    }

    @GameTest(template = "lab", timeoutTicks = 160)
    public static void eluteRegrowAndScanVillager(GameTestHelper h) {
        h.setBlock(ORIGIN, MEDICAL.get());
        MedicalGeneratorBlockEntity generator = h.getBlockEntity(ORIGIN);
        var items = generator.inventory();
        h.assertTrue(!items.insertItem(0, SampleContent.sample("co60"), false).isEmpty(), "Wrong column accepted");
        items.insertItem(0, SampleContent.sample("mo99"), false);
        var player = new LabTestPlayer(h.getLevel());
        var menu = player.inspect(generator);
        h.assertTrue(!menu.clickMenuButton(player, 0), "Empty column eluted");
        h.runAfterDelay(70, () -> {
            var expected = items.getStackInSlot(0).get(COMPONENT.get()).atTime(h.getLevel().getGameTime());
            h.assertTrue(menu.clickMenuButton(player, 0) && earned(player, Experiment.MEDICAL), "No Tc-99m after growth");
            var rest = items.getStackInSlot(0).get(COMPONENT.get()).composition();
            var vial = items.extractItem(1, 1, false);
            h.assertTrue(vial.is(TRACER.get()) && !rest.containsKey("tc99m")
                    && rest.get("mo99").equals(expected.composition().get("mo99"))
                    && vial.get(COMPONENT.get()).composition().get("tc99m").equals(expected.composition().get("tc99m")),
                    "Elution lost parent nuclei or duplicated daughter");
            var target = h.spawn(EntityType.VILLAGER, ORIGIN.east());
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 120));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120));
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 120));
            float health = target.getHealth();
            player.setItemInHand(InteractionHand.MAIN_HAND, vial);
            player.interactOn(target, InteractionHand.MAIN_HAND);
            h.assertTrue(target.hasEffect(MobEffects.GLOWING) && target.getHealth() == health
                    && !target.hasEffect(MobEffects.POISON) && !target.hasEffect(MobEffects.WEAKNESS)
                    && !target.hasEffect(MobEffects.WITHER) && player.getMainHandItem().isEmpty(), "Diagnostic scan failed");
        });
        h.runAfterDelay(130, () -> {
            h.assertTrue(menu.value(1) > 0 && generator.emission().isPresent(), "Column failed to regrow");
            player.close();
            h.succeed();
        });
    }

    @GameTest(template = "lab", timeoutTicks = 200)
    public static void interlockAndFoodAtBackground(GameTestHelper h) {
        h.setBlock(ORIGIN, IRRADIATOR.get());
        GammaIrradiatorBlockEntity chamber = h.getBlockEntity(ORIGIN);
        var items = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, chamber.getBlockPos(), Direction.UP);
        var player = new LabTestPlayer(h.getLevel());
        var menu = player.inspect(chamber);
        var apple = new ItemStack(Items.APPLE);
        float initial = apple.get(DataComponents.FOOD).saturation();
        items.insertItem(0, SampleContent.sample("co60"), false);
        items.insertItem(1, apple, false);
        h.assertTrue(chamber.emission().isEmpty() && menu.clickMenuButton(player, 0) && chamber.emission().isPresent()
                && items.extractItem(0, 1, false).isEmpty() && items.extractItem(1, 1, false).isEmpty(),
                "Door lock failed");
        h.runAfterDelay(24, () -> {
            int partial = menu.value(1);
            h.assertTrue(partial > 0 && menu.clickMenuButton(player, 0) && chamber.emission().isEmpty()
                    && menu.value(3) == 0, "Door did not retract source");
            h.runAfterDelay(24, () -> h.assertTrue(menu.value(1) == partial && menu.clickMenuButton(player, 0),
                    "Dose changed while retracted"));
        });
        h.runAfterDelay(164, () -> {
            menu.broadcastChanges();
            var food = items.extractItem(2, 1, false);
            h.assertTrue(earned(player, Experiment.IRRADIATION) && food.is(Items.APPLE) && food.getOrDefault(IRRADIATED_FOOD.get(), false)
                    && food.get(DataComponents.FOOD).saturation() > initial && !food.has(COMPONENT.get())
                    && !GammaIrradiatorBlockEntity.accepts(food) && chamber.emission().isEmpty(), "Invalid food output");
            player.setItemInHand(InteractionHand.OFF_HAND, food);
            player.setItemInHand(InteractionHand.MAIN_HAND, RadiationContent.GEIGER.toStack());
            player.setPos(chamber.getBlockPos().above(60).getCenter());
            RadiationField.tick(new PlayerTickEvent.Post(player));
            h.assertTrue(player.getData(RadiationContent.RADIATION).rate().equals(DoseBreakdown.BACKGROUND)
                    && earned(player, Experiment.BACKGROUND), "Irradiated apple changed Geiger reading");
            player.close();
            h.succeed();
        });
    }

    @GameTest(template = "lab", timeoutTicks = 135)
    public static void selectionPreservesCropAndAdvancesGrowth(GameTestHelper h) {
        for (var item : new net.minecraft.world.item.Item[]{Items.WHEAT_SEEDS, Items.CARROT, Items.POTATO, Items.BEETROOT_SEEDS}) {
            int offset = SelectedSeedsItem.Crop.of(new ItemStack(item)).orElseThrow().ordinal();
            var pos = ORIGIN.east(offset);
            h.setBlock(pos, IRRADIATOR.get());
            GammaIrradiatorBlockEntity chamber = h.getBlockEntity(pos);
            chamber.inventory().insertItem(0, SampleContent.sample("co60"), false);
            chamber.inventory().insertItem(1, new ItemStack(item), false);
            try (var player = new LabTestPlayer(h.getLevel())) {
                h.assertTrue(player.inspect(chamber).clickMenuButton(player, 0), "Seed cycle not started");
            }
        }
        h.runAfterDelay(110, () -> {
            try (var player = new LabTestPlayer(h.getLevel())) {
                var crops = new net.minecraft.world.level.block.Block[]{Blocks.WHEAT, Blocks.CARROTS, Blocks.POTATOES, Blocks.BEETROOTS};
                for (var crop : SelectedSeedsItem.Crop.values()) {
                    GammaIrradiatorBlockEntity chamber = h.getBlockEntity(ORIGIN.east(crop.ordinal()));
                    var seed = chamber.inventory().extractItem(2, 1, false);
                    h.assertTrue(seed.is(SEEDS.get()) && seed.get(SEED_CROP.get()) == crop, "Wrong selected seed");
                    var farm = chamber.getBlockPos().south(2);
                    h.getLevel().setBlockAndUpdate(farm, Blocks.FARMLAND.defaultBlockState());
                    player.setPos(farm.getCenter().add(0, 1, 1));
                    player.setItemInHand(InteractionHand.MAIN_HAND, seed);
                    var hit = new BlockHitResult(farm.getCenter().add(0, 0.5, 0), Direction.UP, farm, false);
                    player.gameMode.useItemOn(player, h.getLevel(), seed, InteractionHand.MAIN_HAND, hit);
                    var state = h.getLevel().getBlockState(farm.above());
                    h.assertTrue(state.is(crops[crop.ordinal()]) && !state.equals(state.getBlock().defaultBlockState())
                            && player.getMainHandItem().isEmpty(), "Selected seed did not plant " + crop);
                }
            }
            h.succeed();
        });
    }

    @GameTest(template = "lab")
    public static void bothCoresDriveBuffersWithDistinctPhotonRates(GameTestHelper h) {
        h.setBlock(ORIGIN, RTG.get());
        h.setBlock(ORIGIN.east(4), RTG.get());
        RtgBlockEntity pu = h.getBlockEntity(ORIGIN), sr = h.getBlockEntity(ORIGIN.east(4));
        h.setBlock(ORIGIN.below(), PowerContent.BUFFER.get());
        h.setBlock(ORIGIN.east(4).below(), PowerContent.BUFFER.get());
        pu.inventory().insertItem(0, PU_CORE.toStack(), false);
        sr.inventory().insertItem(0, SR_CORE.toStack(), false);
        h.runAfterDelay(30, () -> {
            var cap = Capabilities.EnergyStorage.BLOCK;
            var output = h.getLevel().getCapability(cap, pu.getBlockPos(), Direction.UP);
            var first = h.getLevel().getCapability(cap, pu.getBlockPos().below(), Direction.UP);
            var second = h.getLevel().getCapability(cap, sr.getBlockPos().below(), Direction.UP);
            h.assertTrue(output.canExtract() && !output.canReceive() && first.getEnergyStored() > second.getEnergyStored()
                    && second.getEnergyStored() > 0, "No FE transfer to adjacent buffers");
            h.assertTrue(pu.emission().orElseThrow().strength().gamma() < sr.emission().orElseThrow().strength().gamma(),
                    "Missing bremsstrahlung contrast");
            try (var player = new LabTestPlayer(h.getLevel())) {
                player.inspect(pu);
                h.assertTrue(!earned(player, Experiment.RTG), "One core counted as both");
                player.inspect(sr);
                h.assertTrue(earned(player, Experiment.RTG), "Comparison not saved");
            }
            h.succeed();
        });
    }
}
