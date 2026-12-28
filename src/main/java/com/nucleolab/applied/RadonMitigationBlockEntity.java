package com.nucleolab.applied;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.applied.RadonSafetySimulator;
import com.nucleolab.physics.applied.RadonSafetySimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.applied.AppliedContent.*;

/** Indoor Radon-222 Mitigation & Lung-Dose ALARA Lab Bench (14.0.0 — Sub-Slab Depressurization vs Granite Soil!). */
public final class RadonMitigationBlockEntity extends LabMachine {
    private BedrockType bedrock = BedrockType.URANIFEROUS_GRANITE;
    private boolean slabSealed;
    private boolean subSlabFan;
    private boolean hrvVent;
    private boolean safeLocked;

    RadonMitigationBlockEntity(BlockPos pos, BlockState state) {
        super(RADON_ENTITY.get(), pos, state, RADON_MENU);
    }

    private net.minecraft.core.Direction sampleAxis;
    public void install(net.minecraft.core.Direction forward){
        sampleAxis=forward;
        configure(BedrockType.URANIFEROUS_GRANITE,false,false,false);
        inventory().setStackInSlot(0,com.nucleolab.sample.SampleContent.sample("rn222"));
    }
    public com.nucleolab.oncology.RoomAir.Reading sampleRoom(){
        if(sampleAxis==null||!(level instanceof ServerLevel server))return null;
        var point=worldPosition.relative(sampleAxis,2);
        if(!server.isLoaded(point)||!server.getBlockState(point).isAir())return null;
        return com.nucleolab.oncology.RoomAir.read(server,point);
    }

    public boolean safeLocked() { return safeLocked; }
    public boolean subSlabFan() { return subSlabFan; }

    public void configure(BedrockType rock, boolean sealed, boolean fan, boolean hrv) {
        bedrock = rock;
        slabSealed = sealed;
        subSlabFan = fan;
        hrvVent = hrv;
        syncVisuals();
        setChanged();
    }

    public HomeResult evaluate() {
        return RadonSafetySimulator.evaluate(new HomeInput(bedrock, slabSealed, subSlabFan, hrvVent));
    }

    public boolean testAirQuality(ServerPlayer player) {
        var r = evaluate();
        safeLocked = r.homeSafeMitigated();
        if (player != null) {
            if(sampleAxis!=null){
                var air=sampleRoom();
                player.sendSystemMessage(air==null
                        ?net.minecraft.network.chat.Component.translatable("campus.nucleolab.sample")
                        :net.minecraft.network.chat.Component.translatable(air.exhaust()?"campus.nucleolab.fan":"campus.nucleolab.still",
                                Math.round(air.concentration())));
            }
            if (r.exceedsEpa148()) {
                GuideProgress.observeAppliedPark(player, 2);
                GuideProgress.awardAchievement(player, NuclearAchievement.RADON_BASEMENT_DETECTIVE);
            } else if (r.homeSafeMitigated() && subSlabFan) {
                GuideProgress.discoverNuclide(player, "po210");
                GuideProgress.observeAppliedPark(player, 3);
                GuideProgress.awardAchievement(player, NuclearAchievement.SUBSLAB_RADON_GUARDIAN);
                GuideProgress.awardAchievement(player, NuclearAchievement.PO210_ALPHA_PROGENY);
            }
        }
        syncVisuals();
        setChanged();
        return r.homeSafeMitigated();
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> bedrock = BedrockType.values()[(bedrock.ordinal() + 1) % BedrockType.values().length];
            case 1 -> slabSealed = !slabSealed;
            case 2 -> subSlabFan = !subSlabFan;
            case 3 -> hrvVent = !hrvVent;
            case 4 -> testAirQuality(player);
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> bedrock.ordinal();
            case 1 -> (slabSealed ? 1 : 0) | (subSlabFan ? 2 : 0) | (hrvVent ? 4 : 0);
            case 2 -> safeLocked ? 1 : 0;
            case 3 -> (int) Math.round(evaluate().indoorRadonBqPerM3());
            case 4 -> (int) Math.round(evaluate().annualLungDoseMSv() * 100.0);
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        if(sampleAxis!=null)tag.putString("RoomAxis",sampleAxis.getName());
        tag.putInt("Rk", bedrock.ordinal());
        tag.putBoolean("Sl", slabSealed);
        tag.putBoolean("Fn", subSlabFan);
        tag.putBoolean("Hr", hrvVent);
        tag.putBoolean("Ok", safeLocked);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        sampleAxis=net.minecraft.core.Direction.byName(tag.getString("RoomAxis"));
        bedrock = BedrockType.values()[Math.floorMod(tag.getInt("Rk"), BedrockType.values().length)];
        slabSealed = tag.getBoolean("Sl");
        subSlabFan = tag.getBoolean("Fn");
        hrvVent = tag.getBoolean("Hr");
        safeLocked = tag.getBoolean("Ok");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Fn", subSlabFan);
        tag.putBoolean("Ok", safeLocked);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
