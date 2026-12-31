package com.nucleolab.client;

import com.nucleolab.LabClientConfig;
import com.nucleolab.LabSounds;
import com.nucleolab.hv.LineEntity;
import com.nucleolab.hv.LineShape;
import com.nucleolab.physics.feedback.Drive;
import com.nucleolab.plant.GiantTurbineControllerBlockEntity;
import com.nucleolab.power.SteamTurbineBlock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/** Positional loops follow the listener, including off-screen equipment. No renderer
 * registration or server sound packet is required for a continuous source. */
final class PlantSound extends AbstractTickableSoundInstance {
    private static final int PER_EFFECT=3;
    private static final IdentityHashMap<BlockEntity,PlantSound> ACTIVE=new IdentityHashMap<>();
    private final BlockEntity owner;
    private float mix=1;

    private PlantSound(BlockEntity be) {
        super(be instanceof LineEntity ? LabSounds.MAINS.get() : LabSounds.TURBINE.get(),
                SoundSource.BLOCKS,RandomSource.create());
        owner=be;
        var p=be.getBlockPos().getCenter();
        x=p.x; y=p.y+.5; z=p.z;
        looping=true;
        volume=.012f;
        pitch=be instanceof LineEntity ? 1 : .75f;
    }

    private static boolean on(BlockEntity be) {
        if (be.isRemoved()) return false;
        if (be instanceof LineEntity line)
            return (line.kind()==LineShape.Kind.BOOST || line.kind()==LineShape.Kind.DROP)
                    && line.getBlockState().getValue(BlockStateProperties.LIT) && LabClientConfig.MAINS.gain()>0;
        if (be instanceof GiantTurbineControllerBlockEntity shaft)
            return shaft.visualRpm()>12 && LabClientConfig.TURBINE.gain()>0;
        return be instanceof SteamTurbineBlock.Entity small && small.electricalLoad()>0 && LabClientConfig.TURBINE.gain()>0;
    }

    static void update(Minecraft mc) {
        var level=mc.level;
        var engine=mc.getSoundManager();
        boolean audible=level!=null && mc.player!=null && LabClientConfig.MACHINE_VOLUME.get()>0
                && mc.options.getSoundSourceVolume(SoundSource.BLOCKS)>0 && mc.options.getSoundSourceVolume(SoundSource.MASTER)>0;
        ACTIVE.entrySet().removeIf(entry->{
            var be=entry.getKey();
            var loop=entry.getValue();
            if (!audible || be.getLevel()!=level || be.isRemoved() || loop.isStopped()) {
                loop.stop();
                return true;
            }
            return false;
        });
        if (!audible || mc.isPaused() || level.getGameTime()%10!=0) return;
        var ear=mc.gameRenderer.getMainCamera().getPosition();
        var center=BlockPos.containing(ear);
        int cx=center.getX()>>4, cz=center.getZ()>>4;
        var near=new ArrayList<BlockEntity>();
        for (int dx=-1;dx<=1;dx++) for (int dz=-1;dz<=1;dz++) {
            var c=level.getChunkSource().getChunk(cx+dx,cz+dz,ChunkStatus.FULL,false);
            if (c==null) continue;
            for (var be:c.getBlockEntities().values())
                if (be.getBlockPos().closerToCenterThan(ear,16) && on(be)) near.add(be);
        }
        near.sort(Comparator.comparingDouble(b->b.getBlockPos().distToCenterSqr(ear)));
        // A bank of transformers must not crowd out every nearby turbine.
        var chosen=new ArrayList<BlockEntity>(2*PER_EFFECT);
        int mains=0, shafts=0;
        for(var be:near){
            if(be instanceof LineEntity){
                if(mains==PER_EFFECT)continue;
                mains++;
            }else{
                if(shafts==PER_EFFECT)continue;
                shafts++;
            }
            chosen.add(be);
            if(chosen.size()==2*PER_EFFECT)break;
        }
        ACTIVE.entrySet().removeIf(e->{
            if (chosen.contains(e.getKey()) && engine.isActive(e.getValue())) return false;
            e.getValue().stop();
            return true;
        });
        for (var be:chosen) {
            var loop=ACTIVE.get(be);
            if(loop==null){
                loop=new PlantSound(be);
                ACTIVE.put(be,loop);
                engine.play(loop);
            }
            loop.mix=Drive.loopGain(be instanceof LineEntity?mains:shafts);
        }
    }

    @Override public void tick() {
        if (owner.getLevel()!=Minecraft.getInstance().level || !on(owner)) { stop(); return; }
        if (owner instanceof LineEntity) {
            volume+=(.58f*mix*LabClientConfig.MAINS.gain()-volume)*.24f;
            return;
        }
        boolean small=owner instanceof SteamTurbineBlock.Entity;
        int load=small?((SteamTurbineBlock.Entity)owner).electricalLoad():
                ((GiantTurbineControllerBlockEntity)owner).electricalLoad();
        float rpm=small?225*load:((GiantTurbineControllerBlockEntity)owner).visualRpm();
        pitch+=(Drive.turbinePitch(rpm,load)-pitch)*.22f;
        float target=(small?.45f:1)*LabClientConfig.TURBINE.gain()*(.12f+.37f*Math.clamp(rpm/3600,0,1)+.03f*load);
        volume+=(mix*target-volume)*.21f;
    }
}
