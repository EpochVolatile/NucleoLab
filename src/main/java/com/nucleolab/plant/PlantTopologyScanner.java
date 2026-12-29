package com.nucleolab.plant;

import com.nucleolab.physics.plant.CoolantType;
import com.nucleolab.physics.plant.FuelRoute;
import com.nucleolab.physics.plant.LoopTopology;
import com.nucleolab.physics.plant.ModeratorType;
import com.nucleolab.physics.plant.PlantAssemblySpec;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.plant.PlantContent.*;

/**
 * Scans monumental Steve-scale reactor vessels (5x7x5 up to 13x17x13, flagship 7x11x7),
 * roof CRDM drives, connected coolant pipe networks, pumps, pressurizers, steam generators,
 * intermediate sodium heat exchangers, MSR freeze plugs + drain halls, and (in WP-17)
 * giant turbines & cooling towers.
 */
public final class PlantTopologyScanner {
    private static final int MAX_PIPE_SCAN = 640;

    public record ScanResult(
            PlantAssemblySpec spec,
            BlockPos vesselCenter,
            int vesselWidth,
            int vesselHeight,
            List<BlockPos> crdms,
            Map<BlockPos, Direction> primaryPipes,
            Map<BlockPos, Direction> secondaryPipes,
            List<BlockPos> pumps,
            List<BlockPos> pressurizers,
            List<BlockPos> freezePlugs,
            BlockPos turbineController,
            BlockPos coolingTowerBasin,
            List<BlockPos> reformers,
            List<BlockPos> refuelers
    ) {}

    private BlockPos waiting;

    // Per-inspection only. A partial walk is never published as a broken circuit.
    BlockPos waiting() { return waiting; }

    private boolean available(ServerLevel level, BlockPos pos) {
        if (level.isLoaded(pos)) return true;
        if (waiting==null) waiting=pos.immutable();
        return false;
    }

    public static BlockPos vesselAt(BlockPos controller, Direction front, int width, int x, int y, int z) {
        int half = width / 2;
        return controller.relative(front.getCounterClockWise(), x - half)
                .above(y - 1)
                .relative(front.getOpposite(), z);
    }

    public static ScanResult inspect(ServerLevel level, BlockPos controller, Direction front, CoolantType selectedCoolant) {
        return new PlantTopologyScanner().scan(level,controller,front,selectedCoolant);
    }

    ScanResult scan(ServerLevel level,BlockPos controller,Direction front,CoolantType selectedCoolant) {
        int width = detectWidth(level, controller, front);
        int height = width > 0 ? detectHeight(level, controller, front, width) : 0;
        if (width < 5 || height < 7) {
            return invalid(controller, selectedCoolant);
        }

        var ports = new ArrayList<BlockPos>();
        var crdms = new ArrayList<BlockPos>();
        var freezePlugs = new ArrayList<BlockPos>();
        var refuelers = new ArrayList<BlockPos>();
        int leu = 0, mox = 0, salt = 0, natU = 0, triso = 0, naval = 0, blankets = 0;
        int waterMod = 0, heavyWaterMod = 0, graphiteMod = 0;
        int internalSg = 0, internalPz = 0;
        boolean sealed = true;

        for (int y = 0; y < height; y++) {
            for (int z = 0; z < width; z++) {
                for (int x = 0; x < width; x++) {
                    var pos = vesselAt(controller, front, width, x, y, z);
                    if (!available(level,pos)) return invalid(controller, selectedCoolant);
                    var st = level.getBlockState(pos);
                    boolean onWall = x == 0 || x == width - 1 || z == 0 || z == width - 1;
                    boolean onBottom = y == 0;
                    boolean onTop = y == height - 1;

                    if (onBottom) {
                        boolean centerFloor = Math.abs(x - width / 2) <= 1 && Math.abs(z - width / 2) <= 1;
                        if (st.is(FREEZE_PLUG.get()) && centerFloor) {
                            freezePlugs.add(pos);
                        } else if (!isShell(st)) {
                            sealed = false;
                        }
                    } else if (onTop) {
                        if (!isShell(st) && !st.is(COOLANT_PORT.get())) sealed = false;
                        if (st.is(COOLANT_PORT.get())) ports.add(pos);
                    } else if (onWall) {
                        if (pos.equals(controller)) continue;
                        if (st.is(COOLANT_PORT.get())) ports.add(pos);
                        else if (st.is(ONLINE_REFUEL_MACHINE.get())) refuelers.add(pos);
                        else if (!isShell(st)) sealed = false;
                    } else {
                        if (st.is(FUEL_LEU.get())) leu++;
                        else if (st.is(FUEL_MOX.get())) mox++;
                        else if (st.is(FUEL_THORIUM_SALT.get())) salt++;
                        else if (st.is(FUEL_NATURAL_U.get())) natU++;
                        else if (st.is(FUEL_TRISO.get())) triso++;
                        else if (st.is(FUEL_NAVAL_COMPACT.get())) naval++;
                        else if (st.is(FERTILE_BLANKET.get())) blankets++;
                        else if (st.is(MOD_HEAVY_WATER.get())) heavyWaterMod++;
                        else if (st.is(MOD_WATER.get()) || st.is(Blocks.WATER)) waterMod++;
                        else if (st.is(MOD_GRAPHITE.get())) graphiteMod++;
                        else if (st.is(STEAM_GENERATOR.get())) internalSg++;
                        else if (st.is(PRESSURIZER.get())) internalPz++;
                    }
                }
            }
        }

        // Scan roof CRDM drive columns & optional roof-mounted online refuelers standing at y == height
        for (int z = 1; z < width - 1; z++) {
            for (int x = 1; x < width - 1; x++) {
                var roofTop = vesselAt(controller, front, width, x, height, z);
                if (!available(level,roofTop)) continue;
                var rst = level.getBlockState(roofTop);
                if (rst.is(CRDM_DRIVE.get())) crdms.add(roofTop);
                else if (rst.is(ONLINE_REFUEL_MACHINE.get())) refuelers.add(roofTop);
            }
        }

        // Check underground MSR drain hall below freeze plugs
        boolean hasDrainTank = false;
        if (!freezePlugs.isEmpty()) {
            var centerPlug = freezePlugs.get(0);
            int tankBlocks = 0;
            for (int dy = 1; dy <= 5; dy++) {
                for (int dx = -3; dx <= 3; dx++) {
                    for (int dz = -3; dz <= 3; dz++) {
                        var p = centerPlug.offset(dx, -dy, dz);
                        if (available(level,p) && level.getBlockState(p).is(SALT_DRAIN_TANK.get())) tankBlocks++;
                    }
                }
            }
            hasDrainTank = tankBlocks >= 12;
        }

        // Integral SMR embeds helical steam generator & pressurizer dome inside a tall slender 5x11+ vessel
        boolean hasIntegralModule = width == 5 && height >= 11 && internalSg >= 1 && internalPz >= 1;

        // Convert vertical column block counts into effective fuel/moderator column counts
        int interiorHeight = hasIntegralModule ? Math.max(1, height - 6) : Math.max(1, height - 2);
        int fuelBlocks = leu + mox + salt + natU + triso + naval;
        int fuelCols = Math.max(fuelBlocks > 0 ? 1 : 0, (int) Math.round((double) fuelBlocks / interiorHeight));
        int blanketCols = blankets > 0 ? Math.max(1, (int) Math.round((double) blankets / interiorHeight)) : 0;
        int modBlocks = waterMod + heavyWaterMod + graphiteMod;
        int modCols = modBlocks > 0 ? Math.max(1, (int) Math.round((double) modBlocks / interiorHeight)) : 0;

        FuelRoute fuelRoute = pickFuelRoute(leu, mox, salt, natU, triso, naval);
        ModeratorType modType = heavyWaterMod >= graphiteMod && heavyWaterMod >= waterMod && heavyWaterMod > 0 ? ModeratorType.HEAVY_WATER
                : graphiteMod >= waterMod && graphiteMod > 0 ? ModeratorType.GRAPHITE
                : waterMod > 0 ? ModeratorType.LIGHT_WATER
                : ModeratorType.NONE;

        var center = vesselAt(controller, front, width, width / 2, height / 2, width / 2);
        return loops(level, center, width, height, sealed, selectedCoolant, fuelCols, modCols, blanketCols,
                modType, fuelRoute, ports, crdms, freezePlugs, refuelers, hasDrainTank, hasIntegralModule, false);
    }

    // Both free-form vessels and named scale models must discover their physical network.
    ScanResult loops(ServerLevel level, BlockPos center, int width, int height, boolean sealed,
                            CoolantType selectedCoolant, int fuelCols, int modCols, int blanketCols,
                            ModeratorType modType, FuelRoute fuelRoute, List<BlockPos> ports,
                            List<BlockPos> crdms, List<BlockPos> freezePlugs, List<BlockPos> refuelers,
                            boolean hasDrainTank, boolean hasIntegralModule, boolean inlineUnits) {
        // BFS from vessel coolant ports to discover primary & secondary loops
        var primaryPipes = new HashMap<BlockPos, Direction>();
        var secondaryPipes = new HashMap<BlockPos, Direction>();
        var pumps = new ArrayList<BlockPos>();
        var pressurizers = new ArrayList<BlockPos>();
        var reformers = new ArrayList<BlockPos>();
        boolean hasSteamGen = false;
        boolean hasIhx = false;
        boolean hasHeater = false;
        boolean sodiumWaterHazard = false;
        BlockPos turbinePos = null;
        BlockPos towerPos = null;

        var visitedPrimary = new HashSet<BlockPos>();
        var queue = new ArrayDeque<BlockPos>();
        var secondarySeeds = new ArrayList<BlockPos>();
        for (var port : ports) {
            visitedPrimary.add(port);
            queue.add(port);
        }

        while (!queue.isEmpty() && visitedPrimary.size() < MAX_PIPE_SCAN) {
            var cur = queue.poll();
            for (var dir : Direction.values()) {
                var next = cur.relative(dir);
                if (visitedPrimary.contains(next) || !available(level,next)) continue;
                var st = level.getBlockState(next);
                if (st.is(COOLANT_PIPE.get())) {
                    visitedPrimary.add(next);
                    primaryPipes.put(next, dir);
                    queue.add(next);
                } else if (st.is(COOLANT_PUMP.get())) {
                    visitedPrimary.add(next);
                    pumps.add(next);
                    queue.add(next);
                } else if (st.is(PRESSURIZER.get())) {
                    visitedPrimary.add(next);
                    pressurizers.add(next);
                    queue.add(next);
                } else if (st.is(PROCESS_HEAT_REFORMER.get())) {
                    visitedPrimary.add(next);
                    reformers.add(next);
                    queue.add(next);
                } else if (st.is(COOLANT_HEATER.get())) {
                    visitedPrimary.add(next);
                    hasHeater = true;
                    queue.add(next);
                } else if (st.is(INTERMEDIATE_HX.get())) {
                    visitedPrimary.add(next);
                    hasIhx = true;
                    if (inlineUnits) secondarySeeds.add(next);
                    else collectUnitPorts(level, next, secondarySeeds, visitedPrimary);
                } else if (st.is(STEAM_GENERATOR.get())) {
                    visitedPrimary.add(next);
                    hasSteamGen = true;
                    if (selectedCoolant.reactsViolentlyWithWater) sodiumWaterHazard = true;
                    if (inlineUnits) secondarySeeds.add(next);
                    else collectUnitPorts(level, next, secondarySeeds, visitedPrimary);
                } else if (isTurbineHook(st)) {
                    visitedPrimary.add(next);
                    turbinePos = next;
                    if (selectedCoolant.reactsViolentlyWithWater) sodiumWaterHazard = true;
                } else if (isTowerHook(st)) {
                    visitedPrimary.add(next);
                    towerPos = next;
                }
            }
        }

        // Walk secondary loop from IHX / Steam Generator outward to find SG (after IHX), Turbine, and Cooling Tower
        var visitedSec = new HashSet<BlockPos>(visitedPrimary);
        var secQueue = new ArrayDeque<BlockPos>();
        for (var seed : secondarySeeds) {
            visitedSec.add(seed);
            secQueue.add(seed);
        }
        while (!secQueue.isEmpty() && visitedSec.size() < MAX_PIPE_SCAN * 2) {
            var cur = secQueue.poll();
            for (var dir : Direction.values()) {
                var next = cur.relative(dir);
                if (visitedSec.contains(next) || !available(level,next)) continue;
                var st = level.getBlockState(next);
                if (st.is(COOLANT_PIPE.get())) {
                    visitedSec.add(next);
                    secondaryPipes.put(next, dir);
                    secQueue.add(next);
                } else if (st.is(COOLANT_PUMP.get())) {
                    visitedSec.add(next);
                    pumps.add(next);
                    secQueue.add(next);
                } else if (st.is(PROCESS_HEAT_REFORMER.get())) {
                    visitedSec.add(next);
                    reformers.add(next);
                    secQueue.add(next);
                } else if (st.is(STEAM_GENERATOR.get())) {
                    visitedSec.add(next);
                    hasSteamGen = true;
                    if (inlineUnits) secQueue.add(next);
                    else collectUnitPorts(level, next, secQueue, visitedSec);
                } else if (isTurbineHook(st)) {
                    visitedSec.add(next);
                    turbinePos = next;
                    collectTurbineExhaust(level, next, secQueue, visitedSec);
                } else if (isTowerHook(st)) {
                    visitedSec.add(next);
                    towerPos = next;
                }
            }
        }

        // Also follow exhaust pipes from a direct-cycle BWR turbine to a cooling tower
        if (turbinePos != null && towerPos == null) {
            var exhaustQueue = new ArrayDeque<BlockPos>();
            var visitedEx = new HashSet<BlockPos>(visitedSec);
            collectTurbineExhaust(level, turbinePos, exhaustQueue, visitedEx);
            while (!exhaustQueue.isEmpty() && visitedEx.size() < MAX_PIPE_SCAN * 3) {
                var cur = exhaustQueue.poll();
                for (var dir : Direction.values()) {
                    var next = cur.relative(dir);
                    if (visitedEx.contains(next) || !available(level,next)) continue;
                    var st = level.getBlockState(next);
                    if (st.is(COOLANT_PIPE.get())) {
                        visitedEx.add(next);
                        secondaryPipes.put(next, dir);
                        exhaustQueue.add(next);
                    } else if (isTowerHook(st)) {
                        visitedEx.add(next);
                        towerPos = next;
                    }
                }
            }
        }

        LoopTopology topology = !freezePlugs.isEmpty() ? LoopTopology.SALT_DRAIN_LOOP
                : hasIntegralModule ? LoopTopology.INTEGRAL_PASSIVE
                : hasIhx ? LoopTopology.TRIPLE_INTERMEDIATE_LOOP
                : hasSteamGen ? LoopTopology.DUAL_STEAM_GENERATOR
                : turbinePos != null ? LoopTopology.DIRECT_SINGLE
                : LoopTopology.NONE;

        if(!inlineUnits && waiting==null && towerPos!=null)
            waiting=com.nucleolab.server.LoadedArea.missing(level,towerPos.offset(-9,0,-9),towerPos.offset(9,0,9));
        if(!inlineUnits && waiting==null && turbinePos!=null
                && level.getBlockEntity(turbinePos) instanceof GiantTurbineControllerBlockEntity turbine)
            waiting=GiantTurbineStructure.unavailable(level,turbinePos,turbine.front());
        int turbineStages = turbinePos != null ? turbineStagesAt(level, turbinePos) : 0;
        boolean validTurbine = turbinePos != null && turbineStages > 0;
        boolean validTower = towerPos != null && coolingTowerValidAt(level, towerPos);

        if (inlineUnits && selectedCoolant == CoolantType.SUPERCRITICAL_WATER && pumps.size() >= 2
                && pressurizers.isEmpty() && !hasSteamGen && validTurbine)
            topology = LoopTopology.SUPERCRITICAL_ONCE_THROUGH;

        if (inlineUnits && selectedCoolant == CoolantType.HELIUM_GAS && hasIhx && !hasSteamGen && validTurbine)
            topology = LoopTopology.INDIRECT_GAS_CYCLE;
        if (inlineUnits && selectedCoolant == CoolantType.BOILING_WATER && !validTurbine && validTower)
            topology = LoopTopology.ONCE_THROUGH_HEAT_SINK;
        var spec = new PlantAssemblySpec(
                sealed ? width : 0,
                sealed ? height : 0,
                fuelCols, modCols, blanketCols, crdms.size(),
                modType, selectedCoolant, fuelRoute, topology,
                !pressurizers.isEmpty() || hasIntegralModule,
                !pumps.isEmpty(),
                hasSteamGen || hasIntegralModule,
                hasIhx,
                !freezePlugs.isEmpty(), hasDrainTank,
                validTurbine, turbineStages, validTower, sodiumWaterHazard,
                !refuelers.isEmpty(), !reformers.isEmpty(), hasHeater, hasIntegralModule);
        return new ScanResult(spec, center, width, height, crdms, primaryPipes, secondaryPipes,
                pumps, pressurizers, freezePlugs, validTurbine ? turbinePos : null, validTower ? towerPos : null,
                List.copyOf(reformers), List.copyOf(refuelers));
    }

    private static FuelRoute pickFuelRoute(int leu, int mox, int salt, int natU, int triso, int naval) {
        int best = leu;
        FuelRoute route = FuelRoute.LEU_OXIDE;
        if (mox > best) { best = mox; route = FuelRoute.MOX_PLUTONIUM; }
        if (salt > best) { best = salt; route = FuelRoute.THORIUM_MOLTEN_SALT; }
        if (natU > best) { best = natU; route = FuelRoute.NATURAL_URANIUM; }
        if (triso > best) { best = triso; route = FuelRoute.TRISO_PEBBLE; }
        if (naval > best) { route = FuelRoute.HEU_COMPACT; }
        return route;
    }

    private void collectUnitPorts(ServerLevel level, BlockPos unitPos,
                                         java.util.Collection<BlockPos> out, HashSet<BlockPos> seen) {
        // Scan the local 5x11x5 tower footprint around unitPos for coolant_port blocks
        for (int dy = -2; dy <= 10; dy++) {
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    var p = unitPos.offset(dx, dy, dz);
                    if (!available(level,p)) continue;
                    var st = level.getBlockState(p);
                    if ((st.is(COOLANT_PORT.get()) || st.is(STEAM_GENERATOR.get()) || st.is(INTERMEDIATE_HX.get()))
                            && !seen.contains(p)) {
                        out.add(p);
                    }
                }
            }
        }
        out.add(unitPos);
    }

    // Extension hooks wired cleanly by WP-17 Giant Turbine & Hyperbolic Cooling Tower
    static boolean isTurbineHook(BlockState state) {
        return PlantPowerBridge.isTurbineController(state);
    }

    static boolean isTowerHook(BlockState state) {
        return PlantPowerBridge.isCondenserBasin(state);
    }

    static void collectTurbineExhaust(ServerLevel level, BlockPos turbinePos,
                                      ArrayDeque<BlockPos> out, HashSet<BlockPos> seen) {
        PlantPowerBridge.collectTurbineExhaust(level, turbinePos, out, seen);
    }

    static int turbineStagesAt(ServerLevel level, BlockPos turbinePos) {
        return PlantPowerBridge.turbineStages(level, turbinePos);
    }

    static boolean coolingTowerValidAt(ServerLevel level, BlockPos basinPos) {
        return PlantPowerBridge.coolingTowerValid(level, basinPos);
    }

    private int detectWidth(ServerLevel level, BlockPos controller, Direction front) {
        var right = front.getCounterClockWise();
        int leftSpan = 0, rightSpan = 0;
        for (int i = 1; i <= 6; i++) {
            if (isWallOrPort(level, controller.relative(right.getOpposite(), i))) leftSpan = i;
            else break;
        }
        for (int i = 1; i <= 6; i++) {
            if (isWallOrPort(level, controller.relative(right, i))) rightSpan = i;
            else break;
        }
        int half = Math.min(leftSpan, rightSpan);
        int width = half * 2 + 1;
        return (width >= 5 && width <= 13) ? width : 0;
    }

    private int detectHeight(ServerLevel level, BlockPos controller, Direction front, int width) {
        var corner = vesselAt(controller, front, width, 0, 0, 0);
        int h = 0;
        for (int y = 0; y < 17; y++) {
            var p = corner.above(y);
            if (available(level,p) && isShell(level.getBlockState(p))) h = y + 1;
            else break;
        }
        return h;
    }

    private boolean isWallOrPort(ServerLevel level, BlockPos pos) {
        if (!available(level,pos)) return false;
        var st = level.getBlockState(pos);
        return isShell(st) || st.is(COOLANT_PORT.get()) || st.is(ONLINE_REFUEL_MACHINE.get());
    }

    private static boolean isShell(BlockState st) {
        return st.is(VESSEL_HULL.get()) || st.is(VESSEL_WINDOW.get()) || st.is(REACTOR_CONTROLLER.get());
    }

    static ScanResult invalid(BlockPos controller, CoolantType coolant) {
        var spec = new PlantAssemblySpec(0, 0, 0, 0, 0, 0,
                ModeratorType.NONE, coolant, FuelRoute.LEU_OXIDE, LoopTopology.NONE,
                false, false, false, false, false, false, false, 0, false, false);
        return new ScanResult(spec, controller, 0, 0, List.of(), Map.of(), Map.of(),
                List.of(), List.of(), List.of(), null, null, List.of(), List.of());
    }
}
