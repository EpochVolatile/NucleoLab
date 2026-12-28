package com.nucleolab.client;

import com.nucleolab.climate.ClimateMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.climate.School.text;

public final class ClimateScreen extends AbstractContainerScreen<ClimateMenu>{
    private static final int[] COLORS={GREEN,GOLD,0xffff9955,ALERT};
    public ClimateScreen(ClimateMenu menu,Inventory inv,Component title){
        super(menu,inv,title);imageWidth=308;imageHeight=202;
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    @Override protected void renderBg(GuiGraphics g,float delta,int mx,int my){
        int x=leftPos,y=topPos,s=menu.at(4),tone=COLORS[s];
        panel(g,x,y,308,202);
        fit(g,font,title,x+12,y+11,182,PAPER);
        fit(g,font,text("stage"+s),x+207,y+11,91,tone);
        g.fill(x+12,y+27,x+296,y+28,0xff486276);
        for(int k=0;k<3;k++){
            int left=x+12+96*k;
            g.fill(left,y+36,left+91,y+76,0xff112a39);
            fit(g,font,text("metric"+k),left+6,y+42,79,MUTED);
            String v=switch(k){case 0->menu.at(0)/10.+" ppm";case 1->"+"+menu.at(1)/100.+" °C";default->""+menu.at(2);};
            fit(g,font,Component.literal(v),left+6,y+59,79,k==2?CYAN:tone);
        }
        int[] edges={315,380,450,550,900};
        for(int k=0;k<4;k++){
            int left=x+13+71*k;
            g.fill(left,y+87,left+69,y+93,COLORS[k]);
            fit(g,font,Component.literal(""+edges[k]),left,y+97,60,MUTED);
        }
        int needle=x+13+71*s+(int)(68*(menu.at(0)/10.-edges[s])/(edges[s+1]-edges[s]));
        g.fill(needle-1,y+84,needle+2,y+96,PAPER);
        fit(g,font,menu.at(3)<0?text("idle"):text("mix",menu.at(3),100-menu.at(3)),x+13,y+116,280,PAPER);
        if(menu.at(3)>=0 && menu.at(3)<=100){
            g.fill(x+13,y+130,x+295,y+136,0xffb8845f);
            g.fill(x+13,y+130,x+13+282*menu.at(3)/100,y+136,CYAN);
        }
        fit(g,font,text("action"+menu.at(5)),x+13,y+146,280,menu.at(5)==1?GREEN:GOLD);
        paragraph(g,font,text("clue"+s),x+13,y+163,280,32,PAPER);
    }
}
