package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.nucleolab.metrology.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

/** Local coordinates are in metres with increasing z toward the far end of the lab. */
final class StandardsScene<T extends StandardsBench> implements BlockEntityRenderer<T> {
    private static final int BLACK=0x182736, STEEL=0x94adbd, WHITE=0xf0f5ed, CYAN=0x23d8e0,
            AMBER=0xf79833, BLUE=0x14749a, RED=0xfa453b, GREEN=0x52fb94;
    private final VertexConsumer out;
    private final PoseStack.Pose pose;

    StandardsScene() { out=null; pose=null; }
    private StandardsScene(VertexConsumer out,PoseStack.Pose pose) { this.out=out; this.pose=pose; }

    static AABB bounds(StandardsBench be) {
        return AABB.encapsulatingFullBlocks(be.part(new BlockPos(-4,0,0)),be.part(new BlockPos(4,4,16)));
    }
    @Override public AABB getRenderBoundingBox(T be) {
        return be.room()==null?new AABB(be.getBlockPos()):bounds(be);
    }

    @Override public void render(T be,float partial,PoseStack poses,MultiBufferSource buffers,int light,int overlay) {
        if (be.room()!=null) draw(be,partial,poses,buffers);
    }

    static void draw(StandardsBench be,float partial,PoseStack poses,MultiBufferSource buffers) {
        poses.pushPose();
        poses.translate(.5,0,.5);
        poses.mulPose(Axis.YP.rotationDegrees(180-be.forward().toYRot()));
        var model=new StandardsScene<>(PlantMeshHelper.buffer(buffers),poses.last());
        if (be instanceof IsoDosimetryRailBlockEntity rail) model.table(rail,partial);
        else if (be.station()!=null) model.precision(be,poses,partial);
        else model.bench(be);
        poses.popPose();
    }

    private void box(float x,float y,float z,float width,float height,float depth,int rgb) {
        PlantMeshHelper.box(out,pose,x-width/2,y,z*-1-depth/2,x+width/2,y+height,-z+depth/2,rgb,255);
    }

    private void cylinder(float x,float y,float z,float diameter,float height,int rgb) {
        PlantMeshHelper.drum(out,pose,x-diameter/2,y,-z-diameter/2,x+diameter/2,y+height,-z+diameter/2,rgb,255);
    }

    private void table(IsoDosimetryRailBlockEntity be,float partial) {
        if ((be.display()&4)!=0) {
            box(0,.96f,0,.8f,.04f,.1f,RED);
            return;
        }
        boolean xray=be.room()==StandardsRoom.XRAY;
        int end=be.room().trackEnd();
        float edge=be.room().trackEdge(), source=end+.26f;
        float centre=(end+4)/2f, length=end-4+.40f;
        // Rails carry a transverse bridge. Four tube apertures span four metres.
        for(int s:new int[]{-1,1}) {
            box(s*(edge+.18f),1,centre,.17f,.11f,length,BLACK);
            box(s*(edge+.18f),1.11f,centre,.1f,.04f,length,STEEL);
            for(int i=0;i<=be.room().maxDistanceCm()/10;i++)
                box(s*(edge-.02f),1.004f,source-i*.1f,i%5==0?.25f:.11f,.018f,.032f,i%10==0?AMBER:BLACK);
        }
        for(int slot:new int[]{-2,-1,0,1,2}) {
            if (xray==(slot==0)) continue;
            var mount=be.part(new BlockPos(slot,1,end+1));
            if (!be.getLevel().hasChunkAt(mount) || !be.getLevel().getBlockState(mount)
                    .is(xray?net.minecraft.world.level.block.Blocks.GRAY_CONCRETE:net.minecraft.world.level.block.Blocks.BLACK_CONCRETE)) continue;
            if(!xray) {
                // Round reference head, visually distinct from the four rectangular X-ray ports.
                for(int j=-4;j<=4;j++){
                    float w=2*(float)Math.sqrt(.206f-j*j*.01f);
                    box(slot,1.47f+j*.10f,end+.48f,w,.10f,.08f,STEEL);
                }
            }
            box(slot,1.17f,end+.47f,.68f,.68f,.09f,xray?STEEL:AMBER);
            box(slot,1.26f,end+.41f,.49f,.49f,.06f,BLACK);
            box(slot,1.36f,end+.36f,.30f,.30f,.08f,be.collimated()?BLUE:RED);
            box(slot,1.43f,end+.30f,.16f,.16f,.06f,BLACK);
            box(slot,1.48f,source,.06f,.06f,.02f,be.moving()?AMBER:CYAN);
            for(int y=0;y<4;y++) box(slot,2.1f+y*.2f,end+1.46f,.66f,.055f,.1f,BLACK);
        }
        float x=be.transverse(partial),z=source-be.longitudinal(partial);
        int status=be.obstructed()?RED:be.moving()?AMBER:GREEN;
        box(0,1.16f,z,edge*2+.64f,.11f,.34f,BLACK);
        for(int s:new int[]{-1,1}) {
            box(0,1.27f,z+.12f*s,edge*2+.55f,.055f,.05f,STEEL);
            box(s*(edge+.22f),1.14f,z,.26f,.22f,.38f,BLUE);
        }
        box(x,1.32f,z,.64f,.075f,.52f,STEEL);
        box(x,1.40f,z-.2f,.32f,.045f,.05f,status);
        if(be.visualPhantom()) {
            // Front face of the 30 x 30 x 15 cm slab sits behind the badge.
            PlantMeshHelper.box(out,pose,x-.15f,1.40f,-z+.02f,x+.15f,1.70f,-z+.17f,0x18bce8,185);
            box(x,1.69f,z-.095f,.3f,.015f,.15f,WHITE);
            for(int s:new int[]{-1,1}){
                box(x+.174f*s,1.39f,z-.095f,.035f,.33f,.156f,STEEL);
                box(x+.174f*s,1.63f,z-.19f,.055f,.048f,.055f,AMBER);
            }
            for(int j=1;j<6;j++)box(x-.106f,1.40f+j*.05f,z-.177f,j==3?.076f:.033f,.008f,.01f,WHITE);
        }
        if (be.meter()!=0) {
            box(x,1.39f,z,.06f,.13f,.04f,BLACK);
            if(be.meter()==3) cylinder(x,1.46f,z,.095f,.22f,STEEL);
            else {
                box(x,1.45f,z,.12f,.15f,.035f,be.meter()==2?AMBER:be.meter()==4?BLUE:RED);
                box(x,1.49f,z-.02f,.07f,.065f,.01f,WHITE);
            }
        }
        if (be.aligned() && (!xray || be.distanceCm()<=400) && !be.moving() && !be.obstructed())
            box(x,1.51f,(source+z)/2,.014f,.014f,source-z,CYAN);
        box(0,.96f,0,.8f,.04f,.1f,status);
    }

    private void precision(StandardsBench be,PoseStack poses,float partial) {
        var ref=be.station();
        int flags=be.display(), switches=flags>>>12;
        boolean mounted=(flags&1)!=0, live=(flags&8)!=0;
        float time=be.getLevel().getGameTime()%1200+partial;
        int color=(flags&4)!=0?RED:live?((int)time%8<4?WHITE:CYAN):(flags&2)!=0?GREEN:mounted?CYAN:AMBER;
        box(0,.948f,0,.64f,.046f,.12f,color);
        if ((flags&4)!=0) return;
        int x=ref.head.getX(),z=ref.head.getZ();
        // Local readout racks are fed by the same state as the remote panel.
        switch(ref) {
            case FREE_AIR -> {
                meterRack(2,6,color,live,time);
                box(.61f,1.34f,3,1.76f,.09f,.09f,BLACK);
                for(int n=0;n<4;n++) box(.38f+n*.28f,1.25f,3,.06f,.27f,.27f,n==1?AMBER:STEEL);
                box(2,1.28f,2.475f,.59f,.19f,.055f,BLACK);
                box(2,1.31f,2.44f,.36f,.105f,.016f,color);
            }
            case GRAPHITE -> {
                meterRack(-3,4,color,live,time);
                box(0,1.12f,5.475f,.72f,.64f,.05f,STEEL);
                box(0,1.20f,5.43f,.46f,.43f,.075f,BLACK);
                box(0,1.29f,5.385f,.24f,.25f,.06f,AMBER);
                box(0,1.327f,5.345f,.16f,.175f,.04f,BLACK);
                for(int side:new int[]{-1,1}) box(side*.275f,1,4.5f,.052f,.065f,2.03f,STEEL);
            }
            case WATER -> {
                meterRack(-2,5,color,live,time);
                for(int s:new int[]{-1,1}) {
                    box(1+s*.11f,1.585f,3.46f,.03f,.025f,.96f,s==1?AMBER:CYAN);
                    box(1+s*.11f,1.58f,3.474f,.058f,.088f,.05f,BLACK);
                }
            }
            case BATH -> {
                meterRack(-3,3,color,live,time);
                for(int s:new int[]{0,2}) {
                    cylinder(s,2.5f,6,.37f,.13f,STEEL);
                    cylinder(s,2.63f,6,.10f,.14f,BLACK);
                    box(s,2.70f,5.69f,.08f,.075f,.67f,STEEL);
                    box(s,1.76f,5.38f,.08f,.97f,.085f,STEEL);
                }
                box(0,1.685f,4.13f,.10f,.08f,1.4f,STEEL);
                box(1,1.68f,4.35f,2.06f,.072f,.07f,STEEL);
                box(2,1.68f,4.52f,.09f,.09f,.45f,STEEL);
                if((switches&5)==5) {
                    for(int j=0;j<5;j++) box(.02f,1.766f,3.52f+((time*.022f+j*.2f)%1),.08f,.012f,.067f,CYAN);
                }
            }
            case COINCIDENCE -> meterRack(1,4,color,live,time);
            case TDCR -> meterRack(-2,5,color,live,time);
            case WELL -> {
                for(int i=0;i<5;i++) {
                    cylinder(-2+(i-2)*.13f,1,3,.048f,.085f,STEEL);
                    cylinder(-2+(i-2)*.13f,1.085f,3,.052f,.015f,i==1?AMBER:BLUE);
                }
            }
            case HPGE -> {
                meterRack(-2,5,color,live,time);
                box(0,.16f,3.485f,.82f,.73f,.047f,BLACK);
                // The detachable dewar is now physical, alongside the shield.
                for(int i=0;i<5;i++)box(-.28f+i*.13f,.26f,3.45f,.075f,.12f+(i==2?.34f:i==4?.19f:.06f),.036f,color);
                box(0,.17f,3.45f,.69f,.035f,.038f,WHITE);
                for(int j=0;j<4;j++) box(4,1.25f+j*.135f,.478f,.66f,.046f,.05f,j==2?color:STEEL);
            }
        }
        poses.pushPose();
        poses.translate(x,1,-z);
        var local=new StandardsScene<>(out,poses.last());
        local.instrument(ref,poses,flags,color,mounted,live,time);
        poses.popPose();
    }

    private void meterRack(int x,int z,int color,boolean live,float time) {
        box(x,1.15f,z-.52f,.86f,.72f,.05f,STEEL);
        box(x,1.27f,z-.55f,.72f,.52f,.05f,BLACK);
        for (int i=0;i<12;i++) {
            float h=live?.07f+.24f*(.5f+.5f*(float)Math.cos(time*.23+i*.95)):.04f;
            box(x-.31f+i*.055f,1.345f,z-.58f,.035f,h,.02f,color);
        }
        for(int j=0;j<3;j++) box(x-.22f+j*.22f,1.035f,z-.518f,.14f,.06f,.045f,j==0?color:WHITE);
    }

    private void instrument(ReferenceStation ref,PoseStack poses,int flags,int color,boolean loaded,boolean live,float time) {
        int settings=flags>>>12;
        switch(ref) {
            case FREE_AIR -> {
                // 200 mm separation, 268 mm plate height, 100.8 mm collector length.
                float dz=loaded?0:-.22f;
                for(int s:new int[]{-1,1}) {
                    box(0,.20f,dz+s*.104f,.48f,.268f,.008f,s==1?AMBER:STEEL);
                    for(int i=0;i<4;i++) box(s*.225f,.20f+i*.076f,dz,.018f,.016f,.20f,0xbc754a);
                }
                box(0,.205f,dz-.114f,.1008f,.258f,.012f,0xd89a56);
                box(0,.329f,dz-.123f,.042f,.013f,.005f,color);
                for(int i=-2;i<=2;i++) box(.12f*i,.13f,-.224f,.06f,.018f,.02f,(settings&1)!=0?CYAN:RED);
            }
            case GRAPHITE -> {
                float dz=loaded?-.17f:-.018f;
                box(0,.345f,(dz-.004f)/2,.010f,.01f,-dz+.004f,WHITE);
                float r=.0267f;
                PlantMeshHelper.globe(out,pose,-r,.35f-r,-dz-r,r,.35f+r,-dz+r,0x333942,255);
                box(0,.349f,dz-.027f,.003f,.003f,.002f,AMBER);
                box(0,.118f,-.31f,.24f,.025f,.022f,color);
                for(int j=0;j<10;j++) box((j-5)*.034f,.056f,-.36f,.006f,.004f,j%5==0?.07f:.03f,WHITE);
            }
            case WATER -> {
                // Acrylic cell with a clear front to show the sealed glass tube and thermometer pair.
                PlantMeshHelper.box(out,pose,-.15f,.172f,-.15f,.15f,.472f,.15f,0x59b7d9,85);
                for(int s:new int[]{-1,1}) {
                    box(s*.148f,.172f,-.15f,.004f,.30f,.005f,CYAN);
                    box(0,.32f+s*.148f,-.15f,.3f,.005f,.005f,CYAN);
                }
                float y=loaded?.302f:.435f;
                poses.pushPose();
                poses.translate(0,y+.0165f,0);
                poses.mulPose(Axis.ZP.rotationDegrees(90));
                new StandardsScene<>(out,poses.last()).cylinder(0,-.055f,0,.033f,.11f,WHITE);
                poses.popPose();
                for(int s:new int[]{-1,1}) box(s*.021f,y+.006f,0,.004f,.53f-y,.004f,AMBER);
                box(0,.026f,-.324f,.31f,.019f,.01f,color);
            }
            case BATH -> {
                for(int i=0;i<20;i++) {
                    float t=(i+.5f)/10-1;
                    cylinder(0,.01f+i*.049f,0,.98f*(float)Math.sqrt(1-t*t),.049f,(settings&4)!=0?0x88a8ad:STEEL);
                }
                cylinder(0,.958f,0,.183f,.04f,BLACK);
                if(loaded) cylinder(0,.885f,0,.079f,.115f,AMBER);
                box(0,.26f,-.46f,.29f,.41f,.055f,BLACK);
                box(0,.28f,-.49f,.24f,.37f,.012f,BLUE);
                if (loaded) {
                    box(0,.48f,-.495f,.011f,.17f,.01f,WHITE);
                    box(0,.42f,-.495f,.055f,.06f,.01f,AMBER);
                }
                for(int j=0;j<5;j++) box(-.082f+j*.04f,.32f,-.495f,.025f,.021f,.01f,color);
            }
            case COINCIDENCE -> {
                // Opposed 76 x 127 mm detectors. Lift opens when the mount is removed.
                float lift=live?0:loaded?.045f:.15f;
                cylinder(0,.19f,0,.076f,.127f,AMBER);
                cylinder(0,.357f+lift,0,.076f,.127f,AMBER);
                cylinder(0,.484f+lift,0,.146f,.074f,STEEL);
                cylinder(0,.558f+lift,0,.054f,.164f,BLACK);
                cylinder(0,.319f,0,.148f,.033f,STEEL);
                if(loaded) cylinder(0,.352f,0,.038f,.005f,RED);
                box(0,.303f,-.154f,.19f,.036f,.032f,color);
            }
            case TDCR -> {
                for(int i=0;i<3;i++) {
                    poses.pushPose();
                    poses.mulPose(Axis.YP.rotationDegrees(i*120));
                    var tube=new StandardsScene<>(out,poses.last());
                    tube.box(0,.145f,.137f,.054f,.054f,.176f,BLACK);
                    tube.box(0,.137f,.061f,.068f,.071f,.024f,STEEL);
                    tube.box(0,.151f,.043f,.04f,.042f,.014f,(settings&4)!=0?CYAN:AMBER);
                    tube.box(0,.145f,.233f,.035f,.05f,.025f,AMBER);
                    poses.popPose();
                }
                if(loaded) {
                    cylinder(0,.14f,0,.028f,.051f,WHITE);
                    cylinder(0,.191f,0,.028f,.01f,RED);
                }
                for(int i=-1;i<=1;i++) {
                    box(.115f*i,.50f,.28f,.072f,.16f,.029f,BLACK);
                    box(.115f*i,.527f,.255f,.046f,live?.07f+.035f*(float)Math.sin(time*.42+i):.03f,.021f,color);
                }
            }
            case WELL -> {
                cylinder(-.21f,.204f,0,.061f,.254f,BLACK);
                if (loaded) {
                    cylinder(-.21f,.255f,-.025f,.025f,.126f,AMBER);
                    cylinder(-.21f,.38f,-.025f,.006f,.11f,STEEL);
                    cylinder(-.21f,.49f,-.025f,.057f,.019f,WHITE);
                }
                box(.12f,.04f,-.261f,.158f,.064f,.014f,BLACK);
                for(int i=0;i<5;i++) box(.063f+i*.029f,.052f,-.27f,.014f,.038f,.008f,color);
                for(int j=0;j<2;j++) box(.24f,.043f+j*.04f,-.266f,.029f,.026f,.02f,j==0?AMBER:WHITE);
            }
            case HPGE -> {
                cylinder(0,.115f,0,.094f,.133f,STEEL);
                cylinder(0,.248f,0,.094f,.012f,WHITE);
                float y=.26f+((flags>>4)&255)/100f;
                box(0,y,-.014f,.264f,.009f,.19f,0xba7545);
                if(loaded) cylinder(0,y+.009f,0,.043f,.023f,AMBER);
                box(.188f,.27f,-.145f,.055f,.108f,.016f,color);
                for(int i=0;i<=3;i++) box(-.11f,.26f+i*.05f,-.097f,.03f,.005f,.019f,WHITE);
            }
        }
    }

    private void bench(StandardsBench be) {
        int flags=be.display();
        if ((flags&4)!=0) return;
        boolean sample=(flags&1)!=0;
        box(-2,1.2f,3.48f,.8f,.58f,.045f,BLACK);
        for(int j=0;j<8;j++) box(-2.32f+.09f*j,1.29f,3.44f,.055f,.06f+(j*7%9)*.04f,.04f,sample?CYAN:STEEL);
        box(-2,1.8f,3.44f,.51f,.05f,.04f,(flags&2)!=0?GREEN:AMBER);
        switch(be.room()) {
            case FREE_AIR -> {
                for(int i=-4;i<=4;i++) box(i*.10f,1.28f,4,.022f,.45f,.48f,AMBER);
                for(int s:new int[]{-1,1}) box(s,1.36f,3.45f,.42f,.28f,.1f,BLACK);
            }
            case GRAPHITE -> {
                for(int i=0;i<4;i++) box(0,1.1f+.23f*i,3.49f,.83f,.035f,.05f,BLACK);
                box(0,1.26f,3.43f,.49f,.49f,.14f,BLACK);
                cylinder(0,1.36f,3.34f,.18f,.27f,STEEL);
                box(0,1.47f,3.28f,.055f,.055f,.29f,AMBER);
            }
            case WATER -> {
                box(0,1.28f,4,.30f,.30f,.30f,BLUE);
                for(int s:new int[]{-1,1}) {
                    box(0,1.45f+.41f*s,3.49f,1,.07f,.08f,STEEL);
                    box(s*.45f,1.09f,3.49f,.06f,.74f,.08f,STEEL);
                    cylinder(s*.27f,2.5f,4,.14f,.21f,AMBER);
                }
                for (int s:new int[]{-1,1}) box(s*.08f,1.58f,4,.02f,.41f,.02f,AMBER);
            }
            case BATH -> {
                for(int i=0;i<14;i++) {
                    float t=(i+.5f)/7-1;
                    cylinder(0,1+i/14f,4,.98f*(float)Math.sqrt(1-t*t),.072f,
                            be instanceof ManganeseBathBlockEntity bath && bath.visualFilled()?0x55ab84:STEEL);
                }
                box(0,1.8f,3.49f,.51f,.06f,.04f,
                        be instanceof ManganeseBathBlockEntity bath && bath.pumpOn()?GREEN:RED);
            }
            case COINCIDENCE -> {
                for(int i=0;i<3;i++) cylinder(0,1.28f+i*.17f,4,.47f,.12f,i==1?AMBER:STEEL);
                for(int s:new int[]{-1,1}) {
                    cylinder(s*.42f,1.06f,3.56f,.10f,.95f,STEEL);
                    box(0,1.45f+s*.34f,3.52f,.85f,.04f,.1f,BLACK);
                }
                if(sample) cylinder(0,1.49f,3.68f,.1f,.05f,CYAN);
            }
            case TDCR -> {
                for(int i=0;i<3;i++) {
                    float a=i*(float)(2*Math.PI/3);
                    cylinder(.32f*(float)Math.sin(a),2.01f,4+.32f*(float)Math.cos(a),.21f,.31f,BLACK);
                }
                cylinder(0,2,4,.27f,.065f,STEEL);
                if(sample) cylinder(0,2.06f,4,.08f,.18f,CYAN);
                for (int i=-1;i<=1;i++) {
                    box(i,1.2f,3.47f,.56f,.61f,.09f,BLACK);
                    box(i,1.3f,3.4f,.38f,.4f,.09f,STEEL);
                    box(i,1.39f,3.345f,.21f,.22f,.05f,sample?CYAN:BLUE);
                }
            }
            case WELL -> {
                cylinder(0,1.88f,4,.44f,.13f,STEEL);
                cylinder(0,2.01f,4,.19f,.03f,BLACK);
                if(sample) cylinder(0,1.95f,4,.06f,.25f,AMBER);
                box(0,1.31f,3.48f,.63f,.46f,.08f,BLACK);
                box(0,1.46f,3.43f,.46f,.12f,.03f,sample?CYAN:STEEL);
            }
            case HPGE -> {
                for(int s:new int[]{-1,1}) {
                    box(s*.66f,1.29f,3.44f,.16f,1.6f,.14f,STEEL);
                    box(s*1.2f,2.22f,3.44f,.2f,.22f,.13f,AMBER);
                }
                cylinder(0,2,4,.45f,.31f,STEEL);
                if(sample) cylinder(0,2.32f+(flags>>4)/100f,4,.11f,.09f,AMBER);
            }
            default -> { }
        }
    }
}
