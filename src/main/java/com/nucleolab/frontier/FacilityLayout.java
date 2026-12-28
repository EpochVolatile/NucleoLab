package com.nucleolab.frontier;

import com.nucleolab.machine.InstrumentBlock;
import com.nucleolab.medicine.MedicineContent;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.quantumbio.QuantumBioContent;
import com.nucleolab.radiation.RadiationContent;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.nucleolab.frontier.FrontierContent.*;
import static net.minecraft.world.level.block.Blocks.*;
import static com.nucleolab.machine.ArcSection.Rim.*;

/** Local coordinates. The floor marks the edition so that earlier halls never acquire new requirements. */
public class FacilityLayout {
    FacilityLayout() {}
    final Map<BlockPos,BlockState> blocks = new LinkedHashMap<>();
    final Map<BlockPos,Block> parts = new LinkedHashMap<>();
    private static final Block STEEL=POLISHED_ANDESITE, DARK=POLISHED_DEEPSLATE, TILE=SMOOTH_QUARTZ,
            MINT=CYAN_CONCRETE, COPPER=WAXED_CUT_COPPER, LIGHT=SEA_LANTERN, BLUE=BLUE_CONCRETE;
    static final int[] SIDES={-1,1};

    static HumanScaleLayout.Plan upgrade(MonumentalKind kind, HumanScaleLayout.Plan old) {
        var draw=new FacilityLayout();
        if (kind!=MonumentalKind.PET_CT_SUITE_1TO1 && kind!=MonumentalKind.MRI_3T_SUITE_1TO1) {
            draw.blocks.putAll(old.blocks());
            draw.parts.putAll(old.hardware());
        }
        switch (kind) {
            case PET_CT_SUITE_1TO1 -> draw.pet();
            case MRI_3T_SUITE_1TO1 -> draw.mri();
            case PROTON_GANTRY_1TO1 -> draw.gantry();
            case LINAC_RING_1TO1 -> draw.injector();
            case MEDICAL_CYCLOTRON_1TO1 -> draw.target();
            case CSNS_SPALLATION_1TO1 -> draw.tof();
            case SSRF_UNDULATOR_1TO1 -> draw.optics();
            case CONTAINMENT_DOME_1TO1 -> draw.safety();
            case FUEL_CASCADE_1TO1 -> draw.cask();
            default -> { return PrecisionLayout.draw(kind,old); }
        }
        old.hardware().forEach((p,b)->{
            if (b instanceof InstrumentBlock) draw.console(p,b,MAGENTA_GLAZED_TERRACOTTA);
        });
        return draw.plan();
    }

    final void console(BlockPos p,Block b,Block base) {
        blocks.put(p,b.defaultBlockState());
        parts.put(p,b);
        blocks.put(p.below(),base.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
        parts.put(p.below(),base);
    }

    final HumanScaleLayout.Plan plan() {
        int l=0,r=0,h=0,d=0;
        for(var p:blocks.keySet()) {
            l=Math.min(l,p.getX()); r=Math.max(r,p.getX());
            d=Math.max(d,p.getZ()); h=Math.max(h,p.getY()+1);
        }
        return new HumanScaleLayout.Plan(Collections.unmodifiableMap(blocks),Collections.unmodifiableMap(parts),l,r,h,d);
    }

    final void put(int x,int y,int z,Block b) {
        var pos=new BlockPos(x,y,z);
        blocks.put(pos,b.defaultBlockState());
        parts.put(pos,b);
    }
    final void box(int x,int y,int z,int w,int h,int d,Block b) {
        for(int i=0;i<w;i++) for(int j=0;j<h;j++) for(int k=0;k<d;k++) put(x+i,y+j,z+k,b);
    }
    final void apron(int l,int r,int end,Block trim) {
        for(int x=l;x<=r;x++) for(int z=1;z<=end;z++) {
            var b=z==1 ? SMOOTH_QUARTZ_STAIRS : x==l||x==r||z==end ? trim :
                    (x%5==0 && z%5==0 ? LIGHT : SMOOTH_STONE);
            var s=b.defaultBlockState();
            if (z==1) s=s.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH);
            blocks.put(new BlockPos(x,0,z),s);
        }
    }
    // External fairings are replaceable cladding. They do not alter the 23.13 repair drawing.
    final void rim(com.nucleolab.machine.ArcSection.Rim part,int x,int y,int z) {
        part.place(x,y,z,Direction.SOUTH,blocks::putIfAbsent);
    }
    /** An open-backed service gallery. The raised rim, recessed windows and columns
     * share an axis with the instrument. Cosmetic cells never replace a service port. */
    final void posts(int cx,int cz,int x,int z,int height,Block surface) {
        for(int side:SIDES)for(int sign:SIDES)for(int y=1;y<=height;y++){
            var key=new BlockPos(cx+side*x,y,cz+sign*z);
            blocks.putIfAbsent(key,(y==height?SEA_LANTERN:y==1?POLISHED_DEEPSLATE:surface).defaultBlockState());
        }
    }

    final void gallery(int cx,int cz,int radius,int height,Block frame,Block pane) {
        for(int u=-radius;u<=radius;u++)for(int v=-2;v<=radius;v++){
            double distance=Math.hypot(u,v);
            if(Math.abs(distance-radius)>.57)continue;
            int x=cx+u,z=cz+v;
            boolean rib=v==-2||v==1||u==0||Math.abs(u)==radius-2&&v>1;
            int top=height-(v<0?2:v<2?1:0);
            for(int y=0;y<=top;y++){
                Block material=y==0?SMOOTH_STONE:y==1||y==top-1?frame:y==top?SMOOTH_QUARTZ_SLAB:
                        rib?(y==top-2?SEA_LANTERN:QUARTZ_PILLAR):pane;
                blocks.putIfAbsent(new BlockPos(x,y,z),material.defaultBlockState());
            }
            if(v>=2){
                int dx=(int)Math.round(u*(radius-1.)/radius);
                int dz=(int)Math.round(v*(radius-1.)/radius);
                blocks.putIfAbsent(new BlockPos(cx+dx,top,cz+dz),SMOOTH_QUARTZ_SLAB.defaultBlockState());
            }
        }
    }

    // A longitudinal axis for the neutron flight tube and the tandem accelerator.
    final void transverse(int x,int y,int z,boolean slide) {
        com.nucleolab.machine.ArcSection.Rim.PORT.place(0,y,5,Direction.EAST,(p,state)->{
            int dz=z+p.getX(),dy=p.getY();
            if(slide&&dy>=2&&dy<=3&&dz>=9&&dz<=10)return;
            blocks.putIfAbsent(new BlockPos(x,dy,dz),state);
        });
    }
    private void hoop(int x,int y,int z,int radius,Block shell,Block edge) {
        for(int i=-radius;i<=radius;i++) for(int j=-radius;j<=radius;j++) {
            double d=Math.hypot(i,j);
            if (Math.abs(d-radius)<.55) put(x+i,y+j,z,i*j==0 ? edge : shell);
        }
    }
    private void door(int x,int z,Block frame) {
        for (int i : SIDES) box(x+i,1,z,1,3,1,frame);
        put(x,3,z,LIGHT);
        for(int y=1;y<=2;y++) {
            put(x,y,z,WAXED_COPPER_TRAPDOOR);
            blocks.computeIfPresent(new BlockPos(x,y,z),(p,s)->s.setValue(BlockStateProperties.OPEN,true)
                    .setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
        }
    }

    private void pet() {
        apron(-10,7,18,MINT);
        var pb=RadiationContent.LEAD.get();
        var window=RadiationContent.LEAD_GLASS.get();
        // The dispensing cell has its own lead return, transfer window and uptake chair.
        box(-10,1,5,1,4,9,pb); box(-9,1,13,5,4,1,pb);
        box(-5,1,6,1,4,7,pb); box(-5,2,8,1,2,3,window);
        box(-9,1,10,4,1,2,TILE); put(-7,2,10,BREWING_STAND);
        put(-8,2,11,CAULDRON); box(-9,1,7,1,2,1,MINT); put(-8,1,7,CYAN_CONCRETE);
        box(-4,1,5,7,1,1,TILE); box(-4,2,5,7,2,1,window);
        box(-4,4,5,7,1,1,MINT); put(2,3,5,WAXED_COPPER_BULB);
        for(int z:new int[]{10,11,14,15}) {
            var ring=z<13 ? MedicineContent.CT_HELICAL_GANTRY_ARCH.get(): MedicineContent.PET_LYSO_DETECTOR_RING.get();
            hoop(1,3,z,2,ring,z%2==0?LIGHT:MINT);
            if(z%2==0) hoop(1,3,z,3,z<13?TILE:MINT,ring);
            for(int i:SIDES) box(1+i*2,1,z,1,2,1,TILE);
        }
        box(1,1,7,1,1,9,STEEL); box(1,2,7,1,1,9,TREATMENT_COUCH_BLOCK.get());
        blocks.put(new BlockPos(1,3,11),AIR.defaultBlockState());
        blocks.put(new BlockPos(1,3,9),LIGHT_BLUE_STAINED_GLASS.defaultBlockState());
        for(int z=7;z<=15;z+=2) put(0,1,z,WAXED_EXPOSED_COPPER_BULB);
        rim(SCAN,1,3,9);rim(SCAN,1,3,13);
        gallery(1,12,6,7,MINT,LIGHT_BLUE_STAINED_GLASS);
        box(6,1,7,1,1,10,MINT); box(6,2,7,1,1,10,GLASS);
    }

    private void mri() {
        apron(-7,11,19,COPPER);
        for(int x=-7;x<=6;x++) for(int z=6;z<=19;z++) {
            if (x==-7||x==6||z==6||z==19) {
                if(z==6 && x<-3) continue;
                box(x,1,z,1,5,1,(x+z)%4==0?COPPER:WAXED_COPPER_GRATE);
                put(x,6,z,COPPER);
            }
            if(z%4==0 && (x>2||x<-4)) put(x,6,z,WAXED_COPPER_GRATE);
        }
        door(-5,6,COPPER);
        box(-3,2,6,6,2,1,LIGHT_BLUE_STAINED_GLASS);
        box(-3,1,2,1,3,4,TILE); box(3,1,2,1,3,4,TILE);
        box(-3,4,2,7,1,1,BLUE); put(-2,3,6,WAXED_COPPER_BULB);
        box(-6,0,8,12,1,1,YELLOW_CONCRETE);
        for(int x=-6;x<=5;x+=2) put(x,0,8,BLACK_CONCRETE);
        for(int z=12;z<=16;z++) {
            hoop(-2,4,z,3,z==12?BLUE:TILE,QuantumBioContent.SUPERCONDUCTING_MRI_BORE.get());
            hoop(-2,4,z,2,z==12?LIGHT:SOLENOID_CRYOSTAT_RING.get(),TILE);
            for(int i:SIDES) box(-2+i*2,1,z,1,2,1,BLUE);
        }
        box(-2,2,9,1,1,8,TILE); box(-2,3,9,1,1,7,WHITE_CONCRETE);
        box(-2,1,10,1,1,6,BLUE); put(-2,4,10,WHITE_STAINED_GLASS);
        box(-2,7,15,1,4,1,IRON_BLOCK); box(-2,10,15,11,1,1,TILE);
        box(8,10,15,1,3,1,IRON_BLOCK); put(8,13,15,BLUE);
        box(8,1,15,1,9,1,STEEL); box(7,1,9,3,3,3,BLUE);
        box(7,4,9,3,1,3,QUARTZ_SLAB);
        box(3,1,12,2,1,5,TILE);
        rim(SCAN,-2,4,11);rim(SCAN,-2,4,17);
        // Copper RF return arches sit above the original door and keep the bed clear.
        for(int z:new int[]{5,9,14,18})GANTRY.place(-1,5,z,Direction.SOUTH,(p,state)->{
            if(p.getY()>=5)blocks.putIfAbsent(p,state);
        });
        hoop(4,3,13,1,WHITE_CONCRETE,LIGHT); hoop(4,3,16,1,BLUE,TILE);
    }

    private static final class Camera {
        static final HumanScaleLayout.Plan PLAN=build();
        private static HumanScaleLayout.Plan build() {
            var d=new FacilityLayout();
            d.apron(-6,6,15,PURPLE_CONCRETE);
            d.console(new BlockPos(0,1,3),MedicineContent.SPECT.get(),PINK_GLAZED_TERRACOTTA);
            d.box(-5,1,5,4,1,1,PURPLE_CONCRETE);
            d.box(-5,2,5,4,2,1,RadiationContent.LEAD_GLASS.get());
            d.put(-2,3,5,WAXED_COPPER_BULB);
            for(int z=10;z<=11;z++) d.hoop(0,4,z,3,TILE,PURPLE_CONCRETE);
            for(int i:SIDES) {
                d.box(3*i,1,9,1,4,4,STEEL);
                d.box(3*i,4,8,1,1,4,PURPLE_CONCRETE);
                d.box(2*i,3,8,1,3,2,RadiationContent.LEAD.get());
                d.box(i,3,8,1,3,2,WAXED_COPPER_GRATE);
            }
            // Head B can swing up. The moving members are verified at the selected detent.
            for (int y=3;y<=5;y++) for(int z=8;z<=9;z++) for(int x=1;x<=2;x++)
            {
                d.parts.remove(new BlockPos(x,y,z));
                d.blocks.put(new BlockPos(y-4,x+5,z),AIR.defaultBlockState());
            }
            d.box(0,1,6,1,1,7,DARK); d.box(0,2,6,1,1,7,TREATMENT_COUCH_BLOCK.get());
            d.put(0,3,8,LIME_STAINED_GLASS);
            d.rim(SCAN,0,4,7);d.rim(SCAN,0,4,12);
            d.gallery(0,9,6,7,PURPLE_CONCRETE,PURPLE_STAINED_GLASS);
            return d.plan();
        }
    }
    public static HumanScaleLayout.Plan spect() { return Camera.PLAN; }

    private void gantry() {
        for(int i:SIDES) {
            box(i*6,1,8,1,4,7,BLUE);
            for(int z : new int[]{8,14}) hoop(0,7,z,5,TILE,BLUE);
            box(i*3,2,6,1,2,4,STEEL);
            box(i*2,4,6,1,1,3,MINT);
            box(i*2,3,7,1,1,2,BLACK_CONCRETE);
            for(int z=5;z<=9;z+=2) put(i,1,z,COPPER);
        }
        put(0,3,7,ORANGE_STAINED_GLASS);
        put(0,1,6,WAXED_EXPOSED_COPPER_BULB);
        for(int x:new int[]{-5,0,5})for(int y:new int[]{2,7,12})
            if((x==0)!=(y==7))put(x,y,8,WAXED_WEATHERED_COPPER_BULB);
        box(-7,1,4,5,3,1,DARK); door(-4,4,STEEL);
        rim(GANTRY,0,7,7);rim(GANTRY,0,7,15);
        gallery(0,10,8,9,BLUE,LIGHT_BLUE_STAINED_GLASS);
        put(-2,3,4,WAXED_COPPER_BULB);
    }

    /** A clear-span canopy. No part below the spring line except the two legs. */
    private void arch(int x,int y,int z,Block stripe) {
        GANTRY.place(x,y,z,Direction.SOUTH,(p,state)->{
            if(p.getY()>=y)blocks.putIfAbsent(p,state);
        });
        for(int s:SIDES)for(int i=1;i<y;i++)
            blocks.putIfAbsent(new BlockPos(x+5*s,i,z),(i==1?stripe:i==y-1?LIGHT:STEEL).defaultBlockState());
    }
    private void injector() {
        for(int x:new int[]{-18,-12,-6,0,6,12})transverse(x,2,37,false);
        rim(SCAN,12,4,14);
        arch(0,4,12,BLUE);
        for(int z=6;z<=11;z++) {
            put(-3,1,z,DARK); put(-3,2,z,z==6||z==11?WAXED_EXPOSED_COPPER_BULB:COPPER);
        }
        put(2,2,6,WAXED_COPPER_BULB);
        put(2,1,6,STEEL);
    }
    static HumanScaleLayout.Plan uprightCyclotron(){
        var d=new FacilityLayout();
        var vault=new com.nucleolab.machine.Vault(Direction.SOUTH,(x,y,z,s)->
                d.blocks.putIfAbsent(new BlockPos(x,y,z),s));
        var shield=com.nucleolab.engfrontier.EngFrontierContent.CYCLOTRON_SELF_SHIELD_WALL.get();
        d.apron(-7,7,16,CYAN_TERRACOTTA);
        d.console(new BlockPos(0,1,3),com.nucleolab.engfrontier.EngFrontierContent.MEDICAL_CYCLOTRON_CONSOLE.get(),
                WHITE_GLAZED_TERRACOTTA);
        // A shielded horseshoe cell with a dogleg service entrance and open viewing cut.
        for(int x=-6;x<=6;x++)for(int z=4;z<=15;z++){
            double r=Math.hypot(x,z-9);
            if(r<=4.95&&r>4.1)d.put(x,0,z,WAXED_CUT_COPPER);
            if(r>6.45||r<5.35||z<9&&Math.abs(x)<4||x<0&&z>=9&&z<=10)continue;
            for(int y=1;y<=5;y++)d.put(x,y,z,y==5?MINT:y==4?TILE:
                    y==3&&z<12?LIGHT_BLUE_STAINED_GLASS:y==1||z>=12?shield:WHITE_CONCRETE);
        }
        vault.ring(0,6,9,5.85,5.85);
        vault.bow(0,4,9,6,3,false,false);
        d.box(-4,1,10,1,3,3,shield);
        d.box(-3,1,12,7,2,1,STEEL_LINER_WALL.get());
        for(int x=-3;x<=3;x++)d.put(x,3,12,Math.abs(x)%3==0?LIGHT:MINT);
        for(int s:SIDES){
            d.box(4*s,1,5,1,4,1,TILE);
            d.put(4*s,4,5,LIGHT);
            d.box(s*4,5,5,1,1,4,MINT);
        }
        // Shield and target plumbing are separate from the 1.91 m magnet.
        com.nucleolab.machine.FieldMeshes.draw("pettrace",Direction.SOUTH,(offset,state)->{
            var p=offset.offset(0,1,9);
            d.blocks.put(p,state);
            d.parts.put(p,state.getBlock());
        });
        d.box(2,1,9,2,1,1,STEEL);
        d.put(2,2,9,COPPER);d.put(3,2,9,HEAVY_CORE);
        d.box(3,1,10,1,2,1,ORANGE_TERRACOTTA);
        d.box(5,1,10,1,4,1,TILE);
        d.put(5,5,10,WAXED_EXPOSED_COPPER_BULB);
        // This window is also the last transparent section of the pharmacy transfer tube.
        d.put(6,5,10,CYAN_STAINED_GLASS);
        com.nucleolab.machine.FieldMeshes.draw("beamport",Direction.SOUTH,
                (p,s)->d.blocks.putIfAbsent(p.offset(3,1,8),s));
        com.nucleolab.machine.FieldMeshes.draw("scan6",Direction.SOUTH,
                (p,s)->d.blocks.putIfAbsent(p.offset(3,1,11),s));
        for(int x=1;x<=3;x++)d.blocks.putIfAbsent(new BlockPos(x,3,9),
                (x==3?ORANGE_STAINED_GLASS:WAXED_CUT_COPPER).defaultBlockState());
        d.put(-3,1,7,DARK);d.put(-3,2,7,WAXED_COPPER_BULB);
        d.box(-3,1,8,1,2,2,CYAN_TERRACOTTA);
        return d.plan();
    }

    private void target() {
        // Return yokes and laminated pole shoes support the split cyclotron magnet.
        posts(0,10,3,2,4,POLISHED_DEEPSLATE);
        for(int y:new int[]{2,4}){
            rim(CRYO,0,y,10);
            for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)
                if(x*x+z*z<=5)blocks.putIfAbsent(new BlockPos(x,y,10+z),
                        (y==2?WAXED_CUT_COPPER:POLISHED_ANDESITE).defaultBlockState());
        }
        rim(CRYO,0,6,10);
        rim(com.nucleolab.machine.ArcSection.Rim.WINDING,0,5,10);
        gallery(0,9,7,7,MINT,WHITE_STAINED_GLASS);
        box(3,1,10,3,1,2,STEEL);
        box(3,2,10,2,1,1,ORANGE_CONCRETE);
        put(5,2,10,HEAVY_CORE);
        box(5,3,10,1,2,1,GLASS);
        put(5,5,10,WAXED_EXPOSED_COPPER_BULB);
    }
    private void tof() {
        // Flight guides pass between four supporting ribs. Leave the live stops untouched.
        posts(0,51,4,3,8,PRISMARINE_BRICKS);
        rim(CROWN,0,9,51);
        rim(CROWN,0,7,51);
        for(int z:new int[]{57,63,69}){
            rim(PORT,0,5,z);
            for(int sign:SIDES)for(int y=1;y<=3;y++)
                blocks.putIfAbsent(new BlockPos(sign,y,z),STEEL.defaultBlockState());
        }
        for(int x:new int[]{6,12})transverse(x,5,51,false);
        // Two independent guides leave the moderator on the service level.
        box(-2,4,49,5,1,5,BLUE_ICE);
        put(0,5,51,LIGHT);
        for(int n : new int[]{16,27}) {
            boolean shortArm=n==16;
            for(int i=1;i<n;i++) {
                int x=shortArm?i:0,z=shortArm?51:51+i;
                if(i>=15) {
                    var point=new BlockPos(x,5,z);
                    parts.remove(point);
                    blocks.put(point,TINTED_GLASS.defaultBlockState());
                } else put(x,5,z,i==3?GOLD_BLOCK:i==5?IRON_BLOCK:TINTED_GLASS);
                if(i==5) { put(x,6,z,COPPER); put(x,4,z,COPPER); }
                if(i%6==0) box(x,1,z,1,4,1,STEEL);
            }
            int x=shortArm?n:0,z=shortArm?51:51+n;
            box(x-1,1,z,3,4,1,shortArm?MINT:BLUE);
            // Movable detector stop. The live monitor checks the actual flight distance.
            blocks.put(new BlockPos(x,5,z),AMETHYST_BLOCK.defaultBlockState());
            parts.remove(new BlockPos(x,5,z));
            for(int s:SIDES) {
                if(shortArm) box(x,5,z+s,1,2,1,LIGHT);
                else box(x+s,5,z,1,3,1,COPPER);
            }
        }
        put(2,2,5,WAXED_COPPER_BULB); put(2,1,5,STEEL);
    }
    private void optics() {
        // Tangents from the two sides of the storage ring. Windows face the aisle.
        for(int s:SIDES) {
            int x=s*69;
            for(int z:new int[]{49,55,60,65})arch(x,4,z,s<0?MINT:ORANGE_CONCRETE);
            for(int i=0;i<=40;i++) {
                int z=90-i;
                if(i>=24) {
                    box(x-4,0,z,9,1,1,STEEL);
                    for(int j:SIDES) {
                        box(x+4*j,1,z,1,4,1,i%5==0?TILE:LIGHT_BLUE_STAINED_GLASS);
                        put(x+4*j,5,z,s<0?MINT:ORANGE_CONCRETE);
                    }
                    if(i%5==0) box(x-3,5,z,7,1,1,TILE);
                }
                if(i%4==0) put(x,1,z,DARK);
                if(i<=35) put(x,2,z,i==27||i==29 ? AMETHYST_BLOCK : COPPER);
            }
            box(x-1,1,55,3,1,2,DARK);
            put(x,2,55,s<0?EMERALD_BLOCK:DIAMOND_BLOCK);
            if(s<0) box(x,2,51,1,1,3,IRON_BLOCK);
            else for(int j=-2;j<=2;j++) box(x+j,1,51+Math.abs(j),1,3,1,ORANGE_STAINED_GLASS);
            put(x,3,55,WAXED_EXPOSED_COPPER_BULB);
        }
        put(2,2,10,WAXED_COPPER_BULB); put(2,1,10,STEEL);
    }
    private void safety() {
        // Separate air intakes flank the emergency systems. Keep the plinth and inspection aisle.
        for(int s:SIDES)rim(PORT,s*10,4,7);
        arch(0,7,6,BLUE);
        for(int s:SIDES) {
            box(6*s,1,8,1,6,2,DARK);
            box(6*s,4,7,1,3,1,WAXED_COPPER_GRATE);
            for(int j=0;j<4;j++) box(10*s,2+j,8,1,1,4,j%2==0?COPPER:BLUE);
            box(10*s,1,8,1,1,4,STEEL);
            box(6*s,7,8,1,1,9,IRON_BLOCK);
        }
        box(-6,7,8,13,1,1,MINT);
        for(int x=-5;x<=5;x+=2) put(x,6,8,LIGHT);
        box(-4,1,12,9,1,5,BLACKSTONE);
        box(-3,1,13,7,1,3,MAGMA_BLOCK);
        box(-2,1,13,5,1,3,GRAY_STAINED_GLASS);
        put(6,3,7,WAXED_COPPER_BULB);
        ContainmentWalk.hall(blocks);
    }
    private void cask() {
        arch(0,8,5,YELLOW_CONCRETE);
        arch(0,8,10,YELLOW_CONCRETE);
        for(int s:SIDES) {
            box(7*s,1,6,1,7,1,STEEL);
            box(7*s,1,9,1,7,1,STEEL);
            box(7*s,8,5,1,1,6,DARK);
        }
        box(-7,8,7,15,1,1,YELLOW_CONCRETE);
        box(2,8,6,3,1,3,ORANGE_CONCRETE);
        for(int y=5;y<=7;y++)blocks.put(new BlockPos(3,y,7),AIR.defaultBlockState());
        for(int y=5;y<=7;y++)blocks.put(new BlockPos(2,y,7),
                (y==5?WAXED_EXPOSED_COPPER_BULB:CHAIN).defaultBlockState());
        box(2,1,6,3,1,3,DARK);
        for(int j=2;j<=4;j++) {
            box(2,j,7,3,1,1,j==3?STEEL:YELLOW_CONCRETE);
            box(3,j,6,1,1,3,j==3?STEEL:YELLOW_CONCRETE);
        }
        put(3,4,7,IRON_BLOCK); put(7,6,6,WAXED_COPPER_BULB);
    }
}
