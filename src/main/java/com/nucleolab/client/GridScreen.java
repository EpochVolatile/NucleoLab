package com.nucleolab.client;

import com.nucleolab.grid.*;
import com.nucleolab.physics.climate.Dispatch;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.grid.Grid.say;

public final class GridScreen extends AbstractContainerScreen<GridMenu> {
    private final LabButton[] controls=new LabButton[4];
    public GridScreen(GridMenu menu, Inventory inv, Component title) {
        super(menu,inv,title);
        imageWidth=312;
        imageHeight=218;
    }
    @Override protected void init() {
        super.init();
        for (int i=0;i<4;i++) {
            int index=i;
            controls[i]=addRenderableWidget(new LabButton(leftPos+10+(i%2)*148,topPos+170+(i/2)*21,144,18,
                    Component.empty(),false,b->send(index)));
        }
    }
    private void send(int index) {
        int id=switch(index) {
            case 0 -> 1-menu.v(6);
            case 1 -> 4+(menu.v(5)/25+1)%4;
            case 2 -> 3-menu.v(7);
            default -> 9-menu.v(8);
        };
        if (minecraft!=null && minecraft.gameMode!=null)
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y) {}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my) {
        int x=leftPos,y=topPos;
        int st=menu.v(0), cap=menu.v(1)*Dispatch.STORAGE;
        boolean backup=menu.v(6)>0 || menu.v(9)>0;
        boolean limited=backup && st==3 && menu.v(13)==menu.v(10) && menu.v(1)>0 && menu.stored()>0;
        int tone=limited?GOLD:st>=3?ALERT:st==1?GREEN:st==2?GOLD:MUTED;
        panel(g,x,y,imageWidth,imageHeight);
        fit(g,font,title,x+10,y+7,142,PAPER);
        fit(g,font,say("state."+(limited?8:st)),x+158,y+7,143,tone);
        g.fill(x+10,y+24,x+302,y+67,INK);
        fit(g,font,cap==0?say("no.pack"):say("pack",menu.stored(),cap),x+15,y+29,158,CYAN);
        fit(g,font,menu.v(21)<0?say("unknown"):say("eta",menu.v(21)),x+176,y+29,120,GOLD);
        bar(g,x+15,y+42,281,cap==0?0:(double)menu.stored()/cap,CYAN);
        if (cap>0 && menu.v(5)>0) {
            int marker=x+15+281*menu.v(5)/100;
            g.fill(marker,y+40,marker+1,y+51,0xFFFFCB63);
        }
        fit(g,font,say("delta",menu.v(16),menu.v(17)),x+15,y+54,151,PAPER);
        fit(g,font,say("input",menu.v(18),menu.v(4)),x+171,y+54,125,MUTED);
        fit(g,font,say("lanes"),x+11,y+72,191,MUTED);
        fit(g,font,say("size",menu.v(19),menu.v(20)),x+204,y+72,98,CYAN);
        for (int k=0;k<3;k++) {
            int left=x+10+98*k;
            int paid=menu.v(13+k), want=menu.v(10+k);
            int color=k==0?0xFFFF8B7B:k==1?0xFF84C8FF:GOLD;
            g.fill(left,y+84,left+96,y+119,INK);
            g.fill(left,y+84,left+2,y+119,color);
            fit(g,font,say("lane."+k),left+6,y+88,86,color);
            fit(g,font,Component.literal(paid+" / "+want),left+6,y+100,86,paid<want?ALERT:PAPER);
            bar(g,left+6,y+111,84,want>0?(double)paid/want:0,color);
        }
        fit(g,font,say("total",menu.total(22)),x+11,y+124,144,PAPER);
        fit(g,font,say("loss",menu.total(26)),x+160,y+124,141,MUTED);
        int hint=st==7 ? 9 : st>=4 ? st : menu.v(9)>0 ? 7 : limited ? 10 :
                st==3 ? 3 : backup ? 10 : menu.v(8)>0 ? 8 : st;
        paragraph(g,font,say("help."+hint),x+11,y+138,289,29,PAPER);
        controls[0].setMessage(say("island."+menu.v(6)));
        controls[1].setMessage(say("reserve",menu.v(5)));
        controls[2].setMessage(say("charging."+menu.v(7)));
        controls[3].setMessage(say("mode."+menu.v(8)));
    }
}
