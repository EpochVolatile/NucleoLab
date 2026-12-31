package com.nucleolab.guide;

import com.nucleolab.NucleoLab;
import com.nucleolab.machine.ArcSection;
import com.nucleolab.team.Access;
import com.nucleolab.team.AccessPolicy.Right;
import java.util.function.Supplier;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** A forming die for a blank fairing. Does not set blocks, consume items, or
 * grant a placement. The ordinary BlockItem still tests collision and permissions. */
public record SectionHint(BlockPos pos,int profile,InteractionHand hand) implements CustomPacketPayload {
    public static final Type<SectionHint> TYPE=new Type<>(NucleoLab.id("form_section"));
    @Override public Type<SectionHint> type(){return TYPE;}
    private static final StreamCodec<RegistryFriendlyByteBuf,SectionHint> CODEC=StreamCodec.of((b,v)->{
        b.writeBlockPos(v.pos);b.writeVarInt(v.profile);b.writeBoolean(v.hand==InteractionHand.MAIN_HAND);
    },b->new SectionHint(b.readBlockPos(),b.readVarInt(),b.readBoolean()?InteractionHand.MAIN_HAND:InteractionHand.OFF_HAND));
    private static final class Die {
        SectionHint hint;
        int issued;
        net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;
    }
    private static final Supplier<AttachmentType<Die>> DIE=NucleoLab.ATTACHMENTS.register(
            "forming_die",()->AttachmentType.builder(Die::new).build());
    public static void register(IEventBus bus){bus.addListener(SectionHint::packets);}
    private static void packets(RegisterPayloadHandlersEvent e){
        e.registrar("1").optional().playToServer(TYPE,CODEC,(v,c)->v.prepare(c.player()));
    }
    private boolean valid(Player player){
        var l=player.level();
        var held=player.getItemInHand(hand);
        if(player.containerMenu!=player.inventoryMenu||held.isEmpty()||held.has(DataComponents.BLOCK_STATE)||profile<=0||player.isSpectator()
                ||!player.isAlive()||!player.mayBuild()||!l.isInWorldBounds(pos)||!l.getWorldBorder().isWithinBounds(pos)
                ||!player.canInteractWithBlock(pos,1.0)||!l.isLoaded(pos))return false;
        var s=Block.stateById(profile);
        if(!(s.getBlock() instanceof ArcSection)||!ArcSection.canonical(s)||!held.is(s.getBlock().asItem()))return false;
        if(!l.getBlockState(pos).canBeReplaced()||l.getBlockEntity(pos)!=null||!l.mayInteract(player,pos))return false;
        return !(player instanceof ServerPlayer sp)||Access.right(sp,pos)==Right.WRITE;
    }
    public boolean prepare(Player player){
        var die=player.getData(DIE);
        die.hint=null;
        if(!valid(player))return false;
        die.hint=this;die.dimension=player.level().dimension();die.issued=player.tickCount;
        return true;
    }
    public static BlockState form(BlockPlaceContext ctx,BlockState plain){
        var p=ctx.getPlayer();
        if(p==null||!p.hasData(DIE))return plain;
        var die=p.getData(DIE);
        var hint=die.hint;
        die.hint=null;
        int age=p.tickCount-die.issued;
        if(hint==null||ctx.getLevel()!=p.level()||die.dimension!=ctx.getLevel().dimension()||age<0||age>2
                ||ctx.getHand()!=hint.hand||!ctx.getClickedPos().equals(hint.pos)||!hint.valid(p))return plain;
        var s=Block.stateById(hint.profile);
        return s.is(plain.getBlock())&&ctx.getItemInHand()==p.getItemInHand(hint.hand)?s:plain;
    }
}
