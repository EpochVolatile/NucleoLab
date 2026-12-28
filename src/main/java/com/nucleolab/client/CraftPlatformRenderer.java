package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.NucleoLab;
import com.nucleolab.fusionlab.CraftPlatformControllerBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

/**
 * Pure-NeoForge 3D renderer for the 1:1 15x9x13 CRAFT (夸父) Fusion Engineering Research Hall:
 * animates three non-burning qualification bays: superconducting quench-test magnetic rings,
 * a sweeping orange-white high-heat-flux electron test beam on the tungsten divertor, and
 * an emerald-gold tritium breeding module shimmer.
 */
public final class CraftPlatformRenderer implements BlockEntityRenderer<CraftPlatformControllerBlockEntity> {
    private static final RenderType LIGHT = RenderType.entityTranslucent(NucleoLab.id("textures/effect/luminous.png"), false);

    public CraftPlatformRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public AABB getRenderBoundingBox(CraftPlatformControllerBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(18, 12, 18);
    }

    @Override public void render(CraftPlatformControllerBlockEntity be, float partial, PoseStack poses,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.getLevel() == null || !be.visualActive()) return;
        double time = (be.getLevel().getGameTime() % 24000 + partial) / 20.0;
        var out = buffers.getBuffer(LIGHT);
        poses.pushPose();
        var pose = poses.last();

        // 1. Superconducting Magnet Quench Bay: pulsing cryogenic cyan-gold current test halo
        BlockPos m = be.visualMagnetOff();
        if (!m.equals(BlockPos.ZERO)) {
            float pulse = 0.65f + 0.35f * (float) Math.sin(time * 3.5);
            float yLift = (float) ((time * 0.9) % 2.2);
            PlantMeshHelper.box(out, pose, m.getX() - 0.8f, m.getY() + 0.4f + yLift, m.getZ() - 0.8f,
                    m.getX() + 1.8f, m.getY() + 0.65f + yLift, m.getZ() + 1.8f, 0x66e3ff, (int) (140 * pulse));
        }

        // 2. Divertor High-Heat-Flux Stand: sweeping 10-20 MW/m^2 electron beam striking tungsten tiles
        BlockPos d = be.visualDivertorOff();
        if (!d.equals(BlockPos.ZERO)) {
            float sweep = 0.7f * (float) Math.sin(time * 2.8);
            PlantMeshHelper.box(out, pose, d.getX() + 0.35f + sweep, d.getY() + 0.9f, d.getZ() + 0.35f,
                    d.getX() + 0.65f + sweep, d.getY() + 3.4f, d.getZ() + 0.65f, 0xffaa40, 175);
            PlantMeshHelper.box(out, pose, d.getX() - 0.6f, d.getY() + 0.95f, d.getZ() - 0.6f,
                    d.getX() + 1.6f, d.getY() + 1.15f, d.getZ() + 1.6f, 0xff6229, 130);
        }

        // 3. Tritium Breeding Blanket Rig: emerald-gold neutron multiplier qualification glow
        BlockPos b = be.visualBlanketOff();
        if (!b.equals(BlockPos.ZERO)) {
            float pulse = 0.6f + 0.4f * (float) Math.sin(time * 2.2 + 1.4);
            PlantMeshHelper.box(out, pose, b.getX() - 0.7f, b.getY() + 0.2f, b.getZ() - 0.7f,
                    b.getX() + 1.7f, b.getY() + 2.4f, b.getZ() + 1.7f, 0x5effb0, (int) (105 * pulse));
        }

        poses.popPose();
    }
}
