package com.nucleolab.client;

import com.nucleolab.expedition.*;
import com.nucleolab.physics.expedition.FieldPower;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.expedition.Expedition.say;

public final class OutpostScreen extends AbstractContainerScreen<OutpostMenu> {
    private final LabButton[] buttons=new LabButton[5];
    public OutpostScreen(OutpostMenu menu, Inventory inv, Component title) {
        super(menu,inv,title);
        imageWidth=312;
        imageHeight=218;
    }
    @Override protected void init() {
        super.init();
        for (int i=0;i<buttons.length;i++) {
            int k=i;
            int w=i<2?148:98;
            buttons[i]=addRenderableWidget(new LabButton(leftPos+10+(i<2?i:i-2)*w,
                    topPos+(i<2?170:191),w-(i<2?4:2),18,Component.empty(),false,b->send(k)));
        }
    }
    private void send(int i) {
        int id=i==0?1-menu.v(5):i==1?3-menu.v(6):i+2;
        if (minecraft!=null && minecraft.gameMode!=null)
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);
    }
    private static String duration(long ticks) {
        return ticks<FieldPower.DAY?ticks/20+" s":String.format(Locale.ROOT,"%.2f d",ticks/(double)FieldPower.DAY);
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y) {}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my) {
        int x=leftPos,y=topPos,stored=menu.v(0);
        boolean active=menu.v(4)>0, drawer=menu.v(1)>0, loaded=menu.v(21)==3;
        panel(g,x,y,imageWidth,imageHeight);
        fit(g,font,title,x+10,y+7,137,PAPER);
        fit(g,font,say(active?"on":"off",duration(menu.wide(11))),x+151,y+7,151,active?GREEN:ALERT);
        g.fill(x+10,y+23,x+302,y+66,INK);
        fit(g,font,drawer?say("drawer",stored):say("noDrawer"),x+15,y+28,135,CYAN);
        fit(g,font,ExpeditionHud.rate(menu.v(2),menu.v(3)),x+157,y+28,140,GOLD);
        bar(g,x+15,y+41,281,stored/(double)FieldPower.CAPACITY,CYAN);
        if (drawer && menu.v(6)==1) g.fill(x+85,y+39,x+86,y+50,GOLD);
        int remaining=menu.pair(19);
        String time=remaining==FieldPower.HORIZON?"100+ d":duration(remaining);
        fit(g,font,say("solo",time),x+15,y+53,138,PAPER);
        fit(g,font,say("total",duration(menu.wide(7))),x+157,y+53,140,PAPER);
        fit(g,font,say("sent",menu.wide(15)),x+11,y+71,144,MUTED);
        fit(g,font,say("account"),x+158,y+71,142,GOLD);
        g.fill(x+10,y+84,x+302,y+142,INK);
        if (loaded) {
            fit(g,font,say(menu.v(43)==1?"local":"away"),x+16,y+88,165,MUTED);
            fit(g,font,say("dose"),x+184,y+88,111,MUTED);
            double max=1e-12;
            for (int i=0;i<3;i++) max=Math.max(max,Float.intBitsToFloat(menu.pair(27+i*7)));
            for (int i=0;i<3;i++) {
                int k=22+i*7,top=y+102+i*13;
                var point=Component.literal((char)('A'+i)+"   "+menu.pair(k)+"   "+menu.v(k+2)+"   "+menu.pair(k+3));
                double value=Float.intBitsToFloat(menu.pair(k+5));
                fit(g,font,point,x+16,top,142,PAPER);
                bar(g,x+161,top+1,70,value/max,i==1?GOLD:CYAN);
                fit(g,font,Component.literal(FieldSlate.format(value)),x+238,top,58,PAPER);
            }
        } else {
            fit(g,font,say("idle"),x+16,y+91,278,CYAN);
            paragraph(g,font,say("instructions"),x+16,y+105,278,33,PAPER);
        }
        paragraph(g,font,say(!active?"restore":loaded?"include":menu.v(5)==1?"isolated":"tips"),
                x+11,y+146,289,22,MUTED);
        buttons[0].setMessage(say("hold."+menu.v(5)));
        buttons[1].setMessage(say("reserve."+menu.v(6)));
        for (int i=2;i<5;i++) buttons[i].setMessage(say("take."+i));
        buttons[2].active=drawer;
        buttons[3].active=menu.v(2)!=0;
        buttons[4].active=loaded;
    }
}
