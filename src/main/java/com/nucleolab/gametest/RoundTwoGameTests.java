package com.nucleolab.gametest;

import com.nucleolab.advancedeng.*;
import com.nucleolab.applied.*;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.physics.applied.RtgThermoelectricSimulator.*;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.radiation.RadiationField;
import com.nucleolab.sample.SampleContent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.crafting.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import com.nucleolab.fuel.FuelContent;
import com.nucleolab.megascience.*;
import com.nucleolab.physics.megascience.CosmicAndRibSimulator.RibTargetMode;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.civ22.*;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.physics.civ22.NuclearCogenerationSimulator.CogenMode;
import net.minecraft.world.InteractionHand;
import com.nucleolab.frontier.MonumentalScanner;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.medicine.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.medicine.EmergencyDrillSimulator;
import com.nucleolab.plant.*;
import com.nucleolab.sample.NuclideAnalyzerBlockEntity;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.*;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

@GameTestHolder("nucleolab") @PrefixGameTestTemplate(false)
public final class RoundTwoGameTests {
    @GameTest(template = "megaplant", batch = "roundTwoStorage")
    public static void dismantleAndDisconnect(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(18, 3, 18));
        int checked = 0;
        for (var block : BuiltInRegistries.BLOCK) {
            var id = BuiltInRegistries.BLOCK.getKey(block);
            if (!id.getNamespace().equals("nucleolab") || !(block instanceof EntityBlock)) continue;
            level.setBlock(pos, block.defaultBlockState(), 2);
            var entity = level.getBlockEntity(pos);
            var storage = switch (entity) {
                case LabMachine machine -> machine.inventory();
                case ProcessHeatReformerBlockEntity reformer -> reformer.inventory();
                case NuclideAnalyzerBlockEntity analyzer -> analyzer.samples();
                case null, default -> null;
            };
            var pipe = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
            h.assertFalse(pipe instanceof IItemHandlerModifiable, id + " exports mutable storage");
            if (storage == null || storage.getSlots() == 0) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                continue;
            }
            checked++;
            boolean reformer = entity instanceof ProcessHeatReformerBlockEntity;
            Item marker = reformer ? PlantContent.HYDROGEN_CELL.get() : Items.DIAMOND;
            int size = reformer ? 7 : 1;
            for (int i = 0; i < storage.getSlots(); i++) {
                // Place a marker directly to exercise removal independently of recipes.
                storage.setStackInSlot(i, new ItemStack(marker, size));
                if (pipe == null) continue;
                pipe.getStackInSlot(i).shrink(1);
                h.assertTrue(storage.getStackInSlot(i).getCount() == size, id + " leaks live stacks");
                if (storage.isItemValid(i, new ItemStack(marker)) && !reformer)
                    h.assertTrue(pipe.extractItem(i, 1, true).isEmpty(), id + " exposes input");
            }
            if (reformer) {
                h.assertTrue(pipe != null && pipe.extractItem(0, 1, true).is(marker), "Missing hydrogen port");
                h.assertFalse(pipe.insertItem(0, new ItemStack(marker), false).isEmpty(), "Reformer accepts input");
            }
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            int dropped = 0;
            for (var item : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1))) {
                if (item.getItem().is(marker)) dropped += item.getItem().getCount();
                item.discard();
            }
            h.assertTrue(dropped == size * storage.getSlots(), id + " dropped " + dropped);
            if (pipe != null) h.assertTrue(pipe.extractItem(0, 1, false).isEmpty(), id + " stale pipe");
        }
        h.assertTrue(checked > 0, "No storage blocks found");
        System.out.println("NucleoLab dismantled inventories: " + checked);
        h.succeed();
    }

    @GameTest(template = "megaplant", batch = "roundTwoDrill")
    public static void drillLicensePerStudent(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(12, 2, 12));
        level.setBlockAndUpdate(pos, MedicineContent.EMERGENCY_DRILL_CONSOLE.get().defaultBlockState());
        var drill = (EmergencyDrillBlockEntity) level.getBlockEntity(pos);
        try (var a = new LabTestPlayer(level); var b = new LabTestPlayer(level)) {
            var first = a.inspect(drill);
            var second = b.inspect(drill);
            for (int i = 0; i < 3; i++)
                first.clickMenuButton(a, EmergencyDrillSimulator.byIndex(i).correctActionIndex());
            second.clickMenuButton(b, EmergencyDrillSimulator.byIndex(0).correctActionIndex());
            h.assertTrue(first.value(1) == 7 && second.value(1) == 1 && drill.inventory().getStackInSlot(0).isEmpty(),
                    "Students shared drill credits");
            first.clickMenuButton(a, EmergencyDrillSimulator.byIndex(3).correctActionIndex());
            h.assertTrue(drill.inventory().extractItem(0, 1, false).is(MedicineContent.OPERATOR_LICENSE_BADGE.get()),
                    "Missing personal license");
            for (int i = 4; i <= EmergencyDrillSimulator.SCENARIOS.size(); i++)
                first.clickMenuButton(a, EmergencyDrillSimulator.byIndex(i).correctActionIndex());
            h.assertTrue(drill.inventory().getStackInSlot(0).isEmpty(), "Duplicate license");
        }
        h.succeed();
    }

    @GameTest(template = "megaplant", batch = "roundTwoInspector")
    public static void buildFromInspection(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(23, 3, 23));
        var kind = MonumentalKind.HEAVY_WATER_TOWER_1TO1;
        level.setBlockAndUpdate(pos, Civ22Content.HEAVY_WATER_TOWER_CONSOLE.get().defaultBlockState());
        int remaining = Integer.MAX_VALUE;
        for (var gap = MonumentalScanner.nextPart(level, pos, kind, Direction.WEST); gap != null;
                gap = MonumentalScanner.nextPart(level, pos, kind, Direction.WEST)) {
            h.assertTrue(gap.loaded() && gap.remaining() < remaining && gap.sameType() > 0, "Invalid next part");
            remaining = gap.remaining();
            level.setBlock(gap.pos(), gap.expected().defaultBlockState(), 2);
        }
        h.assertTrue(remaining == 1 && MonumentalScanner.scan(level, pos, kind).fullOneToOneScale(),
                "Inspector instructions did not complete the tower");
        h.succeed();
    }

    @GameTest(template = "megaplant", batch = "roundTwoProcessing")
    public static void materialAccounting(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(21, 4, 21));
        level.setBlockAndUpdate(pos, FuelContent.CENTRIFUGE.get().defaultBlockState());
        var ore = new ItemStack(RadiationContent.URANINITE.get());
        for (var side : Direction.values()) {
            var pipe = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side);
            h.assertTrue(pipe != null && pipe.insertItem(0, ore, true).isEmpty(), "Input rejected");
            h.assertFalse(pipe.insertItem(1, ore, false).isEmpty(), "Writable output");
        }
        var pipe = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
        pipe.insertItem(0, ore, false);
        ore.shrink(1);
        h.assertTrue(pipe.extractItem(0, 1, false).isEmpty() && pipe.getStackInSlot(0).getCount() == 1,
                "Input extraction or alias");
        level.setBlockAndUpdate(pos, AdvancedEngContent.FUEL_CASCADE_PUREX_BENCH.get().defaultBlockState());
        var bench = (FuelCascadePurexBlockEntity) level.getBlockEntity(pos);
        var inv = bench.inventory();
        inv.setStackInSlot(0, new ItemStack(AdvancedEngContent.UF6_CYLINDER.get()));
        h.assertTrue(bench.runProcess(null) && inv.getStackInSlot(0).isEmpty(), "Free pellet");
        bench.configurePurex(true);
        inv.setStackInSlot(0, new ItemStack(FuelContent.SPENT.get()));
        inv.setStackInSlot(1, new ItemStack(AdvancedEngContent.TBP_SOLVENT_REAGENT.get()));
        h.assertFalse(bench.runProcess(null), "Overwrote pellet");
        inv.extractItem(2, 1, false);
        h.assertTrue(bench.runProcess(null) && inv.getStackInSlot(0).isEmpty() && inv.getStackInSlot(1).isEmpty(),
                "Reprocessing inputs not consumed exactly once");
        inv.extractItem(2, 1, false);
        h.assertFalse(bench.runProcess(null), "Duplicate product");
        level.setBlockAndUpdate(pos, MegascienceContent.COSMIC_RIB_OBSERVATORY.get().defaultBlockState());
        var rib = (CosmicRibBlockEntity) level.getBlockEntity(pos);
        rib.configureRib(RibTargetMode.DOUBLY_MAGIC_SN132, 4.99);
        try (var player = new LabTestPlayer(level)) {
            rib.observeFrontier(player);
            h.assertTrue(rib.inventory().getStackInSlot(2).isEmpty(), "Free sample");
            rib.inventory().setStackInSlot(0, new ItemStack(MegascienceContent.CALCIUM48_ION_CAPSULE.get()));
            rib.observeFrontier(player);
            h.assertTrue(rib.inventory().getStackInSlot(0).isEmpty() && !rib.inventory().getStackInSlot(2).isEmpty(),
                    "Sample did not consume capsule");
        }
        h.succeed();
    }

    @GameTest(template = "megaplant", batch = "roundTwoWater")
    public static void waterInterlocks(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(23, 5, 23));
        try (var p = new LabTestPlayer(level)) {
            p.setPos(pos.getCenter());
            var tester = Civ22Content.TRITIUM_WATER_TESTER.get();
            var hand = InteractionHand.MAIN_HAND;
            p.setItemInHand(hand, new ItemStack(tester));
            var award = p.server.getAdvancements().get(NuclearAchievement.WHO_TRITIUM_WATER_GUARDIAN.advancementId());
            var progress = p.getAdvancements().getOrStartProgress(award);
            tester.use(level, p, hand);
            h.assertFalse(progress.isDone(), "Air sample certified");
            level.setBlockAndUpdate(pos.east(), Civ22Content.MED_DESALINATION_EVAPORATOR.get().defaultBlockState());
            tester.use(level, p, hand);
            h.assertFalse(progress.isDone(), "Evaporator alone certified");
            level.setBlockAndUpdate(pos.west(), Civ22Content.NUCLEAR_COGENERATION_CONSOLE.get().defaultBlockState());
            var plant = (NuclearCogenerationBlockEntity) level.getBlockEntity(pos.west());
            plant.configure(CogenMode.MED_DESALINATION, true, true, false);
            tester.use(level, p, hand);
            h.assertFalse(progress.isDone(), "Offline monitor certified");
            plant.configure(CogenMode.MED_DESALINATION, true, true, true);
            tester.use(level, p, hand);
            h.assertTrue(progress.isDone(), "Valid controller ignored");
        }
        h.succeed();
    }

    @GameTest(template = "megaplant", batch = "roundTwoChart")
    public static void craftAndIdentifyChart(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(18, 3, 18));
        var recipes = level.getRecipeManager();
        level.setBlockAndUpdate(pos, SampleContent.ANALYZER.get().defaultBlockState());
        var analyzer = (NuclideAnalyzerBlockEntity) level.getBlockEntity(pos);
        var pipe = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
        try (var player = new LabTestPlayer(level)) {
            player.setPos(pos.getCenter().add(1, 0, 0));
            h.assertFalse(player.getAbilities().instabuild, "Expected survival inventory");
            var milestone = player.server.getAdvancements().get(NuclearAchievement.NUCLIDE_CARTOGRAPHER_52.advancementId());
            int count = 0;
            for (var spec : NuclideRegistry.core()) {
                var id = com.nucleolab.NucleoLab.id("sample_" + spec.id());
                var recipe = recipes.byKey(id).orElseThrow().value();
                var ingredients = recipe.getIngredients().stream().map(i -> i.getItems()[0].copy()).toList();
                var input = CraftingInput.of(3, 1, ingredients);
                var matched = recipes.getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow();
                var vial = matched.value().assemble(input, level.registryAccess());
                h.assertTrue(matched.id().equals(id) && pipe.insertItem(0, vial, false).isEmpty(), "Failed " + id);
                h.assertTrue(pipe.extractItem(0, 1, false).isEmpty(), "Unidentified input stolen");
                h.assertTrue(analyzer.identify(player) && !pipe.extractItem(0, 1, false).isEmpty(), "Locked " + id);
                h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains(spec.id()),
                        "Missing chart entry " + id);
                count++;
                h.assertTrue(player.getAdvancements().getOrStartProgress(milestone).isDone() == (count >= 52),
                        "Incorrect 52-nuclide milestone at " + count);
            }
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().size() == 80, "Incomplete chart");
        }
        h.succeed();
    }

    @GameTest(template = "megaplant", batch = "roundTwoEquipment")
    public static void suitAndSpaceBattery(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(18, 3, 18));
        level.setBlockAndUpdate(pos, AppliedContent.SPACE_RTG_BAY_CONSOLE.get().defaultBlockState());
        var bay = (SpaceRtgBayBlockEntity) level.getBlockEntity(pos);
        try (var p = new LabTestPlayer(level)) {
            p.setPos(pos.getCenter().add(1, 0, 0));
            bay.inventory().insertItem(0, SampleContent.sample("am241"), false);
            bay.configure(RtgIsotope.AM241_ESA, ConverterType.FREE_PISTON_STIRLING, true, 40);
            h.assertTrue(bay.qualifySpaceRtg(p), "Space battery failed");
            p.setItemSlot(EquipmentSlot.HEAD, FrontierContent.EXOSUIT_HELMET.toStack());
            p.setItemSlot(EquipmentSlot.CHEST, FrontierContent.EXOSUIT_CHESTPLATE.toStack());
            p.setItemSlot(EquipmentSlot.LEGS, FrontierContent.EXOSUIT_LEGGINGS.toStack());
            p.setItemSlot(EquipmentSlot.FEET, FrontierContent.EXOSUIT_BOOTS.toStack());
            p.tickCount = 10;
            RadiationField.tick(new PlayerTickEvent.Post(p));
            for (var ach : new NuclearAchievement[]{NuclearAchievement.AM241_CENTURY_BATTERY,
                    NuclearAchievement.EXOSUIT_GUARDIAN}) {
                var advancement = p.server.getAdvancements().get(ach.advancementId());
                h.assertTrue(p.getAdvancements().getOrStartProgress(advancement).isDone(), "Missing " + ach);
            }
        }
        h.succeed();
    }
}
