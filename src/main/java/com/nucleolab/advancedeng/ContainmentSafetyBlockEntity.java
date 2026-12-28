package com.nucleolab.advancedeng;

import com.nucleolab.frontier.HallConsole;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.advancedeng.ContainmentSafetySimulator;
import com.nucleolab.physics.advancedeng.ContainmentSafetySimulator.*;
import com.nucleolab.sample.SampleContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.advancedeng.AdvancedEngContent.*;

/** Defense-in-Depth Double Containment Safety (PRHR / PAR H2 / Core Catcher / KI) & 3x3 Core Loading Fq Optimizer. */
public final class ContainmentSafetyBlockEntity extends HallConsole implements com.nucleolab.ic.IcSignalCableItem.IcLinkTarget {
    @Override public boolean bindIcSource(BlockPos pos,String kind) {
        return "reactor".equals(kind) && bindPlant(pos);
    }

    private boolean coreLoadingMode = false;
    private boolean prhrOn = true;
    private boolean parOn = true;
    private boolean catcherArmed = true;
    private CoreLoadingPattern pattern = CoreLoadingPattern.LOW_LEAKAGE_GD_POISON;
    private boolean visualSafe;


    ContainmentSafetyBlockEntity(BlockPos pos, BlockState state) {
        super(CONTAINMENT_ENTITY.get(), pos, state, CONTAINMENT_MENU, MonumentalKind.CONTAINMENT_DOME_1TO1, 3);
    }

    public boolean visualSafe() { return visualSafe; }

    public void configureContainment(boolean prhr, boolean par, boolean catcher) {
        coreLoadingMode = false;
        prhrOn = prhr;
        parOn = par;
        catcherArmed = catcher;
        syncVisuals();
        setChanged();
    }

    public void configureCoreLoading(CoreLoadingPattern pat) {
        coreLoadingMode = true;
        pattern = pat;
        syncVisuals();
        setChanged();
    }

    public boolean runDrill(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { visualSafe = false; }

    @Override protected boolean experiment(ServerPlayer player) {
        boolean ok;
        if (!coreLoadingMode) {
            boolean hasKi = stack(0).is(KI_IODIDE_TABLET.get());
            var r = ContainmentSafetySimulator.evaluateContainment(new ContainmentInput(prhrOn, parOn, catcherArmed, hasKi, true));
            ok = r.passiveSafeContained();
            if (ok && player != null) {
                GuideProgress.observeUltimate(player, 3);
                if (monumentalScale) GuideProgress.observeMonumental1to1(player);
            }
        } else {
            var samp = sample(1);
            boolean hasGd = samp != null && ("gd157".equals(samp.primaryNuclideId()) || "sm149".equals(samp.primaryNuclideId()));
            var r = ContainmentSafetySimulator.evaluateCoreLoading(pattern, hasGd);
            ok = r.flattenedSafe();
            if (ok && player != null) {
                var sm = SampleContent.sample("sm149").get(SampleContent.COMPONENT.get());
                if (sm != null) GuideProgress.identified(player, sm.identify());
                GuideProgress.observeUltimate(player, 4);
            }
        }
        visualSafe = ok;
        syncVisuals();
        setChanged();
        return ok;
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> coreLoadingMode = !coreLoadingMode;
            case 1 -> {
                if (!coreLoadingMode) parOn = !parOn;
                else pattern = CoreLoadingPattern.values()[(pattern.ordinal() + 1) % 3];
            }
            case 2 -> {
                if (!coreLoadingMode) prhrOn = !prhrOn;
                else catcherArmed = !catcherArmed;
            }
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        var samp = sample(1);
        boolean hasGd = samp != null && ("gd157".equals(samp.primaryNuclideId()) || "sm149".equals(samp.primaryNuclideId()));
        return switch (i) {
            case 0 -> (coreLoadingMode ? 1 : 0) | (prhrOn ? 2 : 0) | (parOn ? 4 : 0) | (catcherArmed ? 8 : 0)
                    | (stack(0).is(KI_IODIDE_TABLET.get()) ? 16 : 0) | (hasGd ? 32 : 0);
            case 1 -> pattern.ordinal();
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putBoolean("Core", coreLoadingMode);
        tag.putBoolean("Prhr", prhrOn);
        tag.putBoolean("Par", parOn);
        tag.putBoolean("Catch", catcherArmed);
        tag.putInt("Pat", pattern.ordinal());
        tag.putBoolean("Vis", visualSafe);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        coreLoadingMode = tag.getBoolean("Core");
        prhrOn = !tag.contains("Prhr") || tag.getBoolean("Prhr");
        parOn = !tag.contains("Par") || tag.getBoolean("Par");
        catcherArmed = !tag.contains("Catch") || tag.getBoolean("Catch");
        pattern = CoreLoadingPattern.values()[Math.floorMod(tag.getInt("Pat"), 3)];
        visualSafe = tag.getBoolean("Vis");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Vis", visualSafe);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
