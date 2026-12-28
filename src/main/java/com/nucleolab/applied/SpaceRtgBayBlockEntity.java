package com.nucleolab.applied;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.applied.RtgThermoelectricSimulator;
import com.nucleolab.physics.applied.RtgThermoelectricSimulator.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.applied.AppliedContent.*;

/** 1:1 Interplanetary MMRTG & Free-Piston Stirling Thermal-Vacuum Test Chamber Console (scales to 9x7x9 Chamber!). */
public final class SpaceRtgBayBlockEntity extends HallConsole {
    private RtgIsotope isotope = RtgIsotope.PU238_SPACE;
    private ConverterType converter = ConverterType.THERMOELECTRIC_SEEBECK;
    private boolean thermalVacOn = true;
    private int missionYear = 45; // Voyager 45-year interstellar test!
    private boolean qualified;

    SpaceRtgBayBlockEntity(BlockPos pos, BlockState state) {
        super(RTG_BAY_ENTITY.get(), pos, state, RTG_BAY_MENU,
                MonumentalKind.MMRTG_CHAMBER_1TO1, 4);
    }

    public boolean qualified() { return qualified; }
    public ConverterType converter() { return converter; }

    public void configure(RtgIsotope iso, ConverterType conv, boolean vac, int yr) {
        isotope = iso;
        converter = conv;
        thermalVacOn = vac;
        missionYear = Math.clamp(yr, 0, 50);
        syncVisuals();
        setChanged();
    }

    public RtgBayResult evaluate() {
        return RtgThermoelectricSimulator.evaluate(new RtgBayInput(
                isotope, converter, thermalVacOn, missionYear, !stack(0).isEmpty(), monumentalScale));
    }

    public boolean qualifySpaceRtg(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { qualified = false; }

    @Override protected boolean experiment(ServerPlayer player) {
        var r = evaluate();
        qualified = r.deepSpaceQualified();
        if (r.deepSpaceQualified() && player != null) {
            if (converter == ConverterType.THERMOELECTRIC_SEEBECK) {
                GuideProgress.observeAppliedPark(player, 4);
                GuideProgress.awardAchievement(player, NuclearAchievement.VOYAGER_45YR_MMRTG);
            } else {
                GuideProgress.observeAppliedPark(player, 5);
                GuideProgress.awardAchievement(player, NuclearAchievement.STIRLING_26PCT_RTG);
            }
            if (isotope == RtgIsotope.AM241_ESA) {
                GuideProgress.awardAchievement(player, NuclearAchievement.AM241_CENTURY_BATTERY);
            }
            if (monumentalScale) GuideProgress.observeMonumental1to1(player);
        }
        syncVisuals();
        setChanged();
        return r.deepSpaceQualified();
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> isotope = RtgIsotope.values()[(isotope.ordinal() + 1) % RtgIsotope.values().length];
            case 1 -> converter = converter == ConverterType.THERMOELECTRIC_SEEBECK
                    ? ConverterType.FREE_PISTON_STIRLING : ConverterType.THERMOELECTRIC_SEEBECK;
            case 2 -> thermalVacOn = !thermalVacOn;
            case 3 -> missionYear = missionYear >= 45 ? 0 : (missionYear == 0 ? 15 : 45);
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> isotope.ordinal();
            case 1 -> converter.ordinal();
            case 2 -> missionYear;
            case 3 -> (thermalVacOn ? 1 : 0) | (!stack(0).isEmpty() ? 2 : 0) | (monumentalScale ? 4 : 0);
            case 4 -> qualified ? 1 : 0;
            case 5 -> (int) Math.round(evaluate().electricWattsAtYear());
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Iso", isotope.ordinal());
        tag.putInt("Cnv", converter.ordinal());
        tag.putBoolean("Vac", thermalVacOn);
        tag.putInt("Yr", missionYear);
        tag.putBoolean("Ok", qualified);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        isotope = RtgIsotope.values()[Math.floorMod(tag.getInt("Iso"), RtgIsotope.values().length)];
        converter = ConverterType.values()[Math.floorMod(tag.getInt("Cnv"), ConverterType.values().length)];
        thermalVacOn = !tag.contains("Vac") || tag.getBoolean("Vac");
        missionYear = tag.contains("Yr") ? tag.getInt("Yr") : 45;
        qualified = tag.getBoolean("Ok");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putInt("Cnv", converter.ordinal());
        tag.putBoolean("Ok", qualified);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
