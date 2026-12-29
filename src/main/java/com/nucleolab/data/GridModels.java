package com.nucleolab.data;

import com.nucleolab.NucleoLab;
import com.nucleolab.grid.*;
import com.nucleolab.expedition.*;
import com.nucleolab.light.LightMesh;
import java.util.HashMap;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.generators.*;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

final class GridModels {
    private final BlockModelProvider models;
    private final HashMap<String,BlockModelBuilder> made=new HashMap<>();
    GridModels(BlockModelProvider models) { this.models=models; }
    static boolean has(Block b) { return b instanceof com.nucleolab.grid.AnchorBlock || b instanceof Bus || b instanceof GridBlock || b instanceof OutpostBlock; }
    private String surface(String face,boolean lit) {
        return switch (face) {
            case "white" -> "lab_ceramic";
            case "brass" -> "lab_brass";
            case "metal" -> "lab_alloy";
            case "carbon" -> "lab_carbon";
            case "led" -> lit ? "lens_led" : "lens_idle";
            case "trace" -> lit ? "field_trace" : "grid_idle";
            case "slate" -> "field_record";
            case "direct" -> "lab_teal";
            case "scope" -> lit ? "grid_sine" : "grid_idle";
            default -> "grid_"+face;
        };
    }
    private BlockModelBuilder bake(String name,LightMesh shape,boolean lit) {
        var m=models.getBuilder(name);
        m.texture("particle",NucleoLab.id("block/lab_alloy"));
        for (var p:shape.parts()) {
            String face=p.material();
            m.texture(face,NucleoLab.id("block/"+surface(face,lit)));
            var e=m.element().from(p.x(),p.y(),p.z()).to(p.x2(),p.y2(),p.z2());
            if (lit && (face.equals("led") || face.equals("scope") || face.equals("trace"))) e.shade(false).emissivity(8,8);
            e.allFaces((d,b)->b.texture("#"+face).uvs(0,0,16,16)).end();
        }
        return m;
    }
    int rotation(BlockState state) {
        return state.getBlock() instanceof Bus ? 0 : LightMesh.orientation(state.getValue(GridBlock.FACE))*90;
    }
    BlockModelBuilder model(String key,BlockState s) {
        if (s.getBlock() instanceof Bus) {
            int mask=Bus.mask(s);
            return made.computeIfAbsent(key+"_"+mask,n->bake(n,GridMesh.trunk(mask),false));
        }
        if (s.getBlock() instanceof OutpostBlock) {
            int fit=s.getValue(OutpostBlock.FITTED);
            boolean active=s.getValue(LIT);
            boolean card=s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OCCUPIED);
            return made.computeIfAbsent(key+"_"+fit+(card?"_data":"")+(active?"_on":"_off"),n->
                    bake(n,TerminalMesh.get(fit,card,Direction.NORTH),active));
        }
        if(s.getBlock() instanceof com.nucleolab.grid.AnchorBlock){
            boolean lit=s.getValue(LIT);
            return made.computeIfAbsent(key+(lit?"_on":"_off"),n->
                    bake(n,com.nucleolab.grid.AnchorBlock.mesh(Direction.NORTH),lit));
        }
        var b=(GridBlock)s.getBlock();
        int mode=s.getValue(GridBlock.MODE);
        boolean lit=s.getValue(LIT);
        return made.computeIfAbsent(key+"_"+mode+(lit?"_on":"_off"),n->
                bake(n,GridMesh.unit(b.kind,mode,Direction.NORTH),lit));
    }
}
