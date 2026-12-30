package com.nucleolab.medicine;

import com.nucleolab.accelerator.AcceleratorContent;
import com.nucleolab.apps.AppsContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.medicine.PetSpectTomographSimulator;
import com.nucleolab.physics.medicine.PetSpectTomographSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.medicine.MedicineContent.*;

/** Clinical 3D TOF PET/CT & SPECT Nuclear Medicine Tomograph Console (scales to 1:1 7x5x9 Clinical Imaging Suite!). */
public final class PetCtScannerBlockEntity extends HallConsole {
    private ImagingModality modality = ImagingModality.TOF_PET_CT;
    private PetCrystal crystal = PetCrystal.LYSO_CE_TOF;
    private boolean ctAttenuationOn = true;
    private boolean coincidenceOrCollimatorOn = true;
    private int windowTenthsNs = 45; // 4.5 ns optimal LYSO TOF coincidence window
    private boolean visualScanning;

    PetCtScannerBlockEntity(BlockPos pos, BlockState state) {
        super(PET_CT_ENTITY.get(), pos, state, PET_CT_MENU,
                MonumentalKind.PET_CT_SUITE_1TO1, 5);
        if(state.is(MedicineContent.SPECT.get()))modality=ImagingModality.SPECT_GAMMA_CAMERA;
    }

    public boolean visualScanning() { return visualScanning; }
    public ImagingModality modality() { return modality; }

    public void configure(ImagingModality mod, PetCrystal crys, boolean ctOn, boolean coinOn, double winNs) {
        modality = mod;
        crystal = crys;
        ctAttenuationOn = ctOn;
        coincidenceOrCollimatorOn = coinOn;
        windowTenthsNs = (int) Math.round(Math.clamp(winNs, 1.0, 40.0) * 10.0);
        visualScanning=false;
        syncVisuals();
        setChanged();
    }

    public boolean hasPositronTracer() {
        return stack(0).is(AcceleratorContent.FDG_F18_VIAL.get())
                || stack(1).is(AcceleratorContent.FDG_F18_VIAL.get())
                || acceptsSample(stack(0), "f18", "ga68", "c11", "na22")
                || acceptsSample(stack(1), "f18", "ga68", "c11", "na22");
    }

    public boolean hasSinglePhotonTracer() {
        return stack(0).is(AppsContent.TRACER.get()) || stack(1).is(AppsContent.TRACER.get())
                || stack(0).is(AcceleratorContent.LU177_PSMA_VIAL.get())
                || stack(1).is(AcceleratorContent.LU177_PSMA_VIAL.get())
                || acceptsSample(stack(0), "tc99m", "lu177", "i131")
                || acceptsSample(stack(1), "tc99m", "lu177", "i131");
    }

    public ScanResult evaluate() {
        return PetSpectTomographSimulator.evaluate(new ScanInput(
                modality, crystal, hasPositronTracer(), hasSinglePhotonTracer(),
                ctAttenuationOn, coincidenceOrCollimatorOn, windowTenthsNs / 10.0, monumentalScale));
    }

    public boolean runScan(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { visualScanning = false; }

    @Override protected void slotChanged(int slot) {
        super.slotChanged(slot);
        // Standalone teaching consoles have no hall signal to reset after a swap.
        if (visualScanning) {
            visualScanning=false;
            syncVisuals();
        }
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var r = evaluate();
        visualScanning = r.diagnosticQualified();
        if (r.diagnosticQualified() && player != null) {
            com.nucleolab.oncology.Treatment.image(player,this);
            boolean isTofPet = modality == ImagingModality.TOF_PET_CT && crystal == PetCrystal.LYSO_CE_TOF;
            boolean isSpect = modality == ImagingModality.SPECT_GAMMA_CAMERA;
            GuideProgress.observeMedicineLab(player, isTofPet ? 0 : (isSpect ? 1 : 0));
            if (stack(0).is(AC225_TAT_VIAL.get()) || stack(1).is(AC225_TAT_VIAL.get())) {
                GuideProgress.discoverNuclide(player, "ac225");
            }
            // A therapy reference is compared only after a qualified scan with a separate tracer.
            if (stack(0).is(AcceleratorContent.AT211_TAT_VIAL.get()) || stack(1).is(AcceleratorContent.AT211_TAT_VIAL.get())) {
                GuideProgress.discoverNuclide(player, "at211");
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("bench.nucleolab.tat"));
            }
            if (monumentalScale) GuideProgress.observeMonumental1to1(player);
        }
        syncVisuals();
        setChanged();
        return r.diagnosticQualified();
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        if (button==0 && facility()!=0) return false;
        switch (button) {
            case 0 -> modality = modality == ImagingModality.TOF_PET_CT
                    ? ImagingModality.SPECT_GAMMA_CAMERA : ImagingModality.TOF_PET_CT;
            case 1 -> crystal = crystal == PetCrystal.LYSO_CE_TOF ? PetCrystal.BGO_NON_TOF : PetCrystal.LYSO_CE_TOF;
            case 2 -> ctAttenuationOn = !ctAttenuationOn;
            case 3 -> coincidenceOrCollimatorOn = !coincidenceOrCollimatorOn;
            case 4 -> windowTenthsNs = windowTenthsNs >= 240 ? 45 : 250; // 4.5 ns vs 25.0 ns wide random flood
            default -> { return false; }
        }
        visualScanning=false;
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> modality.ordinal();
            case 1 -> crystal.ordinal();
            case 2 -> windowTenthsNs;
            case 3 -> (ctAttenuationOn ? 1 : 0) | (coincidenceOrCollimatorOn ? 2 : 0)
                    | (hasPositronTracer() ? 4 : 0) | (hasSinglePhotonTracer() ? 8 : 0)
                    | (monumentalScale ? 16 : 0);
            case 4 -> visualScanning ? 1 : 0;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Mod", modality.ordinal());
        tag.putInt("Cry", crystal.ordinal());
        tag.putBoolean("Ct", ctAttenuationOn);
        tag.putBoolean("Coin", coincidenceOrCollimatorOn);
        tag.putInt("Win", windowTenthsNs);
        tag.putBoolean("Vis", visualScanning);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        modality = ImagingModality.values()[Math.floorMod(tag.getInt("Mod"), 2)];
        crystal = PetCrystal.values()[Math.floorMod(tag.getInt("Cry"), 2)];
        ctAttenuationOn = !tag.contains("Ct") || tag.getBoolean("Ct");
        coincidenceOrCollimatorOn = !tag.contains("Coin") || tag.getBoolean("Coin");
        windowTenthsNs = tag.contains("Win") ? tag.getInt("Win") : 45;
        visualScanning = tag.getBoolean("Vis");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putInt("Mod", modality.ordinal());
        tag.putBoolean("Vis", visualScanning);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
