package com.nucleolab.geometry;

import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.ArrayVoxelShape;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import static java.lang.Math.*;

/** Rasterize stationary hardware once per design, never in the movement loop.
 * Each result fits its own block cell, including tall or overhanging parts. */
public final class FittingVoxels extends FittingGeometry {
    private static final int N = 8;
    private static final float HALF = .5f/N;
    private record Key(MonumentalKind kind, boolean variant, Direction forward) {}
    private static final Map<Key, Map<BlockPos,VoxelShape>> CACHE = new ConcurrentHashMap<>();

    private static final class Cell extends ArrayVoxelShape {
        private static final double[] POINTS = java.util.stream.IntStream.rangeClosed(0,N)
                .mapToDouble(i -> (double)i/N).toArray();
        Cell(BitSetDiscreteVoxelShape bits) { super(bits, POINTS, POINTS, POINTS); }
    }

    private final Matrix4fStack pose = new Matrix4fStack(8);
    private final Map<BlockPos,BitSetDiscreteVoxelShape> cells = new HashMap<>();
    private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

    private FittingVoxels(Direction forward) {
        super(false, 0);
        pose.translate(.5f,0,.5f).rotateY((float)toRadians(180-forward.toYRot()));
    }

    public static Map<BlockPos,VoxelShape> of(MonumentalKind kind, boolean variant, Direction forward) {
        return CACHE.computeIfAbsent(new Key(kind, variant, forward), key -> {
            var raster = new FittingVoxels(key.forward);
            raster.draw(key.kind, key.variant);
            Map<BlockPos,VoxelShape> result = new HashMap<>();
            raster.cells.forEach((p,bits) -> result.put(p, new Cell(bits)));
            return Map.copyOf(result);
        });
    }

    @Override protected void push() { pose.pushMatrix(); }
    @Override protected void pop() { pose.popMatrix(); }
    @Override protected void rotate(Quaternionf rotation) { pose.rotate(rotation); }
    @Override protected void translate(double x, double y, double z) { pose.translate((float)x,(float)y,(float)z); }
    @Override protected void scale(float x, float y, float z) { pose.scale(x,y,z); }
    @Override protected void glow() {}

    @FunctionalInterface private interface Solid { boolean contains(double x, double y, double z); }

    private void sample(double x, double y, double z, double u, double v, double w, Solid solid) {
        var lo = new Vector3f();
        var hi = new Vector3f();
        pose.transformAab((float)x,(float)y,(float)z,(float)u,(float)v,(float)w,lo,hi);
        var inv = new Matrix4f(pose).invert();
        var q = new Vector3f();
        for (int i=(int)floor(lo.x*N); i<ceil(hi.x*N); i++)
            for (int j=max(0,(int)floor(lo.y*N)); j<ceil(hi.y*N); j++)
                for (int k=(int)floor(lo.z*N); k<ceil(hi.z*N); k++) {
                    inv.transformPosition(i/(float)N+HALF, j/(float)N+HALF, k/(float)N+HALF, q);
                    if (!solid.contains(q.x,q.y,q.z)) continue;
                    cursor.set(Math.floorDiv(i,N),Math.floorDiv(j,N),Math.floorDiv(k,N));
                    var bits = cells.get(cursor);
                    if (bits == null) {
                        bits = new BitSetDiscreteVoxelShape(N,N,N);
                        cells.put(cursor.immutable(),bits);
                    }
                    bits.fill(Math.floorMod(i,N),j%N,Math.floorMod(k,N));
                }
    }

    @Override protected void box(double x, double y, double z, double w, double h, double d, int rgb) {
        double a = max(HALF,w/2), b = max(HALF,h/2), c = max(HALF,d/2);
        sample(x-a,y-b,z-c,x+a,y+b,z+c,(i,j,k) -> abs(i-x)<=a && abs(j-y)<=b && abs(k-z)<=c);
    }

    @Override protected void drum(double x, double low, double z, double r, double high, int rgb) {
        sample(x-r,low,z-r,x+r,high,z+r,(i,j,k) -> j>=low && j<=high
                && max(abs(i-x),abs(k-z))<=r && abs(i-x)+abs(k-z)<=r*sqrt(2));
    }

    // Measure radius in the same regular polygon as the visible metal, including
    // partial arcs. The central bore and the open sector are never filled.
    private static double radius(double x, double z, double arc) {
        double a = atan2(z,x);
        if (a < 0) a += 2*PI;
        if (a > arc) return Double.POSITIVE_INFINITY;
        double step = 2*PI/FACETS;
        return sqrt(x*x+z*z)*cos(a%step-step/2)/cos(step/2);
    }

    @Override protected void flange(double inner, double outer, double y, double height, int metal, int rim, double arc) {
        sample(-outer,y,-outer,outer,y+height,outer,(x,h,z) -> {
            if (h<y || h>y+height) return false;
            double r = radius(x,z,arc);
            double bevel = max(0,h-y-height+min((outer-inner)*.23,height*.35));
            return r>=inner+bevel && r<=outer-bevel;
        });
    }

    @Override protected void band(double r, double y, double endR, double endY, int color, boolean split, double arc) {
        double dx=endR-r, dy=endY-y, len2=dx*dx+dy*dy;
        double outer=max(r,endR)+HALF, inner=max(0,min(r,endR)-HALF);
        sample(-outer,min(y,endY)-HALF,-outer,outer,max(y,endY)+HALF,outer,(x,h,z) -> {
            double d=x*x+z*z;
            if (d>outer*outer || d<inner*inner*.98) return false;
            double rho=radius(x,z,arc);
            if (!Double.isFinite(rho)) return false;
            double s=Math.clamp(((rho-r)*dx+(h-y)*dy)/len2,0,1);
            double dr=rho-r-s*dx, dh=h-y-s*dy;
            return dr*dr+dh*dh<=HALF*HALF+1e-7;
        });
    }
}
