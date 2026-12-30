package com.nucleolab.gametest;

import com.nucleolab.advanced.*;
import com.nucleolab.detector.*;
import com.nucleolab.physics.detector.DetectorArchetype;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class ReportGameTests {
    @GameTest(template="lab")
    public static void germaniumIsNotClippedOrGradedAsSilicon(GameTestHelper h){
        var pos=new BlockPos(4,2,4);
        h.setBlock(pos,AdvancedContent.METROLOGY_BENCH.get());
        try(var p=new LabTestPlayer(h.getLevel())){
            var be=(MetrologyBenchBlockEntity)h.getBlockEntity(pos);
            for(var item:java.util.List.of(com.nucleolab.orbital.Orbit.GE,AdvancedContent.HPGE_12N_INGOT)){
                be.inventory().setStackInSlot(0,item.toStack());
                var menu=p.inspect(be);
                h.assertTrue(menu.value(4)==be.sampleResistivityOhmCm(),"Ge menu "+menu.value(4));
                h.assertTrue(menu.value(6)==1 && be.evaluateFourPoint().classification().equals("hpge_grade"),"Ge classification");
            }
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void badgeMenuPreservesHighCounts(GameTestHelper h){
        var pos=new BlockPos(4,2,4);
        h.setBlock(pos,AdvancedContent.DOSIMETRY_READER_OVEN.get());
        try(var p=new LabTestPlayer(h.getLevel())){
            var be=(DosimetryReaderBlockEntity)h.getBlockEntity(pos);
            var badge=AdvancedContent.TLD_BADGE.toStack();
            PassiveDosimeterBadgeItem.expose(badge,5123.4);
            be.inventory().setStackInSlot(0,badge);
            int value=p.inspect(be).value(3);
            h.assertTrue(value==51234,"Badge menu "+value);
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void oldCardsKeepTheMeasurementUnit(GameTestHelper h){
        for(var entry:java.util.List.of(
                new String[]{"metrology_qa","fz_pin_grade","fz_pin_grade","Ω·cm"},
                new String[]{"metrology_qa","cv_vfd_volts","cv_vfd_volts","V"},
                new String[]{"metrology_qa","he_leak_log10","he_leak_log10","mbar"},
                new String[]{"control_room_scada","scada_monitor","test","µSv/h"},
                new String[]{"ionization_chamber","wire","cs137","V"},
                new String[]{"he3","bonner_3in","neutron_flux","cm"},
                new String[]{"mwpc_gem_tracker","mwpc","2d_beam_centered","mm"},
                new String[]{"tld","tld","personal_dose_uSv","µSv"},
                new String[]{DetectorArchetype.SDD_XRF.id,"modern_spec","Fe","eV"})){
            var card=SpectrumDataCardItem.of(new SpectrumReportComponent(entry[0],entry[1],true,100,entry[2],100,true));
            var lines=new java.util.ArrayList<Component>();
            card.getItem().appendHoverText(card,Item.TooltipContext.EMPTY,lines,TooltipFlag.NORMAL);
            var text=lines.stream().map(Component::getString).collect(java.util.stream.Collectors.joining(" "));
            h.assertTrue(text.contains(entry[3]) && !text.contains("keV") && !text.contains("nucleolab."),entry[0]+" "+text);
        }
        h.succeed();
    }
}
