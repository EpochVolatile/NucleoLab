package com.nucleolab.frontier;

import com.nucleolab.grand20.Grand20Content;
import com.nucleolab.machine.BeamSections;
import com.nucleolab.machine.Vault;
import com.nucleolab.precision.PrecisionContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.StairBlock;
import static com.nucleolab.frontier.FrontierContent.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The previous layouts are still built by HumanScaleLayout.prior for light-blue plinths. */
final class BeamHalls extends FacilityLayout {
    private final Vault vault=new Vault(Direction.SOUTH,(x,y,z,s)->blocks.putIfAbsent(new BlockPos(x,y,z),s));

    private void section(BlockPos p,BlockState s) {
        blocks.put(p,s);
        parts.put(p,s.getBlock());
    }

    static HumanScaleLayout.Plan storageRing() {
        var hall=new BeamHalls();
        hall.apron(-12,12,32,BLUE_CONCRETE);
        hall.console(new BlockPos(0,1,3),PrecisionContent.MUON_G2_RING_CONSOLE.get(),MAGENTA_GLAZED_TERRACOTTA);
        BeamSections.magnet(hall::section);
        // The counters face the central working area. Offset the first pair from the stairs.
        for(int i=0;i<24;i++) {
            double angle=(i+.5)*Math.PI/12;
            int x=(int)Math.round(5.25*Math.sin(angle)),z=20+(int)Math.round(5.25*Math.cos(angle));
            hall.put(x,1,z,POLISHED_DEEPSLATE);
            hall.section(new BlockPos(x,2,z),BeamSections.cell("g2_readout",Direction.SOUTH));
        }
        for(int i=0;i<12;i++) {
            double angle=i*Math.PI/6;
            int x=(int)Math.round(9.35*Math.sin(angle)),z=20+(int)Math.round(9.35*Math.cos(angle));
            if(z==11&&x==0)continue;
            hall.put(x,1,z,SOLENOID_CRYOSTAT_RING.get());
            hall.put(x,2,z,PrecisionContent.MUON_STORAGE_MAGNET.get());
        }
        hall.bridge();
        // Tangential injection channel and a raised overhead crane.
        for(int z=6;z<=19;z++) {
            if(z%3==0)hall.put(9,1,z,POLISHED_ANDESITE);
            hall.put(9,2,z,z%4==0?PrecisionContent.MUON_STORAGE_MAGNET.get():WAXED_CUT_COPPER);
        }
        hall.put(9,3,8,WAXED_COPPER_BULB);
        com.nucleolab.machine.FieldMeshes.draw("kicker",Direction.SOUTH,
                (p,s)->hall.blocks.putIfAbsent(p.offset(8,1,8),s));
        com.nucleolab.machine.FieldMeshes.draw("scan7",Direction.SOUTH,
                (p,s)->hall.blocks.putIfAbsent(p.offset(10,1,8),s));
        // Three exposed kicker sections at the next quarter turn. The walk-up
        // cutaway sits above the yoke to preserve the orbit and the inner counters.
        for(int x:new int[]{-2,0,2}) {
            int centre=x;
            com.nucleolab.machine.FieldMeshes.draw("kickcross",Direction.SOUTH,
                    (p,s)->hall.blocks.putIfAbsent(p.offset(centre,3,27),s));
        }
        // Keep the bridge landing and the centre of the ring clear.
        for(int x:SIDES)com.nucleolab.machine.FieldMeshes.draw(x<0?"scan2":"scan12",Direction.SOUTH,
                (p,s)->hall.blocks.putIfAbsent(p.offset(3*x,1,20),s));
        for(int s:SIDES) {
            for(int z=7;z<=31;z++) {
                int x=12*s;
                boolean rib=(z-7)%6==0;
                for(int y=1;y<=6;y++)hall.put(x,y,z,y==1||y==6?BLUE_CONCRETE:
                        rib?y==5?SEA_LANTERN:IRON_BLOCK:LIGHT_BLUE_STAINED_GLASS);
                hall.put(s*11,6,z,POLISHED_DEEPSLATE);
            }
        }
        for(int z:new int[]{7,13,19,25,31})hall.vault.bow(0,6,z,12,4,false,false);
        for(int x=-11;x<=11;x++) {
            hall.put(x,6,23,x%5==0?SEA_LANTERN:YELLOW_CONCRETE);
            if(Math.abs(x)%5==0)hall.box(x,1,31,1,5,1,QUARTZ_PILLAR);
        }
        hall.box(-2,5,23,4,1,1,POLISHED_DEEPSLATE);
        hall.put(-1,4,23,CHAIN);
        hall.put(-1,3,23,YELLOW_CONCRETE);
        for(int x:new int[]{-8,0,8})hall.box(x,x==0?10:9,7,1,1,25,SMOOTH_QUARTZ_SLAB);
        return hall.plan();
    }

    private void bridge() {
        for(int x=-1;x<=1;x++) {
            for(int step=1;step<=3;step++) {
                section(new BlockPos(x,step,7+step),SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                        .setValue(StairBlock.FACING,Direction.SOUTH));
                section(new BlockPos(x,step,19-step),SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                        .setValue(StairBlock.FACING,Direction.NORTH));
            }
            box(x,3,11,1,1,5,SMOOTH_QUARTZ_SLAB);
        }
        for(int s:SIDES) {
            box(2*s,3,10,1,1,7,YELLOW_CONCRETE);
            box(2*s,4,10,1,1,7,IRON_BARS);
            for(int z:new int[]{10,16})box(2*s,1,z,1,2,1,POLISHED_ANDESITE);
        }
    }

    static HumanScaleLayout.Plan propulsion() {
        var hall=new BeamHalls();
        hall.apron(-8,8,28,CYAN_CONCRETE);
        hall.console(new BlockPos(0,1,3),Grand20Content.NEP_THRUSTER_CONSOLE.get(),MAGENTA_GLAZED_TERRACOTTA);
        // VF-5 envelope. A cutaway exposes the balance on the operator's right.
        for(int z=7;z<=25;z++) {
            boolean flange=z==7||z==12||z==18||z==24;
            for(int x=-2;x<=2;x++)for(int y=-2;y<=2;y++) {
                var state=BeamSections.barrel(z==25?"cap":flange?"flange":"skin",x,y);
                if(state==null)continue;
                if(x>0&&y>=-1&&y<=1&&z>=8&&z<=11)continue;
                if(x==2&&y==0&&z>=14&&z<=16)hall.put(x,y+4,z,LIGHT_BLUE_STAINED_GLASS);
                else hall.section(new BlockPos(x,y+4,z),state);
            }
            if(flange) {
                hall.box(-2,1,z,5,1,1,POLISHED_DEEPSLATE);
                for(int s:SIDES)hall.box(3*s,1,z,1,2,1,CYAN_CONCRETE);
            }
        }
        hall.section(new BlockPos(0,2,10),BeamSections.cell("xe_support",Direction.SOUTH));
        hall.section(new BlockPos(0,3,10),BeamSections.cell("xe_balance",Direction.SOUTH));
        hall.section(new BlockPos(0,4,10),BeamSections.cell("xe_head",Direction.SOUTH));
        hall.box(0,1,9,1,1,3,POLISHED_ANDESITE);
        hall.put(1,1,10,Grand20Content.XENON_HALL_THRUSTER_RING.get());
        for(int z:new int[]{9,13,16,19,22}) {
            hall.box(-4,1,z,1,1,1,STEEL_LINER_WALL.get());
            hall.put(-4,2,z,SPACE_RADIATOR_PANEL.get());
            hall.box(-4,3,z,2,1,1,WAXED_CUT_COPPER);
        }
        hall.box(-5,1,8,1,1,16,IRON_BLOCK);
        hall.put(3,3,7,WAXED_COPPER_BULB);
        for(int s:SIDES) {
            for(int z:new int[]{6,12,18,25})hall.vault.column(7*s,z,1,7,Vault.STEEL);
            hall.box(7*s,7,6,1,1,20,BLUE_CONCRETE);
            hall.box(5*s,0,6,1,1,20,YELLOW_CONCRETE);
        }
        for(int z:new int[]{6,12,18,25})hall.vault.bow(0,7,z,7,2,false,false);
        hall.box(0,9,6,1,1,20,SMOOTH_QUARTZ_SLAB);
        // Service catwalk at the open section and viewing ports.
        for(int z=8;z<=17;z++) {
            hall.box(4,2,z,2,1,1,z%4==0?SEA_LANTERN:SMOOTH_STONE);
            hall.put(6,2,z,YELLOW_CONCRETE);
            hall.put(6,3,z,IRON_BARS);
            if(z%3==0)hall.put(5,1,z,POLISHED_ANDESITE);
        }
        for(int x:new int[]{4,5})for(int step=1;step<=2;step++)
            hall.section(new BlockPos(x,step,5+step),POLISHED_ANDESITE_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING,Direction.SOUTH));
        return hall.plan();
    }
}
