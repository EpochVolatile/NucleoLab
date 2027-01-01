package com.nucleolab.client;

import com.nucleolab.LabClientConfig;
import com.nucleolab.orbital.StarChart;
import com.nucleolab.physics.orbital.SkySurvey;
import com.nucleolab.physics.orbital.SkySurvey.Watch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.museum.Stamp.format;
import static com.nucleolab.orbital.Orbit.text;

/** Equal-area Hammer map. Coordinates increase to the left as on a sky atlas.
 * The light curve and independent charged track come from a held or exhibited original. */
@EventBusSubscriber(modid="nucleolab",value=Dist.CLIENT)
public final class SkyChartScreen extends Screen {
    private final Watch watch;
    private final int[] soft=new int[64],hard=new int[64];
    private int x,y,slice,age,peak;
    private boolean play=LabClientConfig.MOTION.getAsBoolean();
    private LabButton pause;
    private boolean heads,dragging;
    SkyChartScreen(Watch watch){
        super(text("atlas"));
        this.watch=watch;
        for(int i=0;i<SkySurvey.BINS;i++){
            soft[i]=watch.count(i,false);hard[i]=watch.count(i,true);
            peak=Math.max(peak,soft[i]+hard[i]);
        }
        slice=(int)(watch.timeAt(.5)/watch.binSeconds());
    }
    @SubscribeEvent public static void open(StarChart.Open event){Minecraft.getInstance().setScreen(new SkyChartScreen(event.watch));}
    @Override public boolean isPauseScreen(){return false;}
    @Override protected void init(){
        x=(width-316)/2;y=(height-226)/2;
        addRenderableWidget(new LabButton(x+10,y+198,33,18,Component.literal("<"),false,b->step(-1)));
        pause=addRenderableWidget(new LabButton(x+46,y+198,66,18,text(play?"pause":"play"),false,b->toggle()));
        addRenderableWidget(new LabButton(x+115,y+198,33,18,Component.literal(">"),false,b->step(1)));
        addRenderableWidget(new LabButton(x+232,y+198,74,18,text("leave"),false,b->onClose()));
        addRenderableWidget(new LabButton(x+151,y+198,78,18,text(heads?"map":"heads"),false,b->{
            heads=!heads;b.setMessage(text(heads?"map":"heads"));
        }));
    }
    private void toggle(){play=!play;pause.setMessage(text(play?"pause":"play"));}
    private void step(int d){if(play)toggle();slice=Math.floorMod(slice+d,64);}
    @Override public void tick(){if(play && ++age%2==0)slice=(slice+1)%64;}
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(key==262 || key==263){step(key==262?1:-1);return true;}
        if(key==32){toggle();return true;}
        return super.keyPressed(key,scan,mods);
    }
    private boolean inBins(double mx,double my){
        return mx>=x+170 && mx<x+298 && my>=y+40 && my<y+102;
    }
    private void scrub(double mx){
        if(play)toggle();
        slice=Math.clamp((int)(mx-x-170)/2,0,SkySurvey.BINS-1);
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(button==0 && inBins(mx,my)){dragging=true;scrub(mx);return true;}
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean mouseDragged(double mx,double my,int button,double dx,double dy){
        if(dragging && button==0){scrub(mx);return true;}
        return super.mouseDragged(mx,my,button,dx,dy);
    }
    @Override public boolean mouseReleased(double mx,double my,int button){
        if(button==0 && dragging){dragging=false;return true;}
        return super.mouseReleased(mx,my,button);
    }
    private int[] point(double ra,double dec){
        double h=Math.toRadians((180-ra)/2),phi=Math.toRadians(dec),c=Math.cos(phi);
        double q=Math.sqrt(1+c*Math.cos(h));
        return new int[]{x+81+(int)Math.round(66*c*Math.sin(h)/q),y+78-(int)Math.round(33*Math.sin(phi)/q)};
    }
    private void grid(GuiGraphics g,boolean lat,double k){
        int[] last=null;
        for(int i=0;i<=36;i++){
            int[] p=lat?point(10*i,k):point(k,5*i-90);
            if(last!=null)line(g,p[0],p[1],last[0],last[1],lat && k==0?LINE:0xff1b394b);
            last=p;
        }
    }
    private void label(GuiGraphics g,Component text,int a,int b,int width,int c){fit(g,font,text,x+a,y+b,width,c);}
    private void readings(GuiGraphics g){
        for(int i=0;i<SkySurvey.CHANNELS;i++){
            int v=watch.head(i),u=44+i*12,tint=i%2==0?CYAN:GOLD;
            label(g,Component.literal((i%2==0?"+":"−")+"XYZ".charAt(i/2)),15,u,20,tint);
            g.fill(x+36,y+u+1,x+121,y+u+6,LINE);
            g.fill(x+36,y+u+1,x+36+v*85/500,y+u+6,tint);
            label(g,Component.literal(""+v),126,u,26,PAPER);
        }
    }
    private void map(GuiGraphics g,int bin){
        g.fill(x+10,y+40,x+153,y+116,0xff071427);
        if(heads)readings(g);else sky(g,bin);
        var d=watch.point();
        label(g,Component.literal("RA "+format(d.raDeg())+"° · DEC "+format(d.decDeg())+"°"),10,121,146,CYAN);
    }
    private void sky(GuiGraphics g,int bin){
        for(int k=-60;k<=60;k+=30)grid(g,true,k);
        for(int k=0;k<=360;k+=60)grid(g,false,k);
        for(int i=0;i<72;i++){
            var p=point(i*137%360,(i*i*19+i*13)%141-70);
            g.fill(p[0],p[1],p[0]+1,p[1]+1,MUTED);
        }
        var d=watch.point();
        var p=point(d.raDeg(),d.decDeg());
        int r=2+(hard[bin]+soft[bin])*5/peak;
        g.renderOutline(p[0]-r,p[1]-r,2*r+1,2*r+1,GOLD);
        g.fill(p[0]-1,p[1]-1,p[0]+2,p[1]+2,PAPER);
    }
    private void light(GuiGraphics g,int n){
        int a=x+170,b=y+40;
        g.fill(x+161,b,x+306,b+76,INK);
        for(int i=0;i<64;i++){
            int x0=a+i*2,y0=b+62-soft[i]*59/peak;
            g.fill(x0,y0,x0+2,b+62,CYAN);
            g.fill(x0,y0-hard[i]*59/peak,x0+2,y0,GOLD);
        }
        for(double q:new double[]{.05,.95}){
            int u=a+(int)(2*watch.timeAt(q)/watch.binSeconds());
            for(int i=1;i<62;i+=4)g.fill(u,b+i,u+1,b+i+2,MUTED);
        }
        g.fill(a+n*2,b+1,a+n*2+1,b+62,PAPER);
        label(g,Component.literal((int)Math.round(n*watch.binSeconds()*1000)+" ms  "+soft[n]+" + "+hard[n]),170,105,130,PAPER);
        label(g,Component.literal("T90 "+format(watch.t90())+" s    H/S "+format(watch.hardness())),163,121,144,GOLD);
    }
    @Override public void renderBackground(GuiGraphics g,int mx,int my,float partial){
        renderTransparentBackground(g);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        panel(g,x,y,316,226);
        label(g,title,10,7,193,CYAN);
        label(g,Component.literal("GRB · "+watch.number()),210,7,96,GOLD);
        label(g,text(heads?"raw":watch.deep()?"deep":"orbit"),11,26,139,PAPER);
        label(g,text("bands"),162,26,144,PAPER);
        int bin=inBins(mx,my)?(mx-x-170)/2:slice;
        map(g,bin);light(g,bin);
        var t=watch.track(watch.selected());
        g.fill(x+10,y+136,x+306,y+169,INK);
        // Eight sensors over a 1.4 m baseline. 50 px/m longitudinal,
        // 1,500 px/m transverse so the small measured sag is visible.
        int previous=y+142;
        for(int i=0;i<8;i++){
            int a=x+21+i*10,b=y+142+(int)Math.round(1500*t.offsetM(.2*i));
            g.fill(a,y+140,a+1,y+166,LINE);
            if(i>0)line(g,a-10,previous,a,b,CYAN);
            g.fill(a-1,b-1,a+2,b+2,GOLD);
            previous=b;
        }
        label(g,text("tag",format(t.rigidityGV()),format(t.bendRadiusM())),106,142,196,CYAN);
        label(g,text("independent"),106,156,197,PAPER);
        label(g,text("synth"),10,178,297,MUTED);
        super.render(g,mx,my,partial);
    }
}
