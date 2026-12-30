package com.nucleolab.gametest;

import com.nucleolab.engineering.*;
import com.nucleolab.hv.*;
import com.nucleolab.museum.*;
import com.nucleolab.physics.safety.Defence;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.team.Access;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.*;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.museum.DrillMenu.*;
import static com.nucleolab.museum.Museum.*;
import static net.minecraft.world.InteractionHand.MAIN_HAND;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class DefenceGameTests {
    private DefenceGameTests(){}
    private static final class Plant implements AutoCloseable {
        final LabTestPlayer user,peer;
        final PlantReactorControllerBlockEntity unit;
        final Villager owner;
        final GameTestHelper h;
        final LineEntity salt;
        final BlockPos desk;
        Plant(GameTestHelper h){
            this.h=h;
            var l=h.getLevel();
            user=new LabTestPlayer(l);
            peer=new LabTestPlayer(l);
            user.setYRot(180f);
            user.setPos(h.absolutePos(new BlockPos(8,1,40)).getBottomCenter());
            h.assertTrue(run(user,"demo pwr_plant")==1,"missing operating plant");
            unit=h.getBlockEntity(new BlockPos(8,2,36));
            h.assertTrue(unit.intactForExercise() && unit.liveThermalPowerMW()>0,"PWR readiness");
            var root=h.absolutePos(new BlockPos(23,2,35));
            LineShape.draw(root,LineShape.Kind.STORE,Direction.NORTH,(p,s)->l.setBlock(p,s,18));
            salt=(LineEntity)l.getBlockEntity(root);
            salt.commission();
            h.assertTrue(salt.intact(l),"Store setup");
            desk=h.absolutePos(new BlockPos(16,2,37));
            l.setBlockAndUpdate(desk,com.nucleolab.medicine.MedicineContent.EMERGENCY_DRILL_CONSOLE.get().defaultBlockState());
            owner=EntityType.VILLAGER.create(l);
            owner.setVillagerData(owner.getVillagerData().setProfession(Engineering.ENGINEER.get()));
            owner.setPos(h.absolutePos(new BlockPos(16,2,39)).getBottomCenter());
            owner.setNoAi(true);
            l.addFreshEntity(owner);
            owner.getData(Engineering.SERVICE).putUUID("Supervisor",user.getUUID());
            unit.getPersistentData().putUUID("nucleolab:calibrated_by",owner.getUUID());
            user.setItemInHand(MAIN_HAND,JOURNAL.toStack());
            peer.setItemInHand(MAIN_HAND,JOURNAL.toStack());
        }
        DrillMenu open(LabTestPlayer p,boolean storage,boolean remote){
            if(storage){
                p.setPos(salt.getBlockPos().north(2).getBottomCenter());
                DrillBook.consult(p,salt,p.getMainHandItem());
                h.assertTrue(p.getMainHandItem().has(SALT.get()),"Link store");
            }
            p.setPos(unit.getBlockPos().south(2).getBottomCenter());
            p.setShiftKeyDown(remote);
            DrillBook.consult(p,unit,p.getMainHandItem());
            p.setShiftKeyDown(false);
            if(remote){
                p.setPos(desk.south().getBottomCenter());
                DrillBook.consult(p,h.getLevel().getBlockEntity(desk),p.getMainHandItem());
            }
            h.assertTrue(p.containerMenu instanceof DrillMenu,"No isolated menu");
            return (DrillMenu)p.containerMenu;
        }
        void complete(DrillMenu menu,int challenge,String route,int grade){
            h.assertTrue(menu.clickMenuButton(user,challenge),"Start "+challenge);
            for(int i=0;i<16 && menu.v(OUTCOME)==0;i++){
                int button=i>=route.length() || route.charAt(i)=='.'?8:5+route.charAt(i)-'a';
                h.assertTrue(menu.clickMenuButton(user,button),"Decision "+i+" in "+challenge);
            }
            h.assertTrue(menu.v(OUTCOME)==grade && !menu.clickMenuButton(user,8),"Grade "+menu.v(OUTCOME)+" in "+challenge);
        }
        public void close(){owner.discard();user.close();peer.close();}
    }
    @GameTest(template="megaplant",batch="did")
    public static void allFiveOperateWithoutWritingTheLivePlantOrDuplicatingMedals(GameTestHelper h){
        try(var s=new Plant(h)){
            var l=h.getLevel();
            var before=s.unit.saveWithFullMetadata(l.registryAccess());
            var state=s.unit.reactorState();
            var store=s.salt.saveWithFullMetadata(l.registryAccess());
            var menu=s.open(s.user,true,true);
            var peer=s.open(s.peer,false,false);
            h.assertTrue(!menu.clickMenuButton(s.peer,1) && peer.clickMenuButton(s.peer,3)
                    && !menu.clickMenuButton(s.user,7) && !menu.clickMenuButton(s.user,99),"Cross-session click");
            var moves=new String[]{"abbb","abc","abc","aaa..bbbc","abbb"};
            for(int i=0;i<moves.length;i++){
                s.complete(menu,i,moves[i],3);
                h.assertTrue(menu.v(DELTA)==80 && menu.v(RELEASE)==0 && menu.clickMenuButton(s.user,9),"First award");
                s.complete(menu,i,moves[i],3);
                h.assertTrue(menu.v(DELTA)==0 && menu.clickMenuButton(s.user,9),"Repeat pay");
            }
            h.assertTrue(s.unit.reactorState().equals(state) && before.equals(s.unit.saveWithFullMetadata(l.registryAccess()))
                    && store.equals(s.salt.saveWithFullMetadata(l.registryAccess())),"Exercise affected live controls, energy or heat");
            h.assertTrue(Archive.balance(s.user)==400 && s.user.getInventory().countItem(MEDAL.get())==5
                    && Archive.balance(s.peer)==0 && peer.v(CASE)==4 && peer.v(TURN)==0,"Personal accounts");
            h.assertTrue(Crew.service(s.owner).safeRun()==5 && Crew.service(s.owner).drills()==5,"Engineer identity");
            for(var c:Defence.CASES){
                boolean match=false;
                for(var it:s.user.getInventory().items){
                    var stamp=Stamp.read(it);
                    if(it.is(MEDAL.get()) && stamp!=null && stamp.mode()==c.ordinal() && stamp.acquired()>=0)match=true;
                }
                h.assertTrue(match && Archive.best(s.user,c)==3,"Missing medal "+c);
            }
        }
        h.succeed();
    }
    @GameTest(template="megaplant",batch="did")
    public static void unlinkedHeatCannotEarnSAndLateImprovementPaysOnlyTheDifference(GameTestHelper h){
        try(var s=new Plant(h)){
            var menu=s.open(s.user,false,false);
            s.complete(menu,4,"bbb",2);
            h.assertTrue(Archive.balance(s.user)==25 && s.user.getInventory().countItem(MEDAL.get())==0,"Unlinked S");
            s.user.closeContainer();
            h.assertTrue(!menu.clickMenuButton(s.user,9),"Stale session");
            var remote=s.open(s.user,true,true);
            s.complete(remote,4,"abbb",3);
            h.assertTrue(Archive.balance(s.user)==80 && remote.v(DELTA)==55,"Double payment");
            h.assertTrue(remote.clickMenuButton(s.user,9),"Reset");
            s.complete(remote,0,"",1);
            h.assertTrue(remote.v(STABLE)<2 && remote.v(DELTA)==0,"Timeout paid");
        }
        h.succeed();
    }
    @GameTest(template="megaplant",batch="did")
    public static void missingPartsRevokedPermissionsOrShutdownPauseTheSameDecision(GameTestHelper h){
        try(var s=new Plant(h)){
            var m=s.open(s.peer,true,true);
            h.assertTrue(m.clickMenuButton(s.peer,0) && m.clickMenuButton(s.peer,5),"Begin isolated sequence");
            var l=h.getLevel();
            var part=LineShape.cells(LineShape.Kind.STORE).stream().filter(c->!c.offset.equals(BlockPos.ZERO)).findFirst().orElseThrow();
            var at=s.salt.getBlockPos().offset(part.delta(Direction.NORTH));
            var regulator=s.unit.lastScan().pressurizers().getFirst();
            var original=l.getBlockState(regulator);
            l.setBlock(regulator,Blocks.AIR.defaultBlockState(),18);
            h.assertTrue(!m.clickMenuButton(s.peer,6) && m.v(TURN)==1,"Missing pressure regulator");
            l.setBlock(regulator,original,18);
            h.assertTrue(m.clickMenuButton(s.peer,6) && m.v(TURN)==2,"In-place repair");
            l.setBlock(at,Blocks.AIR.defaultBlockState(),18);
            h.assertTrue(!m.clickMenuButton(s.peer,6) && m.v(TURN)==2,"Tank bypass");
            var root=s.salt.getBlockPos();
            LineShape.draw(root,LineShape.Kind.STORE,Direction.NORTH,(p,st)->l.setBlock(p,st,18));
            var rebuilt=(LineEntity)l.getBlockEntity(root);
            rebuilt.commission();
            h.assertTrue(rebuilt!=s.salt && rebuilt.intact(l) && !m.clickMenuButton(s.peer,6),"Replacement inherited session");
            s.peer.closeContainer();
            m=s.open(s.peer,false,true);
            h.assertTrue(m.clickMenuButton(s.peer,4) && m.clickMenuButton(s.peer,5) && m.clickMenuButton(s.peer,6),
                    "New session with rebuilt store");
            Access.placed(rebuilt,s.user);
            s.user.setShiftKeyDown(true);
            h.assertTrue(Access.key(s.user,s.salt.getBlockPos()) && !m.clickMenuButton(s.peer,6)
                    && m.v(TURN)==2,"Revoked remote access");
            s.user.setShiftKeyDown(false);
            var mine=s.open(s.user,false,false);
            h.assertTrue(mine.clickMenuButton(s.user,2),"Owner");
            s.unit.triggerExternalScram();
            h.assertTrue(!mine.clickMenuButton(s.user,5) && mine.v(TURN)==0 && Archive.balance(s.user)==0,"Stale hot snapshot");
            s.user.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
            h.assertTrue(!mine.stillValid(s.user),"Unequipped journal");
        }
        h.succeed();
    }
}
