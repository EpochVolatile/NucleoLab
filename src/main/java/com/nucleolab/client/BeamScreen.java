package com.nucleolab.client;

import com.nucleolab.physics.xfel.FreeElectronLaser;
import com.nucleolab.xfel.BeamLine;
import com.nucleolab.xfel.BeamMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import java.util.Locale;
import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.xfel.BeamMenu.*;
import static com.nucleolab.xfel.Xfel.text;
import static com.nucleolab.museum.Stamp.format;

final class BeamScreen extends AbstractContainerScreen<BeamMenu> {
    private final LabButton[] buttons=new LabButton[9];
    private static final int[][] BUTTONS={{11,117,48},{61,117,48},{113,117,46},{161,117,46},{211,117,90},
            {11,189,145},{160,189,141},{125,165,84},{212,165,89}};
    BeamScreen(BeamMenu menu,Inventory inv,Component title){
        super(menu,inv,title);imageWidth=312;imageHeight=232;
    }
    @Override protected void init(){
        super.init();
        for(int i=0;i<buttons.length;i++){
            final int key=i;
            var rect=BUTTONS[i];
            buttons[i]=addRenderableWidget(new LabButton(leftPos+rect[0],topPos+rect[1],rect[2],18,text("button."+i),false,
                    b->{if(minecraft!=null && minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,key);}));
        }
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        super.render(g,mx,my,partial);
        renderTooltip(g,mx,my);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){}
    private void title(GuiGraphics g,Component c,int x,int y,int w,int color){fit(g,font,c,leftPos+x,topPos+y,w,color);}
    private void label(GuiGraphics g,String s,int x,int y,int w,int color){title(g,Component.literal(s),x,y,w,color);}
    private void curve(GuiGraphics g,FreeElectronLaser.Spectrum line,int mx,int my){
        int x=leftPos+11,y=topPos+40;
        g.fill(x,y,x+146,y+59,INK);
        for(int q=0;q<=12;q++)g.fill(x+q*12,y,x+q*12+1,y+47,q%3==0?LINE:0xff153141);
        for(int q=0;q<4;q++)g.fill(x,y+q*15,x+145,y+q*15+1,LINE);
        int prev=45;
        for(int i=1;i<=144;i++){
            int h=45-(int)Math.round(42*line.powerAt(i/3.)/line.saturationGW());
            LabUi.line(g,x+i-1,y+prev,x+i,y+h,h<=6?GOLD:CYAN);prev=h;
        }
        int limit=(int)Math.round(60*line.gainM());
        if(limit<=144)for(int j=0;j<44;j+=4)g.fill(x+limit,y+j,x+limit+1,y+j+2,GOLD);
        if(mx>=x && mx<=x+144 && my>=y && my<y+60){
            g.fill(mx,y,mx+1,y+46,PAPER);
            double m=(mx-x)/3.;
            label(g,format(m)+" m · "+format(line.powerAt(m))+" GW",15,88,136,GOLD);
        }else label(g,"0      SASE · "+format(line.gainM())+" m       48 m",13,88,142,MUTED);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        int x=leftPos,y=topPos;
        panel(g,x,y,imageWidth,imageHeight);
        var state=BeamLine.State.values()[menu.word(0)];
        var sample=FreeElectronLaser.Sample.values()[menu.word(12)];
        var beam=FreeElectronLaser.predict(Math.max(100,menu.word(1)),Math.max(10,menu.word(2)));
        int flags=menu.word(13),step=menu.wide(4),duration=menu.wide(6);
        boolean auto=(flags&2)!=0,running=(flags&1)!=0;
        boolean fault=state==BeamLine.State.MISSING || state==BeamLine.State.WAITING;
        boolean ok=beam.saturated()&&sample.accepts(beam);
        title(g,title,10,7,175,CYAN);
        title(g,text("cycles",menu.word(21)),191,7,110,GOLD);
        title(g,text("sample."+sample.ordinal()),11,26,139,PAPER);
        title(g,text("window",sample.minKeV,sample.maxKeV,sample.maxFs),161,26,140,ok?GREEN:GOLD);
        curve(g,beam,mx,my);
        title(g,text(menu.word(3)<FreeElectronLaser.COLD_TICKS?"design":"online",format(FreeElectronLaser.kelvin(menu.word(3)))),164,40,136,MUTED);
        label(g,"K "+format(beam.k())+"    "+beam.fs()+" fs",164,52,136,PAPER);
        label(g,format(beam.pm())+" pm   "+format(beam.keV())+" keV",164,64,136,CYAN);
        label(g,format(beam.peakGW())+" GW   "+format(beam.fraction()*100)+"%",164,76,136,beam.saturated()?GREEN:ALERT);
        title(g,text("flux",String.format(Locale.ROOT,"%.2e",beam.photons())),164,88,136,PAPER);
        title(g,text("brightness",String.format(Locale.ROOT,"%.2e",beam.brightness())),11,103,290,MUTED);
        for(int i=0;i<buttons.length;i++)buttons[i].active=!menu.readOnly() && (i>=START || !running && step==0 && !auto);
        buttons[START].setMessage(text(running?"pause":(flags&4)!=0?"restart":"button.5"));
        buttons[REPEAT].setMessage(text(auto?"loop":"button.6"));
        buttons[REPEAT].selected(auto);
        title(g,BeamLine.describe(state),11,140,145,fault||!ok||state==BeamLine.State.POWER?ALERT:GREEN);
        label(g,menu.wide(8)+" / "+menu.wide(10)+" FE",162,140,138,PAPER);
        double progress=state==BeamLine.State.COOLING?(double)menu.word(3)/FreeElectronLaser.COLD_TICKS:
                state==BeamLine.State.COMPLETE?1:duration==0?0:(double)step/duration;
        bar(g,x+11,y+154,290,progress,state==BeamLine.State.COOLING?GOLD:CYAN);
        label(g,">",59,170,10,GOLD);
        for(var slot:menu.slots)g.renderOutline(x+slot.x-2,y+slot.y-2,20,20,slot.index<2?LINE:0xff32848b);
        if(fault){
            String loc=new BlockPos(menu.wide(14),menu.word(16),menu.wide(17)).toShortString();
            title(g,state==BeamLine.State.WAITING?text("asleep",loc):
                    text("need",BuiltInRegistries.BLOCK.byId(menu.wide(19)).getName(),loc),11,215,290,GOLD);
        }else title(g,text(menu.readOnly()?"visitor.hint":state==BeamLine.State.COMPLETE?"finished":step>0?"time":"hint",
                step,duration),11,215,290,MUTED);
    }
}
