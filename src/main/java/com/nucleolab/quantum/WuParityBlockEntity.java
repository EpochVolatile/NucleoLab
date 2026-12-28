package com.nucleolab.quantum;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.quantum.WuParitySimulator;
import com.nucleolab.physics.quantum.WuParitySimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.quantum.QuantumContent.*;

/**
 * 1957 Chien-Shiung Wu (吴健雄) 10 mK Adiabatic Demagnetization Co-60 Parity Violation Cryostat
 * (scales to 1:1 7x7x7 Cryogenic Dewar & Polarizing Solenoid!).
 */
public final class WuParityBlockEntity extends HallConsole {
    private int tempMilliK = 10; // 10 mK = 0.01 K adiabatic demagnetization vs 4200 mK (4.2 K)
    private int fieldPolarity = 1; // +1 = B Up, -1 = B Down, 0 = Field Off
    private boolean parityLocked;

    WuParityBlockEntity(BlockPos pos, BlockState state) {
        super(WU_ENTITY.get(), pos, state, WU_MENU,
                MonumentalKind.WU_CRYOSTAT_1TO1, 3);
    }

    public int fieldPolarity() { return fieldPolarity; }
    public boolean parityLocked() { return parityLocked; }

    public void configure(int milliK, int polarity) {
        tempMilliK = Math.clamp(milliK, 5, 300_000);
        fieldPolarity = Math.clamp(polarity, -1, 1);
        syncVisuals();
        setChanged();
    }

    public WuResult evaluate() {
        return WuParitySimulator.evaluate(new WuInput(
                !stack(0).isEmpty() && mounted(), tempMilliK / 1000.0, fieldPolarity, monumentalScale));
    }

    public boolean measureAsymmetry(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { parityLocked = false; }

    @Override protected boolean experiment(ServerPlayer player) {
        var r = evaluate();
        parityLocked = r.parityViolationProven();
        if (r.parityViolationProven() && player != null) {
            GuideProgress.observeQuantumLab(player, fieldPolarity > 0 ? 4 : 5);
            GuideProgress.awardAchievement(player, NuclearAchievement.WU_CRYO_10MK_SPIN);
            if (fieldPolarity < 0) GuideProgress.awardAchievement(player, NuclearAchievement.WU_PARITY_BROKEN_1957);
            if (monumentalScale) GuideProgress.observeMonumental1to1(player);
        }
        syncVisuals();
        setChanged();
        return r.parityViolationProven();
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> tempMilliK = tempMilliK <= 50 ? 4200 : 10;
            case 1 -> fieldPolarity = fieldPolarity == 1 ? -1 : 1;
            case 2 -> fieldPolarity = fieldPolarity == 0 ? 1 : 0;
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> tempMilliK;
            case 1 -> fieldPolarity;
            case 2 -> (!stack(0).isEmpty() ? 1 : 0) | (!stack(1).isEmpty() ? 2 : 0) | (monumentalScale ? 4 : 0);
            case 3 -> parityLocked ? 1 : 0;
            case 4 -> (int) Math.round(evaluate().measuredAsymmetryPct() * 10.0);
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("TmK", tempMilliK);
        tag.putInt("Pol", fieldPolarity);
        tag.putBoolean("Lock", parityLocked);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        tempMilliK = tag.contains("TmK") ? tag.getInt("TmK") : 10;
        fieldPolarity = tag.contains("Pol") ? tag.getInt("Pol") : 1;
        parityLocked = tag.getBoolean("Lock");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putInt("Pol", fieldPolarity);
        tag.putBoolean("Lock", parityLocked);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
