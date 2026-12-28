package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.accelerator.HotCellBlockEntity;
import com.nucleolab.accelerator.IsotopeTargetBlockEntity;
import com.nucleolab.applied.RadonMitigationBlockEntity;
import com.nucleolab.frontier.KilopowerBlockEntity;
import com.nucleolab.machine.ArcSection;
import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.oncology.RoomAir;
import com.nucleolab.quantum.BindingEnergyBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class CampusStationGameTests {
    private CampusStationGameTests() {}

    @GameTest(template="lab",batch="campusStations",timeoutTicks=600)
    public static void rotatedCampusStations(GameTestHelper h){
        var level=h.getLevel();
        try(var player=new LabTestPlayer(level)){
            for(var f:Direction.Plane.HORIZONTAL){
                try(var plot=new ResearchCampusGameTests.Plot(h,player,f,"frontier_spaceport")){
                    var desk=(KilopowerBlockEntity)level.getBlockEntity(plot.at(-4,1,10));
                    h.assertTrue(desk.hasArray()&&desk.deployAndStart(player),"Kilopower "+f);
                    FieldMeshes.draw("lunar",f,(p,s)->{
                        var at=plot.at(p.getX()-4,1+p.getY(),12+p.getZ());
                        h.assertTrue(level.getBlockState(at)==s,"Panel "+at);
                        level.setBlock(at,s.setValue(ArcSection.FACE,f.getOpposite()),18);
                        h.assertFalse(desk.deployAndStart(null),"Rotated panel "+at);
                        level.setBlock(at,Blocks.AIR.defaultBlockState(),18);
                        h.assertFalse(desk.deployAndStart(null),"Missing panel "+at);
                        level.setBlock(at,s,18);
                    });
                    h.assertTrue(desk.deployAndStart(player),"Power after repair");
                }
                try(var plot=new ResearchCampusGameTests.Plot(h,player,f,"accelerator_isotope_center")){
                    var target=(IsotopeTargetBlockEntity)level.getBlockEntity(plot.at(-8,1,10));
                    var hot=(HotCellBlockEntity)level.getBlockEntity(plot.at(-3,1,10));
                    var cart=plot.at(-6,1,10);
                    h.assertFalse(hot.unloadCart(cart,f,player),"Empty cart");
                    h.assertTrue(target.irradiateTarget(player),"Produce target");
                    var cargo=target.inventory().getStackInSlot(2).copy();
                    var glass=plot.at(-3,2,12);
                    for(var at:java.util.List.of(glass,cart.above(),plot.at(-8,2,12))){
                        var part=level.getBlockState(at);
                        level.setBlock(at,Blocks.AIR.defaultBlockState(),18);
                        h.assertFalse(hot.unloadCart(cart,f,player),"Incomplete transfer path "+at);
                        level.setBlock(at,part,18);
                    }
                    hot.configure(true,false,true);
                    h.assertFalse(hot.unloadCart(cart,f,player),"Open cell");
                    hot.configure(true,true,true);
                    h.assertTrue(ItemStack.matches(cargo,target.inventory().getStackInSlot(2))
                            &&hot.unloadCart(cart,f,player)&&target.inventory().getStackInSlot(2).isEmpty()
                            &&ItemStack.matches(cargo,hot.inventory().getStackInSlot(0)),"One capsule");
                    h.assertTrue(target.irradiateTarget(player)&&!hot.unloadCart(cart,f,player)
                            &&!target.inventory().getStackInSlot(2).isEmpty(),"Occupied input");
                    h.assertTrue(hot.processAndRelease(player)&&hot.unloadCart(cart,f,player)
                            &&!hot.unloadCart(cart,f,player),"QC and second transfer");
                }
                try(var plot=new ResearchCampusGameTests.Plot(h,player,f,"applied_nuclear_park")){
                    var desk=(RadonMitigationBlockEntity)level.getBlockEntity(plot.at(-4,1,8));
                    var air=new RoomAir();
                    var point=plot.at(-4,1,10);
                    var control=plot.at(-1,2,10);
                    var door=plot.at(-7,1,10);
                    h.assertTrue(level.getBlockState(door).is(Blocks.OAK_DOOR)
                            &&level.getBlockState(door.above()).is(Blocks.OAK_DOOR),"Service access "+f);
                    var initial=level.getBlockState(control);
                    h.assertTrue(initial.is(Blocks.LEVER)&&!desk.sampleRoom().exhaust(),"Fan off "+f);
                    air.sample(level,point,0);
                    var still=air.sample(level,point,1600);
                    level.setBlockAndUpdate(control,initial.setValue(LeverBlock.POWERED,true));
                    var vent=air.sample(level,point,2000);
                    h.assertTrue(still.concentration()>100&&desk.sampleRoom().exhaust()&&vent.mitigated()
                            &&vent.concentration()<still.concentration(),"Connected exhaust "+still+" → "+vent);
                    level.setBlockAndUpdate(control,initial);
                    h.assertFalse(desk.sampleRoom().exhaust(),"Stop fan");
                    level.setBlock(point,Blocks.STONE.defaultBlockState(),18);
                    h.assertTrue(desk.sampleRoom()==null,"Obstructed sample");
                    level.setBlock(point,Blocks.AIR.defaultBlockState(),18);
                }
                try(var plot=new ResearchCampusGameTests.Plot(h,player,f,"quantum_nuclear_lab")){
                    var desk=(BindingEnergyBlockEntity)level.getBlockEntity(plot.at(-4,1,8));
                    FieldMeshes.draw("mass",f,(p,s)->{
                        var at=plot.at(-4+p.getX(),1+p.getY(),10+p.getZ());
                        h.assertTrue(desk.getBlockPos().equals(FieldMeshes.massDesk(level,at,f)),"Mass readout "+at);
                        level.setBlock(at,Blocks.AIR.defaultBlockState(),18);
                        h.assertTrue(FieldMeshes.massDesk(level,at,f)==null,"Detached readout "+at);
                        level.setBlock(at,s,18);
                    });
                    h.assertTrue(!desk.evaluate().exothermic()&&desk.runAnalysis(player)&&desk.analyzed(),"Iron "+f);
                }
                for(String key:java.util.List.of("lunar","mass","target","cart","antitrap","shortarms")){
                    FieldMeshes.draw(key,f,(p,s)->{
                        var at=player.blockPosition().above();
                        var shape=s.getShape(level,at);
                        h.assertTrue(!shape.isEmpty()&&!Shapes.joinIsNotEmpty(shape,s.getCollisionShape(level,at),
                                BooleanOp.NOT_SAME),"Collision "+key+" "+p+" "+f);
                    });
                }
            }
        }
        h.succeed();
    }
}
