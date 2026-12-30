package com.nucleolab.megascience;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.megascience.CosmicAndRibSimulator;
import com.nucleolab.physics.megascience.CosmicAndRibSimulator.*;
import com.nucleolab.sample.SampleContent;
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

/**
 * Dual-Mode Frontier Observatory:
 *  Mode 0: LHAASO High-Altitude Cosmic-Ray EAS Array (PeV Gamma PeVatron vs Proton Muon Veto!)
 *  Mode 1: HIAF / FRIB Radioactive Ion Beam Magnetic Rigidity Separator (Sn-132 Doubly Magic & Fl-289/Og-294 Superheavy!).
 */
public final class CosmicRibBlockEntity extends LabMachine {
    private boolean ribMode = false;
    private boolean muonVetoOn = true;
    private boolean gammaEvent = true;
    private int ribTargetOrdinal = 0; // 0=Sn-132, 1=Fl-289, 2=Og-294
    private int brho100 = 499; // 4.99 T*m (matches Sn-132!)

    CosmicRibBlockEntity(BlockPos pos, BlockState state) {
        super(COSMIC_RIB_ENTITY.get(), pos, state, COSMIC_RIB_MENU);
    }

    private boolean dedicated;
    private Direction axis;
    private BlockPos fault;

    public void installArray(Direction f,boolean separator){
        installTerminal(separator);
        axis=f;
    }
    @Override public Component getDisplayName(){
        return axis==null?super.getDisplayName():Component.literal(ribMode?"HIAF · HFRS":"LHAASO · KM2A / WCDA");
    }
    @Override protected boolean acceptsInput(int slot,net.minecraft.world.item.ItemStack stack){
        if(axis==null)return true;
        return ribMode?slot==1&&acceptsSample(stack,"u238"):slot==0&&stack.is(LHAASO_SCINTILLATOR_TILE.get());
    }
    private BlockPos inspect(){
        return (ribMode?BeamHardware.HFRS:BeamHardware.ARRAY).missing(level,worldPosition,axis);
    }
    @Override protected void tick(ServerLevel server){
        if(fault!=null&&(server.getGameTime()+worldPosition.asLong())%10==0)fault=inspect();
    }
    public void installTerminal(boolean rib) {
        dedicated=true;
        ribMode=rib;
        setChanged();
    }
    public boolean ribMode() { return ribMode; }

    public void configureLhaaso(boolean veto, boolean gamma) {
        if(axis!=null&&ribMode)return;
        ribMode = false;
        muonVetoOn = veto;
        gammaEvent = gamma;
        syncVisuals();
        setChanged();
    }

    public void configureRib(RibTargetMode target, double brhoTm) {
        if(axis!=null&&(!ribMode||target!=RibTargetMode.DOUBLY_MAGIC_SN132))return;
        ribMode = true;
        ribTargetOrdinal = target.ordinal();
        brho100 = (int) Math.round(Math.clamp(brhoTm, 0.2, 12.0) * 100.0);
        syncVisuals();
        setChanged();
    }

    public LhaasoResult evaluateLhaaso() {
        int tiles = stack(0).is(LHAASO_SCINTILLATOR_TILE.get()) ? Math.max(4, stack(0).getCount() * 4) : 0;
        return CosmicAndRibSimulator.evaluateLhaaso(new LhaasoInput(tiles, muonVetoOn, 350.0, gammaEvent));
    }

    public RibResult evaluateRib() {
        var tgts = RibTargetMode.values();
        return CosmicAndRibSimulator.evaluateRib(new RibInput(
                tgts[Math.floorMod(ribTargetOrdinal, tgts.length)], brho100 / 100.0,
                stack(0).is(CALCIUM48_ION_CAPSULE.get())));
    }

    public boolean observeFrontier(ServerPlayer player) {
        if(axis!=null){
            fault=inspect();
            if(fault!=null){
                BeamHardware.report(player,fault);
                return false;
            }
            if(ribMode){
                if(ribTargetOrdinal!=0||!acceptsSample(stack(1),"u238")||!stack(2).isEmpty())return false;
            }else if(!stack(0).is(LHAASO_SCINTILLATOR_TILE.get()))return false;
        }else if(dedicated && !stack(0).is(ribMode?CALCIUM48_ION_CAPSULE.get():LHAASO_SCINTILLATOR_TILE.get()))return false;
        if (!ribMode) {
            var r = evaluateLhaaso();
            if (!r.pevatronIdentified()) return false;
            if (player != null) {
                GuideProgress.observeMegascience(player, 5);
                com.nucleolab.museum.Archive.particle(player,com.nucleolab.physics.collider.StandardModelParticle.PHOTON,"shower",r.angularResolutionDeg(),r.muonContentFraction());
            }
            return true;
        } else {
            var r = evaluateRib();
            if (!r.isotopeSeparated()) return false;
            var tgt = RibTargetMode.values()[Math.floorMod(ribTargetOrdinal, 3)];
            if(tgt==RibTargetMode.DOUBLY_MAGIC_SN132&&dedicated&&!stack(2).isEmpty())return false;
            if (tgt == RibTargetMode.DOUBLY_MAGIC_SN132 && stack(2).isEmpty()
                    && (axis!=null||stack(0).is(CALCIUM48_ION_CAPSULE.get()))) {
                if(items.extractItem(axis==null?0:1,1,false).isEmpty())return false;
                items.setStackInSlot(2, SampleContent.sample("sn132"));
            }
            if (player != null) {
                if (tgt == RibTargetMode.DOUBLY_MAGIC_SN132) {
                    var sn = SampleContent.sample("sn132").get(SampleContent.COMPONENT.get());
                    if (sn != null) GuideProgress.identified(player, sn.identify());
                }
                GuideProgress.observeMegascience(player, 6);
            }
            setChanged();
            return true;
        }
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> { if(dedicated)return false; ribMode = !ribMode; }
            case 1 -> {
                if (!ribMode) muonVetoOn = !muonVetoOn;
                else if(axis!=null)brho100=499;
                else {
                    ribTargetOrdinal = Math.floorMod(ribTargetOrdinal + 1, 3);
                    var tgt = RibTargetMode.values()[Math.floorMod(ribTargetOrdinal, 3)];
                    // Auto-suggest approximate rigidity for quick tuning
                    brho100 = (int) Math.round(CosmicAndRibSimulator.evaluateRib(new RibInput(tgt, 0, true)).requiredBrhoTm() * 100.0);
                }
            }
            case 2 -> {
                if (!ribMode) gammaEvent = !gammaEvent;
                else brho100 = brho100 >= 800 ? 90 : brho100 + 50;
            }
            case 3 -> observeFrontier(player);
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (dedicated?32:0) | (ribMode ? 1 : 0) | (muonVetoOn ? 2 : 0) | (gammaEvent ? 4 : 0)
                    | (stack(0).is(LHAASO_SCINTILLATOR_TILE.get()) ? 8 : 0)
                    | (stack(0).is(CALCIUM48_ION_CAPSULE.get()) ? 16 : 0);
            case 1 -> ribTargetOrdinal;
            case 2 -> brho100;
            case 3 -> stack(0).is(LHAASO_SCINTILLATOR_TILE.get()) ? stack(0).getCount() * 4 : 0;
            case 4 -> axis==null?0:ribMode?2:1;
            case 5 -> (fault!=null?1:0)|(acceptsSample(stack(1),"u238")?2:0)|(!stack(2).isEmpty()?4:0);
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        if(dedicated)tag.putBoolean("Dedicated",true);
        if(axis!=null)tag.putString("FieldAxis",axis.getName());
        tag.putBoolean("Rib", ribMode);
        tag.putBoolean("Veto", muonVetoOn);
        tag.putBoolean("Gam", gammaEvent);
        tag.putInt("Tgt", ribTargetOrdinal);
        tag.putInt("Brho", brho100);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        axis=Direction.byName(tag.getString("FieldAxis"));
        if(axis!=null&&!axis.getAxis().isHorizontal())axis=null;
        fault=null;
        dedicated=axis!=null||tag.getBoolean("Dedicated");
        ribMode = tag.getBoolean("Rib");
        muonVetoOn = !tag.contains("Veto") || tag.getBoolean("Veto");
        gammaEvent = !tag.contains("Gam") || tag.getBoolean("Gam");
        ribTargetOrdinal = Math.floorMod(tag.getInt("Tgt"), 3);
        brho100 = tag.contains("Brho") ? tag.getInt("Brho") : 499;
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Rib", ribMode);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
