package com.nucleolab.client;

import com.nucleolab.oncology.*;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import static com.nucleolab.oncology.Clinic.*;

@EventBusSubscriber(modid="nucleolab",value=Dist.CLIENT)
public final class ClinicScreen extends Screen {
    private final Report report;
    private final ItemStack item;
    private int x,y;
    private static final int INK=0xff102536, LINE=0xff326072, MUTED=0xffaed2dd, LIGHT=0xfff0fff9,
            MINT=0xff64eed2, GOLD=0xffffc36b;
    private ClinicScreen(ItemStack stack){
        super(stack.getHoverName());
        item=stack;
        report=stack.get(RECORD.get());
    }
    @SubscribeEvent public static void open(ClinicalItem.Open event){
        Minecraft.getInstance().setScreen(new ClinicScreen(event.document));
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void renderBackground(GuiGraphics g,int mx,int my,float delta){
        if(report!=null)renderTransparentBackground(g);
    }
    private void text(GuiGraphics g,Component line,int u,int v,int space,int color){
        float scale=Math.min(1,space/(float)Math.max(1,font.width(line)));
        g.pose().pushPose();g.pose().translate(x+u,y+v,0);g.pose().scale(scale,scale,1);
        g.drawString(font,line,0,0,color,false);g.pose().popPose();
    }
    private void rect(GuiGraphics g,int a,int b,int w,int h,int color){g.fill(x+a,y+b,x+a+w,y+b+h,color);}
    private static String fmt(double d){return String.format(Locale.ROOT,"%.2f",d);}
    private void metric(GuiGraphics g,int row,String label,String value,double fraction,boolean alert){
        int k=38+row*31;
        text(g,msg(label),13,k,155,MUTED);
        text(g,Component.literal(value),182,k,97,alert?GOLD:LIGHT);
        rect(g,13,k+14,262,4,LINE);
        rect(g,13,k+14,(int)(262*Math.clamp(fraction,0,1)),4,alert?GOLD:MINT);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        boolean monitor=report==null;
        x=monitor?width-304:(width-288)/2;y=(height-200)/2;
        rect(g,-2,-2,292,204,LINE);rect(g,0,0,288,200,INK);
        rect(g,0,0,288,26,0xff164958);rect(g,0,0,3,26,MINT);
        g.renderItem(item,x+8,y+5);
        text(g,title,30,9,213,LIGHT);
        text(g,Component.literal("NL  /  24"),247,9,35,MINT);
        if(monitor){
            var v=minecraft.player.getData(Vitals.LAST);
            metric(g,0,"radon",Math.round(v.radon())+" Bq/m³",v.radon()/500,v.radon()>=100);
            rect(g,65,49,1,10,LIGHT);
            metric(g,1,"pm",fmt(v.pm()),v.pm()/160,v.pm()>60);
            metric(g,2,"dose",fmt(v.dose())+" µSv/h",v.dose()/100,v.dose()>1);
            metric(g,3,"score",fmt(v.risk())+" / 100",v.risk()/100,v.stage()>0||v.risk()>=50);
            text(g,msg("reference"),13,160,265,GOLD);
            text(g,msg(v.fan()?"on":"off"),13,178,155,MINT);
            text(g,msg("stage"+v.stage()),182,178,92,LIGHT);
        }else{
            text(g,Component.literal(report.name()),13,37,185,LIGHT);
            text(g,msg(report.modality()),200,37,76,MINT);
            rect(g,13,54,262,1,LINE);
            // A schematic key to the reported finding, separate from the scanner's reconstructed image.
            for(int a=-32;a<=32;a++)for(int b=-36;b<=36;b++){
                double r=a*a/930.+b*b/1200.;
                if(r>1)continue;
                int color=r>.89?MUTED:r>.8?LINE:0xff416171;
                boolean focus=(a-10)*(a-10)+(b+7)*(b+7)<12+report.stage()*8;
                switch(report.lesion()){
                    case GLIOMA -> {
                        if(r<.74)color=(int)(Math.sin(a*.52+b*.19)*3+Math.cos(b*.54)*2)>1?0xff7694a1:0xff476477;
                        if(Math.abs(a)<=1 || Math.pow(Math.abs(a)-4,2)+b*b*.3<8)color=INK;
                    }
                    case THYROID -> {
                        color=r>.94?LINE:INK;
                        if(Math.pow(Math.abs(a)-11,2)+b*b*.19<92 || a*a+b*b*3<72)color=0xff438d95;
                        if(a*a+(b+3)*(b+3)<13)color=MUTED;
                    }
                    default -> {
                        if(Math.pow(Math.abs(a)-11,2)+b*b*.35<98)color=0xff1f394b;
                        if(a*a+(b-18)*(b-18)<25)color=LIGHT;
                        if(report.lesion()==com.nucleolab.physics.oncology.Exposure.Lesion.METASTATIC)
                            focus|=(a+13)*(a+13)+(b-9)*(b-9)<12;
                    }
                }
                if(focus && report.treatment().isEmpty())color=GOLD;
                rect(g,47+a,99+b,1,1,color);
            }
            text(g,msg("schema"),13,143,71,MUTED);
            text(g,msg(report.lesion().name()),92,65,183,LIGHT);
            text(g,msg("stage"+report.stage()),92,82,180,GOLD);
            text(g,msg("value",fmt(report.contrast())),92,100,180,MUTED);
            text(g,report.modality().equals("pet")?Component.literal("SUV*  "+fmt(report.reading())):
                    msg(report.modality()+".signal"),92,116,180,MUTED);
            text(g,msg(report.treatment().isEmpty()?"path."+report.lesion().name():report.treatment()),92,138,184,MINT);
            rect(g,13,161,262,1,LINE);
            text(g,msg(report.treatment().isEmpty()?"simulation":"after"),13,176,265,MUTED);
        }
    }
}
