package com.nucleolab.command;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.grid.*;
import com.nucleolab.power.PowerContent;
import com.nucleolab.radiation.*;
import com.nucleolab.reactor.*;
import com.nucleolab.team.*;
import java.util.*;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class ConstructionGameTests {
    private static Map<BlockPos,BlockState> drawing(GameTestHelper h,int dx){
        var plan=new LinkedHashMap<BlockPos,BlockState>();
        for(int i=0;i<2176;i++){
            var p=h.absolutePos(new BlockPos(dx+i%16,1+i/272,1+(i/16)%17));
            plan.put(p,(i%7==0?Blocks.CUT_COPPER:Blocks.SMOOTH_STONE).defaultBlockState());
        }
        var base=h.absolutePos(new BlockPos(dx+1,9,3));
        plan.put(base,com.nucleolab.field.Field.NANO.get().defaultBlockState());
        plan.put(base.above(),com.nucleolab.NucleoLab.STATION_TOP.get().defaultBlockState());
        return plan;
    }
    @GameTest(template="campus",timeoutTicks=380,batch="nucleolab_jobs")
    public static void budgetCancelConflictAndCommission(GameTestHelper h)throws CommandSyntaxException{
        var l=h.getLevel();
        var player=new FakePlayer(l,new GameProfile(UUID.randomUUID(),"Builder"));
        player.setPos(h.absolutePos(new BlockPos(21,2,22)).getCenter());
        var s=player.createCommandSourceStack().withPermission(2).withSuppressedOutput();
        var dispatcher=l.getServer().getCommands().getDispatcher();
        var left=drawing(h,1);var right=drawing(h,24);
        BlockPos early=left.keySet().iterator().next();
        var late=h.absolutePos(new BlockPos(16,8,17));
        l.setBlockAndUpdate(late,Blocks.BARREL.defaultBlockState());
        PlannedPlacement.Action build=()->PlannedPlacement.place(s,l,left)?1:0;
        h.assertTrue(PlannedPlacement.collect(s,player,false,build)==0 && l.isEmptyBlock(early),"Preflight must include final block");
        l.removeBlock(late,false);
        h.assertTrue(PlannedPlacement.collect(s,player,false,build)==1 && l.isEmptyBlock(early),"Large placement wrote immediately");
        h.assertTrue(dispatcher.execute("nucleolab build status",s)>0 && dispatcher.execute("nucleolab build cancel",s)>0,"Owner could not cancel");
        h.assertTrue(!PlannedPlacement.reserved(l,early) && l.isEmptyBlock(early),"Cancellation retained reservation");
        h.assertTrue(PlannedPlacement.collect(s,player,true,()->PlannedPlacement.place(s,l,right)?1:0)==1,"Sync path failed");
        var finished=new boolean[1];
        h.assertTrue(PlannedPlacement.collect(s,player,false,()->{
            if(build.run()==0)return 0;
            return PlannedPlacement.finish(()->{finished[0]=l.getBlockState(late)==left.get(late);return 1;});
        })==1,"Requeue failed");
        h.assertTrue(!finished[0] && PlannedPlacement.collect(s,player,false,build)==0,"Double-booked a site");
        h.assertTrue(dispatcher.execute("nucleolab perf",s)>0,"No diagnostics");
        var parsed=dispatcher.parse("nucleolab scale heps_ring instant",s);
        h.assertTrue(!parsed.getReader().canRead() && parsed.getContext().getCommand()!=null,"Instant argument missing");
        h.succeedWhen(()->{
            h.assertTrue(finished[0] && !PlannedPlacement.reserved(l,early),"Not commissioned");
            for(var cell:left.entrySet()){
                var pt=cell.getKey();
                h.assertTrue(l.getBlockState(pt)==cell.getValue() && l.getBlockState(pt.east(23))==cell.getValue(),"Staged mismatch "+pt);
            }
        });
    }
    @GameTest(template="campus",timeoutTicks=300,batch="nucleolab_jobs")
    public static void lateObstacleSurvives(GameTestHelper h)throws CommandSyntaxException{
        var l=h.getLevel();
        var player=new FakePlayer(l,new GameProfile(UUID.randomUUID(),"OtherBuilder"));
        var s=player.createCommandSourceStack().withPermission(2).withSuppressedOutput();
        var left=drawing(h,1);
        var late=h.absolutePos(new BlockPos(16,8,17));
        var finished=new boolean[1];
        h.assertTrue(PlannedPlacement.collect(s,player,false,()->{
            if(!PlannedPlacement.place(s,l,left))return 0;
            return PlannedPlacement.finish(()->{finished[0]=true;return 1;});
        })==1,"Failed to start");
        l.setBlockAndUpdate(late,Blocks.BARREL.defaultBlockState());
        h.succeedWhen(()->{
            h.assertTrue(!PlannedPlacement.reserved(l,late),"Still working");
            h.assertTrue(l.getBlockState(late).is(Blocks.BARREL) && !finished[0],"Replaced player storage or stocked an incomplete site");
        });
    }

    /** One real server thread: 8 members + 8 visitors issue conflicting packets in the same tick. */
    @GameTest(template="campus",timeoutTicks=260,batch="nucleolab_smp")
    public static void concurrentClassWithLiveGridAndConstruction(GameTestHelper h)throws CommandSyntaxException{
        var level=h.getLevel();
        var panel=h.absolutePos(new BlockPos(26,5,13));
        for(int i=0;i<=2;i++)for(var part:PoolBlueprint.layer(i)){
            var pos=PoolStructure.at(panel,Direction.NORTH,3,part.x(),part.y(),part.z());
            level.setBlockAndUpdate(pos,part.block().defaultBlockState());
        }
        var core=(PoolReactorControllerBlockEntity)level.getBlockEntity(panel);
        h.assertTrue(core.inspect().valid(),"Invalid pool fixture");
        for(int i=0;i<100;i++)
            level.setBlockAndUpdate(panel.offset(i%10-5,5,i/10-6),RadiationContent.GAMMA.get().defaultBlockState());
        var station=panel.west(7);
        level.setBlockAndUpdate(station,com.nucleolab.climate.ClimateContent.Kind.OBSERVER.get().defaultBlockState());
        level.setBlockAndUpdate(station.above(),com.nucleolab.oncology.Clinic.FAN.get().defaultBlockState()
                .setValue(com.nucleolab.oncology.Station.FACE,Direction.UP));
        var exhaust=level.getCapability(Capabilities.EnergyStorage.BLOCK,station.above(),Direction.EAST);

        var hub=panel.east(7);
        level.setBlockAndUpdate(hub,Grid.HUB.get().defaultBlockState());
        level.setBlockAndUpdate(hub.west(),Grid.RACK.get().defaultBlockState());
        level.setBlockAndUpdate(hub.above(),Grid.BUS.get().defaultBlockState());
        var drawer=(Frame)level.getBlockEntity(hub.west());
        h.assertTrue(drawer.insert(Grid.PACK.toStack()),"Could not mount storage");
        level.setBlockAndUpdate(hub.below(),PowerContent.BUFFER.get().defaultBlockState());
        var energy=level.getCapability(Capabilities.EnergyStorage.BLOCK,hub.below(),Direction.UP);

        var roster=ResearchData.get(level).roster;
        var students=new FakePlayer[16];
        var rows=new ArrayList<TranslatableContents>();
        String team="lab"+UUID.randomUUID().toString().substring(0,8);
        for(int i=0;i<students.length;i++){
            var p=students[i]=new FakePlayer(level,new GameProfile(UUID.randomUUID(),"Learner"+i)){
                @Override protected int getPermissionLevel(){return 0;}
                @Override public void sendSystemMessage(Component c){
                    if(c.getContents() instanceof TranslatableContents tr && tr.getKey().equals("ops.nucleolab.perf.row"))rows.add(tr);
                }
                @Override public boolean acceptsSuccess(){return true;}
            };
            p.setGameMode(GameType.SURVIVAL);
            p.setPos(panel.offset(i%4-2,0,-1-i/4).getCenter());
            p.containerMenu=new PoolReactorMenu(1,p.getInventory(),panel);
            if(i==0){
                roster.create(p.getUUID(),"Learner0",team);
                Access.placed(core,p);
                p.setShiftKeyDown(true);
                h.assertTrue(Access.key(p,panel),"No team lock");
                p.setShiftKeyDown(false);
            }else if(i<8){
                roster.invite(students[0].getUUID(),p.getUUID());
                roster.accept(p.getUUID(),"Learner"+i,team);
            }
        }
        var source=students[0].createCommandSourceStack().withPermission(2);
        var plan=drawing(h,1);
        boolean[] finished={false};
        h.assertTrue(PlannedPlacement.collect(source,students[0],false,()->{
            if(!PlannedPlacement.place(source,level,plan))return 0;
            return PlannedPlacement.finish(()->{finished[0]=true;return 1;});
        })==1,"No queued work");
        long[] nanos=new long[100];
        for(int t=0;t<nanos.length;t++){
            int tick=t;
            h.runAfterDelay(t+1,()->{
                long start=System.nanoTime();
                energy.receiveEnergy(320,false);
                exhaust.receiveEnergy(10,false);
                for(int i=0;i<students.length;i++){
                    var p=students[i];
                    var dose=RadiationField.at(level,RadiationField.center(p.blockPosition()));
                    h.assertTrue(dose.gamma()>0.08,"Missing gamma source");
                    if(tick%5!=0)continue;
                    var action=i%2==0?ReactorControlActionPayload.Action.WITHDRAW:ReactorControlActionPayload.Action.INSERT;
                    h.assertTrue(new ReactorControlActionPayload(panel,1,action).apply(p)==(i<8),"Write rights "+i);
                }
                nanos[tick]=System.nanoTime()-start;
            });
        }
        h.runAfterDelay(nanos.length+2,()->{
            h.assertTrue(finished[0] && drawer.stored()>0 && core.insertion()==1.0,"Incomplete concurrent load");
            h.assertTrue(level.getBlockEntity(station.above()) instanceof com.nucleolab.oncology.Station.Unit fan
                    && fan.powered(),"No concurrent ventilation");
            try{
                var commands=level.getServer().getCommands().getDispatcher();
                h.assertTrue(commands.execute("nucleolab perf",source)>0 && !rows.isEmpty()
                        && rows.stream().anyMatch(r->!r.getArgs()[4].equals("–")),"Empty /perf diagnostics");
            }catch(CommandSyntaxException e){throw new AssertionError(e);}
            Arrays.sort(nanos);
            h.assertTrue(nanos[0]>0,"Missing tick sample");
            System.out.printf(Locale.ROOT,"SMP26 GameTest 16 players 100 callbacks mean=%.1f p95=%.1f max=%.1f us grid=%d FE%n",
                    Arrays.stream(nanos).average().orElseThrow()/1000,nanos[94]/1000.0,nanos[99]/1000.0,drawer.stored());
            h.succeed();
        });
    }

    @GameTest(template="campus",timeoutTicks=270,batch="campus_phases")
    public static void campusPlansYieldBetweenDrawingsAndBeforeInstallation(GameTestHelper h)throws CommandSyntaxException{
        var l=h.getLevel();
        var builder=new FakePlayer(l,new GameProfile(UUID.randomUUID(),"Architect"));
        var s=builder.createCommandSourceStack().withPermission(2).withSuppressedOutput();
        var left=drawing(h,1);
        var right=drawing(h,24);
        var first=left.keySet().iterator().next();
        var last=h.absolutePos(new BlockPos(39,8,17));
        List<Long> frames=new ArrayList<>();
        Runnable section=()->frames.add(l.getGameTime());
        long[] assembled={-1};
        long[] finished={-1};
        var schedule=List.of(section,section,section,section);
        h.assertTrue(PlannedPlacement.collect(s,builder,false,()->PlannedPlacement.campus(schedule,()->{
            assembled[0]=l.getGameTime();
            if (!PlannedPlacement.place(s,l,left)||!PlannedPlacement.place(s,l,right))return 0;
            return PlannedPlacement.finish(()->{finished[0]=l.getGameTime();return 1;});
        })?1:0)==1,"Could not schedule campus");
        h.succeedWhen(()->{
            h.assertTrue(finished[0]>=0,"Awaiting commissioning");
            h.assertTrue(l.getBlockState(first)==left.get(first)&&l.getBlockState(last)==right.get(last),"Parts lost in stages");
        });
        h.onEachTick(()->{
            if(assembled[0]<0)return;
            h.assertTrue(frames.size()==4 && new HashSet<>(frames).size()==4 && frames.getLast()<assembled[0],
                    "Campus combined multiple drawings and the final assembly in one server tick");
        });
    }

    @GameTest(template="campus",timeoutTicks=270,batch="campus_clearance")
    public static void campusInspectsAllJoinedSheetsBeforeWriting(GameTestHelper h)throws CommandSyntaxException{
        var l=h.getLevel();
        var builder=new FakePlayer(l,new GameProfile(UUID.randomUUID(),"Draftsman"));
        var s=builder.createCommandSourceStack().withPermission(2).withSuppressedOutput();
        var left=drawing(h,1);
        var right=drawing(h,24);
        var first=left.keySet().iterator().next();
        var last=h.absolutePos(new BlockPos(39,8,17));
        var marker=new boolean[2];
        h.assertTrue(PlannedPlacement.collect(s,builder,false,()->PlannedPlacement.campus(List.of(),()->{
            if (!PlannedPlacement.place(s,l,left)||!PlannedPlacement.place(s,l,right))return 0;
            // A later section encounters storage after the sheets have been handed in.
            l.setBlockAndUpdate(last,Blocks.BARREL.defaultBlockState());
            marker[0]=true;
            return PlannedPlacement.finish(()->{marker[1]=true;return 1;});
        })?1:0)==1,"Could not schedule second campus");
        h.onEachTick(()->h.assertTrue(l.isEmptyBlock(first),"A rejected campus started writing the first drawing"));
        h.succeedWhen(()->{
            h.assertTrue(marker[0] && !PlannedPlacement.reserved(l,first),"Survey still pending");
            h.assertTrue(l.getBlockState(last).is(Blocks.BARREL) && l.isEmptyBlock(first) && !marker[1],
                    "Campus had already written the first drawing when the final sheet was rejected");
        });
    }

    @GameTest(template="campus",timeoutTicks=220,batch="survey_rejection")
    public static void inspectLastAirCellAndRejectBeforeFirstWrite(GameTestHelper h)throws CommandSyntaxException{
        var l=h.getLevel();
        var builder=new FakePlayer(l,new GameProfile(UUID.randomUUID(),"Surveyor"));
        var s=builder.createCommandSourceStack().withPermission(2).withSuppressedOutput();
        var from=h.absolutePos(new BlockPos(1,1,1));
        var far=h.absolutePos(new BlockPos(19,16,20));
        var plan=drawing(h,1);
        // The obstacle is in the clearance envelope, outside the block drawing itself.
        l.setBlockAndUpdate(far,Blocks.BARREL.defaultBlockState());
        h.assertTrue(PlannedPlacement.collect(s,builder,false,()->{
            if(ScaleSites.obstruction(builder,from,far)!=null)return 0;
            return PlannedPlacement.place(s,l,plan)?1:0;
        })==1 && PlannedPlacement.reserved(l,far),"Unreserved clearance envelope");
        h.succeedWhen(()->{
            h.assertTrue(!PlannedPlacement.reserved(l,far),"Survey still pending");
            h.assertTrue(l.getBlockState(far).is(Blocks.BARREL) && l.isEmptyBlock(from),"Obstruction discovered after writing blocks");
        });
    }

    @GameTest(template="campus",timeoutTicks=270,batch="survey_phases")
    public static void stagedDrawingSupportsCancelAndLastCellValidation(GameTestHelper h)throws CommandSyntaxException{
        var l=h.getLevel();
        var builder=new FakePlayer(l,new GameProfile(UUID.randomUUID(),"Drawing"));
        var s=builder.createCommandSourceStack().withPermission(2).withSuppressedOutput();
        var cmd=l.getServer().getCommands().getDispatcher();
        var proposal=drawing(h,1);
        var first=proposal.keySet().iterator().next();
        var obstacle=h.absolutePos(new BlockPos(16,8,17));
        var incoming=new LinkedHashMap<BlockPos,BlockState>();
        var started=new boolean[1];
        PlannedPlacement.Action build=()->{
            if(!PlannedPlacement.drawInStages(incoming,List.of(()->incoming.putAll(proposal)),proposal.size(),()->null))return 0;
            return PlannedPlacement.finish(()->{started[0]=true;return 1;});
        };
        h.assertTrue(PlannedPlacement.collect(s,builder,false,build)==1 && incoming.isEmpty(),"Drawing was eager");
        h.assertTrue(cmd.execute("nucleolab build status",s)>0 && cmd.execute("nucleolab build cancel",s)>0,
                "Draft could not be cancelled");
        l.setBlockAndUpdate(obstacle,Blocks.BARREL.defaultBlockState());
        h.assertTrue(PlannedPlacement.collect(s,builder,false,build)==1,"Second drawing refused");
        h.succeedWhen(()->{
            h.assertTrue(!incoming.isEmpty() && !PlannedPlacement.reserved(l,first),"No completed site survey");
            h.assertTrue(!started[0] && l.isEmptyBlock(first) && l.getBlockState(obstacle).is(Blocks.BARREL),
                    "Draft with a late obstacle was commissioned");
        });
    }
}
