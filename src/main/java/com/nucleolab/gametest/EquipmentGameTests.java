package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.machine.EquipmentBlock;
import com.nucleolab.machine.InstrumentGeometry;
import com.nucleolab.command.VesselGallery;
import com.nucleolab.plant.WorkingVessel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class EquipmentGameTests {
    @GameTest(template="lab")
    public static void equipmentContactAndLight(GameTestHelper h) {
        var p=h.absolutePos(BlockPos.ZERO);
        int models=0,variants=0;
        for(var entry:NucleoLab.BLOCKS.getEntries()){
            if(!(entry.get() instanceof EquipmentBlock part))continue;
            models++;
            int[] pieces={0};
            InstrumentGeometry.describe(part.model,(x,y,z,u,v,w,m,t)->{
                h.assertTrue(x>=0&&y>=0&&z>=0&&u<=16&&v<=16&&w<=16&&x<u&&y<v&&z<w,part.model);
                pieces[0]++;
            });
            h.assertTrue(pieces[0]>3,part.model);
            for(var state:part.getStateDefinition().getPossibleStates()){
                var shape=state.getShape(h.getLevel(),p);
                var solid=state.getCollisionShape(h.getLevel(),p);
                h.assertTrue(!shape.isEmpty()&&!state.canOcclude()&&
                        !Shapes.joinIsNotEmpty(shape,solid,BooleanOp.NOT_SAME)&&
                        Shapes.joinIsNotEmpty(Shapes.block(),solid,BooleanOp.ONLY_FIRST),state.toString());
                variants++;
            }
        }
        System.out.println("Equipment shapes="+models+" variants="+variants);
        h.assertTrue(models>=60,"Missing equipment models");
        h.succeed();
    }

    @GameTest(template="lab")
    public static void returnLanesAndStairClearance(GameTestHelper h) {
        for(var t:VesselGallery.Exhibit.values()){
            var plant=WorkingVessel.of(t);
            var plan=plant.construction();
            int end=Math.max(t.axis()*2-2,plant.supplyZ+2);
            int start=t==VesselGallery.Exhibit.SCWR?5:plant.cycle.generates()?plant.turbineX+3:4;
            int steps=0;
            for(var e:plan.entrySet()){
                var p=e.getKey();
                if(p.getZ()<=end||p.getY()==0||!(e.getValue().getBlock() instanceof StairBlock))continue;
                for(int y=1;y<=3;y++)h.assertFalse(plan.containsKey(p.above(y)),t+" stair "+p);
                steps++;
            }
            h.assertTrue(steps>=20,t+" stair count");
            for(int deck=5;deck<=steps/2;deck+=5)for(int i=2;i<=9;i++)for(int lane=1;lane<=2;lane++){
                var p=new BlockPos(start-i,deck,end+1+lane);
                h.assertTrue(plan.containsKey(p),t+" gap "+p);
                for(int y=1;y<=3;y++)h.assertFalse(plan.containsKey(p.above(y)),t+" headroom "+p);
            }
        }
        h.succeed();
    }
}