package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.command.ScaleSites;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.frontier.MonumentalScanner;
import com.nucleolab.machine.ArcSection;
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
public final class BeamlineGameTests {
    @GameTest(template="lab",timeoutTicks=900)
    public static void beamlineSectionsTripTheCorrectConsole(GameTestHelper h) {
        try(var player=new LabTestPlayer(h.getLevel())){
            for(String id:List.of("linac_ring","csns_hall","ssrf_ring","ads_transmuter","ams_facility")){
                var hall=ScaleSites.halls(id).getFirst();
                var part=hall.plan().hardware().entrySet().stream().filter(e->e.getValue() instanceof ArcSection.Field)
                        .findFirst().orElseThrow().getKey();
                try(var plot=new ResearchCampusGameTests.Plot(h,player,Direction.EAST,id)){
                    var level=plot.level;
                    var p=plot.at(part.getX(),part.getY(),part.getZ());
                    var pos=plot.at(0,1,switch(id){case "linac_ring" -> 6;case "csns_hall" -> 5;case "ssrf_ring" -> 10;default -> 3;});
                    var c=(HallConsole)level.getBlockEntity(pos);
                    var menu=player.inspect(c);
                    var intact=level.getBlockState(p);
                    h.assertTrue(MonumentalScanner.scan(level,pos,hall.kind()).fullOneToOneScale(),id+" incomplete");
                    if(id.equals("ads_transmuter"))
                        h.assertTrue(c.inventory().getStackInSlot(0).getCount()==4 && menu.clickMenuButton(player,2)
                                && c.running(),"ADS exhibit stock / operation");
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
                    if(id.equals("csns_hall"))cross(h,player,plot,15);
                    if(id.equals("linac_ring")||id.equals("ssrf_ring"))cross(h,player,plot,21);
                }
            }
        }
        h.succeed();
    }
    private static void cross(GameTestHelper h,LabTestPlayer player,ResearchCampusGameTests.Plot plot,int center){
        var start=plot.at(1,1,center-8).getBottomCenter();
        player.setPos(start);
        player.setOnGround(true);
        for(var dir:List.of(plot.f,plot.f.getOpposite())){
            for(int i=0;i<16*8;i++){
                player.move(net.minecraft.world.entity.MoverType.SELF,
                        new net.minecraft.world.phys.Vec3(.125*dir.getStepX(),-.08,.125*dir.getStepZ()));
                player.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(0,-.55,0));
                h.assertTrue(plot.level.noCollision(player),"Bridge clearance "+player.position());
            }
            var target=plot.at(1,1,center+(dir==plot.f?8:-8)).getBottomCenter();
            h.assertTrue(player.position().distanceTo(target)<.01,"Interrupted crossing at "+player.position()+" to "+target);
        }
    }
}
