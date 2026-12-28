package com.nucleolab.cosmos;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.cosmos.KilonovaMultimessengerSimulator;
import com.nucleolab.physics.cosmos.KilonovaMultimessengerSimulator.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.cosmos.CosmosContent.*;

/** 1:1 13x7x13 LIGO Laser Interferometer & GW170817 Kilonova r-Process Observatory Console. */
public final class GwKilonovaBlockEntity extends HallConsole {
    private boolean sn1987aMode = false;
    private boolean seismicIsoOn = true;
    private boolean squeezedLightOn = true;
    private boolean irCamOn = true;

    public GwKilonovaBlockEntity(BlockPos pos, BlockState state) {
        super(GW_KILONOVA_ENTITY.get(), pos, state, GW_KILONOVA_MENU,
                MonumentalKind.LIGO_KILONOVA_1TO1, 4);
    }

    public void configure(CosmicEvent evt, boolean seismic, boolean squeezed, boolean irCam) {
        sn1987aMode = evt == CosmicEvent.SN1987A_CORE_COLLAPSE;
        seismicIsoOn = seismic;
        squeezedLightOn = squeezed;
        irCamOn = irCam;
        sync();
        setChanged();
    }

    public KilonovaResult evaluate() {
        return KilonovaMultimessengerSimulator.evaluate(new KilonovaInput(
                sn1987aMode ? CosmicEvent.SN1987A_CORE_COLLAPSE : CosmicEvent.GW170817_KILONOVA,
                seismicIsoOn, squeezedLightOn, irCamOn, monumentalScale));
    }

    public boolean lockMultimessenger(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.multimessengerLocked()) return false;
        if (player != null) {
            if (sn1987aMode) {
                GuideProgress.discoverNuclide(player, "co56");
                GuideProgress.observeCosmosDome(player, 3);
            } else {
                GuideProgress.observeCosmosDome(player, 2);
            }
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> sn1987aMode = !sn1987aMode;
            case 1 -> seismicIsoOn = !seismicIsoOn;
            case 2 -> squeezedLightOn = !squeezedLightOn;
            case 3 -> irCamOn = !irCamOn;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return i == 0 ? ((sn1987aMode ? 1 : 0) | (seismicIsoOn ? 2 : 0) | (squeezedLightOn ? 4 : 0)
                | (irCamOn ? 8 : 0) | (monumentalScale ? 16 : 0)) : 0;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putBoolean("Sn", sn1987aMode);
        tag.putBoolean("Sei", seismicIsoOn);
        tag.putBoolean("Sqz", squeezedLightOn);
        tag.putBoolean("Ir", irCamOn);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        sn1987aMode = tag.getBoolean("Sn");
        if (tag.contains("Sei")) seismicIsoOn = tag.getBoolean("Sei");
        if (tag.contains("Sqz")) squeezedLightOn = tag.getBoolean("Sqz");
        if (tag.contains("Ir")) irCamOn = tag.getBoolean("Ir");
        monumentalScale = tag.getBoolean("Mono");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        saveAdditional(tag, r);
        saveHallState(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
