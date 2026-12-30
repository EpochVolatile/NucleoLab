package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.machine.Vault;
import com.nucleolab.command.VesselGallery.Exhibit;
import com.nucleolab.physics.plant.CoolantType;
import com.nucleolab.plant.WorkingVessel;
import com.nucleolab.plant.CoolingTowerStructure;
import com.nucleolab.plant.GiantTurbineControllerBlock;
import com.nucleolab.plant.GiantTurbineStructure;
import com.nucleolab.plant.PlantReactorControllerBlock;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.plant.PlantTopologyScanner;
import com.nucleolab.power.PowerContent;
import com.nucleolab.radiation.RadiationContent;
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
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.AABB;

import static com.nucleolab.plant.PlantContent.*;

/**
 * Places four monumental, walkable, realistic Steve-scale nuclear power stations:
 * PWR, direct-cycle BWR, Thorium MSR (with underground 7x4x7 freeze-plug drain hall),
 * and Fast-Spectrum 3-loop SFR Breeder — each paired with a giant 5x5x15 rotating
 * turbine-generator and a true mathematical 15x21x15 hyperbolic cooling tower.
 */
final class PlantDemoBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final VesselGallery.Exhibit exhibit;
    static int gallery(CommandSourceStack source, VesselGallery.Exhibit type, boolean preview)
            throws CommandSyntaxException {
        return new PlantDemoBuilder(source,type).referencePlant(preview,false);
    }

    static int upgrade(CommandSourceStack source, VesselGallery.Exhibit type) throws CommandSyntaxException {
        return new PlantDemoBuilder(source,type).referencePlant(false,true);
    }

    private int referencePlant(boolean preview,boolean upgrade) {
        var unit=WorkingVessel.of(exhibit);
        for(var e:unit.construction().entrySet()) {
            var key=e.getKey();
            blocks.put(local(key.getX(),key.getY(),key.getZ()),unit.oriented(key,forward));
        }
        int left=-unit.turbineX+19,extent=exhibit.radius();
        int high=Math.max(CoolingTowerStructure.DEFAULT_HEIGHT+1,1+blocks.keySet().stream()
                .mapToInt(p->p.getY()-origin.getY()).max().orElse(0));
        int depth=unit.depth();
        if (preview) {
            source.sendSuccess(()->Component.translatable("nucleolab.scale.size",exhibit.id,left,extent,high,depth,0),false);
            return 1;
        }

        var plate=upgrade?null:ScalePlate.plan(blocks,origin,forward,exhibit.displayName(),
                ScalePlate.vesselSize(unit));
        var shaft=upgrade?null:ScalePlate.machine(blocks,origin,forward,unit);
        // A retrofit accepts only the exact original blocks. The old east-side
        // walkway, equipment, player inventories and independent machine stay put.
        Map<BlockPos,BlockState> old=new LinkedHashMap<>();
        if(upgrade) {
            for(var e:VesselGallery.layout(exhibit).entrySet()) {
                var k=e.getKey();
                if(k.getX()>extent)continue;
                var state=e.getValue();
                if(state.getBlock() instanceof StairBlock) state=state.setValue(StairBlock.FACING,forward);
                old.put(local(k.getX(),k.getY(),k.getZ()),state);
            }
        }
        var a=local(-left,0,1);
        var b=local(extent,high-1,depth);
        for(var p:BlockPos.betweenClosed(a,b)) {
            if(!level.isInWorldBounds(p)||!level.getWorldBorder().isWithinBounds(p)
                    || !level.isLoaded(p)||!level.mayInteract(player,p)) return obstruction(p.immutable());
            var state=level.getBlockState(p);
            var expected=old.get(p);
            if(expected==null?!state.isAir():!state.equals(expected)||state.hasBlockEntity()) return obstruction(p.immutable());
        }
        for(var e:level.getEntitiesOfClass(LivingEntity.class,AABB.encapsulatingFullBlocks(a,b),v->!v.isSpectator()))
            return obstruction(e.blockPosition());
        for(var p:blocks.keySet()) if(!old.containsKey(p)&&(!level.isLoaded(p)||!level.isInWorldBounds(p)
                ||!level.getWorldBorder().isWithinBounds(p)||!level.mayInteract(player,p)||!clear(p)))return obstruction(p);
        if(upgrade) for(var e:old.entrySet()) {
            var p=e.getKey();
            if(!level.isLoaded(p)||!level.isInWorldBounds(p)||!level.getWorldBorder().isWithinBounds(p)
                    ||!level.mayInteract(player,p)||!level.getBlockState(p).equals(e.getValue())
                    ||level.getBlockEntity(p)!=null)return obstruction(p);
        }
        if(upgrade) for(var p:old.keySet()) if(!blocks.containsKey(p))level.removeBlock(p,false);
        com.nucleolab.machine.EquipmentBlock.orient(blocks);
        if(!upgrade) {
            if(!PlannedPlacement.place(source,level,blocks))return 0;
        } else blocks.forEach((p,s)->{if(!s.equals(old.get(p)))level.setBlockAndUpdate(p,s);});
        return PlannedPlacement.finish(()->{
            if(plate!=null)plate.write(level);
            if(shaft!=null)shaft.write(level);
            var panel=local(0,1,4);
            if(!(level.getBlockEntity(panel) instanceof PlantReactorControllerBlockEntity core))return 0;
            core.bind(exhibit);
            core.configure(unit.coolant,exhibit==VesselGallery.Exhibit.MSR?.32:.22,true);
            for(int i=0;i<48 && core.isRunning();i++) core.advance(.25);
            source.sendSuccess(()->Component.translatable("nucleolab.scale.reactor",
                    exhibit.displayName(),panel.getX(),panel.getY(),panel.getZ()),false);
            core.reportFault(player);
            return 1;
        });
    }

    private int obstruction(BlockPos p) {
        source.sendFailure(Component.translatable("command.nucleolab.blocked",p.getX(),p.getY(),p.getZ()));
        return 0;
    }

    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
    private final java.util.List<BlockPos> reservedAir = new java.util.ArrayList<>();

    private PlantDemoBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this(source, null);
    }

    private PlantDemoBuilder(CommandSourceStack source, VesselGallery.Exhibit exhibit) throws CommandSyntaxException {
        this.exhibit = exhibit;
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    static int pwr(CommandSourceStack source) throws CommandSyntaxException {
        return new PlantDemoBuilder(source).buildPwr();
    }

    static int bwr(CommandSourceStack source) throws CommandSyntaxException {
        return new PlantDemoBuilder(source).buildBwr();
    }

    static int msr(CommandSourceStack source) throws CommandSyntaxException {
        return new PlantDemoBuilder(source).buildMsr();
    }

    static int sfr(CommandSourceStack source) throws CommandSyntaxException {
        return new PlantDemoBuilder(source).buildSfr();
    }

    static int phwr(CommandSourceStack source) throws CommandSyntaxException {
        return new PlantDemoBuilder(source).buildPhwr();
    }

    static int vhtr(CommandSourceStack source) throws CommandSyntaxException {
        return new PlantDemoBuilder(source).buildVhtr();
    }

    static int rbmk(CommandSourceStack source) throws CommandSyntaxException {
        return new PlantDemoBuilder(source).buildRbmk();
    }

    static int lfr(CommandSourceStack source) throws CommandSyntaxException {
        return new PlantDemoBuilder(source).buildLfr();
    }

    static int gfr(CommandSourceStack source) throws CommandSyntaxException {
        return new PlantDemoBuilder(source).buildGfr();
    }

    static int scwr(CommandSourceStack source) throws CommandSyntaxException {
        return new PlantDemoBuilder(source).buildScwr();
    }

    static int naval(CommandSourceStack source) throws CommandSyntaxException {
        return new PlantDemoBuilder(source).buildNaval();
    }

    static int magnox(CommandSourceStack source) throws CommandSyntaxException {
        return new PlantDemoBuilder(source).buildMagnox();
    }

    static int smr(CommandSourceStack source) throws CommandSyntaxException {
        return new PlantDemoBuilder(source).buildSmr();
    }

    static int production(CommandSourceStack source) throws CommandSyntaxException {
        return new PlantDemoBuilder(source).buildProduction();
    }

    private BlockPos local(int r, int up, int ahead) {
        return origin.relative(right, r).above(up).relative(forward, ahead);
    }

    private void addMonumentalVessel(int baseY, Block fuel, Block moderator, Block blanket, boolean freezePlug) {
        var ctrl = local(0, baseY + 1, 4);
        var front = forward.getOpposite();
        int w = 7, height = 11;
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
                        } else if (x == w - 1 && z == w / 2 && y == 2) {
                            blocks.put(pos, COOLANT_PORT.get().defaultBlockState());
                        } else if (y >= 3 && y <= height - 3 && (x >= 2 && x <= w - 3 || z >= 2 && z <= w - 3)) {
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
        int c = w / 2;
        for (int[] off : new int[][]{{0, 0}, {-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
            blocks.put(PlantTopologyScanner.vesselAt(ctrl, front, w, c + off[0], height, c + off[1]),
                    CRDM_DRIVE.get().defaultBlockState());
        }
        if (freezePlug) {
            for (int dy = 1; dy <= 4; dy++) {
                for (int dx = -3; dx <= 3; dx++) {
                    for (int dz = -3; dz <= 3; dz++) {
                        boolean wall = dy == 4 || Math.abs(dx) == 3 || Math.abs(dz) == 3;
                        if (!wall) continue;
                        var p = PlantTopologyScanner.vesselAt(ctrl, front, w, c + dx, 0, c + dz).below(dy);
                        boolean frontWindow = dz == -3 && Math.abs(dx) <= 1 && (dy == 2 || dy == 3);
                        blocks.put(p, (frontWindow ? VESSEL_WINDOW.get() : SALT_DRAIN_TANK.get()).defaultBlockState());
                    }
                }
            }
        }
    }

    private void addHeatExchangerTower(int startR, int coreY, Block unitBlock) {
        addHeatExchangerTowerAt(startR, coreY, 7, unitBlock);
    }

    private void addHeatExchangerTowerAt(int startR, int coreY, int centerAhead, Block unitBlock) {
        for (int y = 0; y <= 10; y++) {
            for (int dr = 0; dr < 3; dr++) {
                for (int da = -1; da <= 1; da++) {
                    var pos = local(startR + dr, y, centerAhead + da);
                    if (dr == 0 && da == 0 && y == coreY) {
                        blocks.put(pos, unitBlock.defaultBlockState());
                    } else if (dr == 2 && da == 0 && y == coreY) {
                        blocks.put(pos, COOLANT_PORT.get().defaultBlockState());
                    } else if (da == -1 && dr == 1 && y >= 3 && y <= 8) {
                        blocks.put(pos, VESSEL_WINDOW.get().defaultBlockState());
                    } else {
                        blocks.put(pos, TURBINE_CASING.get().defaultBlockState());
                    }
                }
            }
        }
    }

    private void addGiantTurbineAndTower(int turbineR) {
        addGiantTurbineAndTowerAt(turbineR, 7, 15);
    }

    private BlockPos islandAt(int x,int y,int z) {
        if(exhibit==null)return local(x,y,z);
        // Face the new turbine west so the legacy plant on the right stays clear.
        return local(-x,y,2*(exhibit.axis()+14)-z);
    }

    private void addGiantTurbineAndTowerAt(int turbineR, int centerAhead, int length) {
        var turbineCtrl = islandAt(turbineR, 2, centerAhead);
        var turbineFront = exhibit==null?right.getOpposite():right;
        int w = 5, half = 2;
        for (int z = 0; z < length; z++) {
            for (int y = 0; y < w; y++) {
                for (int x = 0; x < w; x++) {
                    var pos = GiantTurbineStructure.at(turbineCtrl, turbineFront, w, x, y, z);
                    boolean onShell = x == 0 || x == w - 1 || y == 0 || y == w - 1 || z == 0 || z == length - 1;
                    if (onShell) {
                        if (pos.equals(turbineCtrl)) {
                            blocks.put(pos, TURBINE_CONTROLLER.get().defaultBlockState()
                                    .setValue(GiantTurbineControllerBlock.FACING, turbineFront));
                        } else if (x == 0 && y == 1 && z == length - 4) {
                            blocks.put(pos, COOLANT_PORT.get().defaultBlockState());
                        } else if ((y >= 1 && y <= w - 2) && (x == 0 || x == w - 1 || y == w - 1) && z >= 1 && z <= length - 2) {
                            blocks.put(pos, TURBINE_WINDOW.get().defaultBlockState());
                        } else {
                            blocks.put(pos, TURBINE_CASING.get().defaultBlockState());
                        }
                    } else if (x == half && y == half) {
                        if (z >= length - 4) blocks.put(pos, GENERATOR_COIL.get().defaultBlockState());
                        else if (z % 2 == 0) blocks.put(pos, TURBINE_BLADE.get().defaultBlockState());
                        else blocks.put(pos, TURBINE_SHAFT.get().defaultBlockState());
                    }
                }
            }
        }
        for (int z = 0; z < length; z += 3) {
            for (int da = -2; da <= 2; da += 4) {
                blocks.put(islandAt(turbineR + z, 0, centerAhead + da), RadiationContent.CONCRETE.get().defaultBlockState());
            }
        }
        blocks.put(islandAt(turbineR + length, 0, centerAhead), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(islandAt(turbineR + length, 1, centerAhead), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(islandAt(turbineR + length, 2, centerAhead), PowerContent.BUFFER.get().defaultBlockState());

        int exhaustR = turbineR + length - 4;
        blocks.put(islandAt(exhaustR, 2, centerAhead + 3), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(islandAt(exhaustR, 2, centerAhead + 4), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(islandAt(exhaustR, 1, centerAhead + 4), COOLANT_PIPE.get().defaultBlockState());
        for (int a = centerAhead + 4; a <= centerAhead + 13; a++) {
            blocks.put(islandAt(exhaustR, 0, a), COOLANT_PIPE.get().defaultBlockState());
        }
        var basinPos = islandAt(exhaustR, 0, centerAhead + 14);
        addTower(basinPos);
    }

    private void addTower(BlockPos basinPos) {
        blocks.put(basinPos, CONDENSER_BASIN.get().defaultBlockState());
        for (int y = 1; y <= CoolingTowerStructure.DEFAULT_HEIGHT; y++) reservedAir.add(basinPos.above(y));
        for (var off : CoolingTowerStructure.flagshipOffsets()) {
            blocks.put(basinPos.offset(off), COOLING_TOWER_SHELL.get().defaultBlockState());
        }
    }

    private void addCleanStairsToDeck(int baseY) {
        // Straight concrete deck at y = baseY - 1 (so standing surface is baseY) in front of the elevated MSR controller
        for (int r = -3; r <= 2; r++) {
            blocks.put(local(r, baseY - 1, 3), RadiationContent.CONCRETE.get().defaultBlockState());
            blocks.put(local(r, baseY - 1, 2), RadiationContent.CONCRETE.get().defaultBlockState());
        }
        // Stairs climbing along r = -4 from ahead = 7 down to ahead = 3 (strictly inside r=-4, ahead=3..7, zero overlap)
        for (int s = 0; s < baseY; s++) {
            int ahead = 2 + (baseY - 1 - s);
            blocks.put(local(-4, s, ahead), Blocks.STONE_BRICK_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING, forward.getOpposite()));
        }
    }

    // The lower 7×11×7 teaching module includes the shielding and controls.
    // Keep its detector, fuel inventory and power calculation independent of
    // the head above it. Leave the five original drive blocks in place.
    private void addWaterVesselHead(boolean boiling) {
        for (int y = 11; y <= (boiling ? 21 : 13); y++) {
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
                int radiusSq = x*x + z*z;
                var p = local(x,y,7+z);
                if (blocks.containsKey(p)) continue;
                if (!boiling) {
                    if (y == 11 && radiusSq <= 5) {
                        blocks.put(p, (radiusSq >= 4 ? Blocks.POLISHED_ANDESITE : Blocks.IRON_BLOCK).defaultBlockState());
                    } else if (y >= 12 && radiusSq <= 1) {
                        blocks.put(p, (y == 12 ? Blocks.POLISHED_BASALT : Blocks.STONE_BRICK_SLAB).defaultBlockState());
                    }
                    continue;
                }

                // The BWR has a much taller upper shell. Windows expose the
                // separator bank and the stacked dryer plates above it.
                if (radiusSq > (y == 21 ? 2 : y == 20 ? 5 : 10)) continue;
                Block material;
                if (y >= 20) {
                    material = y == 20 ? Blocks.IRON_BLOCK : Blocks.POLISHED_ANDESITE;
                } else if (radiusSq >= 8) {
                    if (y == 11 || y == 16 || y == 19) material = Blocks.DEEPSLATE_TILES;
                    else if (z == -3 || x == -3) material = Blocks.LIGHT_BLUE_STAINED_GLASS;
                    else material = radiusSq == 8 ? Blocks.POLISHED_BASALT : Blocks.LIGHT_GRAY_CONCRETE;
                } else if (y == 19) {
                    material = radiusSq == 0 ? Blocks.SEA_LANTERN : Blocks.IRON_BLOCK;
                } else if (y == 16 || y == 18) {
                    material = Blocks.SMOOTH_STONE;
                } else if (y == 12) {
                    material = Blocks.IRON_BLOCK;
                } else if (y > 12 && y < 16 && radiusSq == 2) {
                    material = Blocks.WAXED_CUT_COPPER;
                } else if (y == 17 && x % 2 == 0) {
                    material = Blocks.IRON_BARS;
                } else {
                    reservedAir.add(p);
                    continue;
                }
                blocks.put(p,material.defaultBlockState());
            }
        }
    }

    // The cell containing the controller stays fixed. The additional blocks
    // belong to the visible building, outside the simulated fuel volume.
    private void headRing(int centre, int y, int outer, int inner, Block block) {
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            int rr = x*x + z*z;
            if (rr >= inner && rr <= outer) blocks.putIfAbsent(local(x,y,centre+z),block.defaultBlockState());
        }
    }

    private void addGasVesselHead(int last, Block shell) {
        for (int y = 11; y <= last; y++) {
            int limit = y == last ? 2 : y == last-1 ? 5 : 10;
            boolean flange = y == 11 || y == last-2 || y == 15;
            for (int z = -3; z <= 3; z++) for (int x = -3; x <= 3; x++) {
                int rr = x*x+z*z;
                var p = local(x,y,7+z);
                if (rr > limit || blocks.containsKey(p)) continue;
                if (y < last-1 && rr < 8) {
                    reservedAir.add(p);
                    continue;
                }
                Block finish = flange ? Blocks.DEEPSLATE_TILES : rr == 8 ? Blocks.POLISHED_BASALT : shell;
                blocks.put(p,finish.defaultBlockState());
            }
        }
    }

    private void horizontalChannels(int centre, int side, int height, int radius) {
        // Show the end face on the service side, above the access passage.
        for (int z = -radius; z <= radius; z++) for (int y = -radius; y <= radius; y++) {
            int rr = z*z + y*y;
            if (rr > radius*radius+1) continue;
            Block face = rr >= radius*radius-1 ? Blocks.POLISHED_DEEPSLATE :
                    (z+y)%2 == 0 ? Blocks.CHISELED_STONE_BRICKS : Blocks.IRON_BLOCK;
            blocks.putIfAbsent(local(side,height+y,centre+z),face.defaultBlockState());
        }
    }

    private void addServiceBridge(int centre, int roof, int span) {
        for (int x : new int[]{-span,span}) {
            for (int y = roof; y < roof+4; y++)
                blocks.putIfAbsent(local(x,y,centre),Blocks.POLISHED_BASALT.defaultBlockState());
        }
        for (int x = -span; x <= span; x++) {
            blocks.putIfAbsent(local(x,roof+4,centre),Blocks.YELLOW_TERRACOTTA.defaultBlockState());
            if (Math.abs(x) <= 1) blocks.putIfAbsent(local(x,roof+3,centre),Blocks.POLISHED_ANDESITE.defaultBlockState());
        }
        blocks.putIfAbsent(local(0,roof+2,centre),Blocks.IRON_BARS.defaultBlockState());
    }

    /** Existing 7x11 teaching shield and process network stay intact. Work from
     * the original machine outwards, reserving its intentional air cells too. */
    private void teachingIsland(Exhibit type) {
        var v=new Vault(forward,(x,y,z,state)->{
            if(z<3 || x< -5)return;
            var p=local(x,y,z);
            if(!reservedAir.contains(p))blocks.putIfAbsent(p,state);
        });
        int axis=switch(type){case BWR,RBMK,SCWR->12;default->17;};
        var finish=switch(type){
            case PHWR,BWR -> Vault.CLINIC;
            case PWR -> Vault.STEEL;
            case RBMK -> Vault.AMBER;
            case LFR -> new Vault.Finish(Blocks.POLISHED_ANDESITE,Blocks.WAXED_OXIDIZED_COPPER,Blocks.CYAN_STAINED_GLASS);
            case GFR -> Vault.MAGNET;
            default -> Vault.IVORY;
        };
        // The sample is a cutaway on a plinth, not a second working machine.
        String part=switch(type){
            case PWR -> "bundle0";
            case PHWR -> "endplate";
            case BWR -> "waterbox";
            case RBMK -> "hoistwheel";
            case LFR -> "motor";
            case GFR -> "recovery";
            case SCWR -> "rotor2";
            default -> throw new IllegalArgumentException();
        };
        int bay=axis-6;
        FieldMeshes.draw(part,forward,(p,state)->{
            var pos=local(bay+p.getX(),1+p.getY(),15+p.getZ());
            if(blocks.putIfAbsent(pos,state)!=null)throw new IllegalStateException(type+" bench "+p);
        });
        for(int x:new int[]{-4,4})v.column(x,10,0,11,finish);
        switch(type){
            case PWR -> {
                v.lantern(0,11,7,4,4,5,1,8,0,finish);
                v.ring(0,11,7,4.4,4.4);
                for(int y:new int[]{3,9,11})v.ring(11,y,7,2.25,2.25);
                v.lantern(11,11,7,2,2,3,1,6,0,Vault.IVORY);
                for(int x:new int[]{9,13})v.column(x,7,0,11,finish);
                v.strut(3,9,7,10,9,7,Blocks.BLUE_CONCRETE);
                v.strut(11,9,8,11,9,15,Blocks.WAXED_CUT_COPPER);
            }
            case BWR -> {
                for(int y:new int[]{5,11,16,19})v.ring(0,y,7,4.1,4.1);
                for(int x:new int[]{-4,4})v.column(x,7,0,19,finish);
                for(int z:new int[]{5,9}){
                    v.strut(2,17,z,7,17,z,Blocks.LIGHT_GRAY_CONCRETE);
                    v.strut(7,17,z,7,3,z,Blocks.LIGHT_GRAY_CONCRETE);
                    v.strut(7,3,z,7,3,7,Blocks.CYAN_CONCRETE);
                }
            }
            case PHWR -> {
                // End shield and loading face of a horizontal calandria.
                v.barrel(-4,8,7,4,4,9,3,true,finish);
                for(int x:new int[]{-5,5})v.bow(x,7,7,3.85,3.85,true,true);
                for(int y=-2;y<=2;y++)for(int z=-2;z<=2;z++)if(y*y+z*z<=5)
                    v.set(-5,7+y,7+z,(y+z)%2==0?Blocks.WAXED_CUT_COPPER:Blocks.POLISHED_BASALT);
                for(int x:new int[]{-4,5})for(int z:new int[]{4,11})v.column(x,z,0,8,finish);
            }
            case RBMK -> {
                for(int x=-3;x<=3;x++)for(int d=-3;d<=3;d++)if(Math.abs(x)+Math.abs(d)<6)
                    v.set(x,11,7+d,(x+d)%2==0?Blocks.IRON_BLOCK:Blocks.POLISHED_BLACKSTONE);
                for(int x:new int[]{-4,4})for(int z:new int[]{4,11})v.column(x,z,0,15,finish);
                v.barrel(0,15,4,4,4,7,3,false,finish);
                for(int x:new int[]{-4,4})v.strut(x,15,4,x,15,11,Blocks.YELLOW_CONCRETE);
            }
            case LFR -> {
                for(int y:new int[]{9,10,11,12})v.ring(0,y,7,4.44,4.44);
                for(int x:new int[]{-3,3})for(int z:new int[]{5,9}){
                    v.column(x,z,11,15,finish);
                    v.ring(x,14,z,1.16,1.16);
                    v.set(x,16,z,Blocks.WAXED_OXIDIZED_COPPER);
                }
                v.ring(0,16,7,2.65,2.65);
            }
            case GFR -> {
                for(int z:new int[]{5,9}){
                    v.strut(2,12,z,4,12,z,Blocks.WAXED_CUT_COPPER);
                    v.bow(7,12,z,3,4,false,false);
                    for(int x:new int[]{4,10})v.column(x,z,0,12,finish);
                }
                v.ring(0,13,7,3.63,3.63);
                v.ring(11,10,7,2.5,2.5);
            }
            case SCWR -> {
                for(int d:new int[]{0,3,6}){
                    int x=6+d/3;
                    for(int y=3;y<=16;y++)v.set(x,y,4+d,y%4==0?Blocks.POLISHED_DEEPSLATE:Blocks.WAXED_CUT_COPPER);
                    v.strut(1,16,4+d,x,16,4+d,Blocks.ORANGE_CONCRETE);
                    v.strut(x,3,4+d,x,3,7,Blocks.IRON_BLOCK);
                }
                for(int y:new int[]{11,16,18})v.ring(0,y,7,3.7,3.7);
                v.bow(0,13,7,4,6,false,false);
            }
            default -> throw new IllegalArgumentException();
        }
    }

    private void architecture(Exhibit type){
        PlantArchitecture.demo(type,forward,(x,y,z,state)->{
            var p=local(x,y,z);
            if(!reservedAir.contains(p))blocks.putIfAbsent(p,state);
        });
    }

    private int buildPwr() {
        addMonumentalVessel(0, FUEL_LEU.get(), MOD_WATER.get(), null, false);
        addWaterVesselHead(false);
        blocks.put(local(4, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(5, 0, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 1, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 2, 7), COOLANT_PUMP.get().defaultBlockState());
        blocks.put(local(6, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 2, 6), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 2, 5), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 2, 4), PRESSURIZER.get().defaultBlockState());
        for (int r = 7; r <= 9; r++) blocks.put(local(r, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        addHeatExchangerTower(10, 2, STEAM_GENERATOR.get());
        for (int r = 13; r <= 16; r++) blocks.put(local(r, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        addGiantTurbineAndTower(17);

        var barrel = local(-5, 1, 3);
        blocks.put(barrel.below(), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, forward.getOpposite()));
        var sign1 = local(-3, 1, 3);
        var sign2 = local(17, 1, 4);
        signAt(sign1);
        signAt(sign2);
        teachingIsland(Exhibit.PWR);
        architecture(Exhibit.PWR);
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {

            label(sign1, Component.literal("PWR · 15.5 MPa"), Component.literal("压水堆 · 双回路"));
            label(sign2, Component.literal("5x5x15 Turbine"), Component.literal("洁净二回路 · 0 γ"));
            fillBarrel(barrel, VESSEL_WINDOW.toStack(8), COOLANT_PIPE.toStack(16), PRESSURIZER.toStack(), STEAM_GENERATOR.toStack());
            warmReactor(local(0, 1, 4), CoolantType.PRESSURIZED_WATER, 0.20, 80);
            return built("pwr_plant", local(0, 1, 4));
        });
    }

    private int buildBwr() {
        addMonumentalVessel(0, FUEL_LEU.get(), MOD_WATER.get(), null, false);
        addWaterVesselHead(true);
        blocks.put(local(4, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(5, 0, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 1, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 2, 7), COOLANT_PUMP.get().defaultBlockState());
        for (int r = 6; r <= 11; r++) blocks.put(local(r, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        addGiantTurbineAndTower(12);

        var barrel = local(-5, 1, 3);
        blocks.put(barrel.below(), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, forward.getOpposite()));
        var sign1 = local(-3, 1, 3);
        var sign2 = local(12, 1, 4);
        signAt(sign1);
        signAt(sign2);
        teachingIsland(Exhibit.BWR);
        architecture(Exhibit.BWR);
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {

            label(sign1, Component.literal("BWR · 7.0 MPa"), Component.literal("沸水堆 · 直接循环"));
            label(sign2, Component.literal("N-16 γ · 7.1s"), Component.literal("测汽轮机 γ 辐射"));
            fillBarrel(barrel, RadiationContent.LEAD_GLASS.toStack(16), COOLANT_PIPE.toStack(16), TURBINE_BLADE.toStack(4));
            warmReactor(local(0, 1, 4), CoolantType.BOILING_WATER, 0.20, 80);
            return built("bwr_plant", local(0, 1, 4));
        });
    }

    private int buildMsr() {
        int baseY = 5;
        addMonumentalVessel(baseY, FUEL_THORIUM_SALT.get(), MOD_GRAPHITE.get(), FERTILE_BLANKET.get(), true);
        addCleanStairsToDeck(baseY);
        blocks.put(local(4, baseY + 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(5, baseY + 2, 7), COOLANT_PUMP.get().defaultBlockState());
        for (int r = 6; r <= 9; r++) blocks.put(local(r, baseY + 2, 7), COOLANT_PIPE.get().defaultBlockState());
        addHeatExchangerTower(10, baseY + 2, STEAM_GENERATOR.get());
        blocks.put(local(13, baseY + 2, 7), COOLANT_PIPE.get().defaultBlockState());
        for (int y = 2; y <= baseY + 2; y++) blocks.put(local(14, y, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(15, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(16, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        addGiantTurbineAndTower(17);

        var barrel = local(-5, 1, 3);
        blocks.put(barrel.below(), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, forward.getOpposite()));
        var sign1 = local(-2, 1, 3);
        var sign2 = local(2, baseY, 3);
        signAt(sign1);
        signAt(sign2);
        headRing(7,16,10,5,Blocks.WAXED_CUT_COPPER);
        headRing(7,17,5,2,Blocks.POLISHED_ANDESITE);
        architecture(Exhibit.MSR);
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {

            label(sign1, Component.literal("7x4x7 Drain Hall"), Component.literal("地下应急排盐池"));
            label(sign2, Component.literal("TMSR · 0.1 MPa"), Component.literal("钍基熔盐 · 冷冻塞"));
            fillBarrel(barrel, MOD_GRAPHITE.toStack(16), FUEL_THORIUM_SALT.toStack(8), FREEZE_PLUG.toStack(4));
            warmReactor(local(0, baseY + 1, 4), CoolantType.MOLTEN_SALT, 0.18, 80);
            return built("msr_plant", local(0, baseY + 1, 4));
        });
    }

    private int buildSfr() {
        addMonumentalVessel(0, FUEL_MOX.get(), null, FERTILE_BLANKET.get(), false);
        blocks.put(local(4, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(5, 0, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 1, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 2, 7), COOLANT_PUMP.get().defaultBlockState());
        blocks.put(local(6, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        addHeatExchangerTower(7, 2, INTERMEDIATE_HX.get());
        blocks.put(local(10, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(11, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        addHeatExchangerTower(12, 2, STEAM_GENERATOR.get());
        blocks.put(local(15, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(16, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        addGiantTurbineAndTower(17);

        var barrel = local(-5, 1, 3);
        blocks.put(barrel.below(), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, forward.getOpposite()));
        var sign1 = local(-3, 1, 3);
        var sign2 = local(8, 1, 4);
        signAt(sign1);
        signAt(sign2);
        headRing(7,11,13,8,Blocks.POLISHED_DEEPSLATE);
        headRing(7,12,10,5,Blocks.IRON_BLOCK);
        headRing(7,13,5,0,Blocks.POLISHED_ANDESITE);
        architecture(Exhibit.SFR);
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {

            label(sign1, Component.literal("SFR · Fast BR>1"), Component.literal("钠冷快堆 · 增殖钚"));
            label(sign2, Component.literal("3-Loop Na IHX"), Component.literal("中间钠换热器隔离"));
            fillBarrel(barrel, FUEL_MOX.toStack(8), FERTILE_BLANKET.toStack(8), INTERMEDIATE_HX.toStack());
            warmReactor(local(0, 1, 4), CoolantType.LIQUID_SODIUM, 0.20, 80);
            return built("sfr_plant", local(0, 1, 4));
        });
    }

    private int buildPhwr() {
        addMonumentalVessel(0, FUEL_NATURAL_U.get(), MOD_HEAVY_WATER.get(), null, false);
        // Attach CANDU Online Refueling Gantry to the left wall (x = 0, y = 2, z = 3) -> local(-3, 2, 7)
        blocks.put(local(-3, 2, 7), ONLINE_REFUEL_MACHINE.get().defaultBlockState());
        blocks.put(local(4, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(5, 0, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 1, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 2, 7), COOLANT_PUMP.get().defaultBlockState());
        for (int r = 6; r <= 9; r++) blocks.put(local(r, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        addHeatExchangerTower(10, 2, STEAM_GENERATOR.get());
        for (int r = 13; r <= 16; r++) blocks.put(local(r, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        addGiantTurbineAndTower(17);

        var barrel = local(-5, 1, 3);
        blocks.put(barrel.below(), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, forward.getOpposite()));
        var sign1 = local(-3, 1, 3);
        var sign2 = local(-4, 1, 7);
        signAt(sign1);
        signAt(sign2);
        horizontalChannels(7,-4,7,3);
        headRing(7,11,10,8,Blocks.SMOOTH_STONE_SLAB);
        teachingIsland(Exhibit.PHWR);
        architecture(Exhibit.PHWR);
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {

            label(sign1, Component.literal("PHWR · CANDU D₂O"), Component.literal("重水堆 · 天然铀"));
            label(sign2, Component.literal("Online Refueler"), Component.literal("满功率在线换料"));
            fillBarrel(barrel, FUEL_NATURAL_U.toStack(8), MOD_HEAVY_WATER.toStack(8), ONLINE_REFUEL_MACHINE.toStack());
            warmReactor(local(0, 1, 4), CoolantType.HEAVY_WATER, 0.22, 100);
            return built("phwr_plant", local(0, 1, 4));
        });
    }

    private int buildVhtr() {
        addMonumentalVessel(0, FUEL_TRISO.get(), MOD_GRAPHITE.get(), null, false);
        blocks.put(local(4, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(5, 0, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 1, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 2, 7), COOLANT_PUMP.get().defaultBlockState());
        blocks.put(local(6, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 2, 6), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 2, 5), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 0, 4), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(6, 1, 4), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(6, 2, 4), PROCESS_HEAT_REFORMER.get().defaultBlockState());
        for (int r = 7; r <= 9; r++) blocks.put(local(r, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        addHeatExchangerTower(10, 2, STEAM_GENERATOR.get());
        for (int r = 13; r <= 16; r++) blocks.put(local(r, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        addGiantTurbineAndTower(17);

        var barrel = local(-5, 1, 3);
        blocks.put(barrel.below(), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, forward.getOpposite()));
        var sign1 = local(-3, 1, 3);
        var sign2 = local(6, 1, 3);
        signAt(sign1);
        signAt(sign2);
        addGasVesselHead(24,Blocks.LIGHT_GRAY_CONCRETE);
        architecture(Exhibit.VHTR);
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {

            label(sign1, Component.literal("VHTR · TRISO He"), Component.literal("超高温气冷堆"));
            label(sign2, Component.literal("Process Heat H₂"), Component.literal("高温制氢重整塔"));
            fillBarrel(barrel, FUEL_TRISO.toStack(8), MOD_GRAPHITE.toStack(8), PROCESS_HEAT_REFORMER.toStack());
            warmReactor(local(0, 1, 4), CoolantType.HELIUM_GAS, 0.18, 160);
            return built("vhtr_plant", local(0, 1, 4));
        });
    }

    private int buildRbmk() {
        addMonumentalVessel(0, FUEL_LEU.get(), MOD_GRAPHITE.get(), null, false);
        blocks.put(local(4, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(5, 0, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 1, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 2, 7), COOLANT_PUMP.get().defaultBlockState());
        for (int r = 6; r <= 11; r++) blocks.put(local(r, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        addGiantTurbineAndTower(12);

        var barrel = local(-5, 1, 3);
        blocks.put(barrel.below(), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, forward.getOpposite()));
        var sign1 = local(-3, 1, 3);
        var sign2 = local(5, 1, 4);
        signAt(sign1);
        signAt(sign2);
        addServiceBridge(7,11,3);
        teachingIsland(Exhibit.RBMK);
        architecture(Exhibit.RBMK);
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {

            label(sign1, Component.literal("RBMK · +Void Lab"), Component.literal("石墨水冷 · 正空泡"));
            label(sign2, Component.literal("Cut Pump → SCRAM"), Component.literal("降流触发安全联锁"));
            fillBarrel(barrel, MOD_GRAPHITE.toStack(8), FUEL_LEU.toStack(8), RadiationContent.LEAD_GLASS.toStack(8));
            warmReactor(local(0, 1, 4), CoolantType.BOILING_WATER, 0.24, 50);
            return built("rbmk_plant", local(0, 1, 4));
        });
    }

    private int buildLfr() {
        addMonumentalVessel(0, FUEL_MOX.get(), null, FERTILE_BLANKET.get(), false);
        blocks.put(local(4, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(5, 0, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 1, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 2, 7), COOLANT_PUMP.get().defaultBlockState());
        blocks.put(local(6, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 2, 6), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 2, 5), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 0, 4), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(6, 1, 4), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(6, 2, 4), COOLANT_HEATER.get().defaultBlockState());
        for (int r = 7; r <= 9; r++) blocks.put(local(r, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        // Chemically inert Lead-Bismuth connects directly to 2-loop SG with NO Intermediate HX!
        addHeatExchangerTower(10, 2, STEAM_GENERATOR.get());
        for (int r = 13; r <= 16; r++) blocks.put(local(r, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        addGiantTurbineAndTower(17);

        var barrel = local(-5, 1, 3);
        blocks.put(barrel.below(), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, forward.getOpposite()));
        var sign1 = local(-3, 1, 3);
        var sign2 = local(6, 1, 3);
        signAt(sign1);
        signAt(sign2);
        headRing(7,11,13,4,Blocks.POLISHED_ANDESITE);
        for (int y = 12; y < 15; y++) headRing(7,y,5,4,Blocks.POLISHED_BASALT);
        headRing(7,15,8,0,Blocks.DEEPSLATE_TILES);
        teachingIsland(Exhibit.LFR);
        architecture(Exhibit.LFR);
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {

            label(sign1, Component.literal("LFR · Lead-Bi"), Component.literal("铅冷快堆 · 两回路"));
            label(sign2, Component.literal("Freeze Heater"), Component.literal("铅铋防凝固伴热"));
            fillBarrel(barrel, FUEL_MOX.toStack(8), FERTILE_BLANKET.toStack(8), COOLANT_HEATER.toStack());
            warmReactor(local(0, 1, 4), CoolantType.LEAD_BISMUTH, 0.20, 80);
            return built("lfr_plant", local(0, 1, 4));
        });
    }

    private int buildGfr() {
        addMonumentalVessel(0, FUEL_MOX.get(), null, FERTILE_BLANKET.get(), false);
        blocks.put(local(4, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(5, 0, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 1, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 2, 7), COOLANT_PUMP.get().defaultBlockState());
        blocks.put(local(6, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 2, 6), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 2, 5), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 0, 4), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(6, 1, 4), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(6, 2, 4), PROCESS_HEAT_REFORMER.get().defaultBlockState());
        for (int r = 7; r <= 9; r++) blocks.put(local(r, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        addHeatExchangerTower(10, 2, STEAM_GENERATOR.get());
        for (int r = 13; r <= 16; r++) blocks.put(local(r, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        addGiantTurbineAndTower(17);

        var barrel = local(-5, 1, 3);
        blocks.put(barrel.below(), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, forward.getOpposite()));
        var sign1 = local(-3, 1, 3);
        var sign2 = local(6, 1, 3);
        signAt(sign1);
        signAt(sign2);
        addGasVesselHead(16,Blocks.CYAN_TERRACOTTA);
        teachingIsland(Exhibit.GFR);
        architecture(Exhibit.GFR);
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {

            label(sign1, Component.literal("GFR · Fast He"), Component.literal("气冷快堆 · 增殖"));
            label(sign2, Component.literal("Fast He + H₂"), Component.literal("高温氦气重整制氢"));
            fillBarrel(barrel, FUEL_MOX.toStack(8), FERTILE_BLANKET.toStack(8), PROCESS_HEAT_REFORMER.toStack());
            warmReactor(local(0, 1, 4), CoolantType.HELIUM_GAS, 0.20, 160);
            return built("gfr_plant", local(0, 1, 4));
        });
    }

    private int buildScwr() {
        addMonumentalVessel(0, FUEL_LEU.get(), MOD_WATER.get(), null, false);
        blocks.put(local(4, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(5, 0, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 1, 7), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(5, 2, 7), COOLANT_PUMP.get().defaultBlockState());
        blocks.put(local(6, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 2, 6), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 2, 5), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 2, 4), PRESSURIZER.get().defaultBlockState());
        // Direct once-through supercritical steam -> 5x5x15 turbine (NO Steam Generator!)
        for (int r = 7; r <= 11; r++) blocks.put(local(r, 2, 7), COOLANT_PIPE.get().defaultBlockState());
        addGiantTurbineAndTower(12);

        var barrel = local(-5, 1, 3);
        blocks.put(barrel.below(), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, forward.getOpposite()));
        var sign1 = local(-3, 1, 3);
        var sign2 = local(12, 1, 4);
        signAt(sign1);
        signAt(sign2);
        addGasVesselHead(18,Blocks.IRON_BLOCK);
        teachingIsland(Exhibit.SCWR);
        architecture(Exhibit.SCWR);
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {

            label(sign1, Component.literal("SCWR · 25 MPa"), Component.literal("超临界水 · 零相变"));
            label(sign2, Component.literal("Direct >44% Eff"), Component.literal("超临界直驱汽轮机"));
            fillBarrel(barrel, PRESSURIZER.toStack(), FUEL_LEU.toStack(8), MOD_WATER.toStack(8));
            warmReactor(local(0, 1, 4), CoolantType.SUPERCRITICAL_WATER, 0.20, 100);
            return built("scwr_plant", local(0, 1, 4));
        });
    }

    private int buildNaval() {
        // Compact 5x7x5 Naval Propulsion Reactor (contrasting compact carrier/sub compartment vs 7x11x7 commercial plants!)
        var ctrl = local(0, 1, 4);
        var front = forward.getOpposite();
        int w = 5, height = 7;
        for (int y = 0; y < height; y++) {
            for (int z = 0; z < w; z++) {
                for (int x = 0; x < w; x++) {
                    var pos = PlantTopologyScanner.vesselAt(ctrl, front, w, x, y, z);
                    boolean onWall = x == 0 || x == w - 1 || z == 0 || z == w - 1;
                    boolean bottom = y == 0, top = y == height - 1;
                    if (bottom || top) {
                        blocks.put(pos, VESSEL_HULL.get().defaultBlockState());
                    } else if (onWall) {
                        if (pos.equals(ctrl)) {
                            blocks.put(pos, REACTOR_CONTROLLER.get().defaultBlockState()
                                    .setValue(PlantReactorControllerBlock.FACING, front));
                        } else if (x == w - 1 && z == w / 2 && y == 2) {
                            blocks.put(pos, COOLANT_PORT.get().defaultBlockState());
                        } else if (y >= 2 && y <= height - 2 && (x == 2 || z == 2)) {
                            blocks.put(pos, VESSEL_WINDOW.get().defaultBlockState());
                        } else {
                            blocks.put(pos, VESSEL_HULL.get().defaultBlockState());
                        }
                    } else {
                        blocks.put(pos, ((x + z) % 2 == 0 ? FUEL_NAVAL_COMPACT.get() : MOD_WATER.get()).defaultBlockState());
                    }
                }
            }
        }
        blocks.put(PlantTopologyScanner.vesselAt(ctrl, front, w, 2, height, 2), CRDM_DRIVE.get().defaultBlockState());
        // Compact machinery line at ahead = 6
        blocks.put(local(3, 2, 6), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(4, 0, 6), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(4, 1, 6), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(4, 2, 6), COOLANT_PUMP.get().defaultBlockState());
        blocks.put(local(5, 2, 6), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(5, 2, 5), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(5, 2, 4), PRESSURIZER.get().defaultBlockState());
        blocks.put(local(6, 2, 6), STEAM_GENERATOR.get().defaultBlockState());
        blocks.put(local(7, 2, 6), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(8, 2, 6), COOLANT_PIPE.get().defaultBlockState());

        // Compact 5x5x11 Naval Propulsion Turbine at r = 9, ahead = 6
        var turbineCtrl = local(9, 2, 6);
        var turbineFront = right.getOpposite();
        for (int z = 0; z < 11; z++) {
            for (int y = 0; y < 5; y++) {
                for (int x = 0; x < 5; x++) {
                    var pos = GiantTurbineStructure.at(turbineCtrl, turbineFront, 5, x, y, z);
                    boolean onShell = x == 0 || x == 4 || y == 0 || y == 4 || z == 0 || z == 10;
                    if (onShell) {
                        if (pos.equals(turbineCtrl)) {
                            blocks.put(pos, TURBINE_CONTROLLER.get().defaultBlockState()
                                    .setValue(GiantTurbineControllerBlock.FACING, turbineFront));
                        } else if ((y >= 1 && y <= 3) && (x == 0 || x == 4 || y == 4) && z >= 1 && z <= 9) {
                            blocks.put(pos, TURBINE_WINDOW.get().defaultBlockState());
                        } else {
                            blocks.put(pos, TURBINE_CASING.get().defaultBlockState());
                        }
                    } else if (x == 2 && y == 2) {
                        if (z >= 8) blocks.put(pos, GENERATOR_COIL.get().defaultBlockState());
                        else if (z % 2 == 0) blocks.put(pos, TURBINE_BLADE.get().defaultBlockState());
                        else blocks.put(pos, TURBINE_SHAFT.get().defaultBlockState());
                    }
                }
            }
        }
        blocks.put(local(20, 0, 6), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(20, 1, 6), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(20, 2, 6), PowerContent.BUFFER.get().defaultBlockState());

        var barrel = local(-4, 1, 3);
        blocks.put(barrel.below(), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, forward.getOpposite()));
        var sign1 = local(-2, 1, 3);
        signAt(sign1);
        headRing(6,7,5,1,Blocks.POLISHED_DEEPSLATE);
        headRing(6,8,1,0,Blocks.SMOOTH_STONE_SLAB);
        architecture(Exhibit.NAVAL);
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {

            label(sign1, Component.literal("5x7x5 Naval PWR"), Component.literal("紧凑型舰船核动力"));
            fillBarrel(barrel, FUEL_NAVAL_COMPACT.toStack(8), VESSEL_HULL.toStack(16), PRESSURIZER.toStack());
            warmReactor(ctrl, CoolantType.PRESSURIZED_WATER, 0.20, 80);
            return built("naval_reactor", ctrl);
        });
    }

    private int buildMagnox() {
        // Monumental 9x13x9 British Magnox/AGR prestressed concrete CO2 graphite reactor (even larger than 7x11x7 PWR!)
        var ctrl = local(0, 1, 4);
        var front = forward.getOpposite();
        int w = 9, height = 13, c = 4;
        for (int y = 0; y < height; y++) {
            for (int z = 0; z < w; z++) {
                for (int x = 0; x < w; x++) {
                    var pos = PlantTopologyScanner.vesselAt(ctrl, front, w, x, y, z);
                    boolean onWall = x == 0 || x == w - 1 || z == 0 || z == w - 1;
                    boolean bottom = y == 0, top = y == height - 1;
                    if (bottom || top) {
                        blocks.put(pos, VESSEL_HULL.get().defaultBlockState());
                    } else if (onWall) {
                        if (pos.equals(ctrl)) {
                            blocks.put(pos, REACTOR_CONTROLLER.get().defaultBlockState()
                                    .setValue(PlantReactorControllerBlock.FACING, front));
                        } else if (x == w - 1 && z == c && y == 2) {
                            blocks.put(pos, COOLANT_PORT.get().defaultBlockState());
                        } else if (x == 0 && z == c && y == 2) {
                            blocks.put(pos, ONLINE_REFUEL_MACHINE.get().defaultBlockState());
                        } else if (y >= 3 && y <= height - 3 && (x >= 2 && x <= w - 3 || z >= 2 && z <= w - 3)) {
                            blocks.put(pos, VESSEL_WINDOW.get().defaultBlockState());
                        } else {
                            blocks.put(pos, VESSEL_HULL.get().defaultBlockState());
                        }
                    } else {
                        blocks.put(pos, ((x + z) % 2 == 0 ? FUEL_NATURAL_U.get() : MOD_GRAPHITE.get()).defaultBlockState());
                    }
                }
            }
        }
        // 3x3 array of 9 roof CRDM towers (total 17m tall!)
        for (int dx : new int[]{-2, 0, 2}) {
            for (int dz : new int[]{-2, 0, 2}) {
                blocks.put(PlantTopologyScanner.vesselAt(ctrl, front, w, c + dx, height, c + dz),
                        CRDM_DRIVE.get().defaultBlockState());
            }
        }
        // CO2 circulator & boiler loop at ahead = 8
        blocks.put(local(5, 2, 8), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 0, 8), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(6, 1, 8), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(6, 2, 8), COOLANT_PUMP.get().defaultBlockState());
        for (int r = 7; r <= 9; r++) blocks.put(local(r, 2, 8), COOLANT_PIPE.get().defaultBlockState());
        addHeatExchangerTowerAt(10, 2, 8, STEAM_GENERATOR.get());
        for (int r = 13; r <= 16; r++) blocks.put(local(r, 2, 8), COOLANT_PIPE.get().defaultBlockState());
        addGiantTurbineAndTowerAt(17, 8, 15);

        var barrel = local(-6, 1, 3);
        blocks.put(barrel.below(), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, forward.getOpposite()));
        var sign1 = local(-3, 1, 3);
        var sign2 = local(-5, 1, 8);
        signAt(sign1);
        signAt(sign2);
        headRing(8,13,17,10,Blocks.SMOOTH_STONE_SLAB);
        addServiceBridge(8,13,4);
        architecture(Exhibit.MAGNOX);
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {

            label(sign1, Component.literal("9x13x9 Magnox"), Component.literal("CO₂ 气冷石墨堆"));
            label(sign2, Component.literal("Online Refueler"), Component.literal("天然铀在线换料"));
            fillBarrel(barrel, FUEL_NATURAL_U.toStack(8), FUEL_LEU.toStack(8), MOD_GRAPHITE.toStack(16), ONLINE_REFUEL_MACHINE.toStack());
            warmReactor(ctrl, CoolantType.CARBON_DIOXIDE, 0.22, 100);
            return built("magnox_plant", ctrl);
        });
    }

    private int buildSmr() {
        // Slender tall 5x13x5 Integral SMR module (Linglong One / NuScale): internal SG & Pressurizer, ZERO primary pipes!
        var ctrl = local(0, 1, 4);
        var front = forward.getOpposite();
        int w = 5, height = 13, c = 2;
        for (int y = 0; y < height; y++) {
            for (int z = 0; z < w; z++) {
                for (int x = 0; x < w; x++) {
                    var pos = PlantTopologyScanner.vesselAt(ctrl, front, w, x, y, z);
                    boolean onWall = x == 0 || x == w - 1 || z == 0 || z == w - 1;
                    boolean bottom = y == 0, top = y == height - 1;
                    if (bottom || top) {
                        blocks.put(pos, VESSEL_HULL.get().defaultBlockState());
                    } else if (onWall) {
                        if (pos.equals(ctrl)) {
                            blocks.put(pos, REACTOR_CONTROLLER.get().defaultBlockState()
                                    .setValue(PlantReactorControllerBlock.FACING, front));
                        } else if (x == w - 1 && z == c && y == 8) {
                            blocks.put(pos, COOLANT_PORT.get().defaultBlockState()); // Clean secondary steam exits upper SG plenum!
                        } else if (y >= 2 && y <= height - 2 && (x == c || z == c)) {
                            blocks.put(pos, VESSEL_WINDOW.get().defaultBlockState());
                        } else {
                            blocks.put(pos, VESSEL_HULL.get().defaultBlockState());
                        }
                    } else if (y <= 7) {
                        blocks.put(pos, ((x + z) % 2 == 0 ? FUEL_LEU.get() : MOD_WATER.get()).defaultBlockState());
                    } else if (y == 8 || y == 9) {
                        if (x == c && z == c) blocks.put(pos, STEAM_GENERATOR.get().defaultBlockState());
                    } else if (y == 10 || y == 11) {
                        if (x == c && z == c) blocks.put(pos, PRESSURIZER.get().defaultBlockState());
                    }
                }
            }
        }
        blocks.put(PlantTopologyScanner.vesselAt(ctrl, front, w, c, height, c), CRDM_DRIVE.get().defaultBlockState());

        // Clean secondary steam drops directly from upper integral SG port (r=2, y=8, ahead=6) to modular 5x5x11 turbine!
        blocks.put(local(3, 8, 6), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(4, 8, 6), COOLANT_PIPE.get().defaultBlockState());
        for (int y = 2; y <= 8; y++) blocks.put(local(5, y, 6), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 2, 6), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(7, 2, 6), COOLANT_PIPE.get().defaultBlockState());
        addGiantTurbineAndTowerAt(8, 6, 11);

        var barrel = local(-4, 1, 3);
        blocks.put(barrel.below(), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, forward.getOpposite()));
        var sign1 = local(-2, 1, 3);
        var sign2 = local(5, 1, 4);
        signAt(sign1);
        signAt(sign2);
        headRing(6,13,5,1,Blocks.IRON_BLOCK);
        headRing(6,14,2,0,Blocks.LIGHT_GRAY_CONCRETE);
        headRing(6,15,1,0,Blocks.POLISHED_ANDESITE);
        architecture(Exhibit.SMR);
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {

            label(sign1, Component.literal("5x13x5 SMR"), Component.literal("一体化小堆 · 玲龙"));
            label(sign2, Component.literal("Zero Primary Pipe"), Component.literal("内置 SG · 自然循环"));
            fillBarrel(barrel, STEAM_GENERATOR.toStack(), PRESSURIZER.toStack(), VESSEL_WINDOW.toStack(8));
            warmReactor(ctrl, CoolantType.PRESSURIZED_WATER, 0.16, 100);
            return built("smr_plant", ctrl);
        });
    }

    private int buildProduction() {
        // Monumental 9x11x9 Dedicated Pu-239 Production Reactor (thick fertile blanket, NO turbine, heat straight to cooling tower!)
        var ctrl = local(0, 1, 4);
        var front = forward.getOpposite();
        int w = 9, height = 11, c = 4;
        for (int y = 0; y < height; y++) {
            for (int z = 0; z < w; z++) {
                for (int x = 0; x < w; x++) {
                    var pos = PlantTopologyScanner.vesselAt(ctrl, front, w, x, y, z);
                    boolean onWall = x == 0 || x == w - 1 || z == 0 || z == w - 1;
                    boolean bottom = y == 0, top = y == height - 1;
                    if (bottom || top) {
                        blocks.put(pos, VESSEL_HULL.get().defaultBlockState());
                    } else if (onWall) {
                        if (pos.equals(ctrl)) {
                            blocks.put(pos, REACTOR_CONTROLLER.get().defaultBlockState()
                                    .setValue(PlantReactorControllerBlock.FACING, front));
                        } else if (x == w - 1 && z == c && y == 2) {
                            blocks.put(pos, COOLANT_PORT.get().defaultBlockState());
                        } else if (y >= 3 && y <= height - 3 && (x >= 2 && x <= w - 3 || z >= 2 && z <= w - 3)) {
                            blocks.put(pos, VESSEL_WINDOW.get().defaultBlockState());
                        } else {
                            blocks.put(pos, VESSEL_HULL.get().defaultBlockState());
                        }
                    } else {
                        boolean innerCore = Math.abs(x - c) <= 1 && Math.abs(z - c) <= 1;
                        blocks.put(pos, (innerCore ? FUEL_MOX.get() : FERTILE_BLANKET.get()).defaultBlockState());
                    }
                }
            }
        }
        for (int dx : new int[]{-2, 0, 2}) {
            for (int dz : new int[]{-2, 0, 2}) {
                blocks.put(PlantTopologyScanner.vesselAt(ctrl, front, w, c + dx, height, c + dz),
                        CRDM_DRIVE.get().defaultBlockState());
            }
        }
        // Sodium primary -> Intermediate HX -> direct rejection to 15x21x15 Hyperbolic Cooling Tower (NO turbine!)
        blocks.put(local(5, 2, 8), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(6, 0, 8), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(6, 1, 8), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(local(6, 2, 8), COOLANT_PUMP.get().defaultBlockState());
        blocks.put(local(7, 2, 8), COOLANT_PIPE.get().defaultBlockState());
        addHeatExchangerTowerAt(8, 2, 8, INTERMEDIATE_HX.get());
        blocks.put(local(11, 2, 8), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(12, 2, 8), COOLANT_PIPE.get().defaultBlockState());
        blocks.put(local(12, 1, 8), COOLANT_PIPE.get().defaultBlockState());
        for (int r = 12; r <= 20; r++) blocks.put(local(r, 0, 8), COOLANT_PIPE.get().defaultBlockState());
        var basinPos = local(21, 0, 8);
        blocks.put(basinPos, CONDENSER_BASIN.get().defaultBlockState());
        for (int y = 1; y <= CoolingTowerStructure.DEFAULT_HEIGHT; y++) reservedAir.add(basinPos.above(y));
        for (var off : CoolingTowerStructure.flagshipOffsets()) {
            blocks.put(basinPos.offset(off), COOLING_TOWER_SHELL.get().defaultBlockState());
        }

        // Supply barrel + bedside Nuclide Analyzer to inspect bred Pu-239 samples immediately!
        var barrel = local(-6, 1, 3);
        blocks.put(barrel.below(), RadiationContent.CONCRETE.get().defaultBlockState());
        blocks.put(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, forward.getOpposite()));
        blocks.put(barrel.above(), com.nucleolab.sample.SampleContent.ANALYZER.get().defaultBlockState());
        var sign1 = local(-3, 1, 3);
        var sign2 = local(12, 1, 5);
        signAt(sign1);
        signAt(sign2);
        horizontalChannels(8,-5,6,3);
        addServiceBridge(8,11,3);
        architecture(Exhibit.PRODUCTION);
        if (!place()) return 0;
        return PlannedPlacement.finish(() -> {

            label(sign1, Component.literal("9x11x9 Breeder"), Component.literal("专用 Pu-239 生产堆"));
            label(sign2, Component.literal("No Turbine · Heat Sink"), Component.literal("余热直排冷却塔"));
            fillBarrel(barrel, FUEL_MOX.toStack(8), FERTILE_BLANKET.toStack(16), INTERMEDIATE_HX.toStack());
            warmReactor(ctrl, CoolantType.LIQUID_SODIUM, 0.24, 160);
            return built("production_reactor", ctrl);
        });
    }

    private void warmReactor(BlockPos ctrlPos, CoolantType coolant, double rodInsertion, int steps) {
        if (level.getBlockEntity(ctrlPos) instanceof PlantReactorControllerBlockEntity core) {
            core.configure(coolant, rodInsertion, true);
            for (int i = 0; i < steps; i++) core.advance(0.25);
        }
    }

    private void signAt(BlockPos pos) {
        blocks.put(pos, Blocks.DARK_OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION,
                RotationSegment.convertToSegment(forward.getOpposite())));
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

    private void fillBarrel(BlockPos pos, ItemStack... extras) {
        if (level.getBlockEntity(pos) instanceof BarrelBlockEntity barrel) {
            barrel.setItem(0, GuideContent.NOTEBOOK.toStack());
            barrel.setItem(1, RadiationContent.GEIGER.toStack());
            barrel.setItem(2, RadiationContent.DOSIMETER.toStack());
            for (int i = 0; i < extras.length; i++) barrel.setItem(i + 3, extras[i]);
        }
    }

    private boolean place() {
        for (var pos : blocks.keySet()) {
            if (!level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos)
                    || !level.isLoaded(pos) || !level.mayInteract(player, pos) || !clear(pos)) {
                source.sendFailure(Component.translatable("command.nucleolab.blocked", pos.getX(), pos.getY(), pos.getZ()));
                return false;
            }
        }
        for (var pos : reservedAir) {
            if (!level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos)
                    || !level.isLoaded(pos) || !level.mayInteract(player, pos) || !clear(pos)) {
                source.sendFailure(Component.translatable("command.nucleolab.blocked", pos.getX(), pos.getY(), pos.getZ()));
                return false;
            }
        }
        return PlannedPlacement.replaceable(source,level,blocks);
    }

    private boolean clear(BlockPos pos) {
        var old = level.getBlockState(pos);
        if (!old.canBeReplaced() || !old.getFluidState().isEmpty() || old.hasBlockEntity()) return false;
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(pos), e -> !e.isSpectator()).isEmpty();
    }

    private int built(String type, BlockPos pos) {
        source.sendSuccess(() -> Component.translatable("command.nucleolab." + type, pos.getX(), pos.getY(), pos.getZ()), false);
        return 1;
    }
}
