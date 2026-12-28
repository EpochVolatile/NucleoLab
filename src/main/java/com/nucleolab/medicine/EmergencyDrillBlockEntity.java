package com.nucleolab.medicine;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.DrillProgress;
import net.minecraft.world.entity.player.Player;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.medicine.EmergencyDrillSimulator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.medicine.MedicineContent.*;

/** Interactive Nuclear Control Room Emergency Operating Procedure (EOP) Drill Simulator Console! */
public final class EmergencyDrillBlockEntity extends LabMachine {
    private int scenarioIndex = 0;
    private int passedMask = 0;
    private int lastResult = 0; // 0=idle, 1=pass, 2=fail
    private int lastScenarioId = 1;
    private boolean alarmActive = true;

    EmergencyDrillBlockEntity(BlockPos pos, BlockState state) {
        super(EMERGENCY_DRILL_ENTITY.get(), pos, state, EMERGENCY_DRILL_MENU);
    }

    public int scenarioIndex() { return scenarioIndex; }
    public int passedCount() { return Integer.bitCount(passedMask); }
    public boolean alarmActive() { return alarmActive; }

    public boolean executeAction(ServerPlayer player, int actionIdx) {
        if (player == null || player.isSpectator() || actionIdx < 0 || actionIdx > 3) return false;
        var old = player.getData(GuideContent.DRILL);
        var sc = EmergencyDrillSimulator.byIndex(old.index());
        var grade = EmergencyDrillSimulator.evaluateAction(old.index(), actionIdx, old.passed());
        boolean issued = old.issued();
        if (grade.correct()) {
            if (old.passed() != grade.scenariosPassedMask()) player.giveExperiencePoints(grade.xpAwarded());
            if (grade.sroLicensed()) {
                GuideProgress.observeMedicineLab(player, 4);
                GuideProgress.discoverNuclide(player, "ac225");
                if (!issued && stack(0).isEmpty()) {
                    inventory().setStackInSlot(0, new ItemStack(OPERATOR_LICENSE_BADGE.get()));
                    issued = true;
                }
            }
            if (grade.uniquePassedCount() == EmergencyDrillSimulator.SCENARIOS.size())
                GuideProgress.observeMedicineLab(player, 5);
        }
        var next = new DrillProgress(old.index() + (grade.correct() ? 1 : 0), grade.scenariosPassedMask(),
                grade.correct() ? 1 : 2, sc.id(), issued);
        player.setData(GuideContent.DRILL, next);
        // Retain the last visual snapshot for renderers and pre-22.2.2 saves only.
        scenarioIndex = next.index();
        passedMask = next.passed();
        lastScenarioId = next.lastId();
        lastResult = next.result();
        if (alarmActive != !grade.sroLicensed()) {
            alarmActive = !grade.sroLicensed();
            syncVisuals();
        }
        setChanged();
        return grade.correct();
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        if (button >= 0 && button < 4) {
            executeAction(player, button);
            return true;
        }
        if (button == 4) {
            var old = player.getData(GuideContent.DRILL);
            player.setData(GuideContent.DRILL, new DrillProgress(old.index() + 1, old.passed(), 0,
                    old.lastId(), old.issued()));
            setChanged();
            return true;
        }
        return false;
    }

    @Override protected int reading(Player viewer, int i) {
        var state = viewer.getData(GuideContent.DRILL);
        return switch (i) {
            case 0 -> state.index();
            case 1 -> state.passed();
            case 2 -> state.result();
            case 3 -> state.lastId();
            case 4 -> Integer.bitCount(state.passed()) < 4 ? 1 : 0;
            default -> 0;
        };
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> scenarioIndex;
            case 1 -> passedMask;
            case 2 -> lastResult;
            case 3 -> lastScenarioId;
            case 4 -> alarmActive ? 1 : 0;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Sc", scenarioIndex);
        tag.putInt("Mask", passedMask);
        tag.putInt("Res", lastResult);
        tag.putInt("LastId", lastScenarioId);
        tag.putBoolean("Alm", alarmActive);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        scenarioIndex = Math.floorMod(tag.getInt("Sc"), EmergencyDrillSimulator.SCENARIOS.size());
        passedMask = tag.getInt("Mask");
        lastResult = tag.getInt("Res");
        lastScenarioId = tag.contains("LastId") ? tag.getInt("LastId") : 1;
        alarmActive = !tag.contains("Alm") || tag.getBoolean("Alm");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Alm", alarmActive);
        tag.putInt("Mask", passedMask);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
