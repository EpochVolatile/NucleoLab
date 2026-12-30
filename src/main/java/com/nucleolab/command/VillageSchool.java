package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.climate.*;
import com.nucleolab.machine.Vault;
import java.util.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import static com.nucleolab.climate.ClimateContent.Kind.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Same local drawing for the road socket and the teacher's four directions.
 * x is right, z is forward, floor is at y=0. */
public final class VillageSchool {
    private final Map<BlockPos,BlockState> cells=new LinkedHashMap<>();
    private final Vault v;
    private final Direction front;
    private static final Vault.Finish SUN=new Vault.Finish(SMOOTH_SANDSTONE,WAXED_CUT_COPPER,LIGHT_BLUE_STAINED_GLASS);
    private static final Vault.Finish SKY=new Vault.Finish(WHITE_CONCRETE,OXIDIZED_COPPER,LIGHT_BLUE_STAINED_GLASS);
    private VillageSchool(Direction f){
        front=f;
        v=new Vault(f,(x,y,z,b)->cells.put(new BlockPos(x,y,z),b));
    }
    private void set(int x,int y,int z,Block b){
        if(b instanceof ScienceBlock.Power)cells.put(new BlockPos(x,y,z),
                b.defaultBlockState().setValue(ScienceBlock.AXIS,front));
        else v.set(x,y,z,b);
    }
    private void boiler(int x,int z){
        set(x,1,z,BOILER.get());
        cells.put(new BlockPos(x,2,z),com.nucleolab.machine.BeamSections.cell("steam_flue",front));
        set(x,2,z+1,POLISHED_BLACKSTONE);
    }
    private void floor(int x,int z,int r,Block core,Block edge){
        for(int i=-r;i<=r;i++)for(int j=-r;j<=r;j++){
            double d=hypot(i,j);
            if(d<=r+.4)set(x+i,0,z+j,d>=r-.65?edge:core);
        }
    }
    private void court(int x,int z,int r,int height,Vault.Finish f,boolean open){
        floor(x,z,r+1,SMOOTH_SANDSTONE,f.band());
        for(int i=-r;i<=r;i++)for(int j=-r;j<=r;j++){
            if(abs(hypot(i,j)-r)>.62)continue;
            if(abs(i)<=1 && j<0 || open && abs(j)<=1)continue;
            boolean pier=i==0 || j==0 || abs(abs(i)-abs(j))<=1;
            for(int h=1;h<=height;h++)
                set(x+i,h,z+j,h==1||h==height?f.band():pier?f.frame():f.glass());
            if(pier)set(x+i,height-1,z+j,SEA_LANTERN);
        }
        v.lantern(x,height,z,r,r,4,2,8,0,f);
        for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++)set(x+i,height+4,z+j,f.glass());
        v.ring(x,height+1,z,r+.26,r+.26);
        v.bow(x,2,z-r-1,2.4,2.8,false,false);
        for(int side:new int[]{-1,1})v.column(x+2*side,z-r-1,1,2,f);
    }
    private void school(){
        court(0,8,6,5,SUN,true);
        for(int x=-2;x<=2;x++)for(int z=0;z<=4;z++)set(x,0,z,abs(x)==2?POLISHED_ANDESITE:BIRCH_PLANKS);
        v.barrel(0,3,1,2,2,2,2,false,SUN);
        for(int s:new int[]{-1,1}){
            v.column(s*2,1,1,3,SUN);
            for(int z=4;z<=7;z+=2)for(int x=1;x<=3;x++)set(s*x,1,z,x==2?BIRCH_SLAB:OAK_SLAB);
            for(int z=7;z<=9;z++)for(int y=1;y<=3;y++)set(s*6,y,z,y==1?BOOKSHELF:SUN.glass());
            for(int z=7;z<=9;z++)set(s*6,4,z,SMOOTH_SANDSTONE);
        }
        for(int x=-2;x<=2;x++)for(int h=1;h<=4;h++)
            set(x,h,13,h==1||h==4||abs(x)==2?DARK_OAK_PLANKS:WARPED_PLANKS);
        set(0,1,10,PODIUM.get());set(0,1,12,BOARD.get());
        set(-4,1,8,TRACK.get());set(4,1,8,METER.get());
        set(-3,1,11,BOOKSHELF);set(-4,1,10,LECTERN);
        set(-2,1,10,com.nucleolab.engineering.Engineering.TABLE.get());
        // The clinical POI is adjacent to the classroom board.
        set(3,1,11,WHITE_CONCRETE);set(4,1,10,com.nucleolab.oncology.Clinic.DESK.get());
        for(int x=-1;x<=1;x++)for(int y=1;y<=3;y++)set(4+x,y,11,x==0||y==2?RED_TERRACOTTA:WHITE_CONCRETE);
        for(int i=0;i<=3;i++)for(int j=0;j<3;j++)set(-5,1+j,6+i,
            j==0?CYAN_TERRACOTTA:j==1?ORANGE_TERRACOTTA:BLUE_TERRACOTTA);
        floor(5,2,2,STONE_BRICKS,POLISHED_ANDESITE);
        for(int x=2;x<=5;x++)for(int z=1;z<=2;z++)set(x,0,z,STONE_BRICKS);
        for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++){
            if(abs(hypot(i,j)-2)>.56 || j<0 && abs(i)<=1 || i<0 && j==0)continue;
            for(int h=1;h<=3;h++)set(5+i,h,2+j,h==2?IRON_BARS:BRICKS);
        }
        v.ring(5,4,2,2.2,2.2);
        v.bow(5,2,0,2,2,false,false);
        for(int h=1;h<=6;h++)set(6,h,3,h%3==0?POLISHED_BLACKSTONE:BRICKS);
        boiler(5,2);
    }
    // Snowy and desert streets reserve narrower lots. Keep the same stations and entry socket.
    private void courtyardSchool(){
        court(0,6,4,4,SUN,false);
        for(int x=-1;x<=1;x++)for(int z=0;z<=2;z++)set(x,0,z,BIRCH_PLANKS);
        for(int z=4;z<=6;z+=2)for(int x:new int[]{-2,2})set(x,1,z,BIRCH_SLAB);
        set(0,1,7,PODIUM.get());set(0,1,9,BOARD.get());
        for(int x=-1;x<=1;x++)for(int y=2;y<=3;y++)set(x,y,10,WARPED_PLANKS);
        set(-3,1,6,TRACK.get());set(3,1,6,METER.get());
        for(int z=5;z<=7;z++)for(int h=1;h<=3;h++)set(-4,h,z,h==2?ORANGE_TERRACOTTA:CYAN_TERRACOTTA);
        set(-2,1,8,com.nucleolab.engineering.Engineering.TABLE.get());set(2,1,8,com.nucleolab.oncology.Clinic.DESK.get());set(2,2,8,RED_TERRACOTTA);
        for(int x=2;x<=5;x++)for(int z=0;z<=2;z++)set(x,0,z,STONE_BRICKS);
        v.bow(4,1,0,1.45,1.75,false,false);
        boiler(4,1);
        for(int y=1;y<=5;y++)set(5,y,2,y==4?POLISHED_BLACKSTONE:BRICKS);
        for(int y=1;y<=2;y++){set(3,y,1,BRICKS);set(5,y,1,BRICKS);}
    }
    private void campus(){
        court(-8,10,5,5,SKY,false);
        set(-8,1,10,ClimateContent.Kind.OBSERVER.get());
        for(int i=-3;i<=3;i++)set(-8+i,1,13,i==0?SEA_LANTERN:LIGHT_BLUE_STAINED_GLASS);
        floor(8,10,6,SMOOTH_STONE,OXIDIZED_COPPER);
        for(int h=1;h<=12;h++){
            double r=h<=3?4.4:h>=10?4:3.3;
            for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++){
                if(abs(hypot(x,z)-r)>.59 || z<0 && abs(x)<=1 && h<=3)continue;
                boolean rib=x==0||z==0||abs(x)==abs(z);
                set(8+x,h,10+z,rib?WHITE_CONCRETE:h%4==0?SEA_LANTERN:(x+z+h)%2==0?WAXED_COPPER_GRATE:CYAN_STAINED_GLASS);
            }
            if(h==3||h==8||h==12)v.ring(8,h,10,r+.7,r+.7);
        }
        v.ring(8,13,10,3.8,3.8);
        for(int j=-1;j<=1;j++)for(int k=-1;k<=1;k++)set(8+j,1,10+k,OXIDIZED_COPPER);
        set(8,1,5,DAC.get());
        for(int x=-12;x<=12;x++)for(int z=0;z<=4;z++)if(abs(x)<=10||z>=2)
            set(x,0,z,z==0||z==4?OXIDIZED_COPPER:SMOOTH_STONE);
        v.barrel(0,3,1,2,2,10,3,false,SKY);
        for(int z=1;z<=11;z+=5)for(int x:new int[]{-2,2})v.column(x,z,1,3,SKY);
        floor(0,10,3,SMOOTH_STONE,CYAN_TERRACOTTA);
        set(0,1,10,GRID.get());
        set(-2,1,3,ClimateContent.Kind.FURNACE.get());set(2,1,3,KILN.get());
        // Open power shed. Leave the transfer face against the induction furnace clear.
        for(int x=-6;x<=-3;x++)for(int z=1;z<=5;z++)set(x,0,z,DEEPSLATE_TILES);
        for(int x:new int[]{-6,-3}){
            v.column(x,5,1,3,Vault.AMBER);
            for(int z=1;z<5;z++)set(x,3,z,WAXED_CUT_COPPER_SLAB);
        }
        v.column(-6,1,1,3,Vault.AMBER);
        for(int x=-6;x<=-3;x++)for(int z=1;z<=5;z++)
            set(x,4,z,x==-4?ORANGE_STAINED_GLASS:z==1?YELLOW_CONCRETE:WAXED_CUT_COPPER_SLAB);
        for(int y=1;y<=6;y++)set(-5,y,5,y%3==0?ORANGE_TERRACOTTA:POLISHED_BLACKSTONE);
        set(-5,1,4,BLAST_FURNACE);
        set(-5,2,4,IRON_BLOCK);
        set(-4,2,4,WAXED_CUT_COPPER);
        set(-4,1,4,POLISHED_ANDESITE);
        set(-3,1,3,GENERATOR.get());

        // Separate district heating from the generator's live FE face. Keep the
        // existing two chimney paths clear, including the outlet above each stack.
        boiler(-10,2);
        for(int h=1;h<=6;h++)set(-9,h,3,h%3==0?POLISHED_BLACKSTONE:BRICKS);
        v.bow(-10,1,1,1.92,2.65,false,false);
        v.strut(-10,3,3,-10,3,5,WAXED_CUT_COPPER);
        v.strut(-10,3,5,-6,3,5,WAXED_CUT_COPPER);
        v.strut(-4,3,5,0,3,5,WAXED_CUT_COPPER);
        v.strut(0,3,5,0,3,10,WAXED_CUT_COPPER);
        v.strut(0,3,11,0,1,11,IRON_BARS);
        for(int x:new int[]{-11,-7,0})v.column(x,5,1,2,Vault.AMBER);
        // Route around the working chimney rather than through its shaft.
        for(int x=-6;x<=-4;x++)set(x,3,6,WAXED_CUT_COPPER);
        for(int x=3;x<=8;x++)set(x,3,4,OXIDIZED_COPPER);
        v.strut(3,1,4,3,3,4,BRICKS);
        v.strut(9,1,4,9,3,4,IRON_BLOCK);
        com.nucleolab.machine.FieldMeshes.draw("contactbed",front,(p,b)->cells.put(p.offset(8,2,10),b));
        for(int h=5;h<=10;h++)set(8,h,10,h%3==0?SEA_LANTERN:WAXED_OXIDIZED_COPPER);
        v.ring(8,10,10,2.4,2.4);
    }
    /** The same bill of blocks drives both the survival projection and the teacher's command. */
    public static Map<BlockPos,BlockState> drawing(Direction dir,boolean campus){
        var design=new VillageSchool(dir);
        if(campus)design.campus();else design.school();
        if(!campus)design.cells.put(new BlockPos(4,1,10),com.nucleolab.oncology.Clinic.DESK.get().defaultBlockState()
                .setValue(com.nucleolab.oncology.Station.FACE,dir.getOpposite()));
        return design.cells;
    }
    public static int build(CommandSourceStack source,boolean campus,boolean preview)throws CommandSyntaxException {
        var p=source.getPlayerOrException();
        var dir=p.getDirection();
        var origin=p.blockPosition().relative(dir,2);
        Map<BlockPos,BlockState> plan=new LinkedHashMap<>();
        drawing(dir,campus).forEach((a,b)->plan.put(origin.relative(dir.getClockWise(),a.getX()).above(a.getY()).relative(dir,a.getZ()),b));
        var box=net.minecraft.world.level.levelgen.structure.BoundingBox.encapsulatingPositions(plan.keySet()).orElseThrow();
        var bad=ScaleSites.obstruction(p,new BlockPos(box.minX(),box.minY(),box.minZ()),new BlockPos(box.maxX(),box.maxY(),box.maxZ()));
        source.sendSuccess(()->School.text("size",box.getXSpan(),box.getYSpan(),box.getZSpan(),box.minX(),box.minZ(),box.maxX(),box.maxZ()),false);
        if(bad!=null){source.sendFailure(Component.translatable("command.nucleolab.blocked",bad.getX(),bad.getY(),bad.getZ()));return 0;}
        if(preview)return 1;
        if(!PlannedPlacement.place(source,p.serverLevel(),plan))return 0;
        return PlannedPlacement.finish(() -> {
            if(!campus && p.serverLevel().getBlockEntity(origin.relative(dir,10).relative(dir.getClockWise(),4).above())
                    instanceof com.nucleolab.oncology.Station.Unit clinic)clinic.invite();
            if(!campus && p.serverLevel().getBlockEntity(origin.relative(dir,10).above()) instanceof ClimateUnit u)u.invite();
            return 1;
        });
    }
    private static ListTag xyz(int x,int y,int z){
        ListTag t=new ListTag();for(int n:new int[]{x,y,z})t.add(IntTag.valueOf(n));return t;
    }
    public static CompoundTag template(String name,CompoundTag original){
        boolean small=name.endsWith("village/school_court");
        if(!small && !name.endsWith("village/school"))return original;
        int radius=small?5:7,depth=small?12:16;
        var design=new VillageSchool(Direction.SOUTH);
        if(small)design.courtyardSchool();else design.school();
        var data=new CompoundTag();
        var palette=new ListTag();var blocks=new ListTag();
        Map<BlockState,Integer> indices=new LinkedHashMap<>();
        for(int y=0;y<=10;y++)for(int x=-radius;x<=radius;x++)for(int z=0;z<depth;z++){
            BlockState s=design.cells.get(new BlockPos(x,y,z));
            boolean road=x==0 && y==0 && z==0;
            if(road)s=JIGSAW.defaultBlockState().setValue(BlockStateProperties.ORIENTATION,net.minecraft.core.FrontAndTop.NORTH_UP);
            if(s==null && y>0 && (hypot(x,z-(small?6:8))<(small?4.5:6.5) || hypot(x-(small?4:5),z-(small?1:2))<(small?1.5:2.4) || abs(x)<=1 && z<=3))s=AIR.defaultBlockState();
            if(s==null)continue;
            CompoundTag b=new CompoundTag();
            b.put("pos",xyz(radius-x,y,z));
            b.putInt("state",indices.computeIfAbsent(s,state->{palette.add(NbtUtils.writeBlockState(state));return palette.size()-1;}));
            if(road){
                var j=new CompoundTag();j.putString("id","minecraft:jigsaw");j.putString("name","minecraft:building_entrance");
                j.putString("target","minecraft:empty");j.putString("pool","minecraft:empty");j.putString("joint","aligned");
                j.putString("final_state","minecraft:birch_planks");b.put("nbt",j);
            }else if(s.is(com.nucleolab.oncology.Clinic.DESK.get())){
                var tag=new CompoundTag();tag.putString("id","nucleolab:clinic");tag.putBoolean("invite",true);b.put("nbt",tag);
            }else if(s.is(PODIUM.get())){
                var tag=new CompoundTag();tag.putString("id","nucleolab:climate_unit");tag.putBoolean("invite",true);b.put("nbt",tag);
            }
            blocks.add(b);
        }
        data.put("blocks",blocks);data.put("palette",palette);data.put("size",xyz(2*radius+1,11,depth));data.put("entities",new ListTag());
        data.putInt("DataVersion",net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion());
        return data;
    }
}
