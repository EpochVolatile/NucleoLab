package com.nucleolab.client;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import com.nucleolab.LabClientConfig;
import com.nucleolab.museum.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** Miniatures occupy the inside of the glass. All dimensions here are texture pixels. */
final class CabinetRenderer implements BlockEntityRenderer<Cabinet> {
    private static final int GOLD=0xffbd51, IVORY=0xfff4cc, DARK=0x132541, BLUE=0x266daf, ICE=0x91faff, RED=0xe83e43;
    private static final int[][] MARKS={
            {0,17,17,17,19,13,0}, {1,1,13,19,17,15,0}, {0,14,17,16,17,14,0},
            {0,15,16,14,1,30,0}, {4,4,31,4,4,3,0}, {16,16,30,17,17,30,0},
            {0,14,17,31,16,14,0}, {0,17,17,17,19,29,16}, {0,31,4,4,4,3,0},
            {0,17,17,17,10,4,0}, {0,17,17,17,10,4,0}, {0,17,17,17,10,4,0},
            {0,17,17,10,4,4,4}, {0,15,17,17,15,1,14}, {17,17,17,21,21,10,0},
            {31,1,2,4,8,31,0}, {17,17,31,17,17,17,0}
    };
    CabinetRenderer(BlockEntityRendererProvider.Context context){}
    @Override public int getViewDistance(){return LabClientConfig.RANGE.get();}
    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox(Cabinet stand){
        var body=new net.minecraft.world.phys.AABB(stand.getBlockPos());
        return stand.dais()?body.inflate(4,0,4).expandTowards(0,9,0):body;
    }
    @Override public void render(Cabinet stand,float sub,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        if(stand.getLevel()==null)return;
        boolean stage=stand.dais();
        if(stand.label()==null && !stage)return;
        var kind=stand.label()==null?null:stand.label().piece();
        boolean wall=stand.wall();
        float time=LabClientConfig.MOTION.getAsBoolean()?
                (float)((stand.getLevel().getGameTime()%7200+sub)*Math.PI/90):0;
        var foil=new LightBox(PlantMeshHelper.buffer(buffers),pose,kind==Piece.MOVIE?stand.filmShape():0);
        pose.pushPose();
        pose.translate(.5,wall?.484375:.53125,.5);
        if(stage)foil.project(kind,time);
        if(kind!=null){
            pose.mulPose(Axis.YP.rotationDegrees(180-stand.getBlockState().getValue(HORIZONTAL_FACING).toYRot()));
            if(wall)pose.translate(0,0,.232);
            pose.scale(.0625f,.0625f,wall?.0205f:.0625f);
            pose.translate(0,.18*Math.sin(time*2),0);
            if(!wall)pose.mulPose(Axis.YP.rotationDegrees((float)Math.sin(time)*24));
            foil.show(kind,time);
        }
        pose.popPose();
    }
    private record LightBox(VertexConsumer v,PoseStack pose,int filmShape){
        void show(Piece kind,float time){
            if(kind.particle())particle(kind,time);
            else switch(kind){
                case CLOUD,BUBBLE->film(kind,time);
                case OKLO->ore(time);
                case HONOUR->medal(time);
                case HEALER->pennant(time);
                case TOWN->town(time);
                case POLAR->crystal(time);
                case ABYSS->sphere(time);
                case MOVIE->molecule(time);
                case BURST->burst(time);
                case BOULE->boule(time);
                case LICENSE,COMMISSION,LOG,JOURNAL->document(kind);
                default->{}
            }
        }
        // Light only. The floor enables the lens, never a second inventory or an invisible hitbox.
        void project(Piece kind,float time){
            pose.pushPose();
            PlantMeshHelper.drum(v,pose.last(),-.086f,.4f,-.086f,.086f,3.22f,.086f,ICE,67);
            for(int i=0;i<18;i++){
                double h=(time/Math.PI+i/18.)%1;
                double a=i*2.4+time;
                bead(i%4==0?IVORY:ICE,(.18+h*.58)*Math.cos(a),.42+2.53*h,
                        (.18+h*.58)*Math.sin(a),.042+h*.041);
            }
            pose.translate(0,4.4+.09*Math.sin(time),0);
            if(LabClientConfig.TRACKS.getAsBoolean())orbits(time);
            if(kind==null){
                PlantMeshHelper.globe(v,pose.last(),-.92f,-.92f,-.92f,.92f,.92f,.92f,0x208dfe,78);
                pose.mulPose(Axis.YP.rotation(time));
                pose.mulPose(Axis.ZP.rotationDegrees(28));
                // Two offset triangles make a compact six-nucleon emblem from any aisle.
                for(int i=0;i<6;i++){
                    double a=i*Math.PI/3;
                    float x=(float)(.44*Math.cos(a)), y=i%2==0?.27f:-.27f, z=(float)(.44*Math.sin(a));
                    PlantMeshHelper.globe(v,pose.last(),x-.31f,y-.31f,z-.31f,x+.31f,y+.31f,z+.31f,
                            i%2==0?0xffaf36:0x52dcff,255);
                }
            }else{
                // The enlarged hologram reads from either aisle, while the object below keeps its block facing.
                float yaw=net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getYRot();
                pose.mulPose(Axis.YP.rotationDegrees(-yaw+10*(float)Math.sin(time)));
                pose.scale(.344f,.344f,.344f);
                show(kind,time);
            }
            pose.popPose();
        }
        void orbits(float time){
            int dots=LabClientConfig.DETAIL.get()==1?40:80;
            for(int i=0;i<3;i++){
                int color=i==0?GOLD:i==1?ICE:0x5aabff;
                pose.pushPose();
                pose.mulPose(Axis.YP.rotation(.35f*time));
                pose.mulPose(Axis.ZP.rotationDegrees(60*i+17));
                pose.mulPose(Axis.XP.rotationDegrees(56+i*5));
                for(int n=0;n<dots;n++){
                    double angle=n*Math.PI*2/dots;
                    pose.pushPose();
                    pose.mulPose(Axis.ZP.rotation((float)angle));
                    box(color,3.14,0,0,.052,n%10==0?.12:17.3/dots,.057);
                    pose.popPose();
                }
                for(int n=0;n<6;n++){
                    double a=(i==1?-1:1)*(1.25*time-.099*n)+i*2.4;
                    bead(n==0?IVORY:color,3.14*Math.cos(a),3.14*Math.sin(a),0,.28-.039*n);
                }
                pose.popPose();
            }
        }
        void box(int color,double x,double y,double z,double w,double h,double d){
            PlantMeshHelper.box(v,pose.last(),(float)(x-w*.5),(float)(y-h*.5),(float)(z-d*.5),
                    (float)(x+w*.5),(float)(y+h*.5),(float)(z+d*.5),color,255);
        }
        void bead(int color,double x,double y,double z,double size){
            box(color,x,y,z,size,size,size);
        }
        void band(int color,double r,double thickness,int count,double phase,double y,double depth){
            for(int i=0;i<count;i++){
                double a=i*Math.PI*2/count+phase;
                bead(color,Math.cos(a)*r,y+Math.sin(a)*r,Math.sin(a)*depth,thickness);
            }
        }
        void particle(Piece kind,float time){
            int i=kind.ordinal();
            int color=kind.color;
            letter(i,i>=9&&i<12?-.7:0,0,.76,color);
            if(i>=9 && i<12)letter(i-3,2.14,-1.48,.375,IVORY);
            if(!LabClientConfig.TRACKS.getAsBoolean())return;
            int count=LabClientConfig.DETAIL.get()==1?10:20;
            band(color,3.95,.29,count,time*(i%2==0?.45:-.45),0,.4);
            // A quark jet, sparse invisible channel, lepton arc or boson pair.
            int rays=i<6?3:i<12?1:2;
            for(int j=0;j<rays;j++){
                double a=time+(i<6?.23*j:Math.PI*j);
                for(int n=0;n<4;n++){
                    if(n%2==1 && i>=9 && i<12)continue;
                    bead(n==0?IVORY:color,Math.cos(a-.14*n)*4.1,Math.sin(a-.14*n)*3.7,
                            1.65*Math.sin(2*a+.3*n),.66-.115*n);
                }
            }
        }
        void letter(int i,double x,double y,double step,int color){
            var mask=MARKS[i];
            for(int row=0;row<7;row++)for(int col=0;col<5;col++)
                if((mask[row]&(16>>col))!=0)box(color,-x+(2-col)*step,y+(3-row)*step,0,step,step,.9);
        }
        void film(Piece kind,float time){
            box(DARK,0,0,.35,8.7,6.7,.6);
            for(int i:new int[]{-1,1}){
                box(kind.color,0,i*3.48,0,9,.4,.9);
                box(0x366780,4.35*i,0,0,.4,7,.9);
                for(int j=-4;j<=4;j++)box(IVORY,j*.94,2.9*i,-.1,.4,.3,.35);
            }
            for(int i=0;i<24;i++){
                double a=i*.30+time*.16;
                if(kind==Piece.BUBBLE){
                    double r=(24-i)*.105;
                    bead(i%6==0?IVORY:kind.color,.7+r*Math.cos(a),r*Math.sin(a),-.42,.25);
                    bead(ICE,-3+i*.21,i*.135-1.25,-.51,.18);
                }else{
                    bead(i%5==0?IVORY:ICE,i*.32-3.73,1.38*Math.cos(a*.6),-.35,.31);
                    bead(kind.color,i*.32-3.73,-1.6+i*.135,-.65,.23);
                }
            }
        }
        void ore(float time){
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees(-22));
            int[] stone={0x724635,0xe19857,0x482d30,0xac5936,0xffb458,0x754438,0x513237,0xc97846};
            for(int i=0;i<8;i++){
                double y=i*.88-3;
                box(stone[i],0,y,0,3,.88,2.5);
                box(stone[i],0,y,0,2.5,.88,3.25);
                bead(i==4?IVORY:0x955035,Math.sin(i*3.7)*.85,y,-1.68,.49);
            }
            box(GOLD,0,-3.74,0,4,.56,3.75);
            box(IVORY,0,3.78,0,3.75,.54,3.4);
            pose.popPose();
            bead(IVORY,2.5,Math.sin(time)*2,-1,.34);
        }
        void document(Piece kind){
            boolean pass=kind==Piece.LICENSE;
            box(IVORY,0,0,0,pass?8:6,pass?5:8,.6);
            box(kind.color,0,pass?1.85:3.1,-.36,pass?8:6,.95,.18);
            if(pass)box(0x275785,-2.3,-.45,-.36,2,2.5,.18);
            for(int i=0;i<3;i++)box(0x354458,pass?1.2:0,(pass?.4:1.7)-i*.92,-.36,3.5,.32,.18);
            if(kind==Piece.LOG || kind==Piece.JOURNAL){
                box(kind.color,-2.75,0,-.36,.55,8,.24);
                for(int i=0;i<4;i++)box(0x354458,-2.8,i*1.4-2,-.55,1,.3,.24);
                if(kind==Piece.LOG)for(int i=0;i<5;i++)box(kind.color,-1.3+i*.75,-2.7+i*.22,-.38,.63,.4+i*.44,.15);
                else box(kind.color,1,-2.45,-.36,2,.42,.18);
            }else if(!pass)box(RED,1.2,-2.35,-.36,1.4,1.4,.18);
        }
        void medal(float time){
            for(int i:new int[]{-1,1}){
                for(int n=0;n<5;n++){
                    double x=i*(.66+n*.41);
                    box(RED,x,1+n*.68,.55,1.7,.72,.52);
                    box(IVORY,x,1+n*.68,.25,.42,.72,.2);
                }
            }
            box(GOLD,0,-1.24,0,5.2,3.5,1);
            box(GOLD,0,-1.24,0,3.5,5.2,1);
            box(0xb24e26,0,-1.24,-.6,4.1,4.1,.38);
            band(IVORY,2.84,.67,24,0,-1.24,0);
            for(int i=0;i<3;i++)box(IVORY,0,i*1.34-2.55,-.95,2.86,.63,.47);
            box(IVORY,1.14,-.58,-.95,.63,1,.47);
            box(IVORY,-1.14,-1.93,-.95,.63,1,.47);
            bead(0xffffff,2.87*Math.cos(time),-1.24+2.87*Math.sin(time),-.84,.56);
        }
        void pennant(float time){
            box(GOLD,0,3.64,0,7.3,.45,.63);
            for(int i=-3;i<=3;i++){
                double bottom=-3.68+.47*Math.abs(i), z=.36*Math.cos(i*.52+time);
                box(RED,i*.82,(3.43+bottom)*.5,z,.83,3.43-bottom,.65);
                box(GOLD,i*.82,bottom,z,.87,.53,.75);
            }
            box(IVORY,0,.64,-.94,3.6,1.15,.45);
            box(IVORY,0,.64,-.94,1.15,3.7,.45);
            for(int i:new int[]{-1,1})box(GOLD,i*3.23,0,0,.32,6,.32);
        }
        void town(float time){
            box(0x138a83,0,-3.37,0,6.7,.85,4.5);
            for(int i=-1;i<=1;i++){
                double h=i==0?4.25:2.15;
                box(IVORY,i*2,-3+h*.5,0,1.75,h,2.48);
                box(0x28c5b2,i*2,-3+h,0,2,.5,2.65);
                for(int k=0;k<(i==0?3:1);k++)box(BLUE,i*2,-2.32+k,-1.32,.85,.54,.3);
            }
            band(GOLD,1.44,.34,16,time,2.66,1);
            bead(ICE,1.55*Math.cos(time),2.62+1.47*Math.sin(time),0,.64);
        }
        void crystal(float time){
            for(int i=-2;i<=2;i++){
                double y=-1.5+.63*i;
                box(i%2==0?BLUE:0x9084f5,0,y,0,7.34,.35,4.6);
                box(ICE,0,y,-2.31,6.95,.18,.22);
            }
            for(int i=0;i<14;i++){
                double y=4-i*.53;
                bead(i==Math.floor(time*4)%14?IVORY:ICE,-1+y*.54,y,-.74,.39);
            }
            band(0xc495ff,1.7,.21,16,-time,2.4,1.32);
        }
        void burst(float time){
            PlantMeshHelper.globe(v,pose.last(),-3,-3,-3,3,3,3,0x4275d4,88);
            for(int i=0;i<42;i++){
                double a=i*2.4+time*.3,y=(i-20.5)*.14,r=Math.sqrt(9-y*y);
                bead(i%4==0?ICE:IVORY,r*Math.sin(a),y,r*Math.cos(a),.18);
            }
            band(ICE,3.45,.18,42,.0,0,1.4);
            double x=1.2,y=1.42,z=2.5;
            bead(GOLD,x,y,z,.7+.22*Math.sin(4*time));
            for(int k=-2;k<=2;k++){
                bead(GOLD,x+k*.5,y,z,.22);
                bead(IVORY,x,y+k*.63,z,.22);
            }
        }
        void boule(float time){
            pose.pushPose();
            pose.mulPose(Axis.YP.rotation(time*.74f));
            PlantMeshHelper.drum(v,pose.last(),-2.36f,-3.1f,-2.36f,2.36f,-2.55f,2.36f,GOLD,255);
            for(int i=0;i<6;i++){
                float radius=i<4?1.73f:1.73f-.54f*(i-3);
                float y=i*.98f-2.55f;
                PlantMeshHelper.drum(v,pose.last(),-radius,y,-radius,radius,y+.97f,radius,
                        i%2==0?0x978beb:0xb7d3ff,228);
                box(IVORY,.31,y+.45,radius,.2,.94,.06);
            }
            pose.popPose();
        }
        void molecule(float time){
            int frame=(int)(time*8)%com.nucleolab.physics.xfel.Diffraction.FRAMES;
            var sample=com.nucleolab.physics.xfel.FreeElectronLaser.Sample.values()[filmShape];
            var atoms=com.nucleolab.physics.xfel.Diffraction.atoms(sample,frame,sample.fs);
            for(int i=0;i<atoms.size();i++){
                var a=atoms.get(i);
                for(int j=0;j<i;j++){
                    var b=atoms.get(j);
                    if(Math.hypot(a.x()-b.x(),a.y()-b.y())<1.35)
                        for(double q=.18;q<.86;q+=filmShape==0?.16:.25)
                            bead(IVORY,1.68*(q*a.x()+(1-q)*b.x()),1.68*(q*a.y()+(1-q)*b.y()),
                                    (q*a.species()+(1-q)*b.species())*.72-.72,.28);
                }
            }
            for(var a:atoms)bead(a.species()==0?ICE:a.species()==1?GOLD:0xff7881,
                    1.68*a.x(),1.68*a.y(),(a.species()-1)*.72,1.06);
            for(int side:new int[]{-1,1}){
                box(BLUE,0,3.37*side,0,8,.55,1.25);
                for(int i=-3;i<=3;i++)box(IVORY,i,3.37*side,-.68,.52,.28,.2);
            }
        }
        void sphere(float time){
            PlantMeshHelper.globe(v,pose.last(),-3.5f,-3.5f,-3.5f,3.5f,3.5f,3.5f,0x15549c,210);
            for(int i=0;i<14;i++){
                double a=time*.38+i*Math.PI/7;
                bead(ICE,3.47*Math.sin(a),0,3.47*Math.cos(a),.42);
                if(i%2==0)for(int s:new int[]{1,-1})
                    bead(0xffcf7d,2.74*Math.sin(a),1.94*s,2.74*Math.cos(a),.85);
            }
            for(int i=0;i<=14;i++)bead(IVORY,i*.32-2.25,4.0-i*.57,-3,.29);
            box(GOLD,0,0,0,7.84,.32,.38);
        }
    }
}
