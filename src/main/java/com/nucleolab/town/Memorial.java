package com.nucleolab.town;

import com.nucleolab.light.LightMesh;
import com.nucleolab.physics.climate.TownEvolution;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

/** Two independently placed blocks. The brass orbits fit completely inside the upper cell. */
public final class Memorial extends Block {
    public static final IntegerProperty RANK=IntegerProperty.create("grade",0,2);
    private static final DirectionProperty FACE=BlockStateProperties.HORIZONTAL_FACING;
    private final boolean crown;
    private final LightMesh[] forms;
    private static final LightMesh[] GLASS=make(lanternModel());
    private static LightMesh[] make(LightMesh.Build source){
        return new LightMesh[]{source.draw(0),source.draw(1),source.draw(2),source.draw(3)};
    }
    public Memorial(boolean crown){
        super(Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion().forceSolidOn().strength(1.5f)
                .lightLevel(s->5*s.getValue(RANK)));
        this.crown=crown;
        forms=make(crown?orbit():pillar());
        registerDefaultState(defaultBlockState().setValue(FACE,Direction.NORTH).setValue(RANK,0));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACE,RANK);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){
        return defaultBlockState().setValue(FACE,c.getHorizontalDirection().getOpposite());
    }
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACE,r.rotate(s.getValue(FACE)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(FACE)));}
    public LightMesh mesh(Direction f){return forms[LightMesh.orientation(f)];}
    public static LightMesh lantern(Direction f){return GLASS[LightMesh.orientation(f)];}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return mesh(s.getValue(FACE)).shape();
    }
    @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moving){
        if(!l.isClientSide&&!old.is(this))l.scheduleTick(p,this,1);
    }
    @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource random){
        var far=crown?p.below():p.above();
        boolean pair=l.getBlockState(far).is(crown?Town.PLINTH.get():Town.ORBIT.get());
        var grade=pair?TownBook.get(l).gradeAt(l,crown?far:p).ordinal():0;
        if(s.getValue(RANK)!=grade)l.setBlock(p,s.setValue(RANK,grade),UPDATE_ALL);
        if(crown&&grade==2&&l.isNight())l.sendParticles(ParticleTypes.END_ROD,p.getX()+.5,p.getY()+.8,p.getZ()+.5,1,.15,.25,.15,.004);
        l.scheduleTick(p,this,TownEvolution.INTERVAL);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level world,BlockPos p,Player player,BlockHitResult hit){
        // 1.21 also calls this fallback with a block in hand. Let the item place against the plinth.
        if(!player.getMainHandItem().isEmpty()||player.getOffhandItem().getItem() instanceof net.minecraft.world.item.BlockItem)
            return InteractionResult.PASS;
        if(player instanceof ServerPlayer user){
            var origin=crown?p.below():p;
            var book=TownBook.get(user.serverLevel());
            var school=book.center(user.serverLevel(),origin);
            if(school==null||s.getValue(RANK)==0){
                if(!com.nucleolab.climate.InfoPanelNet.show(user,s.getBlock().getName(),Town.grade(TownEvolution.Grade.VILLAGE),
                        java.util.List.of(Town.text("assemble")),net.minecraft.network.chat.Component.empty(),com.nucleolab.climate.InfoPanelNet.GOLD))
                    user.sendSystemMessage(Town.text("assemble"));
            }else if(com.nucleolab.team.Access.view(user,world.getBlockEntity(school))){
                var reading=book.reading(user.serverLevel(),school);
                if(reading.active().ordinal()==2&&world.getBlockState(origin).is(Town.PLINTH.get())
                        &&world.getBlockState(origin.above()).is(Town.ORBIT.get())){
                    Town.award(user,"monument");
                    com.nucleolab.museum.Archive.observe(user,com.nucleolab.museum.Piece.TOWN,"town",reading.services().adults(),reading.state().points(),0);
                }
                int accent=reading.active().ordinal()==2?com.nucleolab.climate.InfoPanelNet.GREEN:com.nucleolab.climate.InfoPanelNet.CYAN;
                if(!com.nucleolab.climate.InfoPanelNet.show(user,s.getBlock().getName(),reading.first(),
                        java.util.List.of(reading.second()),Town.text("hint"),accent)){
                    user.sendSystemMessage(reading.first());
                    user.sendSystemMessage(reading.second());
                }
            }
        }
        return InteractionResult.sidedSuccess(world.isClientSide);
    }

    private static LightMesh.Build lanternModel(){
        var b=new LightMesh.Build();
        b.disc(0,1,4.5,"patina");b.disc(1,1,3.5,"strap");b.disc(2,2,2.5,"metal");
        b.disc(4,1,5,"patina");b.disc(5,.75,5.5,"strap");
        b.disc(5.75,1,3.5,"lens");b.disc(6.75,4,4.25,"lens");b.disc(10.75,.75,3.75,"lens");
        for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
            double x=8+3.5*i,z=8+3.5*j;
            b.box(x-.45,5.75,z-.45,x+.45,11.5,z+.45,"patina");
        }
        b.disc(11.5,.7,6.8,"strap");b.disc(12.2,.8,6.25,"patina");
        b.disc(13,.75,5,"patina");b.disc(13.75,.75,3.25,"patina");
        b.disc(14.5,.5,1.75,"strap");b.box(7.5,15,7.5,8.5,16,8.5,"patina");
        return b;
    }
    private static LightMesh.Build pillar(){
        var b=new LightMesh.Build();
        b.disc(0,1,8,"carbon");b.disc(1,1.5,7.5,"ceramic");b.disc(2.5,.5,6.75,"strap");
        b.disc(3,1,6.25,"patina");b.disc(4,8,5.25,"ceramic");
        for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
            double x=8+3.9*i,z=8+3.9*j;
            b.box(x-.6,4,z-.6,x+.6,12,z+.6,"patina");
        }
        b.box(5,5.5,2.25,11,10.5,3,"strap");b.box(5.5,6,2,10.5,10,2.25,"carbon");
        for(int i=0;i<3;i++)b.box(6.3,6.6+i*1.15,1.8,i==0?8.5:9.7,7.1+i*1.15,2,"pearl");
        b.disc(12,1,5.75,"strap");b.disc(13,1.25,6.25,"pearl");
        b.disc(14.25,.75,7,"patina");b.disc(15,1,7.5,"ceramic");
        return b;
    }
    private static LightMesh.Build orbit(){
        var b=new LightMesh.Build();
        b.disc(0,.75,5.25,"patina");b.disc(.75,.5,4,"strap");
        b.disc(1.25,.5,2.75,"carbon");b.disc(1.75,2,1.5,"patina");
        b.box(7.5,3.75,7.5,8.5,7,8.5,"strap");
        // Rasterize annuli on orthogonal planes. Each end of a meridian joins
        // its other half even at the steepest step. Half pixels give the tilt.
        for(int i=-6;i<=6;i++)for(int k=-6;k<=6;k++){
            int r2=i*i+k*k;
            if(r2<30||r2>46)continue;
            b.box(7.5+i,8.25,7.5+k,8.5+i,9.1,8.5+k,"patina");
            b.box(7.5+i,7.875+k,7.425+.5*i,8.5+i,8.875+k,8.575+.5*i,"strap");
            b.box(7.48-.375*i,8+k,7.5+i,8.52-.375*i,9+k,8.5+i,"metal");
        }
        b.disc(6.25,.75,1.65,"strap");b.disc(7,3.25,2.25,"pearl");b.disc(10.25,.75,1.65,"pearl");
        b.box(10.25,12.9,8,11.75,14.4,9.5,"pearl");
        b.box(3.6,7.8,12.4,5.4,9.6,14.2,"strap");
        return b;
    }
}
