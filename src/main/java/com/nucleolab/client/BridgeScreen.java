package com.nucleolab.client;

import com.nucleolab.orbital.*;
import com.nucleolab.physics.orbital.*;
import com.nucleolab.physics.orbital.SkySurvey.Watch;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.museum.Stamp.format;
import static com.nucleolab.orbital.BridgeMenu.*;
import static com.nucleolab.orbital.Orbit.text;

final class BridgeScreen extends AbstractContainerScreen<BridgeMenu> {
    private final LabButton[] tabs=new LabButton[3], actions=new LabButton[4], trays=new LabButton[4];
    private final int[] keys={POWER,START,AUTO,TRAIN};
    private int page,guide;
    private Helm.State previous;
    BridgeScreen(BridgeMenu m,Inventory inv,Component title){
        super(m,inv,title);
        imageWidth=316;imageHeight=231;
    }
    private void press(int id){
        if(minecraft!=null && minecraft.gameMode!=null && !menu.readOnly())
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);
    }
    @Override protected void init(){
        super.init();
        for(int i=0;i<3;i++){
            final int key=i;
            tabs[i]=addRenderableWidget(new LabButton(leftPos+10+i*99,topPos+23,97,17,text("page."+i),false,b->{
                if(key==2 && page==2)guide=(guide+1)%4;
                page=key;
            }));
        }
        for(int i=0;i<4;i++){
            final int key=i;
            actions[i]=addRenderableWidget(new LabButton(leftPos+10+i*74,topPos+119,73,18,text("command."+keys[i]),false,
                    b->press(keys[key])));
            trays[i]=addRenderableWidget(new LabButton(leftPos+114+48*i,topPos+175,47,18,text("command."+(TAKE+i)),false,
                    b->press(TAKE+key)));
        }
    }
    @Override public void render(GuiGraphics g,int mx,int my,float sub){
        super.render(g,mx,my,sub);
        renderTooltip(g,mx,my);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){}
    private void say(GuiGraphics g,Component c,int x,int y,int w,int colour){fit(g,font,c,leftPos+x,topPos+y,w,colour);}
    private void ink(GuiGraphics g,String s,int x,int y,int w,int colour){say(g,Component.literal(s),x,y,w,colour);}
    private int m(int i){return menu.word(i);}
    private void plant(GuiGraphics g){
        int x=leftPos+10,y=topPos+44,center=x+61;
        g.fill(x,y,x+124,y+71,INK);
        for(int i=0;i<31;i++){
            int a=x+3+(i*29)%116,b=y+4+(i*11)%64;
            g.fill(a,b,a+1,b+1,LINE);
        }
        int metal=m(10)==HeatLoop.FACES?CYAN:ALERT;
        g.fill(center-2,y+8,center+3,y+67,PAPER);
        g.fill(center-5,y+7,center+6,y+18,GOLD);
        for(int sign:new int[]{-1,1}){
            for(int i=0;i<4;i++){
                int a=center+sign*(14+12*i);
                g.fill(a-5,y+4,a+6,y+21,0xff245274);
                g.renderOutline(a-5,y+4,11,17,metal);
                g.fill(a,y+4,a+1,y+21,metal);
            }
            g.fill(center-55,y+12,center+56,y+13,PAPER);
            if(m(8)<80 && (m(1)&32)!=0)g.fill(center+sign*3,y,center+sign*3+2,y+7,CYAN);
        }
        g.fill(center-22,y+43,center+23,y+46,PAPER);
        for(int i=0;i<92;i++){
            double t=i*Math.PI/46;
            int a=center+(int)(FlightPlan.RING*Math.cos(t)),b=y+44+(int)(FlightPlan.RING*Math.sin(t));
            g.fill(a-1,b-1,a+2,b+2,i%23==0?GOLD:CYAN);
        }
        double phase=m(8)*Math.PI/300;
        int a=center+(int)(FlightPlan.RING*Math.cos(phase)),b=y+44+(int)(FlightPlan.RING*Math.sin(phase));
        g.fill(a-2,b-2,a+3,b+3,GOLD);
        g.fill(center-8,y+36,center+9,y+53,0xff24759b);
        g.renderOutline(center-8,y+36,17,17,PAPER);
        g.fill(center-2,y+42,center+3,y+47,(m(1)&32)!=0?GREEN:GOLD);
        say(g,text("thermal",format(m(9)/10.),m(10)),141,46,164,metal);
        say(g,text("plant",m(12),m(13)),141,58,164,PAPER);
        say(g,text("watts",m(14),m(15)),141,70,164,PAPER);
        say(g,text("air",m(11)),141,82,164,MUTED);
        say(g,text("phase."+StationKeeping.phase(m(8)).ordinal(),m(8)),141,94,164,GOLD);
        say(g,text("impulse",format(StationKeeping.manoeuvreMS(Integer.toUnsignedLong(menu.wide(40)))*1e6)),141,106,164,CYAN);
    }
    private void research(GuiGraphics g){
        if(m(20)==Mission.WATCH.ordinal() && menu.wide(21)>0){
            var w=new Watch(menu.wide(27),m(16)==HeatLoop.Site.DEEP.ordinal());
            say(g,text("choose"),11,46,296,GOLD);
            for(int i=0;i<4;i++){
                var t=w.track(i);
                String name=(char)('A'+i)+"   "+(t.rigidityGV()>0?"+":"")+(int)t.rigidityGV()+" GV";
                ink(g,name,12,60+14*i,82,CYAN);
                say(g,text(t.incoming()?"down":"up"),101,60+14*i,61,PAPER);
                say(g,text(t.shower() && t.transition()?"lepton":"hadron"),165,60+14*i,139,PAPER);
            }
        }else{
            for(int i=0;i<5;i++){
                var y=45+i*12;
                say(g,text("feed."+i),11,y,184,i==m(20)?GREEN:PAPER);
                say(g,text("result."+i),198,y,108,i==m(20)?GREEN:CYAN);
            }
            say(g,text("quiet",format(FlightCrystal.defects(StationKeeping.phase(m(8)),m(20)==4))),11,106,296,GOLD);
        }
    }
    private void handbook(GuiGraphics g){
        for(int i=0;i<6;i++)say(g,text("guide."+guide+"."+i),11,46+i*12,294,i==0?GOLD:i==5?CYAN:PAPER);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        panel(g,x,y,imageWidth,imageHeight);
        var state=Helm.State.values()[m(0)];
        boolean choice=state==Helm.State.CHOOSE,active=(m(1)&1)!=0,job=(m(1)&2)!=0,auto=(m(1)&4)!=0;
        boolean drill=(m(1)&16)!=0,trip=m(17)!=0;
        if(state!=previous){
            if(choice)page=1;
            if(trip)page=0;
            previous=state;
        }
        for(int i=0;i<3;i++)tabs[i].selected(i==page);
        tabs[2].setMessage(text("page.2",guide+1));
        say(g,title,11,7,166,CYAN);
        say(g,menu.readOnly()?text("visitor"):text("site."+m(16)),181,7,124,GOLD);
        if(page==0)plant(g);
        else if(page==1)research(g);
        else handbook(g);
        for(int i=0;i<4;i++){
            int id=choice?TRACK+i:drill?SHED+i:i==3?(trip?RESET:TRAIN):i;
            keys[i]=id;
            var cmd=text("command."+id);
            if(id==POWER && active)cmd=text("off");
            if(id==START && job)cmd=text("pause");
            if(id==AUTO && auto)cmd=text("repeat");
            actions[i].setMessage(cmd);
            actions[i].active=!menu.readOnly() && (!trip || drill || i==3 || i==0 && active);
            actions[i].selected(drill?new Recovery(Recovery.Cause.values()[m(17)],true,m(18),m(19)).recommended().ordinal()==i:
                    !choice && (i==0&&active||i==2&&auto));
            trays[i].active=!menu.readOnly();
        }
        say(g,drill?text("case."+m(17)):Helm.describe(state),11,143,189,trip?ALERT:active?GREEN:GOLD);
        int step=menu.wide(21),total=menu.wide(23);
        ink(g,drill?m(18)+" / 4   ·   "+m(19)+" ×":step+" / "+total+" t",202,143,102,MUTED);
        bar(g,x+10,y+155,295,drill?m(18)/4.:total==0?0:(double)step/total,trip?GOLD:CYAN);
        say(g,(m(1)&8)!=0?text("pack",m(2),m(3)):text("noPack"),11,163,161,CYAN);
        say(g,text("stocks",m(37),m(38),menu.wide(6)/1000),175,163,130,PAPER);
        for(var slot:menu.slots)g.renderOutline(x+slot.x-2,y+slot.y-2,20,20,slot.index<2?LINE:0xff3c9595);
        ink(g,">",59,180,10,GOLD);
        say(g,text("account",menu.wide(4),menu.wide(25),m(36)),11,198,294,MUTED);
        Component hint;
        if(m(42)!=0){
            var point=new BlockPos(menu.wide(29),m(31),menu.wide(32));
            hint=state==Helm.State.SLEEP?text("sleep",point.toShortString()):
                    Helm.instruction(BuiltInRegistries.BLOCK.byId(menu.wide(34)),point,m(44));
        }else if(drill)hint=text("action."+new Recovery(Recovery.Cause.values()[m(17)],true,m(18),m(19)).recommended().ordinal());
        else if(menu.readOnly())hint=text("visitorHint");
        else if(trip)hint=text("repair");
        else if(choice)hint=text("check");
        else if(m(39)!=0)hint=text("drills",m(43),m(39)==1?"S":m(39)==2?"A":"B");
        else hint=text("hint");
        say(g,hint,11,214,294,trip?GOLD:PAPER);
    }
}
