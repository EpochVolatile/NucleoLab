package com.nucleolab.hv;

import com.nucleolab.light.LightMesh;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Construction drawings in 1/16 block coordinates. North looks at the front.
 * All rods, tanks and terminal faces are split on cell boundaries before baking.
 * The item uses the same drawing reduced to a tabletop silhouette.
 */
public final class LineShape {
    private LineShape(){}
    public enum Kind { PYLON, BOOST, DROP, STORE }
    public record Pin(int x,int y) {}
    public static final List<Pin> PINS=List.of(new Pin(-57,132),new Pin(57,132),
            new Pin(-68,180),new Pin(68,180),new Pin(-52,228),new Pin(52,228),new Pin(0,264));
    public static final class Cell {
        public final Kind kind;
        public final BlockPos offset;
        public final String key;
        private final LightMesh.Build model;
        private final LightMesh[] turns=new LightMesh[4];
        Cell(Kind kind,BlockPos p,LightMesh.Build model){
            this.kind=kind;offset=p;this.model=model;
            key=(kind.name().toLowerCase(Locale.ROOT)+"_"+p.getX()+"_"+p.getY()+"_"+p.getZ()).replace('-','n');
        }
        public BlockPos delta(Direction front){
            return offset.rotate(switch(front){
                case EAST->Rotation.CLOCKWISE_90;
                case SOUTH->Rotation.CLOCKWISE_180;
                case WEST->Rotation.COUNTERCLOCKWISE_90;
                default->Rotation.NONE;
            });
        }
        public synchronized LightMesh mesh(Direction front){
            int n=LightMesh.orientation(front);
            if(turns[n]==null)turns[n]=model.draw(n);
            return turns[n];
        }
        public VoxelShape shape(Direction front){return mesh(front).shape();}
    }
    private record Box(int x,int y,int z,int a,int b,int c,String material) {}
    private final List<Box> boxes=new ArrayList<>();
    private final Map<BlockPos,Cell> cells=new LinkedHashMap<>();
    private static final Map<String,Cell> PARTS=new LinkedHashMap<>();
    private static final Map<Kind,LineShape> LAYOUTS=new EnumMap<>(Kind.class);
    static {
        for(var kind:Kind.values()){
            var drawing=new LineShape();
            switch(kind){
                case PYLON->drawing.pylon();
                case BOOST,DROP->drawing.transformer(kind==Kind.BOOST);
                case STORE->drawing.store();
            }
            drawing.clip(kind);
            LAYOUTS.put(kind,drawing);
        }
    }
    public static Map<String,Cell> sections(){return Collections.unmodifiableMap(PARTS);}
    public static Collection<Cell> cells(Kind k){return LAYOUTS.get(k).cells.values();}
    public static Cell base(Kind k){return LAYOUTS.get(k).cells.get(BlockPos.ZERO);}
    public static void draw(BlockPos base,Kind kind,Direction front,java.util.function.BiConsumer<BlockPos,BlockState> place){
        for(var cell:cells(kind))place.accept(base.offset(cell.delta(front)),state(cell,front));
    }
    public static BlockState state(Cell cell,Direction front){
        return cell.offset.equals(BlockPos.ZERO)?HighVoltage.block(cell.kind).defaultBlockState().setValue(LineBlock.FACE,front):
                HighVoltage.SECTION.get().defaultBlockState().setValue(LineBlock.FACE,front).setValue(LineSection.PART,cell.key);
    }
    private void clip(Kind kind){
        var grouped=new LinkedHashMap<BlockPos,LightMesh.Build>();
        for(var b:boxes){
            for(int x=(b.x+8)>>4;x<=(b.a+7)>>4;x++)
                for(int y=b.y>>4;y<=(b.b-1)>>4;y++)
                    for(int z=(b.z+8)>>4;z<=(b.c+7)>>4;z++){
                        int u=x*16-8,v=y*16,w=z*16-8;
                        grouped.computeIfAbsent(new BlockPos(x,y,z),key->new LightMesh.Build())
                                .box(Math.max(0,b.x-u),Math.max(0,b.y-v),Math.max(0,b.z-w),
                                        Math.min(16,b.a-u),Math.min(16,b.b-v),Math.min(16,b.c-w),b.material);
                    }
        }
        grouped.forEach((pos,b)->{
            var cell=new Cell(kind,pos,b);
            cells.put(pos,cell);
            if(!pos.equals(BlockPos.ZERO))PARTS.put(cell.key,cell);
        });
    }
    private void box(int x,int y,int z,int a,int b,int c,String m){
        boxes.add(new Box(Math.min(x,a),Math.min(y,b),Math.min(z,c),Math.max(x,a),Math.max(y,b),Math.max(z,c),m));
    }
    private void bar(int x,int y,int z,int a,int b,int c,int width,String m){
        int d=Math.max(Math.abs(a-x),Math.max(Math.abs(b-y),Math.abs(c-z)));
        int steps=Math.max(1,Math.ceilDiv(d,width));
        int px=x,py=y,pz=z;
        for(int i=1;i<=steps;i++){
            double t=i/(double)steps;
            int xx=x+(int)Math.round((a-x)*t),yy=y+(int)Math.round((b-y)*t),zz=z+(int)Math.round((c-z)*t);
            int lo=width/2,hi=width-lo;
            box(Math.min(px,xx)-lo,Math.max(0,Math.min(py,yy)-lo),Math.min(pz,zz)-lo,
                    Math.max(px,xx)+hi,Math.max(py,yy)+hi,Math.max(pz,zz)+hi,m);
            px=xx;py=yy;pz=zz;
        }
    }
    private void waist(int y,int r,int size,String m){
        for(int sign:new int[]{-1,1}){
            int e=sign*r;
            int edge=r==32?3:2;
            box(-r-edge,y,e-edge,r+edge,y+size,e+edge,m);
            box(e-edge,y,-r+edge,e+edge,y+size,r-edge,m);
        }
    }
    private void pylon(){
        // Hollow service bay. Keep the two low-voltage sockets and both feeder exits clear.
        box(-8,0,-8,8,3,8,"carbon");box(-6,3,-8,6,13,8,"frame");
        box(-8,6,-6,8,10,6,"bus");box(-4,5,-8,4,11,-7,"scope");
        box(-7,13,-7,7,15,7,"gold");
        box(-1,15,4,1,51,6,"frame");box(-3,48,-32,3,51,32,"frame");
        for(int x:new int[]{-32,32})for(int z:new int[]{-32,32}){
            box(x-7,0,z-7,x+7,5,z+7,"metal");box(x-6,5,z-6,x+6,8,z+6,"carbon");
            box(x-4,8,z-4,x+4,14,z+4,"orange");
            for(int a:new int[]{-5,4})for(int b:new int[]{-5,4})box(x+a,8,z+b,x+a+1,10,z+b+1,"brass");
            box(x-2,14,z-2,x+2,51,z+2,"frame");
        }
        // Steel tension diagonals start above the maintenance entry.
        int[] y={50,82,115,151,198,246},r={32,23,14,10,8,6};
        for(int j=0;j<y.length;j++){
            int a=r[j],low=y[j];waist(low,a,3,j==0||j==3?"orange":"frame");
            if(j==y.length-1)break;
            int b=r[j+1],high=y[j+1];
            for(int i:new int[]{-1,1})for(int h:new int[]{-1,1}){
                bar(i*a,low,h*a,i*b,high,h*b,j<3?4:3,"frame");
                bar(i*a,low+1,h*a,-i*b,high-1,h*b,2,"steel");
                bar(i*a,low+1,h*a,i*b,high-1,-h*b,2,"steel");
            }
        }
        for(int i=0;i<6;i++){
            var pin=PINS.get(i);
            int x=pin.x,y0=pin.y,sign=Integer.signum(x),d=i>=4?0:9-i/2;
            box(0,y0+18,-3,x+sign*4,y0+21,3,"frame");
            bar(sign*d,y0+35,0,x,y0+20,0,3,"steel");
            for(int k=1;k<=3;k++){
                int a=x*k/4;
                box(a-1,y0+21,-1,a+1,y0+35-4*k,1,"frame");
                bar(a,y0+34-4*k,0,x*(k+1)/4,y0+20,0,2,"frame");
            }
            box(x-2,y0+18,-4,x+2,y0+22,4,"orange");
            box(x-1,y0-1,-1,x+1,y0+18,1,"carbon");
            for(int h=3;h<18;h+=3){
                box(x-3,y0+h,-2,x+3,y0+h+1,2,"porcelain");
                box(x-2,y0+h,-3,x+2,y0+h+1,3,"porcelain");
            }
            box(x-2,y0-1,-2,x+2,y0+2,2,"brass");
        }
        for(int x:new int[]{-1,1})for(int z:new int[]{-1,1})bar(x*6,246,z*6,0,263,0,3,"frame");
        box(-2,261,-2,2,265,2,"red");box(-1,265,-1,1,269,1,"white");
    }
    private void transformer(boolean boost){
        var band=boost?"orange":"blue";
        // The first square is the rear cable termination, directly beside the pylon.
        box(-8,0,-8,8,2,8,"frame");box(-7,2,-8,7,13,6,"metal");
        box(-8,6,-5,8,10,5,"bus");box(-4,6,5,4,10,8,"bus");
        box(-8,13,-8,8,15,7,band);box(-5,4,-6,5,7,-4,"frame");
        box(-19,0,-39,19,3,-8,"carbon");box(-17,3,-37,17,5,-9,"metal");
        box(-13,5,-34,13,23,-12,boost?"sage":"frame");
        box(-14,21,-35,14,23,-11,band);
        box(-14,23,-35,14,25,-11,"metal");
        for(int i:new int[]{-1,1}){
            for(int y:new int[]{8,18})box(12*i,y,-32,19*i,y+2,-13,"carbon");
            for(int z=-33;z<=-13;z+=3)box(14*i,6,z,21*i,21,z+1,boost?"sage":"steel");
            box(9*i,25,-20,11*i,32,-15,"frame");
            for(int z:new int[]{-36,-12})box(14*i,3,z,16*i,6,z+2,"brass");
        }
        // Horizontal oil conservator with stepped circular end plates.
        for(int j=-4;j<4;j++){
            int u=(int)Math.round(Math.sqrt(16-(j+.5)*(j+.5)));
            box(-15,34+j,-17-u,15,35+j,-17+u,boost?"sage":"frame");
            for(int x:new int[]{-12,11})box(x,34+j,-18-u,x+1,35+j,-16+u,"metal");
        }
        bar(14,34,-17,16,34,-25,2,"brass");
        box(15,16,-26,17,35,-24,"brass");
        for(int x:new int[]{-9,0,9}){
            int top=boost?47:42;
            box(x-2,25,-31,x+2,28,-27,"metal");
            box(x-1,28,-30,x+1,top,-28,"brass");
            for(int j=28;j<top-2;j+=3){
                box(x-3,j,-31,x+3,j+1,-27,"porcelain");
                box(x-2,j,-32,x+2,j+1,-26,"porcelain");
            }
            box(x-2,top-2,-31,x+2,top,-27,"gold");
        }
        box(-9,7,-38,9,20,-34,"frame");
        box(-8,8,-39,8,19,-38,"white");
        box(-7,12,-40,2,18,-39,"scope");
        box(4,14,-40,7,17,-39,"led");
        box(-7,9,-40,7,11,-39,band);
        for(int x:new int[]{-5,4})box(x,0,-37,x+2,7,-35,"frame");
    }
    private void drum(int x,int y,int height,int z,int r,String material){
        for(int i=-r;i<r;){
            int end=Math.min(r,i+2);
            int d=(int)Math.round(Math.sqrt(r*r-(i+1.)*(i+1.)));
            box(x-d,y,z+i,x+d,y+height,z+end,material);
            i=end;
        }
    }
    private void store(){
        box(-8,0,-7,8,2,8,"frame");box(-7,2,-6,7,17,7,"sage");
        box(-8,16,-7,8,18,8,"white");box(-7,5,-7,7,15,-6,"carbon");
        box(-5,8,-8,3,14,-7,"scope");box(4,11,-8,6,14,-7,"led");
        box(-5,6,-8,6,7,-7,"gold");box(-8,6,-1,8,10,2,"bus");
        for(int s:new int[]{-1,1}){
            int x=30*s,z=38;
            String stripe=s<0?"orange":"blue";
            drum(x,0,3,z,27,"frame");drum(x,3,2,z,26,"metal");
            drum(x,5,52,z,24,"shell");
            for(int n:new int[]{6,20,35,52})drum(x,n,1,z,25,"steel");
            drum(x,44,6,z,25,stripe);
            drum(x,57,2,z,26,"metal");drum(x,59,2,z,23,"white");
            for(int i=0;i<4;i++)drum(x,61+i,1,z,20-4*i,"shell");
            drum(x,65,2,z,6,"frame");drum(x,67,2,z,5,stripe);
            box(x-3,6,9,x+3,56,15,"carbon");box(x-2,8,8,x+2,54,10,"drawer");
            for(int h=8;h<55;h+=4)box(x+2,h,8,x+4,h+1,10,"white");
            // Top transfer line and guarded maintenance ladder.
            box(x-2,66,z-2,x+2,74,z+2,"frame");
            box(x,71,z-2,0,75,z+2,stripe);
            for(int i:new int[]{11,18})box(x+s*i,4,14,x+s*i+1,62,15,"gold");
            for(int h=6;h<62;h+=4)box(x+s*11,h,14,x+s*18,h+1,15,"frame");
            box(x,5,9,x+4,9,16,stripe);box(0,5,8,x+2,9,11,stripe);
            box(x-2,9,9,x+1,12,12,"brass");
        }
        box(-3,71,35,3,76,41,"brass");
        box(-2,6,24,2,74,28,"frame");
        box(-2,6,4,2,10,26,"frame");box(-2,70,24,2,74,38,"frame");
    }
}
