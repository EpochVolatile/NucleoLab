package com.nucleolab.client;

import com.nucleolab.LabClientConfig;
import com.nucleolab.expedition.Rover;
import com.nucleolab.ocean.Icebreaker;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.server.Telemetry;
import com.nucleolab.team.AccessPolicy.Right;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.*;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import static com.nucleolab.client.LabUi.*;

/** Opt in only for a mod target. A reply cannot stick to another instrument. */
final class TelemetryHud {
    private TelemetryHud(){}
    private static final boolean PROBE_MOD=ModList.get().isLoaded("jade") || ModList.get().isLoaded("wthit");
    private static boolean enabled(Minecraft mc){
        return mc.player!=null && mc.level!=null && !mc.options.hideGui && mc.screen==null
                && !mc.getDebugOverlay().showDebugScreen() && LabClientConfig.TELEMETRY.get()
                && !(PROBE_MOD && LabClientConfig.DEFER.get());
    }
    private static boolean engineer(net.minecraft.world.entity.Entity entity){
        return entity instanceof net.minecraft.world.entity.npc.Villager v && com.nucleolab.engineering.Crew.engineer(v);
    }
    private static net.minecraft.world.entity.Entity instrument(EntityHitResult hit) {
        var entity = hit.getEntity();
        net.minecraft.world.entity.Entity target = Rover.fromHit(entity);
        if (target == null) target = Icebreaker.fromHit(entity);
        return target == null && engineer(entity) ? entity : target;
    }

    static void tick(ClientTickEvent.Post ignored) {
        var mc=Minecraft.getInstance();
        if(!enabled(mc) || mc.isPaused())return;
        if(mc.hitResult instanceof BlockHitResult b && b.getType()==HitResult.Type.BLOCK) {
            if(Telemetry.target(mc.level,b.getBlockPos())==null)return;
        } else if(!(mc.hitResult instanceof EntityHitResult e && instrument(e)!=null))return;
        if(mc.player.getData(Telemetry.DISPLAY).request(mc.player.tickCount,6))
            PacketDistributor.sendToServer(Telemetry.Probe.REQUEST);
    }

    private static boolean awaiting(Minecraft mc) {
        if(!(mc.hitResult instanceof BlockHitResult hit) || hit.getType()!=HitResult.Type.BLOCK)return false;
        var pos=Telemetry.target(mc.level,hit.getBlockPos());
        return pos!=null && mc.level.getBlockState(pos).hasBlockEntity();
    }

    private static Telemetry.Card visible(Minecraft mc) {
        var display=mc.player.getData(Telemetry.DISPLAY);
        if(mc.hitResult instanceof BlockHitResult hit && hit.getType()==HitResult.Type.BLOCK)
            return display.at(mc.level,hit.getBlockPos(),mc.player.tickCount);
        if(!(mc.hitResult instanceof EntityHitResult hit))return null;
        var entity=instrument(hit);
        var card=display.current(mc.player.tickCount);
        return entity!=null && card!=null && card.entity()!=0 && entity.getId()==card.entity()?card:null;
    }

    private static void backing(GuiGraphics g,int x,int y,int w,int h){
        g.fill(x-1,y-1,x+w+1,y+h+1,0xff071019);
        g.fill(x,y,x+w,y+h,0xff102331);
        g.fill(x+w-1,y,x+w,y+h,0xff628698);
        g.fill(x,y+h-1,x+w,y+h,0xff628698);
    }

    static void draw(GuiGraphics g,DeltaTracker time){
        var mc=Minecraft.getInstance();
        if(!enabled(mc))return;
        var card=visible(mc);
        var font=mc.font;
        if(card==null && !awaiting(mc))return;
        var pending=card==null?Component.translatable("ops.nucleolab.hud.pending"):null;
        int width=card==null?font.width(pending):Math.max(font.width(card.first()),Math.max(font.width(card.second()),
                Math.max(font.width(card.name())+13,font.width(card.access())+13)));
        boolean detail=card!=null && !card.second().getString().isEmpty();
        int h=card==null?17:detail?54:43;
        boolean meter=mc.player.isHolding(RadiationContent.GEIGER.get())||mc.player.isHolding(RadiationContent.DOSIMETER.get());
        var box=HudLayout.card(g.guiWidth(),g.guiHeight(),LabClientConfig.DOCK.get(),width,h,
                meter,mc.player.getVehicle() instanceof Rover || mc.player.getVehicle() instanceof Icebreaker,ToastSpace.width(),ToastSpace.top());
        if(box.width()<92)return;
        ToastSpace.occupy(g.guiWidth(),box,h+2);
        int x=box.x(),y=box.y(),w=box.width();
        if(card==null){
            backing(g,x,y,w,h);
            g.fill(x,y,x+2,y+h,GOLD);
            fit(g,font,pending,x+7,y+5,w-12,PAPER);
            return;
        }
        int accent=switch(card.right()){case HIDDEN->ALERT;case READ->GOLD;case WRITE->CYAN;};
        g.fill(x+2,y+2,x+w+2,y+h+2,0x55000000);
        backing(g,x,y,w,h);
        g.fill(x+1,y+1,x+w-1,y+14,0xc41a3444);
        g.fill(x,y,x+2,y+h,accent);
        // Oscilloscope trace in the header, then two scan lines and a padlock.
        int u=x+w-17,v=y+7;
        g.fill(u,v,u+3,v+1,accent);
        g.fill(u+3,v-3,u+4,v+1,accent);
        g.fill(u+4,v-3,u+5,v+4,accent);
        g.fill(u+5,v,u+6,v+4,accent);
        g.fill(u+6,v,u+10,v+1,accent);
        fit(g,font,card.name(),x+7,y+4,w-27,PAPER);
        fit(g,font,card.first(),x+7,y+17,w-12,card.right()==Right.HIDDEN?ALERT:CYAN);
        if(detail)fit(g,font,card.second(),x+7,y+28,w-12,PAPER);
        int bottom=y+h-11;
        g.fill(x+6,bottom-3,x+w-5,bottom-2,0x88567886);
        g.fill(x+7,bottom+3,x+14,bottom+8,accent);
        g.fill(x+8,bottom+1,x+9,bottom+4,accent);
        g.fill(x+9,bottom,x+12,bottom+1,accent);
        g.fill(x+12,bottom+1,x+13,bottom+(card.right()==Right.WRITE?2:4),accent);
        g.fill(x+10,bottom+4,x+11,bottom+6,INK);
        fit(g,font,card.access(),x+19,bottom,w-23,accent);
    }
}
