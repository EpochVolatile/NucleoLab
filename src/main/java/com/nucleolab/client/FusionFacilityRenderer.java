package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nucleolab.NucleoLab;
import com.nucleolab.fusionlab.FusionFacilityControllerBlockEntity;
import com.nucleolab.fusionlab.FusionFacilityScanner;
import com.nucleolab.physics.fusionlab.FusionArchetype;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/**
 * Pure-NeoForge 3D volumetric plasma renderer for ALL 7 Magnetic Confinement Fusion routes:
 *   - Superconducting / Copper / HTS Tokamak: Miller D-shaped elongated torus + q=3 helices + divertor ring + NBI beam
 *   - Stellarator (W7-X/LHD): 5-fold helical non-planar twisted bean-ellipse ribbon (zero central solenoid!)
 *   - Spherical Tokamak (NSTX-U/MAST-U): plump low-aspect-ratio "cored-apple" plasma (kappa=1.95, delta=0.48)
 *   - Reversed-Field Pinch (KTX/RFX): slim torus with counter-rotating edge filaments visualizing F < 0 field reversal
 *   - Tandem Magnetic Mirror (GDT/WHAM): open linear spindle bottle pinched at end-plug coils + loss-cone end jets
 */
public final class FusionFacilityRenderer implements BlockEntityRenderer<FusionFacilityControllerBlockEntity> {
    private static final RenderType LIGHT = RenderType.entityTranslucent(NucleoLab.id("textures/effect/luminous.png"), false);
    private static final double TURN = Math.PI * 2.0;
    private static final int[] DD_COLORS = {0xfff0ff, 0x99d6ff, 0x528cff, 0x3b4fd6};
    private static final int[] DT_COLORS = {0xffe8ff, 0xff70f2, 0xc23df5, 0x7d29ff};
    private static final int[] HE_COLORS = {0xefffff, 0x7affff, 0x22d1ff, 0x1e6eff};
    private static final int[] STELLAR_ACCENT = {0xd6fff6, 0x5effd8, 0x22c7b8, 0x1a8f9e};

    public FusionFacilityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public AABB getRenderBoundingBox(FusionFacilityControllerBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(32, 32, 32);
    }

    @Override public int getViewDistance() { return 96; }

    @Override public void render(FusionFacilityControllerBlockEntity be, float partial, PoseStack poses,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (!com.nucleolab.LabClientConfig.CHAMBERS.get() || !FacilityEffects.near(be)) return;
        float glow = be.visualGlow();
        int w = be.visualWidth(), h = be.visualHeight(), d = be.visualDepth();
        if (be.getLevel() == null || glow <= 0.01f || w < 5 || h < 5 || d < 5) return;

        double time = (be.getLevel().getGameTime() % 24000 + partial) / 20.0;
        var center = FusionFacilityScanner.chamberAt(
                be.getBlockPos(), be.front(), w, be.visualBaseY(), w / 2, h / 2, d / 2
        ).subtract(be.getBlockPos());

        if(com.nucleolab.fusionlab.FusionInstallation.scaled(be.getLevel(),be.getBlockPos(),be.front()))
            center=center.relative(be.front().getOpposite(),8);
        var colors = switch (be.visualFuel()) {
            case DT -> DT_COLORS;
            case D_HE3 -> HE_COLORS;
            case DD -> DD_COLORS;
        };

        boolean revised=com.nucleolab.fusionlab.FusionInstallation.sectional(be.getLevel(),be.getBlockPos(),be.front());
        var arch=be.visualArchetype();
        if(revised){
            int axis=switch(arch){
                case TOKAMAK_SUPERCONDUCTING -> w==29?14:5;
                case SPHERICAL_TOKAMAK -> 2;
                case MAGNETIC_MIRROR, TOKAMAK_COPPER, REVERSED_FIELD_PINCH -> 1;
                default -> 4;
            };
            center=net.minecraft.core.BlockPos.ZERO.relative(be.front().getOpposite(),8+d/2).above(axis-1);
        }
        var out = buffers.getBuffer(LIGHT);
        poses.pushPose();
        poses.translate(center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5);
        var pose = poses.last();


        double majorR = Math.max(1.8, (w - 2.4) * 0.36);
        double minorA = Math.max(0.55, Math.min((w - 4.0) * 0.16, (h - 2.6) * 0.28));

        if(revised){
            // Rotate the five-lobed ribbon with the installation, including its cutaway.
            if(arch!=FusionArchetype.MAGNETIC_MIRROR){
                poses.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180-be.front().getOpposite().toYRot()));
                poses.scale(1,1,-1);
            }
            if(arch==FusionArchetype.TOKAMAK_SUPERCONDUCTING){
                majorR=w==29?6.2:1.7;
                minorA=w==29?2:.4;
            }
            if(arch==FusionArchetype.TOKAMAK_COPPER){majorR=1.05;minorA=.25;poses.translate(0,.25,0);}
            if(arch==FusionArchetype.SPHERICAL_TOKAMAK){majorR=.85;minorA=.65;poses.translate(0,.5,0);}
            if(arch==FusionArchetype.MAGNETIC_MIRROR)poses.translate(0,.5,0);
            if(arch==FusionArchetype.STELLARATOR){majorR=5.5;minorA=.53;}
            if(arch==FusionArchetype.REVERSED_FIELD_PINCH){majorR=1.4;minorA=.4;}
            if(arch==FusionArchetype.TOKAMAK_HTS_COMPACT){majorR=1.85;minorA=.57;poses.translate(0,-.5,0);}
        }
        switch (arch) {
            case STELLARATOR -> renderStellaratorRibbon(out, pose, majorR, minorA, glow, time, colors);
            case SPHERICAL_TOKAMAK -> {
                // Cored-apple plump low-aspect-ratio plasma filling the cavity around the slim center rod
                double stR = Math.max(1.9, (w - 2.4) * 0.31);
                double stA = Math.max(1.15, (w - 3.6) * 0.22);
                renderDShapedTokamak(out, pose, revised?majorR:stR, revised?minorA:stA, 1.92, 0.48, glow, time * 1.15, colors, be.visualHasNbi());
            }
            case REVERSED_FIELD_PINCH -> {
                double rfpR = Math.max(2.6, (w - 2.2) * 0.40);
                double rfpA = Math.max(0.50, (h - 2.2) * 0.30);
                renderReversedFieldPinch(out, pose, revised?majorR:rfpR, revised?minorA:rfpA, glow, time, colors, be.visualFieldReversal() < 0f);
            }
            case MAGNETIC_MIRROR -> renderMagneticMirror(out, pose, be.front(), revised?3.5:(d - 2.4) * 0.5,
                    revised?.15:Math.max(0.75, (w - 2.4) * 0.30), be.visualMirrorRatio(), glow, time, colors);
            case TOKAMAK_HTS_COMPACT -> renderDShapedTokamak(out, pose, majorR, minorA, 1.55, 0.34,
                    glow, time * 1.4, colors, be.visualHasNbi());
            default -> renderDShapedTokamak(out, pose, majorR, minorA, revised&&arch==FusionArchetype.TOKAMAK_COPPER?1:1.68, revised&&arch==FusionArchetype.TOKAMAK_COPPER?0:0.36,
                    glow, time, colors, be.visualHasNbi());
        }

        if(arch!=FusionArchetype.MAGNETIC_MIRROR){
            for(int i=0;i<FacilityEffects.detail(12);i++){
                double angle=time*2.2-i*.065;
                float x=(float)(majorR*Math.cos(angle)),z=(float)(majorR*Math.sin(angle));
                float y=arch==FusionArchetype.STELLARATOR?(float)(.7*Math.sin(5*angle)):0;
                float r=.094f-i*.005f;
                PlantMeshHelper.box(out,pose,x-r,y-r,z-r,x+r,y+r,z+r,colors[0],(int)(185*glow/(1+.17*i)));
            }
        }
        poses.popPose();
    }

    /** Wendelstein 7-X inspired 5-fold helical non-planar twisted plasma ribbon (I_p = 0). */
    private static void renderStellaratorRibbon(VertexConsumer out, PoseStack.Pose pose,
                                                double majorR, double minorA, double glow,
                                                double time, int[] colors) {
        int segs = FacilityEffects.detail(90);
        int sides = FacilityEffects.detail(12);
        int periods = 5;
        for (int i = 0; i < segs; i++) {
            double phi0 = i * TURN / segs;
            double phi1 = (i + 1) * TURN / segs;
            double wave = 0.86 + 0.14 * Math.sin(periods * phi0 - 1.6 * time);
            int coreAlpha = (int) (220 * glow * wave);
            for (int j = 0; j < sides; j++) {
                double th0 = j * TURN / sides;
                double th1 = (j + 1) * TURN / sides;
                stellarStrip(out, pose, majorR, minorA * 0.42, periods, phi0, phi1, th0, th1, colors[0], coreAlpha);
                stellarStrip(out, pose, majorR, minorA * 0.78, periods, phi0, phi1, th0, th1, STELLAR_ACCENT[1], coreAlpha / 3);
                stellarStrip(out, pose, majorR, minorA * 1.05, periods, phi0, phi1, th0, th1, colors[2], coreAlpha / 6);
            }
            // Sculpted helical edge ribbons tracing the 5-fold magnetic islands
            for (int f = 0; f < 5; f++) {
                double th = f * TURN / 5.0 - time * 1.1;
                stellarStrip(out, pose, majorR, minorA * 0.94, periods, phi0, phi1, th, th + 0.14,
                        STELLAR_ACCENT[0], (int) (175 * glow * wave));
            }
        }
    }

    private static void stellarStrip(VertexConsumer out, PoseStack.Pose pose, double r0, double a,
                                     int periods, double phi0, double phi1, double th0, double th1,
                                     int rgb, int alpha) {
        if (alpha <= 0) return;
        stellarVertex(out, pose, r0, a, periods, phi0, th0, rgb, alpha);
        stellarVertex(out, pose, r0, a, periods, phi0, th1, rgb, alpha);
        stellarVertex(out, pose, r0, a, periods, phi1, th1, rgb, alpha);
        stellarVertex(out, pose, r0, a, periods, phi1, th0, rgb, alpha);
    }

    private static void stellarVertex(VertexConsumer out, PoseStack.Pose pose, double r0, double a,
                                      int periods, double phi, double theta, int rgb, int alpha) {
        // 5-fold pentagonal radial & vertical axis excursion + rotating elliptical bean cross-section
        double rAxis = r0 + 0.38 * Math.cos(periods * phi);
        double yAxis = 0.24 * Math.sin(periods * phi);
        double twist = 0.5 * periods * phi;
        double u = a * 0.56 * Math.cos(theta);
        double v = a * 1.62 * Math.sin(theta);
        double dr = u * Math.cos(twist) - v * Math.sin(twist);
        double dy = u * Math.sin(twist) + v * Math.cos(twist);
        double rad = rAxis + dr;
        out.addVertex(pose, (float) (rad * Math.cos(phi)), (float) (yAxis + dy), (float) (rad * Math.sin(phi)))
                .setColor(rgb >> 16, (rgb >> 8) & 255, rgb & 255, alpha).setUv(0.5f, 0.5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }

    /** Reversed-Field Pinch (KTX/RFX): inner core helix (+B_phi) and reversed outer edge helix (-B_phi). */
    private static void renderReversedFieldPinch(VertexConsumer out, PoseStack.Pose pose,
                                                 double majorR, double minorA, double glow,
                                                 double time, int[] colors, boolean reversed) {
        int segs = FacilityEffects.detail(64);
        int sides = FacilityEffects.detail(12);
        for (int i = 0; i < segs; i++) {
            double phi0 = i * TURN / segs;
            double phi1 = (i + 1) * TURN / segs;
            double wave = 0.86 + 0.14 * Math.sin(4.0 * phi0 - 2.0 * time);
            int coreAlpha = (int) (205 * glow * wave);
            for (int j = 0; j < sides; j++) {
                double th0 = j * TURN / sides;
                double th1 = (j + 1) * TURN / sides;
                dStrip(out, pose, majorR, minorA * 0.45, 1.0, 0.0, phi0, phi1, th0, th1, th0, th1, colors[0], coreAlpha);
                dStrip(out, pose, majorR, minorA * 0.85, 1.0, 0.0, phi0, phi1, th0, th1, th0, th1, colors[1], coreAlpha / 4);
            }
            // Inner core forward-twisting helical filaments (+B_phi)
            for (int f = 0; f < 4; f++) {
                double p = f * TURN / 4.0 - time * 2.2;
                dStrip(out, pose, majorR, minorA * 0.60, 1.0, 0.0, phi0, phi1,
                        3.0 * phi0 + p, 3.0 * phi0 + p + 0.12, 3.0 * phi1 + p, 3.0 * phi1 + p + 0.12,
                        0xffd470, (int) (180 * glow * wave));
            }
            // Outer edge REVERSED-pitch filaments (-B_phi when F < 0)
            double dir = reversed ? -4.0 : 4.0;
            for (int f = 0; f < 6; f++) {
                double p = f * TURN / 6.0 + (reversed ? time * 2.6 : -time * 2.0);
                dStrip(out, pose, majorR, minorA * 0.98, 1.0, 0.0, phi0, phi1,
                        dir * phi0 + p, dir * phi0 + p + 0.10, dir * phi1 + p, dir * phi1 + p + 0.10,
                        0x5ceeff, (int) (170 * glow * wave));
            }
        }
    }

    /** Tandem Magnetic Mirror (GDT/WHAM): open linear spindle pinched tight at high-field mirror throats. */
    private static void renderMagneticMirror(VertexConsumer out, PoseStack.Pose pose, Direction front,
                                             double halfLength, double midRadius, float mirrorRatio,
                                             double glow, double time, int[] colors) {
        Direction back = front.getOpposite();
        Direction right = front.getCounterClockWise();
        double ax = back.getStepX(), az = back.getStepZ();
        double rx = right.getStepX(), rz = right.getStepZ();
        double rm = Math.max(2.0, mirrorRatio);
        int slices = FacilityEffects.detail(36);
        int sides = FacilityEffects.detail(14);

        for (int i = 0; i < slices; i++) {
            double s0 = -1.0 + 2.0 * i / slices;
            double s1 = -1.0 + 2.0 * (i + 1) / slices;
            double z0 = s0 * halfLength;
            double z1 = s1 * halfLength;
            // Magnetic flux tube radius pinches tightly at mirror throats s = +-1: r(s) = r_mid / sqrt(1 + (Rm-1)*s^4)
            double rad0 = midRadius / Math.sqrt(1.0 + (rm - 1.0) * Math.pow(s0, 4.0));
            double rad1 = midRadius / Math.sqrt(1.0 + (rm - 1.0) * Math.pow(s1, 4.0));
            double wave = 0.86 + 0.14 * Math.sin(s0 * 6.0 - time * 3.0);
            int coreAlpha = (int) (215 * glow * wave);

            for (int j = 0; j < sides; j++) {
                double th0 = j * TURN / sides;
                double th1 = (j + 1) * TURN / sides;
                mirrorQuad(out, pose, ax, az, rx, rz, z0, z1, rad0 * 0.45, rad1 * 0.45, th0, th1, colors[0], coreAlpha);
                mirrorQuad(out, pose, ax, az, rx, rz, z0, z1, rad0 * 0.82, rad1 * 0.82, th0, th1, colors[1], coreAlpha / 3);
                mirrorQuad(out, pose, ax, az, rx, rz, z0, z1, rad0 * 1.05, rad1 * 1.05, th0, th1, colors[2], coreAlpha / 6);
            }
        }
        // Subtle axial loss-cone end jets whose brightness is proportional to 1 / R_m
        int lossAlpha = (int) (180 * glow * (1.0 / rm));
        if (lossAlpha > 6) {
            double throatR = midRadius / Math.sqrt(rm) * 0.55;
            for (int sign : new int[]{-1, 1}) {
                double zIn = sign * halfLength * 0.92;
                double zOut = sign * (halfLength + 0.65);
                for (int j = 0; j < 8; j++) {
                    double th0 = j * TURN / 8.0;
                    double th1 = (j + 1) * TURN / 8.0;
                    mirrorQuad(out, pose, ax, az, rx, rz, zIn, zOut, throatR, throatR * 1.45, th0, th1, 0x80f0ff, lossAlpha);
                }
            }
        }
    }

    private static void mirrorQuad(VertexConsumer out, PoseStack.Pose pose, double ax, double az,
                                   double rx, double rz, double z0, double z1, double r0, double r1,
                                   double th0, double th1, int rgb, int alpha) {
        if (alpha <= 0) return;
        mirrorVertex(out, pose, ax, az, rx, rz, z0, r0, th0, rgb, alpha);
        mirrorVertex(out, pose, ax, az, rx, rz, z0, r0, th1, rgb, alpha);
        mirrorVertex(out, pose, ax, az, rx, rz, z1, r1, th1, rgb, alpha);
        mirrorVertex(out, pose, ax, az, rx, rz, z1, r1, th0, rgb, alpha);
    }

    private static void mirrorVertex(VertexConsumer out, PoseStack.Pose pose, double ax, double az,
                                     double rx, double rz, double z, double r, double theta, int rgb, int alpha) {
        double u = r * Math.cos(theta);
        double y = r * Math.sin(theta);
        float px = (float) (ax * z + rx * u);
        float pz = (float) (az * z + rz * u);
        out.addVertex(pose, px, (float) y, pz)
                .setColor(rgb >> 16, (rgb >> 8) & 255, rgb & 255, alpha).setUv(0.5f, 0.5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }

    private static void renderDShapedTokamak(VertexConsumer out, PoseStack.Pose pose,
                                             double majorR, double minorA, double kappa, double delta,
                                             double glow, double time, int[] colors, boolean hasNbi) {
        int segs = FacilityEffects.detail(64);
        int sides = FacilityEffects.detail(14);
        for (int i = 0; i < segs; i++) {
            double phi0 = i * TURN / segs;
            double phi1 = (i + 1) * TURN / segs;
            double wave = 0.88 + 0.12 * Math.sin(3.0 * phi0 - 1.5 * time);
            int coreAlpha = (int) (215 * glow * wave);
            for (int j = 0; j < sides; j++) {
                double th0 = j * TURN / sides;
                double th1 = (j + 1) * TURN / sides;
                dStrip(out, pose, majorR, minorA * 0.38, kappa, delta, phi0, phi1, th0, th1, th0, th1, colors[0], coreAlpha);
                dStrip(out, pose, majorR, minorA * 0.68, kappa, delta, phi0, phi1, th0, th1, th0, th1, colors[1], coreAlpha / 3);
                dStrip(out, pose, majorR, minorA * 0.96, kappa, delta, phi0, phi1, th0, th1, th0, th1, colors[2], coreAlpha / 6);
            }
            for (int f = 0; f < 6; f++) {
                double phase = f * TURN / 6.0 - time * 1.9;
                double c0 = 3.0 * phi0 + phase;
                double c1 = 3.0 * phi1 + phase;
                dStrip(out, pose, majorR, minorA * 0.84, kappa, delta, phi0, phi1, c0, c0 + 0.10, c1, c1 + 0.10,
                        colors[f % 2], (int) (168 * glow * wave));
            }
            double divY = -minorA * kappa * 1.12;
            double strike = Math.pow(Math.max(0, Math.cos(2 * phi0 - 3 * time)), 16);
            ringStrip(out, pose, majorR - .105, majorR + .105, divY + .018, phi0, phi1,
                    0xffefac, (int)(235 * glow * strike));
            ringStrip(out, pose, majorR - 0.18, majorR + 0.18, divY, phi0, phi1, 0xffaa44, (int) (125 * glow * wave));
        }
        if (hasNbi) {
            int beamAlpha = (int) (145 * glow);
            PlantMeshHelper.box(out, pose, (float) (majorR - 0.22), -0.22f, (float) (-majorR - 1.2),
                    (float) (majorR + 0.22), 0.22f, (float) (majorR * 0.25), 0xb870ff, beamAlpha);
        }
    }

    private static void dStrip(VertexConsumer out, PoseStack.Pose pose, double r0, double a,
                               double kappa, double delta, double phi0, double phi1,
                               double th00, double th01, double th10, double th11, int rgb, int alpha) {
        if (alpha <= 0) return;
        dVertex(out, pose, r0, a, kappa, delta, phi0, th00, rgb, alpha);
        dVertex(out, pose, r0, a, kappa, delta, phi0, th01, rgb, alpha);
        dVertex(out, pose, r0, a, kappa, delta, phi1, th11, rgb, alpha);
        dVertex(out, pose, r0, a, kappa, delta, phi1, th10, rgb, alpha);
    }

    private static void dVertex(VertexConsumer out, PoseStack.Pose pose, double r0, double a,
                                double kappa, double delta, double phi, double theta, int rgb, int alpha) {
        double rad = r0 + a * Math.cos(theta + delta * Math.sin(theta));
        double y = kappa * a * Math.sin(theta);
        out.addVertex(pose, (float) (rad * Math.cos(phi)), (float) y, (float) (rad * Math.sin(phi)))
                .setColor(rgb >> 16, (rgb >> 8) & 255, rgb & 255, alpha)
                .setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }

    private static void ringStrip(VertexConsumer out, PoseStack.Pose pose, double rIn, double rOut,
                                  double y, double phi0, double phi1, int rgb, int alpha) {
        if (alpha <= 0) return;
        int r = rgb >> 16, g = (rgb >> 8) & 255, b = rgb & 255;
        out.addVertex(pose, (float) (rIn * Math.cos(phi0)), (float) y, (float) (rIn * Math.sin(phi0)))
                .setColor(r, g, b, alpha).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
        out.addVertex(pose, (float) (rOut * Math.cos(phi0)), (float) y, (float) (rOut * Math.sin(phi0)))
                .setColor(r, g, b, alpha).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
        out.addVertex(pose, (float) (rOut * Math.cos(phi1)), (float) y, (float) (rOut * Math.sin(phi1)))
                .setColor(r, g, b, alpha).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
        out.addVertex(pose, (float) (rIn * Math.cos(phi1)), (float) y, (float) (rIn * Math.sin(phi1)))
                .setColor(r, g, b, alpha).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }
}
