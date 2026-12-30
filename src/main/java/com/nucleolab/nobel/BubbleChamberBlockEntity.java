package com.nucleolab.nobel;

import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.nobel.BubbleChamberSimulator;
import com.nucleolab.physics.nobel.BubbleChamberSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.nobel.NobelContent.*;

/** Superheated Liquid-Hydrogen Bubble Chamber Console (Glaser/Alvarez/Gargamelle — scales to 1:1 7x7x7 Hall!). */
public final class BubbleChamberBlockEntity extends HallConsole {
    private BubbleEventKind eventKind = BubbleEventKind.PAIR_PRODUCTION_EE;
    private int tempK = 27;
    private boolean pistonExpanded = true;
    private int bFieldTenthsT = 25; // 2.5 T
    private boolean visualTracks;
    private long eventEnd;
    public long eventEnd(){return eventEnd;}
    public double fieldTesla(){return bFieldTenthsT/10.0;}

    BubbleChamberBlockEntity(BlockPos pos, BlockState state) {
        super(BUBBLE_ENTITY.get(), pos, state, BUBBLE_MENU,
                MonumentalKind.BUBBLE_CHAMBER_1TO1, 4);
    }

    public boolean visualTracks() { return visualTracks; }
    public BubbleEventKind eventKind() { return eventKind; }

    public void configure(BubbleEventKind kind, int temp, boolean expanded, double bT) {
        eventEnd=0;
        eventKind = kind;
        tempK = Math.clamp(temp, 20, 40);
        pistonExpanded = expanded;
        bFieldTenthsT = (int) Math.round(Math.clamp(bT, 0.0, 4.0) * 10.0);
        syncVisuals();
        setChanged();
    }

    public ChamberResult evaluate() {
        return BubbleChamberSimulator.evaluate(new ChamberInput(
                eventKind, tempK, pistonExpanded, bFieldTenthsT / 10.0,
                stack(0).is(FrontierContent.LIQUID_HYDROGEN_TANK.get()), monumentalScale));
    }

    public boolean triggerExpansion(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { visualTracks = false; eventEnd=0; }

    @Override protected boolean experiment(ServerPlayer player) {
        var r = evaluate();
        visualTracks = r.eventIdentified();
        eventEnd=visualTracks?level.getGameTime()+100:0;
        if (r.eventIdentified() && player != null) {
            com.nucleolab.museum.Archive.observe(player,com.nucleolab.museum.Piece.BUBBLE,"bubble",
                    r.gyroradiusMeters(),r.bubbleDensityPerCm(),eventKind.ordinal());
            GuideProgress.observeNobelHall(player, eventKind == BubbleEventKind.GARGAMELLE_NEUTRAL_CURRENT ? 1 : 0);
            if (monumentalScale) GuideProgress.observeMonumental1to1(player);
        }
        syncVisuals();
        setChanged();
        return r.eventIdentified();
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        eventEnd=0;
        switch (button) {
            case 0 -> eventKind = BubbleEventKind.values()[(eventKind.ordinal() + 1) % BubbleEventKind.values().length];
            case 1 -> pistonExpanded = !pistonExpanded;
            case 2 -> bFieldTenthsT = bFieldTenthsT == 0 ? 25 : 0;
            case 3 -> tempK = tempK >= 34 ? 27 : 35;
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> eventKind.ordinal();
            case 1 -> tempK;
            case 2 -> bFieldTenthsT;
            case 3 -> (pistonExpanded ? 1 : 0)
                    | (stack(0).is(FrontierContent.LIQUID_HYDROGEN_TANK.get()) ? 2 : 0)
                    | (monumentalScale ? 4 : 0);
            case 4 -> visualTracks ? 1 : 0;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Ev", eventKind.ordinal());
        tag.putInt("Tmp", tempK);
        tag.putBoolean("Exp", pistonExpanded);
        tag.putInt("B10", bFieldTenthsT);
        tag.putBoolean("Vis", visualTracks);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        eventKind = BubbleEventKind.values()[Math.floorMod(tag.getInt("Ev"), BubbleEventKind.values().length)];
        tempK = tag.contains("Tmp") ? tag.getInt("Tmp") : 27;
        pistonExpanded = !tag.contains("Exp") || tag.getBoolean("Exp");
        bFieldTenthsT = tag.contains("B10") ? tag.getInt("B10") : 25;
        visualTracks = tag.getBoolean("Vis");
        eventEnd = tag.getLong("EventEnd");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putInt("Ev", eventKind.ordinal());
        tag.putBoolean("Vis", visualTracks);
        tag.putInt("B10",bFieldTenthsT);
        tag.putLong("EventEnd",eventEnd);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
