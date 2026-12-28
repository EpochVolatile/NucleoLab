package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nucleolab.NucleoLab;
import com.nucleolab.particle.CloudChamberBlockEntity;
import com.nucleolab.physics.particle.ParticleSpecies;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;

public final class CloudChamberRenderer implements BlockEntityRenderer<CloudChamberBlockEntity> {
    private static final RenderType VAPOR = RenderType.entityTranslucent(NucleoLab.id("textures/effect/vapor.png"), false);
    private static final RenderType GLASS = RenderType.entityTranslucent(NucleoLab.id("textures/effect/window.png"), false);

    public CloudChamberRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public void render(CloudChamberBlockEntity chamber, float partial, PoseStack poses,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (!FacilityEffects.near(chamber)) return;
        if (chamber.getLevel() == null) return;
        FacilityEffects.vent(chamber, FacilityEffects.Kind.FOG, .5, 1.07, .5, .37);
        double now = chamber.getLevel().getGameTime() + partial;
        var pose = poses.last();
        var vapor = buffers.getBuffer(VAPOR);
        int layer = 0;
        for (var trail : CloudTrails.at(chamber, now)) {
            var track = trail.track();
            int alpha = (int) (255 * Math.sqrt(trail.opacity(now)));
            int red = track.species() == ParticleSpecies.ELECTRON ? 163 : 235;
            float height = .91f + .0013f * layer++;
            trail.draw(now, .5, .5, .35, .0105 * track.species().width, (a, b, c, d, e, f, u, v) -> {
                vertex(vapor, pose, a, height, b, 0, 0, red, alpha);
                vertex(vapor, pose, c, height, d, 0, 1, red, alpha);
                vertex(vapor, pose, e, height, f, 1, 1, red, alpha);
                vertex(vapor, pose, u, height, v, 1, 0, red, alpha);
            });
        }
        var window = buffers.getBuffer(GLASS);
        vertex(window, pose, .125, .987f, .125, 0, 0, 211, 205);
        vertex(window, pose, .125, .987f, .875, 0, 1, 211, 205);
        vertex(window, pose, .875, .987f, .875, 1, 1, 211, 205);
        vertex(window, pose, .875, .987f, .125, 1, 0, 211, 205);
    }

    private static void vertex(VertexConsumer v, PoseStack.Pose p, double x, float y, double z, float u, float w,
                               int red, int alpha) {
        v.addVertex(p, (float) x, y, (float) z).setColor(red, 248, 255, alpha).setUv(u, w)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(p, 0, 1, 0);
    }
}
