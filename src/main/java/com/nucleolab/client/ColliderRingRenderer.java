package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nucleolab.NucleoLab;
import com.nucleolab.collider.ColliderControllerBlockEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static com.nucleolab.collider.ColliderControllerBlockEntity.FLIGHT_TICKS;

/** Bunches start above the controller and meet over the opposing detector after one and a half turns. */
public final class ColliderRingRenderer implements BlockEntityRenderer<ColliderControllerBlockEntity> {
    private static final RenderType LIGHT = RenderType.entityTranslucent(NucleoLab.id("textures/effect/luminous.png"), false);
    private static final double TURN = Math.PI * 2;

    public ColliderRingRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public AABB getRenderBoundingBox(ColliderControllerBlockEntity unit) {
        return new AABB(unit.center()).inflate(1.5, 1.1, 1.5);
    }

    @Override public void render(ColliderControllerBlockEntity unit, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (unit.getLevel() == null || unit.firedAt() < 0) return;
        double age = unit.getLevel().getGameTime() - unit.firedAt() + partial;
        if (age < 0 || age > FLIGHT_TICKS + 9) return;
        var out = buffers.getBuffer(LIGHT);
        var shift = unit.center().subtract(unit.getBlockPos());
        pose.pushPose();
        pose.translate(.5 + shift.getX(), 1.13, .5 + shift.getZ());
        double start = Math.atan2(-shift.getZ(), -shift.getX());
        if (age < FLIGHT_TICKS) {
            for (int k = 0; k < 72; k++) {
                beam(out, pose.last(), onRing(TURN*k/72, 0), onRing(TURN*(k+1)/72, 0), .015, 0x609dff, 150);
            }
            for (int sign : new int[]{-1, 1}) {
                int tint = sign == 1 ? 0x58edff : 0xff9651;
                double angle = start + sign * TURN * 1.5 * age / FLIGHT_TICKS;
                double offset = .055 * sign * Math.sin(age * Math.PI / FLIGHT_TICKS);
                for (int i = 0; i < 24; i++) {
                    var from = onRing(angle - sign*i*.055, offset);
                    var to = onRing(angle - sign*(i+1)*.055, offset);
                    double r = (24 - i) / 24.;
                    beam(out, pose.last(), from, to, .113*r, tint, (int)(75*r));
                    beam(out, pose.last(), from, to, .045*r, i < 4 ? 0xffffff : tint, (int)(255*r));
                }
            }
        } else {
            var center = onRing(start + Math.PI, 0);
            double fade = 1 - (age - FLIGHT_TICKS) / 9;
            for (int i = 0; i < 20; i++) {
                double a = i * TURN / 20;
                var direction = new Vec3(Math.cos(a), .58 + Math.sin(7*a), Math.sin(a)).normalize();
                double radius = (.45 + (i % 3) * .16) * (1.5 - fade);
                var tip = center.add(direction.scale(radius));
                beam(out, pose.last(), center, tip, .048*fade, i % 2 == 0 ? 0x6beaff : 0xffca63, (int)(235*fade));
                beam(out, pose.last(), center, center.add(direction.scale(.28*fade)), .075*fade, 0xfffeec, (int)(255*fade));
            }
        }
        pose.popPose();
    }

    private static Vec3 onRing(double angle, double offset) {
        double c = Math.cos(angle), s = Math.sin(angle);
        double r = 1 / Math.pow(c*c*c*c + s*s*s*s, .25);
        return new Vec3(r*c, offset, r*s);
    }

    private static void beam(VertexConsumer out, PoseStack.Pose pose, Vec3 a, Vec3 b, double r, int rgb, int alpha) {
        var dir = b.subtract(a).normalize();
        var normal = new Vec3(dir.z, 0, -dir.x).normalize().scale(r);
        quad(out, pose, a, b, normal, rgb, alpha);
        quad(out, pose, a, b, dir.cross(normal), rgb, alpha);
    }

    private static void quad(VertexConsumer out, PoseStack.Pose pose, Vec3 a, Vec3 b, Vec3 width, int rgb, int alpha) {
        point(out, pose, a.subtract(width), rgb, alpha);
        point(out, pose, a.add(width), rgb, alpha);
        point(out, pose, b.add(width), rgb, alpha);
        point(out, pose, b.subtract(width), rgb, alpha);
    }

    private static void point(VertexConsumer out, PoseStack.Pose pose, Vec3 p, int rgb, int alpha) {
        out.addVertex(pose, (float)p.x, (float)p.y, (float)p.z)
                .setColor(rgb >> 16, rgb >> 8 & 255, rgb & 255, alpha).setUv(.5f, .5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }
}
