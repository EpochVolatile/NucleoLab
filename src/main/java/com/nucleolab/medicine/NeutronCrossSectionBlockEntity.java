package com.nucleolab.medicine;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.medicine.NeutronCrossSectionSimulator;
import com.nucleolab.physics.medicine.NeutronCrossSectionSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.medicine.MedicineContent.*;

/** Interactive Breit-Wigner Resonance & Doppler Broadening Neutron Cross-Section Lab Console! */
public final class NeutronCrossSectionBlockEntity extends LabMachine {
    private static final double[] PROBE_ENERGIES_EV = {0.0253, 6.674, 2_000_000.0, 14_100_000.0};
    private int isotopeOrdinal = 1; // Default U-238 (6.674 eV Doppler broadening hero!)
    private int fuelTempK = 1200;   // 300 K cold vs 1200 K hot reactor fuel
    private int energyPreset = 1;   // 0=0.0253 eV, 1=6.674 eV, 2=2 MeV, 3=14.1 MeV
    private boolean visualResonant;

    NeutronCrossSectionBlockEntity(BlockPos pos, BlockState state) {
        super(CROSS_SECTION_ENTITY.get(), pos, state, CROSS_SECTION_MENU);
    }

    public boolean visualResonant() { return visualResonant; }
    public int fuelTempK() { return fuelTempK; }

    public void configure(TargetIsotope iso, int tempK, int presetIdx) {
        isotopeOrdinal = iso.ordinal();
        fuelTempK = Math.clamp(tempK, 300, 1800);
        energyPreset = Math.floorMod(presetIdx, PROBE_ENERGIES_EV.length);
        syncVisuals();
        setChanged();
    }

    public CrossSectionResult evaluate() {
        var all = TargetIsotope.values();
        var iso = all[Math.floorMod(isotopeOrdinal, all.length)];
        double e = PROBE_ENERGIES_EV[Math.floorMod(energyPreset, PROBE_ENERGIES_EV.length)];
        return NeutronCrossSectionSimulator.evaluate(new CrossSectionInput(iso, fuelTempK, e));
    }

    public boolean measureSpectrum(ServerPlayer player) {
        var r = evaluate();
        visualResonant = r.dopplerFeedbackProven() || r.sigmaAtProbeBarns() > 100.0;
        if (player != null) {
            if (r.dopplerFeedbackProven()) {
                GuideProgress.observeMedicineLab(player, 2);
                GuideProgress.discoverNuclide(player, "gd155");
                GuideProgress.discoverNuclide(player, "be10");
            } else if (TargetIsotope.values()[Math.floorMod(isotopeOrdinal, TargetIsotope.values().length)]
                    == TargetIsotope.XE135_POISON) {
                GuideProgress.observeMedicineLab(player, 3);
            }
        }
        syncVisuals();
        setChanged();
        return r.dopplerFeedbackProven() || r.sigmaAtProbeBarns() > 0.0;
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> isotopeOrdinal = (isotopeOrdinal + 1) % TargetIsotope.values().length;
            case 1 -> fuelTempK = fuelTempK >= 1200 ? 300 : fuelTempK + 300;
            case 2 -> energyPreset = (energyPreset + 1) % PROBE_ENERGIES_EV.length;
            case 3 -> measureSpectrum(player);
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> isotopeOrdinal;
            case 1 -> fuelTempK;
            case 2 -> energyPreset;
            case 3 -> visualResonant ? 1 : 0;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Iso", isotopeOrdinal);
        tag.putInt("Temp", fuelTempK);
        tag.putInt("EPre", energyPreset);
        tag.putBoolean("Vis", visualResonant);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        isotopeOrdinal = tag.contains("Iso") ? tag.getInt("Iso") : 1;
        fuelTempK = tag.contains("Temp") ? tag.getInt("Temp") : 1200;
        energyPreset = tag.contains("EPre") ? tag.getInt("EPre") : 1;
        visualResonant = tag.getBoolean("Vis");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putInt("Temp", fuelTempK);
        tag.putBoolean("Vis", visualResonant);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
