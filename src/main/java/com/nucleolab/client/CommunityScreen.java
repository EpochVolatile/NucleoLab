package com.nucleolab.client;

import com.nucleolab.climate.ClimateContent;
import com.nucleolab.grid.Grid;
import com.nucleolab.hv.HighVoltage;
import com.nucleolab.light.Lighting;
import com.nucleolab.oncology.Clinic;
import com.nucleolab.town.Town;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ItemLike;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.lwjgl.glfw.GLFW;
import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.climate.ClimateContent.Kind.*;

/** A pocket wiring manual. The signature unlocks diagrams, never grants town services. */
@EventBusSubscriber(modid="nucleolab",value=Dist.CLIENT)
public final class CommunityScreen extends Screen {
    private record Part(ItemStack item,int x,int y){}
    private final List<Part> legend=new ArrayList<>();
    private final int stamp;
    private int page,left,top,w,h;
    private Button before,after;
    public CommunityScreen(int stamp){
        super(Town.PLAN.get().getDescription());
        this.stamp=stamp;
    }
    @SubscribeEvent public static void open(PlayerInteractEvent.RightClickItem e){
        if(e.getLevel().isClientSide&&e.getItemStack().is(Town.PLAN.get()))
            Minecraft.getInstance().setScreen(new CommunityScreen(Town.stamp(e.getItemStack())));
    }
    @Override public boolean isPauseScreen(){return false;}
    private int last(){return stamp==0?1:stamp==1?2:4;}
    @Override protected void init(){
        w=Math.min(width-10,410); h=Math.min(height-8,232);
        left=(width-w)/2;top=(height-h)/2;
        before=addRenderableWidget(Button.builder(Town.text("prev"),b->show(page-1)).bounds(left+9,top+h-27,70,19).build());
        after=addRenderableWidget(Button.builder(Town.text("next"),b->show(page+1)).bounds(left+w-79,top+h-27,70,19).build());
        show(page);
    }
    private void icon(ItemLike item,int x,int y){legend.add(new Part(new ItemStack(item),left+64+x,top+100+y));}
    private void show(int next){
        page=Math.clamp(next,0,last());
        before.active=page>0;after.active=page<last();
        legend.clear();
        switch(page){
            case 0->{
                icon(PODIUM.get(),0,0);icon(BOILER.get(),-29,-28);icon(GRID.get(),29,-28);
                icon(Clinic.DESK.get(),-29,28);icon(Lighting.STRIP.get(),29,28);
            }
            case 1->{
                icon(HighVoltage.DROP.get(),-26,-13);icon(Lighting.FEED.get(),0,-13);
                icon(Lighting.STRIP.get(),0,13);icon(GRID.get(),-26,24);icon(ClimateContent.SCANNER.get(),26,-13);
            }
            case 2->{
                icon(Lighting.FEED.get(),-35,27);icon(Lighting.WIRE.get(),-11,27);
                for(int k=0;k<3;k++)icon(k==1?Lighting.COVER.get():Lighting.WIRE.get(),13,27-22*k);
                icon(Lighting.LANTERN.get(),13,-39);icon(Lighting.STRIP.get(),-35,47);
            }
            case 3->{icon(Town.ORBIT.get(),0,-16);icon(Town.PLINTH.get(),0,12);}
            default->{
                icon(Town.PLAN.get(),0,0);icon(Items.EMERALD,0,-33);icon(Grid.ANCHOR.get(),-32,0);
                icon(Clinic.FAN.get(),32,0);icon(Clinic.BENCH.get(),25,32);icon(HighVoltage.SPOOL.get(),-25,32);
            }
        }
    }
    @Override public boolean keyPressed(int key,int scan,int flags){
        if(key==GLFW.GLFW_KEY_LEFT||key==GLFW.GLFW_KEY_RIGHT){
            show(page+(key==GLFW.GLFW_KEY_LEFT?-1:1));return true;
        }
        return super.keyPressed(key,scan,flags);
    }
    @Override public void renderBackground(GuiGraphics g,int mx,int my,float partial){
        super.renderBackground(g,mx,my,partial);
        int x=left,y=top,r=x+w;
        panel(g,x,y,w,h);
        g.fill(x+1,y+1,r-1,y+3,stamp==2?GOLD:CYAN);
        fit(g,font,title,x+11,y+12,w-129,CYAN);
        fit(g,font,Town.text("grade."+stamp),r-113,y+12,105,GOLD);
        int foot=y+h-32;
        g.fill(x+9,y+29,x+120,foot-5,0xff0c2232);
        for(int i=0;i<8;i++)g.fill(x+15+i*14,y+32,x+16+i*14,foot-29,0xff173548);
        for(int i=0;i<10;i++)g.fill(x+12,y+35+i*13,x+117,y+36+i*13,0xff173548);
        int cx=x+64,cy=y+100;
        if(page==0){
            for(int i=0;i<64;i++){
                double a=Math.PI*i/32,b=Math.PI*(i+1)/32;
                line(g,cx+46*Math.cos(a),cy+46*Math.sin(a),cx+46*Math.cos(b),cy+46*Math.sin(b),0xff467587);
            }
        }
        for(int i=1;i<legend.size();i++){
            int from=switch(page){case 1->i==3?0:i==2?1:0;case 2->i==6?0:i-1;default->0;};
            Part a=legend.get(from),b=legend.get(i);
            stroke(g,a.x,a.y,b.x,b.y,1.5,page==2?GOLD:0xff5696a2);
        }
        for(var part:legend){
            g.fill(part.x-9,part.y-9,part.x+9,part.y+9,0xff193749);
            g.renderItem(part.item,part.x-8,part.y-8);
        }
        paragraph(g,font,Town.text("key."+page),x+14,foot-27,103,21,CYAN);
        int col=x+132,space=w-144,mid=(y+53+foot)/2;
        fit(g,font,Town.text("page."+page),col,y+33,space,GOLD);
        paragraph(g,font,Town.text("steps."+page),col,y+51,space,mid-y-54,PAPER);
        g.fill(col,mid,r-12,mid+1,LINE);
        paragraph(g,font,Town.text("note."+page),col,mid+7,space,foot-mid-10,MUTED);
        fit(g,font,Component.literal((page+1)+" / 5"),x+89,foot+10,32,PAPER);
        for(int i=0;i<5;i++){
            int a=x+127+i*((w-218)/5);
            g.fill(a,foot+13,a+(w-218)/5-3,foot+16,i==page?GOLD:i<=last()?CYAN:LINE);
        }
    }
    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        super.render(g,mx,my,delta);
        for(var part:legend)if(Math.abs(mx-part.x)<9&&Math.abs(my-part.y)<9)g.renderTooltip(font,part.item,mx,my);
        if(page==last()&&page<4&&after.isHovered())g.renderTooltip(font,Town.text("more"),mx,my);
    }
}
