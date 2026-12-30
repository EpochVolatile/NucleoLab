package com.nucleolab.nobel;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.nobel.SolarNeutrinoSimulator;
import com.nucleolab.physics.nobel.SolarNeutrinoSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.nobel.NobelContent.*;

/** Super-Kamiokande (50-kt H2O) & SNO (1-kt D2O) Cherenkov Neutrino Observatory Console (scales to 1:1 15x15x15 Vault!). */
public final class SolarNeutrinoBlockEntity extends HallConsole {
    private ObservatoryMode mode = ObservatoryMode.SUPER_KAMIOKANDE_H2O;
    private RingChannel channel = RingChannel.MUON_SHARP_RING;
    private boolean deepShielded = true;
    private int zenithDeg = 180; // 180 deg upward through Earth's 12,742 km diameter!
    private boolean visualRing;

    SolarNeutrinoBlockEntity(BlockPos pos, BlockState state) {
        super(SOLAR_NEUTRINO_ENTITY.get(), pos, state, SOLAR_NEUTRINO_MENU,
                MonumentalKind.SUPER_K_TANK_1TO1, 4);
    }

    public boolean visualRing() { return visualRing; }
    public ObservatoryMode mode() { return mode; }

    public void configure(ObservatoryMode m, RingChannel ch, boolean deep, int zenith) {
        mode = m;
        channel = ch;
        deepShielded = deep;
        zenithDeg = Math.clamp(zenith, 0, 180);
        syncVisuals();
        setChanged();
    }

    public NeutrinoObsResult evaluate() {
        boolean water = stack(0).is(Items.WATER_BUCKET) || stack(0).is(HEAVY_WATER_D2O_DRUM.get());
        boolean d2o = stack(0).is(HEAVY_WATER_D2O_DRUM.get()) || stack(1).is(HEAVY_WATER_D2O_DRUM.get());
        return SolarNeutrinoSimulator.evaluate(new NeutrinoObsInput(
                mode, channel, water, d2o, deepShielded, zenithDeg, monumentalScale));
    }

    public boolean observeCherenkov(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { visualRing = false; }

    @Override protected boolean experiment(ServerPlayer player) {
        var r = evaluate();
        visualRing = r.nobelDiscoveryLocked();
        if (r.nobelDiscoveryLocked() && player != null) {
            if (mode == ObservatoryMode.SUPER_KAMIOKANDE_H2O) {
                GuideProgress.observeNobelHall(player, 2);
                com.nucleolab.museum.Archive.particle(player,channel==RingChannel.MUON_SHARP_RING?
                        com.nucleolab.physics.collider.StandardModelParticle.MUON_NEUTRINO:com.nucleolab.physics.collider.StandardModelParticle.ELECTRON_NEUTRINO,
                        "water",r.cherenkovAngleDeg(),r.survivalProbability());
            } else if (channel == RingChannel.SNO_NC_ALL_FLAVORS) {
                GuideProgress.observeNobelHall(player, 3);
                GuideProgress.discoverNuclide(player, "ar39");
            } else if(channel==RingChannel.SNO_CC_VE_ONLY){
                com.nucleolab.museum.Archive.particle(player,com.nucleolab.physics.collider.StandardModelParticle.ELECTRON_NEUTRINO,
                        "sno",r.cherenkovAngleDeg(),r.measuredSolarFluxFraction());
            }
            if (monumentalScale) GuideProgress.observeMonumental1to1(player);
        }
        syncVisuals();
        setChanged();
        return r.nobelDiscoveryLocked();
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> {
                mode = mode == ObservatoryMode.SUPER_KAMIOKANDE_H2O
                        ? ObservatoryMode.SNO_HEAVY_WATER_D2O : ObservatoryMode.SUPER_KAMIOKANDE_H2O;
                channel = mode == ObservatoryMode.SUPER_KAMIOKANDE_H2O
                        ? RingChannel.MUON_SHARP_RING : RingChannel.SNO_NC_ALL_FLAVORS;
            }
            case 1 -> {
                if (mode == ObservatoryMode.SUPER_KAMIOKANDE_H2O) {
                    channel = channel == RingChannel.MUON_SHARP_RING
                            ? RingChannel.ELECTRON_FUZZY_RING : RingChannel.MUON_SHARP_RING;
                } else {
                    channel = channel == RingChannel.SNO_NC_ALL_FLAVORS
                            ? RingChannel.SNO_CC_VE_ONLY : RingChannel.SNO_NC_ALL_FLAVORS;
                }
            }
            case 2 -> zenithDeg = zenithDeg >= 180 ? 15 : 180;
            case 3 -> deepShielded = !deepShielded;
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        boolean water = stack(0).is(Items.WATER_BUCKET) || stack(0).is(HEAVY_WATER_D2O_DRUM.get());
        boolean d2o = stack(0).is(HEAVY_WATER_D2O_DRUM.get()) || stack(1).is(HEAVY_WATER_D2O_DRUM.get());
        return switch (i) {
            case 0 -> mode.ordinal();
            case 1 -> channel.ordinal();
            case 2 -> zenithDeg;
            case 3 -> (deepShielded ? 1 : 0) | (water ? 2 : 0) | (d2o ? 4 : 0) | (monumentalScale ? 8 : 0);
            case 4 -> visualRing ? 1 : 0;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Mod", mode.ordinal());
        tag.putInt("Ch", channel.ordinal());
        tag.putBoolean("Deep", deepShielded);
        tag.putInt("Zen", zenithDeg);
        tag.putBoolean("Vis", visualRing);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        mode = ObservatoryMode.values()[Math.floorMod(tag.getInt("Mod"), 2)];
        channel = RingChannel.values()[Math.floorMod(tag.getInt("Ch"), 4)];
        deepShielded = !tag.contains("Deep") || tag.getBoolean("Deep");
        zenithDeg = tag.contains("Zen") ? tag.getInt("Zen") : 180;
        visualRing = tag.getBoolean("Vis");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putInt("Mod", mode.ordinal());
        tag.putBoolean("Vis", visualRing);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
