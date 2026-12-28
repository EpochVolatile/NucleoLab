package com.nucleolab.data;

import com.nucleolab.NucleoLab;
import com.nucleolab.machine.InstrumentGeometry;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockModelProvider;

/** Each instrument has a dedicated model. Its front is north before blockstate rotation. */
final class InstrumentModels {
    private final BlockModelProvider models;

    InstrumentModels(BlockModelProvider models) {
        this.models = models;
    }

    BlockModelBuilder equipment(String id, String name, ResourceLocation dial) {
        var m = models.getBuilder(name).parent(models.getExistingFile(ResourceLocation.withDefaultNamespace("block/block")));
        m.texture("particle",dial).texture("dial",dial);
        boolean transparent = id.equals("coolant_pipe") || id.equals("microbeam_cell_chamber")
                || id.equals("enriched_ge76_cryostat");
        if (transparent) m.renderType("minecraft:translucent");
        InstrumentGeometry.describe(id,(x,y,z,u,v,w,key,tilt) -> {
            if(!key.equals("dial")) m.texture(key,NucleoLab.id("block/lab_"+key));
            m.element().from(x,y,z).to(u,v,w).textureAll("#"+key).end();
        });
        return m;
    }

    BlockModelBuilder station(String id, ResourceLocation panel, ResourceLocation top) {
        return model(id, panel, top, panel);
    }

    BlockModelBuilder controller(String id, ResourceLocation side, ResourceLocation panel, ResourceLocation top) {
        return model(id, panel, top, side);
    }

    private BlockModelBuilder model(String id, ResourceLocation panel,
                                    ResourceLocation top, ResourceLocation back) {
        return models.getBuilder(id).parent(build(id))
                .texture("dial", panel).texture("deck", top).texture("back", back).texture("particle", panel);
    }

    private BlockModelBuilder build(String type) {
        return build(type, null);
    }

    BlockModelBuilder cell(com.nucleolab.machine.InstrumentLayout.Cell cell) {
        var panel = NucleoLab.id("block/" + cell.id);
        return build("cell/" + cell.key(), cell)
                .texture("dial", panel).texture("particle", panel);
    }

    private BlockModelBuilder build(String type, com.nucleolab.machine.InstrumentLayout.Cell cell) {
        var m = models.getBuilder("instrument/" + type)
                .parent(models.getExistingFile(ResourceLocation.withDefaultNamespace("block/block")));
        for (String finish : new String[]{"iron", "carbon", "brass", "ceramic", "signal", "vent",
                "window", "teal", "amber", "oxide", "cobalt", "alloy", "gold"})
            m.texture(finish, NucleoLab.id("block/lab_" + finish));
        if (cell == null) return geometry(m,type);
        cell.describe(elements(m));
        return m;
    }

    BlockModelBuilder auxiliary(String name, com.nucleolab.fusionlab.FusionAuxiliary block, boolean on) {
        var m = models.getBuilder(name).parent(models.getExistingFile(ResourceLocation.withDefaultNamespace("block/block")));
        for (var box : block.parts()) {
            String finish = box.finish().equals("indicator") ? (on ? "teal" : "oxide") : box.finish();
            m.texture(finish, NucleoLab.id("block/lab_" + finish));
            elements(m).part(box.x(), box.y(), box.z(), box.u(), box.v(), box.w(), finish, 0);
        }
        return m.texture("particle", NucleoLab.id("block/lab_iron"));
    }

    BlockModelBuilder reference(String name,com.nucleolab.metrology.ReferenceFrame frame) {
        var m=models.getBuilder(name).parent(models.getExistingFile(ResourceLocation.withDefaultNamespace("block/block")));
        for (var piece:frame.pieces()) {
            m.texture(piece.material(),NucleoLab.id("block/lab_"+piece.material()));
            elements(m).part(piece.x0(),piece.y0(),piece.z0(),piece.x1(),piece.y1(),piece.z1(),piece.material(),0);
        }
        return m.texture("particle",NucleoLab.id("block/lab_iron"));
    }

    static BlockModelBuilder geometry(BlockModelBuilder m, String id) {
        InstrumentGeometry.describe(id, elements(m));
        return m;
    }

    private static InstrumentGeometry.Parts elements(BlockModelBuilder m) {
        return (x,y,z,u,v,w,finish,tilt) -> {
            var element = m.element().from(x,y,z).to(u,v,w);
            if (tilt != 0) {
                element.rotation().origin(8, y, (z+w)/2).axis(Direction.Axis.X).angle(tilt).end()
                        .textureAll("#" + finish);
            } else if (finish.equals("housing")) {
                element.allFaces((d,f) -> f.texture(d == Direction.UP ? "#deck" : "#back"));
            } else if (finish.equals("basin") || finish.equals("plate")) {
                element.allFaces((d,f) -> f.texture(switch (d) {
                    case UP -> "#top";
                    case DOWN -> finish.equals("plate") ? "#top" : "#bottom";
                    default -> "#side";
                }));
            } else if (finish.equals("bottom") || finish.equals("side")) {
                element.textureAll("#" + finish);
            } else {
                element.allFaces((d,f) -> f.texture("#" + finish).uvs(0,0,16,16));
            }
            element.end();
        };
    }
}
