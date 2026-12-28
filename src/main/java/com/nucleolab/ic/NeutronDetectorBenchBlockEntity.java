package com.nucleolab.ic;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.detector.SpectrumDataCardItem;
import com.nucleolab.detector.SpectrumReportComponent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.ic.NeutronDetectorSimulator;
import com.nucleolab.physics.ic.NeutronDetectorSimulator.BonnerSphereSize;
import com.nucleolab.physics.ic.NeutronDetectorSimulator.NeutronInput;
import com.nucleolab.physics.ic.NeutronDetectorSimulator.NeutronMeasurement;
import com.nucleolab.physics.ic.NeutronDetectorSimulator.NeutronSpectrumType;
import com.nucleolab.radiation.RadiationField;
import com.nucleolab.sample.SampleContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.ic.IcContent.*;

/**
 * Live Neutron Spectroscopy, Bonner Sphere Moderation, CLYC PSD & Gold-197 Activation Bench.
 *  - Slot 0: Neutron Detector (he3_neutron_tube, bf3_neutron_tube, fission_chamber_probe, clyc_psd_probe, gold_activation_foil)
 *  - Slot 1: Optional Bonner Polyethylene Sphere Kit (bonner_sphere_pe -> unlocks 2"/5"/10"/12" moderation!)
 *  - Slot 2: Optional Blank SpectrumDataCardItem (for logging)
 *  - Slot 3: Output (activated au198 NuclideSampleItem for 77 K HPGe counting, OR exported SpectrumDataCard)
 *
 * Automatically measures LIVE world neutron & gamma fields from nearby running Fission Reactors,
 * Fusion Facilities (Tokamaks/ICF/Z-Pinch), and Sources via RadiationField.at(...), plus offers
 * calibrated reference field modes (Thermal, 2 MeV Fission, 14.1 MeV D-T Fusion, 25k uSv/h Core Stress)!
 */
public final class NeutronDetectorBenchBlockEntity extends LabMachine implements IcSignalCableItem.IcLinkTarget {
    // Field mode: 0=Live World Field, 1=Thermal 0.025eV, 2=Fission 2MeV, 3=Fusion D-T 14.1MeV, 4=Core 25k uSv/h Gamma Stress
    private BlockPos hall;
    public BlockPos linkedHall() {return hall;}
    @Override public boolean bindIcSource(BlockPos pos,String kind) {
        if(!"neutron_hall".equals(kind) || pos.distSqr(worldPosition)>48*48
                || !(level instanceof ServerLevel server) || !server.isLoaded(pos)
                || !(server.getBlockEntity(pos) instanceof com.nucleolab.metrology.NeutronCalibrationBlockEntity source)
                || source.hallReading(0)==com.nucleolab.frontier.HallConsole.DESK)return false;
        bindHall(pos);
        return true;
    }

    public void bindHall(BlockPos p) {
        hall=p.immutable();
        foilIrradiationSec=0;
        setChanged();
    }

    private com.nucleolab.metrology.NeutronCalibrationBlockEntity.ReferenceField field(boolean verify) {
        if(hall!=null && level instanceof ServerLevel server && server.isLoaded(hall)
                && server.getBlockEntity(hall) instanceof com.nucleolab.metrology.NeutronCalibrationBlockEntity source)
            return source.referenceField(verify);
        return null;
    }

    private int fieldMode = 0;
    private int bonnerIndex = 0; // 0=Bare, 1=2", 2=5", 3=10", 4=12"
    private int fillPressureAtm = 6;
    private double liveWorldNeutronFlux;
    private double liveWorldGammaMicroSvH;
    private int foilIrradiationSec;

    private boolean visualHasDetector;
    private int visualBonnerInches;
    private int visualColorRgb = DetectorArchetype.HE3_PROPORTIONAL.emissionRgb;

    NeutronDetectorBenchBlockEntity(BlockPos pos, BlockState state) {
        super(NEUTRON_BENCH_ENTITY.get(), pos, state, NEUTRON_BENCH_MENU);
    }

    public boolean visualHasDetector() { return visualHasDetector; }
    public int visualBonnerInches() { return visualBonnerInches; }
    public int visualColorRgb() { return visualColorRgb; }
    public double liveWorldNeutronFlux() { return liveWorldNeutronFlux; }
    public double liveWorldGammaMicroSvH() { return liveWorldGammaMicroSvH; }

    public void configure(int mode, BonnerSphereSize sphere, int pressureAtm) {
        fieldMode = Math.floorMod(mode, 5);
        bonnerIndex = sphere.ordinal();
        fillPressureAtm = Math.max(1, Math.min(10, pressureAtm));
        syncVisuals();
        setChanged();
    }

    public BonnerSphereSize effectiveBonner() {
        if (!stack(1).is(BONNER_SPHERE_PE.get())) return BonnerSphereSize.BARE_0IN;
        var vals = BonnerSphereSize.values();
        return vals[Math.floorMod(bonnerIndex, vals.length)];
    }

    public DetectorArchetype installedDetector() {
        var s = stack(0);
        if (s.is(HE3_NEUTRON_TUBE.get()) || s.is(BF3_NEUTRON_TUBE.get())) return DetectorArchetype.HE3_PROPORTIONAL;
        if (s.is(FISSION_CHAMBER_PROBE.get())) return DetectorArchetype.FISSION_CHAMBER;
        if (s.is(CLYC_PSD_PROBE.get())) return DetectorArchetype.CLYC_PSD;
        if (s.is(GOLD_ACTIVATION_FOIL.get())) return DetectorArchetype.ACTIVATION_FOIL;
        return null;
    }

    public NeutronInput currentInput() {
        var det = installedDetector();
        if (det == null) return null;
        boolean bf3 = stack(0).is(BF3_NEUTRON_TUBE.get());
        if(hall!=null) {
            var ref=field(true);
            if(ref==null)return null;
            return new NeutronInput(det,bf3,fillPressureAtm,effectiveBonner(),
                    ref.thermal()?NeutronSpectrumType.THERMAL_0025EV:NeutronSpectrumType.FISSION_2MEV,
                    ref.fluenceRate(),0,foilIrradiationSec);
        }
        var spec = switch (fieldMode) {
            case 1 -> NeutronSpectrumType.THERMAL_0025EV;
            case 2, 4 -> NeutronSpectrumType.FISSION_2MEV;
            case 3 -> NeutronSpectrumType.FUSION_DT_14MEV;
            default -> liveWorldNeutronFlux > 400.0 ? NeutronSpectrumType.FUSION_DT_14MEV : NeutronSpectrumType.FISSION_2MEV;
        };
        double flux = switch (fieldMode) {
            case 0 -> liveWorldNeutronFlux;
            case 1 -> 2_000.0;
            case 2 -> 4_500.0;
            case 3 -> 8_000.0;
            default -> 5_000.0;
        };
        double gamma = switch (fieldMode) {
            case 0 -> liveWorldGammaMicroSvH;
            case 1 -> 15.0;
            case 2 -> 180.0;
            case 3 -> 350.0;
            default -> 25_000.0; // Extreme reactor-core gamma field -> saturates He-3, passes Fission Chamber!
        };
        int irr = det == DetectorArchetype.ACTIVATION_FOIL ? Math.max(70, foilIrradiationSec) : 0;
        return new NeutronInput(det, bf3, fillPressureAtm, effectiveBonner(), spec, flux, gamma, irr);
    }

    public NeutronMeasurement measureNow() {
        var in = currentInput();
        return in == null ? null : NeutronDetectorSimulator.evaluate(in);
    }

    public boolean recordOrExtractAu198(ServerPlayer player) {
        var in = currentInput();
        if (in == null) return false;
        var m = NeutronDetectorSimulator.evaluate(in);
        if (!m.measurementValid()) return false;

        if (player != null) {
            GuideProgress.observeNeutronMeasurement(player, m.detector(), true);
        }

        // Gold-197 Foil irradiated in neutron flux converts into a REAL au198 NuclideSampleItem for 77 K HPGe counting!
        if (m.detector() == DetectorArchetype.ACTIVATION_FOIL && stack(3).isEmpty()) {
            items.extractItem(0, 1, false);
            items.setStackInSlot(3, SampleContent.sample("au198"));
            foilIrradiationSec = 0;
            syncVisuals();
            setChanged();
            return true;
        }

        if (stack(2).is(DetectorContent.SPECTRUM_DATA_CARD.get()) && stack(3).isEmpty()) {
            var card = new SpectrumReportComponent(
                    m.detector().id,
                    "bonner_" + effectiveBonner().inches + "in",
                    true,
                    m.psdFigureOfMerit() > 0 ? m.psdFigureOfMerit() : m.thermalModerationEfficiency() * 100.0,
                    "neutron_flux",
                    m.reconstructedFluxNcm2s(),
                    true
            );
            items.extractItem(2, 1, false);
            items.setStackInSlot(3, SpectrumDataCardItem.of(card));
        }
        setChanged();
        return true;
    }

    @Override protected void tick(ServerLevel level) {
        if (level.getGameTime() % 20 == 0) {
            if(hall!=null) {
                if(stack(0).is(GOLD_ACTIVATION_FOIL.get()) && field(true)!=null && foilIrradiationSec<300) {
                    foilIrradiationSec++;
                    setChanged();
                }
                return;
            }
            var dose = RadiationField.at(level, RadiationField.center(worldPosition));
            // Scale live world neutron uSv/h cleanly into diagnostic neutron flux n/cm^2/s
            liveWorldNeutronFlux = dose.neutron() * 120.0;
            liveWorldGammaMicroSvH = dose.gamma();
            if (stack(0).is(GOLD_ACTIVATION_FOIL.get()) && (liveWorldNeutronFlux > 1.0 || fieldMode != 0)) {
                foilIrradiationSec = Math.min(300, foilIrradiationSec + 1);
            }
        }
    }

    @Override protected void slotChanged(int slot) {
        if(slot==0 && hall!=null)foilIrradiationSec=0;
        if (slot == 0 || slot == 1) syncVisuals();
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        if(hall!=null && button==1)return false;
        switch (button) {
            case 0 -> { return recordOrExtractAu198(player); }
            case 1 -> fieldMode = Math.floorMod(fieldMode + 1, 5);
            case 2 -> bonnerIndex = Math.floorMod(bonnerIndex + 1, BonnerSphereSize.values().length);
            case 3 -> fillPressureAtm = fillPressureAtm >= 10 ? 2 : fillPressureAtm + 2;
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int index) {
        if(hall!=null) {
            var ref=field(false);
            int rate=ref==null?0:(int)Math.round(ref.fluenceRate());
            switch(index) {
                case 0: return ref!=null && ref.thermal()?1:2;
                case 3: return rate & 65535;
                case 4: return 0;
                case 6: return ref==null?-1:1;
                case 7: return rate>>>16;
                default: break;
            }
        }
        return switch (index) {
            case 0 -> fieldMode;
            case 1 -> effectiveBonner().ordinal();
            case 2 -> fillPressureAtm;
            case 3 -> (int) Math.min(30_000, Math.round(liveWorldNeutronFlux));
            case 4 -> (int) Math.min(30_000, Math.round(liveWorldGammaMicroSvH));
            case 5 -> foilIrradiationSec;
            default -> 0;
        };
    }

    private void syncVisuals() {
        var det = installedDetector();
        visualHasDetector = det != null;
        visualBonnerInches = effectiveBonner().inches;
        if (det != null) visualColorRgb = det.emissionRgb;
        if (level instanceof ServerLevel server) {
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = super.getUpdateTag(registries);
        tag.putBoolean("vh", visualHasDetector);
        tag.putInt("vb", visualBonnerInches);
        tag.putInt("vc", visualColorRgb);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        hall=tag.contains("hallRef")?BlockPos.of(tag.getLong("hallRef")):null;
        fieldMode = Math.floorMod(tag.getInt("fm"), 5);
        bonnerIndex = Math.floorMod(tag.getInt("bi"), BonnerSphereSize.values().length);
        if (tag.contains("atm")) fillPressureAtm = tag.getInt("atm");
        foilIrradiationSec = tag.getInt("irr");
        visualHasDetector = tag.getBoolean("vh");
        visualBonnerInches = tag.getInt("vb");
        if (tag.contains("vc")) visualColorRgb = tag.getInt("vc");
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if(hall!=null)tag.putLong("hallRef",hall.asLong());
        tag.putInt("fm", fieldMode);
        tag.putInt("bi", bonnerIndex);
        tag.putInt("atm", fillPressureAtm);
        tag.putInt("irr", foilIrradiationSec);
        tag.putBoolean("vh", visualHasDetector);
        tag.putInt("vb", visualBonnerInches);
        tag.putInt("vc", visualColorRgb);
    }
}
