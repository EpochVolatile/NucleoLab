package com.nucleolab.team;

import com.nucleolab.grid.*;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

/** Plugging a new tap into a protected trunk must use the same rights as
 * changing the priority of an existing tap. Check both ends of a new cable. */
final class GridAccess {
    private GridAccess() {}

    static boolean reject(ServerLevel level,BlockPos pos,BlockState block,ServerPlayer player){
        if(!level.isLoaded(pos))return false;
        var up=pos.above();
        boolean cable=block.is(Grid.BUS.get());
        boolean socket=block.is(Grid.TAP.get()) || block.is(Grid.HUB.get());
        boolean load=level.getBlockState(up).is(Grid.TAP.get());
        if(!cable && !socket && !load)return false;
        var contacts=new HashSet<BlockPos>();
        if(load || socket && level.getBlockState(up).is(Grid.BUS.get()))contacts.add(up);
        if(cable){
            var below=pos.below();
            var state=level.getBlockState(below);
            if(state.is(Grid.HUB.get()) || state.is(Grid.TAP.get()))contacts.add(below);
            for(var d:Direction.values()){
                var next=pos.relative(d);
                if(!level.isLoaded(next) || level.getBlockState(next).is(Grid.BUS.get()))contacts.add(next);
            }
        }
        if(block.is(Grid.HUB.get()))
            contacts.add(pos.relative(block.getValue(GridBlock.FACE).getCounterClockWise()));
        ResearchData.Lock source=null;
        for(var near:contacts){
            var lock=Access.lookup(level,near);
            if(lock==null)continue;
            if(player==null || !Access.allow(player,Access.right(player,near)))return true;
            // A consumer, or a rack locked in its own right, keeps its own identity.
            if((!cable && !block.is(Grid.TAP.get())) || !level.isLoaded(near)
                    || level.getBlockState(near).is(Grid.RACK.get()))continue;
            if(source!=null && source!=lock){
                player.displayClientMessage(Access.text("access.conflict"),true);
                return true;
            }
            source=lock;
        }
        if(source==null || source==Access.lookup(level,pos))return false;
        var control=BlockPos.of(source.host());
        if(!level.isLoaded(control)){
            player.displayClientMessage(Access.text("standby"),true);return true;
        }
        if(!(level.getBlockEntity(control) instanceof Inverter hub))return false;
        // Do not lose positions on the far side of an unloaded chunk.
        var wires=new LongOpenHashSet(source.members());
        for(long cell:Access.members(level,hub))wires.add(cell);
        wires.add(pos.asLong());
        if(wires.size()<=160 && ResearchData.get(level).update(source,new ResearchData.Lock(source.world(),
                source.host(),source.owner(),source.label(),source.policy(),wires.toLongArray())))return false;
        player.displayClientMessage(Access.text("access.conflict"),true);
        return true;
    }
}
