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
public final class IndustrialHallGameTests {
    @GameTest(template="lab",timeoutTicks=900)
    public static void industrialSectionsTripTheCorrectConsole(GameTestHelper h) {
        try(var player=new LabTestPlayer(h.getLevel())){
            for(String id:List.of("fuel_canyon","heavy_water_tower","nuclear_desalination","tritium_plant","ntr_rocket","nep_thruster_bay")){
                var hall=ScaleSites.halls(id).getFirst();
                var part=hall.plan().hardware().entrySet().stream().filter(e->e.getValue() instanceof ArcSection.Field)
                        .findFirst().orElseThrow().getKey();
                try(var plot=new ResearchCampusGameTests.Plot(h,player,Direction.EAST,id)){
                    var level=plot.level;
                    var p=plot.at(part.getX(),part.getY(),part.getZ());
                    var pos=plot.at(0,1,id.equals("fuel_canyon")||id.equals("tritium_plant")?4:3);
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
                    switch(id){
                        case "heavy_water_tower" -> {
                            cross(h,player,plot,0,4,11,6);
                            cross(h,player,plot,1,4,11,6);
                            landing(h,plot,-1,6);
                            landing(h,plot,-1,35);
                        }
                        case "tritium_plant" -> landing(h,plot,-3,9);
                        case "nuclear_desalination" -> cross(h,player,plot,-1,3,12,6);
                        case "ntr_rocket" -> cross(h,player,plot,5,3,11,6);
                        case "nep_thruster_bay" -> cross(h,player,plot,4,5,11,3);
                    }
                }
            }
        }
        h.succeed();
    }
    private static void landing(GameTestHelper h,ResearchCampusGameTests.Plot plot,int x,int y){
        var pos=plot.at(x,y,12);
        h.assertTrue(plot.level.isEmptyBlock(pos)&&plot.level.isEmptyBlock(pos.above())
                &&plot.level.getBlockState(pos.below()).isSolidRender(plot.level,pos.below()),"Ladder landing "+pos);
    }
    private static void cross(GameTestHelper h,LabTestPlayer player,ResearchCampusGameTests.Plot plot,int x,int from,int to,int high){
        var start=plot.at(x,1,from).getBottomCenter();
        player.setPos(start);
        player.setOnGround(true);
        for(var dir:List.of(plot.f,plot.f.getOpposite())){
            for(int i=0;i<(to-from)*8;i++){
                player.move(net.minecraft.world.entity.MoverType.SELF,
                        new net.minecraft.world.phys.Vec3(.125*dir.getStepX(),-.08,.125*dir.getStepZ()));
                player.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(0,-.55,0));
                h.assertTrue(plot.level.noCollision(player),"Stair clearance "+player.position());
            }
            var target=plot.at(x,dir==plot.f?high:1,dir==plot.f?to:from).getBottomCenter();
            h.assertTrue(player.position().distanceTo(target)<.01,"Interrupted crossing at "+player.position()+" to "+target);
        }
    }
}
