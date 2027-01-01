package com.nucleolab.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Eliminates overlapping cuboids and coplanar Z-fighting on 16x16x16 procedural block models.
 * Later boxes cleanly overwrite earlier boxes on the voxel grid, then greedy-meshing merges
 * adjacent same-finish voxels into minimal non-overlapping axis-aligned cuboids.
 */
final class VoxelClean {
    private VoxelClean() {}

    static List<int[]> clean(List<int[]> pieces) {
        if (pieces.size() <= 1) return pieces;
        int[][][] grid = new int[16][16][16];
        for (int[][] plane : grid) for (int[] row : plane) Arrays.fill(row, -1);
        List<int[]> passthrough = new ArrayList<>();
        boolean anyGrid = false;
        for (int[] b : pieces) {
            int x0 = b[0], y0 = b[1], z0 = b[2], x1 = b[3], y1 = b[4], z1 = b[5], finish = b[6];
            if (x0 < 0 || y0 < 0 || z0 < 0 || x1 > 16 || y1 > 16 || z1 > 16 || x0 >= x1 || y0 >= y1 || z0 >= z1) {
                passthrough.add(b);
                continue;
            }
            anyGrid = true;
            for (int x = x0; x < x1; x++)
                for (int y = y0; y < y1; y++)
                    for (int z = z0; z < z1; z++)
                        grid[x][y][z] = finish;
        }
        if (!anyGrid) return pieces;
        boolean[][][] used = new boolean[16][16][16];
        List<int[]> out = new ArrayList<>(pieces.size());
        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    int f = grid[x][y][z];
                    if (f < 0 || used[x][y][z]) continue;
                    int x1 = x + 1;
                    while (x1 < 16 && !used[x1][y][z] && grid[x1][y][z] == f) x1++;
                    int z1 = z + 1;
                    outerZ:
                    while (z1 < 16) {
                        for (int ix = x; ix < x1; ix++)
                            if (used[ix][y][z1] || grid[ix][y][z1] != f) break outerZ;
                        z1++;
                    }
                    int y1 = y + 1;
                    outerY:
                    while (y1 < 16) {
                        for (int iz = z; iz < z1; iz++)
                            for (int ix = x; ix < x1; ix++)
                                if (used[ix][y1][iz] || grid[ix][y1][iz] != f) break outerY;
                        y1++;
                    }
                    for (int iy = y; iy < y1; iy++)
                        for (int iz = z; iz < z1; iz++)
                            for (int ix = x; ix < x1; ix++)
                                used[ix][iy][iz] = true;
                    out.add(new int[]{x, y, z, x1, y1, z1, f});
                }
            }
        }
        out.addAll(passthrough);
        return out;
    }

    record FloatBox(float x0, float y0, float z0, float x1, float y1, float z1, String material) {}

    /**
     * Eliminates coplanar Z-fighting on fractional-coordinate procedural models (e.g. LightMesh, ArcSection).
     * Drops exact earlier duplicates and micro-insets any earlier box face that shares a plane with a
     * later overlapping box so OpenGL depth testing never shimmers.
     */
    static List<FloatBox> deZFight(List<FloatBox> input) {
        int n = input.size();
        if (n <= 1) return input;
        float[][] coords = new float[n][6];
        String[] mats = new String[n];
        boolean[] drop = new boolean[n];
        for (int i = 0; i < n; i++) {
            var b = input.get(i);
            coords[i][0] = b.x0; coords[i][1] = b.y0; coords[i][2] = b.z0;
            coords[i][3] = b.x1; coords[i][4] = b.y1; coords[i][5] = b.z1;
            mats[i] = b.material;
        }
        final float EPS = 0.003f, INSET = 0.004f;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                float[] a = coords[i], b = coords[j];
                if (Math.abs(a[0] - b[0]) < EPS && Math.abs(a[1] - b[1]) < EPS && Math.abs(a[2] - b[2]) < EPS
                        && Math.abs(a[3] - b[3]) < EPS && Math.abs(a[4] - b[4]) < EPS && Math.abs(a[5] - b[5]) < EPS) {
                    drop[i] = true;
                    break;
                }
                float ox = Math.min(a[3], b[3]) - Math.max(a[0], b[0]);
                float oy = Math.min(a[4], b[4]) - Math.max(a[1], b[1]);
                float oz = Math.min(a[5], b[5]) - Math.max(a[2], b[2]);
                if (ox <= 1e-4f || oy <= 1e-4f || oz <= 1e-4f) continue;
                // Micro-inset any coplanar face on the earlier box so the later box wins cleanly.
                if (Math.abs(a[0] - b[0]) < EPS && a[3] - a[0] > 0.02f) a[0] += INSET;
                if (Math.abs(a[3] - b[3]) < EPS && a[3] - a[0] > 0.02f) a[3] -= INSET;
                if (Math.abs(a[1] - b[1]) < EPS && a[4] - a[1] > 0.02f) a[1] += INSET;
                if (Math.abs(a[4] - b[4]) < EPS && a[4] - a[1] > 0.02f) a[4] -= INSET;
                if (Math.abs(a[2] - b[2]) < EPS && a[5] - a[2] > 0.02f) a[2] += INSET;
                if (Math.abs(a[5] - b[5]) < EPS && a[5] - a[2] > 0.02f) a[5] -= INSET;
            }
        }
        List<FloatBox> out = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            if (drop[i]) continue;
            float[] a = coords[i];
            if (a[3] > a[0] && a[4] > a[1] && a[5] > a[2])
                out.add(new FloatBox(a[0], a[1], a[2], a[3], a[4], a[5], mats[i]));
        }
        return out;
    }
}
