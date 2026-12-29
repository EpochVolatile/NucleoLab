package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.advanced.AdvancedContent;
import com.nucleolab.metrology.*;
import com.nucleolab.sample.SampleContent;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.SlabBlock;

import static com.nucleolab.metrology.MetrologyContent.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The scale institute replaces only the centre of a newly constructed scale plot. */
final class StandardsCampus {
    private final Map<BlockPos,BlockState> plan=new LinkedHashMap<>();
    private final BlockPos base;
    private final Direction forward;

    private StandardsCampus(BlockPos base, Direction forward) {
        this.base=base;
        this.forward=forward;
    }

    private BlockPos at(int x,int y,int z) {
        return StandardsRoom.at(base,forward,new BlockPos(x,y,z));
    }

    private void put(int x,int y,int z,Block block) {
        plan.put(at(x,y,z),block.defaultBlockState());
    }

    private void sign(int x,int z) {
        plan.put(at(x,1,z), WARPED_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION,
                RotationSegment.convertToSegment(forward.getOpposite())));
    }

    private com.nucleolab.machine.Vault roof() {
        return new com.nucleolab.machine.Vault(forward,(x,y,z,state)->{
            if(Math.abs(x)<=22&&z>=1&&z<=49)plan.putIfAbsent(at(x,y,z),state);
        });
    }

    private void arcade(){
        var v=roof();
        var gold=new com.nucleolab.machine.Vault.Finish(SMOOTH_QUARTZ,GOLD_BLOCK,WHITE_STAINED_GLASS);
        var metal=new com.nucleolab.machine.Vault.Finish(POLISHED_ANDESITE,SMOOTH_QUARTZ,LIGHT_BLUE_STAINED_GLASS);
        v.barrel(0,4,1,2,3,15,5,false,metal);
        v.barrel(0,4,28,2,3,19,5,false,metal);
        for(int z:new int[]{2,8,14,29,33,41,46})
            for(int s:new int[]{-1,1})v.column(s*2,z,1,4,metal);
        for(int z:new int[]{22,36}) {
            v.barrel(-21,5,z,2,2,42,6,true,metal);
            for(int x:new int[]{-21,-12,12,21})v.column(x,z-1,1,5,metal);
        }
        v.lantern(0,9,22,8,7,5,2,12,0,gold);
        v.ring(0,8,22,8,7);
        v.rim(com.nucleolab.machine.ArcSection.Rim.FLANGE,0,15,22);
        for(int s:new int[]{-1,1}){
            for(int t:new int[]{-1,1}){
                v.column(s*2,22+6*t,1,8,gold);
                v.strut(s*2,7,22+6*t,s*6,9,22+4*t,SMOOTH_QUARTZ);
            }
            v.bow(0,5,22+2*s,8,4,false,false);
        }
        v.lantern(-16,5,13,4,5,3,2,6,0,metal);
    }

    private void canopy(StandardsRoom r,int left,int right,int front,int end){
        var v=roof();
        int x=(left+right)>>1, span=(right-left+1)/2, middle=(front+end)/2;
        var steel=new com.nucleolab.machine.Vault.Finish(POLISHED_ANDESITE,SMOOTH_QUARTZ,WHITE_STAINED_GLASS);
        if(r.rail()) {
            v.barrel(x,5,front,span,4,end-front,4,false,steel);
            v.bow(x,5,front-1,span,4,false,false);
            for(int z=front+1;z<end;z+=4)v.set(x,10,z,GOLD_BLOCK);
        } else {
            boolean tall=r==StandardsRoom.BATH||r==StandardsRoom.TDCR||r==StandardsRoom.HPGE;
            var cap=new com.nucleolab.machine.Vault.Finish(SMOOTH_QUARTZ,tall?GOLD_BLOCK:WAXED_CUT_COPPER,
                    tall?WHITE_STAINED_GLASS:LIGHT_BLUE_STAINED_GLASS);
            v.lantern(x,5,middle,span,(end-front+1)/2,tall?4:3,2,tall?8:6,0,cap);
            v.ring(x,5,middle,span+.4,(end-front)*.5+.4);
            if(tall)v.rim(com.nucleolab.machine.ArcSection.Rim.FLANGE,x,10,middle);
        }
        v.bow(r.x,3,front,2,1.7,false,false);
    }

    private void court() {
        for (int x=-22;x<=22;x++) for (int z=1;z<=49;z++) {
            if(Math.hypot(Math.max(0,Math.abs(x)-17),Math.max(0,Math.abs(z-25)-19))>5.3)continue;
            boolean lane=z==22 || z==36 || Math.abs(x)==1 || Math.abs(x)==12;
            put(x,0,z,lane ? (Math.floorMod(x+z,6)==0 ? SEA_LANTERN : CYAN_TERRACOTTA)
                    : Math.abs(x)==22 || z==49 ? POLISHED_DEEPSLATE : SMOOTH_STONE);
        }
        for(int x=-1;x<=1;x++)
            plan.put(at(x,0,1),POLISHED_ANDESITE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,forward));
        for(int side:new int[]{-1,1}) {
            for (int z=3;z<=20;z++) {
                for(int x=16;x<=19;x++) put(side*x,0,z,z%6==0 ? SEA_LANTERN : LIGHT_BLUE_STAINED_GLASS);
                if (z%6==3) for(int x=16;x<=19;x++) put(side*x,1,z,SMOOTH_QUARTZ_SLAB);
                if (z%6==5) {
                    for(int y=1;y<=4;y++) put(side*20,y,z,y==4 ? SEA_LANTERN : ANDESITE_WALL);
                    put(side*20,5,z,DARK_PRISMARINE_SLAB);
                }
            }
        }
        // Separate service bay, with its own entrance next to the X-ray control room.
        for(int x=-20;x<=-13;x++) for(int z=8;z<=18;z++) {
            put(x,0,z,SMOOTH_STONE);
            if((x==-20||x==-13)&&(z==8||z==18))continue;
            for(int y=1;y<5;y++) {
                boolean edge=x==-20 || x==-13 || z==8 || z==18;
                if (edge && !(z==8 && (x==-17 || x==-16) && y<=3))
                    put(x,y,z,y==4?CYAN_CONCRETE:y==1?POLISHED_DEEPSLATE:GLASS);
            }
        }
        for(int z=10;z<=16;z+=2) {
            for(int y=1;y<=3;y++) put(-19,y,z,y==2?BLACK_CONCRETE:IRON_BLOCK);
            put(-18,3,z,END_ROD);
            put(-14,1,z,SMOOTH_QUARTZ);
            put(-14,2,z,OXIDIZED_COPPER);
            put(-16,5,z,SEA_LANTERN);
        }
        sign(-14,7);
        for (int x:new int[]{-18,-15,-14})
            plan.put(at(x,1,9),BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING,forward.getOpposite()));
        sign(-1,2);
        sign(1,2);
    }

    private void fitting(String id,int x,int y,int z){
        var root=at(x,y,z);
        com.nucleolab.machine.FieldMeshes.draw(id,forward,(p,state)->
                plan.putIfAbsent(StandardsRoom.at(root,forward,p),state));
    }

    private void references(StandardsRoom lab){
        int x=lab.x,z=lab.desk();
        if(lab.rail()){
            // Independent of the swept table, including its transverse detector path.
            int side=x+lab.trackEdge()+1;
            int start=z+lab.trackEnd();
            for(int i=0;i<=(lab==StandardsRoom.XRAY?4:7);i++){
                put(side,0,start-i,i%2==0?lab.accent:WHITE_CONCRETE);
                if(i==0)fitting("nzero",side,1,start);
                else fitting("dock"+i,side,1,start-i);
            }
            for(int i=0;i<3;i++)put(x+lab.trackEdge()+1,1+i,z+lab.trackEnd()+1,
                    i==1?SEA_LANTERN:lab.accent);
            if(lab==StandardsRoom.XRAY){
                for(int dx:new int[]{-2,-1,1,2})fitting("surveyport",x+dx,3,z+10);
            }else{
                fitting("surveyport",x,3,z+14);
                for(int dx:new int[]{-1,1})put(x+dx,3,z+14,WAXED_COPPER_GRATE);
            }
            return;
        }
        switch(lab){
            case FREE_AIR -> fitting("surveyport",x-3,1,z+3);
            case GRAPHITE -> fitting("cavitycut",x-2,1,z+2);
            case WATER -> fitting("thermostat",x-1,1,z+3);
            case BATH -> fitting("bathpump",x+2,1,z+3);
            case COINCIDENCE -> fitting("vialset",x-2,1,z+3);
            case TDCR -> fitting("tdcrcut",x-2,1,z+2);
            case WELL -> fitting("specimenwell",x-1,1,z+3);
            case HPGE -> fitting("vialset",x+2,1,z+4);
            default -> throw new IllegalArgumentException(lab.code);
        }
    }

    private void badge(ServerLevel level,StandardsRoom lab){
        var lines=switch(lab){
            case XRAY -> new String[]{"X · 4 轴","0.60–4.60 m"};
            case GAMMA -> new String[]{"γ · 单轴","1.00–7.00 m"};
            case FREE_AIR -> new String[]{"Plate gap","极距 200 mm"};
            case GRAPHITE -> new String[]{"Ø53.4 mm","左剖面 ×10"};
            case WATER -> new String[]{"Water cube","水箱 300 mm"};
            case BATH -> new String[]{"Bath Ø980 mm","球心测量管"};
            case COINCIDENCE -> new String[]{"2 × NaI(Tl)","Ø76 × 127 mm"};
            case TDCR -> new String[]{"3 PMT · 120°","左侧放大示意"};
            case WELL -> new String[]{"Ø61 × 254 mm","参考井 · 剖面"};
            case HPGE -> new String[]{"747 shield","Ø508 × 635 mm"};
        };
        label(level,lab.x+2,lab.front+1,lab.code,lab.title,lines[0],lines[1]);
    }

    private void outfit(ReferenceStation station,int x,int z,Block band) {
        // Keep a clear walk-up path between the controls and the front of each instrument.
        switch(station) {
            case FREE_AIR -> {
                for(int k=0;k<6;k++) put(x+3,1,z+k,k%2==0?IRON_BLOCK:POLISHED_ANDESITE);
                for(int k=0;k<3;k++) put(x-3,1,z+4+k,CUT_COPPER_SLAB);
                for(int k=-2;k<=2;k++) put(x+k,4,z+3,k==0?SEA_LANTERN:WHITE_CONCRETE);
                put(x+3,2,z+3,BLACK_CONCRETE);
            }
            case GRAPHITE -> {
                for(int k=2;k<=6;k++) {
                    put(x-1,0,z+k,POLISHED_BLACKSTONE);
                    put(x+1,0,z+k,POLISHED_BLACKSTONE);
                }
                for(int k=-1;k<=1;k++) put(x+k,4,z+6,GRAY_CONCRETE);
                for(int k:new int[]{-1,1}) for(int y=1;y<=3;y++)
                    put(x+k,y,z+6,y==2?POLISHED_DEEPSLATE:LIGHT_GRAY_CONCRETE);
                put(x+2,1,z+4,SMOOTH_STONE_SLAB);
            }
            case WATER -> {
                for(int k=2;k<=6;k++) put(x+3,1,z+k,QUARTZ_PILLAR);
                for(int k=0;k<4;k++) put(x-2,1,z+k,SMOOTH_QUARTZ);
                for(int y=2;y<=3;y++) put(x+3,y,z+5,y==2?BLUE_CONCRETE:IRON_BLOCK);
                for(int k=-1;k<=2;k++) put(x+k,1,z+6,SMOOTH_QUARTZ_SLAB);
                put(x+3,2,z+3,CAULDRON);
            }
            case BATH -> {
                // Rear reservoir bay with access on the left.
                for(int k=-1;k<=4;k++) for(int y=1;y<=4;y++)
                    put(x+k,y,z+5,y==1?OXIDIZED_COPPER:y==4?POLISHED_ANDESITE:GLASS);
                for(int k=-2;k<=3;k++) put(x+k,0,z+5,OXIDIZED_CUT_COPPER);
                for(int k=1;k<=4;k++) put(x+4,1,z+k,k%2==0?IRON_BLOCK:SMOOTH_STONE_SLAB);
                put(x,4,z+3,CHAIN);
            }
            case COINCIDENCE -> {
                for(int k=-2;k<=1;k++) put(x+k,1,z+6,IRON_BLOCK);
                for(int k=2;k<=5;k++) put(x-3,1,z+k,POLISHED_ANDESITE);
                for(int k=-2;k<1;k++) put(x+k,4,z+4,k==-1 ? SEA_LANTERN:RED_TERRACOTTA);
                put(x+1,1,z+3,SMOOTH_QUARTZ);
                put(x+2,1,z+3,SMOOTH_QUARTZ);
            }
            case TDCR -> {
                for(int k=-3;k<=2;k++) {
                    put(x+k,5,z+3,k==0?SEA_LANTERN:BLACK_CONCRETE);
                    if (k>=-1) put(x+k,1,z+5,POLISHED_BLACKSTONE);
                }
                for(int k=2;k<=5;k++) for(int y=2;y<=4;y++) {
                    put(x-4,y,z+k,y==4?band:TINTED_GLASS);
                    put(x+3,y,z+k,y==4?band:TINTED_GLASS);
                }
                put(x-3,1,z+3,SMOOTH_STONE_SLAB);
            }
            case WELL -> {
                for(int k=2;k<=5;k++) put(x-2,1,z+k,SMOOTH_QUARTZ);
                for(int k=3;k<=5;k++) {
                    put(x+2,1,z+k,SMOOTH_QUARTZ);
                    put(x+2,2,z+k,k==4?CAULDRON:SMOOTH_QUARTZ_SLAB);
                }
                put(x-2,2,z+4,LIGHT_GRAY_CONCRETE);
                put(x-2,2,z+5,CAULDRON);
                put(x-1,1,z+5,SMOOTH_QUARTZ);
            }
            case HPGE -> {
                for(int k=1;k<=7;k++) {
                    put(x+4,1,z+k,POLISHED_ANDESITE);
                    put(x+4,2,z+k,k%3==1?BLACK_CONCRETE:GRAY_CONCRETE);
                }
                for(int k=-3;k<=3;k++) put(x+k,1,z+8,SMOOTH_STONE_SLAB);
                for(int k=-1;k<=1;k++) put(x+k,5,z+4,k==0?SEA_LANTERN:POLISHED_DEEPSLATE);
                for(int k=4;k<=6;k++) put(x-3,1,z+k,IRON_BLOCK);
                put(x+2,1,z+5,LIGHT_BLUE_TERRACOTTA);
                put(x+2,2,z+5,SMOOTH_STONE_SLAB);
            }
        }
    }

    private void room(StandardsRoom r) {
        var station=ReferenceStation.of(r);
        int cx=r.x, z0=r.front, end=z0+(station==null?r.depth():station.depth)-1;
        int left=cx-(station==null?4:station.left), right=cx+(station==null?r.right():station.right);
        for(int z=z0;z<=end;z++) for(int x=left;x<=right;x++) {
            boolean side=x==left || x==right;
            boolean corner=side && (z==z0 || z==end);
            if(corner)continue;
            boolean edge=side || z==z0 || z==end
                    || (x==left+1||x==right-1)&&(z==z0+1||z==end-1)&&!r.rail();
            boolean post=side && (z-z0)%5==0;
            boolean doorway=z==z0 && (x==cx-1 || x==cx);
            put(x,0,z,edge?POLISHED_DEEPSLATE:x==cx-2? r.accent:SMOOTH_STONE);
            if(edge) for(int y=1;y<=5;y++) {
                if (doorway && y<=3) continue;
                Block wall=post ? POLISHED_ANDESITE : y==1 ? SMOOTH_QUARTZ :
                        y==5 ? SMOOTH_QUARTZ : z==end ? LIGHT_GRAY_CONCRETE : LIGHT_BLUE_STAINED_GLASS;
                if (doorway) wall=y==4?SEA_LANTERN:r.accent;
                put(x,y,z,wall);
            }
            if(r==StandardsRoom.GAMMA && !edge) {
                plan.put(at(x,5,z),SMOOTH_STONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE,SlabType.TOP));
            }
        }
        canopy(r,left,right,z0,end);
        for (int i=0;i<=r.ordinal();i++) put(left+1+i%6,4-i/6,end,r.accent);
        for (int x : new int[]{left+1,right-1})
            for(int z=z0+2;z<end;z+=4) put(x,4,z,SEA_LANTERN);
        int desk=r.desk();
        if (r.rail()) {
            for(int x=left+1;x<right;x++) for(int y=1;y<=4;y++) {
                if (x==cx-3 && y<4) continue;
                put(x,y,desk+2,y==2 || y==3 ? LIGHT_BLUE_STAINED_GLASS : SMOOTH_QUARTZ);
            }
            for (int z=desk+4;z<end;z++) {
                put(cx-3,0,z,z%2==0 ? YELLOW_CONCRETE : BLACK_CONCRETE);
                if(z%2==0) put(right,3,z,r.accent);
            }
            for(int y=1;y<=3;y++) put(cx-2,y,end-1,y==2?BLACK_CONCRETE:IRON_BLOCK);
            for(int x=-1;x<=1;x++) put(cx+x,3,end-1,r.accent);
            put(cx+1,1,desk,SMOOTH_QUARTZ_SLAB);
            put(cx-1,1,desk,SMOOTH_QUARTZ_SLAB);
        } else {
            outfit(station,cx,desk,r.accent);
        }
        sign(cx+2,z0+1);
        references(r);
        var console=at(cx,1,desk);
        plan.put(console,r.console().defaultBlockState());
        (station==null?r.parts():station.plan()).forEach((offset,block)->{
            if (block!=AIR) plan.put(StandardsRoom.at(console,forward,offset),
                    block instanceof ReferenceHeadBlock head?head.facing(forward):block.defaultBlockState());
        });
    }

    private void label(ServerLevel level,int x,int z,String a,String b,String c,String d) {
        if (level.getBlockEntity(at(x,1,z)) instanceof SignBlockEntity sign) {
            var text=new SignText().setHasGlowingText(true).setColor(DyeColor.WHITE);
            String[] lines={a,b,c,d};
            for(int i=0;i<4;i++) text=text.setMessage(i,Component.literal(lines[i]));
            sign.setText(text,true);
            sign.setChanged();
        }
    }

    private void commission(CommandSourceStack source, StandardsRoom lab) {
        var level=source.getLevel();
        BlockPos pos=at(lab.x,1,lab.desk());
        var station=(StandardsBench)level.getBlockEntity(pos);
        if (lab.rail()) station.install(lab,forward);
        else station.installReference(lab,forward);
        var items=station.inventory();
        switch(lab) {
            case XRAY,GAMMA -> {
                items.setStackInSlot(0,new ItemStack(lab==StandardsRoom.XRAY?AdvancedContent.TLD_BADGE.get():AdvancedContent.OSL_BADGE.get()));
                items.setStackInSlot(1,new ItemStack(ISO_WATER_PHANTOM.get()));
            }
            case BATH -> {
                items.setStackInSlot(0,SampleContent.sample("cf252"));
                items.setStackInSlot(1,new ItemStack(MNSO4_BATH_SOLUTION.get()));
            }
            case COINCIDENCE,TDCR -> items.setStackInSlot(0,SampleContent.sample(lab==StandardsRoom.TDCR?"h3":"co60"));
            case WELL -> items.setStackInSlot(0,SampleContent.sample("tc99m"));
            case HPGE -> {
                ((ClinicalCalibratorBlockEntity)station).configureHpgeTcs(15,true,true);
                items.setStackInSlot(0,SampleContent.sample("co60"));
            }
            default -> { }
        }
        items.setStackInSlot(items.getSlots()-2,new ItemStack(CALIBRATION_CERTIFICATE.get(),4));
        badge(level,lab);
        source.sendSuccess(()->Component.translatable("met.nucleolab.station.hall",lab.code,pos.getX(),pos.getY(),pos.getZ()),false);
    }

    private void supplies(ServerLevel level,int x,ItemStack... stock) {
        if (level.getBlockEntity(at(x,1,9)) instanceof net.minecraft.world.level.block.entity.BarrelBlockEntity bin)
            for (int i=0;i<stock.length;i++) bin.setItem(i,stock[i]);
    }

    static int build(CommandSourceStack source) throws CommandSyntaxException {
        var player=source.getPlayerOrException();
        var b=new StandardsCampus(player.blockPosition(),player.getDirection());
        BlockPos obstruction=ScaleSites.obstruction(player,b.at(-22,0,1),b.at(22,15,49));
        if(obstruction!=null) {
            source.sendFailure(Component.translatable("command.nucleolab.blocked",obstruction.getX(),obstruction.getY(),obstruction.getZ()));
            return 0;
        }
        b.court();
        for(var lab:StandardsRoom.values()) b.room(lab);
        b.arcade();
        if(!PlannedPlacement.place(source,player.serverLevel(),b.plan)) return 0;
        return PlannedPlacement.finish(() -> {
            var level=player.serverLevel();
            b.label(level,-14,7,"SERVICE","X · 01","备品与仪表","←");
            b.supplies(level,-18,new ItemStack(CALIBRATION_CERTIFICATE.get(),16),new ItemStack(ISO_WATER_PHANTOM.get()),
                    new ItemStack(AdvancedContent.TLD_BADGE.get()),new ItemStack(AdvancedContent.OSL_BADGE.get()),
                    new ItemStack(com.nucleolab.radiation.RadiationContent.GEIGER.get()));
            b.supplies(level,-15,new ItemStack(CALIBRATION_CERTIFICATE.get(),16),SampleContent.sample("eu152"),
                    SampleContent.sample("co60"),SampleContent.sample("h3"),SampleContent.sample("tc99m"),SampleContent.sample("f18"));
            b.supplies(level,-14,new ItemStack(CALIBRATION_CERTIFICATE.get(),16),new ItemStack(MNSO4_BATH_SOLUTION.get()),
                    new ItemStack(AMBE_NEUTRON_SOURCE.get()),SampleContent.sample("cf252"),new ItemStack(SHADOW_CONE_ASSEMBLY.get()),
                    new ItemStack(CADMIUM_FOIL_COVER.get()),new ItemStack(com.nucleolab.ic.IcContent.GOLD_ACTIVATION_FOIL.get()));
            b.label(player.serverLevel(),-1,2,"← X · 01","03–06 ↑","07–10 ↑","计量基准院");
            b.label(player.serverLevel(),1,2,"02 · γ →","03–06 ↑","07–10 ↑","METROLOGY");
            for(var lab:StandardsRoom.values()) b.commission(source,lab);
            return 1;
        });
    }
}
