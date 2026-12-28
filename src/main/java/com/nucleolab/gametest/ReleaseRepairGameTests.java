package com.nucleolab.gametest;
import com.nucleolab.frontier.*;
import com.nucleolab.guide.*;
import com.nucleolab.physics.frontier.NuclearQuizBank;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.civ22.Civ22Content;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
@GameTestHolder("nucleolab") @PrefixGameTestTemplate(false)
public final class ReleaseRepairGameTests {
    @GameTest(template = "megaplant", batch = "repairFloor")
    public static void protectOccupiedFloor(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 2, 4));
        var pos = origin.south(7);
        try (var player = new LabTestPlayer(level)) {
            player.setPos(Vec3.atBottomCenterOf(origin));
            player.setYRot(0);
            level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
            var chest = (ChestBlockEntity) level.getBlockEntity(pos);
            chest.setItem(0, new ItemStack(Items.DIAMOND, 3));
            for (String command : new String[]{
                    "classroom", "gif_park", "fusion_park",
                    "detector_park", "ic_campus", "advanced_lab",
                    "metrology_institute", "accelerator_isotope_center", "megascience_park",
                    "nuclear_city", "frontier_spaceport", "nuclear_medicine_center",
                    "nobel_hall", "quantum_nuclear_lab", "applied_nuclear_park",
                    "centennial_pavilion", "nuclear_history_museum", "precision_frontier_wing",
                    "cosmos_antimatter_dome", "engineering_frontier_hall", "grand_20_sanctuary",
                    "quantum_bio_wing", "civilization_pavilion", "demo heavy_water_tower"}) {
                h.assertTrue(run(player, command) == 0, command + " accepted an occupied floor");
                h.assertTrue(level.getBlockEntity(pos) == chest && chest.getItem(0).is(Items.DIAMOND)
                        && chest.getItem(0).getCount() == 3, command + " damaged a chest");
                h.assertTrue(level.isEmptyBlock(origin.south(6)) && level.isEmptyBlock(origin.south(8)),
                        command + " partially built");
            }
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            var foundation = pos.below();
            level.setBlockAndUpdate(foundation, Blocks.CHEST.defaultBlockState());
            var buried = (ChestBlockEntity) level.getBlockEntity(foundation);
            buried.setItem(0, new ItemStack(Items.EMERALD, 2));
            h.assertTrue(run(player, "fusion_park") == 0 && level.getBlockEntity(foundation) == buried
                    && buried.getItem(0).getCount() == 2, "Fusion park destroyed a buried chest");
            level.setBlockAndUpdate(foundation, Blocks.DIAMOND_BLOCK.defaultBlockState());
            h.assertTrue(run(player, "fusion_park") == 1 && level.getBlockState(foundation).is(Blocks.DIAMOND_BLOCK),
                    "Fusion park replaced solid ground");
        }
        h.succeed();
    }

    private static boolean earned(LabTestPlayer p, NuclearAchievement ach) {
        return p.getAdvancements().getOrStartProgress(p.server.getAdvancements().get(ach.advancementId())).isDone();
    }

    @GameTest(template = "megaplant", batch = "repairQuiz")
    public static void individualExam(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(23, 2, 4));
        var block = FrontierContent.NUCLEAR_QUIZ_TERMINAL.get().defaultBlockState();
        level.setBlockAndUpdate(pos, block);
        level.setBlockAndUpdate(pos.east(), block);
        var quiz = (NuclearQuizBlockEntity) level.getBlockEntity(pos);
        var old = quiz.saveWithoutMetadata(level.registryAccess());
        old.putInt("Str", 4);
        old.putInt("Tot", 99);
        old.putInt("Q", 0);
        quiz.loadWithComponents(old, level.registryAccess());
        try (var a = new LabTestPlayer(level); var b = new LabTestPlayer(level)) {
            var ma = a.inspect(quiz);
            var mb = b.inspect(quiz);
            for (int i = 0; i < 4; i++)
                h.assertTrue(ma.clickMenuButton(a, NuclearQuizBank.byIndex(i).correctIndex()), "Answer rejected");
            GuideProgress.observeMonumental1to1(b);
            h.assertTrue(mb.value(0) == 0 && mb.value(1) == 0 && mb.value(4) == -1, "Leaked exam state");
            mb.clickMenuButton(b, NuclearQuizBank.byIndex(0).correctIndex());
            GuideProgress.sync(b, false);
            h.assertTrue(mb.value(1) == 1 && ma.value(1) == 4 && quiz.inventory().getStackInSlot(0).isEmpty(),
                    "Students shared a streak or medal");
            h.assertFalse(earned(b, NuclearAchievement.PHYSICS_QUIZ_CHAMPION)
                    || earned(b, NuclearAchievement.QUIZ_100_CENTURION), "Unearned exam reward");
            var second = (NuclearQuizBlockEntity) level.getBlockEntity(pos.east());
            var next = a.inspect(second);
            next.clickMenuButton(a, NuclearQuizBank.byIndex(4).correctIndex());
            h.assertTrue(second.inventory().getStackInSlot(0).is(FrontierContent.ACADEMICIAN_MEDALLION.get()),
                    "Personal streak lost across terminals");
            for (int i = 1; i < NuclearQuizBank.QUESTIONS.size(); i++) mb.clickMenuButton(b, 4);
            mb.clickMenuButton(b, NuclearQuizBank.byIndex(0).correctIndex());
            h.assertTrue(mb.value(2) == 1, "Repeated answers count towards distinct questions");
            for (int i = 1; i < 100; i++) {
                mb.clickMenuButton(b, NuclearQuizBank.byIndex(i).correctIndex());
                if (i == 2) GuideProgress.sync(b, false);
                h.assertTrue(earned(b, NuclearAchievement.QUIZ_90_SCHOLAR) == (i >= 89), "90 threshold " + i);
                h.assertTrue(earned(b, NuclearAchievement.QUIZ_100_CENTURION) == (i >= 99), "100 threshold " + i);
            }
            var progress = b.getData(GuideContent.QUIZ);
            var ops = net.minecraft.nbt.NbtOps.INSTANCE;
            var encoded = QuizProgress.CODEC.encodeStart(ops, progress).getOrThrow();
            h.assertTrue(QuizProgress.CODEC.parse(ops, encoded).getOrThrow().equals(progress), "Quiz save roundtrip");
        }
        h.succeed();
    }

    @GameTest(template = "megaplant", batch = "repairBook")
    public static void fullInventory(GameTestHelper h) throws Exception {
        var level = h.getLevel();
        try (var player = new LabTestPlayer(level)) {
            player.setPos(h.absolutePos(new BlockPos(23, 2, 4)).getCenter());
            var inv = player.getInventory();
            for (int i = 0; i < 36; i++) inv.setItem(i, new ItemStack(Items.STONE, 64));
            var dispatcher = level.getServer().getCommands().getDispatcher();
            var source = player.createCommandSourceStack().withPermission(0);
            for (int i = 0; i < 3; i++)
                h.assertTrue(dispatcher.execute("nucleolab handbook", source) == 0, "Claim succeeded while full");
            h.assertTrue(level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    player.getBoundingBox().inflate(5), e -> e.getItem().is(GuideContent.NOTEBOOK.get())).isEmpty(),
                    "Repeated claim dropped a notebook");
            inv.setItem(0, ItemStack.EMPTY);
            dispatcher.execute("nucleolab handbook", source);
            dispatcher.execute("nucleolab handbook", source);
            h.assertTrue(inv.countItem(GuideContent.NOTEBOOK.get()) == 1, "Expected exactly one book");
        }
        h.succeed();
    }
    @GameTest(template = "megaplant", batch = "campusCanopy")
    public static void protectRoofAndVerifyRotation(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(8, 3, 21));
        var roof = origin.east(10).above(5);
        try (var player = new LabTestPlayer(level)) {
            player.setPos(Vec3.atBottomCenterOf(origin));
            player.setYRot(-90);
            level.setBlockAndUpdate(roof, Blocks.CHEST.defaultBlockState());
            var chest = (ChestBlockEntity)level.getBlockEntity(roof);
            chest.setItem(0, new ItemStack(Items.EMERALD, 3));
            h.assertTrue(run(player, "advanced_lab") == 0 && level.getBlockEntity(roof) == chest
                    && chest.getItem(0).getCount() == 3 && level.isEmptyBlock(origin.east(10)),
                    "Occupied roof must cancel construction before any floor is placed");
            chest.clearContent();
            level.setBlockAndUpdate(roof, Blocks.AIR.defaultBlockState());
            h.assertTrue(run(player, "advanced_lab") == 1 && level.getBlockState(roof).is(Blocks.SMOOTH_QUARTZ)
                    && level.isEmptyBlock(origin.east(10).above(2)), "Rotated skylight or headroom missing");
        }
        h.succeed();
    }

    @GameTest(template = "megaplant", batch = "okloSpring", timeoutTicks = 120)
    public static void okloSpringStaysInTheExhibit(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 3, 40));
        var museum = origin.north(16);
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(180);
            player.setPos(Vec3.atBottomCenterOf(origin));
            h.assertTrue(run(player, "demo oklo_reactor") == 1, "Oklo demo missing");
            player.setPos(Vec3.atBottomCenterOf(museum));
            h.assertTrue(run(player, "nuclear_history_museum") == 1, "History campus missing");
        }
        h.runAfterDelay(60, () -> {
            for (var spring : java.util.List.of(origin.north(7).above(), museum.north(10).west(10).above())) {
                h.assertTrue(level.getFluidState(spring).isSource(), "Missing spring");
                for (int i = -4; i <= 4; i++)
                    h.assertTrue(level.getFluidState(spring.south(3).east(i)).isEmpty(), "Flooded Oklo entrance");
            }
            h.succeed();
        });
    }

    @GameTest(template = "megaplant", batch = "campusAxes")
    public static void campusInstrumentAxes(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 3, 23));
        record Axis(MonumentalKind kind, int x, int z) {}
        for (var axis : java.util.List.of(new Axis(MonumentalKind.NTR_ROCKET_STAND_1TO1, -10, 13),
                new Axis(MonumentalKind.SUPER_K_TANK_1TO1, 0, 11),
                new Axis(MonumentalKind.GAMMA_BUNKER_1TO1, -9, 10))) {
            var plan = MonumentalLayout.campus(axis.kind()).blocks();
            for (var face : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                java.util.function.Function<BlockPos,BlockPos> at = pos ->
                        origin.relative(face.getClockWise(), pos.getX()).above(pos.getY()).relative(face, pos.getZ());
                plan.forEach((pos, state) -> level.setBlock(at.apply(pos), state, 2));
                var console = at.apply(plan.entrySet().stream().filter(e -> e.getValue().hasBlockEntity())
                        .findFirst().orElseThrow().getKey());
                var match = MonumentalScanner.locate(level, console, axis.kind());
                var center = at.apply(new BlockPos(axis.x(), 1, axis.z()));
                h.assertTrue(match.variant() && match.forward() == face && center.equals(console.offset(match.offset())),
                        "Misplaced campus instrument " + axis + " " + face + " " + match);
                plan.keySet().forEach(pos -> level.setBlock(at.apply(pos), Blocks.AIR.defaultBlockState(), 2));
            }
        }
        h.succeed();
    }

    @GameTest(template = "megaplant", batch = "repairLayout", timeoutTicks = 400)
    public static void realRotatedLayouts(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 2, 23));
        var failures = new java.util.ArrayList<String>();
        for (var kind : MonumentalKind.values()) {
            var plan = MonumentalLayout.of(kind).blocks();
            var blueprint = new BlueprintLayers(kind);
            var rebuilt = new java.util.HashMap<BlockPos, net.minecraft.world.level.block.Block>();
            var totals = new java.util.HashMap<net.minecraft.world.level.block.Block, Integer>();
            int layer = 0;
            do {
                var slice = blueprint.layers.get(layer);
                slice.cells().forEach((pos, block) -> {
                    h.assertTrue(pos.getY() == slice.y() && plan.get(pos).is(block), "Wrong layer " + kind);
                    rebuilt.put(pos, block);
                });
                slice.counts().forEach((b, n) -> totals.merge(b, n, Integer::sum));
                layer = blueprint.step(layer, 1);
            } while (layer != 0);
            h.assertTrue(rebuilt.size() == plan.values().stream().filter(s -> !s.isAir()).count()
                    && totals.equals(blueprint.totals), "Incomplete bill of materials " + kind);
            var forward = net.minecraft.core.Direction.from2DDataValue(kind.ordinal() % 4);
            var right = forward.getClockWise();
            java.util.function.Function<BlockPos, BlockPos> at = p ->
                    origin.relative(right, p.getX()).above(p.getY()).relative(forward, p.getZ());
            plan.forEach((p, state) -> level.setBlock(at.apply(p), state, 2));
            h.assertTrue(com.nucleolab.nobel.BlueprintScaleInspectorItem.kindFor(
                    level.getBlockEntity(at.apply(blueprint.console))) == kind, "Wrong blueprint anchor " + kind);
            int consoles = 0;
            for (var entry : plan.entrySet()) {
                if (!entry.getValue().hasBlockEntity()) continue;
                var center = at.apply(entry.getKey());
                if (com.nucleolab.nobel.BlueprintScaleInspectorItem.kindFor(level.getBlockEntity(center)) != kind)
                    continue;
                consoles++;
                var match = MonumentalScanner.locate(level, center, kind);
                var scan = match.summary();
                int axis = switch (kind) {
                    case NTR_ROCKET_STAND_1TO1, ADS_CORE_1TO1 -> 7;
                    case PET_CT_SUITE_1TO1 -> 6;
                    default -> MonumentalLayout.of(kind).centerZ();
                };
                var target = origin.relative(forward, axis).above();
                if (match.forward() != forward || match.variant() || !center.offset(match.offset()).equals(target))
                    failures.add(kind + " misplaced chamber " + match);
                if (!scan.fullOneToOneScale()) failures.add(scan.toString());
                // Walkways can rise above the last structural layer. Remove the
                // actual roof and leave any higher railings in place.
                var roof = plan.keySet().stream()
                        .filter(p -> MonumentalScanner.matchBit(kind, plan.get(p).getBlock()) >= 0)
                        .map(at).mapToInt(BlockPos::getY).max().orElseThrow();
                for (var p : plan.keySet())
                    if (at.apply(p).getY() == roof) level.setBlock(at.apply(p), Blocks.AIR.defaultBlockState(), 2);
                if (MonumentalScanner.scan(level, center, kind).fullOneToOneScale())
                    failures.add(kind + " missing roof");
                plan.forEach((p, state) -> {
                    if (at.apply(p).getY() == roof) level.setBlock(at.apply(p), state, 2);
                });
            }
            if (consoles == 0) failures.add(kind + " no controller");
            for (var p : plan.keySet()) level.setBlock(at.apply(p), Blocks.AIR.defaultBlockState(), 2);
        }
        h.assertTrue(failures.isEmpty(), failures.toString());
        h.succeed();
    }

    @GameTest(template = "megaplant", batch = "repairFlat")
    public static void flatTower(GameTestHelper h) {
        var level = h.getLevel();
        var center = h.absolutePos(new BlockPos(23, 2, 12));
        level.setBlockAndUpdate(center, Civ22Content.HEAVY_WATER_TOWER_CONSOLE.get().defaultBlockState());
        for (int i = 0; i < 36; i++)
            level.setBlockAndUpdate(center.offset(i % 6 - 3, 1, i / 6 - 3), (i == 0
                    ? FrontierContent.STEEL_LINER_WALL.get() : Civ22Content.GIRDLER_SULFIDE_COLUMN.get()).defaultBlockState());
        var scan = MonumentalScanner.scan(level, center, MonumentalKind.HEAVY_WATER_TOWER_1TO1);
        h.assertFalse(scan.fullOneToOneScale() || scan.precisionBonusMultiplier() >= 2.5, "Flat tower bonus");
        h.succeed();
    }
    @GameTest(template = "megaplant", batch = "repairInspection")
    public static void uniqueInspections(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            int count = 0;
            for (var kind : MonumentalKind.values()) {
                count++;
                GuideProgress.recordInspection(player, kind);
                GuideProgress.recordInspection(player, kind);
                h.assertTrue(player.getData(GuideContent.INSPECTED).size() == count, "Repeated inspection");
                h.assertTrue(earned(player, NuclearAchievement.MONUMENTAL_21_ARCHITECT) == (count >= 21), "21 types");
                h.assertTrue(earned(player, NuclearAchievement.MONUMENTAL_42_ARCHITECT) == (count >= 42), "42 types");
            }
        }
        h.succeed();
    }
    @GameTest(template = "megaplant", batch = "repairDose")
    public static void dailyDoseRollover(GameTestHelper h) {
        var daily = com.nucleolab.radiation.DailyDose.empty().add(12, 40.5).add(12, 55.5);
        var codec = com.nucleolab.radiation.DailyDose.CODEC;
        var ops = net.minecraft.nbt.NbtOps.INSTANCE;
        var restored = codec.parse(ops, codec.encodeStart(ops, daily).getOrThrow()).getOrThrow();
        h.assertTrue(restored.on(12) == 96 && restored.on(13) == 0, "Day boundary or saved dose wrong");
        h.assertTrue(restored.add(13, 2).on(13) == 2, "Previous day dose carried over");
        h.succeed();
    }
}
