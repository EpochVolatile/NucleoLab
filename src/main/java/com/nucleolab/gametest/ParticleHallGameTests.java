package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.command.ScaleSites;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.frontier.MonumentalScanner;
import com.nucleolab.machine.ArcSection;
import com.nucleolab.machine.FieldMeshes;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class ParticleHallGameTests {
    @GameTest(template="lab")
    public static void phototubesFaceTheActiveVolume(GameTestHelper h) {
        var sphere=ScaleSites.halls("juno_sphere").getFirst().plan().blocks();
        var cylinder=ScaleSites.halls("super_k_tank").getFirst().plan().blocks();
        var solar=ScaleSites.halls("solar_core_lab").getFirst().plan().blocks();
        for(var plan:List.of(sphere,cylinder,solar)){
            int n=0;
            for(var entry:plan.entrySet()){
                var s=entry.getValue();
                if(!(s.getBlock() instanceof ArcSection.Field)||!ArcSection.key(s).startsWith("field_pmt"))continue;
                var p=entry.getKey();
                int x=p.getX(),y=p.getY(),z=p.getZ();
                var expected=plan==sphere?FieldMeshes.eye(0,x,y-24,z-28):
                        plan==solar?FieldMeshes.eye(2,x,y-11,z-15):
                        y==3||y==39?FieldMeshes.eye(1,0,y-21,0):FieldMeshes.eye(1,x,0,z-27);
                h.assertTrue(s==expected,"Incorrect mounting "+p);
                n++;
            }
            h.assertTrue(n>0,"Empty optical assembly");
        }
        for(int side:new int[]{-1,1})for(int y=4;y<=40;y+=3){
            String face=side<0?"vetoleft":"vetoright";
            var p=new BlockPos(side*12,y,13);
            var state=cylinder.get(p);
            h.assertTrue(state!=null && state.getBlock() instanceof ArcSection.Field
                    &&ArcSection.key(state).startsWith("field_"+face+"_"),"Missing outward veto "+p);
        }
        h.assertTrue(cylinder.get(new BlockPos(1,3,28))!=cylinder.get(new BlockPos(1,39,28)),
                "The opposing caps cannot share a normal");
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=900)
    public static void aWrongSectorCannotRunOrReset(GameTestHelper h) {
        try(var player=new LabTestPlayer(h.getLevel())){
            for(String id:List.of("juno_sphere","super_k_tank","solar_core_lab","onion_collider","legend_ge76")){
                var hall=ScaleSites.halls(id).getFirst();
                var part=hall.plan().hardware().entrySet().stream().filter(e->e.getValue() instanceof ArcSection.Field)
                        .findFirst().orElseThrow().getKey();
                try(var plot=new ResearchCampusGameTests.Plot(h,player,Direction.EAST,id)){
                    var level=plot.level;
                    var p=plot.at(part.getX(),part.getY(),part.getZ());
                    var pos=plot.at(0,1,id.equals("super_k_tank")?4:3);
                    var c=(HallConsole)level.getBlockEntity(pos);
                    var menu=player.inspect(c);
                    var intact=level.getBlockState(p);
                    h.assertTrue(MonumentalScanner.scan(level,pos,hall.kind()).fullOneToOneScale(),id+" incomplete");
                    var stock=c.inventory().serializeNBT(level.registryAccess());
                    level.setBlock(p,intact.setValue(ArcSection.FACE,Direction.NORTH),18);
                    var gap=MonumentalScanner.nextPart(level,pos,hall.kind(),Direction.WEST);
                    h.assertTrue(gap!=null&&gap.remaining()==1&&gap.pos().equals(p),id+" rotation missed");
                    menu=player.inspect(c);
                    h.assertTrue(c.halted()&&!menu.clickMenuButton(player,HallConsole.RESTART),id+" premature reset");
                    level.setBlock(p,Blocks.AIR.defaultBlockState(),18);
                    h.assertFalse(MonumentalScanner.scan(level,pos,hall.kind()).fullOneToOneScale(),id+" missing piece");
                    level.setBlock(p,intact,18);
                    h.assertTrue(menu.clickMenuButton(player,HallConsole.RESTART)&&!c.running()
                            &&stock.equals(c.inventory().serializeNBT(level.registryAccess())),id+" loss on repair");
                    player.closeContainer();
                }
            }
        }
        h.succeed();
    }
    @GameTest(template="lab",timeoutTicks=600)
    public static void bothBalloonStairsHaveALandingAndHeadroom(GameTestHelper h) {
        try(var player=new LabTestPlayer(h.getLevel())){
            for(String id:List.of("juno_sphere","solar_core_lab")){
                try(var plot=new ResearchCampusGameTests.Plot(h,player,Direction.SOUTH,id)){
                    int last=id.equals("juno_sphere")?33:9;
                    int rise=id.equals("juno_sphere")?20:4;
                    player.setPos(plot.at(0,1,4).getBottomCenter());
                    player.setOnGround(true);
                    for(int sign:new int[]{1,-1}){
                        int from=sign==1?4:last;
                        for(int z=from+sign;z>=4&&z<=last;z+=sign){
                            for(int step=0;step<8;step++) {
                                player.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(0,-.08,.125*sign));
                                player.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(0,-.55,0));
                            }
                            var foot=plot.at(0,1+Math.min(z-4,rise),z).getBottomCenter();
                            h.assertTrue(player.position().distanceTo(foot)<.01&&plot.level.noCollision(player),
                                    id+" obstruction at "+z+" "+player.position());
                        }
                    }
                }
            }
        }
        h.succeed();
    }
    @GameTest(template="lab")
    public static void bothInterferometerRoutesClearTheNeighbouringDetector(GameTestHelper h) {
        String campus="cosmos_antimatter_dome";
        var arm=com.nucleolab.command.ResearchCampus.wings(campus).stream()
                .filter(w->w.name().equals("ligo_kilonova")).findFirst().orElseThrow();
        try(var p=new LabTestPlayer(h.getLevel())){
            for(var facing:Direction.Plane.HORIZONTAL){
                p.setYRot(facing.toYRot());
                var corner=p.blockPosition().relative(facing,arm.z()+10).relative(facing.getClockWise(),arm.x()-30);
                var cells=com.nucleolab.command.ResearchCampus.drawing(p,campus);
                for(var dir:List.of(facing,facing.getClockWise())){
                    for(var pos:cells.keySet()){
                        var offset=pos.subtract(corner);
                        int along=offset.getX()*dir.getStepX()+offset.getZ()*dir.getStepZ();
                        int across=offset.getX()*dir.getClockWise().getStepX()+offset.getZ()*dir.getClockWise().getStepZ();
                        if(along>=69 && Math.abs(across)<=2 && offset.getY()>=0 && offset.getY()<=3)
                            h.fail("Arm extension intersects campus at "+pos);
                    }
                }
            }
        }
        h.succeed();
    }
}
