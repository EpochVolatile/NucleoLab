package com.nucleolab.client;

import com.nucleolab.museum.DrillMenu;
import com.nucleolab.physics.safety.Defence;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.museum.DrillMenu.*;
import static com.nucleolab.museum.Museum.text;

/** All traces and grades come from the server. A case advances only on a deliberate choice. */
final class DefenceScreen extends AbstractContainerScreen<DrillMenu> {
    private static final int[] COLORS={CYAN,GOLD,0xffd89cff};
    private static final String[] GRADES={"–","B","A","S"};
    private final LabButton[] keys=new LabButton[10];
    DefenceScreen(DrillMenu m,Inventory inv,Component title){
        super(m,inv,title);
        imageWidth=312;
        imageHeight=224;
    }
    @Override protected void init(){
        super.init();
        for(int i=0;i<keys.length;i++){
            int index=i;
            int x=i<5?10:i<9?10+(i-5)%3*98:210;
            int y=i<5?45+i*24:i==8||i==9?195:172;
            int w=i<5?145:i==8?194:i==9?92:96;
            keys[i]=addRenderableWidget(new LabButton(leftPos+x,topPos+y,w,19,
                    i<5?text("case."+i):Component.empty(),false,b->{
                if(minecraft!=null && minecraft.gameMode!=null)
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId,index);
            }));
        }
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){}
    private void label(GuiGraphics g,Component txt,int x,int y,int w,int color){
        fit(g,font,txt,leftPos+x,topPos+y,w,color);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos,c=menu.v(CASE)-1,grade=menu.v(OUTCOME);
        boolean frozen=menu.v(PAUSED)!=0 || menu.readOnly();
        panel(g,x,y,imageWidth,imageHeight);
        label(g,title,10,7,170,CYAN);
        label(g,menu.v(REWARD)==1?text("balance",menu.v(CREDITS)):text("practice"),183,7,118,GOLD);
        for(int i=0;i<10;i++){
            keys[i].visible=i<5?c<0:c>=0 && (i==9 || grade==0);
            keys[i].active=keys[i].visible && (!frozen || i==9);
        }
        if(c<0){
            label(g,text("select"),11,29,140,PAPER);
            label(g,text("best"),163,29,40,MUTED);
            for(int i=0;i<5;i++){
                int best=menu.v(BEST+i),top=y+45+i*24;
                g.fill(x+159,top,x+183,top+19,INK);
                label(g,Component.literal(GRADES[best]),168,50+i*24,12,best==3?GOLD:best>0?GREEN:MUTED);
                keys[i].selected(best==3);
            }
            g.fill(x+189,y+26,x+302,y+161,INK);
            g.fill(x+189,y+26,x+191,y+161,CYAN);
            label(g,text("isolation"),196,33,100,GREEN);
            paragraph(g,font,text("objective"),x+196,y+49,100,55,PAPER);
            if(!frozen) {
                label(g,text("operating",menu.v(POWER)),196,109,101,CYAN);
                label(g,text("sampled",menu.v(CORE),com.nucleolab.museum.Stamp.format(menu.v(PRESSURE)/100.)),196,122,101,MUTED);
            }
            int store=menu.v(STORAGE);
            label(g,store<0?text("dry"):text("room",store),196,136,101,store>0?GOLD:MUTED);
            bar(g,x+196,y+149,97,Math.max(0,store)/100.,GOLD);
            paragraph(g,font,frozen?text("paused"):text("scoring"),x+11,y+168,290,29,frozen?ALERT:PAPER);
            label(g,text("disclaimer"),11,206,289,MUTED);
            return;
        }
        int turn=menu.v(TURN),max=Defence.CASES.get(c).limit();
        label(g,text("case."+c),11,27,142,PAPER);
        label(g,text("turn",turn,max,Defence.CASES.get(c).targetTurns()),157,27,143,MUTED);
        int ox=x+11,oy=y+57;
        g.fill(ox-1,oy-2,ox+170,oy+61,INK);
        for(int row=1;row<5;row++){
            int at=oy+60-row*12;
            g.fill(ox,at,ox+169,at+1,row==3?0xff4b5962:0xff1e3647);
        }
        for(int i=0;i<=max;i++){
            int at=ox+3+i*163/max;
            g.fill(at,oy,at+1,oy+60,i==turn?0xff486879:0xff182f40);
        }
        for(int k=0;k<3;k++){
            int color=COLORS[k],now=menu.trace(turn,k);
            label(g,text("axis."+k,now),11+57*k,43,54,color);
            int previous=0;
            for(int i=0;i<=turn;i++){
                int px=ox+3+i*163/max,py=oy+59-Math.clamp(menu.trace(i,k)*36/100,1,58);
                if(i>0)stroke(g,ox+3+(i-1)*163/max,previous,px,py,1.3,color);
                g.fill(px-1,py-1,px+2,py+2,color);
                previous=py;
            }
        }
        label(g,text("margin",menu.v(MARGIN)),189,44,112,menu.v(MARGIN)<8?ALERT:GOLD);
        label(g,text("swing",menu.v(SWING)),189,58,112,COLORS[2]);
        label(g,text("gauge."+c,menu.v(c==3?BURDEN:RESERVE)),189,72,112,CYAN);
        label(g,text("error",menu.v(ERROR)),189,86,112,PAPER);
        label(g,text(menu.v(RELEASE)==1?"release":"sealed"),189,100,112,menu.v(RELEASE)==1?ALERT:GREEN);
        label(g,text("stable",menu.v(STABLE)),189,114,112,MUTED);
        label(g,text("ratio"),11,123,168,MUTED);
        if(grade==0){
            for(int i=0;i<3;i++){
                keys[5+i].setMessage(text("move."+c+"."+i));
                keys[5+i].selected((menu.v(FLAGS)&(1<<i))!=0);
            }
            keys[8].setMessage(text("wait"));
            keys[9].setMessage(text("reset"));
            var hint=frozen?text("paused"):menu.v(STABLE)>0?text("hold"):text("hint."+c);
            paragraph(g,font,hint,x+11,y+140,290,29,frozen?ALERT:PAPER);
        }else{
            int ink=grade==3?GOLD:grade==2?GREEN:ALERT;
            g.fill(x+10,y+140,x+302,y+190,INK);
            g.fill(x+10,y+140,x+13,y+190,ink);
            g.pose().pushPose();
            g.pose().translate(x+23,y+151,0);
            g.pose().scale(3,3,1);
            g.drawString(font,GRADES[grade],0,0,ink,false);
            g.pose().popPose();
            label(g,text("finish",menu.v(STABLE)<2?text("timeout"):text("restored"),menu.v(DELTA)),56,146,237,ink);
            String tip=menu.v(RELEASE)!=0?"review.release":menu.v(STABLE)<2?"review.late":
                    grade==3?"review.s":c==4 && (menu.v(FLAGS)&1)==0?"review.salt":"review.a";
            paragraph(g,font,text(tip),x+56,y+161,236,25,PAPER);
            label(g,text("disclaimer"),11,201,191,MUTED);
            keys[9].setMessage(text("again"));
        }
    }
}
