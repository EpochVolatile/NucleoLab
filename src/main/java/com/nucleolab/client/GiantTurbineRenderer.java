package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nucleolab.plant.GiantTurbineControllerBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/**
 * Create-scale pure-NeoForge 3D renderer for the monumental 5x5x15..7x7x21 multi-stage
 * rotating steam/gas turbine-generator: central steel axle, expanding HP/IP/LP angled
 * blade wheels, spinning copper generator rotor, and axial white steam streamlines!
 */
public final class GiantTurbineRenderer implements BlockEntityRenderer<GiantTurbineControllerBlockEntity> {
    public GiantTurbineRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public AABB getRenderBoundingBox(GiantTurbineControllerBlockEntity be) {
        var front=be.front();
        if(be.visualLength()<=21)return new AABB(be.getBlockPos()).inflate(22,8,22);
        var rear=be.getBlockPos().relative(front.getOpposite(),Math.max(1,be.visualLength()));
        if(be.paired())rear=rear.relative(front.getCounterClockWise(),com.nucleolab.plant.WorkingVessel.SECOND_LINE);
        return AABB.encapsulatingFullBlocks(be.getBlockPos(),rear).inflate(4,8,4);
    }

    @Override public int getViewDistance() { return 96; }

    @Override public void render(GiantTurbineControllerBlockEntity be, float partial, PoseStack poses,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (!FacilityEffects.near(be)) return;
        line(be,partial,poses,buffers);
        if(be.paired()){
            var side=be.front().getCounterClockWise();
            int pitch=com.nucleolab.plant.WorkingVessel.SECOND_LINE;
            poses.pushPose();
            poses.translate(side.getStepX()*pitch,0,side.getStepZ()*pitch);
            line(be,partial,poses,buffers);
            poses.popPose();
        }
    }

    private void line(GiantTurbineControllerBlockEntity be,float partial,PoseStack poses,MultiBufferSource buffers){
        int w = be.visualWidth(), len = be.visualLength();
        if (be.getLevel() == null || w < 5 || len < 11) return;
        float rpm = be.visualRpm();
        double time = (be.getLevel().getGameTime() % 24000 + partial) / 20.0;
        // Scale angular rate smoothly so individual blade motion stays visibly dramatic up to 3600 RPM
        float spinDeg = (float) ((time * Math.min(rpm, 3600f) * 0.28) % 360.0);
        int half = w / 2;
        float maxRadius = half - 0.58f; // ~1.92m radius (3.84m diameter!) in 5x5, ~2.92m in 7x7!
        Direction front = be.front();
        if (rpm > 80) FacilityEffects.vent(be, FacilityEffects.Kind.STEAM,
                .5 - front.getStepX() * (len - 2), w - .2, .5 - front.getStepZ() * (len - 2), .75);
        float yaw = switch (front) {
            case NORTH -> 0f;
            case SOUTH -> 180f;
            case WEST -> 90f;
            case EAST -> -90f;
            default -> 0f;
        };

        var out = PlantMeshHelper.buffer(buffers);
        poses.pushPose();
        // Move to controller center, elevate to shaft centerline y = half - 1 relative to y=1 controller, rotate to +Z = rear
        poses.translate(0.5, (half - 1) + 0.5, 0.5);
        poses.mulPose(Axis.YP.rotationDegrees(yaw));

        // Rotating shaft, expanding blade stages, and rear copper generator armature
        poses.pushPose();
        poses.mulPose(Axis.ZP.rotationDegrees(spinDeg));
        var shaftPose = poses.last();
        // Heavy polished central steel axle running from z=1.1 to z=len-1.1
        PlantMeshHelper.box(out, shaftPose, -0.24f, -0.24f, 1.1f, 0.24f, 0.24f, len - 1.1f, 0xc4d7e3, 255);

        int stages = Math.clamp(be.visualStages(), 3, 7);
        float steamSpan = Math.max(5.0f, len - 5.5f);
        for (int s = 0; s < stages; s++) {
            float frac = stages == 1 ? 1f : (float) s / (stages - 1);
            float zPos = 2.0f + frac * (steamSpan - 1.2f);
            float radius = maxRadius * (0.58f + 0.42f * frac);
            if(len>21){
                int low=len/3, span=len-4-low;
                // Follow the expanded low-pressure casings, avoiding the bearing necks.
                zPos=s==0?low*.55f:low+span*(s-.5f)/(stages-1);
                radius=s==0?.82f:Math.min(1.48f,radius);
            }
            int blades = 6 + s * 2; // More and taller sweeping blades down the low-pressure expansion stages!
            // Hub collar
            PlantMeshHelper.box(out, shaftPose, -0.44f, -0.44f, zPos - 0.22f,
                    0.44f, 0.44f, zPos + 0.22f, 0x506578, 255);
            for (int b = 0; b < blades; b++) {
                poses.pushPose();
                poses.translate(0, 0, zPos);
                poses.mulPose(Axis.ZP.rotationDegrees(b * (360f / blades)));
                poses.mulPose(Axis.YP.rotationDegrees(22f)); // Angled aerodynamic turbine blade pitch!
                var bp = poses.last();
                // Steel blade body + gleaming brass/gold shroud tip
                PlantMeshHelper.box(out, bp, -0.07f, 0.36f, -0.14f, 0.07f, radius - 0.14f, 0.14f, 0x9ab3c4, 255);
                PlantMeshHelper.box(out, bp, -0.08f, radius - 0.16f, -0.16f, 0.08f, radius, 0.16f, 0xf2c566, 255);
                poses.popPose();
            }
        }

        // Rear spinning copper-wound electromagnetic generator rotor!
        float genStart = len - 4.2f;
        float genEnd = len - 1.5f;
        float genR = maxRadius * 0.72f;
        for (int pole = 0; pole < 4; pole++) {
            poses.pushPose();
            poses.mulPose(Axis.ZP.rotationDegrees(pole * 90f));
            var gp = poses.last();
            PlantMeshHelper.box(out, gp, -0.26f, 0.25f, genStart, 0.26f, genR, genEnd, 0xd4763b, 255);
            PlantMeshHelper.box(out, gp, -0.18f, genR - 0.12f, genStart - 0.05f,
                    0.18f, genR + 0.08f, genEnd + 0.05f, 0xffd17a, 255);
            poses.popPose();
        }
        poses.popPose();

        // Translucent high-speed axial steam streamlines rushing along the expanding turbine stages
        if (rpm > 80f) {
            float steamAlpha = Math.min(1f, rpm / 1800f);
            for (int i = 0; i < 6; i++) {
                double phase = (time * (1.5 + steamAlpha * 2.0) + i / 6.0) % 1.0;
                float zStream = 1.6f + (float) phase * (len - 5.2f);
                double theta = i * (Math.PI / 3.0) + time * 1.1;
                float rStream = maxRadius * (0.45f + 0.40f * (float) phase);
                float sx = (float) Math.cos(theta) * rStream;
                float sy = (float) Math.sin(theta) * rStream;
                PlantMeshHelper.box(out, poses.last(), sx - 0.12f, sy - 0.12f, zStream - 0.45f,
                        sx + 0.12f, sy + 0.12f, zStream + 0.45f, 0xe8fbff, (int) (135 * steamAlpha));
            }
        }
        poses.popPose();
    }
}
