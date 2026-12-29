package com.nucleolab.fusionlab;

import com.nucleolab.fusion.FusionContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.fusionlab.CraftTestbedSimulator;
import com.nucleolab.physics.fusionlab.CraftTestbedSimulator.CraftTestResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.fusionlab.FusionLabContent.*;

/**
 * Controller for the 1:1 15x9x13 CRAFT (夸父) Fusion Engineering Research Platform.
 * Deliberately NOT a plasma-firing reactor (zero fusion plasma radiation): scans the engineering
 * hall behind the controller for the three qualification testbeds (Superconducting Magnet Quench Bay,
 * Tungsten Divertor High-Heat-Flux Stand, and Lithium Tritium-Breeding Blanket Rig) and evaluates
 * engineering readiness via CraftTestbedSimulator.
 */
public final class CraftPlatformControllerBlockEntity extends FusionConsole {
    public record ScanResult(boolean hasMagnetBay, boolean hasCryo, boolean hasDivertorBay,
                             int tungstenTiles, boolean hasBlanketRig, int blanketModules,
                             BlockPos magnetPos, BlockPos divertorPos, BlockPos blanketPos) {
        public boolean allBaysPresent() {
            return hasMagnetBay && hasDivertorBay && hasBlanketRig;
        }
    }

    private ScanResult scan = new ScanResult(false, false, false, 0, false, 0,
            BlockPos.ZERO, BlockPos.ZERO, BlockPos.ZERO);
    private int testCurrentKA = 52;
    private int heatFluxMWm2 = 15;
    private int coolantFlowDeci = 12; // 1.2x flow
    private boolean testingActive = true;
    private CraftTestResult result = new CraftTestResult(0, false, 0, 350, false, 0, false);

    // Client visual state
    private boolean visualActive;
    private BlockPos visualMagnetOff = BlockPos.ZERO;
    private BlockPos visualDivertorOff = BlockPos.ZERO;
    private BlockPos visualBlanketOff = BlockPos.ZERO;

    CraftPlatformControllerBlockEntity(BlockPos pos, BlockState block) {
        super(CRAFT_ENTITY.get(), pos, block, CRAFT_MENU);
    }

    public Direction front() { return getBlockState().getValue(CraftPlatformControllerBlock.FACING); }
    public ScanResult scanResult() { return scan; }
    public CraftTestResult result() { return result; }
    public boolean visualActive() { return visualActive; }
    public BlockPos visualMagnetOff() { return visualMagnetOff; }
    public BlockPos visualDivertorOff() { return visualDivertorOff; }
    public BlockPos visualBlanketOff() { return visualBlanketOff; }

    public ScanResult inspect() {
        if (!(level instanceof ServerLevel world)) return scan;
        var site = inspectSite(world, worldPosition);
        partial=site==null && com.nucleolab.server.LoadedArea.missing(world,
                worldPosition.relative(front().getClockWise(),7),
                worldPosition.relative(front().getCounterClockWise(),7).relative(front().getOpposite(),12))!=null;
        if(standby())return scan;
        if (site != null && !site.ready() && testingActive) {
            testingActive = false;
            setChanged();
        }
        Direction back = front().getOpposite();
        Direction right = front().getCounterClockWise();
        boolean hasMag = false, hasCryo = false, hasDiv = false, hasBlk = false;
        int tungsten = 0, blankets = 0;
        BlockPos magPos = BlockPos.ZERO, divPos = BlockPos.ZERO, blkPos = BlockPos.ZERO;

        // Scan 15 wide x 9 tall x 13 deep hall directly behind the controller
        for (int ly = -1; ly <= 7; ly++) {
            for (int lz = 0; lz <= (site!=null && site.scale!=null?22:13); lz++) {
                for (int lx = -7; lx <= 7; lx++) {
                    BlockPos pos = worldPosition.relative(right, lx).relative(back, lz).above(ly);
                    if (!world.isLoaded(pos)) continue;
                    BlockState st = world.getBlockState(pos);
                    if (st.is(MAGNET_QUENCH_BAY.get())) { hasMag = true; if (magPos.equals(BlockPos.ZERO)) magPos = pos; }
                    else if (st.is(CRYO_PLANT.get())) hasCryo = true;
                    else if (st.is(DIVERTOR_HEAT_TESTBED.get())) { hasDiv = true; if (divPos.equals(BlockPos.ZERO)) divPos = pos; }
                    else if (st.is(TUNGSTEN_DIVERTOR.get())) tungsten++;
                    else if (st.is(BLANKET_BREEDING_RIG.get())) { hasBlk = true; if (blkPos.equals(BlockPos.ZERO)) blkPos = pos; }
                    else if (st.is(FusionContent.BLANKET.get())) blankets++;
                }
            }
        }
        scan = new ScanResult(hasMag, hasCryo, hasDiv, tungsten, hasBlk, blankets, magPos, divPos, blkPos);
        evaluate();
        return scan;
    }

    public CraftTestResult configureAndEvaluate(int currentKA, int fluxMWm2, double flow, boolean active) {
        this.testCurrentKA = Math.clamp(currentKA, 10, 80);
        this.heatFluxMWm2 = Math.clamp(fluxMWm2, 2, 28);
        this.coolantFlowDeci = Math.clamp((int) Math.round(flow * 10.0), 4, 20);
        this.testingActive = active;
        inspect();
        syncVisuals(true);
        setChanged();
        return result;
    }

    private void evaluate() {
        if (!testingActive) {
            result = new CraftTestResult(0, false, 0, 350, false, 0, false);
            return;
        }
        double effectiveCurrent = scan.hasMagnetBay() ? testCurrentKA : 0.0;
        double effectiveFlux = (scan.hasDivertorBay() && scan.tungstenTiles() >= 2) ? heatFluxMWm2 : 0.0;
        int effectiveModules = scan.hasBlanketRig() ? scan.blanketModules() : 0;
        result = CraftTestbedSimulator.evaluate(effectiveCurrent, scan.hasCryo(),
                effectiveFlux, coolantFlowDeci / 10.0, effectiveModules);
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> testCurrentKA = Math.clamp(testCurrentKA - 4, 10, 80);
            case 1 -> testCurrentKA = Math.clamp(testCurrentKA + 4, 10, 80);
            case 2 -> heatFluxMWm2 = Math.clamp(heatFluxMWm2 - 2, 2, 28);
            case 3 -> heatFluxMWm2 = Math.clamp(heatFluxMWm2 + 2, 2, 28);
            case 4 -> coolantFlowDeci = Math.clamp(coolantFlowDeci - 2, 4, 20);
            case 5 -> coolantFlowDeci = Math.clamp(coolantFlowDeci + 2, 4, 20);
            case 6 -> {
                inspect();
                if (standby() || installation() != null && !installation().ready()) return false;
                testingActive = !testingActive;
            }
            default -> { return false; }
        }
        inspect();
        syncVisuals(true);
        setChanged();
        return true;
    }

    @Override protected void tick(ServerLevel world) {
        if (surveyDue(world)) {
            inspect();
            if(standby())return;
            syncVisuals(false);
        }
    }

    private void syncVisuals(boolean force) {
        if (!(level instanceof ServerLevel world)) return;
        BlockPos mOff = scan.magnetPos().equals(BlockPos.ZERO) ? BlockPos.ZERO : scan.magnetPos().subtract(worldPosition);
        BlockPos dOff = scan.divertorPos().equals(BlockPos.ZERO) ? BlockPos.ZERO : scan.divertorPos().subtract(worldPosition);
        BlockPos bOff = scan.blanketPos().equals(BlockPos.ZERO) ? BlockPos.ZERO : scan.blanketPos().subtract(worldPosition);
        boolean active = testingActive && scan.allBaysPresent();
        if (force || active != visualActive || !mOff.equals(visualMagnetOff)
                || !dOff.equals(visualDivertorOff) || !bOff.equals(visualBlanketOff)) {
            visualActive = active;
            visualMagnetOff = mOff;
            visualDivertorOff = dOff;
            visualBlanketOff = bOff;
            world.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override protected void observe(ServerPlayer player) {
        GuideProgress.observeCraftPlatform(player, this);
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> testingActive ? 1 : 0;
            case 1 -> testCurrentKA;
            case 2 -> heatFluxMWm2;
            case 3 -> coolantFlowDeci;
            case 4 -> (int) Math.round(result.magnetQuenchMarginPercent() * 10.0);
            case 5 -> result.magnetQualified() ? 1 : 0;
            case 6 -> (int) Math.round(result.divertorPeakTempK());
            case 7 -> result.divertorQualified() ? 1 : 0;
            case 8 -> (int) Math.round(result.tritiumBreedingRatio() * 100.0);
            case 9 -> result.blanketQualified() ? 1 : 0;
            case 10 -> result.allQualified() ? 1 : 0;
            case 11 -> (scan.hasMagnetBay() ? 1 : 0) | (scan.hasCryo() ? 2 : 0)
                    | (scan.hasDivertorBay() ? 4 : 0) | (scan.hasBlanketRig() ? 8 : 0);
            case 12 -> scan.blanketModules();
            default -> scan.tungstenTiles();
        };
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        var tag = new CompoundTag();
        tag.putBoolean("act", visualActive);
        tag.putLong("m", visualMagnetOff.asLong());
        tag.putLong("d", visualDivertorOff.asLong());
        tag.putLong("b", visualBlanketOff.asLong());
        return tag;
    }

    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider lookup) {
        visualActive = tag.getBoolean("act");
        visualMagnetOff = BlockPos.of(tag.getLong("m"));
        visualDivertorOff = BlockPos.of(tag.getLong("d"));
        visualBlanketOff = BlockPos.of(tag.getLong("b"));
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putInt("cur", testCurrentKA);
        tag.putInt("flux", heatFluxMWm2);
        tag.putInt("flow", coolantFlowDeci);
        tag.putBoolean("act", testingActive);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        testCurrentKA = tag.contains("cur") ? tag.getInt("cur") : 52;
        heatFluxMWm2 = tag.contains("flux") ? tag.getInt("flux") : 15;
        coolantFlowDeci = tag.contains("flow") ? tag.getInt("flow") : 12;
        testingActive = !tag.contains("act") || tag.getBoolean("act");
    }
}
