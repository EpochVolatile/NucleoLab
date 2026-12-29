package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.accelerator.*;
import com.nucleolab.advanced.AdvancedContent;
import com.nucleolab.advancedeng.*;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.engfrontier.MedicalCyclotronBlockEntity;
import com.nucleolab.frontier.*;
import com.nucleolab.fuel.FuelContent;
import com.nucleolab.machine.InstrumentBlock;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.megascience.*;
import com.nucleolab.metrology.*;
import com.nucleolab.physics.megascience.OnionColliderSimulator.PhysicsChannel;
import com.nucleolab.physics.megascience.SynchrotronLightSimulator.InsertionDevice;
import com.nucleolab.physics.megascience.CosmicAndRibSimulator.RibTargetMode;
import com.nucleolab.physics.metrology.ActivityStandardsSimulator.ClinicalNuclide;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.sample.SampleContent;
import com.nucleolab.oncology.Clinic;
import com.nucleolab.oncology.ClinicalBay;
import com.nucleolab.oncology.FlashSuite;
import com.nucleolab.oncology.Station;
import com.nucleolab.oncology.StationTop;
import com.nucleolab.machine.FieldMeshes;
import java.util.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RotationSegment;

import static com.nucleolab.accelerator.AcceleratorContent.*;
import static com.nucleolab.advancedeng.AdvancedEngContent.*;
import static com.nucleolab.megascience.MegascienceContent.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Assemble the court and all wings in one transaction-sized placement plan. */
public final class ResearchCampus {
    private final ServerLevel level;
    private final ServerPlayer player;
    private final CommandSourceStack source;
    private final Direction f;
    private final BlockPos base;
    private final Map<BlockPos,BlockState> plan=new LinkedHashMap<>();
    private final List<Runnable> setup=new ArrayList<>();
    private final Map<BlockPos,Direction> halls=new LinkedHashMap<>();
    private final Map<BlockPos,BlockPos> desks=new LinkedHashMap<>();
    private final Set<String> assembled=new LinkedHashSet<>();
    private final List<BlockPos[]> plots=new ArrayList<>();
    private int left,right,front,back,height;
    private static final List<String> SITES=List.of("nuclear_medicine_center","accelerator_isotope_center",
            "megascience_park","nuclear_city","pet_ct_suite","mri_3t_suite","spect_suite","proton_gantry",
            "medical_cyclotron","linac_ring","csns_hall","ssrf_ring","containment_dome","fuel_canyon");

    public record Wing(String name,int x,int z,int deskX) {}
    private static final Map<String,List<String>> GROUPS=Map.ofEntries(
            Map.entry("quantum_nuclear_lab",List.of("penning_trap","wu_cryostat","alpha_g_tower")),
            Map.entry("precision_frontier_wing",List.of("neutron_sans","ucn_bottle","muon_g2_ring")),
            Map.entry("quantum_bio_wing",List.of("mri_3t_suite","radiobiology_lab","th229_nuclear_clock")),
            Map.entry("nuclear_history_museum",List.of("oklo_reactor","ams_facility","cp1_pile")),
            Map.entry("nobel_hall",List.of("super_k_tank","bubble_chamber","pound_rebka_tower")),
            Map.entry("engineering_frontier_hall",List.of("medical_cyclotron","divertor_testbed","msr_chemistry_loop")),
            Map.entry("advanced_lab",List.of("penning_trap","wu_cryostat")),
            Map.entry("detector_park",List.of("onion_collider","muography_telescope")),
            Map.entry("applied_nuclear_park",List.of("gamma_bunker","mmrtg_chamber")),
            Map.entry("grand_20_sanctuary",List.of("legend_ge76","spi_mitigator")),
            Map.entry("centennial_pavilion",List.of("muography_telescope","tritium_plant")),
            Map.entry("civilization_pavilion",List.of("heavy_water_tower","nuclear_desalination","aneutronic_frc")),
            Map.entry("frontier_spaceport",List.of("ntr_rocket","nep_thruster_bay")),
            Map.entry("cosmos_antimatter_dome",List.of("solar_core_lab","ligo_kilonova")));
    private static final Set<String> PRECISION=Set.of(
            "spi_mitigator","aneutronic_frc",
            "penning_trap","wu_cryostat","ucn_bottle","alpha_g_tower",
            "radiobiology_lab","th229_nuclear_clock","ams_facility","bubble_chamber",
            "neutron_sans","gamma_bunker","divertor_testbed","msr_chemistry_loop",
            "legend_ge76","nep_thruster_bay","muon_g2_ring");
    static boolean handles(String name) {
        return SITES.contains(name)||GROUPS.containsKey(name)||PRECISION.contains(name);
    }

    /** Work from the extents of each real drawing. The centre aisle stays clear even
     * with asymmetric beamlines and the tall underground detector cutaway. */
    public static List<Wing> wings(String site) {
        var names=GROUPS.get(site);
        if(names==null)return List.of();
        int z=site.equals("detector_park")?42:site.equals("advanced_lab")?40:24;
        int start=-3,end=3;
        if(names.size()==3){
            var center=ScaleSites.halls(names.get(1)).getFirst().plan();
            start=center.left()-5;end=center.right()+5;
        }
        var a=names.getFirst();var b=names.getLast();
        var left=new Wing(a,start-ScaleSites.halls(a).getFirst().plan().right(),z,-8);
        var right=new Wing(b,end-ScaleSites.halls(b).getFirst().plan().left(),z,8);
        return names.size()==2?List.of(left,right):List.of(left,new Wing(names.get(1),0,z,0),right);
    }

    private static String legend(String key) {
        return switch(key) {
            case "penning_trap" -> "7 T /离子回旋阱";
            case "wu_cryostat" -> "10 mK /吴氏杜瓦";
            case "alpha_g_tower" -> "ALPHA-g /反氢落塔";
            case "neutron_sans" -> "SANS /滑动探测筒";
            case "ucn_bottle" -> "UCN /双法测寿命";
            case "muon_g2_ring" -> "g−2 /缪子环";
            case "mri_3t_suite" -> "3 T /核磁共振";
            case "radiobiology_lab" -> "LET /细胞微束";
            case "th229_nuclear_clock" -> "229Th /核光钟";
            case "oklo_reactor" -> "Oklo /天然堆";
            case "ams_facility" -> "AMS /靶轮测年";
            case "cp1_pile" -> "CP-1 /石墨堆";
            case "super_k_tank" -> "SK /水切伦科夫";
            case "bubble_chamber" -> "LH₂ /气泡室";
            case "pound_rebka_tower" -> "57Fe /引力红移";
            case "medical_cyclotron" -> "18F /医用回旋";
            case "divertor_testbed" -> "W /偏滤器";
            case "msr_chemistry_loop" -> "FLiBe /熔盐化学";
            case "onion_collider" -> "Higgs /对撞谱仪";
            case "muography_telescope" -> "μ /缪子成像";
            case "gamma_bunker" -> "Co-60 /工业辐照";
            case "mmrtg_chamber" -> "RTG /同位素电池";
            case "legend_ge76" -> "76Ge /双贝塔";
            case "spi_mitigator" -> "SPI /碎丸注入";
            case "tritium_plant" -> "D-T /氚循环";
            case "heavy_water_tower" -> "D₂O /重水塔";
            case "nuclear_desalination" -> "CHP /核能海淡";
            case "aneutronic_frc" -> "FRC /场反位形";
            case "ntr_rocket" -> "NTR /火箭试车";
            case "nep_thruster_bay" -> "NEP /离子推进";
            case "ligo_kilonova" -> "LIGO /引力波";
            case "solar_core_lab" -> "Solar /太阳核反应";
            default -> key;
        };
    }

    private com.nucleolab.machine.Vault shell() {
        return new com.nucleolab.machine.Vault(f,(x,y,z,state)->plan.putIfAbsent(at(x,y,z),state));
    }

    private void gallery(String site) throws CommandSyntaxException {
        var edge=switch(site){
            case "quantum_nuclear_lab","quantum_bio_wing","precision_frontier_wing" -> CYAN_CONCRETE;
            case "nuclear_history_museum","nobel_hall" -> WAXED_CUT_COPPER;
            case "detector_park","advanced_lab" -> BLUE_CONCRETE;
            default -> ORANGE_CONCRETE;
        };
        court(site);
        var row=wings(site);
        int far=row.getFirst().z();
        walk(row.getFirst().x()-3,row.getLast().x()+3,far-4,far,edge);
        walk(-4,4,18,far-4,edge);
        if(site.equals("advanced_lab")||site.equals("detector_park"))labs(site.equals("advanced_lab"));
        for(var w:row) {
            wing(w.name(),w.x(),w.z(),1,w.deskX(),6,legend(w.name()));
            if(site.equals("centennial_pavilion")||site.equals("civilization_pavilion")
                    ||site.equals("engineering_frontier_hall")||site.equals("nuclear_history_museum")
                    ||site.equals("precision_frontier_wing")||site.equals("quantum_bio_wing")){
                new SurveyGallery(plan,at(w.x(),0,w.z()),f).annex(w.name());
                if(w.name().equals("ams_facility"))label(at(w.x()+3,1,w.z()+2),f,"¹⁴C · AMS/半衰期/5 730 yr/测年 · Dating");
                if(w.name().equals("mri_3t_suite"))label(at(w.x()+4,1,w.z()+3),f,"NMR /Sample rack/科研样品架/非临床");
            }
            if(site.equals("nobel_hall")){
                if(w.name().equals("bubble_chamber"))plot(w.x()-8,w.x()+8,w.z()+3,w.z()+14,11);
                if(w.name().equals("pound_rebka_tower"))plot(w.x()-4,w.x()+4,w.z()+7,w.z()+11,25);
                new DetectorFittings(plan,at(w.x(),0,w.z()),f).museum(w.name());
            }
            label(at(w.x()-2,1,w.z()-1),f,legend(w.name()));
            int z=w.z()-2,x=w.x();
            plot(x-4,x+4,z-2,z+1,10);
            var roof=shell();
            var shape=Atrium.forSite(site);
            var fin=shape.finish();
            roof.barrel(x,3,z-2,3,shape.rise()>=6?5:4,3,3,false,fin);
            for(int side:new int[]{-1,1}){
                for(int k=-2;k<=1;k++)roof.set(x+side*3,0,z+k,fin.band());
                roof.column(x+side*3,z-1,1,3,fin);
                roof.column(x+side*3,z+1,1,3,fin);
            }
        }
        if(site.equals("advanced_lab")){
            plot(-15,15,40,48,7);
            new DetectorFittings(plan,at(0,0,0),f).intake();
            label(at(-5,1,29),f,"样品接收/Intake/密封样品");
            label(at(5,1,29),f,"转运架/Transfer/待测样品");
        }
        // A transverse barrel between successive vestibules spans the whole
        // walk. Its uprights sit on the verges, leaving three lanes clear.
        var fin=Atrium.forSite(site).finish();
        var roof=shell();
        for(int i=1;i<row.size();i++){
            int start=row.get(i-1).x()+3,end=row.get(i).x()-3;
            plot(start,end,far-4,far,8);
            roof.barrel(start,4,far-2,2,2,end-start,5,true,fin);
            for(int x=start+5;x<end-1;x+=5){
                roof.column(x,far,1,4,fin);
                if(Math.abs(x)>4)roof.column(x,far-4,1,4,fin);
            }
        }
    }

    private ResearchCampus(CommandSourceStack src) throws CommandSyntaxException {
        player=src.getPlayerOrException();
        level=player.serverLevel();
        source=src.withLevel(level);
        base=PlannedPlacement.origin(player);
        f=PlannedPlacement.forward(player);
    }
    private BlockPos at(int x,int y,int z) { return local(base,f,x,y,z); }
    private static BlockPos local(BlockPos origin,Direction dir,int x,int y,int z) {
        return origin.relative(dir,z).relative(dir.getClockWise(),x).above(y);
    }
    private void plot(int x1,int x2,int z1,int z2,int h) {
        left=Math.min(left,Math.min(x1,x2)); right=Math.max(right,Math.max(x1,x2));
        front=Math.max(front,Math.max(z1,z2)); back=Math.min(back,Math.min(z1,z2));
        height=Math.max(height,h);
        plots.add(new BlockPos[]{at(x1,0,z1),at(x2,h-1,z2)});
    }
    private void put(int x,int y,int z,Block b) { plan.put(at(x,y,z),b.defaultBlockState()); }
    private void label(BlockPos p,Direction dir,String text) {
        plan.putIfAbsent(p.below(),SMOOTH_STONE.defaultBlockState());
        plan.put(p,DARK_OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION,
                RotationSegment.convertToSegment(dir.getOpposite())));
        setup.add(()->{
            if(level.getBlockEntity(p) instanceof SignBlockEntity sign) {
                var face=new SignText().setColor(DyeColor.WHITE).setHasGlowingText(true);
                int row=0;
                for(var s:text.split("/")) face=face.setMessage(row++,Component.literal(s));
                sign.setText(face,true); sign.setText(face,false); sign.setChanged();
            }
        });
    }

    private void wing(String name,int x,int z,int sign,int deskX,int deskZ,String title) {
        var dir=sign>0?f:f.getOpposite();
        var origin=at(x,0,z);
        var drawing=ScaleSites.halls(name).getFirst().plan();
        assembled.add(name);
        plot(x+sign*drawing.left(),x+sign*drawing.right(),z+sign,z+sign*drawing.depth(),drawing.height());
        drawing.blocks().forEach((pos,state)->{
            var p=StandardsRoom.at(origin,dir,pos);
            var s=oriented(state,dir);
            plan.put(p,s);
            if(s.getBlock() instanceof InstrumentBlock) {
                halls.put(p,dir);
                if(deskZ>0) {
                    boolean ring=s.is(RING_ACCELERATOR_CONSOLE.get());
                    int row=deskZ+(ring?5:0);
                    var desk=at(deskX,1,row);
                    plan.put(desk,s);
                    desks.put(desk,p);
                    label(at(deskX-2,1,row),f,ring?"02 · RAMP/同步环引出":title);
                }
            }
        });
        String reference=switch(name){
            case "spi_mitigator" -> "SPI / 8";
            case "aneutronic_frc" -> "FRC L24 m";
            case "divertor_testbed" -> "W / 3.50 m";
            case "medical_cyclotron" -> "PET H1.91 m";
            case "muon_g2_ring" -> "g−2 R7.112 m";
            case "nep_thruster_bay" -> "Xe Ø4.6 m";
            case "bubble_chamber" -> "LH₂";
            case "linac_ring" -> "SRC Ø18.4 m";
            case "ads_transmuter" -> "SRF 13+198 m";
            case "ams_facility" -> "AMS · 15 m";
            case "ssrf_ring" -> "SSRF C432 m";
            case "csns_hall" -> "RCS C228 m";
            case "juno_sphere" -> "JUNO Ø35.4 m";
            case "super_k_tank" -> "SK Ø39.3 m";
            case "solar_core_lab" -> "SSS Ø13.7 m";
            case "legend_ge76" -> "Ge · 14 strings";
            case "containment_dome" -> "Containment";
            case "onion_collider" -> "6 layers";
            default -> "";
        };
        var note=ScalePlate.survey(plan,origin,dir,name);
        if(note!=null)setup.add(()->note.write(level));
        if(!reference.isEmpty()){
            var plate=ScalePlate.plan(plan,origin,dir,reference,"Hall "+drawing.width()+"×"+drawing.depth()+" m");
            if(plate!=null)setup.add(()->plate.write(level));
        }
        // Free-standing accessory benches do not change the saved room's inspection drawing.
        if(name.equals("mri_3t_suite")||name.equals("pet_ct_suite")){
            boolean mri=name.equals("mri_3t_suite");
            var bench=local(origin,dir,mri?0:3,1,mri?11:10);
            FieldMeshes.draw(mri?"rfbench":"petbench",dir,(p,s)->plan.put(StandardsRoom.at(bench,dir,p),s));
        }
        switch(name) {
            case "ligo_kilonova" -> {
                var corner=local(origin,dir,-30,0,10);
                label(local(origin,dir,3,1,5),dir,"nucleolab/scale/ligo_kilonova/arm <dir>");
                label(local(origin,dir,-3,1,5),dir,"LIGO · 4 km/64 + 96 × 41/Follow cyan/循青线到转角");
                label(local(origin,dir,5,1,5),dir,"Corner · 转角/X "+corner.getX()+"/Y "+corner.getY()+"/Z "+corner.getZ());
                label(local(origin,dir,7,1,5),dir,dir.getName()+" +/"+dir.getClockWise().getName()+"/X Y Z  1…41/端站 · 41");
            }
            case "ucn_bottle" -> {
                relay(origin,dir,-5,4,"BOTTLE/储存瓶/877.75 s");
                relay(origin,dir,9,5,"BEAM/束流/887.70 s");
            }
            case "msr_chemistry_loop" -> relay(origin,dir,5,4,"FLiBe /分析接口/Xe · U");
            case "mri_3t_suite" -> {
                label(local(origin,dir,-4,1,7),dir,"5 GAUSS/0.5 mT/铁磁禁入/NO Fe");
                label(local(origin,dir,2,1,7),dir,"RF /4.2 K/失超排放/QUENCH ↑");
            }
            case "pet_ct_suite" -> label(local(origin,dir,-7,1,6),dir,"18F · FDG/分装 /PET + CT");
            case "spect_suite" -> label(local(origin,dir,-4,1,4),dir,"99mTc/SPECT/90° · 180°");
            case "proton_gantry" -> label(local(origin,dir,3,1,4),dir,"360° /6D · IGRT/模体定位");
            case "containment_dome" -> label(local(origin,dir,-4,1,5),dir,"PAR · PRHR/喷淋环/堆芯捕集器");
            case "fuel_canyon" -> label(local(origin,dir,4,1,4),dir,"CASK/吊车对中/批次追踪");
            case "ssrf_ring" -> {
                label(local(origin,dir,-67,1,59),dir,"XAS/吸收谱/单色器");
                label(local(origin,dir,67,1,59),dir,"XRD/衍射/样品台");
            }
            case "csns_hall" -> label(local(origin,dir,2,1,4),dir,"TOF/16 m · 27 m/衍射 · 非弹");
        }
    }

    private void relay(BlockPos origin,Direction dir,int x,int z,String title) {
        var target=local(origin,dir,0,1,3);
        var desk=local(origin,dir,x,1,z);
        plan.put(desk,plan.get(target));
        desks.put(desk,target);
        label(local(origin,dir,x-1,1,z),dir,title);
    }
    private void court(String name) {
        plot(-12,12,1,18,15);
        Atrium.forSite(name).draw(f,(x,y,z,state)->plan.put(at(x,y,z),state));
        for(int x=-4;x<=4;x++)plan.put(at(x,0,1),SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING,f));
    }

    /** Pave gaps between the entrances. Never pave over a console or its plinth. */
    private void walk(int x1,int x2,int z1,int z2,Block edge) {
        plot(x1,x2,z1,z2,4);
        for(int x=x1;x<=x2;x++)for(int z=z1;z<=z2;z++) {
            boolean outside=x==x1||x==x2||z==z1||z==z2;
            var slab=outside?((x+z)%7==0?SEA_LANTERN:edge):POLISHED_ANDESITE;
            plan.putIfAbsent(at(x,0,z),slab.defaultBlockState());
        }
    }

    private static final Map<BlockPos,Block> CELL=Map.copyOf(cellPlan());
    public static Map<BlockPos,Block> cell() { return CELL; }
    private static Map<BlockPos,Block> cellPlan() {
        var parts=new LinkedHashMap<BlockPos,Block>();
        for(int x=-2;x<=2;x++) {
            parts.put(new BlockPos(x,0,2),RadiationContent.LEAD.get());
            parts.put(new BlockPos(x,1,2),RadiationContent.LEAD_GLASS.get());
            parts.put(new BlockPos(x,2,2),RadiationContent.LEAD.get());
            parts.put(new BlockPos(x,3,3),IRON_BLOCK);
            if(Math.abs(x)==2)for(int y=0;y<=2;y++)for(int z=3;z<=4;z++)
                parts.put(new BlockPos(x,y,z),RadiationContent.LEAD.get());
            if(Math.abs(x)==1) {
                parts.put(new BlockPos(x,2,3),CHAIN);
                parts.put(new BlockPos(x,1,3),LIGHTNING_ROD);
                parts.put(new BlockPos(x,0,3),SMOOTH_QUARTZ);
            }
        }
        parts.put(new BlockPos(0,3,0),IRON_BLOCK);
        return parts;
    }
    public static Block tube(int i) {
        return i%4==0 ? WAXED_EXPOSED_COPPER_BULB : i%2==0 ? WAXED_CUT_COPPER : CYAN_STAINED_GLASS;
    }

    private void well(int x,int z){
        var origin=at(x,1,z);
        put(x,1,z,MetrologyContent.CLINICAL_CALIBRATOR_BENCH.get());
        ReferenceStation.WELL.plan().forEach((p,b)->{
            if(b!=AIR)plan.put(StandardsRoom.at(origin,f,p),
                    b instanceof ReferenceHeadBlock head?head.facing(f):b.defaultBlockState());
        });
    }

    private void pharmacy(boolean upstream) {
        var hot=at(-3,1,10);
        var well=at(5,1,10);
        put(-3,1,10,HOT_CELL_WORKSTATION.get());
        cell().forEach((p,b)->plan.put(StandardsRoom.at(hot,f,p),b.defaultBlockState()));
        if(upstream) {
            for(int i=0;i<=8;i++)put(-3-i,5,10,tube(i));
            for(int z=11;z<=13;z++)put(-3,4,z,IRON_BLOCK);
            // Suspended rail and carriage above the medical transfer tube. Keep all live couplings.
            for(int i=3;i<=11;i++){
                plan.putIfAbsent(at(-i,6,10),POLISHED_DEEPSLATE.defaultBlockState());
                if(i%4==3)for(int s:new int[]{-1,1})
                    plan.putIfAbsent(at(-i,5,10+s),WAXED_CUT_COPPER.defaultBlockState());
            }
            for(int s:new int[]{-1,1})for(int i=4;i<=6;i++)
                plan.putIfAbsent(at(-7,i,10+s),YELLOW_CONCRETE.defaultBlockState());
            label(at(-7,1,7),f,"18F /输送线/Transfer");
            label(at(-10,1,19),f,"SRC /研究回旋机/Research");
        }
        label(at(-4,1,8),f,"HOT CELL/机械手 · HEPA");
        label(at(5,1,8),f,"WELL/井型活度计");
        well(5,10);
        put(1,1,9,BARREL);
        setup.add(()->{
            var bench=(ClinicalCalibratorBlockEntity)level.getBlockEntity(well);
            bench.installReference(StandardsRoom.WELL,f);
            bench.configureWell(ClinicalNuclide.F18,true,true);
            bench.inventory().setStackInSlot(1,MetrologyContent.CALIBRATION_CERTIFICATE.toStack());
            var cell=(HotCellBlockEntity)level.getBlockEntity(hot);
            cell.install(f,upstream);
            cell.inventory().setStackInSlot(1,HEPA_FILTER_CARTRIDGE.toStack());
            cell.inventory().setStackInSlot(2,CalibrationCertificateItem.of(new CalibrationCertificateComponent(
                    "activity","well_4pi_gamma","radiopharm_qc",1,2,level.getGameTime())));
            var barrel=(BarrelBlockEntity)level.getBlockEntity(at(1,1,9));
            int i=0;
            for(String id:upstream?List.of("o18","zn68","ra226"):List.of("f18","tc99m"))
                barrel.setItem(i++,SampleContent.sample(id));
            barrel.setItem(i++,new ItemStack(MetrologyContent.CALIBRATION_CERTIFICATE.get(),8));
            barrel.setItem(i,RadiationContent.BORAX.toStack());
            if(upstream)((MedicalCyclotronBlockEntity)level.getBlockEntity(at(-16,1,3))).pipeTo(hot);
        });
    }

    private void observatories() {
        for(int s:new int[]{-1,1}) {
            int x=s*20;
            plot(x-6,x+6,2,17,6);
            for(int i=-6;i<=6;i++)for(int z=2;z<=17;z++)put(x+i,0,z,s<0?MOSS_BLOCK:SMOOTH_STONE);
            put(x,1,5,COSMIC_RIB_OBSERVATORY.get());
            label(at(x-2,1,5),f,s<0?"LHAASO/地面阵列/闪烁 · 水池":"HIAF/重离子 RIB/分离器");
            label(at(x+3,1,5),f,s<0?"KM2A · WCDA/nucleolab/scale lhaaso/size":"180 m/nucleolab/scale hiaf/size");
            if(s<0) {
                for(int i=-4;i<=4;i+=4)exhibitMesh("ed",x+i,8);
                exhibitMesh("md",x-3,13);
                exhibitMesh("wcda",x+4,13);
            } else {
                for(int z=8;z<=16;z++)exhibitMesh(z==12?"transport6":z==10||z==14?"transport4":"transport1",x+5,z);
                for(int z=12;z<=16;z++)exhibitMesh(z==15?"transport6":z%2==0?"transport5":"transport4",x,z);
                label(at(x-4,1,13),f,"DESY · FLASH1/nucleolab/scale flash/size");
            }
            setup.add(()->{
                var monitor=(CosmicRibBlockEntity)level.getBlockEntity(at(x,1,5));
                monitor.installTerminal(s>0);
                if(s<0)monitor.configureLhaaso(true,true);
                else monitor.configureRib(RibTargetMode.DOUBLY_MAGIC_SN132,4.99);
                monitor.inventory().setStackInSlot(0,s<0?LHAASO_SCINTILLATOR_TILE.toStack():CALCIUM48_ION_CAPSULE.toStack());
            });
        }
    }
    private void bench(int x,int z,Block table,ItemStack item,Block trim,String text) {
        put(x,1,z,table);
        label(at(x-2,1,z),f,text);
        int mode=table==MATERIALS_PIE_HOTCELL.get()?0:table==NUCLEAR_FORENSICS_BENCH.get()?1:
                table==DATING_ASTROPHYSICS_LAB.get()?2:3;
        exhibitMesh("sample"+mode,x,z+2);
        new SurveyGallery(plan,base,f).department(x,z,mode,false);
        for(int i=-1;i<=1;i++){
            put(x+i,1,z+3,trim);
            if(mode==0){
                put(x+i,2,z+3,ORANGE_STAINED_GLASS);
                put(x+i,3,z+3,i==0?SEA_LANTERN:trim);
            }else if(mode==1)put(x+i,2,z+3,i==1?SEA_LANTERN:BLACK_STAINED_GLASS);
            else if(mode==2)put(x+i,2,z+3,i<0?DRIPSTONE_BLOCK:i==0?CALCITE:SEA_LANTERN);
        }
        if(mode==3){
            put(x-1,2,z+3,trim);
            put(x-1,3,z+3,SEA_LANTERN);
        }
        setup.add(()->{
            var lab=(LabMachine)level.getBlockEntity(at(x,1,z));
            lab.installSampleBench();
            lab.inventory().setStackInSlot(0,item);
        });
    }
    private void exhibitMesh(String id,int x,int z) {
        com.nucleolab.machine.FieldMeshes.draw(id,f,(offset,state)->
                plan.put(at(x+offset.getX(),1+offset.getY(),z+offset.getZ()),state));
    }

    private void labs(boolean advanced) throws CommandSyntaxException {
        plot(-32,32,17,37,16);
        var roof=shell();
        for(int center:new int[]{-22,0,22}){
            boolean hot=advanced&&center<0, dark=advanced&&center==0, flat=center>0;
            Block band=hot?WAXED_CUT_COPPER:dark?PURPLE_TERRACOTTA:flat?
                    (advanced?ORANGE_CONCRETE:CYAN_CONCRETE):center==0?YELLOW_TERRACOTTA:BLUE_CONCRETE;
            Block skin=dark?POLISHED_DEEPSLATE:SMOOTH_QUARTZ;
            Block glass=dark?TINTED_GLASS:hot?ORANGE_STAINED_GLASS:LIGHT_BLUE_STAINED_GLASS;
            var finish=new com.nucleolab.machine.Vault.Finish(skin,band,glass);
            // Keep the front, transverse walk and rear service corridor open.
            int spring=hot?9:flat?5:center==0&&!dark?7:6;
            for(int i=-10;i<=10;i++)for(int j=-10;j<=10;j++){
                double r=hot?Math.max(Math.abs(i),Math.abs(j)):
                        flat?Math.max(Math.max(Math.abs(i),Math.abs(j)),(Math.abs(i)+Math.abs(j))*.59):
                                Math.hypot(i,j);
                if(r>10.55)continue;
                int x=center+i,z=27+j;
                put(x,0,z,r>9.45?band:i%5==0&&j%4==0?SEA_LANTERN:
                        dark?GRAY_CONCRETE:flat?(i%5==0||j%5==0?POLISHED_ANDESITE:SMOOTH_QUARTZ):
                        Math.abs(r-7)<.5?SMOOTH_QUARTZ:SMOOTH_STONE);
                if(r<9.45||j< -3||Math.abs(j)<3||j>=8&&Math.abs(i)<3)continue;
                for(int y=1;y<spring;y++)put(x,y,z,y==spring-1||y==1?band:
                        (i%5==0||j%5==0)?(y==3?SEA_LANTERN:skin):glass);
            }
            if(hot){
                roof.barrel(center,9,17,10,5,20,5,false,finish);
                for(int s:new int[]{-1,1})for(int z:new int[]{17,22,32,37})
                    roof.column(center+s*10,z,1,9,finish);
                for(int z:new int[]{21,33}){
                    for(int x=-31;x<=-13;x++)put(x,8,z,x%4==0?SEA_LANTERN:WAXED_CUT_COPPER);
                    roof.bow(center,9,z,10,5,false,false);
                }
                for(int z=18;z<=36;z++)put(-26,9,z,z%6==0?SEA_LANTERN:YELLOW_CONCRETE);
            }else if(flat){
                // Beam room: transverse inspection lights. The fab uses three rounded clean bays.
                if(advanced){
                    for(int z=17;z<=37;z++)for(int x=-10;x<=10;x++){
                        if(Math.abs(x)+Math.abs(z-27)>17)continue;
                        int step=(z-17)%5,y=5+step/2;
                        put(center+x,y,z,step==4?band:x%5==0?skin:WHITE_CONCRETE);
                        if(step==4)for(int h=5;h<7;h++)put(center+x,h,z,x%5==0?SEA_LANTERN:glass);
                    }
                    roof.bow(center,4,18,8,2,false,false);
                }else{
                    for(int x:new int[]{15,22,29})roof.barrel(x,5,19,3,3,16,4,false,finish);
                    for(int z:new int[]{19,24,30,35})for(int x=12;x<=32;x++)
                        put(x,5,z,x%5==0?SEA_LANTERN:band);
                }
                for(int s:new int[]{-1,1})for(int z:new int[]{20,24,31,34})
                    roof.column(center+s*9,z,1,5,finish);
            }else{
                int rise=dark?4:center==0?6:4;
                roof.lantern(center,spring,27,10,10,rise,dark?2:center==0?4:3,
                        dark?12:center==0?8:6,center*.15,finish);
                roof.ring(center,spring,27,10,10);
                for(int s:new int[]{-1,1}){
                    roof.column(center+s*8,21,1,spring,finish);
                    roof.column(center+s*8,33,1,spring,finish);
                }
                roof.bow(center,4,21,8,spring-2,false,false);
                if(dark){
                    for(int x=-2;x<=2;x++)for(int z=25;z<=29;z++)put(x,10,z,POLISHED_DEEPSLATE);
                    for(int s:new int[]{-1,1})for(int x=3;x<=7;x++)for(int y=1;y<=5;y++)
                        put(s*x,y,20,y==5?band:y==2&&x<6?TINTED_GLASS:BLACK_CONCRETE);
                    for(int x:new int[]{-6,0,6})for(int y=5;y<=9;y++)if(!plan.containsKey(at(x,y,27)))
                        put(x,y,27,y==5?OCHRE_FROGLIGHT:CHAIN);
                }else if(center==0){
                    for(int y=9;y<=11;y+=2)roof.ring(0,y,27,4,4);
                }
            }
            walk(center-2,center+2,16,19,band);
            walk(center-2,center+2,35,38,band);
        }
        walk(-25,25,15,18,POLISHED_ANDESITE);
        walk(-28,28,26,28,SMOOTH_QUARTZ);
        if(advanced){
            label(at(-24,1,19),f,"FZ /Si · Ge /区熔提纯");
            label(at(-2,1,19),f,"CZT · LaBr₃/SDD · XRF/三谱仪比对");
            label(at(20,1,19),f,"2D GEM /束斑成像");
            exhibitMesh("germanium",-26,27);
            exhibitMesh("fz",-18,29);
            label(at(-28,1,25),f,"Ge/12N/横舟");
            label(at(-20,1,25),f,"Si/FZ/悬浮区");
            int n=0;
            for(int x:new int[]{-6,0,6}){
                int z=x==0?22:25;
                label(at(x-2,1,z),f,new String[]{"CZT /室温 /662 keV","LaBr₃ /PMT /662 keV","SDD /Peltier /5.9 keV"}[n++]);
                exhibitMesh("optics"+n,x,z+2);
            }
            exhibitMesh("gem",22,28);
            for(int x=21;x<=23;x++)put(x,1,24,x==22?SEA_LANTERN:LIGHT_BLUE_STAINED_GLASS);
            label(at(19,1,27),f,"GEM ×3 /Foil · XY/分层示意");
            AdvancedLabBuilder.exhibit(source,plan,setup);
            put(3,1,27,BARREL);
            setup.add(()->{
                var box=(BarrelBlockEntity)level.getBlockEntity(at(3,1,27));
                box.setItem(0,SampleContent.sample("fe55"));
                box.setItem(1,new ItemStack(net.minecraft.world.item.Items.COPPER_INGOT));
            });
            label(at(2,1,27),f,"SDD /Fe-55 · Cu");
        }else{
            label(at(-24,1,19),f,"GAS /气体 /I · P · GM");
            label(at(-2,1,19),f,"LIGHT /闪烁 /NaI · LYSO");
            label(at(20,1,19),f,"SOLID /半导体 /PIN · Ge");
            String[] probes={"ION/电离室","P-10/正比管","G-M/计数管","SBD/面垒","PIN/硅片","CVD/金刚石"};
            int k=0;
            for(int x:new int[]{-27,-22,-17,17,22,27}){
                int z=Math.abs(x)==22?23:25;
                label(at(x-1,1,z-1),f,probes[k++]);
                exhibitMesh("readout"+k,x+1,z);
            }
            label(at(-5,1,28),f,"NaI(Tl)/布里奇曼");
            label(at(5,1,28),f,"LYSO/提拉炉");
            label(at(6,1,22),f,"LSC/液闪");
            label(at(-6,1,23),f,"PLASTIC/塑闪");
            label(at(0,1,28),f,"MCA /铅室");
            label(at(25,1,28),f,"HPGe/77 K");
            label(at(16,1,28),f,"CVD/外延");
            DetectorParkBuilder.exhibit(source,plan,setup);
            new DetectorFittings(plan,at(0,0,0),f).foundry(true);
            label(at(-2,1,22),f,"双手空 潜行取/右键送样/Shift · collect/Use · load");
            label(at(20,1,31),f,"CVD → Fab/晶圆转运/Wafer");
        }
    }

    private void station(int x,int z,Block block){
        var state=block.defaultBlockState().setValue(Station.FACE,f.getOpposite());
        var pos=at(x,1,z);
        plan.put(pos,state);
        if(StationTop.needed(state))plan.put(pos.above(),com.nucleolab.NucleoLab.STATION_TOP.get().defaultBlockState());
    }

    private void admissions(boolean compact){
        station(-2,5,Clinic.DESK.get());
        label(at(-3,1,4),f,"接诊/Consult/病历 · Report");
        station(2,10,Clinic.BENCH.get());
        label(at(3,1,9),f,"GMP · QC/核药标记/Release");
        for(int x=1;x<=3;x++){
            put(x,1,11,SMOOTH_QUARTZ);
            put(x,2,11,x==2?CYAN_STAINED_GLASS:RadiationContent.LEAD_GLASS.get());
            put(x,3,11,x==2?SEA_LANTERN:CYAN_CONCRETE);
        }
        if(!compact){
            label(at(2,1,4),f,"↑ 治疗/Therapy/← PET · MRI →/↑ SPECT");
            for(int x=-4;x<=-2;x++)put(x,1,16,x==-3?CYAN_CONCRETE:SMOOTH_QUARTZ);
            label(at(-5,1,16),f,"荣誉墙/Awards");
        }
    }

    private void pulse(int x,int z){
        var root=at(x,1,z);
        var face=f.getOpposite();
        var state=Clinic.FLASH.get().defaultBlockState().setValue(FlashSuite.FACE,face);
        for(int i=0;i<=18;i++)plan.put(root.offset(FlashSuite.offset(i,face)),state.setValue(FlashSuite.PART,i));
    }

    // A glazed drum for the mobile laboratory, a faceted horseshoe with a
    // service alcove behind the fixed port. Keep both front aprons step free.
    private void treatmentRoom(int cx,int cz,int radius,boolean mobile){
        var band=mobile?CYAN_CONCRETE:BLUE_CONCRETE;
        for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++){
            int a=Math.abs(x),b=Math.abs(z);
            double r=mobile?Math.hypot(x,z):Math.max(Math.max(a,b),(a+b)*.71);
            if(r>radius+.48)continue;
            int u=cx+x,v=cz+z;
            boolean edge=r>radius-.66;
            boolean rib=mobile?(a==0||b==0||a==b):(a==3||b==3);
            boolean door=z<0&&a<=3;
            put(u,0,v,edge?band:r>radius-1.6&&rib?SEA_LANTERN:SMOOTH_QUARTZ);
            if(edge&&!door)for(int y=1;y<=4;y++)
                put(u,y,v,y==4?band:y==1||rib||!mobile&&z>=3?QUARTZ_BLOCK:
                        mobile?LIGHT_BLUE_STAINED_GLASS:RadiationContent.LEAD_GLASS.get());
            int h=r>radius-1.6?5:r>radius-3.3?6:7;
            put(u,h,v,edge?SMOOTH_QUARTZ:rib?band:r<1.6?SEA_LANTERN:WHITE_STAINED_GLASS);
            if(rib&&h>5)put(u,h-1,v,SMOOTH_QUARTZ);
            if(edge&&door)put(u,4,v,a==0?SEA_LANTERN:band);
        }
        if(!mobile){
            for(int x=-3;x<=1;x++)for(int y=1;y<=4;y++){
                put(cx+x,y,cz+3,y==4?BLUE_CONCRETE:SMOOTH_QUARTZ);
                if(Math.abs(x+1)==2)put(cx+x,y,cz+2,y==2?SEA_LANTERN:POLISHED_ANDESITE);
            }
        }
    }

    // Contribute to the caller's single clearance/placement pass. Only
    // commission the instruments after the entire plan has been placed.
    static Runnable compactClinic(CommandSourceStack src,Map<BlockPos,BlockState> target) throws CommandSyntaxException {
        var site=new ResearchCampus(src);
        site.admissions(true);
        site.wing("spect_suite",-6,18,1,0,0,"");
        site.walk(-13,13,18,19,CYAN_CONCRETE);
        site.walk(1,13,20,22,CYAN_CONCRETE);
        site.treatmentRoom(7,27,6,true);
        site.pulse(7,27);
        site.well(10,24);
        site.label(site.at(11,1,24),site.f,"WELL/活度复核/99mTc");
        site.setup.add(()->{
            var well=(ClinicalCalibratorBlockEntity)site.level.getBlockEntity(site.at(10,1,24));
            well.installReference(StandardsRoom.WELL,site.f);
            well.configureWell(ClinicalNuclide.TC99M,true,true);
            well.inventory().setStackInSlot(0,SampleContent.sample("tc99m"));
            well.inventory().setStackInSlot(1,MetrologyContent.CALIBRATION_CERTIFICATE.toStack());
        });
        site.label(site.at(5,1,25),site.f,"FLASH/教学舱/Ring");
        site.label(site.at(1,1,17),site.f,"← SPECT/FLASH →");
        target.putAll(site.plan);
        return site::activate;
    }

    private void prepare(String name) throws CommandSyntaxException {
        if(GROUPS.containsKey(name)){
            gallery(name);
            switch(name){
                case "frontier_spaceport" -> {
                    var desk=at(-4,1,10);
                    CampusStations.lunar(plan,desk,f);
                    setup.add(()->((KilopowerBlockEntity)level.getBlockEntity(desk)).install(f));
                    label(at(-6,1,9),f,"Kilopower/月面电源/Stirling/4 m");
                    label(at(3,1,9),f,"ADS 嬗变/→ gif_park/full");
                    label(at(5,1,9),f,"Quiz 竞答/→ frontier_/spaceport/紧凑版 compact");
                }
                case "applied_nuclear_park" -> {
                    var desk=at(-4,1,8);
                    CampusStations.basement(plan,desk,f);
                    setup.add(()->((com.nucleolab.applied.RadonMitigationBlockEntity)level.getBlockEntity(desk)).install(f));
                    label(at(-6,1,7),f,"Rn-222/蓝色测点/Air sample/风机在右侧 →");
                    label(at(-1,1,8),f,"Fan →/右墙拉杆/Side switch");
                }
                case "quantum_nuclear_lab" -> {
                    put(-4,1,8,com.nucleolab.quantum.QuantumContent.BINDING_ENERGY_BENCH.get());
                    CampusStations.mesh(plan,at(-4,1,10),f,"mass");
                    label(at(-6,1,9),f,"Trap /放大剖面/Enlarged");
                    label(at(-2,1,9),f,"中央金点/1 px ≈ 6 cm/Reference/Fe-56");
                    setup.add(()->{
                        var bench=(com.nucleolab.quantum.BindingEnergyBlockEntity)level.getBlockEntity(at(-4,1,8));
                        bench.configure(com.nucleolab.physics.quantum.BindingEnergySimulator.ReactionChannel.IRON_WALL_FUSION);
                        bench.inventory().setStackInSlot(0,SampleContent.sample("fe56"));
                    });
                }
                case "cosmos_antimatter_dome" -> label(at(-3,1,8),f,
                        "ALPHA-g 反氢/→ quantum_/nuclear_lab/full");
                case "grand_20_sanctuary" -> label(at(-3,1,8),f,
                        "Xe 氙推力舱/→ frontier_/spaceport/full");
            }
            return;
        }
        switch(name) {
            case "nuclear_medicine_center" -> {
                court(name);
                wing("pet_ct_suite",-22,0,1,-7,5,"PET · CT/FDG");
                wing("mri_3t_suite",21,0,1,8,5,"MRI/3.0 T");
                wing("spect_suite",-11,20,1,-7,15,"SPECT/Tc-99m");
                wing("proton_gantry",12,20,1,9,15,"IGRT/质子 · 碳");
                pharmacy(false);
                walk(-21,21,5,9,CYAN_CONCRETE);
                walk(-13,14,18,20,CYAN_CONCRETE);
                admissions(false);
                label(at(3,1,6),f,"紧凑版 compact/nuclear_/medicine_/center");
                label(at(4,1,6),f,"← 竞答·截面/Quiz · σ/应急演练/Drill");
                walk(-2,2,21,40,CYAN_CONCRETE);
                label(at(-1,1,19),f,"↑ FLASH/↑ BNCT/研究治疗区");
                plot(-16,16,39,55,9);
                walk(-15,15,40,44,CYAN_CONCRETE);
                treatmentRoom(-8,48,7,true);
                treatmentRoom(8,48,7,false);
                pulse(-12,48);
                label(at(-13,1,46),f,"FLASH/教学舱/Ring");
                label(at(-6,1,45),f,"e⁻ FLASH/移动机/Mobile");
                var meter=at(-8,1,47);
                plan.putAll(ClinicalBay.ELECTRON.draw(meter,f));
                label(at(-9,1,46),f,"测量 · 操作/Pulse test/+ 病历/Report");
                var port=at(10,1,46);
                plan.put(port,RADIOTHERAPY_GANTRY.get().defaultBlockState());
                plan.putAll(ClinicalBay.CAPTURE.draw(port,f));
                label(at(9,1,45),f,"BNCT/固定水平束/Fixed port");
                setup.add(()->((RadiotherapyBlockEntity)level.getBlockEntity(port)).installPort(f));
            }
            case "accelerator_isotope_center" -> {
                court(name);
                // Leave the west edge of the court open for the vault.
                for(int x=-12;x<=-9;x++)for(int z=1;z<=18;z++)for(int y=0;y<=5;y++)plan.remove(at(x,y,z));
                wing("medical_cyclotron",-16,0,1,-5,5,"18F/回旋靶站");
                wing("linac_ring",0,20,1,10,7,"01 · SRF/前级注入");
                wing("proton_gantry",22,0,1,5,5,"IGRT/治疗机架");
                pharmacy(true);
                put(-8,1,10,ISOTOPE_TARGET_STATION.get());
                CampusStations.mesh(plan,at(-8,1,12),f,"target");
                CampusStations.mesh(plan,at(-6,1,10),f,"cart");
                for(int x=-8;x<=-3;x++)put(x,0,10,x%2==0?YELLOW_CONCRETE:GRAY_CONCRETE);
                label(at(-6,1,8),f,"靶站 → 热室/Use cart/右键转运");
                setup.add(()->{
                    var station=(IsotopeTargetBlockEntity)level.getBlockEntity(at(-8,1,10));
                    station.configure(com.nucleolab.physics.accelerator.IsotopeProductionSimulator.TargetRecipe.F18_O18,18,50,true);
                    station.inventory().setStackInSlot(0,IRRADIATED_TARGET_CAPSULE.toStack(8));
                    station.inventory().setStackInSlot(1,new ItemStack(net.minecraft.world.item.Items.WATER_BUCKET));
                });
                walk(11,21,4,8,ORANGE_CONCRETE);
                walk(-6,10,18,20,ORANGE_CONCRETE);
            }
            case "megascience_park" -> {
                court(name);
                wing("csns_hall",0,20,1,-8,7,"CSNS/飞行时间");
                wing("ssrf_ring",0,0,-1,-8,14,"SSRF/XAS · XRD");
                wing("onion_collider",-95,0,-1,0,10,"COLLIDER/对撞探测");
                wing("juno_sphere",104,0,-1,8,7,"JUNO/地下中微子");
                observatories();
                put(17,1,7,com.nucleolab.field.Field.NANO.get());
                put(21,1,7,com.nucleolab.field.Field.CDI.get());
                for (int x : new int[]{17,21}) put(x,2,7,com.nucleolab.NucleoLab.STATION_TOP.get());
                for(int x:new int[]{17,21})com.nucleolab.machine.FieldMeshes.draw(x==17?"heps0":"heps7",f,
                        (p,s)->plan.put(at(x+p.getX(),1+p.getY(),10+p.getZ()),s));
                label(at(19,1,7),f,"HEPS · 完整环/nucleolab/scale heps_ring/size");
                walk(-97,106,1,4,BLUE_CONCRETE);
                walk(-97,-93,-1,1,BLUE_CONCRETE);
                walk(102,106,-1,1,BLUE_CONCRETE);
                walk(-4,4,18,20,BLUE_CONCRETE);
            }
            case "nuclear_city" -> {
                court(name);
                wing("containment_dome",0,0,-1,-8,14,"PAR · PRHR/安全壳");
                wing("fuel_canyon",0,20,1,-8,7,"CASK/峡谷吊运");
                bench(0,7,MATERIALS_PIE_HOTCELL.get(),IRRADIATED_ALLOY_COUPON.toStack(),ORANGE_CONCRETE,"PIE/辐照试片");
                bench(0,14,NUCLEAR_FORENSICS_BENCH.get(),FORENSIC_SEIZED_SAMPLE.toStack(),BLUE_CONCRETE,"FORENSICS/查获样品");
                bench(8,7,DATING_ASTROPHYSICS_LAB.get(),ANCIENT_FOSSIL_SPECIMEN.toStack(),GREEN_TERRACOTTA,"DATING/化石 · Ni-56");
                bench(8,14,AEROSPACE_NDT_BENCH.get(),TMR_RADHARD_CHIP.toStack(),CYAN_CONCRETE,"SEE · NDT/芯片 · 铁锭");
                walk(-7,7,18,20,YELLOW_TERRACOTTA);
                put(4,1,10,BARREL);
                setup.add(()->{
                    var box=(BarrelBlockEntity)level.getBlockEntity(at(4,1,10));
                    box.setItem(0,SampleContent.sample("ni56"));
                    box.setItem(1,new ItemStack(net.minecraft.world.item.Items.IRON_INGOT));
                });
            }
            default -> wing(name,0,0,1,0,0,"");
        }
    }
    private void commission(BlockPos p,Direction dir) {
        var device=level.getBlockEntity(p);
        // The neutron hall also has two independent, usable satellite instruments.
        if(device instanceof ManganeseBathBlockEntity bath){
            bath.inventory().setStackInSlot(0,SampleContent.sample("cf252"));
            bath.inventory().setStackInSlot(1,MetrologyContent.MNSO4_BATH_SOLUTION.toStack());
            bath.inventory().setStackInSlot(2,MetrologyContent.CALIBRATION_CERTIFICATE.toStack());
            return;
        }
        if(device instanceof IsoDosimetryRailBlockEntity rail){
            rail.inventory().setStackInSlot(0,com.nucleolab.advanced.AdvancedContent.TLD_BADGE.toStack());
            rail.inventory().setStackInSlot(1,MetrologyContent.ISO_WATER_PHANTOM.toStack());
            rail.inventory().setStackInSlot(2,MetrologyContent.CALIBRATION_CERTIFICATE.toStack());
            return;
        }
        if(!(device instanceof HallConsole lab))throw new IllegalStateException("Unsupported console at "+p);
        lab.commission(dir,true);
        var slots=lab.inventory();
        if(lab instanceof NeutronCalibrationBlockEntity n){
            n.configureShadowCone(com.nucleolab.physics.metrology.NeutronStandardsSimulator.NeutronStandardSource.CF252,150,true,false);
            slots.setStackInSlot(0,com.nucleolab.ic.IcContent.HE3_NEUTRON_TUBE.toStack());
            slots.setStackInSlot(1,MetrologyContent.SHADOW_CONE_ASSEMBLY.toStack());
            slots.setStackInSlot(2,MetrologyContent.CALIBRATION_CERTIFICATE.toStack());
        } else if(lab instanceof TandemLinacBlockEntity injector) {
            injector.configureLinac(25,true,true);
            slots.setStackInSlot(0,NIOBIUM_SRF_CAVITY.toStack());
        } else if(lab instanceof RingAcceleratorBlockEntity ring) {
            ring.configureSynchrotron(12,4.23,true,true);
            slots.setStackInSlot(0,FODO_QUADRUPOLE_MAGNET.toStack());
        } else if(lab instanceof SpallationSourceBlockEntity sp) {
            sp.configure(1.6,true);
            slots.setStackInSlot(0,TUNGSTEN_SPALLATION_TARGET.toStack());
            slots.setStackInSlot(1,DetectorContent.LIQUID_NITROGEN_CANISTER.toStack());
        } else if(lab instanceof SynchrotronLightBlockEntity light) {
            light.configure(InsertionDevice.UNDULATOR,12,true);
            slots.setStackInSlot(0,UNDULATOR_MAGNET_ARRAY.toStack());
        } else if(lab instanceof OnionColliderBlockEntity collider) {
            collider.configure(PhysicsChannel.HIGGS_DIPHOTON,true,true);
            slots.setStackInSlot(0,AdvancedContent.SDD_XRF_PROBE.toStack());
            slots.setStackInSlot(1,AdvancedContent.GEM_TRIPLE_FOIL.toStack());
            slots.setStackInSlot(2,AdvancedContent.LABR3_DETECTOR_PROBE.toStack());
            slots.setStackInSlot(3,ONION_SOLENOID_COIL.toStack());
        } else if(lab instanceof DeepUndergroundBlockEntity deep) {
            deep.configureJuno(2400,53);
            slots.setStackInSlot(0,DetectorContent.LSC_VIAL.toStack());
            slots.setStackInSlot(1,SampleContent.sample("gd157"));
        } else if(lab instanceof ContainmentSafetyBlockEntity) {
            slots.setStackInSlot(0,KI_IODIDE_TABLET.toStack());
            slots.setStackInSlot(1,SampleContent.sample("gd157"));
        } else if(lab instanceof FuelCascadePurexBlockEntity line) {
            line.configurePurex(true);
            slots.setStackInSlot(0,FuelContent.SPENT.toStack());
            slots.setStackInSlot(1,TBP_SOLVENT_REAGENT.toStack());
        }
        else MonumentalDemoBuilder.loadExhibit(lab,true);
        source.sendSuccess(()->Component.translatable("nucleolab.scale.console",lab.getDisplayName(),
                p.getX(),p.getY(),p.getZ()),false);
    }

    public static Set<String> exhibits(ServerPlayer p,String campus) throws CommandSyntaxException {
        return Set.copyOf(project(p.createCommandSourceStack(),campus).assembled);
    }
    public static Map<BlockPos,BlockState> drawing(ServerPlayer player,String name) {
        try {
            return Collections.unmodifiableMap(project(player.createCommandSourceStack(),name).plan);
        } catch(CommandSyntaxException impossible) {
            throw new IllegalArgumentException(impossible);
        }
    }

    private static ResearchCampus project(CommandSourceStack src,String name) throws CommandSyntaxException {
        var site=new ResearchCampus(src);
        site.prepare(name);
        return site;
    }

    public static BlockState oriented(BlockState state,Direction dir){
        var s=state;
        if(s.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            var facing=s.getValue(BlockStateProperties.HORIZONTAL_FACING);
            if(s.getBlock() instanceof com.nucleolab.machine.ArcSection){
                s=s.setValue(BlockStateProperties.HORIZONTAL_FACING,facing==Direction.SOUTH?dir:dir.getCounterClockWise());
            }else s=s.setValue(BlockStateProperties.HORIZONTAL_FACING,switch(facing) {
                case SOUTH -> dir;
                case NORTH -> dir.getOpposite();
                case EAST -> dir.getClockWise();
                default -> dir.getCounterClockWise();
            });
        }
        return s;
    }

    // Use exactly the same orientation, secondary desks and sample loading as
    // a standalone installation. ScaleSites already checked each wing's volume.
    static boolean placeWing(CommandSourceStack src,ScaleSites.Hall hall) throws CommandSyntaxException {
        var site=new ResearchCampus(src);
        String id=ScaleSites.singleName(hall.kind());
        site.wing(id,hall.x(),0,1,0,0,"");
        return site.install();
    }
    private boolean install() {
        if(!PlannedPlacement.place(source,level,plan))return false;
        return PlannedPlacement.finishCheck(() -> {
            activate();
            return true;
        });
    }

    private void activate(){
        halls.forEach(this::commission);
        desks.forEach((desk,hall)->((HallConsole)level.getBlockEntity(desk)).linkDesk(hall));
        setup.forEach(Runnable::run);
    }

    static int build(CommandSourceStack src,String name,boolean preview) throws CommandSyntaxException {
        var site=project(src,name);
        site.source.sendSuccess(()->Component.translatable("nucleolab.scale.size",name,-site.left,site.right,
                site.height,site.front,-site.back),false);
        for(var region:site.plots) {
            var hit=ScaleSites.obstruction(site.player,region[0],region[1]);
            if(hit!=null) {
                site.source.sendFailure(Component.translatable("command.nucleolab.blocked",hit.getX(),hit.getY(),hit.getZ()));
                return 0;
            }
        }
        if(preview)return 1;
        return site.install()?1:0;
    }
}
