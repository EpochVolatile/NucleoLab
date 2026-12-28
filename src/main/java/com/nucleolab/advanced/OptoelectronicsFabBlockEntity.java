package com.nucleolab.advanced;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.advanced.UpstreamProcessSimulator;
import com.nucleolab.physics.advanced.UpstreamProcessSimulator.PmtFabResult;
import com.nucleolab.physics.advanced.UpstreamProcessSimulator.SipmFabResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.advanced.AdvancedContent.*;

/**
 * Optoelectronic Photodetector Fabrication Bench:
 *  - Mode 0: Vacuum 10-Stage PMT Tube Assembly (10-stage dynode chain + UHV exhaust + alkali cathode;
 *    simulates vacuum-leak alkali photocathode poisoning!).
 *  - Mode 1: SiPM SPAD Microcell Array Lithography (overvoltage PDE vs optical crosstalk & temperature DCR!).
 */
public final class OptoelectronicsFabBlockEntity extends LabMachine {
    private int mode = 0; // 0=PMT, 1=SiPM
    private int dynodeStages = 10;
    private boolean uhvExhausted = true;
    private boolean simulateLeak = false;
    private int overvoltageTenthV = 30; // 3.0 V
    private int tempC = 20;
    private boolean quenchResistors = true;

    OptoelectronicsFabBlockEntity(BlockPos pos, BlockState state) {
        super(OPTO_FAB_ENTITY.get(), pos, state, OPTO_FAB_MENU);
    }

    public int mode() { return mode; }

    public void configurePmt(int stages, boolean uhv, boolean leak) {
        mode = 0;
        dynodeStages = Math.clamp(stages, 4, 12);
        uhvExhausted = uhv;
        simulateLeak = leak;
        setChanged();
    }

    public void configureSipm(double overV, int tC, boolean quench) {
        mode = 1;
        overvoltageTenthV = Math.clamp((int) Math.round(overV * 10.0), 10, 75);
        tempC = Math.clamp(tC, -20, 60);
        quenchResistors = quench;
        setChanged();
    }

    public PmtFabResult evaluatePmt() {
        return UpstreamProcessSimulator.evaluatePmtFab(dynodeStages, uhvExhausted, simulateLeak);
    }

    public SipmFabResult evaluateSipm() {
        return UpstreamProcessSimulator.evaluateSipmFab(overvoltageTenthV / 10.0, tempC, quenchResistors);
    }

    public boolean fabricate(ServerPlayer player) {
        if (!stack(2).isEmpty()) return false;
        if (mode == 0) {
            if (!stack(0).is(DYNODE_CHAIN_ASSEMBLY.get()) || !stack(1).is(Items.GLASS_BOTTLE)) return false;
            if (!evaluatePmt().pass()) return false;
            items.extractItem(0, 1, false);
            items.extractItem(1, 1, false);
            items.setStackInSlot(2, DetectorContent.PMT_TUBE.toStack(2));
        } else {
            if (!stack(0).is(SPAD_MICROCELL_WAFER.get())) return false;
            if (!evaluateSipm().pass()) return false;
            items.extractItem(0, 1, false);
            items.setStackInSlot(2, DetectorContent.SIPM_SENSOR.toStack(2));
        }
        GuideProgress.observeOptoFab(player, true);
        setChanged();
        return true;
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> mode = 1 - mode;
            case 1 -> {
                if (mode == 0) dynodeStages = Math.max(4, dynodeStages - 2);
                else overvoltageTenthV = Math.max(10, overvoltageTenthV - 5);
            }
            case 2 -> {
                if (mode == 0) dynodeStages = Math.min(12, dynodeStages + 2);
                else overvoltageTenthV = Math.min(75, overvoltageTenthV + 5);
            }
            case 3 -> {
                if (mode == 0) uhvExhausted = !uhvExhausted;
                else tempC = tempC >= 52 ? 20 : tempC + 16;
            }
            case 4 -> {
                if (mode == 0) simulateLeak = !simulateLeak;
                else quenchResistors = !quenchResistors;
            }
            case 5 -> { return fabricate(player); }
            default -> { return false; }
        }
        GuideProgress.observeOptoFab(player, true);
        setChanged();
        return true;
    }

    @Override protected int reading(int index) {
        return switch (index) {
            case 0 -> mode;
            case 1 -> dynodeStages;
            case 2 -> uhvExhausted ? 1 : 0;
            case 3 -> simulateLeak ? 1 : 0;
            case 4 -> overvoltageTenthV;
            case 5 -> tempC + 40;
            case 6 -> quenchResistors ? 1 : 0;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("m", mode);
        tag.putInt("ds", dynodeStages);
        tag.putBoolean("uhv", uhvExhausted);
        tag.putBoolean("lk", simulateLeak);
        tag.putInt("ov", overvoltageTenthV);
        tag.putInt("tc", tempC);
        tag.putBoolean("qr", quenchResistors);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mode = tag.getInt("m");
        if (tag.contains("ds")) dynodeStages = tag.getInt("ds");
        uhvExhausted = !tag.contains("uhv") || tag.getBoolean("uhv");
        simulateLeak = tag.getBoolean("lk");
        if (tag.contains("ov")) overvoltageTenthV = tag.getInt("ov");
        if (tag.contains("tc")) tempC = tag.getInt("tc");
        quenchResistors = !tag.contains("qr") || tag.getBoolean("qr");
    }
}
