package com.nucleolab.megascience;

import com.nucleolab.frontier.HallConsole;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.megascience.OnionColliderSimulator;
import com.nucleolab.physics.megascience.OnionColliderSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.megascience.MegascienceContent.*;

/** 1:1 Modular 6-Layer Onion Collider Hall (BEPC-II / LHC / CEPC) using players' REAL detector modules! */
public final class OnionColliderBlockEntity extends HallConsole {
    private int channelOrdinal = 0; // 0=H->gg, 1=Z->mumu, 2=ttbar
    private boolean hcalMounted = true;
    private boolean muonChambersMounted = true;
    private int visualLayers;
    private long eventEnd;
    private net.minecraft.core.Direction barrel;
    public long eventEnd(){return eventEnd;}
    public net.minecraft.core.Direction barrel(){return barrel;}
    public PhysicsChannel channel(){return PhysicsChannel.values()[channelOrdinal];}
    @Override protected void clearOperation(){eventEnd=0;}


    OnionColliderBlockEntity(BlockPos pos, BlockState state) {
        super(ONION_COLLIDER_ENTITY.get(), pos, state, ONION_COLLIDER_MENU, MonumentalKind.ONION_COLLIDER_1TO1, 3);
    }

    public int visualLayers() { return visualLayers; }

    public void configure(PhysicsChannel ch, boolean hcal, boolean muon) {
        eventEnd=0;
        channelOrdinal = ch.ordinal();
        hcalMounted = hcal;
        muonChambersMounted = muon;
        syncVisuals();
        setChanged();
    }

    public OnionResult evaluate() {
        var chs = PhysicsChannel.values();
        return OnionColliderSimulator.evaluate(new OnionConfig(
                !stack(0).isEmpty(), !stack(1).isEmpty(), !stack(2).isEmpty(),
                hcalMounted, stack(3).is(ONION_SOLENOID_COIL.get()), muonChambersMounted,
                chs[Math.floorMod(channelOrdinal, chs.length)]));
    }

    public boolean collideAndReconstruct(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var r = evaluate();
        eventEnd = r.eventReconstructed()?level.getGameTime()+(com.nucleolab.team.Collective.benefit(player,1)?200:100):0;
        syncVisuals();
        if (r.eventReconstructed() && r.installedLayers() == 6 && player != null) {
            GuideProgress.observeMegascience(player, 2);
            if (monumentalScale) GuideProgress.observeMonumental1to1(player);
        }
        setChanged();
        return r.eventReconstructed();
    }

    @Override protected void slotChanged(int slot) { super.slotChanged(slot); eventEnd=0; syncVisuals(); }

    private void syncVisuals() {
        visualLayers = evaluate().installedLayers();
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        eventEnd=0;
        switch (button) {
            case 0 -> channelOrdinal = (channelOrdinal + 1) % 3;
            case 1 -> hcalMounted = !hcalMounted;
            case 2 -> muonChambersMounted = !muonChambersMounted;
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> channelOrdinal;
            case 1 -> (!stack(0).isEmpty() ? 1 : 0) | (!stack(1).isEmpty() ? 2 : 0)
                    | (!stack(2).isEmpty() ? 4 : 0) | (hcalMounted ? 8 : 0)
                    | (stack(3).is(ONION_SOLENOID_COIL.get()) ? 16 : 0) | (muonChambersMounted ? 32 : 0);
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Ch", channelOrdinal);
        tag.putBoolean("Hcal", hcalMounted);
        tag.putBoolean("Mu", muonChambersMounted);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        eventEnd=tag.getLong("EventEnd");
        barrel=net.minecraft.core.Direction.byName(tag.getString("Barrel"));
        channelOrdinal = Math.floorMod(tag.getInt("Ch"), PhysicsChannel.values().length);
        hcalMounted = !tag.contains("Hcal") || tag.getBoolean("Hcal");
        muonChambersMounted = !tag.contains("Mu") || tag.getBoolean("Mu");
        monumentalScale = tag.getBoolean("Mon");
        visualLayers = tag.contains("L") ? tag.getInt("L") : evaluate().installedLayers();
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putInt("L", visualLayers);
        tag.putInt("Ch",channelOrdinal);
        tag.putLong("EventEnd",eventEnd);
        if(physicalAxis()!=null)tag.putString("Barrel",physicalAxis().getName());
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
