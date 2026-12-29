package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.field.Field;
import com.nucleolab.isotope.Isotopes;
import com.nucleolab.isotope.SourceStation;
import com.nucleolab.machine.Vault;
import com.nucleolab.particle.ParticleContent;
import com.nucleolab.power.PowerContent;
import com.nucleolab.sample.SampleContent;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;

import static com.nucleolab.command.DemoStructures.reference;
import static com.nucleolab.isotope.Isotopes.*;

/** A working pool and one shared FE buffer. The separate output buffer
 * starts empty so the class can measure energy from the newly built cell. */
final class IsotopeWorkshop {
    private final DemoStructures site;
    private final Direction front, right;
    private final Vault pen;

    private IsotopeWorkshop(CommandSourceStack source) throws CommandSyntaxException {
        site = new DemoStructures(source);
        front = site.forward.getOpposite();
        right = site.forward.getClockWise();
        pen = new Vault(site.forward, (x,y,z,s) -> site.trim(site.local(x,y,z), s));
    }

    static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new IsotopeWorkshop(source).assemble(source);
    }

    private void deck() {
        for (int x = -6; x <= 6; x++) for (int z = 4; z <= 12; z++) {
            if (Math.abs(x) + Math.abs(z - 8) > 9) continue;
            boolean edge = Math.abs(x) == 6 || z == 12;
            var tile = edge ? Blocks.POLISHED_DEEPSLATE :
                    x == -3 ? Blocks.CYAN_TERRACOTTA : x == 1 ? Blocks.YELLOW_TERRACOTTA : Blocks.SMOOTH_QUARTZ;
            pen.set(x,1,z,tile);
            if (edge || z == 4) pen.set(x,0,z,Blocks.WAXED_CUT_COPPER);
            if (edge) pen.set(x,2,z,Blocks.IRON_BARS);
        }
        for (int x : new int[]{-3,-2,1,2}) {
            for (int z = 1; z <= 2; z++) {
                if (z == 2) pen.set(x,0,z,Blocks.POLISHED_ANDESITE);
                site.plan(site.local(x,z-1,z), Blocks.STONE_BRICK_STAIRS.defaultBlockState()
                        .setValue(StairBlock.FACING,site.forward));
            }
            pen.set(x,0,3,Blocks.POLISHED_ANDESITE);
            pen.set(x,1,3,Blocks.SMOOTH_QUARTZ);
        }
        // Keep the tube rack at the pool rim. Instruments sit on metre-high
        // benches and the player walks at the height of the base of the rim.
        for (int[] leg : new int[][]{{-4,5},{-4,6},{-4,8},{-4,10},{-2,7},{-1,6},
                {3,5},{4,5},{2,8},{2,9},{5,8},{4,10}})
            pen.set(leg[0],2,leg[1], Blocks.POLISHED_DEEPSLATE);
        for (int x : new int[]{3,4}) pen.set(x,2,8,Blocks.SMOOTH_STONE);
        for (int x : new int[]{-5,5}) for (int z : new int[]{5,11}) pen.set(x,2,z,Blocks.CHISELED_QUARTZ_BLOCK);
        // Open oculus over the water and two curved copper eyebrows over the entrances.
        var finish = new Vault.Finish(Blocks.QUARTZ_PILLAR, Blocks.WAXED_CUT_COPPER, Blocks.LIGHT_BLUE_STAINED_GLASS);
        for (int sign : new int[]{-1,1}) {
            for (int z : new int[]{5,11}) {
                pen.column(5*sign,z,3,6,finish);
                pen.set(5*sign,6,z+Integer.signum(8-z),finish.band());
            }
            pen.bow(5*sign,6,8,3,1.5,true,false);
        }
        for (int x : new int[]{-5,5}) for (int z : new int[]{4,12})
            pen.set(x,6,z,finish.band());
        // The eave lands on all four piers. The ring continues the front
        // curve into the side arches without a floating copper course.
        pen.bow(0,6,4,5,2,false,false);
        pen.bow(0,6,12,5,2,false,false);
        pen.ring(0,6,8,6,5);
        pen.lantern(0,6,8,6,5,2,2,8,0,finish);
        for (int x : new int[]{-3,3}) for (int z : new int[]{6,10}) {
            pen.set(x,7,z,Blocks.QUARTZ_PILLAR);
            pen.set(x,6,z,Blocks.SEA_LANTERN);
        }
    }

    private void station(int x, int z, SourceStation block, Direction facing) {
        site.plan(site.local(x,3,z),block.defaultBlockState().setValue(SourceStation.FACE,facing));
    }

    private BlockPos placard(int x, int z) {
        var stand = site.local(x,3,z);
        site.plan(stand, Blocks.WAXED_CUT_COPPER.defaultBlockState());
        site.signAt(stand.above());
        return stand.above();
    }

    private int assemble(CommandSourceStack source) {
        var panel = site.local(0,2,8);
        site.addPool(panel,3);
        site.plan(site.local(0,2,7), PowerContent.EXCHANGER.get().defaultBlockState());
        site.plan(site.local(-1,2,7), PowerContent.TURBINE.get().defaultBlockState());
        site.plan(site.local(-1,3,7), PowerContent.BUFFER.get().defaultBlockState());
        deck();
        station(-1,8,RABBIT.get(),right.getOpposite());
        station(-2,7,ASSAY.get(),right.getOpposite());
        station(-1,6,PRESS.get(),front);
        station(3,5,DOCK.get(),front);
        site.plan(site.local(4,3,5),PowerContent.BUFFER.get().defaultBlockState());
        station(2,8,GAUGE.get(),right);
        site.plan(site.local(5,3,8), RECEIVER.get().defaultBlockState()
                .setValue(SourceStation.FACE,right.getOpposite()));
        site.plan(site.local(2,3,9),Blocks.REDSTONE_LAMP.defaultBlockState());
        site.plan(site.local(-4,3,8),SampleContent.ANALYZER.get().defaultBlockState());
        site.plan(site.local(-4,3,10),Field.RELAY.get().defaultBlockState());
        var supplies = site.local(-4,3,5);
        site.plan(supplies,Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING,front));
        var sign1 = placard(-4,6);
        var sign2 = placard(4,10);
        // Reserve the beam gap, the service aisles and the open top without removing terrain.
        for (int x = -5; x <= 5; x++) for (int z = 4; z <= 11; z++)
            for (int y = 2; y <= 5; y++) {
                var pos = site.local(x,y,z);
                if (!site.accessible(pos) || !site.level.isEmptyBlock(pos)) return site.blocked(pos);
            }
        for (int x : new int[]{-3,-2,1,2}) for (int z = 1; z <= 3; z++)
            for (int y = Math.min(z,2); y <= Math.min(z,2) + 1; y++) {
                var pos = site.local(x,y,z);
                if (!site.accessible(pos) || !site.level.isEmptyBlock(pos)) return site.blocked(pos);
            }
        if (!site.placeCampus()) return 0;
        return PlannedPlacement.finish(() -> {
            if(!site.warmPool(panel))return 0;
            site.label(sign1, Component.literal("Ni / Co → QC"), Component.literal("01   →   02   →   03"));
            site.label(sign2, Component.literal("I / I₀"), Component.literal("Co-60 · Cs-137"));
            site.fill(supplies,
                    Field.NI62.toStack(4), ParticleContent.CO59.toStack(3), JACKET.toStack(16),
                    JUNCTION.toStack(6), COUPLE.toStack(5),
                    reference("c14"), reference("h3"), reference("pu238"), reference("sr90"),
                    reference("am241"), reference("cs137"), Field.NI63.toStack(), Field.PROBE.toStack(),
                    new ItemStack(Items.GLASS,2), new ItemStack(Items.OAK_PLANKS,2),
                    new ItemStack(Items.IRON_BLOCK,2), new ItemStack(Items.STONE,2),
                    new ItemStack(Items.COMPARATOR), new ItemStack(Items.REDSTONE,16), new ItemStack(Items.PAPER,12));
            source.sendSuccess(() -> Isotopes.text("demo", supplies.getX(), supplies.getY(), supplies.getZ()), false);
            return 1;
        });
    }
}
