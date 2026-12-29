package com.nucleolab.team;

import com.mojang.authlib.GameProfile;
import com.nucleolab.grid.Grid;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class BoundaryAccessGameTests {
    @GameTest(template="lab",batch="nucleolab_border")
    public static void rekeyKeepsTheFarEndOfAnUnloadedGrid(GameTestHelper h) {
        var l=h.getLevel();
        var center=h.absolutePos(new BlockPos(5,4,5));
        int x=(center.getX()&~15)+7;
        int z=(center.getZ()&~15)+15;
        while(l.isLoaded(new BlockPos(x,218,z+1)))z+=16;
        var pos=new BlockPos(x,218,z);
        var distant=pos.south();
        int flags=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
        var owner=new FakePlayer(l,new GameProfile(UUID.randomUUID(),"Switchman"));
        var data=ResearchData.get(l);
        try {
            l.setBlock(pos,Grid.HUB.get().defaultBlockState(),flags);
            l.setBlock(pos.above(),Grid.BUS.get().defaultBlockState(),flags);
            owner.setPos(pos.north().getCenter());
            Access.placed(l.getBlockEntity(pos),owner);
            long[] saved={pos.above().asLong(),distant.above().asLong(),distant.asLong()};
            h.assertTrue(data.update(null,new ResearchData.Lock(ResearchData.dimension(l),pos.asLong(),
                    owner.getUUID(),"Switchman",AccessPolicy.TEAM_VISITOR_READONLY,saved)),"Restore saved feeder");
            h.assertTrue(!l.isLoaded(distant),"Test needs a real area boundary");
            owner.setShiftKeyDown(true);
            boolean changed=Access.key(owner,pos);
            var after=data.at(l,pos);
            h.assertTrue(after!=null && data.at(l,distant)==after && data.at(l,distant.above())==after,
                    "Changing access dropped a sleeping branch");
            h.assertTrue(after.policy()==(changed?AccessPolicy.PRIVATE:AccessPolicy.TEAM_VISITOR_READONLY)
                    && !l.isLoaded(distant),"Partial policy change or cascading chunk load");
        } finally {
            data.remove(data.at(l,pos));
            l.setBlock(pos.above(),Blocks.AIR.defaultBlockState(),flags);
            l.setBlock(pos,Blocks.AIR.defaultBlockState(),flags);
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="nucleolab_border")
    public static void loadedLegacyPanelLockExpandsWhenTheRingIsAssembled(GameTestHelper h) {
        var level=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,4,4));
        var owner=new FakePlayer(level,new GameProfile(UUID.randomUUID(),"OldOwner"));
        var data=ResearchData.get(level);
        var front=net.minecraft.core.Direction.NORTH;
        try {
            for(int y=0;y<3;y++)for(var part:com.nucleolab.fusion.TokamakStructure.layer(y)) {
                var pos=com.nucleolab.fusion.TokamakStructure.at(p,front,part.x(),part.y(),part.z());
                level.setBlockAndUpdate(pos,part.block().defaultBlockState());
            }
            var controller=(com.nucleolab.fusion.TokamakControllerBlockEntity)level.getBlockEntity(p);
            Access.placed(controller,owner);
            h.assertTrue(data.update(null,new ResearchData.Lock(ResearchData.dimension(level),p.asLong(),
                    owner.getUUID(),"OldOwner",AccessPolicy.PRIVATE,new long[0])),"Existing panel lock");
            h.assertTrue(controller.inspect().sealed(),"Test needs a sealed ring");
            var winding=com.nucleolab.fusion.TokamakStructure.at(p,front,2,1,2);
            h.assertTrue(data.at(level,winding)==data.at(level,p) && data.at(level,p).policy()==AccessPolicy.PRIVATE,
                    "Reloading a 26.0.0 panel-only lock left the coil public");
            h.assertTrue(data.at(level,p.below())==null,"Power buffer belongs to a separate operator");
        } finally {
            data.remove(data.at(level,p));
        }
        h.succeed();
    }
}
