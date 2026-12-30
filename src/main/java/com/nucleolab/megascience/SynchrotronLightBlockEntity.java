package com.nucleolab.megascience;

import com.nucleolab.frontier.HallConsole;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.megascience.SynchrotronLightSimulator;
import com.nucleolab.physics.megascience.SynchrotronLightSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.megascience.MegascienceContent.*;

/** SSRF / HEPS Synchrotron Light Source & XFEL Beamline Station (Undulator/Wiggler + Si(111) Bragg Monochromator). */
public final class SynchrotronLightBlockEntity extends HallConsole {
    private int deviceOrdinal = 0; // 0=UNDULATOR, 1=WIGGLER, 2=XFEL_SASE
    private int braggAngleDeg = 12;
    private boolean monoAligned = true;
    private boolean visualShining;
    private Direction flash;
    private int energyMeV=1000;
    private BlockPos fault;

    public void installFlash(Direction f){
        flash=f;
        setChanged();
    }
    @Override public Component getDisplayName(){
        return flash!=null?Component.literal("DESY · FLASH1"):super.getDisplayName();
    }
    @Override protected boolean acceptsInput(int slot,net.minecraft.world.item.ItemStack stack){
        return flash==null||slot==0;
    }
    @Override protected boolean localInstallation(){return flash!=null;}
    @Override protected void checkInstallation(ServerLevel server){
        if(visualShining||fault!=null){
            fault=BeamHardware.FLASH.missing(server,worldPosition,flash);
            if(fault!=null)shine(false);
        }
    }
    @Override protected void slotChanged(int slot){
        if(flash!=null&&slot==0)shine(false);
    }
    private void shine(boolean on){
        if(on==visualShining)return;
        visualShining=on;
        if(level instanceof ServerLevel server)
            server.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),Block.UPDATE_CLIENTS);
        setChanged();
    }



    SynchrotronLightBlockEntity(BlockPos pos, BlockState state) {
        super(LIGHT_SOURCE_ENTITY.get(), pos, state, LIGHT_SOURCE_MENU, MonumentalKind.SSRF_UNDULATOR_1TO1, 3);
    }

    public boolean visualShining() { return visualShining; }

    public void configure(InsertionDevice dev, int angleDeg, boolean aligned) {
        deviceOrdinal = dev.ordinal();
        braggAngleDeg = Math.clamp(angleDeg, 5, 45);
        monoAligned = aligned;
        setChanged();
    }

    public LightSourceResult evaluate() {
        var devs = InsertionDevice.values();
        var dev = devs[Math.floorMod(deviceOrdinal, devs.length)];
        double eGeV = dev == InsertionDevice.XFEL_SASE ? 8.0 : 3.5;
        return SynchrotronLightSimulator.evaluate(new LightSourceInput(
                eGeV, dev, stack(0).is(UNDULATOR_MAGNET_ARRAY.get()), braggAngleDeg, monoAligned));
    }

    public boolean resolveCrystal(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { visualShining = false; }

    @Override protected boolean experiment(ServerPlayer player) {
        if(flash!=null){
            fault=BeamHardware.FLASH.missing(level,worldPosition,flash);
            BeamHardware.report(player,fault);
            shine(fault==null&&monoAligned&&stack(0).is(UNDULATOR_MAGNET_ARRAY.get()));
            return visualShining;
        }
        var r = evaluate();
        visualShining = r.crystalStructureResolved();
        if (r.crystalStructureResolved() && player != null) {
            GuideProgress.observeMegascience(player, 1);
            com.nucleolab.team.Collective.record(player,"beam/ssrf");
            com.nucleolab.museum.Archive.particle(player,com.nucleolab.physics.collider.StandardModelParticle.PHOTON,"light",r.photonEnergyKeV(),r.deflectionParamK());
            if (monumentalScale) GuideProgress.observeMonumental1to1(player);
        }
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        setChanged();
        return r.crystalStructureResolved();
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        if(flash!=null){
            switch(button){
                case 0 -> energyMeV=energyMeV>=1250?350:energyMeV+50;
                case 1 -> energyMeV=energyMeV<=350?1250:energyMeV-50;
                case 2 -> monoAligned=!monoAligned;
                default -> {return false;}
            }
            shine(false);
            setChanged();
            return true;
        }
        switch (button) {
            case 0 -> deviceOrdinal = (deviceOrdinal + 1) % 3;
            case 1 -> braggAngleDeg = braggAngleDeg >= 30 ? 8 : braggAngleDeg + 4;
            case 2 -> monoAligned = !monoAligned;
            default -> { return false; }
        }
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> deviceOrdinal;
            case 1 -> braggAngleDeg;
            case 2 -> (monoAligned ? 1 : 0) | (stack(0).is(UNDULATOR_MAGNET_ARRAY.get()) ? 2 : 0);
            case 3 -> flash==null?0:energyMeV;
            case 4 -> fault!=null?-1:visualShining?1:0;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        if(flash!=null){
            tag.putString("FlashAxis",flash.getName());
            tag.putInt("FlashEnergy",energyMeV);
        }
        tag.putInt("Dev", deviceOrdinal);
        tag.putInt("Ang", braggAngleDeg);
        tag.putBoolean("Mono", monoAligned);
        tag.putBoolean("Vis", visualShining);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        flash=Direction.byName(tag.getString("FlashAxis"));
        if(flash!=null&&!flash.getAxis().isHorizontal())flash=null;
        int e=tag.getInt("FlashEnergy");
        energyMeV=e>=350&&e<=1250&&e%50==0?e:1000;
        fault=null;
        deviceOrdinal = tag.getInt("Dev");
        braggAngleDeg = tag.contains("Ang") ? tag.getInt("Ang") : 12;
        monoAligned = !tag.contains("Mono") || tag.getBoolean("Mono");
        visualShining = tag.getBoolean("Vis");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Vis", visualShining);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
