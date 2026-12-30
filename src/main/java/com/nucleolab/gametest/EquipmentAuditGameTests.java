package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.climate.ScienceBlock;
import com.nucleolab.field.DepositBlock;
import com.nucleolab.oncology.Station;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public class EquipmentAuditGameTests {
    @GameTest(template="lab")
    public static void surveyCountsOnlyVisibleBenches(GameTestHelper h) {
        var l=h.getLevel();
        var pos=h.absolutePos(new BlockPos(4,2,4));
        try(var p=new LabTestPlayer(l);var visitor=new LabTestPlayer(l)){
            p.setPos(pos.getCenter().add(0,0,2));
            visitor.setPos(pos.getCenter().add(0,0,-2));
            var tablet=com.nucleolab.grand20.Grand20Content.RADIATION_SURVEY_TABLET;
            visitor.setItemInHand(InteractionHand.MAIN_HAND,tablet.toStack());
            tablet.get().use(l,visitor,InteractionHand.MAIN_HAND);
            int before=visitor.tabletMachines();
            h.assertTrue(before>=0,"Survey response not delivered");
            l.setBlock(pos,com.nucleolab.advanced.AdvancedContent.METROLOGY_BENCH.get().defaultBlockState(),18);
            com.nucleolab.team.Access.placed(l.getBlockEntity(pos),p);
            p.setShiftKeyDown(true);
            h.assertTrue(com.nucleolab.team.Access.key(p,pos),"Read-only lock");
            tablet.get().use(l,visitor,InteractionHand.MAIN_HAND);
            h.assertTrue(visitor.tabletMachines()==before+1,"Readable instrument missing");
            h.assertTrue(com.nucleolab.team.Access.key(p,pos),"Private lock");
            tablet.get().use(l,visitor,InteractionHand.MAIN_HAND);
            h.assertTrue(visitor.tabletMachines()==before,"Private bench disclosed by tablet");
            p.setItemInHand(InteractionHand.MAIN_HAND,tablet.toStack());
            tablet.get().use(l,p,InteractionHand.MAIN_HAND);
            h.assertTrue(p.tabletMachines()==before+1,"Owner should see own instrument");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void oreRecovery(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(4,2,4));
        var enchants = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var silk = new ItemStack(Items.DIAMOND_PICKAXE);
        silk.enchant(enchants.getOrThrow(Enchantments.SILK_TOUCH),1);
        var fortune = new ItemStack(Items.DIAMOND_PICKAXE);
        fortune.enchant(enchants.getOrThrow(Enchantments.FORTUNE),3);
        try (var player = new LabTestPlayer(level)) {
            for (var holder : NucleoLab.BLOCKS.getEntries()) {
                if (!(holder.get() instanceof DepositBlock ore)) continue;
                var placed = ore.defaultBlockState();
                var natural = placed.setValue(DepositBlock.NATURAL,true);
                int total = 0;
                for (int i=0; i<64; i++) {
                    for (var state : java.util.List.of(placed,natural)) {
                        var drops = Block.getDrops(state,level,pos,null,player,fortune);
                        h.assertTrue(drops.size()==1 && drops.getFirst().is(ore.asItem()),"Ore " + ore);
                        int n = drops.getFirst().getCount();
                        if (state==placed) h.assertTrue(n==1,"Re-mining duplicates " + ore);
                        else {
                            h.assertTrue(n>=1 && n<=4,"Fortune yield " + n);
                            total += n;
                        }
                    }
                }
                var recovered = Block.getDrops(natural,level,pos,null,player,silk);
                h.assertTrue(total>64 && recovered.size()==1 && recovered.getFirst().is(ore.asItem())
                        && recovered.getFirst().getCount()==1 && !recovered.getFirst().has(net.minecraft.core.component.DataComponents.BLOCK_STATE),
                        "Fortune / silk " + ore);
            }
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="reach244")
    public static void standingOperatorCanReachStations(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(6,2,6));
        int clicks = 0;
        try (var p = new LabTestPlayer(level)) {
            h.assertTrue(Math.abs(p.getBbHeight()-1.8)<.001 && Math.abs(p.getEyeHeight()-1.62)<.001,"Standing scale");
            for (var holder : NucleoLab.BLOCKS.getEntries()) {
                var block = holder.get();
                if (!(block instanceof Station || block instanceof ScienceBlock)) continue;
                for (var front : Direction.Plane.HORIZONTAL) {
                    var state = block.defaultBlockState();
                    if (state.hasProperty(Station.FACE)) state = state.setValue(Station.FACE,front);
                    var support = pos.relative(front.getOpposite());
                    level.setBlock(support,Blocks.STONE.defaultBlockState(),18);
                    level.setBlock(pos,state,18);
                    var feet = pos.relative(front,2);
                    level.setBlock(feet.below(),Blocks.STONE.defaultBlockState(),18);
                    p.setPos(feet.getBottomCenter());
                    h.assertTrue(level.noBlockCollision(p,p.getBoundingBox()) && p.canInteractWithBlock(pos,0),
                            "Standing room " + holder.getId());
                    var shape = state.getCollisionShape(level,pos);
                    h.assertFalse(shape.isEmpty(),"Missing body "+block);
                    var bounds = shape.bounds();
                    h.assertTrue(bounds.minX>=0 && bounds.minZ>=0 && bounds.maxX<=1 && bounds.maxZ<=1
                            && bounds.minY>=0 && bounds.maxY<=2,"Adjacent path blocked "+block+" "+bounds);
                    // Aim inside the base cell. A tall stem can start below .9 but end
                    // above the seam and legitimately select the upper cell instead.
                    var aim = shape.toAabbs().stream().filter(b -> b.minY<.9 && b.maxY<=1)
                            .max(java.util.Comparator.comparingDouble(AABB::getSize)).orElseThrow().getCenter();
                    var hit = level.clip(new ClipContext(p.getEyePosition(),aim.add(Vec3.atLowerCornerOf(pos)),
                            ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p));
                    h.assertTrue(hit.getType()==HitResult.Type.BLOCK && hit.getBlockPos().equals(pos)
                            && state.useItemOn(ItemStack.EMPTY,level,p,InteractionHand.MAIN_HAND,hit).consumesAction(),
                            "Right click "+holder.getId()+" "+front);
                    var drops = Block.getDrops(state,level,pos,level.getBlockEntity(pos),p,new ItemStack(Items.DIAMOND_PICKAXE));
                    h.assertTrue(drops.size()==1 && drops.getFirst().is(block.asItem()) && drops.getFirst().getCount()==1,
                            "Recover "+holder.getId());
                    p.closeContainer();
                    level.removeBlock(pos,false);
                    level.removeBlock(support,false);
                    clicks++;
                }
            }
        }
        System.out.println("Station right clicks and drops="+clicks);
        h.succeed();
    }
}
