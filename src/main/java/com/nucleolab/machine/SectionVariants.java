package com.nucleolab.machine;

import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** Only reduce a complete, unambiguous field_section key to a single candidate.
 * Minecraft still validates the key and applies model rotations and overrides.
 * Leave partial predicates, unfamiliar formats and third-party subsets intact. */
public final class SectionVariants {
    private SectionVariants() {}

    public static List<BlockState> candidates(List<BlockState> all,StateDefinition<Block,BlockState> def,String key){
        if(!(def.getOwner() instanceof ArcSection.Field)||all!=def.getPossibleStates()
                ||def.getProperties().size()!=3||!key.startsWith("facing="))return all;
        int page=key.indexOf(",page=",7);
        int slot=key.indexOf(",slot=",7);
        if(page<8||slot<=page+6||key.indexOf(',',slot+1)>=0)return all;
        var direction=ArcSection.FACE.getValue(key.substring(7,page));
        var row=ArcSection.Field.PAGE.getValue(key.substring(page+6,slot));
        var col=ArcSection.Field.SLOT.getValue(key.substring(slot+6));
        if(direction.isEmpty()||row.isEmpty()||col.isEmpty())return all;
        return List.of(def.any().setValue(ArcSection.FACE,direction.get())
                .setValue(ArcSection.Field.PAGE,row.get()).setValue(ArcSection.Field.SLOT,col.get()));
    }
}
