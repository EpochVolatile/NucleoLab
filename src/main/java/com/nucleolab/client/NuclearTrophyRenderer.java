package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nucleolab.frontier.NuclearTrophyBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Rotating Glowing 3D Miniature Monument Hologram Pedestal (6 Unlockable Nuclear Engineering Trophies!). */
final class NuclearTrophyRenderer implements BlockEntityRenderer<NuclearTrophyBlockEntity> {
    NuclearTrophyRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(NuclearTrophyBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        float angle = ((t + partial) * 2.4f) % 360f;
        float bob = 0.05f * (float) Math.sin((t + partial) * 0.12);
        pose.pushPose();
        pose.translate(0.5, 1.35 + bob, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        var p = pose.last();
        switch (be.hologramMode()) {
            case 0 -> { // Cherenkov Pool Core
                PlantMeshHelper.box(out, p, -0.22f, -0.20f, -0.22f, 0.22f, 0.20f, 0.22f, 0x38BDF8, 120);
                PlantMeshHelper.box(out, p, -0.12f, -0.16f, -0.12f, 0.12f, 0.16f, 0.12f, 0x67E8F9, 220);
            }
            case 1 -> { // Tokamak Glowing Torus
                PlantMeshHelper.box(out, p, -0.32f, -0.10f, -0.32f, 0.32f, 0.10f, 0.32f, 0xE879F9, 130);
                PlantMeshHelper.box(out, p, -0.10f, -0.24f, -0.10f, 0.10f, 0.24f, 0.10f, 0x94A3B8, 220);
            }
            case 2 -> { // 6-Layer Onion Collider
                int[] cols = {0x22D3EE, 0xFACC15, 0xA855F7, 0xF43F5E};
                for (int i = 0; i < 4; i++) {
                    float r = 0.08f + i * 0.06f;
                    PlantMeshHelper.box(out, p, -0.26f, -r, -r, 0.26f, r, r, cols[i], i == 0 ? 220 : 75);
                }
            }
            case 3 -> { // Double Concrete Containment Dome
                PlantMeshHelper.box(out, p, -0.26f, -0.22f, -0.26f, 0.26f, 0.10f, 0.26f, 0xCBD5E1, 130);
                PlantMeshHelper.box(out, p, -0.20f, 0.10f, -0.20f, 0.20f, 0.26f, 0.20f, 0x34D399, 175);
            }
            case 4 -> { // NERVA Nuclear Rocket
                PlantMeshHelper.box(out, p, -0.10f, -0.10f, -0.10f, 0.10f, 0.34f, 0.10f, 0xE2E8F0, 235);
                PlantMeshHelper.box(out, p, -0.07f, -0.34f, -0.07f, 0.07f, -0.10f, 0.07f, 0x22D3EE, 220);
            }
            case 5 -> { // Synchrotron Storage Ring
                for (int k = 0; k < 8; k++) {
                    double a = k * Math.PI / 4.0;
                    float cx = (float) (Math.cos(a) * 0.28);
                    float cz = (float) (Math.sin(a) * 0.28);
                    PlantMeshHelper.box(out, p, cx - 0.06f, -0.06f, cz - 0.06f, cx + 0.06f, 0.06f, cz + 0.06f, 0x22C55E, 210);
                }
                PlantMeshHelper.box(out, p, -0.34f, -0.02f, -0.02f, 0.34f, 0.02f, 0.02f, 0xFEF08A, 220);
            }
            case 6 -> { // CSNS Spallation Monolith + 3 Radial TOF Beams
                PlantMeshHelper.box(out, p, -0.14f, -0.16f, -0.14f, 0.14f, 0.16f, 0.14f, 0x475569, 235);
                PlantMeshHelper.box(out, p, -0.38f, -0.03f, -0.03f, 0.38f, 0.03f, 0.03f, 0x38BDF8, 195);
                PlantMeshHelper.box(out, p, -0.03f, -0.03f, -0.38f, 0.03f, 0.03f, 0.38f, 0xFEF08A, 195);
            }
            case 7 -> { // UF6 Centrifuge Cascade & PUREX Columns
                for (int i = -1; i <= 1; i++) {
                    PlantMeshHelper.box(out, p, i * 0.18f - 0.05f, -0.24f, -0.05f, i * 0.18f + 0.05f, 0.26f, 0.05f, i == 0 ? 0xF59E0B : 0x38BDF8, 200);
                }
            }
            case 8 -> { // JUNO Acrylic Neutrino Sphere
                PlantMeshHelper.box(out, p, -0.26f, -0.26f, -0.26f, 0.26f, 0.26f, 0.26f, 0x0EA5E9, 90);
                PlantMeshHelper.box(out, p, -0.16f, -0.16f, -0.16f, 0.16f, 0.16f, 0.16f, 0xFDE047, 170);
            }
            case 9 -> { // 64-Nuclide Atomic Orbit Hologram
                PlantMeshHelper.box(out, p, -0.08f, -0.08f, -0.08f, 0.08f, 0.08f, 0.08f, 0xFACC15, 240);
                PlantMeshHelper.box(out, p, -0.32f, -0.02f, -0.02f, 0.32f, 0.02f, 0.02f, 0x38BDF8, 170);
                PlantMeshHelper.box(out, p, -0.02f, -0.32f, -0.02f, 0.02f, 0.32f, 0.02f, 0xA855F7, 170);
            }
            case 10 -> { // Cosmic-Ray Muography Khufu Pyramid + Glowing Hidden Void!
                PlantMeshHelper.box(out, p, -0.30f, -0.22f, -0.30f, 0.30f, -0.04f, 0.30f, 0xD97706, 95);
                PlantMeshHelper.box(out, p, -0.20f, -0.04f, -0.20f, 0.20f, 0.14f, 0.20f, 0xD97706, 95);
                PlantMeshHelper.box(out, p, -0.10f, 0.14f, -0.10f, 0.10f, 0.28f, 0.10f, 0xD97706, 95);
                PlantMeshHelper.box(out, p, -0.11f, -0.02f, -0.05f, 0.11f, 0.07f, 0.05f, 0x38BDF8, 250);
            }
            case 11 -> { // Centennial 100-Experiment Golden Crown Atom!
                PlantMeshHelper.box(out, p, -0.12f, -0.12f, -0.12f, 0.12f, 0.12f, 0.12f, 0xFACC15, 250);
                PlantMeshHelper.box(out, p, -0.34f, -0.03f, -0.03f, 0.34f, 0.03f, 0.03f, 0x34D399, 210);
                PlantMeshHelper.box(out, p, -0.03f, -0.34f, -0.03f, 0.03f, 0.34f, 0.03f, 0x38BDF8, 210);
                PlantMeshHelper.box(out, p, -0.03f, -0.03f, -0.34f, 0.03f, 0.03f, 0.34f, 0xF472B6, 210);
            }
            case 12 -> { // 1.7 Ga Oklo Gabon Natural Sandstone Uranium Geyser Core!
                PlantMeshHelper.box(out, p, -0.26f, -0.22f, -0.26f, 0.26f, 0.20f, 0.26f, 0xB45309, 130);
                PlantMeshHelper.box(out, p, -0.14f, -0.12f, -0.14f, 0.14f, 0.12f, 0.14f, 0x22C55E, 245);
                PlantMeshHelper.box(out, p, -0.06f, 0.12f, -0.06f, 0.06f, 0.30f, 0.06f, 0x38BDF8, 220);
            }
            case 13 -> { // 1942 Chicago Pile-1 Oblate Graphite Ellipsoid + Cadmium Zip Rod!
                PlantMeshHelper.box(out, p, -0.30f, -0.16f, -0.30f, 0.30f, 0.16f, 0.30f, 0x334155, 220);
                PlantMeshHelper.box(out, p, -0.22f, -0.24f, -0.22f, 0.22f, 0.24f, 0.22f, 0x475569, 210);
                PlantMeshHelper.box(out, p, -0.03f, -0.04f, -0.34f, 0.03f, 0.04f, 0.34f, 0xEF4444, 245);
            }
            case 14 -> { // 5 MV Tandem AMS Beamline + 90-Degree Analyzing Magnet!
                PlantMeshHelper.box(out, p, -0.34f, -0.06f, -0.06f, 0.10f, 0.06f, 0.06f, 0x38BDF8, 220);
                PlantMeshHelper.box(out, p, 0.04f, -0.12f, -0.12f, 0.28f, 0.12f, 0.12f, 0xF59E0B, 235);
                PlantMeshHelper.box(out, p, 0.10f, -0.05f, 0.10f, 0.22f, 0.05f, 0.34f, 0xA855F7, 230);
            }
            case 15 -> { // Cold-Neutron Ni-58 Supermirror SANS Guide + Bragg Ring!
                PlantMeshHelper.box(out, p, -0.34f, -0.05f, -0.05f, 0.12f, 0.05f, 0.05f, 0x94A3B8, 220);
                PlantMeshHelper.box(out, p, 0.16f, -0.22f, -0.22f, 0.24f, 0.22f, 0.22f, 0x38BDF8, 210);
                PlantMeshHelper.box(out, p, 0.20f, -0.10f, -0.10f, 0.28f, 0.10f, 0.10f, 0x22C55E, 250);
            }
            case 16 -> { // Ultracold Neutron Halbach Magneto-Gravitational Levitation Bowl!
                PlantMeshHelper.box(out, p, -0.26f, -0.20f, -0.26f, 0.26f, 0.04f, 0.26f, 0xA855F7, 175);
                PlantMeshHelper.box(out, p, -0.10f, 0.06f, -0.10f, 0.10f, 0.24f, 0.10f, 0x38BDF8, 245);
            }
            case 17 -> { // Fermilab/BNL Muon (g-2) 1.45 T Magic-Momentum Superconducting Storage Ring!
                for (int s = 0; s < 8; s++) {
                    double a = s * Math.PI / 4.0;
                    float x = (float) (Math.cos(a) * 0.26);
                    float z = (float) (Math.sin(a) * 0.26);
                    PlantMeshHelper.box(out, p, x - 0.06f, -0.06f, z - 0.06f, x + 0.06f, 0.06f, z + 0.06f,
                            s % 2 == 0 ? 0x38BDF8 : 0xFACC15, 240);
                }
            }
            case 18 -> { // CERN ALPHA-g Vertical Antihydrogen Gravity Drop Tower!
                PlantMeshHelper.box(out, p, -0.10f, -0.32f, -0.10f, 0.10f, 0.32f, 0.10f, 0x38BDF8, 175);
                PlantMeshHelper.box(out, p, -0.18f, -0.26f, -0.18f, 0.18f, -0.14f, 0.18f, 0xF43F5E, 250);
                PlantMeshHelper.box(out, p, -0.16f, 0.14f, -0.16f, 0.16f, 0.24f, 0.16f, 0xA855F7, 210);
            }
            case 19 -> { // LIGO L-Shaped Laser Interferometer & GW170817 Kilonova Gold Burst!
                PlantMeshHelper.box(out, p, -0.28f, -0.04f, -0.28f, 0.28f, 0.04f, -0.18f, 0x38BDF8, 220);
                PlantMeshHelper.box(out, p, -0.28f, -0.04f, -0.28f, -0.18f, 0.04f, 0.28f, 0x38BDF8, 220);
                PlantMeshHelper.box(out, p, -0.04f, -0.04f, -0.04f, 0.20f, 0.20f, 0.20f, 0xFACC15, 250);
            }
            case 20 -> { // Borexino Solar Core pp-Chain & CNO Fusion Golden Sphere!
                PlantMeshHelper.box(out, p, -0.22f, -0.22f, -0.22f, 0.22f, 0.22f, 0.22f, 0xF59E0B, 170);
                PlantMeshHelper.box(out, p, -0.13f, -0.13f, -0.13f, 0.13f, 0.13f, 0.13f, 0xFEF08A, 255);
            }
            case 21 -> { // 18 MeV H- Stripper-Foil Medical Cyclotron Ring & Extracted Proton Beam!
                PlantMeshHelper.box(out, p, -0.26f, -0.07f, -0.26f, 0.26f, 0.07f, 0.26f, 0x38BDF8, 195);
                PlantMeshHelper.box(out, p, -0.10f, -0.12f, -0.10f, 0.10f, 0.12f, 0.10f, 0xA855F7, 240);
                PlantMeshHelper.box(out, p, 0.16f, -0.04f, -0.04f, 0.36f, 0.04f, 0.04f, 0xFACC15, 255);
            }
            case 22 -> { // Thorium FLiBe Molten-Salt Redox & Online He-Sparging Loop!
                PlantMeshHelper.box(out, p, -0.22f, -0.22f, -0.22f, 0.22f, 0.22f, 0.22f, 0x22C55E, 175);
                PlantMeshHelper.box(out, p, -0.08f, -0.16f, -0.08f, 0.08f, 0.26f, 0.08f, 0xE0F2FE, 240);
            }
            case 23 -> { // Tokamak W-184 Monoblock Divertor Radiative Detachment Plume!
                PlantMeshHelper.box(out, p, -0.28f, -0.22f, -0.18f, 0.28f, -0.10f, 0.18f, 0x475569, 240);
                PlantMeshHelper.box(out, p, -0.18f, -0.06f, -0.12f, 0.18f, 0.22f, 0.12f, 0x38BDF8, 225);
                PlantMeshHelper.box(out, p, -0.08f, 0.16f, -0.08f, 0.08f, 0.30f, 0.08f, 0xF43F5E, 250);
            }
            case 24 -> { // LEGEND-1000 76Ge 0vbb Liquid Argon Cryostat & Golden Crystal String!
                PlantMeshHelper.box(out, p, -0.24f, -0.26f, -0.24f, 0.24f, 0.26f, 0.24f, 0x38BDF8, 125);
                PlantMeshHelper.box(out, p, -0.10f, -0.16f, -0.10f, 0.10f, 0.16f, 0.10f, 0xFACC15, 255);
            }
            case 25 -> { // Deep-Space 1 MWe NEP Xenon Ion Thruster & Glowing Cyan Plume!
                PlantMeshHelper.box(out, p, -0.22f, -0.24f, -0.22f, 0.22f, -0.06f, 0.22f, 0x475569, 240);
                PlantMeshHelper.box(out, p, -0.11f, -0.06f, -0.11f, 0.11f, 0.30f, 0.11f, 0x38BDF8, 235);
                PlantMeshHelper.box(out, p, -0.05f, 0.02f, -0.05f, 0.05f, 0.34f, 0.05f, 0xE0F2FE, 255);
            }
            case 26 -> { // ITER 20 K Shattered-Pellet Disruption Shield & Frozen Shard Cloud!
                PlantMeshHelper.box(out, p, -0.32f, -0.07f, -0.07f, -0.02f, 0.07f, 0.07f, 0x334155, 235);
                PlantMeshHelper.box(out, p, 0.04f, -0.14f, -0.14f, 0.26f, 0.14f, 0.14f, 0xE0F2FE, 240);
                PlantMeshHelper.box(out, p, 0.12f, -0.20f, -0.06f, 0.28f, 0.20f, 0.06f, 0x38BDF8, 220);
            }
            case 27 -> { // 3.0 Tesla Superconducting MRI Bore & Precessing 1H Proton Larmor Spin!
                PlantMeshHelper.box(out, p, -0.26f, -0.10f, -0.26f, 0.26f, 0.04f, 0.26f, 0xE2E8F0, 210);
                PlantMeshHelper.box(out, p, -0.07f, 0.04f, -0.07f, 0.07f, 0.30f, 0.07f, 0x38BDF8, 255);
            }
            case 28 -> { // Heavy-Ion Radiobiology DNA Double Helix & High-LET Bragg Track!
                PlantMeshHelper.box(out, p, -0.16f, -0.24f, -0.06f, -0.06f, 0.24f, 0.06f, 0x22C55E, 240);
                PlantMeshHelper.box(out, p, 0.06f, -0.24f, -0.06f, 0.16f, 0.24f, 0.06f, 0x38BDF8, 240);
                PlantMeshHelper.box(out, p, -0.22f, -0.03f, -0.03f, 0.22f, 0.03f, 0.03f, 0xFACC15, 255);
            }
            case 29 -> { // Thorium-229 148.38 nm VUV Nuclear Optical Clock Cavity & CaF2 Crystal!
                PlantMeshHelper.box(out, p, -0.34f, -0.03f, -0.03f, 0.34f, 0.03f, 0.03f, 0xA855F7, 245);
                PlantMeshHelper.box(out, p, -0.14f, -0.14f, -0.14f, 0.14f, 0.14f, 0.14f, 0xFACC15, 255);
            }
            case 30 -> { // Girdler-Sulfide Heavy-Water (D2O) Twin 32 C / 130 C Exchange Towers!
                PlantMeshHelper.box(out, p, -0.26f, -0.24f, -0.10f, -0.06f, 0.28f, 0.10f, 0x38BDF8, 225);
                PlantMeshHelper.box(out, p, 0.06f, -0.24f, -0.10f, 0.26f, 0.28f, 0.10f, 0xF59E0B, 225);
                PlantMeshHelper.box(out, p, -0.06f, 0.02f, -0.06f, 0.06f, 0.14f, 0.06f, 0x22C55E, 250);
            }
            case 31 -> { // Aneutronic D-He3 / p-B11 High-Beta FRC & Direct Inductive Converter!
                PlantMeshHelper.box(out, p, -0.32f, -0.10f, -0.14f, -0.20f, 0.14f, 0.14f, 0xD97706, 225);
                PlantMeshHelper.box(out, p, 0.20f, -0.10f, -0.14f, 0.32f, 0.14f, 0.14f, 0xD97706, 225);
                PlantMeshHelper.box(out, p, -0.16f, -0.08f, -0.10f, 0.16f, 0.12f, 0.10f, 0x34D399, 255);
            }
            default -> { // Dual-Barrier 0.00 Bq/L Nuclear Desalination & City District Heating Hub!
                PlantMeshHelper.box(out, p, -0.26f, -0.16f, -0.16f, 0.26f, 0.06f, 0.16f, 0x94A3B8, 220);
                PlantMeshHelper.box(out, p, -0.20f, 0.08f, -0.08f, 0.20f, 0.24f, 0.08f, 0x38BDF8, 250);
                PlantMeshHelper.box(out, p, -0.08f, -0.26f, -0.08f, 0.08f, -0.16f, 0.08f, 0xF59E0B, 240);
            }
        }
        pose.popPose();
    }
}
