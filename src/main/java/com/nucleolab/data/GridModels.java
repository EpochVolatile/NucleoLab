package com.nucleolab.data;

import com.nucleolab.NucleoLab;
import com.nucleolab.grid.*;
import com.nucleolab.hv.*;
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
    static boolean has(Block b) { return b instanceof LineBlock || b instanceof LineSection || b instanceof com.nucleolab.grid.AnchorBlock || b instanceof Bus || b instanceof GridBlock || b instanceof OutpostBlock; }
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
        var raw=new java.util.ArrayList<VoxelClean.FloatBox>(shape.parts().size());
        for (var p:shape.parts()) raw.add(new VoxelClean.FloatBox(p.x(),p.y(),p.z(),p.x2(),p.y2(),p.z2(),p.material()));
        for (var p:VoxelClean.deZFight(raw)) {
            String face=p.material();
            m.texture(face,NucleoLab.id("block/"+surface(face,lit)));
            var e=m.element().from(p.x0(),p.y0(),p.z0()).to(p.x1(),p.y1(),p.z1());
            if (lit && (face.equals("led") || face.equals("scope") || face.equals("trace"))) e.shade(false).emissivity(8,8);
            e.allFaces((d,b)->b.texture("#"+face).uvs(0,0,16,16)).end();
        }
        return m;
    }
    /** Small inventory models keep the same proportions without drawing thousands of hidden faces per item. */
    BlockModelBuilder miniature(String key,LineShape.Kind kind){
        var b=new LightMesh.Build();
        switch(kind){
            case PYLON->{
                for(int i:new int[]{-1,1})for(int k:new int[]{-1,1}){
                    for(int y=0;y<14;y++){
                        double r=Math.max(.45,2.7-.24*y);
                        double x=8+r*i,z=8+r*k;
                        b.box(x-.38,y,z-.38,x+.38,y+1.1,z+.38,"frame");
                    }
                }
                for(int h:new int[]{3,6,9,12,14}){
                    double r=h<=6?3.6-h*.24:h==12?5:4;
                    b.box(8-r,h,7,8+r,h+.65,9,h<=6?"orange":"steel");
                    if(h>6)for(int i:new int[]{-1,1})b.box(7.6+i*(r-.4),h-1.5,7.6,8.4+i*(r-.4),h,8.4,"porcelain");
                }
                b.box(7.5,14,7.5,8.5,16,8.5,"red");
            }
            case STORE->{
                for(int x:new int[]{4,12}){
                    for(int i=-3;i<=3;i++){
                        double d=i==0?3.75:Math.abs(i)==3?2:3.5;
                        b.box(x-d,1,8+i,x+d,11,9+i,"shell");
                        b.box(x-d-.2,8.5,8+i,x+d+.2,9.6,9+i,x==4?"orange":"blue");
                    }
                    b.box(x-2.5,11,6,x+2.5,12,11,"white");b.box(x-.5,12,8,x+.5,14,9,"frame");
                }
                b.box(3.5,13.5,8,12.5,14.5,9,"brass");b.box(6.5,1,3,9.5,5,6,"sage");
            }
            case BOOST,DROP->{
                boolean up=kind==LineShape.Kind.BOOST;
                b.box(1,0,2,15,2,15,"frame");b.box(3,2,3,13,10,13,up?"sage":"frame");
                for(int z=4;z<=12;z+=2)for(int x:new int[]{1,13})b.box(x,2,z,x+2,8,z+1,"steel");
                b.box(2.5,8,2.5,13.5,9.5,13.5,up?"orange":"blue");
                b.box(3,10,10,13,13,13,"metal");b.box(5,4,2,11,7,3,"scope");
                for(int x:new int[]{4,8,12}){
                    b.box(x-.55,10,5,x+.55,15,6,"brass");
                    for(int y=11;y<=14;y++)b.box(x-1,y,4.5,x+1,y+.5,6.5,"porcelain");
                }
            }
        }
        return bake(key+"_kit",b.draw(0),true);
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
        if(s.getBlock() instanceof LineSection){
            var cell=LineSection.cell(s);
            return made.computeIfAbsent(key+"_"+cell.key,n->bake(n,cell.mesh(Direction.NORTH),false));
        }
        if(s.getBlock() instanceof LineBlock line){
            boolean lit=s.getValue(LIT);
            return made.computeIfAbsent(key+(lit?"_on":"_off"),n->
                    bake(n,LineShape.base(line.kind).mesh(Direction.NORTH),lit));
        }
        var b=(GridBlock)s.getBlock();
        int mode=s.getValue(GridBlock.MODE);
        boolean lit=s.getValue(LIT);
        return made.computeIfAbsent(key+"_"+mode+(lit?"_on":"_off"),n->
                bake(n,GridMesh.unit(b.kind,mode,Direction.NORTH),lit));
    }
}
