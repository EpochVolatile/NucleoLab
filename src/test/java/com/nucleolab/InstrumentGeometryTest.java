package com.nucleolab;

import com.google.gson.JsonParser;
import com.nucleolab.machine.InstrumentGeometry;
import com.nucleolab.machine.InstrumentLayout;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InstrumentGeometryTest {
    @Test void contactPartsFollowTheShippedModels() throws Exception {
        var root = Path.of(System.getProperty("nucleolab.projectRoot"),
                "src/generated/resources/assets/nucleolab/models/block");
        int count = 0;
        try (var files = Files.list(root)) {
            for (var path : files.filter(p -> p.toString().endsWith(".json")).toList()) {
                var id = path.getFileName().toString().replace(".json","");
                var model = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                var parent = model.has("parent") ? model.get("parent").getAsString() : "";
                String profile;
                if (parent.startsWith("nucleolab:instrument/")) {
                    profile = parent.substring(parent.lastIndexOf('/')+1);
                    model = JsonParser.parseString(Files.readString(root.resolveSibling("instrument").resolve(profile+".json"))).getAsJsonObject();
                } else if (id.equals("cloud_chamber") || id.equals("spent_fuel_rack")) {
                    profile = id;
                } else continue;
                assertEquals(id, profile, "Dedicated geometry for " + id);
                var parts = model.getAsJsonArray("elements");
                assertTrue(parts.size() > 0, "Empty model for " + id);
                int[] expected = new int[16 * 16 * 16];
                int[] actual = new int[16 * 16 * 16];
                int[] tiltedExpected = {0}, tiltedActual = {0};
                InstrumentGeometry.describe(profile, (x, y, z, u, v, w, finish, tilt) -> {
                    if (tilt != 0 || !isInt(x) || !isInt(y) || !isInt(z) || !isInt(u) || !isInt(v) || !isInt(w)
                            || x < 0 || y < 0 || z < 0 || u > 16 || v > 16 || w > 16) {
                        if (tilt != 0) tiltedExpected[0]++;
                        return;
                    }
                    fill(expected, Math.round(x), Math.round(y), Math.round(z), Math.round(u), Math.round(v), Math.round(w));
                });
                for (int i = 0; i < parts.size(); i++) {
                    var part = parts.get(i).getAsJsonObject();
                    if (part.has("rotation")) { tiltedActual[0]++; continue; }
                    var from = part.getAsJsonArray("from");
                    var to = part.getAsJsonArray("to");
                    float x = from.get(0).getAsFloat(), y = from.get(1).getAsFloat(), z = from.get(2).getAsFloat();
                    float u = to.get(0).getAsFloat(), v = to.get(1).getAsFloat(), w = to.get(2).getAsFloat();
                    if (isInt(x) && isInt(y) && isInt(z) && isInt(u) && isInt(v) && isInt(w)
                            && x >= 0 && y >= 0 && z >= 0 && u <= 16 && v <= 16 && w <= 16) {
                        fill(actual, Math.round(x), Math.round(y), Math.round(z), Math.round(u), Math.round(v), Math.round(w));
                    }
                }
                assertArrayEquals(expected, actual, "Voxel silhouette mismatch for " + id);
                assertEquals(tiltedExpected[0], tiltedActual[0], "Tilted element count mismatch for " + id);
                count++;
            }
        }
        assertTrue(count >= 103, "Missing instrument models");
    }

    @Test void assembledCellsUseTheirLocalModelCoordinates() throws Exception {
        var root = Path.of(System.getProperty("nucleolab.projectRoot"),
                "src/generated/resources/assets/nucleolab/models/instrument/cell");
        var machines = InstrumentLayout.sections().values().stream().map(cell -> cell.id).distinct().toList();
        assertTrue(machines.size() >= 82);
        for (var id : machines) {
            for (var cell : InstrumentLayout.of(id).values()) {
                var parts = JsonParser.parseString(Files.readString(root.resolve(cell.key()+".json")))
                        .getAsJsonObject().getAsJsonArray("elements");
                assertTrue(parts.size() > 0, "Empty cell model for " + cell.key());
                int[] expected = new int[16 * 16 * 16];
                int[] actual = new int[16 * 16 * 16];
                cell.describe((x, y, z, u, v, w, finish, tilt) -> {
                    assertTrue(0 <= x && x < u && u <= 16 && 0 <= y && y < v && v <= 16
                            && 0 <= z && z < w && w <= 16, cell.key());
                    if (isInt(x) && isInt(y) && isInt(z) && isInt(u) && isInt(v) && isInt(w))
                        fill(expected, Math.round(x), Math.round(y), Math.round(z), Math.round(u), Math.round(v), Math.round(w));
                });
                for (int i = 0; i < parts.size(); i++) {
                    var part = parts.get(i).getAsJsonObject();
                    assertFalse(part.has("rotation"), cell.key());
                    var from = part.getAsJsonArray("from");
                    var to = part.getAsJsonArray("to");
                    float x = from.get(0).getAsFloat(), y = from.get(1).getAsFloat(), z = from.get(2).getAsFloat();
                    float u = to.get(0).getAsFloat(), v = to.get(1).getAsFloat(), w = to.get(2).getAsFloat();
                    assertTrue(0 <= x && x < u && u <= 16 && 0 <= y && y < v && v <= 16
                            && 0 <= z && z < w && w <= 16, cell.key());
                    if (isInt(x) && isInt(y) && isInt(z) && isInt(u) && isInt(v) && isInt(w))
                        fill(actual, Math.round(x), Math.round(y), Math.round(z), Math.round(u), Math.round(v), Math.round(w));
                }
                assertArrayEquals(expected, actual, "Cell voxel silhouette mismatch for " + cell.key());
            }
        }
    }

    private static boolean isInt(float v) { return Math.abs(v - Math.round(v)) < 1e-4f; }

    private static void fill(int[] grid, int x0, int y0, int z0, int x1, int y1, int z1) {
        for (int x = x0; x < x1; x++)
            for (int y = y0; y < y1; y++)
                for (int z = z0; z < z1; z++)
                    grid[(y << 8) | (z << 4) | x] = 1;
    }
}
