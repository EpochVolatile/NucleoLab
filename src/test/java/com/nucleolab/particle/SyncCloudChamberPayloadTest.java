package com.nucleolab.particle;

import com.nucleolab.physics.particle.ParticleSpecies;
import io.netty.buffer.Unpooled;
import java.util.List;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import static com.nucleolab.particle.SyncCloudChamberPayload.*;
import static org.junit.jupiter.api.Assertions.*;

class SyncCloudChamberPayloadTest {
    @Test void batchReconstructsIdenticalTracksFromSeedsOnTheClient() {
        var batch = new SyncCloudChamberPayload(new BlockPos(-44, 64, 30), true, -1, List.of(
                new Emission(ParticleSpecies.ELECTRON, 50), new Emission(ParticleSpecies.POSITRON, -56789),
                new Emission(ParticleSpecies.ALPHA, 900), new Emission(ParticleSpecies.COSMIC_MUON, 246)));
        var buffer = Unpooled.buffer();
        try {
            CODEC.encode(buffer, batch);
            assertTrue(buffer.readableBytes() < 40, "Sending points instead of seeds");
            var read = CODEC.decode(buffer);
            assertEquals(batch, read);
            assertFalse(buffer.isReadable());
            assertEquals(batch.tracks(), read.tracks());
        } finally {
            buffer.release();
        }
    }
}
