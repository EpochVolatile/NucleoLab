package com.nucleolab.particle;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.particle.SyncCloudChamberPayload.Emission;
import com.nucleolab.physics.particle.CloudChamberTrackSolver;
import com.nucleolab.physics.particle.ParticleSpecies;
import com.nucleolab.radiation.RadiationField;
import com.nucleolab.sample.NuclideSampleItem;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.PacketDistributor;

import static com.nucleolab.physics.particle.ParticleSpecies.*;

public final class CloudChamberBlockEntity extends LabMachine {
    private boolean active, sky;
    private int halfTesla, lastSpecies, exposureTicks;
    private final int[] counts = new int[4];
    private SyncCloudChamberPayload latest;

    public CloudChamberBlockEntity(BlockPos pos, BlockState state) {
        super(ParticleContent.CHAMBER_ENTITY.get(), pos, state, ParticleContent.CHAMBER_MENU);
        latest = new SyncCloudChamberPayload(pos, false, 0, List.of());
    }

    public boolean active() { return active; }
    public double tesla() { return CloudChamberTrackSolver.field(halfTesla); }
    public int count(ParticleSpecies species) { return species == PROTON ? 0 : counts[species.ordinal()]; }
    public SyncCloudChamberPayload latest() { return latest; }

    private int coils(ServerLevel world) {
        int sum = 0;
        for (var dir : Direction.Plane.HORIZONTAL) {
            var pos = worldPosition.relative(dir);
            if (world.isLoaded(pos) && world.getBlockEntity(pos) instanceof ElectromagnetCoilBlock.Entity coil) {
                sum += coil.signedPower();
            }
        }
        return sum;
    }

    @Override protected void tick(ServerLevel world) {
        var base = world.getBlockState(worldPosition.below());
        boolean cold = base.is(Blocks.ICE) || base.is(Blocks.PACKED_ICE)
                || base.is(Blocks.BLUE_ICE) || base.is(Blocks.SNOW_BLOCK);
        int field = coils(world);
        boolean changed = active != cold || halfTesla != field;
        halfTesla = field;
        active = cold;
        if (changed) {
            lastSpecies = 0;
            publish(world, List.of());
        }
        if (!active) {
            exposureTicks = 0;
            return;
        }
        if (++exposureTicks % 12 != 0) return;
        sky = world.canSeeSky(worldPosition.above());
        var present = EnumSet.noneOf(ParticleSpecies.class);
        if (sample(0) != null) {
            NuclideSampleItem.update(stack(0), world.getGameTime());
            var source = sample(0);
            if (source.composition().getOrDefault(source.primaryNuclideId(), 0.0) >= 1) {
                switch (source.primaryNuclideId()) {
                    case "u238", "ra226" -> present.add(ALPHA);
                    case "sr90", "cs137" -> present.add(ELECTRON);
                    case "na22", "f18" -> present.add(POSITRON);
                }
            }
            setChanged();
        }
        for (var source : RadiationField.sources(world, RadiationField.center(worldPosition), 6)) {
            var channels = source.strength();
            if (channels.alpha() > 0) present.add(ALPHA);
            if (channels.beta() > 0) present.add(ELECTRON);
            // A neutral photon can leave a visible secondary electron, never a photon trail.
            if (channels.gamma() > 0 && exposureTicks % 72 == 0) present.add(ELECTRON);
        }
        if (exposureTicks % (sky ? 48 : 576) == 0) present.add(COSMIC_MUON);
        var batch = new ArrayList<Emission>();
        for (var species : present) {
            if (counts[species.ordinal()] < Integer.MAX_VALUE) counts[species.ordinal()]++;
            batch.add(new Emission(species, world.random.nextInt()));
        }
        if (batch.isEmpty()) {
            latest = new SyncCloudChamberPayload(worldPosition, active, field, List.of());
            return;
        }
        lastSpecies = batch.getLast().species().ordinal() + 1;
        publish(world, batch);
        setChanged();
        for (var player : world.players()) {
            if (!player.isSpectator() && worldPosition.closerToCenterThan(player.position(), 5)
                    && player.pick(5, 0, false) instanceof BlockHitResult hit
                    && hit.getBlockPos().equals(worldPosition) && hit.getDirection() == Direction.UP) observe(player);
        }
    }

    private void publish(ServerLevel level, List<Emission> batch) {
        latest = new SyncCloudChamberPayload(worldPosition, active, halfTesla, batch);
        PacketDistributor.sendToPlayersNear(level, null, worldPosition.getX() + .5, worldPosition.getY() + .5,
                worldPosition.getZ() + .5, 32, latest);
    }

    @Override protected void observe(ServerPlayer player) {
        for (var event : latest.emissions()) {
            GuideProgress.observeParticle(player,event.species(),latest.halfTesla());
            if(!com.nucleolab.team.Access.view(player,this))continue;
            com.nucleolab.museum.Archive.observe(player,com.nucleolab.museum.Piece.CLOUD,"cloud",tesla(),latest.emissions().size(),event.species().ordinal());
            var species=event.species();
            if(species==COSMIC_MUON || species==ELECTRON)
                com.nucleolab.museum.Archive.particle(player,species==COSMIC_MUON?com.nucleolab.physics.collider.StandardModelParticle.MUON:com.nucleolab.physics.collider.StandardModelParticle.ELECTRON,
                        "track",tesla(),species.kineticEnergyMeV);
        }
    }

    @Override protected int reading(int index) {
        return switch (index) {
            case 0 -> active ? 1 : 0;
            case 1 -> halfTesla;
            case 2 -> sky ? 1 : 0;
            case 7 -> lastSpecies;
            default -> counts[index - 3];
        };
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        for (int i = 0; i < counts.length; i++) counts[i] = tag.getInt(ParticleSpecies.values()[i].id());
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        for (int i = 0; i < counts.length; i++) tag.putInt(ParticleSpecies.values()[i].id(), counts[i]);
    }
}
