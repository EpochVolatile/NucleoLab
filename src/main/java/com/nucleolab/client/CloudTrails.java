package com.nucleolab.client;

import com.nucleolab.particle.CloudChamberBlockEntity;
import com.nucleolab.particle.SyncCloudChamberPayload;
import com.nucleolab.physics.particle.ParticleTrack;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;

/** A view belongs to one loaded block entity. Replaced or unloaded instruments cannot inherit trails. */
final class CloudTrails {
    private static final WeakHashMap<CloudChamberBlockEntity, CloudTrails> WINDOWS = new WeakHashMap<>();
    private final ArrayDeque<Trail> trails = new ArrayDeque<>();
    private int field;
    private boolean active;
    static boolean active(CloudChamberBlockEntity be) {
        var view=WINDOWS.get(be);
        return view!=null && view.active;
    }

    @FunctionalInterface interface Strip {
        void quad(double x0, double z0, double x1, double z1, double x2, double z2, double x3, double z3);
    }

    record Trail(ParticleTrack track, long birth) {
        double opacity(double time) {
            return Math.clamp(1 - (time - birth) / 63.0, 0, 1);
        }

        int visible(double time) {
            return (int) Math.ceil(Math.clamp((time - birth + 1) / 4.0, 0, 1) * track.points().size());
        }

        // Consecutive segments share one edge. Separate caps would leave cracks on the outside of each bend.
        void draw(double now, double cx, double cz, double scale, double halfWidth, Strip strip) {
            var points = track.points();
            int count = visible(now);
            double l = 0, t = 0, r = 0, b = 0;
            for (int i = 0; i < count; i++) {
                var before = points.get(Math.max(0, i - 1));
                var after = points.get(Math.min(count - 1, i + 1));
                double vx = after.x() - before.x(), vz = after.z() - before.z();
                double ratio = halfWidth / Math.max(1e-9, Math.hypot(vx, vz));
                double dx = vz * ratio, dz = -vx * ratio;
                double x = cx + points.get(i).x() * scale, z = cz + points.get(i).z() * scale;
                if (i > 0) strip.quad(l, t, r, b, x - dx, z - dz, x + dx, z + dz);
                l = x + dx; t = z + dz;
                r = x - dx; b = z - dz;
            }
        }
    }

    static void receive(SyncCloudChamberPayload.Received event) {
        var world = Minecraft.getInstance().level;
        var batch = event.batch;
        if (world == null || !world.isLoaded(batch.pos())
                || !(world.getBlockEntity(batch.pos()) instanceof CloudChamberBlockEntity be)) return;
        var view = WINDOWS.computeIfAbsent(be, key -> new CloudTrails());
        if (view.field != batch.halfTesla() || !batch.active()) view.trails.clear();
        view.active=batch.active();
        view.field = batch.halfTesla();
        for (var track : batch.tracks()) {
            if (view.trails.size() == 24) view.trails.removeFirst();
            view.trails.add(new Trail(track, world.getGameTime()));
        }
    }

    static Collection<Trail> at(CloudChamberBlockEntity entity, double now) {
        var view = WINDOWS.get(entity);
        if (view == null) return List.of();
        while (!view.trails.isEmpty() && view.trails.getFirst().opacity(now) <= 0) view.trails.removeFirst();
        return view.trails;
    }
}
