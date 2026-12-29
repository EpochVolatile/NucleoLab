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
public final class ArchiveHallGameTests {
    @GameTest(template="lab",timeoutTicks=900)
    public static void archiveSectionsTripTheCorrectConsole(GameTestHelper h) {
        try(var player=new LabTestPlayer(h.getLevel())){
            for(String id:List.of("bubble_chamber","pound_rebka_tower","penning_trap","wu_cryostat","mmrtg_chamber","muography_telescope","oklo_reactor","cp1_pile","ucn_bottle","alpha_g_tower","ligo_kilonova","radiobiology_lab","th229_nuclear_clock","neutron_sans")){
                var hall=ScaleSites.halls(id).getFirst();
                h.assertTrue(hall.plan().hardware().containsValue(Blocks.WAXED_COPPER_BULB),id+" missing run lamp");
                var part=hall.plan().hardware().entrySet().stream().filter(e->e.getValue() instanceof ArcSection.Field)
                        .findFirst().orElseThrow().getKey();
                try(var plot=new ResearchCampusGameTests.Plot(h,player,Direction.EAST,id)){
                    var level=plot.level;
                    var p=plot.at(part.getX(),part.getY(),part.getZ());
                    var pos=plot.at(0,1,id.equals("cp1_pile")||id.equals("pound_rebka_tower")?4:3);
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
                        case "cp1_pile" -> cross(h,player,plot,-7,3,11,4);
                        case "bubble_chamber" -> cross(h,player,plot,0,4,7,1);
                        case "ucn_bottle" -> cross(h,player,plot,-3,4,8,1);
                        case "alpha_g_tower" -> cross(h,player,plot,0,4,6,1);
                    }
                }
            }
        }
        h.succeed();
    }
    @GameTest(template="lab",batch="bottleWalk",timeoutTicks=300)
    public static void neutronBottleAccessStaysOpenInBothDirections(GameTestHelper h){
        try(var player=new LabTestPlayer(h.getLevel())){
            player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            for(var facing:Direction.Plane.HORIZONTAL){
                try(var plot=new ResearchCampusGameTests.Plot(h,player,facing,"ucn_bottle")){
                    cross(h,player,plot,-3,4,8,1);
                }
            }
        }
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=400)
    public static void interferometerEndStation(GameTestHelper h){
        var level=h.getLevel();
        var tip=h.absolutePos(new BlockPos(2,1,2)).atY(240);
        try(var player=new LabTestPlayer(level)){
            player.setPos(tip.above(9).getBottomCenter());
            for(var dir:Direction.Plane.HORIZONTAL){
                var corner=tip.relative(dir.getOpposite(),4000);
                var start=tip.relative(dir.getOpposite(),95).relative(dir.getClockWise(),-2);
                var end=tip.relative(dir,2).relative(dir.getClockWise(),2).above(5);
                var volume=BlockPos.betweenClosed(start,end);
                for(var cell:volume)h.assertTrue(level.isEmptyBlock(cell),"Test clearance "+cell);
                String cmd="scale ligo_kilonova arm "+dir.getName()+" "+corner.getX()+" "+corner.getY()+" "+corner.getZ()+" 41";
                level.setBlock(tip.above(2),Blocks.BARREL.defaultBlockState(),18);
                try{
                    h.assertTrue(EndToEndMvpGameTests.run(player,cmd)==0&&level.isEmptyBlock(start)
                            &&level.getBlockState(tip.above(2)).is(Blocks.BARREL),"Protect end station");
                    level.setBlock(tip.above(2),Blocks.AIR.defaultBlockState(),18);
                    h.assertTrue(EndToEndMvpGameTests.run(player,cmd)==1,"Install end station "+dir);
                    var state=level.getBlockState(tip.above(2));
                    h.assertTrue(state.getBlock() instanceof ArcSection.Field && state.getValue(ArcSection.FACE)==dir
                            &&ArcSection.key(state).startsWith("field_exmirror_"),"Suspended mirror "+dir);
                }finally{
                    for(var cell:volume)if(!level.isEmptyBlock(cell))level.setBlock(cell,Blocks.AIR.defaultBlockState(),18);
                }
            }
        }
        h.succeed();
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
