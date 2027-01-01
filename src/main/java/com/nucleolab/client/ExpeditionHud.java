package com.nucleolab.client;

import com.nucleolab.expedition.*;
import com.nucleolab.physics.apps.SourceModel.Isotope;
import com.nucleolab.physics.expedition.*;
import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.expedition.Expedition.say;

final class ExpeditionHud {
    private static DriveInput sent;
    private static int age;
    private ExpeditionHud() {}

    static void tick(ClientTickEvent.Post event) {
        var mc=Minecraft.getInstance();
        RoverMotor.update(mc);
        if(SeaHud.drive(mc)){age=0;sent=null;return;}
        if (mc.player==null || !(mc.player.getVehicle() instanceof Rover car)
                || car.getFirstPassenger()!=mc.player) {
            age=0;
            sent=null;
            return;
        }
        var keys=mc.options;
        boolean brake=mc.screen!=null || keys.keyJump.isDown() || mc.isPaused();
        int forward=brake ? 0 : Boolean.compare(keys.keyUp.isDown(),keys.keyDown.isDown());
        int left=brake ? 0 : Boolean.compare(keys.keyLeft.isDown(),keys.keyRight.isDown());
        boolean assist=!brake&&forward>0&&keys.keySprint.isDown()&&car.has(Polar.Gear.JET)
                &&mc.level.dimension()==net.minecraft.world.level.Level.END;
        var command=new DriveInput(car.getId(),forward,left,brake||assist);
        if (!command.equals(sent) || ++age>=2 && (forward!=0 || left!=0 || car.speed()!=0)) {
            PacketDistributor.sendToServer(command);
            sent=command;
            age=0;
        }
    }

    static Component rate(int id,int milli) {
        if (id<=0 || id>Isotope.values().length) return say("noCell");
        return Component.literal(Isotope.values()[id-1].label()+String.format(Locale.ROOT,"  %.3f FE/t",milli/1000.));
    }

    static void draw(GuiGraphics g, DeltaTracker time) {
        var mc=Minecraft.getInstance();
        var me=mc.player;
        SeaHud.draw(mc,g);
        if (me==null || !(me.getVehicle() instanceof Rover car) || mc.screen!=null
                || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;
        boolean driver=car.getFirstPassenger()==me;
        var font=mc.font;
        boolean meter=me.isHolding(com.nucleolab.radiation.RadiationContent.GEIGER.get())
                || me.isHolding(com.nucleolab.radiation.RadiationContent.DOSIMETER.get());
        var box=HudLayout.vehicle(g.guiWidth(),g.guiHeight(),meter,ToastSpace.width(),ToastSpace.top());
        int w=box.width(), x=box.x();
        if(w<92)return;
        ToastSpace.occupy(g.guiWidth(),box,70);
        g.pose().pushPose();
        g.pose().translate(0,box.y()-6,0);
        int tone=switch(car.status()) {
            case LOW, OBSTACLE, WATER, BORDER -> ALERT;
            case MOVING -> GREEN;
            default -> GOLD;
        };
        g.fill(x,6,x+w,76,0xd70a1a29);
        g.fill(x,6,x+2,76,tone);
        fit(g,font,say(driver?"pilot":"crew"),x+6,11,51,CYAN);
        fit(g,font,say("state."+car.status().ordinal()),x+58,11,w-63,tone);
        fit(g,font,Component.literal(String.format(Locale.ROOT,"%s%.1f km/h    %.1f m",
                car.speed()<0?"R ":"",Traverse.kph(car.speed()),car.distance())),x+6,23,w-11,PAPER);
        fit(g,font,car.equipped()?Component.literal(car.charge()+" FE"):say("noDrawer"),x+6,35,57,GOLD);
        bar(g,x+66,36,w-72,car.charge()/(double)FieldPower.CAPACITY,car.charge()<240?ALERT:CYAN);
        fit(g,font,rate(car.module(),car.millife()),x+6,47,w-11,MUTED);
        var held=me.getMainHandItem().is(Expedition.SLATE.get())?me.getMainHandItem():me.getOffhandItem();
        var line=Transect.read(held);
        Component hint;
        if (held.is(Expedition.SLATE.get())) {
            if (line!=null && line.full()) hint=say("return");
            else if (line!=null && !line.dimension().equals(me.level().dimension().location())) hint=say("sameWorld");
            else if (line!=null && !line.spaced(car.blockPosition())) hint=say("farther",FieldPower.SPACING);
            else if (car.speed()!=0) hint=say("stop");
            else hint=say("ready",line==null?1:line.points().size()+1,mc.options.keyUse.getTranslatedKeyMessage());
        } else hint=driver?say("brake",mc.options.keyJump.getTranslatedKeyMessage()):say("observe");
        if(car.drilling())hint=Polar.msg("boring");
        else if(!held.is(Expedition.SLATE.get())&&car.attachmentCount()>0){
            if(driver&&car.has(Polar.Gear.JET)&&mc.level.dimension()==net.minecraft.world.level.Level.END)
                hint=Polar.msg("pilot",mc.options.keySprint.getTranslatedKeyMessage(),mc.options.keyUp.getTranslatedKeyMessage());
            else hint=car.kitSummary();
        }
        fit(g,font,hint,x+6,61,w-11,PAPER);
        g.pose().popPose();
    }
}
