package com.nucleolab.advanced;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.detector.SpectrumDataCardItem;
import com.nucleolab.detector.SpectrumReportComponent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.CztElectrode;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.CztInput;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.CztResult;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.LaBr3Input;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.LaBr3Result;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.SddInput;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.SddResult;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.XrfTarget;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.radiation.RadiationContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.advanced.AdvancedContent.*;

/**
 * Modern High-Resolution Spectrometer Bench supporting:
 *  1. CdZnTe (CZT): Room-temp 1.45% FWHM with Frisch Grid/Pixel vs Planar hole-tailing & Te-inclusion anneal!
 *  2. LaBr3(Ce): 2.8% FWHM / 16 ns scintillator + natural La-138 (789/1436 keV) self-BG + rapid deliquescence!
 *  3. Silicon Drift Detector (SDD): -30 C Peltier + drift rings resolving 125 eV XRF on Fe/Cu/Au/Pb/Fe-55!
 */
public final class ModernSpectrometerBlockEntity extends LabMachine {
    private boolean cztFrischGrid = true;
    private boolean cztThmAnnealed = true;
    private int cztBiasV = 800;
    private boolean labr3Sealed = true;
    private int labr3MoisturePct = 0;
    private boolean labr3EmptySelfBg = false;
    private boolean sddPeltierOn = true;
    private boolean sddDriftRingsOk = true;
    private int visualProbeKind; // 0=none, 1=CZT, 2=LaBr3, 3=SDD

    public ModernSpectrometerBlockEntity(BlockPos pos, BlockState state) {
        super(MODERN_SPEC_ENTITY.get(), pos, state, MODERN_SPEC_MENU);
    }

    public int visualProbeKind() { return visualProbeKind; }

    public void configureCzt(boolean frisch, boolean annealed, int biasV) {
        cztFrischGrid = frisch;
        cztThmAnnealed = annealed;
        cztBiasV = Math.clamp(biasV, 100, 1200);
        setChanged();
    }

    public void configureLaBr3(boolean sealed, int moisturePct, boolean emptySelfBg) {
        labr3Sealed = sealed;
        labr3MoisturePct = Math.clamp(moisturePct, 0, 100);
        labr3EmptySelfBg = emptySelfBg;
        setChanged();
    }

    public void configureSdd(boolean peltierOn, boolean driftOk) {
        sddPeltierOn = peltierOn;
        sddDriftRingsOk = driftOk;
        setChanged();
    }

    public DetectorArchetype mountedArchetype() {
        var s = stack(0);
        if (s.is(CZT_DETECTOR_PROBE.get())) return DetectorArchetype.CZT_SEMICONDUCTOR;
        if (s.is(LABR3_DETECTOR_PROBE.get())) return DetectorArchetype.LABR3_CE;
        if (s.is(SDD_XRF_PROBE.get())) return DetectorArchetype.SDD_XRF;
        return null;
    }

    public static XrfTarget targetFromStack(ItemStack s, com.nucleolab.sample.NuclideSampleComponent samp) {
        if (samp != null && "fe55".equals(samp.primaryNuclideId())) return XrfTarget.FE55_MN;
        if (s.is(Items.IRON_INGOT)) return XrfTarget.IRON_FE;
        if (s.is(Items.COPPER_INGOT)) return XrfTarget.COPPER_CU;
        if (s.is(Items.GOLD_INGOT)) return XrfTarget.GOLD_AU;
        if (s.is(RadiationContent.LEAD.asItem())) return XrfTarget.LEAD_PB;
        return XrfTarget.NONE;
    }

    public CztResult evaluateCzt() {
        var samp = sample(1);
        return ModernSpectrometerSimulator.evaluateCzt(new CztInput(
                cztFrischGrid ? CztElectrode.FRISCH_GRID_PIXEL : CztElectrode.PLANAR,
                cztThmAnnealed, cztBiasV, samp != null ? samp.primaryNuclideId() : ""));
    }

    public LaBr3Result evaluateLaBr3() {
        var samp = sample(1);
        return ModernSpectrometerSimulator.evaluateLaBr3(new LaBr3Input(
                labr3Sealed, labr3MoisturePct / 100.0, labr3EmptySelfBg || samp == null,
                samp != null ? samp.primaryNuclideId() : ""));
    }

    public SddResult evaluateSdd() {
        return ModernSpectrometerSimulator.evaluateSdd(new SddInput(
                sddPeltierOn, sddDriftRingsOk, targetFromStack(stack(1), sample(1))));
    }

    public String acquireAndExport(ServerPlayer player) {
        var arch = mountedArchetype();
        if (arch == null) return "";
        String id;
        double metric;
        boolean pass;
        if (arch == DetectorArchetype.CZT_SEMICONDUCTOR) {
            var r = evaluateCzt();
            id = r.identifiedId();
            metric = r.fwhmPercent662();
            pass = r.spectroscopyPass();
        } else if (arch == DetectorArchetype.LABR3_CE) {
            var r = evaluateLaBr3();
            id = r.identifiedId();
            metric = r.fwhmPercent662();
            pass = !r.deliquescedRuined() && labr3Sealed && !id.isEmpty();
        } else {
            var r = evaluateSdd();
            id = r.identifiedElement();
            metric = r.fwhmEvAt59KeV();
            pass = r.resolvedCleanly();
        }
        if (pass && player != null) {
            GuideProgress.observeModernSpec(player, arch, true);
            if ("la138".equals(id)) {
                var laStack = com.nucleolab.sample.SampleContent.sample("la138");
                var laComp = laStack.get(com.nucleolab.sample.SampleContent.COMPONENT.get());
                if (laComp != null) GuideProgress.identified(player, laComp.identify());
            }
        }
        if (pass && stack(2).is(DetectorContent.SPECTRUM_DATA_CARD.get()) && stack(3).isEmpty()) {
            var rep = new SpectrumReportComponent(arch.id, "modern_spec", true, metric, id, metric, true);
            items.extractItem(2, 1, false);
            items.setStackInSlot(3, SpectrumDataCardItem.of(rep));
        }
        setChanged();
        return pass ? id : "";
    }

    @Override protected void slotChanged(int slot) {
        syncVisuals();
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        var arch = mountedArchetype();
        switch (button) {
            case 0 -> {
                if (arch == DetectorArchetype.CZT_SEMICONDUCTOR) cztFrischGrid = !cztFrischGrid;
                else if (arch == DetectorArchetype.LABR3_CE) labr3Sealed = !labr3Sealed;
                else sddPeltierOn = !sddPeltierOn;
            }
            case 1 -> {
                if (arch == DetectorArchetype.CZT_SEMICONDUCTOR) cztThmAnnealed = !cztThmAnnealed;
                else if (arch == DetectorArchetype.LABR3_CE) labr3EmptySelfBg = !labr3EmptySelfBg;
                else sddDriftRingsOk = !sddDriftRingsOk;
            }
            case 2 -> {
                if (arch == DetectorArchetype.CZT_SEMICONDUCTOR) cztBiasV = cztBiasV >= 1000 ? 200 : cztBiasV + 200;
                else if (arch == DetectorArchetype.LABR3_CE) labr3MoisturePct = labr3MoisturePct >= 60 ? 0 : 65;
            }
            case 3 -> acquireAndExport(player);
            default -> { return false; }
        }
        setChanged();
        return true;
    }

    @Override protected int reading(int index) {
        var arch = mountedArchetype();
        int kind = arch == DetectorArchetype.CZT_SEMICONDUCTOR ? 1
                : arch == DetectorArchetype.LABR3_CE ? 2
                : arch == DetectorArchetype.SDD_XRF ? 3 : 0;
        return switch (index) {
            case 0 -> kind;
            case 1 -> (cztFrischGrid ? 1 : 0) | (cztThmAnnealed ? 2 : 0)
                    | (labr3Sealed ? 4 : 0) | (labr3EmptySelfBg ? 8 : 0)
                    | (sddPeltierOn ? 16 : 0) | (sddDriftRingsOk ? 32 : 0);
            case 2 -> cztBiasV;
            case 3 -> labr3MoisturePct;
            case 4 -> targetFromStack(stack(1), sample(1)).ordinal();
            case 5 -> sample(1) != null ? 1 : 0;
            default -> 0;
        };
    }

    @Override public void onLoad() {
        super.onLoad();
        if(level instanceof ServerLevel)syncVisuals();
    }

    private void syncVisuals() {
        var arch = mountedArchetype();
        visualProbeKind = arch == DetectorArchetype.CZT_SEMICONDUCTOR ? 1
                : arch == DetectorArchetype.LABR3_CE ? 2
                : arch == DetectorArchetype.SDD_XRF ? 3 : 0;
        if (level instanceof ServerLevel server) {
            var key=com.nucleolab.machine.SpectrometerBench.HEAD;
            var state=getBlockState();
            if(state.hasProperty(key)&&state.getValue(key)!=visualProbeKind)
                server.setBlock(worldPosition,state.setValue(key,visualProbeKind),Block.UPDATE_CLIENTS);
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = super.getUpdateTag(registries);
        tag.putInt("vk", visualProbeKind);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("cf", cztFrischGrid);
        tag.putBoolean("ca", cztThmAnnealed);
        tag.putInt("cb", cztBiasV);
        tag.putBoolean("ls", labr3Sealed);
        tag.putInt("lm", labr3MoisturePct);
        tag.putBoolean("le", labr3EmptySelfBg);
        tag.putBoolean("sp", sddPeltierOn);
        tag.putBoolean("sd", sddDriftRingsOk);
        tag.putInt("vk", visualProbeKind);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        cztFrischGrid = !tag.contains("cf") || tag.getBoolean("cf");
        cztThmAnnealed = !tag.contains("ca") || tag.getBoolean("ca");
        if (tag.contains("cb")) cztBiasV = tag.getInt("cb");
        labr3Sealed = !tag.contains("ls") || tag.getBoolean("ls");
        labr3MoisturePct = tag.getInt("lm");
        labr3EmptySelfBg = tag.getBoolean("le");
        sddPeltierOn = !tag.contains("sp") || tag.getBoolean("sp");
        sddDriftRingsOk = !tag.contains("sd") || tag.getBoolean("sd");
        visualProbeKind = tag.getInt("vk");
    }
}
