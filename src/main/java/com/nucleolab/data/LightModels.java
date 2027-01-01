package com.nucleolab.data;

import com.nucleolab.NucleoLab;
import com.nucleolab.light.*;
import com.nucleolab.physics.climate.LightCycle;
import java.util.HashMap;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.generators.*;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

/** The same small solid parts generate the model and the playable outlines. */
final class LightModels {
    private final BlockModelProvider models;
    private final HashMap<String,BlockModelBuilder> made = new HashMap<>();
    LightModels(BlockModelProvider models) { this.models = models; }

    static boolean has(Block b) { return b instanceof com.nucleolab.facility.Sculpture || b instanceof com.nucleolab.museum.Showcase || b instanceof com.nucleolab.expedition.BayBlock || b instanceof Walkover || b instanceof com.nucleolab.town.Memorial || b instanceof HandTorch || b instanceof Wire || b instanceof LightBlock; }
    private String surface(String k, String face, int glow) {
        return switch (face) {
            case "radiant","sky","titanium","midnight","blanket","foil","scope" -> "station_"+face;
            case "trail","alloy","wing" -> "polar_"+face;
            case "rf","pole","sapphire","platinum","phase","wave" -> "beam_"+face;
            case "cabinet","velvet","caption","crystal" -> "gallery_"+face;
            case "pool" -> glow>0?"gallery_beacon":"lab_teal";
            case "patina" -> "civic_patina";
            case "pearl" -> glow>0?"civic_opal":"lab_ceramic";
            case "stem" -> "wick_stem";
            case "strap" -> "lab_brass";
            case "metal" -> "lab_alloy";
            case "ceramic" -> "lab_ceramic";
            case "carbon" -> "lab_carbon";
            case "readout" -> glow > 0 ? "feeder_live" : "feeder_idle";
            case "jacket" -> "conduit_jacket";
            case "handle" -> "lab_oxide";
            case "lens" -> glow == 0 ? "lens_idle" : switch (k) {
                        case "community_lantern" -> "civic_opal";
                        case "high_bay" -> "lens_round";
                        case "work_strip" -> "lens_strip";
                        case "yard_flood" -> "lens_array";
                        default -> "lens_led";
                    };
            default -> throw new IllegalArgumentException(face);
        };
    }
    private BlockModelBuilder bake(String key, String name, LightMesh shape, int glow) {
        var m=models.getBuilder(name);
        m.texture("particle", NucleoLab.id("block/lab_alloy"));
        var raw=new java.util.ArrayList<VoxelClean.FloatBox>(shape.parts().size());
        for (var p : shape.parts()) raw.add(new VoxelClean.FloatBox(p.x(),p.y(),p.z(),p.x2(),p.y2(),p.z2(),p.material()));
        for (var p : VoxelClean.deZFight(raw)) {
            String face=p.material();
            m.texture(face,NucleoLab.id("block/"+surface(key,face,glow)));
            var e=m.element().from(p.x0(),p.y0(),p.z0()).to(p.x1(),p.y1(),p.z1());
            if (glow>0 && (face.equals("lens") || face.equals("readout") || face.equals("pearl") || face.equals("pool"))) e.shade(false).emissivity(glow,glow);
            e.allFaces((d,b)->b.texture("#"+face).uvs(0,0,16,16)).end();
        }
        return m;
    }

    int rotation(BlockState s) {
        if (s.getBlock() instanceof Walkover || s.getBlock() instanceof Wire) return 0;
        if (s.getBlock() instanceof HandTorch) {
            var mount = s.getValue(HandTorch.OUT);
            // Vanilla wall torches start facing east. Fixtures below start facing north.
            return mount == Direction.UP ? 0 : (LightMesh.orientation(mount) + 3) % 4 * 90;
        }
        return LightMesh.orientation(s.getValue(LightBlock.FACE))*90;
    }
    BlockModelBuilder model(String key, BlockState s) {
        if(s.getBlock() instanceof Walkover)return made.computeIfAbsent(key,n->bake(key,n,Walkover.MESH,0));
        if (s.getBlock() instanceof Wire) {
            int mask=Wire.mask(s);
            return made.computeIfAbsent(key+"_"+mask,n->bake(key,n,LightMesh.cable(mask),0));
        }
        if (s.getBlock() instanceof HandTorch) {
            boolean upright=s.getValue(HandTorch.OUT)==Direction.UP;
            int power=LightCycle.light(s.getValue(HandTorch.FIRE));
            return made.computeIfAbsent(key+(upright?"_up_":"_wall_")+power,n->
                    torch(n, upright, power > 0));
        }
        if(s.getBlock() instanceof com.nucleolab.town.Memorial trophy) {
            int rank=s.getValue(com.nucleolab.town.Memorial.RANK);
            return made.computeIfAbsent(key+"_"+rank,n->bake(key,n,trophy.mesh(Direction.NORTH),rank*5));
        }
        if(s.getBlock() instanceof com.nucleolab.expedition.BayBlock bay){
            boolean live=s.getValue(LIT);
            return made.computeIfAbsent(key+(live?"_on":"_off"),n->
                    bake(key,n,bay.mesh(live,Direction.NORTH),live?8:0));
        }
        if(s.getBlock() instanceof com.nucleolab.facility.Sculpture instrument){
            boolean lit=s.getValue(LIT);
            return made.computeIfAbsent(key+(lit?"_on":"_off"),n->
                    bake(key,n,instrument.mesh(Direction.NORTH),lit?11:0).renderType("minecraft:cutout"));
        }
        if(s.getBlock() instanceof com.nucleolab.museum.Showcase glass){
            boolean lit=s.getValue(LIT);
            return made.computeIfAbsent(key+(lit?"_on":"_off"),n->
                    bake(key,n,glass.mesh(Direction.NORTH),lit?10:0).renderType("minecraft:cutout"));
        }
        var b=(LightBlock)s.getBlock();
        boolean active=s.getValue(LIT);
        return made.computeIfAbsent(key+(active?"_on":"_off"),n->
                bake(key,n,b.mesh(Direction.NORTH),active?(b.fixture==null?7:b.fixture.light):0));
    }

    private BlockModelBuilder torch(String name, boolean upright, boolean burning) {
        if (burning) {
            return models.withExistingParent(name, models.mcLoc(upright ? "block/torch" : "block/wall_torch"))
                    .renderType("minecraft:cutout");
        }
        return models.withExistingParent(name, models.mcLoc(upright ? "block/template_torch" : "block/template_torch_wall"))
                .texture("torch", NucleoLab.id("block/spent_wick")).renderType("minecraft:cutout");
    }
}
