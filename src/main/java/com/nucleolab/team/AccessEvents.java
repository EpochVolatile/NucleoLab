package com.nucleolab.team;

import com.nucleolab.command.PlannedPlacement;
import com.nucleolab.expedition.Outpost;
import com.nucleolab.grid.*;
import com.nucleolab.light.Feed;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.*;
import static com.nucleolab.team.AccessPolicy.Right;

/** Honour prior cancellations and block/item denials. Never grant a denied vanilla action. */
final class AccessEvents {
    private AccessEvents() {}
    static void listen(){
        var bus=NeoForge.EVENT_BUS;
        bus.addListener(EventPriority.LOWEST,AccessEvents::rightClick);
        bus.addListener(EventPriority.LOWEST,AccessEvents::breaking);
        bus.addListener(EventPriority.LOWEST,AccessEvents::place);
        bus.addListener(EventPriority.LOWEST,com.nucleolab.engineering.Precision::beforePlacement);
        bus.addListener(AccessEvents::blast);
        bus.addListener(AccessEvents::piston);
        bus.addListener(AccessEvents::login);
    }
    static void login(PlayerEvent.PlayerLoggedInEvent e){
        if(e.getEntity() instanceof ServerPlayer p){
            var d=ResearchData.get(p.serverLevel());
            if(d.roster.rename(p.getUUID(),p.getGameProfile().getName()))d.setDirty();
        }
    }
    private static boolean site(ServerPlayer p,BlockPos pos) {
        if(!PlannedPlacement.reserved(p.serverLevel(),pos))return false;
        p.displayClientMessage(Access.text("build.reserved"),true);
        return true;
    }
    static void rightClick(PlayerInteractEvent.RightClickBlock e) {
        if(!(e.getEntity() instanceof ServerPlayer user)||e.isCanceled())return;
        var l=user.serverLevel();
        var pos=e.getPos();
        if(!l.isLoaded(pos))return;
        var base=Access.base(l,pos);
        boolean card=e.getItemStack().is(Access.CARD.get());
        boolean busy=site(user,base);
        var right=Access.right(user,base);
        if(!busy && !card && right==Right.WRITE){
            if(e.getUseBlock()!=TriState.FALSE&&e.getUseItem()!=TriState.FALSE&&l.mayInteract(user,pos)
                    &&com.nucleolab.metrology.InstrumentService.calibrate(user,base,e.getItemStack())){
                e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
            }
            return;
        }
        boolean usable=e.getUseBlock()!=TriState.FALSE && e.getUseItem()!=TriState.FALSE
                && l.mayInteract(user,pos) && l.mayInteract(user,base) && user.canInteractWithBlock(pos,1);
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.FAIL);
        if(busy||!usable)return;
        if(card){
            if(Access.key(user,base))e.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }
        Access.allow(user,right);
        if(right!=Right.READ || !e.getItemStack().isEmpty() || user.isShiftKeyDown()
                || e.getHand()!=InteractionHand.MAIN_HAND)return;
        // Bypass *only* the machine's mutation paths, never the block permission check.
        var machine=l.getBlockEntity(base);
        if(machine instanceof com.nucleolab.engineering.Works works)works.explain(user);
        else if(machine instanceof com.nucleolab.museum.Cabinet stand)stand.visit(user);
        else if(machine instanceof MenuProvider provider) user.openMenu(provider,base);
        else if(machine instanceof Inverter hub) hub.open(user);
        else if(machine instanceof Frame frame) frame.use(user,ItemStack.EMPTY,false);
        else if(machine instanceof Feed feed) feed.open(user);
        else if(machine instanceof Outpost station) station.open(user);
        else if(l.getBlockState(base).is(com.nucleolab.field.Field.RIG.get()))com.nucleolab.field.LogMenu.open(user,base);
        else if(l.getBlockState(base).is(com.nucleolab.climate.ClimateContent.Kind.OBSERVER.get()))
            com.nucleolab.climate.ClimateMenu.open(user,base);
        e.setCancellationResult(InteractionResult.SUCCESS);
    }
    private static boolean reject(ServerLevel l,BlockPos pos,ServerPlayer p) {
        if(p==null)return protectedAt(l,pos);
        return site(p,pos)||!Access.allow(p,Access.right(p,pos));
    }
    static void breaking(BlockEvent.BreakEvent e){
        if(e.getLevel() instanceof ServerLevel l && !e.isCanceled()
                && reject(l,Access.base(l,e.getPos()),e.getPlayer() instanceof ServerPlayer p?p:null))
            e.setCanceled(true);
    }
    private static boolean rejectPlacement(ServerLevel level,net.neoforged.neoforge.common.util.BlockSnapshot change,ServerPlayer actor){
        var pos=change.getPos();
        return reject(level,pos,actor)
                || com.nucleolab.engineering.Precision.reject(actor,change,level.getBlockState(pos))
                || GridAccess.reject(level,pos,level.getBlockState(pos),actor);
    }
    static void place(BlockEvent.EntityPlaceEvent e) {
        if(!(e.getLevel() instanceof ServerLevel l)||e.isCanceled())return;
        var p=e.getEntity() instanceof ServerPlayer user?user:null;
        if(e instanceof BlockEvent.EntityMultiPlaceEvent many){
            for(var snapshot:many.getReplacedBlockSnapshots())
                if(rejectPlacement(l,snapshot,p)){e.setCanceled(true);return;}
            if(p!=null)for(var snapshot:many.getReplacedBlockSnapshots())
                Access.placed(l.getBlockEntity(snapshot.getPos()),p);
        }else if(rejectPlacement(l,e.getBlockSnapshot(),p))e.setCanceled(true);
        else if(p!=null)Access.placed(l.getBlockEntity(e.getPos()),p);
    }
    private static boolean protectedAt(ServerLevel l,BlockPos pos) {
        var base=Access.base(l,pos);
        return PlannedPlacement.reserved(l,base)||Access.effective(l,base)!=null;
    }
    static void blast(ExplosionEvent.Detonate e){
        if(e.getLevel() instanceof ServerLevel l){
            e.getAffectedBlocks().removeIf(p->protectedAt(l,p));
            for(var p:e.getAffectedBlocks())if(l.isLoaded(p))
                com.nucleolab.engineering.Precision.remember(l,p,l.getBlockState(p).getBlock());
        }
    }
    static void piston(PistonEvent.Pre e){
        if(!(e.getLevel() instanceof ServerLevel l))return;
        var helper=e.getStructureHelper();
        if(helper==null||!helper.resolve())return;
        for(var p:helper.getToPush())if(protectedAt(l,p)||protectedAt(l,p.relative(helper.getPushDirection()))
                || GridAccess.reject(l,p.relative(helper.getPushDirection()),l.getBlockState(p),null)){
            e.setCanceled(true);return;
        }
        for(var p:helper.getToDestroy())if(protectedAt(l,p)){e.setCanceled(true);return;}
    }
}
