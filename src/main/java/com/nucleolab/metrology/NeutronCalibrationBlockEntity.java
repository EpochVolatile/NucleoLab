package com.nucleolab.metrology;

import com.nucleolab.LabSounds;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.ic.IcContent;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.metrology.NeutronStandardsSimulator;
import com.nucleolab.physics.metrology.NeutronStandardsSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.metrology.MetrologyContent.*;

/**
 * Dual-mode Neutron Metrology Hall Bench:
 *  Mode 0: ISO 8529 Low-Scatter Hall + Fe/Borated-PE Shadow Cone direct-minus-scatter H*(10) calibration!
 *  Mode 1: Standard Thermal Graphite Pile + Bare vs Cadmium-Covered Au-197 Foil Cadmium Ratio (R_Cd)!
 */
public final class NeutronCalibrationBlockEntity extends HallConsole {
    private boolean thermalPileMode = false;
    private int sourceOrdinal = 0; // CF252, AM_BE, D2O_CF252
    private int distanceCm = 150;
    private boolean lowScatterGrid = true;
    private boolean subtractionRunDone = false;
    private boolean compareBareAndCdDone = false;
    private boolean visualCone;


    NeutronCalibrationBlockEntity(BlockPos pos, BlockState state) {
        super(NEUTRON_CAL_ENTITY.get(), pos, state, NEUTRON_CAL_MENU, MonumentalKind.METROLOGY_HALL_1TO1, 3);
    }

    public int detectorDistanceCm() { return distanceCm; }
    public boolean thermalMode() { return thermalPileMode; }
    public boolean visualCone() { return visualCone; }

    public void configureShadowCone(NeutronStandardSource src, int distCm, boolean lowScatter, boolean subDone) {
        thermalPileMode = false;
        sourceOrdinal = src.ordinal();
        distanceCm = Math.clamp(distCm, 75, 300);
        lowScatterGrid = lowScatter;
        subtractionRunDone = subDone;
        syncVisuals();
        setChanged();
    }

    public void configureThermalPile(boolean compareDone) {
        thermalPileMode = true;
        compareBareAndCdDone = compareDone;
        syncVisuals();
        setChanged();
    }

    public ShadowConeResult evaluateShadowCone() {
        var srcs = NeutronStandardSource.values();
        boolean hasCone = stack(1).is(SHADOW_CONE_ASSEMBLY.get());
        return NeutronStandardsSimulator.evaluateShadowConeHall(new ShadowConeInput(
                srcs[Math.floorMod(sourceOrdinal, srcs.length)], distanceCm / 100.0,
                lowScatterGrid, hasCone, hasCone && subtractionRunDone));
    }

    public ThermalPileResult evaluateThermalPile() {
        boolean hasCd = stack(1).is(CADMIUM_FOIL_COVER.get());
        return NeutronStandardsSimulator.evaluateThermalPile(new ThermalPileInput(
                true, hasCd, hasCd && compareBareAndCdDone, 50_000.0));
    }

    public record ReferenceField(boolean thermal,double fluenceRate) {}

    public ReferenceField referenceField(boolean verify) {
        if(!(verify?verifyLive():running()) || stack(0).isEmpty())return null;
        if(thermalPileMode) {
            var result=evaluateThermalPile();
            return stack(0).is(IcContent.GOLD_ACTIVATION_FOIL.get()) && result.thermalQualified()
                    ? new ReferenceField(true,result.pureThermalFluenceCm2S()):null;
        }
        var result=evaluateShadowCone();
        return result.iso8529Qualified()?new ReferenceField(false,result.directFluenceCm2S()):null;
    }

    public boolean runAndCertify(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        if (stack(0).isEmpty()) return false;
        long tick = level != null ? level.getGameTime() : 0L;
        if (!thermalPileMode) {
            if (stack(1).is(SHADOW_CONE_ASSEMBLY.get())) subtractionRunDone = true;
            var r = evaluateShadowCone();
            if (!r.iso8529Qualified()) return false;
            String subj = stack(0).getItem().builtInRegistryHolder().key().location().getPath();
            issueCert("iso8529_shadow_cone", subj, 1.0, r.expandedUncertaintyPctK2(), tick);
            if (player != null) {
                GuideProgress.observeNeutronMetrology(player, false, true, false);
                if (monumentalScale) GuideProgress.observeMonumental1to1(player);
            }
            syncVisuals();
            return true;
        } else {
            if (!stack(0).is(IcContent.GOLD_ACTIVATION_FOIL.get())) return false;
            if (stack(1).is(CADMIUM_FOIL_COVER.get())) compareBareAndCdDone = true;
            var r = evaluateThermalPile();
            if (!r.thermalQualified()) return false;
            issueCert("thermal_pile_rcd", "gold_foil_cd", 1.0, r.expandedUncertaintyPctK2(), tick);
            if (player != null) {
                GuideProgress.observeNeutronMetrology(player, false, false, true);
                if (monumentalScale) GuideProgress.observeMonumental1to1(player);
            }
            syncVisuals();
            return true;
        }
    }

    private void issueCert(String std, String subj, double factor, double u95, long tick) {
        LabSounds.play(this, LabSounds.CALIBRATED);
        if (stack(2).is(CALIBRATION_CERTIFICATE.get()) && stack(3).isEmpty()) {
            items.extractItem(2, 1, false);
            items.setStackInSlot(3, CalibrationCertificateItem.of(new CalibrationCertificateComponent(
                    "neutron", std, subj, factor, u95, tick)));
        }
        setChanged();
    }

    @Override protected void slotChanged(int slot) {
        super.slotChanged(slot);
        // Changing a probe, foil or cover invalidates a comparison. Paper and output are independent.
        if (slot == 0 || slot == 1) {
            subtractionRunDone = false;
            compareBareAndCdDone = false;
        }
        syncVisuals();
    }

    private void syncVisuals() {
        visualCone = stack(1).is(SHADOW_CONE_ASSEMBLY.get());
        if (level instanceof ServerLevel sl) {
            sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> thermalPileMode = !thermalPileMode;
            case 1 -> {
                if (thermalPileMode) return false;
                sourceOrdinal = (sourceOrdinal + 1) % NeutronStandardSource.values().length;
            }
            case 2 -> {
                if (thermalPileMode) return false;
                lowScatterGrid = !lowScatterGrid;
            }
            case 4 -> {
                if(thermalPileMode)return false;
                distanceCm=distanceCm>=300?75:25*(distanceCm/25+1);
            }
            default -> { return false; }
        }
        // A comparison made at another station, floor or source is not transferable.
        subtractionRunDone = false;
        compareBareAndCdDone = false;
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (thermalPileMode ? 1 : 0) | (lowScatterGrid ? 2 : 0) | (subtractionRunDone ? 4 : 0)
                    | (compareBareAndCdDone ? 8 : 0) | (stack(1).is(SHADOW_CONE_ASSEMBLY.get()) ? 16 : 0)
                    | (stack(1).is(CADMIUM_FOIL_COVER.get()) ? 32 : 0);
            case 1 -> sourceOrdinal;
            case 2 -> distanceCm;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putBoolean("Pile", thermalPileMode);
        tag.putInt("Src", sourceOrdinal);
        tag.putInt("Dist", distanceCm);
        tag.putBoolean("LowScat", lowScatterGrid);
        tag.putBoolean("Sub", subtractionRunDone);
        tag.putBoolean("CdCmp", compareBareAndCdDone);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        thermalPileMode = tag.getBoolean("Pile");
        sourceOrdinal = Math.floorMod(tag.getInt("Src"), NeutronStandardSource.values().length);
        distanceCm = tag.contains("Dist") ? Math.clamp(tag.getInt("Dist"),75,300) : 150;
        lowScatterGrid = !tag.contains("LowScat") || tag.getBoolean("LowScat");
        subtractionRunDone = tag.getBoolean("Sub");
        compareBareAndCdDone = tag.getBoolean("CdCmp");
        monumentalScale = tag.getBoolean("Mon");
        visualCone = tag.contains("Cone") ? tag.getBoolean("Cone") : stack(1).is(SHADOW_CONE_ASSEMBLY.get());
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Cone", visualCone);
        tag.putInt("Dist", distanceCm);
        tag.putBoolean("Pile", thermalPileMode);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
