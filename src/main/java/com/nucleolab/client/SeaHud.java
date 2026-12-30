package com.nucleolab.client;

import com.nucleolab.expedition.DriveInput;
import com.nucleolab.ocean.*;
import com.nucleolab.physics.expedition.Traverse;
import com.nucleolab.radiation.RadiationContent;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.ocean.SeaLab.msg;

/** Echo depth, bow warning and two independent energy reserves fit the existing vehicle dock. */
final class SeaHud {
    private SeaHud(){}
    private static DriveInput sent;
    private static int age;
    static boolean drive(Minecraft mc){
        if(mc.player==null||!(mc.player.getVehicle() instanceof Icebreaker ship) || ship.getFirstPassenger()!=mc.player){
            sent=null;age=0;return false;
        }
        var opt=mc.options;
        boolean stop=mc.screen!=null||mc.isPaused()||opt.keyJump.isDown();
        int t=stop?0:Boolean.compare(opt.keyUp.isDown(),opt.keyDown.isDown());
        int r=stop?0:Boolean.compare(opt.keyLeft.isDown(),opt.keyRight.isDown());
        var cmd=new DriveInput(ship.getId(),t,r,stop||t>0&&opt.keySprint.isDown());
        if(!cmd.equals(sent)||++age>=3&&(t!=0||r!=0||ship.speed()!=0)){
            PacketDistributor.sendToServer(cmd);sent=cmd;age=0;
        }
        return true;
    }
    private record Mark(int x,int z,boolean live){}
    private static java.lang.ref.WeakReference<Icebreaker> survey=new java.lang.ref.WeakReference<>(null);
    private static final java.util.List<Mark> marks=new java.util.ArrayList<>();
    private static int sampled,x0,z0;
    /** Only draw equipment that already exists on this client. The display has
     * no access to owners, batteries, inventories or the server's chunk tickets. */
    private static boolean chart(Icebreaker ship){
        int x=ship.getBlockX(),z=ship.getBlockZ();
        if(survey.get()!=ship || ship.tickCount-sampled>=10 || x!=x0 || z!=z0){
            marks.clear();
            survey=new java.lang.ref.WeakReference<>(ship);
            sampled=ship.tickCount;x0=x;z0=z;
            for(int i=(x-16)>>4;i<=((x+16)>>4);i++)for(int j=(z-16)>>4;j<=((z+16)>>4);j++){
                var c=ship.level().getChunkSource().getChunkNow(i,j);
                if(c==null)continue;
                for(var e:c.getBlockEntities().values()){
                    if(!(e instanceof OpticalLine line)||e.isRemoved())continue;
                    var p=line.getBlockPos();
                    int dx=p.getX()-x,dz=p.getZ()-z,d=ship.getBlockY()-p.getY();
                    if(dx*dx+dz*dz>256||d<0||d>=com.nucleolab.physics.ocean.OceanModel.RANGE)continue;
                    var state=line.getBlockState();
                    if(state.is(SeaLab.BASE.get()))marks.add(new Mark(dx,dz,state.getValue(Mooring.LIVE)));
                }
            }
        }
        return !marks.isEmpty();
    }
    private static Component plot(GuiGraphics g,Icebreaker ship,int x,int y){
        g.fill(x-18,y-18,x+19,y+19,0xff031426);
        g.fill(x-16,y,x+17,y+1,0xff224552);
        g.fill(x,y-16,x+1,y+17,0xff224552);
        for(int r:new int[]{4,14}){
            for(int i=0;i<r*3;i++){
                double angle=i*2*Math.PI/(r*3);
                int a=x+(int)Math.round(r*Math.cos(angle)),b=y+(int)Math.round(r*Math.sin(angle));
                g.fill(a,b,a+1,b+1,0xff387080);
            }
        }
        int best=257;
        for(var p:marks){
            best=Math.min(best,p.x*p.x+p.z*p.z);
            g.fill(x+p.x-1,y+p.z-1,x+p.x+2,y+p.z+2,p.live?CYAN:GOLD);
        }
        double yaw=Math.toRadians(ship.getYRot());
        for(int k:new int[]{0,2,3}){
            int a=x-(int)Math.round(k*Math.sin(yaw)),b=y+(int)Math.round(k*Math.cos(yaw));
            g.fill(a,b,a+1,b+1,0xffffffff);
        }
        return msg("range",marks.size(),String.format(Locale.ROOT,"%.1f",Math.sqrt(best)));
    }
    static void draw(Minecraft mc,GuiGraphics g){
        var me=mc.player;
        if(me==null||!(me.getVehicle() instanceof Icebreaker ship)||mc.options.hideGui
                ||mc.screen!=null||mc.getDebugOverlay().showDebugScreen())return;
        boolean meter=me.isHolding(RadiationContent.GEIGER.get())||me.isHolding(RadiationContent.DOSIMETER.get());
        var box=HudLayout.vehicle(g.guiWidth(),g.guiHeight(),meter,ToastSpace.width(),ToastSpace.top());
        int x=box.x(),y=box.y(),w=box.width();
        if(w<92)return;
        ToastSpace.occupy(g.guiWidth(),box,70);
        int tone=switch(ship.state()){
            case STOP,DRY,BORDER,LOW->ALERT;
            case CUT->GOLD;
            default->CYAN;
        };
        g.fill(x,y,x+w,y+70,0xe3081b2c);
        g.fill(x,y,x+2,y+70,tone);
        var font=mc.font;
        fit(g,font,msg(me==ship.getFirstPassenger()?"captain":"observer"),x+6,y+5,54,CYAN);
        fit(g,font,msg("helm."+ship.state().ordinal()),x+61,y+5,w-66,tone);
        fit(g,font,msg("log",String.format(Locale.ROOT,"%s%.1f",ship.speed()<0?"−":"",Traverse.kph(ship.speed())),
                ship.opened(),ship.lamp()?"✦":"–"),x+6,y+16,w-12,PAPER);
        boolean display=w>=143 && ship.depth()>0 && ship.ahead()>=0
                && (me.isHolding(SeaLab.PING.get())||me.isHolding(SeaLab.LINE.get())) && chart(ship);
        int textWidth=w-(display?52:12);
        fit(g,font,ship.powerLine(),x+6,y+27,textWidth,ship.charge()<240?GOLD:GREEN);
        fit(g,font,ship.seabed(),x+6,y+38,textWidth,PAPER);
        Component forward=display?plot(g,ship,x+w-23,y+42):ship.ahead()<0?msg("ice"):msg("ahead",ship.ahead());
        fit(g,font,forward,x+6,y+49,textWidth,ship.ahead()<0?GOLD:CYAN);
        int floor=y+64, end=w-12;
        g.fill(x+6,floor,x+w-6,floor+1,0xff345364);
        if(ship.depth()>0)g.fill(x+6,floor-1,x+6+end*ship.depth()/80,floor+2,CYAN);
        if(ship.ahead()>0){
            int pos=x+6+end*ship.ahead()/80;
            g.fill(pos-1,floor-3,pos+1,floor+3,GOLD);
        }
    }
}
