package com.nucleolab.metrology;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.metrology.NeutronStandardsSimulator;
import com.nucleolab.physics.metrology.NeutronStandardsSimulator.*;
import com.nucleolab.sample.SampleContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.metrology.MetrologyContent.*;

/**
 * Primary Neutron Emission-Rate Standard: 1-Meter Manganese Sulphate Bath (MnSO4).
 * Moderates Cf-252 or Am-Be neutrons, activates Mn-55(n,g)Mn-56, outputs a real Mn-56 sample or
 * primary calibration certificate for absolute source emission rate (s^-1)!
 */
public final class ManganeseBathBlockEntity extends StandardsBench {
    private boolean pumpOn = true;
    private boolean escapeCorrOn = true;
    private int bathRadiusCm = 50;
    private boolean visualFilled;

    ManganeseBathBlockEntity(BlockPos pos, BlockState state) {
        super(MNBATH_ENTITY.get(), pos, state, MNBATH_MENU);
    }

    public boolean visualFilled() { return visualFilled; }
    public boolean pumpOn() { return pumpOn; }

    public void configure(boolean pump, boolean escapeCorr, int radiusCm) {
        pumpOn = pump;
        escapeCorrOn = escapeCorr;
        bathRadiusCm = Math.clamp(radiusCm, 30, 60);
        syncVisuals();
        setChanged();
    }

    public NeutronStandardSource mountedSource() {
        if (stack(0).is(AMBE_NEUTRON_SOURCE.get())) return NeutronStandardSource.AM_BE;
        return NeutronStandardSource.CF252;
    }

    public boolean hasSolution() { return stack(1).is(MNSO4_BATH_SOLUTION.get()); }

    public ManganeseBathResult evaluate() {
        return NeutronStandardsSimulator.evaluateManganeseBath(new ManganeseBathInput(
                mountedSource(), 40.0, bathRadiusCm, pumpOn && hasSolution(), escapeCorrOn));
    }

    public boolean activateAndCertify(ServerPlayer player) {
        if (!ready(player)) return false;
        if (room!=null && (bathRadiusCm!=(station()==null?50:49) || !(acceptsSample(stack(0),"cf252") || stack(0).is(AMBE_NEUTRON_SOURCE.get()))))
            return report(player,"mode");
        if (!paper(player,2,3)) return false;
        if (stack(0).isEmpty() || !hasSolution()) return false;
        var r = evaluate();
        if (!r.primaryQualified()) return false;
        long tick = level != null ? level.getGameTime() : 0L;
        if (stack(2).is(CALIBRATION_CERTIFICATE.get()) && stack(3).isEmpty()) {
            items.extractItem(2, 1, false);
            items.setStackInSlot(3, CalibrationCertificateItem.of(new CalibrationCertificateComponent(
                    "neutron", "mnso4_bath_primary", mountedSource().id, 1.0,
                    r.expandedUncertaintyPctK2(), tick)));
        } else if (stack(3).isEmpty()) {
            // Also lets players draw an activated Mn-56 liquid sample for 846.8 keV HPGe checking!
            items.setStackInSlot(3, SampleContent.sample("mn56"));
        }
        if (player != null) {
            var mnComp = SampleContent.sample("mn56").get(SampleContent.COMPONENT.get());
            if (mnComp != null) GuideProgress.identified(player, mnComp.identify());
            if (mountedSource() == NeutronStandardSource.CF252) {
                var cfComp = SampleContent.sample("cf252").get(SampleContent.COMPONENT.get());
                if (cfComp != null) GuideProgress.identified(player, cfComp.identify());
            }
            GuideProgress.observeNeutronMetrology(player, true, false, false);
        }
        setChanged();
        return true;
    }

    @Override protected void slotChanged(int slot) { super.slotChanged(slot); syncVisuals(); }

    private void syncVisuals() {
        visualFilled = hasSolution();
        if (level instanceof ServerLevel sl) {
            sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        if (acquiring()) return false;
        if (station()!=null && button==3) return begin(player);
        if (room!=null && button==2) return report(player,"fixed");
        switch (button) {
            case 0 -> pumpOn = !pumpOn;
            case 1 -> escapeCorrOn = !escapeCorrOn;
            case 2 -> bathRadiusCm = bathRadiusCm >= 50 ? 35 : 50;
            case 3 -> { boolean ok=activateAndCertify(player); refresh(); return room==null || ok; }
            default -> { return false; }
        }
        syncVisuals();
        if (station()!=null) refresh();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (pumpOn ? 1 : 0) | (escapeCorrOn ? 2 : 0) | (hasSolution() ? 4 : 0)
                    | (!stack(0).isEmpty() ? 8 : 0);
            case 1 -> mountedSource().ordinal();
            case 2 -> bathRadiusCm;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putBoolean("Pump", pumpOn);
        tag.putBoolean("Corr", escapeCorrOn);
        tag.putInt("Rad", bathRadiusCm);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        pumpOn = !tag.contains("Pump") || tag.getBoolean("Pump");
        escapeCorrOn = !tag.contains("Corr") || tag.getBoolean("Corr");
        bathRadiusCm = tag.contains("Rad") ? tag.getInt("Rad") : 50;
        visualFilled = tag.contains("Fill") ? tag.getBoolean("Fill") : hasSolution();
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = super.getUpdateTag(r);
        tag.putBoolean("Fill", visualFilled);
        tag.putBoolean("Pump", pumpOn);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
