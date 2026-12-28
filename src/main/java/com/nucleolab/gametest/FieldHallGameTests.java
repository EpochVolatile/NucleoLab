package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.command.ScaleSites;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.frontier.MonumentalScanner;
import com.nucleolab.fusionlab.*;
import com.nucleolab.machine.ArcSection;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.fusionlab.FusionDesign.*;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class FieldHallGameTests {
    @GameTest(template="lab",timeoutTicks=900)
    public static void plasmaHallsRetainProfileAndTripOnWrongSegment(GameTestHelper h) {
        try(var user=new LabTestPlayer(h.getLevel())) {
            for(var dir:Direction.Plane.HORIZONTAL)for(var name:List.of("spi_mitigator","divertor_testbed","aneutronic_frc")){
                try(var site=new ResearchCampusGameTests.Plot(h,user,dir,name)){
                    var ctrl=site.at(0,1,3);
                    var c=(HallConsole)site.level.getBlockEntity(ctrl);
                    var hall=ScaleSites.halls(name).getFirst();
                    var kind=hall.kind();
                    if(name.equals("divertor_testbed")){
                        for(int sign:new int[]{-1,1}){
                            var mid=site.at(2*sign,1,9).getBottomCenter().lerp(site.at(3*sign,1,9).getBottomCenter(),.5);
                            var aisle=user.getDimensions(net.minecraft.world.entity.Pose.STANDING)
                                    .makeBoundingBox(mid).expandTowards(
                                            net.minecraft.world.phys.Vec3.atLowerCornerOf(dir.getNormal()).scale(3));
                            h.assertTrue(site.level.noCollision(user,aisle),"Cassette access "+dir+sign);
                        }
                    }
                    var prefix=switch(name){
                        case "spi_mitigator" -> "field_spi_";
                        case "divertor_testbed" -> "field_cassette_";
                        default -> "field_norman_";
                    };
                    var p=site.writes.entrySet().stream().filter(e->e.getValue().getBlock() instanceof ArcSection.Field
                            &&ArcSection.key(e.getValue()).startsWith(prefix)).findFirst().orElseThrow().getKey();
                    var s=site.level.getBlockState(p);
                    var menu=user.inspect(c);
                    h.assertTrue(MonumentalScanner.scan(site.level,ctrl,kind).fullOneToOneScale()
                            && menu.clickMenuButton(user,4)&&c.running(),"Run "+name+dir);
                    var drops=net.minecraft.world.level.block.Block.getDrops(s,site.level,p,null);
                    h.assertTrue(drops.size()==1 && drops.getFirst().is(NucleoLab.FIELD_ITEM.get()),"Return sector");
                    var state=drops.getFirst().get(net.minecraft.core.component.DataComponents.BLOCK_STATE);
                    h.assertTrue(state!=null&&state.apply(NucleoLab.FIELD_SECTION.get().defaultBlockState())==s,"Sector data");
                    for(var wrong:List.of(s.cycle(ArcSection.Field.SLOT),s.cycle(ArcSection.Field.PAGE),
                            s.setValue(ArcSection.FACE,dir.getOpposite()),Blocks.AIR.defaultBlockState())){
                        site.level.setBlock(p,wrong,18);
                        menu=user.inspect(c);
                        var gap=MonumentalScanner.nextPart(site.level,ctrl,kind,dir);
                        h.assertTrue(!c.running()&&gap!=null&&gap.pos().equals(p)&&gap.remaining()==1
                                &&!menu.clickMenuButton(user,HallConsole.RESTART),"Interlock "+name+dir);
                    }
                    site.level.setBlock(p,s,18);
                    h.assertTrue(menu.clickMenuButton(user,HallConsole.RESTART)&&!c.running()
                            &&menu.clickMenuButton(user,4)&&c.running(),"Repair "+name+dir);
                    user.closeContainer();
                }
            }
        }
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=1200)
    public static void sectionalFusionHalls(GameTestHelper h){
        var l=h.getLevel();
        var base=h.absolutePos(new BlockPos(3,1,3)).atY(243);
        try(var user=new LabTestPlayer(l)){
            for(var f:Direction.Plane.HORIZONTAL){
                var right=f.getClockWise();
                var lo=base.relative(right,-24).relative(f,2).below();
                var hi=base.relative(right,24).relative(f,55).above(34);
                for(int x=Math.min(lo.getX(),hi.getX())>>4;x<=(Math.max(lo.getX(),hi.getX())>>4);x++)
                    for(int z=Math.min(lo.getZ(),hi.getZ())>>4;z<=(Math.max(lo.getZ(),hi.getZ())>>4);z++)l.getChunk(x,z);
                for(var d:com.nucleolab.fusionlab.FusionDesign.values()){
                    user.setPos(base.getBottomCenter());
                    user.setYRot(f.toYRot());
                    var ctrl=base.relative(f,5).above();
                    String cmd="scale "+d.id;
                    var occupied=base.relative(f,16);
                    l.setBlock(occupied,Blocks.CHEST.defaultBlockState(),18);
                    var chest=l.getBlockEntity(occupied);
                    h.assertTrue(run(user,cmd)==0 && l.getBlockEntity(occupied)==chest
                            && l.isEmptyBlock(ctrl),"Do not build over chest "+d);
                    l.removeBlockEntity(occupied);
                    l.setBlock(occupied,Blocks.AIR.defaultBlockState(),18);
                    h.assertTrue(run(user,cmd)==1,"Scale "+d+f);
                    var c=(FusionConsole)l.getBlockEntity(ctrl);
                    var rig=c.installation();
                    h.assertTrue(rig!=null && rig.sectional && rig.ready(),"Binding "+d+f);
                    if(d==Z)h.assertTrue(rig.count(Part.LINE)==36&&rig.count(Part.BANK)==36,"36 branches");
                    if(d==ITER)h.assertTrue(rig.count(Part.BLANKET)>0&&rig.count(Part.CS)>0,"ITER inner wall");
                    if(d==CRAFT)h.assertTrue(rig.read(13)==3,"Three test stands");
                    if(d==NIF)h.assertTrue(((LaserIcfControllerBlockEntity)c).inspect().beamlineCount()==48,"48 groups");
                    if(d==SPARC||d==W7X)h.assertTrue(rig.count(Part.W)>=4,"Heat exhaust area "+d);
                    var piece=rig.parts().stream().filter(u->u.state().getBlock() instanceof ArcSection)
                            .findFirst().orElseThrow();
                    var original=piece.state();
                    var p=piece.pos();
                    var drops=net.minecraft.world.level.block.Block.getDrops(original,l,p,null);
                    h.assertTrue(drops.size()==1 && drops.getFirst().is(NucleoLab.FIELD_ITEM.get()),"Recover "+d);
                    var props=drops.getFirst().get(net.minecraft.core.component.DataComponents.BLOCK_STATE);
                    h.assertTrue(props!=null && props.apply(NucleoLab.FIELD_SECTION.get().defaultBlockState())==original,
                            "Retain section and facing "+d+f);
                    l.setBlock(p,original.setValue(ArcSection.FACE,f.getOpposite()),18);
                    rig.inspect(l);
                    h.assertTrue(p.equals(rig.fault)&&rig.reason==5,"Facing "+d);
                    l.setBlock(p,original.cycle(ArcSection.Field.PAGE),18);
                    rig.inspect(l);
                    h.assertTrue(p.equals(rig.fault)&&rig.reason==1,"Wrong page "+d);
                    l.setBlock(p,original.cycle(ArcSection.Field.SLOT),18);
                    rig.inspect(l);
                    h.assertTrue(p.equals(rig.fault)&&rig.reason==1,"Wrong sector "+d);
                    // The drawing must survive a reload even with a missing inlay.
                    var key=rig.at(0,0,1);
                    var stone=l.getBlockState(key);
                    l.setBlock(key,Blocks.AIR.defaultBlockState(),18);
                    var saved=c.saveWithFullMetadata(l.registryAccess());
                    c.loadWithComponents(saved,l.registryAccess());
                    h.assertTrue(c.installation().sectional,"Drawing after reload "+d);
                    l.setBlock(key,stone,18);
                    l.setBlock(p,original,18);
                    FusionSiteGameTests.verify(h,user,ctrl,d);
                    user.closeContainer();
                    for(var cell:BlockPos.betweenClosed(lo,hi))if(!l.isEmptyBlock(cell)){
                        l.removeBlockEntity(cell);
                        l.setBlock(cell,Blocks.AIR.defaultBlockState(),18);
                    }
                }
            }
        }
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=400)
    public static void uprightCyclotronInterlocks(GameTestHelper h){
        try(var user=new LabTestPlayer(h.getLevel())){
            for(var dir:Direction.Plane.HORIZONTAL){
                try(var site=new ResearchCampusGameTests.Plot(h,user,dir,"medical_cyclotron")){
                    var ctrl=site.at(0,1,3);
                    var c=(HallConsole)site.level.getBlockEntity(ctrl);
                    var menu=user.inspect(c);
                    var kind=ScaleSites.halls("medical_cyclotron").getFirst().kind();
                    h.assertTrue(MonumentalScanner.scan(site.level,ctrl,kind).fullOneToOneScale()
                            &&menu.clickMenuButton(user,5)&&c.running(),"Tune "+dir);
                    h.assertTrue(site.level.getBlockState(site.at(6,5,10)).is(
                            com.nucleolab.command.ResearchCampus.tube(7)),"Pharmacy tube clearance "+dir);
                    var pos=site.at(0,2,9);
                    var saved=site.level.getBlockState(pos);
                    site.level.setBlock(pos,saved.setValue(ArcSection.FACE,dir.getOpposite()),18);
                    menu=user.inspect(c);
                    var gap=MonumentalScanner.nextPart(site.level,ctrl,kind,dir);
                    h.assertTrue(!c.running()&&gap!=null&&gap.pos().equals(pos)&&gap.remaining()==1,"Magnet "+dir);
                    h.assertFalse(menu.clickMenuButton(user,HallConsole.RESTART),"Unsafe reset");
                    site.level.setBlock(pos,saved,18);
                    h.assertTrue(menu.clickMenuButton(user,HallConsole.RESTART)&&!c.running()
                            &&menu.clickMenuButton(user,5)&&c.running(),"Reset "+dir);
                    user.closeContainer();
                }
            }
        }
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=400)
    public static void sectorSelection(GameTestHelper h){
        var p=h.absolutePos(BlockPos.ZERO);
        for(var state:NucleoLab.FIELD_SECTION.get().getStateDefinition().getPossibleStates()){
            h.assertTrue(ArcSection.key(state).startsWith("field_"),"Field profile "+state);
            var solid=state.getCollisionShape(h.getLevel(),p);
            h.assertTrue(!solid.isEmpty()&&!Shapes.joinIsNotEmpty(solid,state.getShape(h.getLevel(),p),BooleanOp.NOT_SAME),
                    "Sector "+state);
        }
        h.succeed();
    }
}
