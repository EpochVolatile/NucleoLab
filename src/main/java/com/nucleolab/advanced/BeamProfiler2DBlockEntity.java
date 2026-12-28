package com.nucleolab.advanced;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.detector.SpectrumDataCardItem;
import com.nucleolab.detector.SpectrumReportComponent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.ic.IcSignalCableItem;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.advanced.BeamTracker2DSimulator;
import com.nucleolab.physics.advanced.BeamTracker2DSimulator.TrackerInput;
import com.nucleolab.physics.advanced.BeamTracker2DSimulator.TrackerKind;
import com.nucleolab.physics.advanced.BeamTracker2DSimulator.TrackerResult;
import com.nucleolab.physics.detector.DetectorArchetype;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.advanced.AdvancedContent.*;

/**
 * 2D Accelerator Beam Profiler & Micro-Pattern Gas Tracker Station (MWPC & Triple-GEM):
 *  - Accepts MWPC wire planes (uneven wire tension short; space-charge saturation >350 kHz)
 *    or Triple-GEM 70 um Kapton-Cu foil stacks (MHz rate capability; micro-hole spark >450 V/foil).
 *  - Bindable to a Cyclotron via Shielded I&C Signal Cable to monitor live 2D beam alignment!
 */
public final class BeamProfiler2DBlockEntity extends LabMachine implements IcSignalCableItem.IcLinkTarget {
    private BlockPos linkedCyclotron;
    private int mwpcHvV = 2100;
    private int gemStageV = 390;
    private boolean wireTensionUniform = true;
    private int offsetXTenth = 0; // -8 .. +8 -> -0.8 .. +0.8
    private int offsetYTenth = 0;
    private boolean mhzHighRate = false; // 50 kHz vs 1,200 kHz
    private boolean visualLocked;
    private boolean visualFault;

    BeamProfiler2DBlockEntity(BlockPos pos, BlockState state) {
        super(BEAM_PROFILER_ENTITY.get(), pos, state, BEAM_PROFILER_MENU);
    }

    public BlockPos linkedCyclotron() { return linkedCyclotron; }
    public boolean visualLocked() { return visualLocked; }
    public boolean visualFault() { return visualFault; }

    @Override public boolean bindIcSource(BlockPos sourcePos, String kind) {
        if (!"cyclotron".equals(kind)) return false;
        if (sourcePos.distSqr(worldPosition) > 48 * 48) return false;
        linkedCyclotron = sourcePos.immutable();
        setChanged();
        return true;
    }

    public TrackerKind installedKind() {
        var s = stack(0);
        if (s.is(GEM_TRIPLE_FOIL.get())) return TrackerKind.TRIPLE_GEM;
        if (s.is(MWPC_WIRE_PLANE.get())) return TrackerKind.MWPC_MULTIWIRE;
        return null;
    }

    public void configure(int hvV, boolean tensionUniform, double offX, double offY, boolean highRateMhz) {
        var k = installedKind();
        if (k == TrackerKind.TRIPLE_GEM) gemStageV = Math.clamp(hvV, 250, 520);
        else mwpcHvV = Math.clamp(hvV, 1400, 3000);
        wireTensionUniform = tensionUniform;
        offsetXTenth = Math.clamp((int) Math.round(offX * 10.0), -8, 8);
        offsetYTenth = Math.clamp((int) Math.round(offY * 10.0), -8, 8);
        mhzHighRate = highRateMhz;
        syncVisuals();
        setChanged();
    }

    public TrackerResult evaluateNow() {
        var k = installedKind();
        if (k == null) return null;
        return BeamTracker2DSimulator.evaluate(new TrackerInput(
                k, k == TrackerKind.TRIPLE_GEM ? gemStageV : mwpcHvV,
                wireTensionUniform, offsetXTenth / 10.0, offsetYTenth / 10.0,
                mhzHighRate ? 1200.0 : 50.0));
    }

    public boolean acquireProfile(ServerPlayer player) {
        var r = evaluateNow();
        if (r == null || r.sparkOrShortFault() || !r.beamCentered() || r.highRateSaturated()) return false;
        if (player != null) {
            GuideProgress.observeBeamProfiler(player, true);
        }
        if (stack(1).is(DetectorContent.SPECTRUM_DATA_CARD.get()) && stack(2).isEmpty()) {
            var rep = new SpectrumReportComponent(DetectorArchetype.MWPC_GEM_TRACKER.id,
                    installedKind().id, true, r.spatialResolutionMm(), "2d_beam_centered", r.spatialResolutionMm(), true);
            items.extractItem(1, 1, false);
            items.setStackInSlot(2, SpectrumDataCardItem.of(rep));
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected void slotChanged(int slot) {
        syncVisuals();
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        var k = installedKind();
        switch (button) {
            case 0 -> {
                if (k == TrackerKind.TRIPLE_GEM) gemStageV = Math.max(250, gemStageV - 30);
                else mwpcHvV = Math.max(1400, mwpcHvV - 200);
            }
            case 1 -> {
                if (k == TrackerKind.TRIPLE_GEM) gemStageV = Math.min(520, gemStageV + 30);
                else mwpcHvV = Math.min(3000, mwpcHvV + 200);
            }
            case 2 -> wireTensionUniform = !wireTensionUniform;
            case 3 -> offsetXTenth = offsetXTenth == 0 ? 6 : 0;
            case 4 -> mhzHighRate = !mhzHighRate;
            case 5 -> { return acquireProfile(player); }
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int index) {
        var k = installedKind();
        return switch (index) {
            case 0 -> k == null ? 0 : k == TrackerKind.MWPC_MULTIWIRE ? 1 : 2;
            case 1 -> k == TrackerKind.TRIPLE_GEM ? gemStageV : mwpcHvV;
            case 2 -> offsetXTenth + 10;
            case 3 -> offsetYTenth + 10;
            case 4 -> (wireTensionUniform ? 1 : 0) | (mhzHighRate ? 2 : 0) | (linkedCyclotron != null ? 4 : 0);
            default -> 0;
        };
    }

    private void syncVisuals() {
        var r = evaluateNow();
        visualFault = r != null && (r.sparkOrShortFault() || r.highRateSaturated());
        visualLocked = r != null && r.beamCentered() && !visualFault;
        if (level instanceof ServerLevel server) {
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = super.getUpdateTag(registries);
        tag.putBoolean("vl", visualLocked);
        tag.putBoolean("vf", visualFault);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (linkedCyclotron != null) {
            tag.putInt("cx", linkedCyclotron.getX());
            tag.putInt("cy", linkedCyclotron.getY());
            tag.putInt("cz", linkedCyclotron.getZ());
        }
        tag.putInt("mh", mwpcHvV);
        tag.putInt("gh", gemStageV);
        tag.putBoolean("wt", wireTensionUniform);
        tag.putInt("ox", offsetXTenth);
        tag.putInt("oy", offsetYTenth);
        tag.putBoolean("hr", mhzHighRate);
        tag.putBoolean("vl", visualLocked);
        tag.putBoolean("vf", visualFault);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        linkedCyclotron = tag.contains("cx")
                ? new BlockPos(tag.getInt("cx"), tag.getInt("cy"), tag.getInt("cz")) : null;
        if (tag.contains("mh")) mwpcHvV = tag.getInt("mh");
        if (tag.contains("gh")) gemStageV = tag.getInt("gh");
        wireTensionUniform = !tag.contains("wt") || tag.getBoolean("wt");
        offsetXTenth = tag.getInt("ox");
        offsetYTenth = tag.getInt("oy");
        mhzHighRate = tag.getBoolean("hr");
        visualLocked = tag.getBoolean("vl");
        visualFault = tag.getBoolean("vf");
    }
}
