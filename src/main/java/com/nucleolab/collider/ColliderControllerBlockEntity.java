package com.nucleolab.collider;

import com.nucleolab.LabSounds;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.PoweredMachine;
import com.nucleolab.physics.collider.ColliderSimulator;
import com.nucleolab.physics.collider.DetectorEvent;
import com.nucleolab.physics.collider.EnergyTier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class ColliderControllerBlockEntity extends PoweredMachine {
    public static final int FIRE = 6, IDENTIFY = 7;
    public static final int FLIGHT_TICKS = 16;
    public static final int EMPTY = 0, FIRING = 1, PENDING = 2, CORRECT = 3, WRONG = 4;
    private final int[] counts = new int[EnergyTier.ALL.size()];
    private EnergyTier tier = EnergyTier.FLAVOUR;
    private DetectorEvent event;
    private int answer = -1;
    private long seed;
    private long firedAt = -1;
    private boolean assembled;

    ColliderControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ColliderContent.ENTITY.get(), pos, state, ColliderContent.MENU);
    }

    public Direction front() { return getBlockState().getValue(ColliderControllerBlock.FACING); }
    public BlockPos center() { return worldPosition.relative(front().getOpposite()); }
    public long firedAt() { return firedAt; }
    public DetectorEvent event() { return event; }
    public EnergyTier tier() { return tier; }

    public boolean inspect() {
        assembled = level instanceof ServerLevel world && ColliderStructure.assembled(world, worldPosition, front());
        return assembled;
    }

    public int shotCost() { return com.nucleolab.expedition.Polar.cost(this,tier.costFe); }

    public int phase() {
        if (event == null) return EMPTY;
        if (answer >= 0) return event.correct(answer) ? CORRECT : WRONG;
        return level != null && level.getGameTime() - firedAt < FLIGHT_TICKS ? FIRING : PENDING;
    }

    @Override protected void work(ServerLevel world) {
        if (phase() == FIRING || world.getGameTime() % 5 == 0) inspect();
        if (!assembled && phase() == FIRING) {
            event = null;
            firedAt = -1;
            notifyViewers(world);
        }
    }

    private void notifyViewers(ServerLevel world) {
        setChanged();
        world.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        if (button < 0 || phase() == FIRING || !inspect()) return false;
        if (button < FIRE) {
            var requested = EnergyTier.ALL.get(button);
            if (requested == tier) return false;
            tier = requested;
            event = null;
            answer = -1;
            return true;
        }
        if (button == FIRE) {
            if (!spend(shotCost())) return false;
            LabSounds.play(this, LabSounds.BEAM);
            var world = player.serverLevel();
            if (seed == 0) seed = world.random.nextLong() | 1L;
            int index = tier.ordinal();
            if (counts[index] == Integer.MAX_VALUE) counts[index] = 0;
            event = ColliderSimulator.collide(tier, seed, counts[index]++);
            answer = -1;
            firedAt = world.getGameTime();
            notifyViewers(world);
            return true;
        }
        if (button < IDENTIFY || button >= IDENTIFY + 3 || phase() != PENDING) return false;
        answer = button - IDENTIFY;
        GuideProgress.reconstructed(player, event, answer);
        return true;
    }

    /** Send observables and candidates. Reveal the correct slot only after the first answer. */
    @Override protected int reading(int i) {
        int phase = phase();
        if (i == 0) return tier.ordinal();
        if (i == 1) return input().getEnergyStored();
        if (i == 2) return assembled ? 1 : 0;
        if (i == 3) return phase;
        if (i == 4) return counts[tier.ordinal()];
        if (i == 17) return shotCost();
        if (event == null || phase == FIRING) return 0;
        var o = event.observation();
        return switch (i) {
            case 5, 6, 7 -> event.choices().get(i - 5).ordinal();
            case 8 -> answer;
            case 9 -> answer < 0 ? -1 : event.choices().indexOf(event.target());
            case 10 -> o.pattern().ordinal();
            case 11 -> o.tag().ordinal();
            case 12 -> o.angleDeg();
            case 13 -> (int) Math.round(o.energyGeV() * 1e6);
            case 14 -> (int) Math.round(o.missingEtGeV() * 1e6);
            case 15 -> (int) Math.round(o.invariantMassGeV() * 1e6);
            default -> (int) Math.round(o.transverseMassGeV() * 1e6);
        };
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        var tag = new CompoundTag();
        tag.putLong("fired", firedAt);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putLong("fired", firedAt);
        tag.putLong("seed", seed);
        tag.putIntArray("shots", counts);
        tag.putInt("tier", tier.ordinal());
        tag.putBoolean("event", event != null);
        tag.putInt("answer", answer);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        firedAt = tag.contains("fired") ? tag.getLong("fired") : -1;
        if (!tag.contains("shots")) return;
        seed = tag.getLong("seed");
        var saved = tag.getIntArray("shots");
        for (int i = 0; i < counts.length; i++) counts[i] = i < saved.length ? Math.max(0, saved[i]) : 0;
        tier = EnergyTier.ALL.get(Math.clamp(tag.getInt("tier"), 0, counts.length - 1));
        answer = Math.clamp(tag.getInt("answer"), -1, 2);
        int number = counts[tier.ordinal()];
        event = tag.getBoolean("event") && number > 0 ? ColliderSimulator.collide(tier, seed, number - 1) : null;
    }
}
