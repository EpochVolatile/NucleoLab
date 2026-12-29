package com.nucleolab.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.LinkedHashMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/** Long arms are physical reference geometry. Recognition stays local to the
 * original corner and the two 64-block stations, which serve as way stations.
 * No tickets or persistent building tasks are required. */
final class InterferometerArms {
    private InterferometerArms() {}

    static LiteralArgumentBuilder<CommandSourceStack> command() {
        var root = literal("arm");
        for (var direction : Direction.Plane.HORIZONTAL) {
            root.then(literal(direction.getName()).then(argument("corner", BlockPosArgument.blockPos())
                    .then(argument("section", IntegerArgumentType.integer(1,41))
                            .executes(ctx -> build(ctx.getSource(), direction,
                                    BlockPosArgument.getBlockPos(ctx,"corner"),
                                    IntegerArgumentType.getInteger(ctx,"section"))))));
        }
        return root;
    }

    private static int build(CommandSourceStack source, Direction dir, BlockPos corner, int section)
            throws CommandSyntaxException {
        var player = source.getPlayerOrException();
        var level = player.serverLevel();
        var right = dir.getClockWise();
        int end = 64 + 96*section;
        int start = end-95;
        var plan = new LinkedHashMap<BlockPos,BlockState>();
        for (int i=start; i<=end; i++) {
            var foot = corner.relative(dir,i);
            // First four positions share the existing station and paving.
            if (i<=66) continue;
            if (i>68) {
                for (int x=-2; x<=2; x++) {
                    var tile = Math.abs(x)==2 ? (i%16==0?Blocks.SEA_LANTERN:Blocks.POLISHED_DEEPSLATE)
                            : Blocks.SMOOTH_STONE;
                    plan.put(foot.relative(right,x),tile.defaultBlockState());
                }
                if (i%4==0) plan.put(foot.above(),Blocks.POLISHED_ANDESITE.defaultBlockState());
            }
            plan.put(foot.above(2),(i%16==0?Blocks.WAXED_CUT_COPPER:Blocks.IRON_BLOCK).defaultBlockState());
        }
        if (section==41) {
            var tip = corner.relative(dir,4000);
            // Open the side of the end chamber. The beam terminates at
            // a suspended test mass, not inside a solid five-metre plug.
            for(int y=0;y<=5;y++)for(int x=-2;x<=2;x++)for(int a=-2;a<=2;a++){
                int rr=x*x+a*a;
                if(rr>6)continue;
                var pos=tip.relative(right,x).relative(dir,a).above(y);
                if(y==0||y==5)plan.put(pos,(rr>=4?Blocks.POLISHED_DEEPSLATE:Blocks.POLISHED_ANDESITE).defaultBlockState());
                else if(rr>=4 && (y==4||a>0||Math.abs(x)==1)){
                    var shell=y==4?Blocks.WAXED_CUT_COPPER:Math.abs(x)==1?Blocks.IRON_BLOCK:Blocks.CYAN_TERRACOTTA;
                    plan.put(pos,shell.defaultBlockState());
                }
            }
            for(int i=1;i<=2;i++)plan.put(tip.relative(dir.getOpposite(),i).above(2),Blocks.IRON_BLOCK.defaultBlockState());
            com.nucleolab.machine.FieldMeshes.draw("exmirror",dir,(p,state)->
                    plan.put(tip.relative(right,p.getX()).relative(dir,p.getZ()).above(1+p.getY()),state));
            com.nucleolab.machine.FieldMeshes.draw("pendulum",dir,(p,state)->
                    plan.putIfAbsent(tip.relative(right,1).relative(dir,1).above(1+p.getY()),state));
            plan.put(tip.above(4),Blocks.WAXED_CUT_COPPER.defaultBlockState());
            for(int sign:new int[]{-1,1})plan.put(tip.relative(right,sign).above(4),Blocks.SEA_LANTERN.defaultBlockState());
            plan.put(tip.above(5),Blocks.SEA_LANTERN.defaultBlockState());
        }
        var lower = corner.relative(dir,Math.max(69,start)).relative(right,-2);
        var upper = corner.relative(dir,end+(section==41?2:0)).relative(right,2).above(section==41?5:3);
        var hit = ScaleSites.obstruction(player,lower,upper);
        if (hit==null && section==1)
            hit=ScaleSites.obstruction(player,corner.relative(dir,67).above(2),corner.relative(dir,68).above(2));
        if (hit!=null) {
            source.sendFailure(Component.translatable("command.nucleolab.blocked",hit.getX(),hit.getY(),hit.getZ()));
            return 0;
        }
        if (!PlannedPlacement.place(source,level,plan)) return 0;
        return PlannedPlacement.finish(() -> {
            source.sendSuccess(() -> Component.translatable("nucleolab.scale.section",section,end),false);
            return 1;
        });
    }
}
