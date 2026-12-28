package com.nucleolab.frontier;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.frontier.SpaceNuclearSimulator;
import com.nucleolab.physics.frontier.SpaceNuclearSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.frontier.FrontierContent.*;

/** Lunar/Deep-Space Kilopower (KRUSTY) Stirling Micro-Reactor with Vacuum T^4 Umbrella Radiators. */
public final class KilopowerBlockEntity extends LabMachine {
    private boolean umbrellaDeployed = true;
    private boolean stirlingOnline = true;
    private int radiatorTempK = 820;
    private boolean visualDeployed;
    private net.minecraft.core.Direction array;
    public boolean hasArray(){return array!=null;}
    public void install(net.minecraft.core.Direction forward){
        array=forward;
        configure(true,true,820);
    }

    KilopowerBlockEntity(BlockPos pos, BlockState state) {
        super(KILOPOWER_ENTITY.get(), pos, state, KILOPOWER_MENU);
    }

    public boolean visualDeployed() { return visualDeployed; }

    public void configure(boolean deployed, boolean stirling, int tempK) {
        umbrellaDeployed = deployed;
        stirlingOnline = stirling;
        radiatorTempK = Math.clamp(tempK, 550, 980);
        syncVisuals();
        setChanged();
    }

    public boolean deployAndStart(ServerPlayer player) {
        if(array!=null){
            var missing=com.nucleolab.machine.FieldMeshes.missing(level,worldPosition.relative(array,2),array,"lunar");
            if(missing!=null){
                if(player!=null)player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                        "campus.nucleolab.lunar",missing.getX(),missing.getY(),missing.getZ()));
                visualDeployed=false;
                syncVisuals();
                setChanged();
                return false;
            }
        }
        var r = SpaceNuclearSimulator.evaluateKilopower(new KilopowerInput(
                80.0, 18.0, radiatorTempK, umbrellaDeployed, stirlingOnline));
        visualDeployed = r.lunarNightSustained();
        if (r.lunarNightSustained() && player != null) GuideProgress.observeFrontier(player, 1);
        syncVisuals();
        setChanged();
        return r.lunarNightSustained();
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> umbrellaDeployed = !umbrellaDeployed;
            case 1 -> stirlingOnline = !stirlingOnline;
            case 2 -> deployAndStart(player);
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (umbrellaDeployed ? 1 : 0) | (stirlingOnline ? 2 : 0) | (visualDeployed ? 4 : 0);
            case 1 -> radiatorTempK;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        if(array!=null)tag.putString("LunarArray",array.getName());
        tag.putBoolean("Umb", umbrellaDeployed);
        tag.putBoolean("Str", stirlingOnline);
        tag.putInt("Temp", radiatorTempK);
        tag.putBoolean("Vis", visualDeployed);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        umbrellaDeployed = !tag.contains("Umb") || tag.getBoolean("Umb");
        stirlingOnline = !tag.contains("Str") || tag.getBoolean("Str");
        radiatorTempK = tag.contains("Temp") ? tag.getInt("Temp") : 820;
        array=net.minecraft.core.Direction.byName(tag.getString("LunarArray"));
        visualDeployed = tag.getBoolean("Vis");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        if(array!=null)tag.putString("LunarArray",array.getName());
        tag.putBoolean("Vis", visualDeployed);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
