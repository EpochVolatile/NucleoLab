package com.nucleolab.engineering;

import com.nucleolab.NucleoLab;
import com.nucleolab.guide.ConstructionBook;
import com.nucleolab.team.Access;
import java.util.function.Supplier;
import net.minecraft.core.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Only a short-lived choice of drawing. The server constructs the parts list and
 * waits for an actual main-hand use, so a packet alone can never place or pay. */
public record WorkOrder(BlockPos cannon, BlockPos origin, Direction bearing, String sheet) implements CustomPacketPayload {
    public static final Type<WorkOrder> TYPE=new Type<>(NucleoLab.id("issue_work"));
    @Override public Type<WorkOrder> type(){return TYPE;}
    public static final StreamCodec<RegistryFriendlyByteBuf,WorkOrder> CODEC=StreamCodec.of((b,p)->{
        b.writeBlockPos(p.cannon); b.writeBlockPos(p.origin);
        b.writeEnum(p.bearing); b.writeUtf(p.sheet,96);
    },b->new WorkOrder(b.readBlockPos(),b.readBlockPos(),b.readEnum(Direction.class),b.readUtf(96)));
    private static final class Pending {
        WorkOrder order;
        ResourceKey<Level> world;
        int tick;
    }
    private static final Supplier<AttachmentType<Pending>> CHOICE=NucleoLab.ATTACHMENTS.register(
            "drawing_choice",()->AttachmentType.builder(Pending::new).build());
    static void init(net.neoforged.bus.api.IEventBus bus){bus.addListener(WorkOrder::register);}
    private static void register(RegisterPayloadHandlersEvent e){
        e.registrar("1").optional().playToServer(TYPE,CODEC,(v,c)->{
            if(c.player() instanceof ServerPlayer p)v.select(p);
        });
    }
    public boolean allowed(ServerPlayer p) {
        var l=p.serverLevel();
        return bearing.getAxis().isHorizontal() && p.isAlive() && p.mayBuild() && !p.isSpectator()
                && p.containerMenu==p.inventoryMenu && p.getMainHandItem().is(Engineering.BOARD.get())
                && p.canInteractWithBlock(cannon,1) && l.isLoaded(cannon)
                && l.getBlockState(cannon).is(Engineering.CANNON.get()) && Access.write(p,cannon)
                && origin.closerThan(cannon,33) && l.isInWorldBounds(origin)
                && l.getWorldBorder().isWithinBounds(origin) && l.isLoaded(origin) && l.mayInteract(p,origin)
                && ConstructionBook.ALL.stream().anyMatch(s->s.key().equals(sheet));
    }
    public boolean select(ServerPlayer p) {
        var pending=p.getData(CHOICE);
        pending.order=null;
        if(!allowed(p))return false;
        pending.order=this;pending.world=p.level().dimension();pending.tick=p.tickCount;
        return true;
    }
    public static WorkOrder take(ServerPlayer p,BlockPos cannon){
        var pending=p.getData(CHOICE);
        var choice=pending.order;
        pending.order=null;
        return choice!=null && pending.world==p.level().dimension() && choice.cannon.equals(cannon)
                && p.tickCount-pending.tick>=0 && p.tickCount-pending.tick<=4 && choice.allowed(p)?choice:null;
    }
}
