package com.nucleolab.isotope;

import com.nucleolab.field.Field;
import com.nucleolab.isotope.Isotopes.Stage;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.apps.SourceModel;
import com.nucleolab.physics.apps.SourceModel.Family;
import com.nucleolab.physics.apps.SourceModel.Isotope;
import com.nucleolab.physics.apps.SourceModel.Medium;
import com.nucleolab.physics.radiation.PointRadiationSource;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.radiation.RadiationEmitter;
import com.nucleolab.radiation.RadiationField;
import com.nucleolab.reactor.PoolReactorControllerBlockEntity;
import com.nucleolab.sample.NuclideSampleItem;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

import static com.nucleolab.isotope.Isotopes.*;

/** One inventory per physical station. The workpiece stays in the input
 * until the final paid tick. Removing it cancels work, not ownership. */
public final class SourceBench extends LabMachine implements RadiationEmitter {
    public enum Status {
        EMPTY, RUNNING, OUTPUT, HOLD, RIM, POOL, POWER, VERIFY, JACKET, JUNCTION, COUPLE,
        LOW, ONLINE, FULL, DETECTOR, UNLOADED, UNKNOWN, ZERO, CLEAR, READING, INVALID
    }

    private final Stage stage;
    private final SourcePower power;
    private int progress, signal;
    private boolean paused;
    private double carry;
    private UUID calibrated;
    private double zero;
    private SourceModel.Reading measurement;
    private Status status = Status.EMPTY;
    private int path;

    SourceBench(BlockPos pos, BlockState state) {
        super(TYPE.get(), pos, state, ((SourceStation) state.getBlock()).stage.layout);
        stage = ((SourceStation) state.getBlock()).stage;
        power = new SourcePower(this, stage == Stage.POWER);
    }

    public int signal() { return signal; }
    public IEnergyStorage energy() { return stage == Stage.GAUGE ? null : power; }

    private void update(int next) {
        if (next == signal) return;
        signal = next;
        setChanged();
        if (level instanceof ServerLevel server) {
            var block = getBlockState().getBlock();
            if (stage == Stage.GAUGE) server.updateNeighborsAt(worldPosition, block);
            server.updateNeighbourForOutputSignal(worldPosition, block);
        }
    }

    private int outlet() { return items.getSlots() - 1; }
    @Override protected void slotChanged(int index) {
        if (stage.production()) {
            if (index != outlet()) progress = 0;
            update(stack(outlet()).isEmpty() ? 0 : 15);
        }
        if (stage == Stage.GAUGE) {
            clearReference();
            update(0);
        }
        if (stage == Stage.POWER && stack(0).isEmpty()) update(0);
        status = Status.EMPTY;
    }

    private void clearReference() {
        if (calibrated != null) setChanged();
        calibrated = null;
        zero = 0;
        measurement = null;
        path = 0;
    }

    private Isotope ingredient() {
        var material = stack(0);
        var lot = SourceLot.read(material);
        if (stage == Stage.RETURN) return material.is(Field.NI62.get()) ? Isotope.NICKEL : Isotope.COBALT;
        if (lot != null) return lot.isotope();
        if (material.is(Field.NI63.get())) return Isotope.NICKEL;
        return sample(0) == null ? null : Isotope.find(sample(0).primaryNuclideId()).orElse(null);
    }

    private double fraction(long now) {
        var lot = SourceLot.read(stack(0));
        if (lot != null) return lot.remaining(now);
        if (sample(0) != null) return sample(0).remainingFraction();
        return stack(0).isEmpty() ? 0 : 1;
    }

    /** Use either side wall beside the controller. Keeping the top of the
     * controller clear is important when the exchanger covers its front. */
    private PoolReactorControllerBlockEntity pool(ServerLevel world) {
        var wall = worldPosition.below();
        if (!world.getBlockState(wall).is(com.nucleolab.reactor.ReactorContent.WALL.get())) return null;
        PoolReactorControllerBlockEntity match = null;
        for (var dir : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            var pos = wall.relative(dir);
            if (world.isLoaded(pos) && world.getBlockEntity(pos) instanceof PoolReactorControllerBlockEntity candidate
                    && candidate.front().getAxis() != dir.getAxis()) {
                if (match != null) return null;
                match = candidate;
            }
        }
        return match;
    }

    private Status eligible(ServerLevel world) {
        if (!stack(outlet()).isEmpty()) return Status.OUTPUT;
        if (paused) return Status.HOLD;
        if (stack(0).isEmpty()) return Status.EMPTY;
        if (!items.isItemValid(0, stack(0))) return Status.INVALID;
        if (stage == Stage.RETURN) {
            var reactor = pool(world);
            if (reactor == null) return Status.RIM;
            if (!reactor.state().inTeachingBand() || reactor.state().scramActive()
                    || !reactor.assembled()
                    || power.getEnergyStored() >= stage.cost && (progress == 0 || progress + 1 >= stage.duration)
                    && !reactor.inspect().valid()) return Status.POOL;
        } else {
            if (sample(0) != null && !sample(0).identified()) return Status.VERIFY;
            long now = world.getGameTime();
            if (sample(0) != null && (progress + 1 >= stage.duration || now - sample(0).lastUpdatedGameTime() >= 20)) {
                NuclideSampleItem.update(stack(0), now);
                setChanged();
            }
            if (fraction(now) < SourceModel.MINIMUM) return Status.LOW;
            if (stage == Stage.ASSAY) {
                if (!stack(1).is(JACKET.get())) return Status.JACKET;
            } else if (ingredient().family == Family.DIRECT) {
                if (!stack(1).is(JUNCTION.get())) return Status.JUNCTION;
            } else if (!stack(1).is(COUPLE.get())) return Status.COUPLE;
        }
        return power.getEnergyStored() >= stage.cost ? Status.RUNNING : Status.POWER;
    }

    private void produce(ServerLevel world) {
        status = eligible(world);
        if (status != Status.RUNNING) return;
        power.balance(-stage.cost);
        if (++progress < stage.duration) return;
        long now = world.getGameTime();
        var lot = SourceLot.read(stack(0));
        if (lot == null) lot = SourceLot.create(ingredient(), now, fraction(now));
        ItemStack product = switch (stage) {
            case RETURN -> lot.mark(RETURN.toStack());
            case ASSAY -> lot.mark(SEALED.toStack());
            case PRESS -> cell(lot);
            default -> throw new IllegalStateException("Not a production station");
        };
        for (int slot = 0; slot < outlet(); slot++) items.extractItem(slot, 1, false);
        items.setStackInSlot(outlet(), product);
        progress = 0;
        status = Status.OUTPUT;
    }

    private void generate(ServerLevel world) {
        var lot = SourceLot.read(stack(0));
        if (!module(stack(0))) {
            status = stack(0).isEmpty() ? Status.EMPTY : Status.INVALID;
            update(0);
            return;
        }
        double remaining = lot.remaining(world.getGameTime());
        if (remaining < SourceModel.MINIMUM) {
            status = Status.LOW;
            update(0);
            return;
        }
        var delivery = SourceModel.deliver(carry, lot.isotope().fe(remaining),
                power.getMaxEnergyStored() - power.getEnergyStored());
        if (carry != delivery.carry()) {
            carry = delivery.carry();
            setChanged();
        }
        power.balance(delivery.whole());
        status = power.getMaxEnergyStored() == power.getEnergyStored() ? Status.FULL : Status.ONLINE;
        update(Math.max(1, (int) Math.round(15 * remaining)));
    }

    private static Medium medium(BlockState s) {
        if (s.isAir()) return Medium.AIR;
        if (s.is(RadiationContent.LEAD.get()) || s.is(RadiationContent.CONCRETE.get())
                || s.is(RadiationContent.LEAD_GLASS.get())) return Medium.SHIELD;
        if (s.is(Blocks.IRON_BLOCK) || s.is(Blocks.COPPER_BLOCK) || s.is(Blocks.GOLD_BLOCK)) return Medium.METAL;
        if (s.is(Blocks.WATER) && s.getFluidState().isSource()) return Medium.WATER;
        if (s.is(Blocks.GLASS) || s.is(Blocks.TINTED_GLASS)) return Medium.GLASS;
        if (s.is(BlockTags.PLANKS) || s.is(BlockTags.LOGS)) return Medium.WOOD;
        if (s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(Blocks.COBBLESTONE)
                || s.is(Blocks.STONE_BRICKS)) return Medium.ROCK;
        return null;
    }

    /** Check all three blocks, including the head orientation, before reading
     * or accepting a new open-path reference. Never sample through missing chunks. */
    private Status gauge(ServerLevel world, boolean reference) {
        measurement = null;
        path = 0;
        var lot = SourceLot.read(stack(0));
        if (lot == null || !items.isItemValid(0, stack(0))) return Status.EMPTY;
        double f = lot.remaining(world.getGameTime());
        if (f < SourceModel.MINIMUM) return Status.LOW;
        var dir = getBlockState().getValue(SourceStation.FACE);
        var p = worldPosition.relative(dir, 3);
        for (int i = 1; i <= 3; i++) if (!world.isLoaded(worldPosition.relative(dir, i))) {
            clearReference();
            return Status.UNLOADED;
        }
        var detector = world.getBlockState(p);
        if (!detector.is(RECEIVER.get()) || detector.getValue(SourceStation.FACE) != dir.getOpposite()) {
            clearReference();
            return Status.DETECTOR;
        }
        var first = medium(world.getBlockState(worldPosition.relative(dir)));
        var second = medium(world.getBlockState(worldPosition.relative(dir, 2)));
        if (first == null || second == null) return Status.UNKNOWN;
        path = first.ordinal() + 16 * second.ordinal();
        if (reference) {
            if (path != 0) return Status.CLEAR;
            zero = f;
            calibrated = lot.id();
            setChanged();
        }
        if (!lot.id().equals(calibrated) || !(zero >= f && zero <= 1)) return path == 0 ? Status.ZERO : Status.CLEAR;
        measurement = SourceModel.measure(lot.isotope(), zero, f, first, second);
        return Status.READING;
    }

    private void scan(ServerLevel world, boolean reference) {
        status = gauge(world, reference);
        update(measurement == null ? 0 : measurement.signal());
    }

    /** Sample the live path again. Paper records are consumptive, inert
     * snapshots and cannot be reinserted as an isotope or a certificate. */
    void print(ServerPlayer player) {
        if (stage != Stage.GAUGE || !(level instanceof ServerLevel world) || isRemoved()
                || player.level() != level || !player.canInteractWithBlock(worldPosition, 0)
                || player.isSpectator() || !player.mayBuild() || !world.mayInteract(player, worldPosition)) return;
        var paper = player.getMainHandItem();
        if (!ItemStack.isSameItemSameComponents(paper, new ItemStack(Items.PAPER))) {
            player.displayClientMessage(text("blank"), true);
            return;
        }
        scan(world, false);
        var lot = SourceLot.read(stack(0));
        if (measurement == null || lot == null || path == 0) {
            player.displayClientMessage(text("need.reading"), true);
            return;
        }
        var record = new ItemStack(Items.PAPER);
        var first = Medium.values()[path % 16].name().toLowerCase(java.util.Locale.ROOT);
        var second = Medium.values()[path / 16].name().toLowerCase(java.util.Locale.ROOT);
        record.set(DataComponents.CUSTOM_NAME, text("report", lot.tag()));
        record.set(DataComponents.LORE, new ItemLore(java.util.List.<Component>of(
                text("batch", lot.tag(), lot.isotope().label()),
                text("gap", text("medium." + first), text("medium." + second)),
                Component.literal("I / I₀   " + measurement.counts() + " / " + measurement.reference()),
                Component.literal("T   " + (measurement.transmissionPermille() / 10.0) + "%"),
                text("redstone", signal), text("recorded", world.getGameTime()))));
        paper.shrink(1);
        player.getInventory().placeItemBackInInventory(record);
        award(player, "measure");
    }

    @Override protected boolean press(ServerPlayer player, int id) {
        if (stage.production()) {
            if (id != 0 && id != 1 || paused == (id == 0)) return false;
            paused = id == 0;
            return true;
        }
        if (stage == Stage.GAUGE && id == 2 && level instanceof ServerLevel world) {
            scan(world, true);
            return status == Status.READING;
        }
        return false;
    }

    @Override protected void tick(ServerLevel world) {
        boolean sampleTime = (world.getGameTime() + worldPosition.asLong()) % 5 == 0;
        if (stage == Stage.GAUGE) {
            if (sampleTime && (!stack(0).isEmpty() || signal != 0)) scan(world, false);
        } else if (stage == Stage.POWER) {
            generate(world);
            if (power.getEnergyStored() > 0) power.exchange(world);
        } else {
            if (sampleTime && !paused && !stack(0).isEmpty() && stack(outlet()).isEmpty()
                    && power.getEnergyStored() < stage.cost * stage.duration) power.exchange(world);
            produce(world);
        }
        // A player can see the state from the aisle. Only transitions
        // change the world state. Activity and FE need no per-tick packets.
        boolean live = status == Status.RUNNING || status == Status.OUTPUT || status == Status.READING
                || status == Status.ONLINE || status == Status.FULL;
        var state = getBlockState();
        var lamp = net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
        if (!isRemoved() && live != state.getValue(lamp))
            world.setBlock(worldPosition, state.setValue(lamp, live), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
    }

    @Override public Optional<PointRadiationSource> emission() {
        if (level == null) return Optional.empty();
        var emission = com.nucleolab.physics.radiation.DoseBreakdown.ZERO;
        // An unattended output and a queued input may both contain sources.
        for (int i = 0; i < items.getSlots(); i++) {
            var lot = SourceLot.read(stack(i));
            if (lot != null) emission = emission.plus(lot.isotope().external(lot.remaining(level.getGameTime())));
        }
        return emission.total() <= 0 ? Optional.empty() :
                Optional.of(new PointRadiationSource(RadiationField.center(worldPosition), emission));
    }

    @Override protected int reading(int index) {
        long now = level == null ? 0 : level.getGameTime();
        var source = stage.production() && !stack(outlet()).isEmpty() ? stack(outlet()) : stack(0);
        var lot = SourceLot.read(source);
        var kind = lot != null ? lot.isotope() : source.isEmpty() || sample(0) != null && !sample(0).identified()
                ? null : ingredient();
        return switch (index) {
            case 0 -> status.ordinal();
            case 1 -> progress;
            case 2 -> power.getEnergyStored();
            case 3 -> kind == null ? 0 : kind.ordinal() + 1;
            case 4 -> (int) Math.round(10000 * (kind == null ? 0 : lot == null ? fraction(now) : lot.remaining(now)));
            case 5 -> lot == null || status == Status.LOW ? 0 : (int) Math.round(10000 * kind.fe(lot.remaining(now)));
            case 6 -> signal;
            case 7 -> measurement == null ? 0 : measurement.counts();
            case 8 -> measurement == null ? 0 : measurement.reference();
            case 9 -> measurement == null ? 0 : measurement.transmissionPermille();
            case 10 -> paused ? 1 : 0;
            case 11 -> path;
            case 12 -> power.getMaxEnergyStored();
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("buffer", power.serializeNBT(registries));
        tag.putInt("work", progress);
        tag.putBoolean("hold", paused);
        tag.putDouble("carry", carry);
        if (calibrated != null) {
            tag.putUUID("calibrated", calibrated);
            tag.putDouble("reference", zero);
        }
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("buffer")) power.deserializeNBT(registries, tag.get("buffer"));
        progress = Math.clamp(tag.getInt("work"), 0, Math.max(0, stage.duration - 1));
        paused = tag.getBoolean("hold");
        carry = tag.getDouble("carry");
        if (!(carry >= 0 && carry < 1)) carry = 0;
        calibrated = tag.hasUUID("calibrated") ? tag.getUUID("calibrated") : null;
        zero = tag.getDouble("reference");
        signal = stage.production() && !stack(outlet()).isEmpty() ? 15 : 0;
    }
}
