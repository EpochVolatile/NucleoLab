package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.nucleolab.LabClientConfig;
import com.nucleolab.frontier.MonumentalScanner;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.geometry.FittingIndex;
import java.util.function.DoubleFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import static java.lang.Math.*;

/** Explanatory, time-dilated animations. Coordinates are in blocks above the chamber floor. */
final class ChamberEffects {
    private static final int ICE = 0xc7fbff, BLUE = 0x24cbff, GOLD = 0xffbc46, PINK = 0xff73cd;
    private static final double TURN = PI * 2;
    private final PoseStack poses;
    private final VertexConsumer out;
    private final double t;
    private final int segments;
    private final Quaternionf rotation = new Quaternionf();

    static MonumentalScanner.Match locate(BlockEntity be, MonumentalKind kind) {
        var match = FittingIndex.match(be);
        return match != null && match.summary().kind() == kind ? match : null;
    }

    static boolean render(BlockEntity be, MonumentalKind kind, boolean active, float partial, PoseStack poses, MultiBufferSource buffers) {
        var match = locate(be, kind);
        if (match == null) return false;
        long now = be.getLevel().getGameTime();
        var c = match.offset();
        poses.pushPose();
        poses.translate(.5 + c.getX(), c.getY(), .5 + c.getZ());
        // Local -Z points into the room, +X points to the operator's right.
        poses.mulPose(Axis.YP.rotationDegrees(180 - match.forward().toYRot()));
        var fx = new ChamberEffects(poses, PlantMeshHelper.buffer(buffers), (now % 24000 + partial) / 20, be);
        boolean compact = match.variant() && com.nucleolab.frontier.ClassroomLayout.revised(kind);
        if (!compact)
            new ChamberHardware(poses, fx.out).draw(kind, match.variant());
        active &= LabClientConfig.CHAMBERS.get();
        if (active && compact) fx.cutaway(kind);
        else if (active) switch (kind) {
            case MRI_3T_SUITE_1TO1 -> fx.mri();
            case TH229_NUCLEAR_CLOCK_1TO1 -> fx.clock();
            case ANEUTRONIC_FRC_1TO1 -> fx.frc();
            case HEAVY_WATER_TOWER_1TO1 -> fx.exchange();
            case MUON_G2_RING_1TO1 -> fx.muon();
            case ALPHA_G_TOWER_1TO1 -> fx.trap();
            case NEP_THRUSTER_BAY_1TO1 -> fx.thruster();
            case SPI_MITIGATOR_1TO1 -> fx.ice();
            case MEDICAL_CYCLOTRON_1TO1 -> fx.cyclotron();
            default -> throw new IllegalArgumentException(kind.id);
        }
        poses.popPose();
        return active;
    }

    /** Physical floor effects use the controller's saved state and the actual inlay
     * orientation. Older and compact exhibits keep their own scene coordinates. */
    static boolean plasma(com.nucleolab.frontier.HallConsole be, MonumentalKind kind,
                          float partial, PoseStack poses, MultiBufferSource buffers) {
        var level=be.getLevel();
        var pos=be.getBlockPos();
        if(!level.getBlockState(pos.below()).is(net.minecraft.world.level.block.Blocks.WHITE_GLAZED_TERRACOTTA))
            return false;
        var f=MonumentalScanner.physicalFacing(level,pos);
        if(f==null || !be.running() || !LabClientConfig.CHAMBERS.get())return true;
        poses.pushPose();
        poses.translate(.5,0,.5);
        poses.mulPose(Axis.YP.rotationDegrees(180-f.toYRot()));
        double time=(level.getGameTime()%24000+partial)/20;
        var fx=new ChamberEffects(poses,PlantMeshHelper.buffer(buffers),time,be);
        switch(kind){
            case SPI_MITIGATOR_1TO1 -> {
                double phase=time*.48%1;
                double distance=phase*13;
                double x=.25+.5*((int)(time*.48)%4);
                double y=14.25+(((int)(time*.48)/4)%2==0?-.5:.5);
                if(distance<9)fx.spark(new Vec3(x,y,-3-distance),.14,ICE);
                else for(int i=0;i<22;i++){
                    double spread=distance-9;
                    fx.spark(new Vec3(x+.2*spread*cos(i*2.4),y+spread*(-.42+.22*sin(i*2.4)),
                            -12-spread*(.68+.014*i)),.075,ICE);
                }
                fx.curve(72,u->new Vec3(6.2*cos(TURN*u),14.5,-21+6.2*sin(TURN*u)),.32,PINK,180);
            }
            case ANEUTRONIC_FRC_1TO1 -> {
                double u=(1+cos(time*2.2))*.5;
                for(int side:new int[]{-1,1}){
                    double x=side*7*u;
                    for(int i=-2;i<=2;i++){
                        double radius=(.21+.19*(1-u))*(1-.1*abs(i));
                        double centre=x+.16*i;
                        fx.curve(24,v->new Vec3(centre,3+radius*cos(TURN*v),-7+radius*sin(TURN*v)),
                                .05,side==1?PINK:BLUE,225);
                    }
                }
                fx.spark(new Vec3(0,3,-7),.46*exp(-8*u),GOLD);
            }
            case DIVERTOR_TESTBED_1TO1 -> {
                var result=((com.nucleolab.engfrontier.DivertorPlasmaBlockEntity)be).evaluate();
                int color=result.detachedSafe()&&result.elmSuppressed()?BLUE:0xff6433;
                for(int x:new int[]{-5,0,5})for(int side:new int[]{-1,1})
                    fx.curve(14,u->new Vec3(x+side*(.64+.45*u),1.85+u+.045*sin(7*time+u),-6),.07,color,205);
            }
            default -> throw new IllegalArgumentException(kind.id);
        }
        poses.popPose();
        return true;
    }

    private ChamberEffects(PoseStack poses, VertexConsumer out, double t, BlockEntity be) {
        this.poses = poses;
        this.out = out;
        this.t = t;
        var eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        segments = be.getBlockPos().closerToCenterThan(eye, 24) ? 8 + 8 * LabClientConfig.DETAIL.get() : 12;
    }

    private static Vec3 polar(double r, double a, double y) {
        return new Vec3(r * cos(a), y, r * sin(a));
    }

    private void ray(Vec3 a, Vec3 b, double width, int rgb, int alpha) {
        var d = b.subtract(a);
        float len = (float)d.length(), w = (float)width;
        if (len < .0001f || alpha <= 0) return;
        poses.pushPose();
        poses.translate(a.x, a.y, a.z);
        poses.mulPose(rotation.rotationTo(0, 1, 0, (float)d.x, (float)d.y, (float)d.z));
        PlantMeshHelper.box(out, poses.last(), -w, -w * .2f, -w, w, len + w * .2f, w, rgb, alpha);
        poses.popPose();
    }

    private void spark(Vec3 p, double size, int rgb) {
        ray(p.add(0, -size * .65, 0), p.add(0, size * .65, 0), size, rgb, 255);
        ray(p.add(0, -size, 0), p.add(0, size, 0), size * 1.85, rgb, 64);
    }

    private void arrow(Vec3 start, Vec3 delta, int rgb) {
        var tip = start.add(delta);
        ray(start, tip, .063, rgb, 255);
        var wing = delta.cross(new Vec3(0, 1, 0)).normalize().scale(.16);
        var base = start.add(delta.scale(.74));
        ray(tip, base.add(wing), .043, rgb, 255);
        ray(tip, base.subtract(wing), .043, rgb, 255);
        spark(start, .11, ICE);
    }

    private void curve(int steps, DoubleFunction<Vec3> path, double width, int color, int alpha) {
        var prev = path.apply(0);
        for (int i = 1; i <= steps; i++) {
            var next = path.apply((double)i / steps);
            ray(prev, next, width, color, alpha);
            prev = next;
        }
    }

    private void ring(double r, double y, int rgb, int alpha) {
        curve(segments, u -> polar(r, TURN * u, y), .026, rgb, alpha);
    }

    private void mri() {
        for (int i = -1; i <= 1; i++) {
            double z = i * .94;
            curve(segments, u -> new Vec3(1.27 * cos(u * TURN), 3 + 1.27 * sin(u * TURN), z),
                    .036, i == 0 ? ICE : BLUE, (int)(165 + 85 * cos(t * 4 - z)));
        }
        ray(new Vec3(0, 3, -1.7), new Vec3(0, 3, 1.7), .016, ICE, 168);
        arrow(new Vec3(0, 3, 0), new Vec3(cos(t * 3), sin(t * 3), -.47), GOLD);
    }

    private void clock() {
        ray(new Vec3(-2.34, 3, 0), new Vec3(2.34, 3, 0), .12, 0x902cff, 88);
        ray(new Vec3(-2.34, 3, 0), new Vec3(2.34, 3, 0), .031, 0xffebff, 255);
        for (int i = 0; i < 17; i++) {
            double x = (i + (t * 3 % 1) - 8.5) * .25;
            double a = .24 + .73 * exp(-x * x);
            ray(new Vec3(x, 3 - a, -.18), new Vec3(x, 3 + a, .18), .025, 0xcc88ff, 230);
        }
        for (int s = -1; s <= 1; s += 2) {
            double x = 2.22 * s;
            curve(segments, u -> new Vec3(x, 3 + .85 * sin(TURN*u), .85 * cos(TURN*u)), .055, ICE, 227);
        }
    }

    private void frc() {
        double separation = 1 - cos(t * 2.8);
        for (int s = -1; s <= 1; s += 2) {
            double y = 3 + s * separation;
            int color = s < 0 ? PINK : BLUE;
            ring(1.51, 3 + s * 1.36, 0xff8848, 235);
            for (int i = -1; i <= 1; i++) ring(.75 + .28 * separation - abs(i) * .16, y + i * .18, color, 219);
            curve(segments, u -> polar(.82 + .28 * separation, u * TURN, y + .31 * sin(3 * TURN * u + t * 5)),
                    .057, color, 180);
            for(int k=0;k<=segments/4;k++)
                spark(polar(.75+.28*separation,(t*4-k*.13)*s,y),.1/(1+.35*k),k==0?ICE:color);
        }
        spark(new Vec3(0, 3, 0), .04 + .28 * exp(-5 * separation), GOLD);
    }

    private void exchange() {
        for (int s = -1; s <= 1; s += 2) {
            int color = s > 0 ? GOLD : BLUE;
            for (int i = 0; i < 4; i++) {
                double u = (i + t * .44) % 4 / 4;
                double y = 4 + s * (u - .5) * 7;
                double r = s > 0 ? .77 : 1.18;
                curve(segments, a -> new Vec3(1.65*r*cos(TURN*a), y, r*sin(TURN*a)), .035, color,
                        (int)(235 * sin(u * PI)));
                spark(new Vec3(1.65*r*cos(TURN*u), y, r*sin(TURN*u)), .088, color);
            }
        }
    }

    private void muon() {
        double a = t * 2.9;
        ring(1.66, 2.2, BLUE, 208);
        ring(1.49, 2.2, 0x7568ff, 154);
        for (int i = 0; i < 12; i++) spark(polar(1.47, a - i * .062, 2.2), .105 - i * .0075, ICE);
        arrow(polar(1.47, a, 2.2), polar(.75, a + PI - .91 * sin(t * 1.16), .52), GOLD);
    }

    private void trap() {
        double u = t * .38 % 1;
        for (int i = 0; i < 6; i++) ring(1.12, .86 + i * 1.24, i % 2 == 0 ? PINK : BLUE, 176);
        double y = 7 - 6.34 * pow(min(1, u / .79), 2);
        ray(new Vec3(0, 7, 0), new Vec3(0, y, 0), .027, PINK, 200);
        spark(new Vec3(0, y, 0), .12, ICE);
        if (u > .79) {
            double f = (u - .79) / .21;
            ring(.2 + f * 1.6, .66, GOLD, (int)(255 * (1 - f)));
            spark(new Vec3(0, y, 0), .36 * (1 - f), GOLD);
        }
    }

    /** Effects follow the open sections, in the local frame of the display. */
    private void cutaway(MonumentalKind kind) {
        double u = t * .65 % 1;
        switch (kind) {
            case MRI_3T_SUITE_1TO1 -> curve(segments, v -> new Vec3(.28*cos(TURN*v),
                    1.06+.28*sin(TURN*v),.72*cos(TURN*u)),.022,ICE,190);
            case TH229_NUCLEAR_CLOCK_1TO1 -> {
                ray(new Vec3(-2,1.22,0),new Vec3(2,1.22,0),.016,BLUE,178);
                spark(new Vec3(4*u-2,1.22,0),.067,ICE);
            }
            case ANEUTRONIC_FRC_1TO1 -> {
                for (int side : new int[]{-1,1})
                    curve(segments, v -> new Vec3(side*1.95*(1-u),1.77+.38*cos(TURN*v),
                            .38*sin(TURN*v)),.072,side<0?PINK:BLUE,215);
            }
            case HEAVY_WATER_TOWER_1TO1 -> {
                for (int side : new int[]{-1,1})
                    spark(new Vec3(side*2,2.3+side*3.8*(u-.5),.86),.085,ICE);
            }
            case NEP_THRUSTER_BAY_1TO1 -> {
                for (int i=0;i<segments;i++) {
                    double a=TURN*i/segments;
                    ray(new Vec3(0,1.5,2.25),new Vec3(.35*cos(a),1.5+.35*sin(a),3.5+u*.18),.015,BLUE,125);
                }
            }
            case SPI_MITIGATOR_1TO1 -> {
                curve(segments, v -> polar(1.52,TURN*v,1.72).add(-1,0,0),.095,PINK,201);
                spark(new Vec3(2-1.48*u,1.72,0),.09,ICE);
            }
            case MEDICAL_CYCLOTRON_1TO1 -> curve(segments*3, v -> new Vec3(.46*v*cos(TURN*3*v),
                    1.06+.46*v*sin(TURN*3*v),.68),.012,BLUE,225);
            default -> { }
        }
    }

    private void thruster() {
        for (int i = 0; i < segments; i++) {
            double a = TURN * i / segments;
            double u = (t * 1.07 + .618 * i) % 1;
            var start = jet(a, 0);
            ray(start, jet(a, 1), .015, 0x337dff, 95);
            ray(jet(a, u * .78), jet(a, u), .032, i % 3 == 0 ? ICE : BLUE, (int)(250 - 152 * u));
        }
        ray(new Vec3(0, 3, -1.4), new Vec3(0, 3, 2.32), .074, ICE, 210);
    }

    private Vec3 jet(double a, double u) {
        double r = .34 + .94 * u;
        return new Vec3(r * cos(a), 3 + r * sin(a), -1.4 + 3.82 * u);
    }

    private void ice() {
        double u = t * .72 % 1;
        double x = -2.28 + u * 4.56;
        ray(new Vec3(-2.34, 3, 0), new Vec3(min(0, x), 3, 0), .038, BLUE, 181);
        if (x < 0) spark(new Vec3(x, 3, 0), .21, ICE);
        else for (int i = 0; i < segments * 2; i++) {
            double angle = i * 2.4;
            double r = x * .82 * sqrt((i + 1.) / (segments * 2));
            var shard = new Vec3((.53 + .46 * abs(sin(i))) * x, r * cos(angle), r * sin(angle));
            spark(shard.add(0, 3, 0), .035 + .04 * abs(cos(i)), i % 3 == 0 ? BLUE : ICE);
            ray(shard.scale(.76).add(0, 3, 0), shard.add(0, 3, 0), .015, BLUE, 144);
        }
    }

    private void cyclotron() {
        double y = 2.8;
        curve(segments * 4, u -> polar(.19 + 1.49*u, TURN * 4*u, y), .022, BLUE, 227);
        ray(new Vec3(1.68, y, 0), new Vec3(1.76, y, 2.31), .036, GOLD, 240);
        ray(new Vec3(1.45, y, 0), new Vec3(1.9, y, 0), .092, 0xe8f7ff, 185);
        double u = t * .41 % 1.22;
        if (u < 1) spark(polar(.19 + 1.49*u, TURN * 4*u, y), .108, ICE);
        else spark(new Vec3(1.68 + (u-1)*.36, y, (u-1)*10.5), .1, GOLD);
    }

    static void pulse(PoseStack poses, MultiBufferSource buffers, BlockEntity core,
                      double cx, double cz, double radius, double depth, double time, double intensity) {
        if (!LabClientConfig.CHAMBERS.get()) return;
        poses.pushPose();
        poses.translate(cx, .90 - (time * .53 % 1) * depth, cz);
        var fx = new ChamberEffects(poses, PlantMeshHelper.buffer(buffers), time, core);
        fx.ring(radius * .79, 0, ICE, (int)(239 * intensity));
        fx.ring(radius * .79, .067, BLUE, (int)(154 * intensity));
        poses.popPose();
    }
}
