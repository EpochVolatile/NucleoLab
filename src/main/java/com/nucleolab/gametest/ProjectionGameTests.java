package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.command.VesselGallery;
import com.nucleolab.fusion.*;
import com.nucleolab.fusionlab.*;
import com.nucleolab.guide.*;
import com.nucleolab.machine.*;
import com.nucleolab.hv.*;
import com.nucleolab.oncology.*;
import com.nucleolab.plant.*;
import com.nucleolab.power.*;
import com.nucleolab.reactor.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import static net.minecraft.world.InteractionHand.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class ProjectionGameTests {
    private static Survey.Cell find(Survey plan,Block block){
        return plan.cells.stream().filter(c->c.state().is(block)).findFirst().orElseThrow();
    }
    @GameTest(template="lab",batch="drawing_book",timeoutTicks=300)
    public static void allDrawingsRotateAsBuiltAndAreCostedOnce(GameTestHelper h){
        Set<String> keys=new HashSet<>();
        for(var s:ConstructionBook.ALL){
            h.assertTrue(keys.add(s.key()),"Duplicate drawing "+s.key());
            Survey first=null;
            Map<Item,Integer> cost=null;
            for(Direction d:Direction.Plane.HORIZONTAL){
                var plan=s.layout(d);
                var list=plan.new Progress().pending();
                if(first==null){first=plan;cost=list;}
                h.assertTrue(plan.total>0&&first.width==plan.width&&first.depth==plan.depth&&first.height==plan.height
                        &&plan.total==first.total&&cost.equals(list),s.key()+" rotation "+d);
                for(int i=0;i<plan.cells.size();i++){
                    var c=plan.cells.get(i);
                    var state=c.state();
                    h.assertTrue(plan.index(c.pos())==i&&c.pos().getY()>=0&&c.pos().getY()<plan.height,"index");
                    if(state.getBlock() instanceof ArcSection b)
                        h.assertTrue(ArcSection.canonical(state)&&b.profiles().containsKey(ArcSection.key(state)),"unknown die");
                    if(!c.clear()&&c.quantity()==0){
                        var b=state.getBlock();
                        h.assertTrue(b instanceof FlashSuite||b instanceof LineSection||b instanceof InstrumentSection
                                ||b instanceof StationTop,"Unobtainable material "+state);
                    }
                }
            }
        }
        for(var k:com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind.values())
            h.assertTrue(keys.contains("class_"+k.id)&&keys.contains("hall_"+k.id),"Missing scale "+k);
        h.succeed();
    }
    @GameTest(template="lab",batch="drawing_book",timeoutTicks=300)
    public static void operationalHallsIncludePowerAndEveryInterlockedCell(GameTestHelper h){
        for(var dir:Direction.Plane.HORIZONTAL){
            for(var d:FusionDesign.values()){
                var plan=ConstructionBook.get(d.id).layout(dir);
                var control=find(plan,FusionInstallation.control(d));
                var site=new FusionInstallation(d,control.pos(),dir.getOpposite(),true);
                var port=plan.at(site.at(0,0,-1));
                h.assertTrue(port!=null&&port.state().is(PowerContent.BUFFER.get()),"Missing feed in "+d+" "+dir);
                h.assertTrue(control.state().getValue(HORIZONTAL_FACING)==site.front,"Wrong panel");
                for(var cp:site.parts()){
                    var cell=plan.at(cp.pos());
                    h.assertTrue(cell!=null&&Survey.matches(cp.state(),cell.state()),"Wrong fusion part");
                }
            }
            for(var type:VesselGallery.Exhibit.values()){
                var plan=ConstructionBook.get(type.id).layout(dir);
                var v=WorkingVessel.of(type);
                var root=find(plan,PlantContent.REACTOR_CONTROLLER.get()).pos();
                for(var p:v.construction().keySet()){
                    var c=plan.at(v.at(root,dir.getOpposite(),p));
                    var expected=v.oriented(p,dir);
                    h.assertTrue(c!=null&&c.state().is(expected.getBlock()),"Wrong vessel position");
                    if(expected.getBlock() instanceof ArcSection||expected.hasProperty(HORIZONTAL_FACING))
                        h.assertTrue(Survey.matches(expected,c.state()),"Wrong vessel direction");
                }
            }
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="drawing_book")
    public static void surveyOnlyCountsTruePlacementsAndLiveChanges(GameTestHelper h){
        for(var d:Direction.Plane.HORIZONTAL){
            var plan=ConstructionBook.get("flash").layout(d);
            var kit=Clinic.FLASH.get().asItem();
            var p=plan.new Progress();
            h.assertTrue(plan.total==19&&p.unknown()==19&&p.pending().get(kit)==1
                    &&p.pending(0).get(kit)==1&&p.pending(1).isEmpty()&&p.pending(2).isEmpty(),"One kit");
            for(int i=0;i<19;i++){
                p.update(i,Survey.Mark.MATCH);
                h.assertTrue(!p.update(i,Survey.Mark.MATCH),"No double credit");
            }
            var root=plan.index(BlockPos.ZERO.relative(d));
            var state=plan.cells.get(root).state();
            h.assertTrue(state.getValue(FlashSuite.PART)==1&&p.complete()&&p.pending().get(kit)==0,"root");
            p.update(root,Survey.assess(state,state.setValue(FlashSuite.FACE,d)));
            h.assertTrue(p.wrong()==1&&p.correct()==18&&!p.complete()&&p.pending().get(kit)==1,"Reversal");
            p.update(root,Survey.Mark.OUTSIDE);
            h.assertTrue(p.outside()==1&&p.wrong()==0&&!p.complete(),"Blocked height");
            p.update(root,Survey.Mark.UNSEEN);
            h.assertTrue(p.outside()==0&&p.unknown()==1&&!p.complete(),"Dormant");
            p.update(root,Survey.Mark.MATCH);
            h.assertTrue(p.complete()&&p.done(0)==p.onLayer(0),"Resume");
            var dac=ConstructionBook.get("dac").layout(d);
            var bill=dac.new Progress();
            var arc=find(dac,NucleoLab.ARC_SECTION.get());
            int available=bill.shaped(-1,arc.state());
            int parts=bill.shaped(arc.pos().getY(),arc.state());
            bill.update(dac.index(arc.pos()),Survey.Mark.MATCH);
            h.assertTrue(parts>0&&available>=parts&&bill.shaped(-1,arc.state())==available-1
                    &&bill.shaped(arc.pos().getY(),arc.state())==parts-1,"Recovered section quantity");
            var twin=ConstructionBook.get("line").layout(d);
            var feet=twin.cells.stream().filter(c->c.state().is(HighVoltage.PYLON.get())).toList();
            h.assertTrue(feet.size()==2&&twin.new Progress().pending().equals(Map.of(HighVoltage.PYLON.asItem(),2))
                    &&new Span(feet.getFirst().pos(),feet.getLast().pos(),d.getOpposite(),d.getOpposite(),true).aligned(),"Wrong span");
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="drawing_build",timeoutTicks=400)
    public static void projectedReactorsPassActualWorldInspection(GameTestHelper h){
        var l=h.getLevel();
        var base=h.absolutePos(new BlockPos(4,2,4)).atY(206);
        for(var d:Direction.Plane.HORIZONTAL)for(String name:List.of("pool","cycle","mini","research","sparc_tokamak")){
            var plan=ConstructionBook.get(name).layout(d);
            for(var c:plan.cells){
                var p=base.offset(c.pos());
                l.getChunkAt(p);
                l.setBlock(p,c.state(),18);
            }
            try{
                if(name.equals("mini")){
                    var p=base.offset(find(plan,FusionContent.CONTROLLER.get()).pos());
                    h.assertTrue(TokamakStructure.inspect(l,p,d.getOpposite()).ready(),"Mini ring "+d);
                }else if(name.equals("sparc_tokamak")){
                    var panel=base.offset(find(plan,FusionInstallation.control(FusionDesign.SPARC)).pos());
                    var site=new FusionInstallation(FusionDesign.SPARC,panel,d.getOpposite(),true);
                    var b=(EnergyBufferBlock.Entity)l.getBlockEntity(site.at(0,0,-1));
                    h.assertTrue(b!=null&&b.storage().receiveEnergy(2000,false)>0,"Real charge");
                    site.inspect(l);
                    h.assertTrue(site.ready()&&site.online>0,"Powered fusion "+d+" fault "+site.fault);
                }else{
                    var p=base.offset(find(plan,ReactorContent.CONTROLLER.get()).pos());
                    var report=PoolStructure.inspect(l,p,d.getOpposite());
                    h.assertTrue(report.valid(),name+" "+d+" "+report);
                    var clear=plan.cells.stream().filter(Survey.Cell::clear).findFirst().orElseThrow();
                    l.setBlock(base.offset(clear.pos()),Blocks.DIRT.defaultBlockState(),18);
                    h.assertTrue(!PoolStructure.inspect(l,p,d.getOpposite()).valid(),"Roof blocks the opening");
                }
            }finally{for(var c:plan.cells)l.setBlock(base.offset(c.pos()),Blocks.AIR.defaultBlockState(),18);}
        }
        h.succeed();
    }
    private static BlockHitResult target(BlockPos p){return new BlockHitResult(p.getCenter().add(0,-.5,0),Direction.UP,p.below(),false);}
    @GameTest(template="lab",batch="drawing_form")
    public static void formOnlyOnRealPaidPlacementByTheSameHand(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(3,2,3));
        l.setBlockAndUpdate(p.below(),Blocks.IRON_BLOCK.defaultBlockState());
        try(var player=new LabTestPlayer(l);var peer=new LabTestPlayer(l)){
            for(var user:List.of(player,peer))user.setPos(p.getCenter().add(0,0,-2));
            var plan=ConstructionBook.get("dac").layout(Direction.WEST);
            for(var block:List.of(NucleoLab.ARC_SECTION.get(),NucleoLab.FIELD_SECTION.get())){
                var part=find(plan,block).state();
                var hint=new SectionHint(p,Block.getId(part),MAIN_HAND);
                player.setItemInHand(MAIN_HAND,new ItemStack(block,2));
                peer.setItemInHand(MAIN_HAND,new ItemStack(block));
                h.assertTrue(!new SectionHint(p,Integer.MAX_VALUE,MAIN_HAND).prepare(player)
                        &&!new SectionHint(p,-5,MAIN_HAND).prepare(player)
                        &&!new SectionHint(p,Block.getId(Blocks.DIAMOND_BLOCK.defaultBlockState()),MAIN_HAND).prepare(player)
                        &&!new SectionHint(p,Block.getId(part),OFF_HAND).prepare(player)
                        &&!new SectionHint(p.east(20000),Block.getId(part),MAIN_HAND).prepare(player),"Forged hint");
                h.assertTrue(hint.prepare(player)&&l.isEmptyBlock(p)&&player.getMainHandItem().getCount()==2,"Preview changed world");
                var plain=block.defaultBlockState().setValue(ArcSection.FACE,player.getDirection());
                h.assertTrue(SectionHint.form(new BlockPlaceContext(peer,MAIN_HAND,peer.getMainHandItem(),target(p)),plain)==plain,"Shared die");
                var stack=player.getMainHandItem();
                h.assertTrue(stack.useOn(new UseOnContext(player,MAIN_HAND,target(p))).consumesAction()
                        &&stack.getCount()==1&&l.getBlockState(p)==part,"Paid physical part "+block);
                h.assertTrue(!hint.prepare(player),"Replace solid");
                l.removeBlock(p,false);
                var ctx=new BlockPlaceContext(player,MAIN_HAND,stack,target(p));
                h.assertTrue(SectionHint.form(ctx,plain)==plain&&hint.prepare(player),"No replay");
                player.tickCount+=3;
                h.assertTrue(SectionHint.form(ctx,plain)==plain,"Expired die");
                player.tickCount=Integer.MAX_VALUE;
                h.assertTrue(hint.prepare(player),"Issue before tick wrap");
                player.tickCount+=2;
                h.assertTrue(SectionHint.form(ctx,plain)==part,"Still valid two ticks across wrap");
                player.tickCount=Integer.MAX_VALUE-3;
                h.assertTrue(hint.prepare(player),"Issue before expiry");
                player.tickCount+=5;
                h.assertTrue(SectionHint.form(ctx,plain)==plain,"Expired across wrap");
                h.assertTrue(hint.prepare(player),"Re-arm");
                player.setItemInHand(MAIN_HAND,new ItemStack(Items.DIRT));
                h.assertTrue(SectionHint.form(ctx,plain)==plain,"Changed hand");
            }
        }
        h.succeed();
    }
}
