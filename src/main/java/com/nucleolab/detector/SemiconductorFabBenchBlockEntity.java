package com.nucleolab.detector;

import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.detector.DetectorArchetype;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * Semiconductor Cleanroom Lithography, Metallization & Packaging Bench:
 *  - Slot 0: Semiconductor Wafer (n_type_silicon_wafer -> SBD | high_resistivity_silicon_wafer -> PIN |
 *            sc_cvd_diamond_wafer / poly_cvd_diamond_wafer -> CVD Diamond)
 *  - Slot 1: Electrode / Junction (gold_evaporation_target for SBD/Diamond | dopant_implant_kit for PIN)
 *  - Slot 2: Optional SiO2 Surface Passivation (sio2_passivation_film)
 *  - Slot 3: Optional Equipotential Guard Ring (guard_ring_assembly)
 *  - Slot 4: Optional Alumina Ceramic Feedthrough (ceramic_feedthrough)
 *  - Slot 5: Output SemiconductorDetectorItem (preserving all real craft flaws for I-V bench testing!)
 */
public final class SemiconductorFabBenchBlockEntity extends LabMachine {
    private boolean cleanroomClean = true;      // False simulates SBD fingerprint/oil contamination!
    private int goldThicknessNm = 30;           // 30 nm ideal vs 95 nm thick (blocks alpha!)
    private boolean highResistivity = true;     // PIN: 12 kOhm*cm vs 0.8 kOhm*cm low-res
    private boolean leakCheckPassed = true;     // Hermetic package leak check

    SemiconductorFabBenchBlockEntity(BlockPos pos, BlockState state) {
        super(SEMI_FAB_ENTITY.get(), pos, state, SEMI_FAB_MENU);
    }

    public void configure(boolean clean, int auNm, boolean highRho, boolean leakPass) {
        cleanroomClean = clean;
        goldThicknessNm = Math.max(20, Math.min(120, auNm));
        highResistivity = highRho;
        leakCheckPassed = leakPass;
        setChanged();
    }

    public DetectorArchetype detectedTarget() {
        var wafer = stack(0);
        if (wafer.is(N_TYPE_SILICON_WAFER.get())) return DetectorArchetype.SBD_SILICON;
        if (wafer.is(HIGH_RESISTIVITY_SILICON_WAFER.get())) return DetectorArchetype.SI_PIN;
        if (wafer.is(SC_CVD_DIAMOND_WAFER.get()) || wafer.is(POLY_CVD_DIAMOND_WAFER.get())) {
            return DetectorArchetype.CVD_DIAMOND;
        }
        return null;
    }

    public boolean fabricateNow() {
        var target = detectedTarget();
        if (target == null || !stack(5).isEmpty()) return false;
        // Require electrode/implant material matching tier
        boolean hasContact = target == DetectorArchetype.SI_PIN
                ? stack(1).is(DOPANT_IMPLANT_KIT.get())
                : stack(1).is(GOLD_EVAPORATION_TARGET.get());
        if (!hasContact) return false;

        boolean scDiamond = stack(0).is(SC_CVD_DIAMOND_WAFER.get());
        boolean hasPassivation = stack(2).is(SIO2_PASSIVATION_FILM.get());
        boolean hasGuard = stack(3).is(GUARD_RING_ASSEMBLY.get());
        boolean hasCeramic = stack(4).is(CERAMIC_FEEDTHROUGH.get());

        items.extractItem(0, 1, false);
        items.extractItem(1, 1, false);
        if (hasPassivation) items.extractItem(2, 1, false);
        if (hasGuard) items.extractItem(3, 1, false);
        if (hasCeramic) items.extractItem(4, 1, false);

        double rho = target == DetectorArchetype.SI_PIN ? (highResistivity ? 12.0 : 0.8) : 2.0;
        double defects = target == DetectorArchetype.CVD_DIAMOND ? (scDiamond ? 0.05 : 0.45) : 0.0;
        boolean passOk = target == DetectorArchetype.SBD_SILICON ? true : hasPassivation;

        var comp = new SemiconductorDetectorComponent(
                target.id,
                cleanroomClean,
                target == DetectorArchetype.SBD_SILICON ? goldThicknessNm : 40.0,
                rho,
                passOk,
                scDiamond,
                defects,
                hasGuard,
                hasCeramic,
                leakCheckPassed,
                false, 0.0, 0.0, 0.0, 0.0
        );
        items.setStackInSlot(5, SemiconductorDetectorItem.of(comp));
        setChanged();
        return true;
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> { return fabricateNow(); }
            case 1 -> cleanroomClean = !cleanroomClean;
            case 2 -> goldThicknessNm = goldThicknessNm <= 45 ? 95 : 30;
            case 3 -> highResistivity = !highResistivity;
            case 4 -> leakCheckPassed = !leakCheckPassed;
            default -> { return false; }
        }
        setChanged();
        return true;
    }

    @Override protected int reading(int index) {
        return switch (index) {
            case 0 -> cleanroomClean ? 1 : 0;
            case 1 -> goldThicknessNm;
            case 2 -> highResistivity ? 1 : 0;
            case 3 -> leakCheckPassed ? 1 : 0;
            default -> 0;
        };
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("clean")) cleanroomClean = tag.getBoolean("clean");
        if (tag.contains("auNm")) goldThicknessNm = tag.getInt("auNm");
        if (tag.contains("hiRho")) highResistivity = tag.getBoolean("hiRho");
        if (tag.contains("leak")) leakCheckPassed = tag.getBoolean("leak");
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("clean", cleanroomClean);
        tag.putInt("auNm", goldThicknessNm);
        tag.putBoolean("hiRho", highResistivity);
        tag.putBoolean("leak", leakCheckPassed);
    }
}
