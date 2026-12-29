package com.nucleolab.light;

import com.nucleolab.physics.climate.LightCycle.Fixture;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.*;

/** One geometry for model generation, block picking and physical contact.
 * Dimensions in sixteenths of a metre. North is the front of a panel. */
public record LightMesh(List<Part> parts, VoxelShape shape) {
    public record Part(float x, float y, float z, float x2, float y2, float z2, String material) {
        Part turn() { return new Part(16-z2, y, x, 16-z, y2, x2, material); }
    }
    public static final class Build {
        final ArrayList<Part> parts = new ArrayList<>();
        public void box(double x, double y, double z, double x2, double y2, double z2, String material) {
            parts.add(new Part((float)x, (float)y, (float)z, (float)x2, (float)y2, (float)z2, material));
        }
        public void disc(double y, double height, double r, String material) {
            double edge = r * .5;
            box(8-r, y, 8-edge, 8+r, y+height, 8+edge, material);
            box(8-edge, y, 8-r, 8+edge, y+height, 8-edge, material);
            box(8-edge, y, 8+edge, 8+edge, y+height, 8+r, material);
            for (int side : new int[]{-1, 1}) for (int end : new int[]{-1, 1}) {
                double a = side < 0 ? 8-r*.75 : 8+edge, b = end < 0 ? 8-r*.75 : 8+edge;
                box(a, y, b, a+r*.25, y+height, b+r*.25, material);
            }
        }
        public LightMesh draw(int turns) {
            var rotated = new ArrayList<Part>(parts.size());
            var shape = Shapes.empty();
            for (Part p : parts) {
                for (int i=0; i<turns; i++) p = p.turn();
                rotated.add(p);
                shape = Shapes.joinUnoptimized(shape, Block.box(p.x,p.y,p.z,p.x2,p.y2,p.z2), BooleanOp.OR);
            }
            return new LightMesh(List.copyOf(rotated), shape.optimize());
        }
    }

    public static int orientation(Direction face) {
        return switch (face) { case EAST -> 1; case SOUTH -> 2; case WEST -> 3; default -> 0; };
    }
    private static final LightMesh[] TORCHES = new LightMesh[5], CABLES = new LightMesh[64];
    private static final LightMesh[][] UNITS = new LightMesh[4][4];
    static {
        var torch = new Build();
        torch.box(7,0,7,9,7,9,"stem");
        torch.box(6.75,7,6.75,9.25,8,9.25,"strap");
        torch.box(7,8,7,9,10,9,"lens");
        TORCHES[4] = torch.draw(0);
        var bracket = new Build();
        bracket.box(6.5,3,14,9.5,5,16,"strap");
        for (int i=0;i<4;i++) bracket.box(7,4+i*1.75,13-i*.875,9,5.75+i*1.75,15-i*.875,"stem");
        bracket.box(6.75,10.5,9.75,9.25,11.25,12.25,"strap");
        bracket.box(7,11.25,10,9,13.25,12,"lens");
        for (int i=0;i<4;i++) {
            TORCHES[i] = bracket.draw(i);
            UNITS[0][i] = strip().draw(i);
            UNITS[1][i] = bay().draw(i);
            UNITS[2][i] = flood().draw(i);
            UNITS[3][i] = panel().draw(i);
        }
        for (int i=0;i<64;i++) CABLES[i] = conduit(i).draw(0);
    }
    public static LightMesh unit(Fixture f, Direction d) {
        return UNITS[f == null ? 3 : f.ordinal()][orientation(d)];
    }
    public static LightMesh torch(Direction d) { return TORCHES[d == Direction.UP ? 4 : orientation(d)]; }
    public static LightMesh cable(int mask) { return CABLES[mask]; }

    // L600 sealed linear fitting. 665 × 80 × 85 mm class, end clips, opal cover and ceiling socket.
    private static Build strip() {
        var b = new Build();
        b.box(2.68,14.13,7.36,13.32,14.71,8.64,"ceramic");
        b.box(2.96,13.35,7.45,13.04,14.13,8.55,"lens");
        for (double x : new double[]{2.68,12.945}) b.box(x,13.46,7.37,x+.375,14.15,8.63,"metal");
        for (double x : new double[]{3.72,11.91}) b.box(x,14.68,7.42,x+.375,15.16,8.58,"carbon");
        b.box(6.75,14.71,7.05,9.25,16,8.95,"metal");
        b.box(7,15.45,6.8,9,15.82,7.08,"strap");
        return b;
    }
    // Ribbed circular high bay. 457 mm diameter × 150 mm optical body excluding the hanger.
    private static Build bay() {
        var b = new Build();
        b.disc(10.6,.38,3,"lens");
        b.disc(10.98,.52,3.65625,"ceramic");
        b.disc(11.5,.32,3.28,"metal");
        for (int k=-4;k<=4;k++) {
            double reach = Math.abs(k)>3 ? 1.55 : Math.abs(k)>2 ? 2.32 : 2.84;
            b.box(7.82+.62*k,11.82,8-reach,8.18+.62*k,12.47,8+reach,"carbon");
        }
        b.box(6.25,12.47,6.48,9.75,13,9.52,"metal");
        b.box(7.38,13,7.38,8.62,15.5,8.62,"carbon");
        b.box(7.15,13.1,7.15,8.85,13.48,8.85,"strap");
        b.box(6.6,15.5,6.6,9.4,16,9.4,"ceramic");
        return b;
    }

    // A shallow 457 × 335 × 39 mm face plus a separate steel yoke and cable gland.
    private static Build flood() {
        var b = new Build();
        b.box(4.34375,1.88,7.94,11.65625,7.24,8.375,"carbon");
        b.box(4.34375,1.88,7.75,11.65625,2.22,7.94,"metal");
        b.box(4.34375,6.9,7.75,11.65625,7.24,7.94,"metal");
        for (double x : new double[]{4.34375,11.31625}) b.box(x,2.22,7.75,x+.34,6.9,7.94,"metal");
        for (int i=0; i<3; i++) for (int j=0; j<2; j++) {
            double x = 4.78+2.18*i, y = 2.34+2.29*j;
            b.box(x,y,7.75,x+2.06,y+2.11,7.94,"lens");
        }
        for (int i=0; i<7; i++) b.box(5+i,2.3,8.375,5.42+i,6.77,8.6,"metal");
        for (double x : new double[]{3.72,11.9}) b.box(x,.6,7.42,x+.38,5.16,8.89,"carbon");
        b.box(3.72,0,7.28,12.28,.6,8.94,"metal");
        b.box(3.56,4,7.55,4.34375,4.98,8.62,"strap");
        b.box(11.65625,4,7.55,12.44,4.98,8.62,"strap");
        b.box(7.42,.6,8.62,8.58,2.8,9.46,"carbon");
        b.box(7.23,2.52,8.375,8.77,3.25,9.59,"strap");
        return b;
    }

    // Cabinet envelope 600 × 800 × 300 mm. Plinth, sockets and controls project separately.
    private static Build panel() {
        var b = new Build();
        b.box(2,0,4.2,14,1,11.8,"carbon");
        b.box(3.2,1,6.05,12.8,13.8,10.4,"metal");
        b.box(3.2,1,5.6,12.8,13.8,6.05,"ceramic");
        for (double y : new double[]{2.16,10.62}) {
            b.box(3.01,y,5.69,3.46,y+1.61,6.38,"carbon");
            b.box(11.92,y+.38,5.32,12.5,y+.96,5.6,"strap");
        }
        b.box(3.85,8,5.14,11.67,13.01,5.6,"carbon");
        b.box(4.25,8.5,4.98,11.24,12.61,5.14,"readout");
        b.box(4,3.75,4.85,6.75,7.25,5.6,"carbon");
        b.box(4.5,4.5,4.1,6.25,6.45,4.85,"handle");
        for (int i=0; i<3; i++) {
            b.box(7.25+i*1.63,4,5.1,8.45+i*1.63,7,5.6,"metal");
            b.box(7.45+i*1.63,4.75,4.73,8.25+i*1.63,5.75,5.1,i==0?"strap":"lens");
        }
        b.box(6.65,13.8,6.65,9.35,16,9.35,"carbon");
        b.box(0,6.8,6.8,3.2,9.2,9.2,"carbon");
        b.box(12.8,6.8,6.8,16,9.2,9.2,"carbon");
        b.box(6.8,6.8,10.4,9.2,9.2,16,"carbon");
        for (double x : new double[]{.65,14.8}) b.box(x,6.7,6.7,x+.55,9.3,9.3,"strap");
        for (int j=0;j<4;j++) b.box(4,4+j*1.3,10.4,5.4,4.5+j*1.3,11,"carbon");
        return b;
    }

    // 100 × 100 mm straight trunking on a metre grid, with enlarged couplers.
    private static Build conduit(int mask) {
        var b = new Build();
        b.box(6.8,6.8,6.8,9.2,9.2,9.2,"metal");
        for (var d : Direction.values()) if ((mask & 1 << d.ordinal()) != 0) {
            double x=d.getStepX(), y=d.getStepY(), z=d.getStepZ();
            for (int i=0;i<3;i++) {
                double a=i==0?1.2:i==1?3:4, u=i==0?3:i==1?4:8, r=i==1?1.05:.8;
                double cx=8+(a+u)*x/2, cy=8+(a+u)*y/2, cz=8+(a+u)*z/2;
                double dx=x==0?r:(u-a)/2, dy=y==0?r:(u-a)/2, dz=z==0?r:(u-a)/2;
                b.box(cx-dx,cy-dy,cz-dz,cx+dx,cy+dy,cz+dz,i==1?"strap":"jacket");
            }
        }
        return b;
    }
}
