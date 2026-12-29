package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.detector.DetectorProbeComponent;
import com.nucleolab.detector.DetectorProbeItem;
import com.nucleolab.detector.HpgeCryostatBlock;
import com.nucleolab.detector.HpgeCryostatBlockEntity;
import com.nucleolab.detector.SemiconductorDetectorComponent;
import com.nucleolab.detector.SemiconductorDetectorItem;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.ic.AreaRadiationMonitorBlockEntity;
import com.nucleolab.ic.AutoCrdmControllerBlockEntity;
import com.nucleolab.ic.ControlRoomConsoleBlockEntity;
import com.nucleolab.ic.NeutronDetectorBenchBlockEntity;
import com.nucleolab.ic.NimCrateBlockEntity;
import com.nucleolab.ic.RpsVotingCabinetBlockEntity;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.PhotodetectorType;
import com.nucleolab.physics.ic.NeutronDetectorSimulator.BonnerSphereSize;
import com.nucleolab.physics.ic.NimElectronicsSimulator.NimMode;
import com.nucleolab.physics.plant.CoolantType;
import com.nucleolab.plant.PlantReactorControllerBlock;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.plant.PlantTopologyScanner;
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

import static com.nucleolab.detector.DetectorContent.*;
import static com.nucleolab.ic.IcContent.*;
import static com.nucleolab.plant.PlantContent.*;

/**
 * Integrated Nuclear Control Room & Diagnostics Campus (/nucleolab ic_campus, 23x22x13):
 *  - Back-Center: Live warmed 7x11x7 Modular PWR with Pressurizer, Pump, Steam Generator & 5 CRDMs.
 *  - Center Desk: Main Control Room SCADA Console + RPS 2-of-3 Cabinet + Auto-CRDM PID + 2 Live ARM Beacons
 *    (CVD Diamond surviving vs Silicon PIN damaged in harsh 260 uSv/h field, driving live Redstone Lamps!).
 *  - Left Wing: Neutron Diagnostics & Au-198 Activation Bay (2 Neutron Benches + 3x3x4 77 K HPGe Cryostat).
 *  - Right Wing: 3-Station NIM Nuclear Electronics Lab (Shaping Amp tau, PET 511 keV LYSO, Cosmic Muon Veto).
 * Grants ZERO free discoveries on build — players earn Exp 43-46 by operating the live instruments!
 */
public final class IcCampusBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private IcCampusBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = PlannedPlacement.forward(player);
        this.right = forward.getClockWise();
        this.origin = PlannedPlacement.origin(player);
    }

    private PlantCampus plants;
    static int full(CommandSourceStack source,PlantCampus plants) throws CommandSyntaxException {
        var builder=new IcCampusBuilder(source);
        builder.plants=plants;
        return builder.buildCampus();
    }

    static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new IcCampusBuilder(source).buildCampus();
    }

    private BlockPos at(int rx, int dy, int rz) {
        return origin.relative(right, rx).above(dy).relative(forward, rz);
    }

    private void put(int rx, int dy, int rz, BlockState state) {
        blocks.put(at(rx, dy, rz), state);
    }

    private int buildCampus() {
        var blocked = checkClearance(-11, 11, 0, 12, 1, 22);
        if (blocked != null) {
            source.sendFailure(Component.translatable("command.nucleolab.blocked",
                    blocked.getX(), blocked.getY(), blocked.getZ()));
            return 0;
        }

        Direction front = forward.getOpposite();
        var concrete = RadiationContent.CONCRETE.get().defaultBlockState();
        var trim = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        var lamp = Blocks.SEA_LANTERN.defaultBlockState();

        // 1. Illuminated Concrete Campus Floor (23x22)
        for (int rx = -11; rx <= 11; rx++) {
            for (int rz = 1; rz <= 22; rz++) {
                if(plants!=null&&Math.hypot(rx/11.75,(rz-7.)/8.25)>1.08&&Math.abs(rx)>4)continue;
                boolean border = Math.abs(rx) == 11 || rz == 1 || rz == 22;
                boolean light = !border && (rx == -6 || rx == 0 || rx == 6) && (rz == 4 || rz == 9 || rz == 14 || rz == 19);
                put(rx, 0, rz, border ? trim : light ? lamp : concrete);
            }
        }

        // Low Lead-Glass observation barrier separating Control Room Desk from Reactor Vault
        for (int rx = -3; rx <= 3; rx++) {
            put(rx, 1, 12, RadiationContent.LEAD_GLASS.get().defaultBlockState());
            put(rx, 2, 12, RadiationContent.LEAD_GLASS.get().defaultBlockState());
        }

        // 2. Back-Center Live 7x11x7 Modular PWR + Primary Loop (Pump, Pressurizer, Steam Generator)
        BlockPos ctrlPos=plants==null?at(0,2,14):plants.panel(VesselGallery.Exhibit.PWR);
        if(plants==null) {
            int w = 7, height = 11;
            for (int y = 0; y < height; y++) {
                for (int z = 0; z < w; z++) {
                    for (int x = 0; x < w; x++) {
                        var pos = PlantTopologyScanner.vesselAt(ctrlPos, front, w, x, y, z);
                        boolean onWall = x == 0 || x == w - 1 || z == 0 || z == w - 1;
                        if (y == 0 || y == height - 1) {
                            blocks.put(pos, VESSEL_HULL.get().defaultBlockState());
                        } else if (onWall) {
                            if (pos.equals(ctrlPos)) {
                                blocks.put(pos, REACTOR_CONTROLLER.get().defaultBlockState()
                                        .setValue(PlantReactorControllerBlock.FACING, front));
                            } else if (x == w - 1 && z == w / 2 && y == 2) {
                                blocks.put(pos, COOLANT_PORT.get().defaultBlockState());
                            } else if (y >= 3 && y <= height - 3 && (x >= 2 && x <= w - 3 || z >= 2 && z <= w - 3)) {
                                blocks.put(pos, VESSEL_WINDOW.get().defaultBlockState());
                            } else {
                                blocks.put(pos, VESSEL_HULL.get().defaultBlockState());
                            }
                        } else {
                            blocks.put(pos, ((x + z) % 2 == 0 ? FUEL_LEU : MOD_WATER).get().defaultBlockState());
                        }
                    }
                }
            }
            int c = w / 2;
            for (int[] off : new int[][]{{0, 0}, {-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
                blocks.put(PlantTopologyScanner.vesselAt(ctrlPos, front, w, c + off[0], height, c + off[1]),
                        CRDM_DRIVE.get().defaultBlockState());
            }
            blocks.put(PlantTopologyScanner.vesselAt(ctrlPos, front, w, w, 2, c), COOLANT_PIPE.get().defaultBlockState());
            blocks.put(PlantTopologyScanner.vesselAt(ctrlPos, front, w, w + 1, 2, c), COOLANT_PUMP.get().defaultBlockState());
            blocks.put(PlantTopologyScanner.vesselAt(ctrlPos, front, w, w + 2, 2, c), COOLANT_PIPE.get().defaultBlockState());
            blocks.put(PlantTopologyScanner.vesselAt(ctrlPos, front, w, w + 2, 2, c - 1), PRESSURIZER.get().defaultBlockState());
            blocks.put(PlantTopologyScanner.vesselAt(ctrlPos, front, w, w + 3, 2, c), STEAM_GENERATOR.get().defaultBlockState());

        }

        // 3. Center Main Control Room Desk (RPS 2-of-3, Auto-CRDM PID, SCADA Console, 2 ARM Beacons + Lamps)
        put(-2, 1, 7, RPS_VOTING_CABINET.get().defaultBlockState());
        put(0, 1, 7, AUTO_CRDM_CONTROLLER.get().defaultBlockState());
        put(2, 1, 7, CONTROL_ROOM_CONSOLE.get().defaultBlockState());
        put(-2, 1, 10, AREA_RADIATION_MONITOR.get().defaultBlockState());
        put(-3, 1, 10, Blocks.REDSTONE_LAMP.defaultBlockState());
        put(2, 1, 10, AREA_RADIATION_MONITOR.get().defaultBlockState());
        put(3, 1, 10, Blocks.REDSTONE_LAMP.defaultBlockState());
        put(0, 1, 5, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(-2, 1, 5, signState());
        put(2, 1, 5, signState());

        // 4. Left Wing: Neutron Diagnostics, Bonner Spheres, Au-197 Activation & 3x3x4 77 K HPGe Cryostat
        put(-9, 1, 6, NEUTRON_DETECTOR_BENCH.get().defaultBlockState());
        put(-7, 1, 6, NEUTRON_DETECTOR_BENCH.get().defaultBlockState());
        put(-5, 1, 6, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(-8, 1, 4, signState());
        planHpgeCryostat(-9, 10, front);

        // 5. Right Wing: 3-Station Modular NIM Nuclear Electronics Lab (Shaping, PET 511 keV, Cosmic Veto)
        for(int i=1;i<=3;i++)
            put(7,1,3+3*i,NIM_ELECTRONICS_CRATE.get().defaultBlockState()
                    .setValue(com.nucleolab.machine.LabFixtures.FRONT,right.getOpposite())
                    .setValue(com.nucleolab.machine.LabFixtures.HEAD,i));
        put(9, 1, 9, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(7, 1, 4, signState());

        // Commit all planned blocks atomically
        if(plants==null)CampusDesign.decorate(CampusDesign.Site.CONTROL,blocks,origin,forward);
        else DispatchRoom.draw(false,blocks,origin,forward);
        if(plants!=null) {
            blocks.keySet().removeIf(p->p.subtract(origin).get(forward.getAxis())*forward.getAxisDirection().getStep()>14);
            if(!plants.place(source))return 0;
        }
        if(!PlannedPlacement.place(source,level,blocks))return 0;
        return PlannedPlacement.finish(() -> {

            // 6. Initialize Live Operating PWR (clean warmed state, zero free discoveries!)
            if (plants==null && level.getBlockEntity(ctrlPos) instanceof PlantReactorControllerBlockEntity pwr) {
                pwr.configure(CoolantType.PRESSURIZED_WATER, 0.25, true);
                for (int i = 0; i < 60; i++) pwr.advance(0.25);
            }

            // 7. Wire Control Room RPS 2-of-3, Auto-CRDM PID, ARMs, and SCADA Console directly to the live PWR!
            if (level.getBlockEntity(at(-2, 1, 7)) instanceof RpsVotingCabinetBlockEntity rps) {
                rps.inventory().setStackInSlot(0, FISSION_CHAMBER_PROBE.toStack());
                rps.inventory().setStackInSlot(1, FISSION_CHAMBER_PROBE.toStack());
                rps.inventory().setStackInSlot(2, FISSION_CHAMBER_PROBE.toStack());
                rps.bindIcSource(ctrlPos, "reactor");
                rps.setTripSetpointMW(500);
            }
            if (level.getBlockEntity(at(0, 1, 7)) instanceof AutoCrdmControllerBlockEntity pid) {
                pid.inventory().setStackInSlot(0, FISSION_CHAMBER_PROBE.toStack());
                pid.bindIcSource(ctrlPos, "reactor");
                pid.configure(true, 160);
            }
            if (level.getBlockEntity(at(-2, 1, 10)) instanceof AreaRadiationMonitorBlockEntity armDia) {
                armDia.inventory().setStackInSlot(0, SemiconductorDetectorItem.of(
                        SemiconductorDetectorComponent.ideal(DetectorArchetype.CVD_DIAMOND, true)));
                armDia.configure(25, plants==null);
            }
            if (level.getBlockEntity(at(2, 1, 10)) instanceof AreaRadiationMonitorBlockEntity armSi) {
                armSi.inventory().setStackInSlot(0, SemiconductorDetectorItem.of(
                        SemiconductorDetectorComponent.ideal(DetectorArchetype.SI_PIN, true)));
                armSi.configure(25, plants==null);
            }
            if (level.getBlockEntity(at(2, 1, 7)) instanceof ControlRoomConsoleBlockEntity scada) {
                scada.autoWireRoom();
                scada.bindIcSource(ctrlPos,"reactor");
                scada.inventory().setStackInSlot(0, SPECTRUM_DATA_CARD.toStack(4));
            }

            // 8. Initialize Left Wing: Neutron Benches & 77 K HPGe Cryostat
            if (level.getBlockEntity(at(-9, 1, 6)) instanceof NeutronDetectorBenchBlockEntity nb1) {
                nb1.inventory().setStackInSlot(0, HE3_NEUTRON_TUBE.toStack());
                nb1.inventory().setStackInSlot(1, BONNER_SPHERE_PE.toStack());
                nb1.inventory().setStackInSlot(2, SPECTRUM_DATA_CARD.toStack(4));
                nb1.configure(2, BonnerSphereSize.PE_5IN, 6);
            }
            if (level.getBlockEntity(at(-7, 1, 6)) instanceof NeutronDetectorBenchBlockEntity nb2) {
                nb2.inventory().setStackInSlot(0, GOLD_ACTIVATION_FOIL.toStack(4));
                nb2.configure(1, BonnerSphereSize.BARE_0IN, 6);
            }
            if (level.getBlockEntity(at(-9, 1, 10)) instanceof HpgeCryostatBlockEntity hpge) {
                hpge.inspect();
                hpge.primeCryo77K(3000, true);
                hpge.inventory().setStackInSlot(2, SPECTRUM_DATA_CARD.toStack(4));
            }

            // 9. Initialize Right Wing: 3 NIM Nuclear Electronics Stations
            if (level.getBlockEntity(at(7, 1, 6)) instanceof NimCrateBlockEntity nim1) {
                nim1.inventory().setStackInSlot(0, NIM_HV_MODULE.toStack());
                nim1.inventory().setStackInSlot(1, NIM_SHAPING_AMP_MODULE.toStack());
                nim1.inventory().setStackInSlot(3, DetectorProbeItem.of(DetectorProbeComponent.ideal(
                        DetectorArchetype.NAI_TL, PhotodetectorType.PMT_BIALKALI, true)));
                nim1.configure(NimMode.SHAPING_SINGLE, 900, 3.0, 6, false);
            }
            if (level.getBlockEntity(at(7, 1, 9)) instanceof NimCrateBlockEntity nim2) {
                nim2.inventory().setStackInSlot(0, NIM_HV_MODULE.toStack());
                nim2.inventory().setStackInSlot(1, NIM_SHAPING_AMP_MODULE.toStack());
                nim2.inventory().setStackInSlot(2, NIM_COINCIDENCE_MODULE.toStack());
                nim2.inventory().setStackInSlot(3, DetectorProbeItem.of(DetectorProbeComponent.ideal(
                        DetectorArchetype.LYSO_CE, PhotodetectorType.SIPM_ARRAY, true)));
                nim2.inventory().setStackInSlot(4, DetectorProbeItem.of(DetectorProbeComponent.ideal(
                        DetectorArchetype.LYSO_CE, PhotodetectorType.SIPM_ARRAY, true)));
                nim2.inventory().setStackInSlot(5, SampleContent.sample("f18"));
                nim2.configure(NimMode.PET_COINCIDENCE, 900, 2.0, 4, true);
            }
            if (level.getBlockEntity(at(7, 1, 12)) instanceof NimCrateBlockEntity nim3) {
                nim3.inventory().setStackInSlot(0, NIM_HV_MODULE.toStack());
                nim3.inventory().setStackInSlot(1, NIM_SHAPING_AMP_MODULE.toStack());
                nim3.inventory().setStackInSlot(2, NIM_COINCIDENCE_MODULE.toStack());
                nim3.inventory().setStackInSlot(3, HPGE_CRYSTAL_CORE.toStack());
                nim3.inventory().setStackInSlot(4, DetectorProbeItem.of(DetectorProbeComponent.ideal(
                        DetectorArchetype.PLASTIC_SCINTILLATOR, PhotodetectorType.PMT_BIALKALI, true)));
                nim3.configure(NimMode.COSMIC_VETO, 900, 3.0, 20, false);
            }

            // 10. Stock Supply Barrels & Glowing Bilingual Signs
            fillBarrel(at(0, 1, 5), IC_SIGNAL_CABLE.toStack(), IC_SIGNAL_CABLE.toStack(), SPECTRUM_DATA_CARD.toStack(8),
                    FISSION_CHAMBER_PROBE.toStack(2), GuideContent.NOTEBOOK.toStack());
            fillBarrel(at(-5, 1, 6), HE3_NEUTRON_TUBE.toStack(), BF3_NEUTRON_TUBE.toStack(),
                    FISSION_CHAMBER_PROBE.toStack(), CLYC_PSD_PROBE.toStack(),
                    GOLD_ACTIVATION_FOIL.toStack(8), BONNER_SPHERE_PE.toStack(2));
            fillBarrel(at(9, 1, 9), NIM_HV_MODULE.toStack(), NIM_SHAPING_AMP_MODULE.toStack(),
                    NIM_COINCIDENCE_MODULE.toStack(), SampleContent.sample("f18"), SampleContent.sample("na22"),
                    DetectorProbeItem.of(DetectorProbeComponent.ideal(
                            DetectorArchetype.CSI_TL, PhotodetectorType.SIPM_ARRAY, true)));

            writeSign(at(-2, 1, 5), plants==null?"Control room":"PWR control", "RPS 2/3 + PID", "主控室安全仪控",
                    plants==null?"三取二与闭环棒控":"后方汽轮机厅");
            writeSign(at(2, 1, 5), "SCADA + ARM", plants==null?"CVD vs Si":"Live field", "集成大屏与报警站", plants==null?"金刚石抗辐照对比":"现场实时剂量率");
            writeSign(at(-8, 1, 4), "Neutron + HPGe", plants==null?"Bonner · Au":"Hall feed", "中子探测与金活化", plants==null?"送至低温高纯锗":"先在中子厅测量");
            writeSign(at(7, 1, 4), "NIM ELECTRONICS", "Shaping·PET·Veto", "NIM 核电子学实验", "成形·511符合·反符合");

            source.sendSuccess(() -> Component.translatable("command.nucleolab.ic_campus",
                    ctrlPos.getX(), ctrlPos.getY(), ctrlPos.getZ()), false);
            return 1;
        });
    }

    private void planHpgeCryostat(int cx, int cz, Direction front) {
        for (int dy = 1; dy <= 4; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = 0; dz <= 2; dz++) {
                    if (dy == 1 && dx == 0 && dz == 0) {
                        put(cx + dx, dy, cz + dz, HPGE_CRYOSTAT.get().defaultBlockState()
                                .setValue(HpgeCryostatBlock.FACING, front));
                    } else if (dx == 0 && dz == 1 && dy == 1) {
                        put(cx + dx, dy, cz + dz, LN2_DEWAR_TANK.get().defaultBlockState());
                    } else if (dx == 0 && dz == 1 && dy == 2) {
                        put(cx + dx, dy, cz + dz, HPGE_DETECTOR_HEAD.get().defaultBlockState());
                    } else if (dx == 0 && dz == 1 && dy == 3) {
                        put(cx + dx, dy, cz + dz, Blocks.AIR.defaultBlockState());
                    } else if ((dy == 2 || dy == 3) && dx == 0 && dz == 0) {
                        put(cx + dx, dy, cz + dz, RadiationContent.LEAD_GLASS.get().defaultBlockState());
                    } else {
                        put(cx + dx, dy, cz + dz, MCA_LEAD_CASTLE.get().defaultBlockState());
                    }
                }
            }
        }
    }

    private BlockPos checkClearance(int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        int bx0 = Integer.MAX_VALUE, by0 = Integer.MAX_VALUE, bz0 = Integer.MAX_VALUE;
        int bx1 = Integer.MIN_VALUE, by1 = Integer.MIN_VALUE, bz1 = Integer.MIN_VALUE;
        for (int rx = minX; rx <= maxX; rx++) {
            for (int dy = minY; dy <= maxY; dy++) {
                for (int rz = minZ; rz <= maxZ; rz++) {
                    BlockPos p = at(rx, dy, rz);
                    bx0 = Math.min(bx0, p.getX()); by0 = Math.min(by0, p.getY()); bz0 = Math.min(bz0, p.getZ());
                    bx1 = Math.max(bx1, p.getX()); by1 = Math.max(by1, p.getY()); bz1 = Math.max(bz1, p.getZ());
                    if (!level.isLoaded(p) || !level.isInWorldBounds(p) || !level.getBlockState(p).isAir()) {
                        return p;
                    }
                }
            }
        }
        var box = new AABB(bx0, by0, bz0, bx1 + 1, by1 + 1, bz1 + 1);
        var blocker = level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player);
        return blocker.isEmpty() ? null : blocker.get(0).blockPosition();
    }

    private void fillBarrel(BlockPos pos, ItemStack... items) {
        if (level.getBlockEntity(pos) instanceof BarrelBlockEntity barrel) {
            for (int i = 0; i < items.length && i < barrel.getContainerSize(); i++) {
                barrel.setItem(i, items[i]);
            }
            barrel.setChanged();
        }
    }

    private BlockState signState() {
        int rot = RotationSegment.convertToSegment(forward.getOpposite());
        return Blocks.OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, rot);
    }

    private void writeSign(BlockPos pos, String l0, String l1, String l2, String l3) {
        if (level.getBlockEntity(pos) instanceof SignBlockEntity sign) {
            SignText text = new SignText()
                    .setColor(DyeColor.WHITE).setHasGlowingText(true)
                    .setMessage(0, Component.literal(l0))
                    .setMessage(1, Component.literal(l1))
                    .setMessage(2, Component.literal(l2))
                    .setMessage(3, Component.literal(l3));
            sign.setText(text, true);
            sign.setChanged();
        }
    }
}
