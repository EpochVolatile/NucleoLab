package com.nucleolab.particle;

import com.nucleolab.NucleoLab;
import com.nucleolab.physics.particle.CloudChamberTrackSolver;
import com.nucleolab.physics.particle.ParticleSpecies;
import com.nucleolab.physics.particle.ParticleTrack;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.Event;

/** A source and deterministic seed replace the list of points on the wire. */
public record SyncCloudChamberPayload(BlockPos pos, boolean active, int halfTesla, List<Emission> emissions)
        implements CustomPacketPayload {
    public record Emission(ParticleSpecies species, int seed) {
        static final StreamCodec<ByteBuf, Emission> CODEC = StreamCodec.composite(
                ByteBufCodecs.idMapper(i -> ParticleSpecies.values()[i], ParticleSpecies::ordinal), Emission::species,
                ByteBufCodecs.INT, Emission::seed, Emission::new);
    }

    public static final Type<SyncCloudChamberPayload> TYPE = new Type<>(NucleoLab.id("cloud_tracks"));
    public static final StreamCodec<ByteBuf, SyncCloudChamberPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SyncCloudChamberPayload::pos,
            ByteBufCodecs.BOOL, SyncCloudChamberPayload::active,
            ByteBufCodecs.INT, SyncCloudChamberPayload::halfTesla,
            Emission.CODEC.apply(ByteBufCodecs.list(4)), SyncCloudChamberPayload::emissions, SyncCloudChamberPayload::new);

    public SyncCloudChamberPayload {
        emissions = List.copyOf(emissions);
    }

    @Override public Type<SyncCloudChamberPayload> type() { return TYPE; }

    public List<ParticleTrack> tracks() {
        return emissions.stream().map(emission -> CloudChamberTrackSolver.trace(emission.species(),
                CloudChamberTrackSolver.field(halfTesla), emission.seed())).toList();
    }

    public static final class Received extends Event {
        public final SyncCloudChamberPayload batch;
        public Received(SyncCloudChamberPayload batch) { this.batch = batch; }
    }
}
