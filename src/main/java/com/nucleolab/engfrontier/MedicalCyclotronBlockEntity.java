package com.nucleolab.engfrontier;

import com.nucleolab.LabSounds;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.accelerator.ClinicalBatch;
import com.nucleolab.accelerator.HotCellBlockEntity;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.engfrontier.MedicalCyclotronSimulator;
import com.nucleolab.physics.engfrontier.MedicalCyclotronSimulator.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.engfrontier.EngFrontierContent.*;

/** 1:1 11x9x11 18 MeV Negative-Ion (H-) Medical Cyclotron Radioisotope Vault Console. */
public final class MedicalCyclotronBlockEntity extends HallConsole {
    private int targetIdx = 0; // 0=F18_FDG, 1=GA68_SOLID, 2=AC225_ALPHA
    private boolean stripperFoil = true;
    private boolean targetCooling = true;
    private boolean vaultShield = true;
    private int beamCurrentUa = 80;

    public MedicalCyclotronBlockEntity(BlockPos pos, BlockState state) {
        super(MEDICAL_CYCLOTRON_ENTITY.get(), pos, state, MEDICAL_CYCLOTRON_MENU,
                MonumentalKind.MEDICAL_CYCLOTRON_1TO1, 5);
    }

    private BlockPos receiver;

    public void pipeTo(BlockPos cell) {
        receiver=cell;
        setChanged();
    }
    public boolean acceptsTarget() {
        if(target()==IsotopeTarget.F18_FDG && stack(0).is(com.nucleolab.particle.ParticleContent.O18.get()))return true;
        return acceptsSample(stack(0),switch(target()) {
            case F18_FDG -> "o18";
            case GA68_SOLID -> "zn68";
            case AC225_ALPHA -> "ra226";
        });
    }

    public IsotopeTarget target() {
        var all = IsotopeTarget.values();
        return all[Math.floorMod(targetIdx, all.length)];
    }

    public void configure(IsotopeTarget t, boolean stripper, boolean cooling, boolean shield, int currentUa) {
        planChanged();
        targetIdx = t.ordinal();
        stripperFoil = stripper;
        targetCooling = cooling;
        vaultShield = shield;
        beamCurrentUa = Math.clamp(currentUa, 20, 140);
        sync();
        setChanged();
    }

    public CyclotronResult evaluate() {
        return MedicalCyclotronSimulator.evaluate(new CyclotronInput(
                target(), stripperFoil, targetCooling, vaultShield, beamCurrentUa, monumentalScale));
    }

    public boolean startProductionRun(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.batchReady()) return false;
        // The legacy demonstration includes a dosimeter in the holder. It is a
        // beam check only and must neither consume the watch nor mint a capsule.
        if (!stack(0).isEmpty() && !stack(0).is(EngFrontierContent.RAD_DOSIMETER_WATCH.get())) {
            if (!acceptsTarget() || !stack(1).isEmpty()) return false;
            var batch=ClinicalBatch.start(target(),level.getGameTime(),res.producedActivityGBq());
            if (receiver!=null) {
                if (!level.isLoaded(receiver) || !(level.getBlockEntity(receiver) instanceof HotCellBlockEntity hot)
                        || !hot.acceptTube(worldPosition,batch,player)) return false;
            } else items.setStackInSlot(1,batch.capsule());
            items.extractItem(0,1,false);
            recordBatch(batch);
        } else if (player!=null) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable("facility.nucleolab.dry"),true);
        }
        LabSounds.play(this, LabSounds.BEAM);
        if (player != null && (facility()==0 || hallReading(11)!=0)) {
            GuideProgress.observeEngFrontier(player, target() == IsotopeTarget.AC225_ALPHA ? 1 : 0);
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> targetIdx = Math.floorMod(targetIdx + 1, IsotopeTarget.values().length);
            case 1 -> stripperFoil = !stripperFoil;
            case 2 -> targetCooling = !targetCooling;
            case 3 -> vaultShield = !vaultShield;
            case 4 -> beamCurrentUa = beamCurrentUa >= 120 ? 40 : beamCurrentUa + 20;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        if (i == 0) {
            return (Math.floorMod(targetIdx, 3)) | ((stripperFoil ? 1 : 0) << 2)
                    | ((targetCooling ? 1 : 0) << 3) | ((vaultShield ? 1 : 0) << 4)
                    | ((monumentalScale ? 1 : 0) << 5);
        }
        if (i == 1) return beamCurrentUa;
        return 0;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        if(receiver!=null) tag.putLong("Receiver",receiver.asLong());
        tag.putInt("Tgt", Math.floorMod(targetIdx, IsotopeTarget.values().length));
        tag.putBoolean("Str", stripperFoil);
        tag.putBoolean("Clg", targetCooling);
        tag.putBoolean("Shd", vaultShield);
        tag.putInt("Cur", beamCurrentUa);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        receiver=tag.contains("Receiver")?BlockPos.of(tag.getLong("Receiver")):null;
        targetIdx = Math.floorMod(tag.getInt("Tgt"), IsotopeTarget.values().length);
        if (tag.contains("Str")) stripperFoil = tag.getBoolean("Str");
        if (tag.contains("Clg")) targetCooling = tag.getBoolean("Clg");
        if (tag.contains("Shd")) vaultShield = tag.getBoolean("Shd");
        if (tag.contains("Cur")) beamCurrentUa = Math.clamp(tag.getInt("Cur"), 20, 140);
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
