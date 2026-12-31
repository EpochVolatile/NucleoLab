package com.nucleolab.machine;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Each old resource location must still select its own geometry and bind all the materials
 * actually used by that profile, even when the model isn't visited during a client session. */
final class FieldProfileTest {
    @Test void shellProfilesResolveAllPaintsWithoutEagerFaceArrays() throws IOException {
        var root = Path.of(System.getProperty("nucleolab.projectRoot", "."),
                "src/generated/resources/assets/nucleolab/models/rim");
        assertFalse(FieldMeshes.PROFILES.isEmpty());
        for (var entry : FieldMeshes.PROFILES.entrySet()) {
            var id = entry.getKey();
            var model = JsonParser.parseString(Files.readString(root.resolve(id + ".json"))).getAsJsonObject();
            assertEquals("nucleolab:field", model.get("loader").getAsString(), id);
            assertEquals(id, model.get("profile").getAsString(), id);
            assertFalse(model.has("elements"), id);
            var materials = model.getAsJsonObject("textures");
            assertTrue(materials.has("particle"), id);
            for (var strip : entry.getValue())
                assertEquals("nucleolab:block/" + strip.surface(), materials.get(strip.surface()).getAsString(), id);
        }
    }
}
