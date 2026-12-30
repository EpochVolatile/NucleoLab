package com.nucleolab.gametest;

import com.nucleolab.guide.*;
import com.nucleolab.museum.*;
import com.nucleolab.physics.collider.*;
import com.nucleolab.process.ProcessRecipe;
import com.nucleolab.team.Access;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.*;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.museum.Museum.*;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class MuseumGameTests {
    private MuseumGameTests(){}
    private static final BlockPos TABLE=new BlockPos(5,2,5);
    private static Cabinet cabinet(GameTestHelper h,LabTestPlayer p){
        var pos=h.absolutePos(TABLE);
        var l=h.getLevel();
        l.setBlockAndUpdate(pos,PEDESTAL.get().defaultBlockState());
        p.setPos(pos.north(2).getBottomCenter());
        var stand=(Cabinet)l.getBlockEntity(pos);
        Access.placed(stand,p);
        return stand;
    }
    @GameTest(template="lab",batch="gallery")
    public static void collisionSelectionAndEverySilhouetteSurviveFourRotations(GameTestHelper h){
        var l=h.getLevel();
        var pos=h.absolutePos(TABLE);
        for(var block:List.of(PEDESTAL.get(),WALL.get())){
            for(var d:Direction.Plane.HORIZONTAL){
                var s=block.defaultBlockState().setValue(HORIZONTAL_FACING,d);
                l.setBlockAndUpdate(pos,s);
                var volume=s.getShape(l,pos);
                h.assertTrue(!Shapes.joinIsNotEmpty(volume,s.getCollisionShape(l,pos),BooleanOp.NOT_SAME)
                        && volume.min(Direction.Axis.Y)>=0 && volume.max(Direction.Axis.Y)<=1,"Geometry "+d);
                var centre=pos.getCenter();
                h.assertTrue(volume.clip(centre.relative(d,1.3),centre.relative(d.getOpposite(),.49),pos)!=null,
                        "Glass cannot be selected "+d);
                h.assertTrue(volume.clip(centre.relative(d.getClockWise(),.49).add(0,.47,0).relative(d,1),
                        centre.relative(d.getClockWise(),.49).add(0,.47,0),pos)==null,"Air wall "+d);
                var c=(Cabinet)l.getBlockEntity(pos);
                try(var p=new LabTestPlayer(l)){
                    p.setPos(pos.north(2).getBottomCenter());
                    for(var piece:Piece.ALL){
                        var artifact=Stamp.study(piece);
                        var item=artifact.item();
                        h.assertTrue(artifact.equals(Stamp.read(ItemStack.parseOptional(l.registryAccess(),
                                (CompoundTag)item.save(l.registryAccess())))),"Invalid component "+piece);
                        c.study(piece);
                        var reader=new Cabinet(pos,s);
                        reader.handleUpdateTag(c.getUpdateTag(l.registryAccess()),l.registryAccess());
                        h.assertTrue(reader.label().piece()==piece,"Wrong model "+piece);
                        // Remove the display exactly once through a normal menu before testing the next silhouette.

                        c.visit(p);
                        h.assertTrue(p.containerMenu instanceof ExhibitMenu m && m.clickMenuButton(p,ExhibitMenu.TAKE)
                                && !c.occupied() && !l.getBlockState(pos).getValue(LIT),"Take "+piece);
                    }
                }
            }
        }
        h.succeed();
    }
    @GameTest(template="lab",batch="gallery")
    public static void seventeenColliderRecordsKeepOriginalAttributionAcrossReload(GameTestHelper h){
        var l=h.getLevel();
        try(var p=new LabTestPlayer(l);var restored=new LabTestPlayer(l)){
            for(int i=0;i<17;i++){
                var event=ColliderSimulator.collide(EnergyTier.TOP,70137L,i);
                var kind=Piece.valueOf(event.target().name());
                int answer=event.choices().indexOf(event.target());
                GuideProgress.reconstructed(p,event,(answer+1)%3);
                h.assertTrue(Archive.entry(p,kind)==null,"Wrong answer acquired "+kind);
                GuideProgress.reconstructed(p,event,answer);
                var record=Archive.entry(p,kind);
                h.assertTrue(record!=null && record.source().equals("collider") && record.acquired()==l.getGameTime()
                        && record.author().equals(p.getGameProfile().getName()) && record.primary()==event.tier().sqrtSGeV
                        && record.secondary()==event.observation().energyGeV(),"Measurements "+kind);
            }
            restored.load(p.saveWithoutId(new CompoundTag()));
            for(var particle:StandardModelParticle.ALL){
                var kind=Piece.valueOf(particle.name());
                h.assertTrue(Archive.entry(p,kind).equals(Archive.entry(restored,kind)),"Lost "+particle);
            }
            h.assertTrue(Archive.entry(p,Piece.HONOUR)==null && Archive.balance(p)==0,"Unrelated reward");
        }
        h.succeed();
    }
    @GameTest(template="lab",batch="gallery")
    public static void legacyAndSecondaryDetectionsDoNotManufactureColliderAnswersOrReadings(GameTestHelper h){
        var l=h.getLevel();
        try(var p=new LabTestPlayer(l)){
            var record=p.getData(GuideContent.DISCOVERY).withStandardModel(Set.of("top"));
            p.setData(GuideContent.DISCOVERY,record);
            h.assertTrue(Stamp.relic(Piece.TOP).equals(Archive.entry(p,Piece.TOP)),"Invented legacy attribution");
            Archive.particle(p,StandardModelParticle.MUON,"track",1.5,3000);
            Archive.observe(p,Piece.UP,"cyclotron",75,1.62,0);
            h.assertTrue(p.getData(GuideContent.DISCOVERY).equals(record)
                    && Archive.entry(p,Piece.MUON)!=null && Archive.entry(p,Piece.UP)!=null,"Unrelated discovery change");
            var proof=Stamp.read(com.nucleolab.history.HistoryContent.GABON_URANINITE_CORE.toStack());
            h.assertTrue(proof.equals(Stamp.relic(Piece.OKLO)) && Stamp.read(com.nucleolab.expedition.Polar.PLATE.toStack())==null
                    && Stamp.read(com.nucleolab.town.Town.ORBIT.toStack()).piece()==Piece.TOWN
                    && Stamp.read(com.nucleolab.oncology.Clinic.PENNANT.toStack()).piece()==Piece.HEALER
                    && Stamp.read(com.nucleolab.ocean.SeaLab.TRACE.toStack()).piece()==Piece.ABYSS,"Legacy artefact classification");
        }
        h.succeed();
    }
    @GameTest(template="lab",batch="gallery")
    public static void cachedPortClosedOnKeyAndPublicDisplayAllowsNoVisitorMutation(GameTestHelper h){
        var l=h.getLevel();
        try(var p=new LabTestPlayer(l);var other=new LabTestPlayer(l)){
            var stand=cabinet(h,p);
            var at=stand.getBlockPos();
            other.setPos(p.position());
            var input=l.getCapability(Capabilities.ItemHandler.BLOCK,at,Direction.UP);
            var film=Archive.measured(p,Piece.CLOUD,"cloud",1.5,2,0).item();
            var forged=FRAME.toStack();
            forged.set(STAMP.get(),Stamp.study(Piece.HONOUR));
            h.assertTrue(input!=null && !input.insertItem(0,new ItemStack(Items.GLASS),false).isEmpty()
                    && !input.insertItem(0,forged,false).isEmpty() && !input.insertItem(0,PARTICLE.toStack(),false).isEmpty()
                    && input.insertItem(0,film,true).isEmpty() && !stand.occupied(),"Item filter");
            h.assertTrue(input.insertItem(0,film,false).isEmpty() && !input.insertItem(0,film,false).isEmpty()
                    && input.extractItem(0,1,false).isEmpty(),"Occupied case extracted");
            input.getStackInSlot(0).shrink(1);
            h.assertTrue(stand.occupied() && !stand.getUpdateTag(l.registryAccess()).toString().contains("LabObserver"),"Private label leaked");
            stand.visit(other);
            var stale=(ExhibitMenu)other.containerMenu;
            p.setShiftKeyDown(true);
            h.assertTrue(Access.key(p,at) && !stale.clickMenuButton(other,ExhibitMenu.TAKE),"Key bypass by stale menu");
            other.closeContainer();
            stand.visit(other);
            h.assertTrue(other.containerMenu instanceof ExhibitMenu pass && pass.readOnly() && !pass.page.curator()
                    && pass.page.items().equals(List.of(Stamp.read(film))) && !pass.clickMenuButton(other,ExhibitMenu.RELEASE)
                    && !pass.clickMenuButton(other,ExhibitMenu.TAKE),"Visitor");
            stand.visit(p);
            h.assertTrue(p.containerMenu.clickMenuButton(p,ExhibitMenu.RELEASE) && !stale.stillValid(other)
                    && input.getStackInSlot(0).isEmpty() && input.extractItem(0,1,false).isEmpty(),"Locked port");
            h.assertTrue(Access.key(p,at) && !Access.view(other,stand) && Access.key(p,at),"Lock cycle");
            h.assertTrue(ItemStack.matches(input.extractItem(0,1,true),film) && stand.occupied()
                    && ItemStack.matches(input.extractItem(0,1,false),film) && !stand.occupied()
                    && input.extractItem(0,1,false).isEmpty(),"Extraction not atomic");
            l.setBlockAndUpdate(at,Blocks.AIR.defaultBlockState());
            h.assertTrue(!input.insertItem(0,film,false).isEmpty(),"Removed port still active");
        }
        h.succeed();
    }
    @GameTest(template="lab",batch="gallery")
    public static void simultaneousCataloguesChargeOnceAndCannotRepeatAfterTaking(GameTestHelper h){
        var l=h.getLevel();
        try(var p=new LabTestPlayer(l);var other=new LabTestPlayer(l)){
            var stand=cabinet(h,p);
            other.setPos(p.position());
            for(var q:List.of(p,other)){
                Archive.observe(q,Piece.BUBBLE,"bubble",1.7,2,0);
                q.setItemInHand(MAIN_HAND,BLANK.toStack(3));
                stand.visit(q);
            }
            var one=(ExhibitMenu)p.containerMenu;
            var two=(ExhibitMenu)other.containerMenu;
            h.assertTrue(!one.clickMenuButton(other,ExhibitMenu.GLASS) && !one.clickMenuButton(p,ExhibitMenu.GRANT)
                    && !one.clickMenuButton(p,64) && !one.clickMenuButton(p,Integer.MAX_VALUE),"Invalid page");
            h.assertTrue(one.clickMenuButton(p,ExhibitMenu.GLASS) && !two.clickMenuButton(other,ExhibitMenu.GLASS)
                    && p.getMainHandItem().getCount()==2 && other.getMainHandItem().getCount()==3,"Duplicate mount");
            stand.visit(p);
            h.assertTrue(p.containerMenu.clickMenuButton(p,ExhibitMenu.TAKE) && p.getInventory().countItem(FRAME.get())==1,"Retrieval");
            p.getData(ARCHIVE).putInt("credits",12);
            stand.visit(p);
            h.assertTrue(p.containerMenu.clickMenuButton(p,ExhibitMenu.GRANT) && Archive.balance(p)==4
                    && p.getMainHandItem().getCount()==2 && stand.label().equals(Archive.entry(p,Piece.BUBBLE)),"Research grant");
            for(var block:List.of(PEDESTAL.get(),WALL.get())){
                var jobs=ProcessRecipe.at(l,block);
                h.assertTrue(jobs.size()==3 && jobs.stream().allMatch(j->j.accepts(0,BLANK.toStack(),0)
                        && j.produce(BLANK.toStack(),0,1).isEmpty()),"Templates cannot yield signed objects alone");
            }
        }
        h.succeed();
    }
    @GameTest(template="lab",batch="gallery")
    public static void persistentCaseDropsOneSignedMedalAfterBreakAndNoPhantomSecondItem(GameTestHelper h){
        var l=h.getLevel();
        try(var p=new LabTestPlayer(l)){
            var c=cabinet(h,p);
            var at=c.getBlockPos();
            var signed=Archive.measured(p,Piece.HONOUR,"drill",33.4,6,2);
            p.setItemInHand(MAIN_HAND,signed.item());
            h.assertTrue(c.offer(p,p.getMainHandItem()) && p.getMainHandItem().isEmpty()
                    && l.getBlockState(at).getValue(LIT),"Hand insertion");
            var n=c.saveWithFullMetadata(l.registryAccess());
            var reader=new Cabinet(at,c.getBlockState());
            reader.loadWithComponents(n,l.registryAccess());
            h.assertTrue(signed.equals(reader.label()),"Lost medal on disk");
            l.destroyBlock(at,true);
            l.destroyBlock(at,true);
            var drops=l.getEntitiesOfClass(ItemEntity.class,new AABB(at).inflate(1.5),
                    e->e.getItem().is(MEDAL.get()));
            h.assertTrue(drops.size()==1 && drops.getFirst().getItem().getCount()==1
                    && signed.equals(Stamp.read(drops.getFirst().getItem())),"Duplicated or lost medal");
        }
        h.succeed();
    }
    @GameTest(template="megaplant",batch="gallery_walk",timeoutTicks=360)
    public static void fourMuseumPlansAndActualTourHaveTheSameWalkableShape(GameTestHelper h){
        var l=h.getLevel();
        var paper=ConstructionBook.get("science_museum");
        try(var p=new LabTestPlayer(l)){
            int scale=0;
            for(var facing:Direction.Plane.HORIZONTAL){
                var drawing=paper.layout(facing);
                if(scale==0)scale=drawing.total;
                h.assertTrue(scale==drawing.total && drawing.cells.stream()
                        .filter(c->c.state().getBlock() instanceof Showcase && !c.state().getValue(LIT)).count()==29,"Plan "+facing);
                var movie=BlockPos.ZERO.relative(facing,24).relative(facing.getClockWise(),-7).above(2);
                var burst=movie.relative(facing.getClockWise(),14);
                var gem=movie.relative(facing.getOpposite(),12);
                h.assertTrue(drawing.at(burst)!=null && drawing.at(burst).state().is(Museum.PEDESTAL.get())
                        && drawing.at(gem)!=null && drawing.at(gem).state().is(Museum.PEDESTAL.get()),"Space gallery "+facing);
                h.assertTrue(drawing.at(movie)!=null && drawing.at(movie).state().is(Museum.PEDESTAL.get())
                        && drawing.cells.stream().filter(c->!c.pos().equals(movie) && !c.pos().equals(burst)
                        && !c.pos().equals(gem) && c.state().getBlock() instanceof Showcase
                        && !c.state().getValue(LIT)).count()==26,"Original 26 plus one movie pedestal "+facing);
                var walk=BlockPos.ZERO;
                for(int i=1;i<14;i++){
                    walk=walk.relative(facing);
                    for(int y=1;y<=2;y++){
                        int dy=y;
                        var spot=walk;
                        h.assertTrue(drawing.cells.stream().noneMatch(c->c.pos().equals(spot.above(dy))),"Blocked entrance");
                    }
                }
            }
            var feet=h.absolutePos(new BlockPos(19,2,2));
            p.setPos(feet.getBottomCenter());p.setYRot(0);
            var obstacle=feet.south(15).above(2);
            l.setBlockAndUpdate(obstacle,Blocks.CHEST.defaultBlockState());
            h.assertTrue(run(p,"demo science_museum")==0 && l.getBlockState(obstacle).is(Blocks.CHEST),"Overwrite");
            l.setBlockAndUpdate(obstacle,Blocks.AIR.defaultBlockState());
            h.assertTrue(run(p,"demo science_museum size")==1,"Unexpected obstruction in open 48 × 32 × 48 hall");
            h.assertTrue(l.getBlockState(feet.south(2)).isAir(),"Preview wrote");
            h.assertTrue(run(p,"demo science_museum")==1,"Tour placement");
            var kinds=EnumSet.noneOf(Piece.class);
            int dais=0;
            for(var cell:paper.layout(Direction.SOUTH).cells){
                var pos=feet.south(2).offset(cell.pos());
                var placed=l.getBlockState(pos);
                h.assertTrue(Survey.matches(cell.state(),placed),"Not in drawing "+pos);
                if(l.getBlockEntity(pos) instanceof Cabinet c){
                    if(c.dais()){
                        h.assertTrue(!c.occupied(),"Curator pedestal must remain available");
                        dais++;
                        continue;
                    }
                    h.assertTrue(c.occupied() && c.label().source().equals("study"),"Claimable achievement");
                    kinds.add(c.label().piece());
                }
            }
            h.assertTrue(dais==1 && kinds.containsAll(Piece.ALL) && p.getData(GuideContent.DISCOVERY).standardModel().isEmpty()
                    && Archive.entry(p,Piece.OKLO)==null,"Tour minted a discovery");
        }
        h.succeed();
    }
}
