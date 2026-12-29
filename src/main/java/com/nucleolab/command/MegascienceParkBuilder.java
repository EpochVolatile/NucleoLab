package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.advanced.AdvancedContent;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.megascience.*;
import com.nucleolab.physics.megascience.CosmicAndRibSimulator.RibTargetMode;
import com.nucleolab.physics.megascience.OnionColliderSimulator.PhysicsChannel;
import com.nucleolab.physics.megascience.SynchrotronLightSimulator.InsertionDevice;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.sample.SampleContent;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.AABB;

import static com.nucleolab.megascience.MegascienceContent.*;

/**
 * Walkable 29x20x8 Five Non-Fusion Megascience Facilities Boulevard (/nucleolab megascience_park):
 *  - Left Wing: CSNS Spallation Neutron Source + SSRF/HEPS/XFEL Synchrotron Light Source.
 *  - Center Wing: 1:1 6-Layer Onion Collider Hall (assembled with real SDD, Triple-GEM, LaBr3/LYSO & 4 T Solenoid!).
 *  - Right Wing: Deep Underground CJPL/JUNO Neutrino Sphere & PandaX Xe-136 TPC + LHAASO/HIAF Observatory!
 * Grants ZERO free discoveries on placement.
 */
public final class MegascienceParkBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private MegascienceParkBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new MegascienceParkBuilder(source).buildPark();
    }

    private BlockPos at(int rx, int dy, int rz) {
        return origin.relative(right, rx).above(dy).relative(forward, rz);
    }

    private void put(int rx, int dy, int rz, BlockState state) {
        blocks.put(at(rx, dy, rz), state);
    }

    private int buildPark() {
        var blocked = checkClearance(-14, 14, 0, 7, 1, 20);
        if (blocked != null) {
            source.sendFailure(Component.translatable("command.nucleolab.blocked",
                    blocked.getX(), blocked.getY(), blocked.getZ()));
            return 0;
        }

        var concrete = RadiationContent.CONCRETE.get().defaultBlockState();
        var trim = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        var lamp = Blocks.SEA_LANTERN.defaultBlockState();

        for (int rx = -14; rx <= 14; rx++) {
            for (int rz = 1; rz <= 20; rz++) {
                boolean border = Math.abs(rx) == 14 || rz == 1 || rz == 20;
                boolean light = !border && (rx == -9 || rx == 0 || rx == 9) && (rz == 4 || rz == 11 || rz == 17);
                put(rx, 0, rz, border ? trim : light ? lamp : concrete);
            }
        }

        // Left Wing: CSNS Spallation + SSRF/XFEL Light Source
        put(-10, 1, 8, SPALLATION_NEUTRON_SOURCE.get().defaultBlockState());
        put(-10, 1, 14, SYNCHROTRON_LIGHT_SOURCE.get().defaultBlockState());
        put(-6, 1, 11, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(-10, 1, 4, signState());

        // Center Wing: 1:1 6-Layer Onion Collider Hall
        put(0, 1, 11, ONION_COLLIDER_HALL.get().defaultBlockState());
        put(0, 1, 7, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(0, 1, 4, signState());

        // Right Wing: Deep Underground JUNO/PandaX + LHAASO/HIAF Frontier
        put(10, 1, 8, DEEP_UNDERGROUND_LAB.get().defaultBlockState());
        put(10, 1, 14, COSMIC_RIB_OBSERVATORY.get().defaultBlockState());
        put(6, 1, 11, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(10, 1, 4, signState());

        CampusDesign.decorate(CampusDesign.Site.BIG_SCIENCE, blocks, origin, forward);
        if(!PlannedPlacement.place(source,level,blocks))return 0;
        return PlannedPlacement.finish(() -> {

            if (level.getBlockEntity(at(-10, 1, 8)) instanceof SpallationSourceBlockEntity sp) {
                sp.configure(1.6, true);
                sp.inventory().setStackInSlot(0, new ItemStack(TUNGSTEN_SPALLATION_TARGET.get()));
                sp.inventory().setStackInSlot(1, new ItemStack(DetectorContent.LIQUID_NITROGEN_CANISTER.get(), 4));
            }
            if (level.getBlockEntity(at(-10, 1, 14)) instanceof SynchrotronLightBlockEntity ls) {
                ls.configure(InsertionDevice.UNDULATOR, 12, true);
                ls.inventory().setStackInSlot(0, new ItemStack(UNDULATOR_MAGNET_ARRAY.get()));
                ls.inventory().setStackInSlot(1, new ItemStack(Items.DIAMOND));
            }
            fillBarrel(at(-6, 1, 11),
                    new ItemStack(GuideContent.NOTEBOOK.get()),
                    new ItemStack(TUNGSTEN_SPALLATION_TARGET.get()),
                    new ItemStack(UNDULATOR_MAGNET_ARRAY.get()),
                    new ItemStack(DetectorContent.LIQUID_NITROGEN_CANISTER.get(), 4));

            if (level.getBlockEntity(at(0, 1, 11)) instanceof OnionColliderBlockEntity on) {
                on.configure(PhysicsChannel.HIGGS_DIPHOTON, true, true);
                on.inventory().setStackInSlot(0, new ItemStack(AdvancedContent.SDD_XRF_PROBE.get()));
                on.inventory().setStackInSlot(1, new ItemStack(AdvancedContent.GEM_TRIPLE_FOIL.get()));
                on.inventory().setStackInSlot(2, new ItemStack(AdvancedContent.LABR3_DETECTOR_PROBE.get()));
                on.inventory().setStackInSlot(3, new ItemStack(ONION_SOLENOID_COIL.get()));
            }
            fillBarrel(at(0, 1, 7),
                    new ItemStack(AdvancedContent.SDD_XRF_PROBE.get()),
                    new ItemStack(AdvancedContent.GEM_TRIPLE_FOIL.get()),
                    new ItemStack(AdvancedContent.LABR3_DETECTOR_PROBE.get()),
                    new ItemStack(ONION_SOLENOID_COIL.get()));

            if (level.getBlockEntity(at(10, 1, 8)) instanceof DeepUndergroundBlockEntity dl) {
                dl.configureJuno(2400, 53);
                dl.inventory().setStackInSlot(0, new ItemStack(DetectorContent.LSC_VIAL.get()));
                dl.inventory().setStackInSlot(1, SampleContent.sample("gd157"));
            }
            if (level.getBlockEntity(at(10, 1, 14)) instanceof CosmicRibBlockEntity cr) {
                cr.configureLhaaso(true, true);
                cr.inventory().setStackInSlot(0, new ItemStack(LHAASO_SCINTILLATOR_TILE.get(), 4));
            }
            fillBarrel(at(6, 1, 11),
                    new ItemStack(DetectorContent.LSC_VIAL.get()),
                    SampleContent.sample("gd157"),
                    new ItemStack(LIQUID_XENON_BOTTLE.get()),
                    new ItemStack(LHAASO_SCINTILLATOR_TILE.get(), 8),
                    new ItemStack(CALCIUM48_ION_CAPSULE.get(), 4));

            writeSign(at(-10, 1, 4), "CSNS & SSRF/XFEL", "Spallation·Bragg", "散裂中子源与同步光源", "无裂变散裂·波荡器");
            writeSign(at(0, 1, 4), "ONION COLLIDER", "BEPC-II·LHC·6L", "六层洋葱大型谱仪大厅", "硅像素·GEM·ECAL·4T");
            writeSign(at(10, 1, 4), "JUNO·PandaX·RIB", "CJPL·LHAASO·HIAF", "深地中微子暗物质拉索", "2400m岩层·Sn132/Og294");

            var center = at(0, 1, 11);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.megascience_park",
                    center.getX(), center.getY(), center.getZ()), false);
            return 1;
        });
    }

    private BlockPos checkClearance(int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        for (int rx = minX; rx <= maxX; rx++) {
            for (int dy = minY; dy <= maxY; dy++) {
                for (int rz = minZ; rz <= maxZ; rz++) {
                    var pos = at(rx, dy, rz);
                    if (!level.isLoaded(pos) || !level.getBlockState(pos).isAir()) return pos;
                    if (!level.getEntitiesOfClass(LivingEntity.class, new AABB(pos)).isEmpty()) return pos;
                }
            }
        }
        return null;
    }

    private BlockState signState() {
        return Blocks.OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION,
                RotationSegment.convertToSegment(forward.getOpposite()));
    }

    private void writeSign(BlockPos pos, String l0, String l1, String l2, String l3) {
        if (level.getBlockEntity(pos) instanceof SignBlockEntity sign) {
            sign.setText(new SignText().setColor(DyeColor.WHITE).setHasGlowingText(true)
                    .setMessage(0, Component.literal(l0)).setMessage(1, Component.literal(l1))
                    .setMessage(2, Component.literal(l2)).setMessage(3, Component.literal(l3)), true);
            sign.setChanged();
        }
    }

    private void fillBarrel(BlockPos pos, ItemStack... stacks) {
        if (level.getBlockEntity(pos) instanceof BarrelBlockEntity barrel) {
            for (int i = 0; i < stacks.length && i < barrel.getContainerSize(); i++) barrel.setItem(i, stacks[i]);
            barrel.setChanged();
        }
    }
}
