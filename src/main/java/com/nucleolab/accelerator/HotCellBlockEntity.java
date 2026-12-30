package com.nucleolab.accelerator;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.metrology.CalibrationCertificateItem;
import com.nucleolab.physics.accelerator.IsotopeProductionSimulator;
import com.nucleolab.physics.accelerator.IsotopeProductionSimulator.*;
import com.nucleolab.sample.SampleContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.accelerator.AcceleratorContent.*;

/**
 * 1:1 Lead-Shielded Negative-Pressure HEPA Radiochemistry Hot Cell with Dual Tele-Manipulators.
 * Separates irradiated target capsules via ion-exchange chromatography + mandatory 6.0.0 QC verification!
 */
public final class HotCellBlockEntity extends LabMachine {
    private boolean hepaNegativeOn = true;
    private boolean leadShieldClosed = true;
    private boolean columnLoaded = true;
    private boolean visualManipulating;

    HotCellBlockEntity(BlockPos pos, BlockState state) {
        super(HOT_CELL_ENTITY.get(), pos, state, HOT_CELL_MENU);
    }

    private net.minecraft.core.Direction axis;

    private boolean pneumatic;
    public void install(net.minecraft.core.Direction forward,boolean pneumatic) {
        this.pneumatic=pneumatic;
        axis=forward;
        setChanged();
    }

    @Override protected void slotChanged(int slot) {
        if(slot!=0||!pneumatic||axis==null||!(level instanceof ServerLevel server))return;
        boolean charged=ClinicalBatch.read(stack(0))!=null;
        for(int i:new int[]{0,4}) {
            var p=worldPosition.relative(axis.getCounterClockWise(),i).above(4);
            if(!server.isLoaded(p))continue;
            var lamp=server.getBlockState(p);
            if(lamp.is(net.minecraft.world.level.block.Blocks.WAXED_EXPOSED_COPPER_BULB))
                server.setBlock(p,lamp.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT,charged),18);
        }
    }

    private boolean shielded() {
        if(axis==null)return true;
        for(var part:com.nucleolab.command.ResearchCampus.cell().entrySet()) {
            var p=com.nucleolab.metrology.StandardsRoom.at(worldPosition,axis,part.getKey());
            if(!level.isLoaded(p)||!level.getBlockState(p).is(part.getValue()))return false;
        }
        return true;
    }

    /** Move the existing capsule atomically on the server. No alternate QC path. */
    public boolean unloadCart(BlockPos cart,net.minecraft.core.Direction forward,ServerPlayer user){
        if(!pneumatic||axis!=forward||user.isSpectator()||!leadShieldClosed||!hepaNegativeOn||!stack(0).isEmpty()
                ||!stack(1).is(HEPA_FILTER_CARTRIDGE.get())||!shielded())return false;
        var left=axis.getCounterClockWise();
        var source=worldPosition.relative(left,5);
        if(!cart.equals(worldPosition.relative(left,3))||!level.isLoaded(source)
                ||!level.mayInteract(user,source)||!level.mayInteract(user,cart)||!level.mayInteract(user,worldPosition)
                ||!(level.getBlockEntity(source) instanceof IsotopeTargetBlockEntity target)
                ||com.nucleolab.machine.FieldMeshes.missing(level,cart,axis,"cart")!=null
                ||com.nucleolab.machine.FieldMeshes.missing(level,source.relative(axis,2),axis,"target")!=null)return false;
        var cargo=target.inventory().getStackInSlot(2);
        if(!cargo.is(IRRADIATED_TARGET_CAPSULE.get())||!IrradiatedCapsuleItem.get(cargo).isIrradiated())return false;
        var moved=target.inventory().extractItem(2,1,false);
        if(moved.isEmpty())return false;
        items.setStackInSlot(0,moved);
        return true;
    }

    public boolean acceptTube(BlockPos source,ClinicalBatch batch,ServerPlayer user) {
        if(!pneumatic || axis==null || !shielded() || !stack(0).isEmpty() || !leadShieldClosed || !hepaNegativeOn
                || user!=null && !level.mayInteract(user,worldPosition)
                || !source.equals(worldPosition.relative(axis.getCounterClockWise(),13).relative(axis,-7)))return false;
        if(!level.isLoaded(source) || !(level.getBlockEntity(source) instanceof com.nucleolab.engfrontier.MedicalCyclotronBlockEntity))return false;
        for(int i=0;i<=8;i++) {
            var p=worldPosition.relative(axis.getCounterClockWise(),i).above(4);
            if(!level.isLoaded(p)||!level.getBlockState(p).is(com.nucleolab.command.ResearchCampus.tube(i)))return false;
        }
        items.setStackInSlot(0,batch.capsule());
        return true;
    }

    public boolean visualManipulating() { return visualManipulating; }

    public void configure(boolean hepa, boolean shieldClosed, boolean column) {
        hepaNegativeOn = hepa;
        leadShieldClosed = shieldClosed;
        columnLoaded = column;
        setChanged();
    }

    public HotCellResult evaluate() {
        var cap = IrradiatedCapsuleItem.get(stack(0));
        boolean hasHepa = hepaNegativeOn && stack(1).is(HEPA_FILTER_CARTRIDGE.get());
        boolean hasQc = !stack(2).isEmpty() && CalibrationCertificateItem.get(stack(2)).isIssued();
        var lot=ClinicalBatch.read(stack(0));
        return IsotopeProductionSimulator.evaluateHotCell(new HotCellInput(
                cap.nuclideId(), lot==null ? Math.max(100.0, cap.activityMBq()) : lot.activity(level.getGameTime()), hasHepa, leadShieldClosed, columnLoaded, hasQc));
    }

    public boolean processAndRelease(ServerPlayer player) {
        var cap = IrradiatedCapsuleItem.get(stack(0));
        var lot=ClinicalBatch.read(stack(0));
        if(!shielded() || lot!=null && (lot.stage()!=ClinicalBatch.TARGET || !lot.isotope().equals(cap.nuclideId())
                || !(lot.activity(level.getGameTime())>0)))return false;
        if (!cap.isIrradiated() || !stack(3).isEmpty()) return false;
        var r = evaluate();
        if (!r.clinicalReleaseApproved()) return false;

        items.extractItem(0, 1, false);
        ItemStack out = switch (cap.nuclideId()) {
            case "f18" -> new ItemStack(FDG_F18_VIAL.get());
            case "lu177" -> new ItemStack(LU177_PSMA_VIAL.get());
            case "at211" -> new ItemStack(AT211_TAT_VIAL.get());
            default -> SampleContent.sample(cap.nuclideId());
        };
        if(lot!=null){
            var vial=lot.vial(com.nucleolab.physics.progression.Honours.recovery(r.finalVialActivityMBq()/lot.activity(level.getGameTime()),
                    com.nucleolab.team.Collective.benefit(player,4)||com.nucleolab.team.Collective.benefit(this,4)));
            if(out.is(LU177_PSMA_VIAL.get()))out.applyComponents(vial.getComponentsPatch());
            else out=vial;
        }
        items.setStackInSlot(3,out);
        if (player != null) {
            var samp = SampleContent.sample(cap.nuclideId()).get(SampleContent.COMPONENT.get());
            if (samp != null) GuideProgress.identified(player, samp.identify());
            GuideProgress.observeHotCellRelease(player, cap.nuclideId());
        }
        visualManipulating = true;
        syncVisuals();
        setChanged();
        return true;
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) {
            sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> hepaNegativeOn = !hepaNegativeOn;
            case 1 -> leadShieldClosed = !leadShieldClosed;
            case 2 -> columnLoaded = !columnLoaded;
            case 3 -> processAndRelease(player);
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        boolean hasQc = !stack(2).isEmpty() && CalibrationCertificateItem.get(stack(2)).isIssued();
        return switch (i) {
            case 0 -> (hepaNegativeOn ? 1 : 0) | (leadShieldClosed ? 2 : 0) | (columnLoaded ? 4 : 0)
                    | (stack(1).is(HEPA_FILTER_CARTRIDGE.get()) ? 8 : 0)
                    | (hasQc ? 16 : 0)
                    | (IrradiatedCapsuleItem.get(stack(0)).isIrradiated() ? 32 : 0)
                    | (stack(3).isEmpty() ? 0 : 64);
            case 1 -> {
                var lot=ClinicalBatch.read(stack(0));
                yield (int)Math.round(lot==null?IrradiatedCapsuleItem.get(stack(0)).activityMBq():lot.activity(level.getGameTime()));
            }
            case 2 -> shielded()?0:1;
            case 3 -> {
                // The capsule is consumed on release. Never apply the recovery factor to the vial again.
                var vial=ClinicalBatch.read(stack(3));
                if (vial!=null) yield (int)Math.round(vial.activity(level.getGameTime())*100);
                if (!stack(3).isEmpty() || !IrradiatedCapsuleItem.get(stack(0)).isIrradiated()) yield -1;
                yield (int)Math.round(evaluate().finalVialActivityMBq()*100);
            }
            case 4 -> {
                var batch=ClinicalBatch.read(stack(3).isEmpty()?stack(0):stack(3));
                yield batch==null ? -1 : (int)(batch.id().getMostSignificantBits() >>> 36);
            }
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        if(pneumatic)tag.putBoolean("Tube",true);
        if(axis!=null)tag.putString("Cell",axis.getName());
        tag.putBoolean("Hepa", hepaNegativeOn);
        tag.putBoolean("Shield", leadShieldClosed);
        tag.putBoolean("Col", columnLoaded);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        pneumatic=tag.getBoolean("Tube");
        axis=net.minecraft.core.Direction.byName(tag.getString("Cell"));
        hepaNegativeOn = !tag.contains("Hepa") || tag.getBoolean("Hepa");
        leadShieldClosed = !tag.contains("Shield") || tag.getBoolean("Shield");
        columnLoaded = !tag.contains("Col") || tag.getBoolean("Col");
        if (tag.contains("Manip")) visualManipulating = tag.getBoolean("Manip");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Manip", visualManipulating);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
