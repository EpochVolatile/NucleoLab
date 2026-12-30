package com.nucleolab.client;

import com.nucleolab.guide.*;
import com.nucleolab.guide.ConstructionBook.*;
import com.nucleolab.machine.ArcSection;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.guide.ConstructionBook.text;
import static com.nucleolab.client.Projection.*;

/** A shelf of real drawings, with a live, paginated shopping list. */
final class DrawingScreen extends Screen {
    private final Screen previous;
    private Sheet selected;
    private Survey draft;
    private Survey.Progress work;
    private int left,top,w,h,divider,rows,stockRows,sheetPage,stockPage,layer=-1;
    private List<Sheet> books;
    private int listTop,skill,energy;
    private int firstFault=-1;

    DrawingScreen(Screen previous,String key){
        super(text("title"));
        this.previous=previous;
        choose(key==null?(active==null?ConstructionBook.ALL.getFirst():active.sheet):ConstructionBook.get(key));
    }
    private void choose(Sheet sheet){
        selected=sheet;
        stockPage=0;
        firstFault=-1;
        books=ConstructionBook.ALL.stream().filter(s->s.shelf()==sheet.shelf()).toList();
        if(active!=null&&active.sheet==sheet){
            draft=active.plan;work=active.progress;layer=active.layer;
        }else{
            draft=sheet.layout(Minecraft.getInstance().player.getDirection());
            work=draft.new Progress();layer=-1;
        }
        estimate();
    }
    private void estimate(){
        skill=com.nucleolab.engineering.Precision.tier(selected,draft);
        int cores=0;
        for(var c:draft.cells)if(c.quantity()>0&&com.nucleolab.engineering.Precision.tier(c.state().getBlock())>0)cores++;
        energy=draft.total*com.nucleolab.physics.engineering.SiteWork.UNIT_FE
                +Math.max(1,cores)*com.nucleolab.physics.engineering.SiteWork.CALIBRATION_FE;
    }
    private boolean live(){return active!=null&&active.origin!=null&&work==active.progress;}
    private void turn(){
        if(live()){
            active.rotate();
            choose(active.sheet);
        }else{
            draft=selected.layout(draft.bearing.getClockWise());
            work=draft.new Progress();
            estimate();
        }
        rebuildWidgets();
    }
    private void slice(int step){
        layer=PlanLayout.slice(layer,step,draft.height);
        stockPage=0;
        if(live())active.layer=layer;
        rebuildWidgets();
    }
    private LabButton press(int x,int y,int width,Component name,Runnable action){
        return addRenderableWidget(new LabButton(x,y,width,17,name,false,b->action.run()));
    }
    private int pages(){return Math.ceilDiv(books.size(),rows);}
    private int materialPages(){return Math.max(1,Math.ceilDiv(work.pending(layer).size(),stockRows));}
    private void next(int shift,boolean material){
        if(material)stockPage=Math.floorMod(stockPage+shift,materialPages());
        else sheetPage=Math.floorMod(sheetPage+shift,pages());
        rebuildWidgets();
    }
    private void arrows(int x,int y,int w,boolean items){
        press(x,y,19,Component.literal("<"),()->next(-1,items));
        press(x+w-19,y,19,Component.literal(">"),()->next(1,items));
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){minecraft.setScreen(previous);}
    @Override protected void init(){
        var box=PlanLayout.fit(width,height);
        w=box.w();h=box.h();left=box.left();top=box.top();divider=box.divider();
        int x=divider+6,right=left+w-7,span=right-x;
        var shelves=Shelf.values();
        for(int i=0;i<shelves.length;i++){
            var tab=shelves[i];
            int start=left+6+(w-10)*i/shelves.length;
            int end=left+6+(w-10)*(i+1)/shelves.length;
            press(start,top+24,end-start-2,text("shelf."+tab.name().toLowerCase(Locale.ROOT)),()->{
                choose(ConstructionBook.ALL.stream().filter(s->s.shelf()==tab).findFirst().orElseThrow());
                sheetPage=0;rebuildWidgets();
            }).selected(tab==selected.shelf());
        }
        listTop=top+47;
        int oldRows=rows;
        rows=box.titles();
        if(oldRows!=rows)sheetPage=books.indexOf(selected)/rows;
        for(int i=0;i<rows&&sheetPage*rows+i<books.size();i++){
            var book=books.get(sheetPage*rows+i);
            press(left+6,listTop+i*19,divider-left-12,book.title(),()->{choose(book);rebuildWidgets();})
                    .selected(selected==book);
        }
        arrows(left+6,top+h-22,divider-left-12,false);
        int y=top+h-43;
        stockRows=box.materials();
        arrows(right-72,top+90,72,true);
        int section=Math.min(80,(span-43)/3);
        press(x,y,section,text("rotate",bearing(draft.bearing)),this::turn);
        press(x+section+3,y,17,Component.literal("-"),()->slice(-1));
        press(x+section+22,y,span-section*2-44,layer(draft,layer),()->slice(0)).selected(layer<0);
        press(right-section-19,y,17,Component.literal("+"),()->slice(1));
        press(right-section,y,section,text("all"),()->slice(0));
        int stop=Math.max(44,span/4),back=Math.max(43,span/5);
        press(x,top+h-22,back,text("back"),this::onClose);
        press(x+back+3,top+h-22,stop,text("stop"),()->{
            active=null;minecraft.setScreen(null);
        }).active=active!=null;
        press(x+back+stop+6,top+h-22,span-back-stop-6,text(live()?"repin":"pin"),()->{
            active=new Active(selected,draft,null,layer);
            minecraft.setScreen(null);
        }).selected(true);
    }
    @Override public boolean mouseScrolled(double mx,double my,double dx,double dy){
        if(dy==0)return false;
        next(dy<0?1:-1,mx>=divider);
        return true;
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(ROTATE.matches(key,scan)){turn();return true;}
        if(UP.matches(key,scan)){slice(1);return true;}
        if(DOWN.matches(key,scan)){slice(-1);return true;}
        if(ALL.matches(key,scan)){slice(0);return true;}
        if(MENU.matches(key,scan)){minecraft.setScreen(null);return true;}
        return super.keyPressed(key,scan,mods);
    }
    private Component status(){
        if(!live())return text("note."+selected.note());
        if(work.complete())return text("complete");
        if(work.wrong()+work.outside()>0){
            if(firstFault<0||!fault(firstFault)){
                firstFault=0;
                while(firstFault<draft.cells.size()&&!fault(firstFault))firstFault++;
            }
            if(firstFault<draft.cells.size()){
                var cell=draft.cells.get(firstFault);
                return text(work.mark(firstFault)==Survey.Mark.OUTSIDE?"outside":"swap",
                        active.position(firstFault).toShortString(),describe(cell.state()));
            }
        }
        return work.unknown()>0?text("unseen",work.unknown()):text("note."+selected.note());
    }
    private boolean fault(int i){return i<draft.cells.size()&&
            (work.mark(i)==Survey.Mark.WRONG||work.mark(i)==Survey.Mark.OUTSIDE);}
    @Override public void renderBackground(GuiGraphics g,int mx,int my,float partial){
        super.renderBackground(g,mx,my,partial);
        panel(g,left,top,w,h);
        g.renderItem(GuideContent.NOTEBOOK.toStack(),left+5,top+4);
        fit(g,font,title,left+26,top+8,divider-left-31,CYAN);
        int x=divider+6,right=left+w-7,span=right-x;
        fit(g,font,text("help",MENU.getTranslatedKeyMessage(),ALL.getTranslatedKeyMessage()),
                x,top+8,span,MUTED);
        g.fill(divider,top+46,divider+1,top+h-5,LINE);
        g.drawCenteredString(font,(sheetPage+1)+" / "+pages(),(left+divider)/2,top+h-18,MUTED);
        boolean byHand=skill==0 || !com.nucleolab.engineering.Engineering.required();
        Component trade=byHand?com.nucleolab.engineering.Engineering.msg("manual"):
                com.nucleolab.engineering.Engineering.msg("role",skill);
        int badge=font.width(trade)+8;
        g.fill(x,top+45,x+badge,top+57,byHand?0xff195348:0xff68461f);
        g.drawString(font,trade,x+4,top+47,byHand?GREEN:GOLD,false);
        fit(g,font,selected.title(),x+badge+4,top+47,span-89-badge,GOLD);
        fit(g,font,Component.literal(draft.width+" × "+draft.depth+" × "+draft.solidHeight+" m"),right-81,top+47,81,PAPER);
        Component info=layer<0?text("tally",work.correct(),draft.total,work.wrong(),live()?work.unknown()+work.outside():0):
                text("cut",layer+1,work.done(layer),work.onLayer(layer),live()?active.origin.getY()+layer:"+"+layer);
        fit(g,font,info,x,top+59,span,live()?CYAN:MUTED);
        paragraph(g,font,status(),x,top+70,span,19,work.wrong()+work.outside()>0?ALERT:work.complete()?GREEN:PAPER);
        g.fill(x,top+91,right-74,top+106,INK);
        fit(g,font,text("stock"),x+3,top+94,span-79,CYAN);
        g.drawCenteredString(font,(stockPage+1)+"/"+materialPages(),right-36,top+94,MUTED);
        int part=0,row=0;
        if(work.pending(layer).isEmpty())
            paragraph(g,font,text("reserved"),x+4,top+112,span-8,stockRows*17-5,GOLD);
        ItemStack hover=null;
        var inv=minecraft.player.getInventory();
        for(var entry:work.pending(layer).entrySet()){
            if(part++<stockPage*stockRows)continue;
            if(row>=stockRows)break;
            var item=entry.getKey();
            int need=entry.getValue(),have=0;
            boolean arc=Block.byItem(item) instanceof ArcSection;
            Map<BlockState,Integer> recovered=arc?new IdentityHashMap<>():Map.of();
            for(int i=0;i<inv.getContainerSize();i++){
                var stack=inv.getItem(i);
                if(!stack.is(item))continue;
                var form=stack.get(DataComponents.BLOCK_STATE);
                if(!arc||form==null)have+=stack.getCount();
                else recovered.merge(form.apply(Block.byItem(item).defaultBlockState()),stack.getCount(),Integer::sum);
            }
            for(var saved:recovered.entrySet())have+=Math.min(saved.getValue(),work.shaped(layer,saved.getKey()));
            int y=top+108+row*17;
            if(row%2==0)g.fill(x,y,right,y+16,0x552e485a);
            row++;
            var icon=item.getDefaultInstance();
            g.renderItem(icon,x+1,y);
            fit(g,font,icon.getHoverName(),x+20,y+4,span-93,need==0?MUTED:PAPER);
            fit(g,font,Component.literal(need+" / "+have+" / "+Math.max(0,need-have)),right-69,y+4,68,have>=need?GREEN:GOLD);
            if(mx>=x&&mx<right&&my>=y&&my<y+16)hover=icon;
        }
        if(hover!=null)g.renderTooltip(font,hover,mx,my);
        if(mx>=x&&mx<x+badge&&my>=top+45&&my<top+57){
            var tip=com.nucleolab.engineering.Engineering.msg("cost",energy);
            if(!byHand)tip=com.nucleolab.engineering.Engineering.msg("grade"+skill).append("\n").append(tip);
            g.renderTooltip(font,font.split(tip,Math.min(214,width/2)),mx,my);
        }
    }
}
