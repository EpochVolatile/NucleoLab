package com.nucleolab.light;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.*;

/** Flush inspection cover. A vertical through-bushing keeps the cable trench walkable. */
public final class Walkover extends Block {
    public static final LightMesh MESH=make();
    Walkover(){
        super(Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion().strength(1.1f));
    }
    private static LightMesh make(){
        var b=new LightMesh.Build();
        b.box(6,0,6,10,10,10,"jacket");
        b.disc(2,1,4,"strap");b.disc(9,3,5,"metal");b.disc(12,1,6,"patina");
        b.box(0,13,0,16,14.75,16,"carbon");
        b.box(0,14.75,0,2,16,16,"metal");b.box(14,14.75,0,16,16,16,"metal");
        b.box(2,14.75,0,14,16,2,"metal");b.box(2,14.75,14,14,16,16,"metal");
        for(int x:new int[]{2,12})for(int z:new int[]{2,12})b.box(x,14.75,z,x+2,16,z+2,"strap");
        for(int i=0;i<4;i++){
            double a=4+i*2;
            b.box(2,14.75,a,4,16,a+1.4,"patina");
            b.box(12,14.75,a+.6,14,16,a+2,"patina");
            b.box(a+.6,14.75,2,a+2,16,4,"patina");
            b.box(a,14.75,12,a+1.4,16,14,"patina");
        }
        b.disc(14.75,.6,4,"strap");b.disc(15.35,.65,3,"patina");
        return b.draw(0);
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter world,BlockPos pos,CollisionContext c){return MESH.shape();}
    @Override public void appendHoverText(ItemStack stack,Item.TooltipContext context,List<Component> tips,TooltipFlag flag){
        tips.add(com.nucleolab.town.Town.text("cover"));
    }
}
