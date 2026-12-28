package com.nucleolab.accelerator;

import com.nucleolab.frontier.HallConsole;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.accelerator.RadiotherapySimulator;
import com.nucleolab.physics.accelerator.RadiotherapySimulator.*;
import com.nucleolab.radiation.RadiationContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.accelerator.AcceleratorContent.*;

/**
 * Dual-Mode Clinical Hadron Therapy Gantry & BNCT Clinic:
 *  - Rotating Proton / Carbon-12 Bragg-Peak Gantry (zero exit dose behind tumor vs 6 MV X-rays!)
 *  - BNCT Boron Neutron Capture Therapy (10B(n,alpha)7Li cellular kill with epithermal beam!)
 */
public final class RadiotherapyBlockEntity extends HallConsole {
    private net.minecraft.core.Direction fixedPort;
    private boolean bnctMode = false;

    public void installPort(net.minecraft.core.Direction direction) {
        fixedPort = direction;
        configureBnct(true);
    }
    private int modalityOrdinal = 1; // 0=6MV X-ray, 1=Proton Bragg, 2=Carbon-12 Bragg
    private int tumorDepthCm = 15;
    private int beamEnergyMeV = 147;
    private boolean sobpOrEpithermalOn = true;


    RadiotherapyBlockEntity(BlockPos pos, BlockState state) {
        super(RADIOTHERAPY_ENTITY.get(), pos, state, RADIOTHERAPY_MENU, MonumentalKind.PROTON_GANTRY_1TO1, 3);
    }

    public boolean fixedPort() { return fixedPort!=null; }
    public boolean bnctMode() { return bnctMode; }
    public int modalityOrdinal() { return modalityOrdinal; }

    public void configureBragg(BeamModality mod, int depthCm, int energyMeV, boolean sobp) {
        if (fixedPort != null) return;
        planChanged();
        bnctMode = false;
        modalityOrdinal = mod.ordinal();
        tumorDepthCm = Math.clamp(depthCm, 5, 24);
        beamEnergyMeV = Math.clamp(energyMeV, 50, 400);
        sobpOrEpithermalOn = sobp;
        syncVisuals();
        setChanged();
    }

    public void configureBnct(boolean epithermal) {
        planChanged();
        bnctMode = true;
        sobpOrEpithermalOn = epithermal;
        syncVisuals();
        setChanged();
    }

    public BraggResult evaluateBragg() {
        var mods = BeamModality.values();
        return com.nucleolab.physics.oncology.Theranostics.bragg(new BraggInput(
                mods[Math.floorMod(modalityOrdinal, mods.length)], tumorDepthCm, beamEnergyMeV, sobpOrEpithermalOn));
    }

    public BnctResult evaluateBnct() {
        boolean hasBoron = stack(0).is(RadiationContent.BORAX.asItem());
        return RadiotherapySimulator.evaluateBnct(new BnctInput(sobpOrEpithermalOn, hasBoron, hasBoron ? 42.0 : 0.0));
    }

    public boolean deliverPlan(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        if(fixedPort!=null && !com.nucleolab.oncology.ClinicalBay.CAPTURE.ready(level,worldPosition,fixedPort,player))
            return false;
        if(player!=null && !com.nucleolab.oncology.Screening.held(player,com.nucleolab.oncology.Clinic.REPORT.get()).isEmpty()){
            if(!com.nucleolab.oncology.Treatment.gantry(player,this,sobpOrEpithermalOn))return false;
            indicatePort();
            GuideProgress.observeRadiotherapy(player,bnctMode);
            if(monumentalScale)GuideProgress.observeMonumental1to1(player);
            syncVisuals();
            return true;
        }
        if (!bnctMode) {
            var r = evaluateBragg();
            if (!r.planOptimal()) return false;
            if (player != null) {
                GuideProgress.observeRadiotherapy(player, false);
                if (monumentalScale) GuideProgress.observeMonumental1to1(player);
            }
            syncVisuals();
            return true;
        } else {
            var r = evaluateBnct();
            if (!r.bnctQualified()) return false;
            indicatePort();
            if (player != null) {
                GuideProgress.observeRadiotherapy(player, true);
                if (monumentalScale) GuideProgress.observeMonumental1to1(player);
            }
            syncVisuals();
            return true;
        }
    }

    private void indicatePort(){
        if(fixedPort==null || !(level instanceof ServerLevel server))return;
        var aperture=worldPosition.relative(fixedPort.getClockWise(),-3).above().getCenter().add(0,-.125,0);
        for(int i=0;i<6;i++){
            var point=aperture.relative(fixedPort,3.0+i*.1);
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                    point.x,point.y,point.z,1,.018,.018,.018,0);
        }
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) {
            sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        if(fixedPort!=null && (button==0||button==1))return false;
        switch (button) {
            case 0 -> bnctMode = !bnctMode;
            case 1 -> {
                modalityOrdinal = (modalityOrdinal + 1) % 3;
                beamEnergyMeV = modalityOrdinal == 2 ? 303 : 147;
            }
            case 2 -> sobpOrEpithermalOn = !sobpOrEpithermalOn;
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(net.minecraft.world.entity.player.Player viewer,int i) {
        int value=reading(i);
        if(i==0 && bnctMode && viewer instanceof ServerPlayer p){
            var report=com.nucleolab.oncology.Screening.held(p,com.nucleolab.oncology.Clinic.REPORT.get());
            if(!report.isEmpty())return (value&~4) | (com.nucleolab.oncology.Treatment.loadedBoron(p,report)?4:0);
        }
        return value;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (fixedPort!=null ? 8 : 0) | (bnctMode ? 1 : 0) | (sobpOrEpithermalOn ? 2 : 0)
                    | (stack(0).is(RadiationContent.BORAX.asItem()) ? 4 : 0);
            case 1 -> modalityOrdinal;
            case 2 -> tumorDepthCm;
            case 3 -> beamEnergyMeV;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        if(fixedPort!=null)tag.putString("CapturePort",fixedPort.getName());
        tag.putBoolean("Bnct", bnctMode);
        tag.putInt("Mod", modalityOrdinal);
        tag.putInt("Depth", tumorDepthCm);
        tag.putInt("E", beamEnergyMeV);
        tag.putBoolean("Epi", sobpOrEpithermalOn);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        fixedPort = net.minecraft.core.Direction.byName(tag.getString("CapturePort"));
        bnctMode = fixedPort!=null || tag.getBoolean("Bnct");
        modalityOrdinal = tag.contains("Mod") ? tag.getInt("Mod") : 1;
        tumorDepthCm = tag.contains("Depth") ? tag.getInt("Depth") : 15;
        beamEnergyMeV = tag.contains("E") ? tag.getInt("E") : 147;
        sobpOrEpithermalOn = !tag.contains("Epi") || tag.getBoolean("Epi");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        if(fixedPort!=null)tag.putString("CapturePort",fixedPort.getName());
        tag.putBoolean("Bnct", bnctMode);
        tag.putInt("Mod", modalityOrdinal);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
