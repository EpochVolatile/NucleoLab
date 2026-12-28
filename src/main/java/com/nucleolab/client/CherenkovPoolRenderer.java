package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nucleolab.NucleoLab;
import com.nucleolab.reactor.PoolReactorControllerBlockEntity;
import com.nucleolab.reactor.PoolStructure;
import com.nucleolab.reactor.GalleryPool;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.AABB;

/** Translucent layers and camera-facing motes are confined to the water interior. */
public final class CherenkovPoolRenderer implements BlockEntityRenderer<PoolReactorControllerBlockEntity> {
    private static final RenderType GLOW = RenderType.entityTranslucent(
            NucleoLab.id("textures/effect/cherenkov.png"), false);

    public CherenkovPoolRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public AABB getRenderBoundingBox(PoolReactorControllerBlockEntity reactor) {
        return new AABB(reactor.getBlockPos()).inflate(11);
    }

    @Override public int getViewDistance() { return 96; }

    @Override
    public void render(PoolReactorControllerBlockEntity core, float partial, PoseStack poses, MultiBufferSource buffers,
                       int light, int overlay) {
        if (!FacilityEffects.near(core)) return;
        var state = core.state();
        float intensity = (float) state.cherenkovIntensity();
        if (!core.assembled() || !state.waterCovered() || intensity <= 0 || core.getLevel() == null) return;
        var pos = core.getBlockPos();
        int n = core.structure().size();
        var a = PoolStructure.at(pos, core.front(), n, 1, n - 1, 1).subtract(pos);
        var b = PoolStructure.at(pos, core.front(), n, n - 2, n - 1, n - 2).subtract(pos);
        boolean deep = GalleryPool.large(core.getLevel(), pos);
        if (deep) a = b = GalleryPool.at(pos, core.front(), 0, 9, 5).subtract(pos);
        float cx = (a.getX() + b.getX() + 1) / 2f;
        float cz = (a.getZ() + b.getZ() + 1) / 2f;
        float radius = deep ? 1.45f : (n - 2) * 0.49f;
        float depth = deep ? 7.8f : n - 3 + 0.80f;
        FacilityEffects.vent(core, FacilityEffects.Kind.POOL, cx, 1 - depth, cz, radius * .7);
        double time = ((core.getLevel().getGameTime() % 24000) + partial) / 20.0;
        ChamberEffects.pulse(poses, buffers, core, cx, cz, radius, depth, time, intensity);
        var vertices = buffers.getBuffer(GLOW);
        var pose = poses.last();
        for (int i = 0; i < 5; i++) {
            // A thin surface reflection just above still water, then four submerged layers.
            float y = 0.890f - depth * i / 5;
            float r = radius * (1 - i * 0.07f);
            int opacity = Math.round((240 - i * 18) * intensity);
            vertex(vertices, pose, cx-r, y, cz-r, 0, 0, opacity);
            vertex(vertices, pose, cx-r, y, cz+r, 0, 1, opacity);
            vertex(vertices, pose, cx+r, y, cz+r, 1, 1, opacity);
            vertex(vertices, pose, cx+r, y, cz-r, 1, 0, opacity);
        }

        if (!com.nucleolab.LabClientConfig.PARTICLES.get()) return;
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        int count = (int) Math.ceil(intensity * (n - 2) * FacilityEffects.detail(18));
        for (int i = 0; i < count; i++) {
            double phase = (time * (0.18 + (i % 3) * 0.05) + i * 0.618) % 1;
            double x = cx + Math.sin(i * 4.17 + time * 0.25) * radius * 0.74;
            double z = cz + Math.cos(i * 1.79 - time * 0.35) * radius * 0.74;
            float r = 0.036f + 0.048f * intensity;
            int opacity = (int) (235 * Math.sin(Math.PI * phase) * intensity);
            poses.pushPose();
            poses.translate(x, 0.80 - (depth - 0.1) * (1 - phase), z);
            poses.mulPose(camera.rotation());
            var p = poses.last();
            vertex(vertices, p, -r, -r, 0, 0, 1, opacity);
            vertex(vertices, p, r, -r, 0, 1, 1, opacity);
            vertex(vertices, p, r, r, 0, 1, 0, opacity);
            vertex(vertices, p, -r, r, 0, 0, 0, opacity);
            poses.popPose();
        }
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v, int alpha) {
        out.addVertex(pose, x, y, z).setColor(83, 225, 255, alpha).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }
}
