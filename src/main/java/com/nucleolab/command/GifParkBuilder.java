package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.physics.plant.CoolantType;
import com.nucleolab.plant.PlantReactorControllerBlock;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.plant.PlantTopologyScanner;
import com.nucleolab.radiation.RadiationContent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.AABB;

import static com.nucleolab.plant.PlantContent.*;

/**
 * Builds `/nucleolab gif_park` — an illuminated walkable Generation-IV International Forum (GIF)
 * Nuclear Engineering Exhibition showcasing all six official GIF Gen-IV systems running live
 * side-by-side: VHTR, MSR (TMSR), SFR, LFR, GFR, and SCWR.
 */
final class GifParkBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
    private final List<BlockPos> reservedAir = new ArrayList<>();

    private GifParkBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = PlannedPlacement.forward(player);
        this.right = forward.getClockWise();
        this.origin = PlannedPlacement.origin(player);
    }

    private PlantCampus plants;
    static int full(CommandSourceStack source,PlantCampus plants) throws CommandSyntaxException {
        var builder=new GifParkBuilder(source);
        builder.plants=plants;
        return builder.placePark();
    }

    static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new GifParkBuilder(source).placePark();
    }

    private BlockPos local(int r, int up, int ahead) {
        return origin.relative(right, r).above(up).relative(forward, ahead);
    }

    private int placePark() {
        // Illuminated central promenade (r in [-4..+4], ahead in [2..43], y = 0)
        for (int a = 2; a <= 43; a++) {
            for (int r = -4; r <= 4; r++) {
                boolean lamp = r == 0 && (a % 6 == 4);
                boolean border = Math.abs(r) == 4;
                var floor = lamp ? Blocks.SEA_LANTERN : border ? Blocks.POLISHED_DEEPSLATE : RadiationContent.CONCRETE.get();
                blocks.put(local(r, 0, a), floor.defaultBlockState());
                if (Math.abs(r) <= 2) {
                    reservedAir.add(local(r, 1, a));
                    reservedAir.add(local(r, 2, a));
                }
            }
        }
        // Entrance starter chest and welcome plaque
        var chestPos = local(2, 1, 3);
        blocks.put(chestPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, forward.getOpposite()));
        var welcomeSign = local(-2, 1, 3);
        signAt(welcomeSign, forward.getOpposite());

        // Left pavilion (facing inward = right): 01 VHTR, 02 MSR, 03 SFR
        var vhtrCtrl = addStation(-6, 1, 10, right, FUEL_TRISO.get(), MOD_GRAPHITE.get(), null, false, "vhtr");
        var msrCtrl = addStation(-6, 5, 24, right, FUEL_THORIUM_SALT.get(), MOD_GRAPHITE.get(), null, true, "msr");
        if(plants==null)addMsrAccessDeck(-5, 4, 24);
        var sfrCtrl = addStation(-6, 1, 38, right, FUEL_MOX.get(), null, FERTILE_BLANKET.get(), false, "sfr");

        // Right pavilion (facing inward = right.getOpposite()): 04 LFR, 05 GFR, 06 SCWR
        var lfrCtrl = addStation(6, 1, 10, right.getOpposite(), FUEL_MOX.get(), null, FERTILE_BLANKET.get(), false, "lfr");
        var gfrCtrl = addStation(6, 1, 24, right.getOpposite(), FUEL_MOX.get(), null, FERTILE_BLANKET.get(), false, "gfr");
        var scwrCtrl = addStation(6, 1, 38, right.getOpposite(), FUEL_LEU.get(), MOD_WATER.get(), null, false, "scwr");

        // Glowing station signs along the promenade
        var s1 = local(-4, 1, 10);
        var s2 = local(-4, 1, 22);
        var s3 = local(-4, 1, 38);
        var s4 = local(4, 1, 10);
        var s5 = local(4, 1, 24);
        var s6 = local(4, 1, 38);
        signAt(s1, right);
        signAt(s2, right);
        signAt(s3, right);
        signAt(s4, right.getOpposite());
        signAt(s5, right.getOpposite());
        signAt(s6, right.getOpposite());

        if(plants==null)CampusDesign.decorate(CampusDesign.Site.GIF,blocks,origin,forward);
        else DispatchRoom.draw(true,blocks,origin,forward);
        if (!place()) return 0;
        if(plants!=null && !plants.place(source))return 0;
        return PlannedPlacement.finish(() -> {

            fillStarterChest(chestPos);
            label(welcomeSign, Component.literal("GIF Gen-IV Park"), Component.literal("第四代六大堆展园"));
            label(s1, Component.literal("01 · VHTR (He)"), Component.literal("超高温气冷制氢"));
            label(s2, Component.literal("02 · MSR (Salt)"), Component.literal("钍基熔盐冷冻塞"));
            label(s3, Component.literal("03 · SFR (Na)"), Component.literal("钠冷快堆三回路"));
            label(s4, Component.literal("04 · LFR (Pb-Bi)"), Component.literal("铅冷快堆两回路"));
            label(s5, Component.literal("05 · GFR (He)"), Component.literal("气冷快堆增殖"));
            label(s6, Component.literal("06 · SCWR 25MPa"), Component.literal("超临界水零相变"));

            if(plants!=null) {
                link(vhtrCtrl,VesselGallery.Exhibit.VHTR);
                link(msrCtrl,VesselGallery.Exhibit.MSR);
                link(sfrCtrl,VesselGallery.Exhibit.SFR);
                link(lfrCtrl,VesselGallery.Exhibit.LFR);
                link(gfrCtrl,VesselGallery.Exhibit.GFR);
                link(scwrCtrl,VesselGallery.Exhibit.SCWR);
            } else {
                warm(vhtrCtrl, CoolantType.HELIUM_GAS, 0.16, 160);
                warm(msrCtrl, CoolantType.MOLTEN_SALT, 0.18, 80);
                warm(sfrCtrl, CoolantType.LIQUID_SODIUM, 0.16, 100);
                warm(lfrCtrl, CoolantType.LEAD_BISMUTH, 0.16, 100);
                warm(gfrCtrl, CoolantType.HELIUM_GAS, 0.16, 160);
                warm(scwrCtrl, CoolantType.SUPERCRITICAL_WATER, 0.16, 120);

            }

            source.sendSuccess(() -> Component.translatable("command.nucleolab.gif_park",
                    chestPos.getX(), chestPos.getY(), chestPos.getZ()), false);
            return 1;
        });
    }

    private void link(BlockPos pos,VesselGallery.Exhibit type) {
        if(level.getBlockEntity(pos) instanceof PlantReactorControllerBlockEntity desk)
            desk.linkPlant(plants.panel(type),type);
    }

    private BlockPos addStation(int ctrlR, int baseY, int centerAhead, Direction front,
                                Block fuel, Block moderator, Block blanket, boolean freezePlug, String kind) {
        if(plants!=null) {
            var panel=local(ctrlR,1,centerAhead);
            int side=Integer.signum(ctrlR);
            for(int i=0;i<=3;i++)for(int a=-3;a<=3;a++) {
                blocks.put(local(ctrlR+side*(i-1),0,centerAhead+a),Blocks.SMOOTH_STONE.defaultBlockState());
                if(i==3)for(int y=1;y<=4;y++) {
                    var b=Math.abs(a)==3 || y==4?Blocks.POLISHED_DEEPSLATE:
                            y==3 && a%2==0?Blocks.SEA_LANTERN:Blocks.CYAN_TERRACOTTA;
                    blocks.put(local(ctrlR+side*2,y,centerAhead+a),b.defaultBlockState());
                }
            }
            for(int a:new int[]{-2,-1,1,2})
                blocks.put(local(ctrlR,1,centerAhead+a),Blocks.POLISHED_ANDESITE.defaultBlockState());
            blocks.put(panel,REACTOR_CONTROLLER.get().defaultBlockState().setValue(PlantReactorControllerBlock.FACING,front));
            return panel;
        }
        var ctrl = local(ctrlR, baseY + 1, centerAhead);
        int w = 5, height = 7;
        for (int y = 0; y < height; y++) {
            for (int z = 0; z < w; z++) {
                for (int x = 0; x < w; x++) {
                    var pos = PlantTopologyScanner.vesselAt(ctrl, front, w, x, y, z);
                    boolean onWall = x == 0 || x == w - 1 || z == 0 || z == w - 1;
                    boolean bottom = y == 0, top = y == height - 1;
                    boolean centerFloor = Math.abs(x - w / 2) <= 1 && Math.abs(z - w / 2) <= 1;
                    if (bottom) {
                        blocks.put(pos, (freezePlug && centerFloor ? FREEZE_PLUG.get() : VESSEL_HULL.get()).defaultBlockState());
                    } else if (top) {
                        blocks.put(pos, VESSEL_HULL.get().defaultBlockState());
                    } else if (onWall) {
                        if (pos.equals(ctrl)) {
                            blocks.put(pos, REACTOR_CONTROLLER.get().defaultBlockState()
                                    .setValue(PlantReactorControllerBlock.FACING, front));
                        } else if (z == w - 1 && x == w / 2 && y == 2) {
                            blocks.put(pos, COOLANT_PORT.get().defaultBlockState());
                        } else if (y >= 2 && y <= height - 2 && (x == 2 || z == 2)) {
                            blocks.put(pos, VESSEL_WINDOW.get().defaultBlockState());
                        } else {
                            blocks.put(pos, VESSEL_HULL.get().defaultBlockState());
                        }
                    } else {
                        boolean ringEdge = x == 1 || x == w - 2 || z == 1 || z == w - 2;
                        if (ringEdge && blanket != null) blocks.put(pos, blanket.defaultBlockState());
                        else if ((x + z) % 2 == 0) blocks.put(pos, fuel.defaultBlockState());
                        else if (moderator != null) blocks.put(pos, moderator.defaultBlockState());
                    }
                }
            }
        }
        // Roof CRDM drive tower
        blocks.put(PlantTopologyScanner.vesselAt(ctrl, front, w, 2, height, 2), CRDM_DRIVE.get().defaultBlockState());

        // Underground 5x4x5 salt drain tank for MSR
        if (freezePlug) {
            for (int dy = 1; dy <= 4; dy++) {
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        boolean wall = dy == 4 || Math.abs(dx) == 2 || Math.abs(dz) == 2;
                        if (!wall) continue;
                        var p = PlantTopologyScanner.vesselAt(ctrl, front, w, 2 + dx, 0, 2 + dz).below(dy);
                        boolean frontWin = dz == -2 && dx == 0 && (dy == 2 || dy == 3);
                        blocks.put(p, (frontWin ? VESSEL_WINDOW.get() : SALT_DRAIN_TANK.get()).defaultBlockState());
                    }
                }
            }
        }

        // Rear auxiliary coolant loop extending outward from the back coolant_port (z = 4, x = 2, y = 2)
        var back = front.getOpposite();
        var port = PlantTopologyScanner.vesselAt(ctrl, front, w, 2, 2, w - 1);
        blocks.put(port.relative(back, 1), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(port.relative(back, 2), COOLANT_PUMP.get().defaultBlockState());
        blocks.put(port.relative(back, 3), COOLANT_PIPE.get().defaultBlockState());
        switch (kind) {
            case "vhtr", "gfr" -> {
                blocks.put(port.relative(back, 3).relative(forward, 1), PROCESS_HEAT_REFORMER.get().defaultBlockState());
                blocks.put(port.relative(back, 4), STEAM_GENERATOR.get().defaultBlockState());
            }
            case "msr" -> blocks.put(port.relative(back, 4), STEAM_GENERATOR.get().defaultBlockState());
            case "sfr" -> {
                blocks.put(port.relative(back, 4), INTERMEDIATE_HX.get().defaultBlockState());
                blocks.put(port.relative(back, 5), COOLANT_PIPE.get().defaultBlockState());
                blocks.put(port.relative(back, 6), STEAM_GENERATOR.get().defaultBlockState());
            }
            case "lfr" -> {
                blocks.put(port.relative(back, 3).relative(forward, 1), COOLANT_HEATER.get().defaultBlockState());
                blocks.put(port.relative(back, 4), STEAM_GENERATOR.get().defaultBlockState());
            }
            case "scwr" -> blocks.put(port.relative(back, 3).relative(forward, 1), PRESSURIZER.get().defaultBlockState());
            default -> {}
        }
        return ctrl;
    }

    private void addMsrAccessDeck(int deckR, int deckY, int centerAhead) {
        // The first stair used to start above bare ground beside the promenade.
        int foot = centerAhead - deckY - 1;
        for (int a = foot - 2; a <= foot; a++)
            blocks.put(local(deckR, 0, a), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        for (int a = centerAhead - 1; a <= centerAhead + 1; a++) {
            blocks.put(local(deckR, deckY, a), RadiationContent.CONCRETE.get().defaultBlockState());
        }
        for (int s = 0; s < deckY; s++) {
            blocks.put(local(deckR, s + 1, centerAhead - 2 - (deckY - 1 - s)),
                    Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, forward));
        }
    }

    private void warm(BlockPos ctrlPos, CoolantType coolant, double rod, int steps) {
        if (level.getBlockEntity(ctrlPos) instanceof PlantReactorControllerBlockEntity core) {
            core.configure(coolant, rod, true);
            for (int i = 0; i < steps; i++) core.advance(0.25);
        }
    }

    private void signAt(BlockPos pos, Direction facing) {
        blocks.put(pos, Blocks.DARK_OAK_SIGN.defaultBlockState()
                .setValue(StandingSignBlock.ROTATION, RotationSegment.convertToSegment(facing)));
    }

    private void label(BlockPos pos, Component first, Component second) {
        if (level.getBlockEntity(pos) instanceof SignBlockEntity sign) {
            var text = new SignText().setColor(DyeColor.WHITE).setHasGlowingText(true)
                    .setMessage(1, first).setMessage(2, second);
            sign.setText(text, true);
            sign.setText(text, false);
            sign.setWaxed(true);
        }
    }

    private void fillStarterChest(BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            chest.setItem(0, GuideContent.NOTEBOOK.toStack());
            chest.setItem(1, RadiationContent.GEIGER.toStack());
            chest.setItem(2, RadiationContent.DOSIMETER.toStack());
            chest.setItem(3, RadiationContent.HOOD.toStack());
            chest.setItem(4, RadiationContent.COAT.toStack());
            chest.setItem(5, RadiationContent.PANTS.toStack());
            chest.setItem(6, RadiationContent.SHOES.toStack());
            chest.setItem(7, HYDROGEN_CELL.toStack(4));
            chest.setItem(8, PROCESS_HEAT_REFORMER.toStack());
            chest.setItem(9, COOLANT_HEATER.toStack());
            chest.setItem(10, ONLINE_REFUEL_MACHINE.toStack());
        }
    }

    private boolean place() {
        for (var pos : blocks.keySet()) {
            if (!validEmpty(pos)) {
                source.sendFailure(Component.translatable("command.nucleolab.blocked", pos.getX(), pos.getY(), pos.getZ()));
                return false;
            }
        }
        for (var pos : reservedAir) {
            if (!blocks.containsKey(pos) && !validEmpty(pos)) {
                source.sendFailure(Component.translatable("command.nucleolab.blocked", pos.getX(), pos.getY(), pos.getZ()));
                return false;
            }
        }
        if(plants!=null)return PlannedPlacement.place(source,level,blocks);
        return PlannedPlacement.replaceable(source,level,blocks);
    }

    private boolean validEmpty(BlockPos pos) {
        if (!level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos)
                || !level.isLoaded(pos) || !level.mayInteract(player, pos)) return false;
        var old = level.getBlockState(pos);
        if (!old.canBeReplaced() || !old.getFluidState().isEmpty() || old.hasBlockEntity()) return false;
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(pos), e -> !e.isSpectator()).isEmpty();
    }
}
