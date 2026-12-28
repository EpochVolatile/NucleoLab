package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nucleolab.detector.CrystalFurnaceControllerBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/**
 * Pure-NeoForge 3D renderer for the 3x5x3 Single-Crystal Growth Furnace:
 * - Bridgman mode: dual-zone thermal glow + vertical leadscrew lowering a glowing crucible.
 * - Czochralski mode: incandescent melt pool + spinning seed rod pulling a shimmering crystal boule.
 */
final class CrystalFurnaceRenderer implements BlockEntityRenderer<CrystalFurnaceControllerBlockEntity> {
    CrystalFurnaceRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(CrystalFurnaceControllerBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (!FacilityEffects.near(be)) return;
        if (!be.visualGrowing()) return;
        Direction back = be.front().getOpposite();
        float cx = 0.5f + back.getStepX();
        float cz = 0.5f + back.getStepZ();
        float prog = Math.max(0.0f, Math.min(1.0f, be.visualProgress()));
        long gameTime = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        float t = gameTime + partial;
        var out = PlantMeshHelper.buffer(buffers);

        pose.pushPose();
        pose.translate(cx, 1.0, cz);
        var p = pose.last();

        // Warm vertical furnace gradient aura (top hot zone orange -> bottom cool zone amber)
        PlantMeshHelper.drum(out, p, -0.44f, 1.45f, -0.44f, 0.44f, 2.85f, 0.44f, 0xFF7B29, 52);
        PlantMeshHelper.drum(out, p, -0.44f, 0.08f, -0.44f, 0.44f, 1.45f, 0.44f, 0xB84A1E, 36);

        if (be.visualCzochralski()) {
            // High-temperature iridium crucible & glowing melt pool at base
            PlantMeshHelper.drum(out, p, -0.34f, 0.05f, -0.34f, 0.34f, 0.62f, 0.34f, 0x4A4E59, 230);
            PlantMeshHelper.drum(out, p, -0.28f, 0.55f, -0.28f, 0.28f, 0.68f, 0.28f, 0xFFD166, 225);

            // Rotating seed puller shaft + rising pulled single-crystal boule
            float bouleHeight = 0.25f + 1.45f * prog;
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(t * 7.5f));
            var rp = pose.last();
            // Seed shaft from top puller head down to boule
            PlantMeshHelper.drum(out, rp, -0.05f, 0.68f + bouleHeight, -0.05f, 0.05f, 2.95f, 0.05f, 0xDCE5EE, 240);
            // Shimmering pulled crystal boule tinted by crystal scintillation wavelength
            PlantMeshHelper.drum(out, rp, -0.18f, 0.68f, -0.18f, 0.18f, 0.68f + bouleHeight, 0.18f,
                    be.visualEmissionRgb(), 195);
            PlantMeshHelper.drum(out, rp, -0.10f, 0.72f, -0.10f, 0.10f, 0.64f + bouleHeight, 0.10f,
                    0xFFFFFF, 120);
            pose.popPose();
        } else {
            // Bridgman vertical lowering crucible traveling from hot upper zone (y=2.2) to lower zone (y=0.35)
            float y = 2.15f - 1.75f * prog;
            // Support stem
            PlantMeshHelper.drum(out, p, -0.05f, 0.0f, -0.05f, 0.05f, y, 0.05f, 0x9AA5B4, 235);
            // Sealed quartz/graphite ampoule + crystal glowing inside
            PlantMeshHelper.drum(out, p, -0.24f, y, -0.24f, 0.24f, y + 0.72f, 0.24f, 0xE67E22, 180);
            PlantMeshHelper.drum(out, p, -0.16f, y + 0.08f, -0.16f, 0.16f, y + 0.62f, 0.16f,
                    be.visualEmissionRgb(), 210);
        }

        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(CrystalFurnaceControllerBlockEntity be) {
        return true;
    }

    @Override public AABB getRenderBoundingBox(CrystalFurnaceControllerBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(3.0, 5.0, 3.0);
    }
}
