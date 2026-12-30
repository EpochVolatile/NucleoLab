package com.nucleolab.field;

import com.nucleolab.detector.*;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.PhotodetectorType;
import com.nucleolab.physics.field.FieldPhysics.Spectrum;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class SurveyGameTests {
    @GameTest(template="lab")
    public static void separateFieldChannels(GameTestHelper h){
        var l=h.getLevel();
        var p=FakePlayerFactory.getMinecraft(l);
        var q=h.absolutePos(new BlockPos(4,3,4));
        var old=p.getOffhandItem();
        var at=p.position();
        float yaw=p.getYRot(),pitch=p.getXRot();
        try{
            p.moveTo(q.getX()+.5,q.getY()+.5-p.getEyeHeight(),q.getZ()-1.5,0,0);
            var signal=Spectrum.BACKGROUND;
            p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
            h.assertTrue(FieldItem.auxiliary(p,signal)==null,"Ordinary meter must work alone");
            p.setItemInHand(InteractionHand.OFF_HAND,GasDetectorItem.of(GasDetectorComponent.ideal(DetectorArchetype.IONIZATION_CHAMBER,false)));
            h.assertTrue(Component.translatable("bench.nucleolab.check").equals(FieldItem.auxiliary(p,signal)),"Uncalibrated tube");
            p.setItemInHand(InteractionHand.OFF_HAND,GasDetectorItem.of(GasDetectorComponent.ideal(DetectorArchetype.IONIZATION_CHAMBER,true)));
            h.assertTrue(FieldItem.auxiliary(p,signal).getString().contains("µSv/h"),"Ambient dose");
            p.setItemInHand(InteractionHand.OFF_HAND,DetectorProbeItem.of(DetectorProbeComponent.ideal(
                    DetectorArchetype.NAI_TL,PhotodetectorType.PMT_BIALKALI,true)));
            h.assertTrue(FieldItem.auxiliary(p,signal).getString().contains("X+0.00"),"Gradient channel");
            var chip=SemiconductorDetectorComponent.ideal(DetectorArchetype.SBD_SILICON,true);
            p.setItemInHand(InteractionHand.OFF_HAND,SemiconductorDetectorItem.of(chip));
            l.setBlock(q,Field.ZIRCON.get().defaultBlockState(),18);
            h.assertTrue(FieldItem.auxiliary(p,signal).getString().contains(Field.ZIRCON.get().getName().getString()),"Exposed face");
            l.setBlock(q.north(),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),18);
            h.assertTrue(Component.translatable("bench.nucleolab.close").equals(FieldItem.auxiliary(p,signal)),"No see-through");
            p.setItemInHand(InteractionHand.OFF_HAND,SemiconductorDetectorItem.of(chip.contaminated()));
            h.assertTrue(Component.translatable("bench.nucleolab.check").equals(FieldItem.auxiliary(p,signal)),"Surface contamination");
        }finally{
            p.setItemInHand(InteractionHand.OFF_HAND,old);
            p.moveTo(at.x,at.y,at.z,yaw,pitch);
        }
        h.succeed();
    }
}
