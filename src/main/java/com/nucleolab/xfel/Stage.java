package com.nucleolab.xfel;

import com.nucleolab.facility.Sculpture;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A passive, local optical head. No second inventory or ticket. The projected
 * pulse train fades if its controller goes to sleep or is removed. */
public final class Stage extends BlockEntity {
    public static final class Block extends Sculpture implements EntityBlock {
        Block(){super(BeamModels.stage());}
        @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new Stage(p,s);}
    }
    private long shownUntil;
    private int mode,fs,phase,k;
    Stage(BlockPos p,BlockState s){super(Xfel.SCREEN.get(),p,s);}
    public void pulse(int mode,int k,int fs,int phase){
        this.k=k;
        this.mode=mode;this.fs=fs;this.phase=phase;
        shownUntil=level.getGameTime()+26;
        level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
    }
    public boolean recent(){return level!=null && shownUntil>level.getGameTime();}
    public int k(){return k;}
    public int mode(){return mode;}
    public int fs(){return fs;}
    public int phase(){return phase;}
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup){
        CompoundTag n=new CompoundTag();
        if(recent()){n.putLong("until",shownUntil);n.putInt("mode",mode);n.putInt("K",k);n.putInt("pulse",fs);n.putInt("phase",phase);}
        return n;
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
    @Override protected void loadAdditional(CompoundTag n,HolderLookup.Provider lookup){
        super.loadAdditional(n,lookup);
        shownUntil=n.getLong("until");mode=n.getInt("mode");k=n.getInt("K");fs=n.getInt("pulse");phase=n.getInt("phase");
    }
}
