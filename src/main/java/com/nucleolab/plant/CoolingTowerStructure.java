package com.nucleolab.plant;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import static com.nucleolab.plant.PlantContent.*;

/**
 * Mathematical true-curved hyperbolic cooling tower geometry & validator.
 * Flagship realistic Steve-scale tower: 15m base diameter x 21m tall, pinching smoothly
 * to a ~9m waist at y=14 and flaring out to ~13m at the open crown (y=20), with walkable
 * open air-intake colonnade arches at y=0..3 so players can enter the condensation rain hall!
 */
public final class CoolingTowerStructure {
    public static final int DEFAULT_HEIGHT = 21;
    public static final double WAIST_Y = 14.0;
    public static final double WAIST_RADIUS = 4.4;
    public static final double HYPERBOLA_B = 11.2;

    public record TowerStatus(boolean valid, int height, int shellBlocks, float crownRadius) {}

    private CoolingTowerStructure() {}

    public static double radiusAt(int y) {
        double dy = (y - WAIST_Y) / HYPERBOLA_B;
        return WAIST_RADIUS * Math.sqrt(1.0 + dy * dy);
    }

    /** Returns every block offset (dx, y, dz) forming the flagship 15x21x15 hyperbolic shell. */
    public static List<BlockPos> flagshipOffsets() {
        var list = new ArrayList<BlockPos>();
        for (int y = 0; y < DEFAULT_HEIGHT; y++) {
            double r = radiusAt(y);
            int bound = (int) Math.ceil(r) + 1;
            for (int dx = -bound; dx <= bound; dx++) {
                for (int dz = -bound; dz <= bound; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (Math.abs(d - r) <= 0.62) {
                        // Open walkable diagonal support colonnade at y=0..2
                        if (y <= 2) {
                            double angle = Math.atan2(dz, dx);
                            int sector = (int) Math.floor((angle + Math.PI) / (Math.PI / 4.0));
                            // Leave wide 4-block walkable arched entrances on cardinal sides
                            boolean cardinalGap = Math.abs(dx) <= 2 || Math.abs(dz) <= 2;
                            if (cardinalGap && y <= 2) continue;
                            if (y == 1 && sector % 2 == 0) continue;
                        }
                        list.add(new BlockPos(dx, y, dz));
                    }
                }
            }
        }
        return list;
    }

    public static TowerStatus inspect(ServerLevel level, BlockPos basinPos) {
        var island=IslandWorks.basin(level,basinPos);
        if(island!=null)return island;
        int shellCount = 0;
        int topY = 0;
        for (int y = 3; y <= 24; y++) {
            int ringCount = 0;
            for (int dx = -9; dx <= 9; dx++) {
                for (int dz = -9; dz <= 9; dz++) {
                    var p = basinPos.offset(dx, y, dz);
                    if (level.isLoaded(p) && level.getBlockState(p).is(COOLING_TOWER_SHELL.get())) {
                        ringCount++;
                    }
                }
            }
            if (ringCount >= 16) {
                shellCount += ringCount;
                topY = y;
            } else if (y > 6 && topY > 0) {
                break;
            }
        }
        // Check open sky crown directly above the condenser basin
        boolean openCenter = true;
        for (int y = 1; y <= Math.max(15, topY + 1); y++) {
            var p = basinPos.above(y);
            if (!level.isLoaded(p) || !level.getBlockState(p).isAir()) {
                openCenter = false;
                break;
            }
        }
        int height = topY + 1;
        boolean valid = openCenter && height >= 15 && shellCount >= 220;
        return new TowerStatus(valid, height, shellCount, (float) radiusAt(Math.max(14, topY)));
    }
}
