package com.nucleolab.client;

import com.nucleolab.museum.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.museum.ExhibitMenu.*;
import static com.nucleolab.museum.Museum.text;

final class ExhibitScreen extends AbstractContainerScreen<ExhibitMenu> {
    private int page;
    private LabButton previous,next,left,right;
    private final boolean creative;
    ExhibitScreen(ExhibitMenu menu,Inventory inv,Component title){
        super(menu,inv,title);imageWidth=310;imageHeight=214;creative=inv.player.isCreative();
    }
    private void send(int id){
        if(minecraft!=null && minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);
    }
    private int count(){return menu.page.items().size();}
    private void slide(int offset){if(count()>1)page=Math.floorMod(page+offset,count());}
    @Override protected void init(){
        super.init();
        previous=addRenderableWidget(new LabButton(leftPos+11,topPos+144,32,18,Component.literal("<"),false,b->slide(-1)));
        next=addRenderableWidget(new LabButton(leftPos+53,topPos+144,32,18,Component.literal(">"),false,b->slide(1)));
        left=addRenderableWidget(new LabButton(leftPos+10,topPos+184,143,20,text(menu.page.mounted()?"take":"print"),
                false,b->send(menu.page.mounted()?TAKE:GLASS+page)));
        right=addRenderableWidget(new LabButton(leftPos+157,topPos+184,143,20,
                menu.page.mounted()?text(menu.page.outgoing()?"cancel":"release.item"):text("grant",PRICE),
                false,b->send(menu.page.mounted()?RELEASE:GRANT+page)));
        if(menu.page.watch()!=null){
            addRenderableWidget(new LabButton(leftPos+10,topPos+144,76,18,text("replay.sky"),false,b->{
                onClose();
                minecraft.setScreen(new SkyChartScreen(menu.page.watch()));
            }));
        }
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(count()>1 && (key==263 || key==262)){slide(key==262?1:-1);return true;}
        return super.keyPressed(key,scan,mods);
    }
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(count()>1 && dy!=0){slide(dy<0?1:-1);return true;}
        return super.mouseScrolled(x,y,dx,dy);
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        var card=menu.page;
        boolean edit=card.curator() && !menu.readOnly();
        int n=count();
        panel(g,x,y,imageWidth,imageHeight);
        previous.visible=next.visible=n>1;
        left.visible=right.visible=edit && (card.mounted() || n>0 && card.copying());
        left.active=card.mounted() || creative || card.plates()>0;
        right.active=card.mounted() || !creative && card.credits()>=PRICE;
        fit(g,font,title,x+10,y+7,167,PAPER);
        fit(g,font,text(card.mounted()?"exhibit":"collection"),x+182,y+7,117,GOLD);
        if(n==0){
            fit(g,font,text("empty"),x+14,y+37,275,CYAN);
            paragraph(g,font,text(edit?"start":"visitor"),x+14,y+60,281,72,PAPER);
            paragraph(g,font,text("protect"),x+14,y+134,280,42,MUTED);
            return;
        }
        var entry=card.items().get(page);
        var kind=entry.piece();
        int tint=0xff000000|kind.color;
        g.fill(x+10,y+28,x+86,y+137,INK);
        g.fill(x+10,y+28,x+86,y+30,tint);
        for(int i=0;i<8;i++){
            int r=26+(int)(i%2*3);
            double a=i*Math.PI/4;
            int dx=x+48+(int)(Math.cos(a)*r),dy=y+72+(int)(Math.sin(a)*r);
            g.fill(dx-1,dy-1,dx+1,dy+1,tint);
        }
        g.pose().pushPose();
        g.pose().translate(x+28,y+52,0);
        g.pose().scale(2.5f,2.5f,1);
        g.renderItem(card.watch()==null?entry.item():com.nucleolab.orbital.Orbit.CHART.toStack(),0,0);
        g.pose().popPose();
        String mark=kind.particle()?com.nucleolab.physics.collider.StandardModelParticle.valueOf(kind.name()).symbol:
                String.format(java.util.Locale.ROOT,"%02d",kind.ordinal()+1);
        g.drawCenteredString(font,mark,x+48,y+109,tint);
        g.drawCenteredString(font,(page+1)+" / "+n,x+48,y+123,MUTED);
        fit(g,font,entry.title(),x+95,y+30,205,tint);
        fit(g,font,entry.credit(),x+95,y+46,205,PAPER);
        g.fill(x+95,y+60,x+299,y+61,LINE);
        fit(g,font,entry.values(),x+95,y+69,204,GOLD);
        paragraph(g,font,text("story."+kind.id()),x+95,y+89,204,45,PAPER);
        paragraph(g,font,text("find."+kind.id()),x+95,y+138,204,25,MUTED);
        var status=!edit?text("visitor"):card.mounted()?text(card.outgoing()?"outgoing":"manual"):
                !card.copying()?text("archive.off"):text("stock",card.plates(),card.credits());
        fit(g,font,status,x+11,y+169,287,card.outgoing()?GOLD:CYAN);
        if(!left.visible)fit(g,font,text(kind==Piece.HONOUR?"disclaimer":"note"),x+11,y+191,286,MUTED);
    }
}
