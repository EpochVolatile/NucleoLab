package com.nucleolab.client;

import com.nucleolab.LabClientConfig;

import com.nucleolab.physics.xfel.*;
import com.nucleolab.xfel.Movie;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import java.util.List;
import static com.nucleolab.xfel.Xfel.text;
import static com.nucleolab.physics.xfel.Diffraction.*;
import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.museum.Stamp.format;

@EventBusSubscriber(modid="nucleolab",value=Dist.CLIENT)
public final class MovieScreen extends Screen {
    private static final int SIDE=35;
    private static final int[] SPECIES={CYAN,GOLD,0xffff90ac};
    private final int[][] frames=new int[FRAMES][];
    private final Movie.Shot shot;
    private final FreeElectronLaser.Spectrum beam;
    private int x,y,frame,ticks;
    private LabButton pause;
    private boolean play=LabClientConfig.MOTION.getAsBoolean();

    private MovieScreen(Movie.Shot shot){
        super(text("film"));
        this.shot=shot;beam=FreeElectronLaser.predict(shot.k(),shot.fs());
    }
    @SubscribeEvent public static void open(Movie.Open event){Minecraft.getInstance().setScreen(new MovieScreen(event.shot));}
    @Override public boolean isPauseScreen(){return false;}
    @Override protected void init(){
        x=(width-306)/2;y=(height-220)/2;
        addRenderableWidget(new LabButton(x+9,y+190,53,19,Component.literal("<"),false,b->step(-1)));
        pause=addRenderableWidget(new LabButton(x+64,y+190,81,19,text(play?"stop":"resume"),false,b->toggle()));
        addRenderableWidget(new LabButton(x+147,y+190,53,19,Component.literal(">"),false,b->step(1)));
        addRenderableWidget(new LabButton(x+210,y+190,86,19,text("leave"),false,b->onClose()));
    }
    private void toggle(){play=!play;pause.setMessage(text(play?"stop":"resume"));}
    private void step(int n){if(play)toggle();frame=Math.floorMod(frame+n,FRAMES);}
    @Override public void tick(){if(play && ++ticks%4==0)frame=(frame+1)%FRAMES;}
    @Override public boolean keyPressed(int key,int code,int mod){
        if(key==263 || key==262){step(key==263?-1:1);return true;}
        if(key==32){toggle();return true;}
        return super.keyPressed(key,code,mod);
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(button==0 && mx>=x+10 && mx<x+296 && my>=y+153 && my<y+173){
            if(play)toggle();
            frame=(int)Math.round((mx-x-10)*(FRAMES-1)/286.);
            return true;
        }
        return super.mouseClicked(mx,my,button);
    }
    private int ax(Atom p){return x+76+(int)Math.round(p.x()*23);}
    private int ay(Atom p){return y+93-(int)Math.round(p.y()*23);}
    private void picture(GuiGraphics g,List<Atom> atoms){
        for(int i=0;i<atoms.size();i++){
            var a=atoms.get(i);
            for(int j=0;j<i;j++){
                var b=atoms.get(j);
                if(Math.hypot(a.x()-b.x(),a.y()-b.y())<1.32)
                    stroke(g,ax(a),ay(a),ax(b),ay(b),1.5,0xff507d93);
            }
        }
        for(var p:atoms){
            int u=ax(p),v=ay(p),c=SPECIES[p.species()];
            g.fill(u-5,v-3,u+5,v+3,c);
            g.fill(u-3,v-5,u+3,v+5,c);
            g.fill(u-2,v-3,u+1,v,0xffe7ffff);
        }
        if(frames[frame]==null){
            int[] pixels=new int[SIDE*SIDE];
            for(int j=0;j<SIDE;j++)for(int i=0;i<SIDE;i++){
                double val=pixel(atoms,i-17,17-j,beam.keV());
                double h=Math.sqrt(Math.sqrt(val));
                int red=10+(int)(232*h*h),green=17+(int)(225*h),blue=34+(int)(198*h);
                pixels[j*SIDE+i]=0xff000000|(red<<16)|(green<<8)|blue;
            }
            frames[frame]=pixels;
        }
        for(int j=0;j<SIDE;j++)for(int i=0;i<SIDE;i++){
            int a=x+175+i*3,b=y+41+j*3;
            g.fill(a,b,a+3,b+3,frames[frame][j*SIDE+i]);
        }
    }
    @Override public void renderBackground(GuiGraphics g,int mx,int my,float partial){
        renderTransparentBackground(g);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        panel(g,x,y,306,220);
        fit(g,font,title,x+10,y+7,142,CYAN);
        fit(g,font,Component.literal(format(beam.keV())+" keV  ·  "+shot.fs()+" fs"),x+161,y+7,130,GOLD);
        fit(g,font,text("sample."+shot.material().ordinal()),x+10,y+26,138,PAPER);
        fit(g,font,text("pattern"),x+165,y+26,130,PAPER);
        g.fill(x+10,y+39,x+145,y+148,INK);
        g.fill(x+152,y+39,x+296,y+148,0xff09142c);
        picture(g,atoms(shot.material(),frame,shot.fs()));
        fit(g,font,text("delay",delay(frame)),x+10,y+150,135,GOLD);
        fit(g,font,Component.literal((frame+1)+" / "+FRAMES),x+250,y+150,45,PAPER);
        bar(g,x+10,y+164,286,(frame+1.)/FRAMES,CYAN);
        fit(g,font,text("concept"),x+10,y+175,286,MUTED);
        super.render(g,mx,my,partial);
    }
}
