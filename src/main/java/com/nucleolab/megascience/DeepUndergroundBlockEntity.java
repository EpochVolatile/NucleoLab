package com.nucleolab.megascience;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.megascience.DeepUndergroundSimulator;
import com.nucleolab.physics.megascience.DeepUndergroundSimulator.*;
import com.nucleolab.sample.SampleContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.megascience.MegascienceContent.*;

/**
 * Deep Underground Low-Background Physics Lab (CJPL / JUNO 20-kt Neutrino Sphere & PandaX Xe-136 Dark Matter TPC).
 * Automatically grants deeper rock overburden when built deep in Deepslate (y < 0) OR via simulated Jinping cavern depth!
 */
public final class DeepUndergroundBlockEntity extends HallConsole {
    private boolean pandaXMode = false;
    private int overburdenMeters = 2400; // Jinping 2400 m rock overburden vs surface 20 m!
    private int baselineKm = 53;
    private boolean dualFieldOn = true;
    private boolean wimpTestMode = true;


    DeepUndergroundBlockEntity(BlockPos pos, BlockState state) {
        super(DEEP_LAB_ENTITY.get(), pos, state, DEEP_LAB_MENU, MonumentalKind.JUNO_SPHERE_1TO1, 3);
    }

    public boolean pandaXMode() { return pandaXMode; }

    public void configureJuno(int rockM, int baseKm) {
        pandaXMode = false;
        overburdenMeters = Math.clamp(rockM, 0, 2600);
        baselineKm = Math.clamp(baseKm, 5, 120);
        syncVisuals();
        setChanged();
    }

    public void configurePandaX(int rockM, boolean fieldOn, boolean wimpNr) {
        pandaXMode = true;
        overburdenMeters = Math.clamp(rockM, 0, 2600);
        dualFieldOn = fieldOn;
        wimpTestMode = wimpNr;
        syncVisuals();
        setChanged();
    }

    public double effectiveRockOverburden() {
        if (overburdenMeters < 100) return overburdenMeters; // Explicit surface cosmic-muon comparison mode
        boolean rockRoof = level != null && !level.canSeeSky(worldPosition.above(3));
        double worldBonus = (rockRoof && worldPosition.getY() < 0) ? (-worldPosition.getY() * 40.0) : 0.0;
        return Math.max(overburdenMeters, worldBonus);
    }

    public JunoResult evaluateJuno() {
        var samp = sample(1);
        boolean hasGd = samp != null && "gd157".equals(samp.primaryNuclideId());
        return DeepUndergroundSimulator.evaluateJuno(new JunoInput(
                effectiveRockOverburden(), baselineKm, 3.5, hasGd, stack(0).is(DetectorContent.LSC_VIAL.get())));
    }

    public PandaXResult evaluatePandaX() {
        return DeepUndergroundSimulator.evaluatePandaX(new PandaXInput(
                effectiveRockOverburden(), stack(0).is(LIQUID_XENON_BOTTLE.get()), dualFieldOn, wimpTestMode));
    }

    public boolean acquireDeepData(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        if (!pandaXMode) {
            var r = evaluateJuno();
            if (!r.oscillationMeasured()) return false;
            if (player != null) {
                var gd = SampleContent.sample("gd157").get(SampleContent.COMPONENT.get());
                if (gd != null) GuideProgress.identified(player, gd.identify());
                GuideProgress.observeMegascience(player, 3);
                if (monumentalScale) GuideProgress.observeMonumental1to1(player);
            }
            syncVisuals();
            return true;
        } else {
            var r = evaluatePandaX();
            if (!r.nuclearRecoilSeparated()) return false;
            if (player != null) {
                var xe = SampleContent.sample("xe136").get(SampleContent.COMPONENT.get());
                if (xe != null) GuideProgress.identified(player, xe.identify());
                GuideProgress.observeMegascience(player, 4);
                if (monumentalScale) GuideProgress.observeMonumental1to1(player);
            }
            syncVisuals();
            return true;
        }
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> pandaXMode = !pandaXMode;
            case 1 -> overburdenMeters = overburdenMeters >= 1500 ? 20 : 2400; // Contrast Surface (20 m) vs Jinping (2400 m)!
            case 2 -> {
                if (!pandaXMode) baselineKm = baselineKm == 53 ? 10 : 53;
                else wimpTestMode = !wimpTestMode;
            }
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        var samp = sample(1);
        boolean hasGd = samp != null && "gd157".equals(samp.primaryNuclideId());
        return switch (i) {
            case 0 -> (pandaXMode ? 1 : 0) | (dualFieldOn ? 2 : 0) | (wimpTestMode ? 4 : 0)
                    | (stack(0).is(DetectorContent.LSC_VIAL.get()) ? 8 : 0)
                    | (stack(0).is(LIQUID_XENON_BOTTLE.get()) ? 16 : 0) | (hasGd ? 32 : 0);
            case 1 -> (int) Math.round(effectiveRockOverburden());
            case 2 -> baselineKm;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putBoolean("Px", pandaXMode);
        tag.putInt("Rock", overburdenMeters);
        tag.putInt("Base", baselineKm);
        tag.putBoolean("Fld", dualFieldOn);
        tag.putBoolean("Wimp", wimpTestMode);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        pandaXMode = tag.getBoolean("Px");
        overburdenMeters = tag.contains("Rock") ? tag.getInt("Rock") : 2400;
        baselineKm = tag.contains("Base") ? tag.getInt("Base") : 53;
        dualFieldOn = !tag.contains("Fld") || tag.getBoolean("Fld");
        wimpTestMode = !tag.contains("Wimp") || tag.getBoolean("Wimp");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Px", pandaXMode);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
