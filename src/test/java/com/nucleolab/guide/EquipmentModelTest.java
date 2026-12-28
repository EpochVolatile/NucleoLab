package com.nucleolab.guide;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class EquipmentModelTest {
    private static final Path MODELS = Path.of(System.getProperty("nucleolab.projectRoot","."),
            "src/generated/resources/assets/nucleolab/models/block");
    private static final List<String> PARTS = List.of(
            "ams_magnet_yoke", "muon_storage_magnet", "superconducting_bending_magnet",
            "copper_tf_coil", "fusion_toroidal_coil", "hts_rebco_coil", "superconducting_coil",
            "detector_chamber", "magnet_quench_bay", "pet_lyso_detector_ring", "superconducting_mri_bore",
            "tungsten_divertor_block", "tritium_blanket", "heps_nano", "heps_diffraction",
            "breeding_chamber", "isl_wellhead", "injection_well");

    private record Box(double x,double y,double z,double u,double v,double w) {
        Box(JsonArray from, JsonArray to) {
            this(from.get(0).getAsDouble(),from.get(1).getAsDouble(),from.get(2).getAsDouble(),
                    to.get(0).getAsDouble(),to.get(1).getAsDouble(),to.get(2).getAsDouble());
        }
        boolean touches(Box other) {
            double dx=Math.min(u,other.u)-Math.max(x,other.x);
            double dy=Math.min(v,other.v)-Math.max(y,other.y);
            double dz=Math.min(w,other.w)-Math.max(z,other.z);
            return dx>=0 && dy>=0 && dz>=0 && (dx*dy>0 || dy*dz>0 || dx*dz>0);
        }
    }

    @Test void partsHaveDistinctSolidVolumesAndConnectedFittings() throws IOException {
        // Compare occupied quarter-pixels so recolouring or splitting a box cannot fake a new shape.
        Map<BitSet,String> shapes=new HashMap<>();
        for(String id:PARTS) {
            var boxes=new ArrayList<Box>();
            var occupied=new BitSet();
            var model=JsonParser.parseString(Files.readString(MODELS.resolve(id+".json"))).getAsJsonObject();
            for(var element:model.getAsJsonArray("elements")) {
                var e=element.getAsJsonObject();
                var b=new Box(e.getAsJsonArray("from"), e.getAsJsonArray("to"));
                assertTrue(b.x>=0 && b.y>=0 && b.z>=0 && b.u<=16 && b.v<=32 && b.w<=16
                        && b.x<b.u && b.y<b.v && b.z<b.w,id+" "+b);
                boxes.add(b);
                for(int y=(int)(4*b.y); y<4*b.v; y++) for(int z=(int)(4*b.z); z<4*b.w; z++) {
                    int base=(y*64+z)*64, start=base+(int)(4*b.x), end=base+(int)(4*b.u);
                    int next=occupied.nextSetBit(start);
                    if(next>=0 && next<end) fail(id+" overlapping parts at "+b);
                    occupied.set(start,end);
                }
                if (b.v>16) for(String side:List.of("north","east","south","west")) {
                    var uv=e.getAsJsonObject("faces").getAsJsonObject(side).getAsJsonArray("uv");
                    assertNotNull(uv,id+" implicit vertical UV outside sprite");
                    for(var t:uv) assertTrue(t.getAsDouble()>=0 && t.getAsDouble()<=16,id+" UV "+t);
                }
            }
            assertNull(shapes.put(occupied,id),id+" duplicates another solid");
            var joined=new ArrayList<Box>();
            joined.add(boxes.removeFirst());
            for(int i=0;i<joined.size();i++) {
                Box anchor=joined.get(i);
                for(var it=boxes.iterator();it.hasNext();) {
                    Box next=it.next();
                    if(anchor.touches(next)){joined.add(next);it.remove();}
                }
            }
            assertTrue(boxes.isEmpty(),id+" detached "+boxes);
        }
    }
}
