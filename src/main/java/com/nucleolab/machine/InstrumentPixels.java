package com.nucleolab.machine;

/**
 * One block, one 16-pixel lattice. Later details inlay earlier material or cut an
 * opening. Merging equal voxels before export keeps the mesh free of overlapping
 * solids. Nothing is rebuilt during rendering, ray tracing or entity movement.
 */
final class InstrumentPixels {
    static final String STEEL = "iron", GRAPHITE = "carbon", PORCELAIN = "ceramic",
            COPPER = "brass", DISPLAY = "dial", TRACE = "signal", GRILLE = "vent",
            GLASS = "window", TEAL = "teal", AMBER = "amber", RED = "oxide",
            COBALT = "cobalt", ALLOY = "alloy", GOLD = "gold", CASING = "housing";

    private final String[] cells = new String[16 * 16 * 16];

    // Origin at the lower north-west corner. Dimensions are width, height, depth.
    void box(String material, int x, int y, int z, int width, int height, int depth) {
        if ((x | y | z) < 0 || width < 1 || height < 1 || depth < 1
                || x + width > 16 || y + height > 16 || z + depth > 16)
            throw new IllegalArgumentException("Part outside instrument at " + x + "," + y + "," + z);
        for (int k = z; k < z + depth; k++)
            for (int j = y; j < y + height; j++)
                java.util.Arrays.fill(cells, index(x, j, k), index(x + width, j, k), material);
    }

    void plinth(String material, int width, int depth, int height) {
        int x = (16 - width) / 2, z = (16 - depth) / 2;
        box(GRAPHITE, x + 1, 0, z + 1, width - 2, height, depth - 2);
        box(material, x, height - 1, z, width, 1, depth);
    }

    void panel(int x, int y, int z, int width, int height) {
        box(GRAPHITE, x, y, z, width, height, 1);
        box(DISPLAY, x + 1, y + 1, z, width - 2, height - 2, 1);
    }

    // The rear mounting plate mates with the surrounding multiblock wall.
    void mount(int width, int depth) {
        box(CASING, (16 - width) / 2, 0, 16 - depth, width, 16, depth);
    }

    void drum(String finish, int x, int y, int z, int diameter, int height) {
        ring(finish, x, y, z, diameter, 0, height);
    }

    void ring(String finish, int x, int y, int z, int diameter, int hole, int height) {
        round(finish, x, y, z, diameter, hole, height, Axis.Y);
    }

    void barrel(String finish, int x, int y, int z, int diameter, int hole, int length) {
        round(finish, x, y, z, diameter, hole, length, Axis.X);
    }

    void portal(String finish, int x, int y, int z, int diameter, int hole, int length) {
        round(finish, x, y, z, diameter, hole, length, Axis.Z);
    }

    private enum Axis { X, Y, Z }

    // The axial coordinate is the start of the extrusion. The other two
    // coordinates are its centre. Use doubled centres for even diameters.
    private void round(String finish, int x, int y, int z, int diameter, int hole, int length, Axis axis) {
        int radius = diameter / 2;
        for (int a = -radius; a < radius; a++) {
            for (int b = -radius; b < radius; b++) {
                int r2 = (2*a+1)*(2*a+1) + (2*b+1)*(2*b+1);
                if (r2 > diameter*diameter || r2 < hole*hole) continue;
                switch (axis) {
                    case X -> box(finish, x, y+a, z+b, length, 1, 1);
                    case Y -> box(finish, x+a, y, z+b, 1, length, 1);
                    case Z -> box(finish, x+a, y+b, z, 1, 1, length);
                }
            }
        }
    }

    private static int index(int x, int y, int z) { return x + 16 * y + 256 * z; }

    private boolean same(String material, int x, int y, int z, int endX, int endY) {
        for (int j = y; j < endY; j++)
            for (int i = x; i < endX; i++)
                if (!material.equals(cells[index(i,j,z)])) return false;
        return true;
    }

    void emit(InstrumentGeometry.Parts target) {
        for (int z = 0; z < 16; z++) for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            String material = cells[index(x,y,z)];
            if (material == null) continue;
            int u = x+1, v = y+1, w = z+1;
            while (u < 16 && material.equals(cells[index(u,y,z)])) u++;
            while (v < 16 && same(material, x, v, z, u, v+1)) v++;
            while (w < 16 && same(material, x, y, w, u, v)) w++;
            target.part(x, y, z, u, v, w, material, 0);
            box(null, x, y, z, u-x, v-y, w-z);
        }
    }
}
