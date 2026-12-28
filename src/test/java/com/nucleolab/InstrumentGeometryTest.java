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
                var index = new AtomicInteger();
                InstrumentGeometry.describe(profile,(x,y,z,u,v,w,finish,tilt) -> {
                    var part = parts.get(index.getAndIncrement()).getAsJsonObject();
                    var from = part.getAsJsonArray("from");
                    var to = part.getAsJsonArray("to");
                    assertArrayEquals(new float[]{x,y,z,u,v,w},new float[]{
                            from.get(0).getAsFloat(),from.get(1).getAsFloat(),from.get(2).getAsFloat(),
                            to.get(0).getAsFloat(),to.get(1).getAsFloat(),to.get(2).getAsFloat()},id);
                    if (tilt != 0) {
                        var rotation = part.getAsJsonObject("rotation");
                        assertEquals("x",rotation.get("axis").getAsString());
                        assertEquals(tilt,rotation.get("angle").getAsFloat());
                        assertEquals((z+w)/2,rotation.getAsJsonArray("origin").get(2).getAsFloat());
                    } else assertFalse(part.has("rotation"),id);
                });
                assertEquals(parts.size(),index.get(),id);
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
                var index = new AtomicInteger();
                cell.describe((x,y,z,u,v,w,finish,tilt) -> {
                    assertTrue(0 <= x && x < u && u <= 16 && 0 <= y && y < v && v <= 16
                            && 0 <= z && z < w && w <= 16,cell.key());
                    var part = parts.get(index.getAndIncrement()).getAsJsonObject();
                    var from = part.getAsJsonArray("from");
                    var to = part.getAsJsonArray("to");
                    assertArrayEquals(new float[]{x,y,z,u,v,w}, new float[]{
                            from.get(0).getAsFloat(),from.get(1).getAsFloat(),from.get(2).getAsFloat(),
                            to.get(0).getAsFloat(),to.get(1).getAsFloat(),to.get(2).getAsFloat()},cell.key());
                    assertFalse(part.has("rotation"));
                });
                assertEquals(parts.size(),index.get(),cell.key());
            }
        }
    }
}
