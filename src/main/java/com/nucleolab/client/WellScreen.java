package com.nucleolab.client;

import com.nucleolab.field.LogMenu;
import com.nucleolab.physics.field.FieldPhysics.Layer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.field.Field.msg;

public final class WellScreen extends AbstractContainerScreen<LogMenu> {
    private static final int[] INK={0xff374b59,0xffffcd64,0xfff49c72,0xffa5f7cd,0xffce99ff,0xfff6e4c2,
        0xffa4b6d9,0xff978986,0xff53c7ff,0xffff6e52,0xfff68dba};
    public WellScreen(LogMenu m,Inventory i,Component t){super(m,i,t);imageWidth=304;imageHeight=210;}
    private int offset;
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){
        offset=Math.clamp(offset-(int)Math.signum(vertical)*12,0,Math.max(0,menu.top()-menu.bottom()+1-148));
        return true;
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    @Override protected void renderBg(GuiGraphics g,float tick,int mx,int my){
        int x=leftPos,y=topPos,n=Math.clamp(menu.top()-menu.bottom()+1,1,148);
        int top=menu.top()-offset;
        panel(g,x,y,304,210);
        fit(g,font,title,x+12,y+10,180,PAPER);
        fit(g,font,msg("signal"),x+194,y+10,102,CYAN);
        if(menu.top()-menu.bottom()>=148)g.drawString(font,"↕ "+top+" … "+(top-n+1),x+110,y+10,CYAN,false);
        int row=Math.clamp((my-y-31)*n/148,0,n-1);
        for(int i=0;i<n;i++){
            int height=top-i,a=y+31+i*148/n;
            Layer l=menu.layer(height);
            if(i%Math.max(1,Math.ceilDiv(n,9))==0)g.drawString(font,""+height,x+9,a,MUTED,false);
            if(l!=Layer.ROCK || n<=148)g.fill(x+40,a,x+47+l.response,Math.max(a+1,y+31+(i+1)*148/n),INK[l.ordinal()]);
        }
        for(int i=1;i<INK.length;i++){
            int a=y+19+i*15;
            g.fill(x+171,a,x+178,a+7,INK[i]);
            fit(g,font,msg("layer"+i),x+184,a,111,PAPER);
        }
        int a=y+31+row*148/n;
        g.fill(x+35,a,x+158,a+1,PAPER);
        var picked=menu.layer(top-row);
        fit(g,font,Component.literal("Y "+(top-row)+"   ").append(msg("layer"+picked.ordinal()))
            .append("   /   "+picked.response+" %"),x+12,y+190,280,GOLD);
    }
}
