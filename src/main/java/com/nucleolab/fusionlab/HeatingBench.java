package com.nucleolab.fusionlab;

import com.nucleolab.machine.EquipmentBlock;
import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.physics.fusionlab.HeatingComparison;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

/** The ordinary injector remains a passive part in existing tokamaks.
 * A direction tile identifies the two marked demonstration benches. */
public final class HeatingBench extends EquipmentBlock.Line {
    public HeatingBench(Properties properties){super("nbi_heating_injector",properties);}

    public enum Route {
        NBI("mitica",FusionAuxiliary.Port.BEAM), RF("icarray",FusionAuxiliary.Port.RF);
        public final String mesh;
        public final FusionAuxiliary.Port port;
        Route(String mesh,FusionAuxiliary.Port port){this.mesh=mesh;this.port=port;}
        public BlockState foot(Direction f){
            return (this==NBI?Blocks.CYAN_GLAZED_TERRACOTTA:Blocks.BLUE_GLAZED_TERRACOTTA)
                    .defaultBlockState().setValue(HORIZONTAL_FACING,f);
        }
        public BlockState head(Direction f){
            return port.block.get().defaultBlockState().setValue(HORIZONTAL_FACING,f.getOpposite());
        }
        public BlockPos origin(BlockPos desk,Direction f){return desk.relative(f,6);}
        public BlockPos missing(Level level,BlockPos desk,Direction f){
            if(!level.isLoaded(desk)||level.getBlockState(desk.below())!=foot(f))return desk.below();
            var s=level.getBlockState(desk);
            if(!s.is(FusionLabContent.NBI_INJECTOR.get())||s.getValue(AXIS)!=f.getClockWise().getAxis())return desk;
            var head=desk.relative(f);
            if(!level.isLoaded(head)||level.getBlockState(head)!=head(f))return head;
            return FieldMeshes.missing(level,origin(desk,f),f,mesh);
        }
        private void show(ServerLevel level,BlockPos desk,Direction f,Player player){
            var fault=missing(level,desk,f);
            if(fault!=null){
                boolean isolated=level.isLoaded(fault)&&level.getBlockState(fault)==head(f).setValue(ENABLED,false);
                String key=!level.isLoaded(fault)?"unloaded":isolated?"isolated":"missing";
                player.displayClientMessage(Component.translatable("nucleolab.heat."+key,fault.toShortString()),true);
                return;
            }
            var middle=origin(desk,f);
            if(this==NBI){
                double voltage=player.isShiftKeyDown()?.5:1;
                var beam=HeatingComparison.beam(voltage,40,.5);
                var line=Component.translatable("nucleolab.heat.beam",
                        voltage,(int)beam.chargedMW(),(int)beam.neutralMW(),(int)beam.rejectedMW());
                if(!(player instanceof net.minecraft.server.level.ServerPlayer sp && com.nucleolab.climate.InfoPanelNet.show(sp,
                        Component.literal("NBI · "+voltage+" MeV"),Component.literal((int)beam.neutralMW()+" MW"),
                        java.util.List.of(line),Component.empty(),com.nucleolab.climate.InfoPanelNet.CYAN)))
                    player.sendSystemMessage(line);
                for(int i=-6;i<=6;i++){
                    var p=middle.relative(f.getClockWise(),i).getCenter();
                    level.sendParticles(ParticleTypes.END_ROD,p.x,p.y+2,p.z,2,.12,.3,.12,0);
                }
            }else{
                double field=player.isShiftKeyDown()?4.2:5.3;
                var line=Component.translatable("nucleolab.heat.rf",field,
                        String.format(Locale.ROOT,"%.2f",HeatingComparison.heliumThreeMHz(field)));
                if(!(player instanceof net.minecraft.server.level.ServerPlayer sp && com.nucleolab.climate.InfoPanelNet.show(sp,
                        Component.literal("ICRF · "+field+" T"),Component.literal(String.format(Locale.ROOT,"%.2f MHz",HeatingComparison.heliumThreeMHz(field))),
                        java.util.List.of(line),Component.empty(),com.nucleolab.climate.InfoPanelNet.CYAN)))
                    player.sendSystemMessage(line);
                var p=middle.relative(f,-2).getCenter();
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK,p.x,p.y+2,p.z,24,.75,.95,.75,.01);
            }
        }
    }

    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,
                                                         Player player,BlockHitResult hit){
        var foot=level.getBlockState(pos.below());
        Route route=foot.is(Blocks.CYAN_GLAZED_TERRACOTTA)?Route.NBI:
                foot.is(Blocks.BLUE_GLAZED_TERRACOTTA)?Route.RF:null;
        if(route==null)return InteractionResult.PASS;
        if(player.isSpectator()||!level.mayInteract(player,pos))return InteractionResult.FAIL;
        if(level instanceof ServerLevel world)route.show(world,pos,foot.getValue(HORIZONTAL_FACING),player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
