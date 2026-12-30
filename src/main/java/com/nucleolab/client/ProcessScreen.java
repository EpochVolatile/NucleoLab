package com.nucleolab.client;

import com.nucleolab.climate.ClimateContent;
import com.nucleolab.field.Field;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.field.FieldPhysics;
import com.nucleolab.process.ProcessRecipe;
import com.nucleolab.process.ProcessSpec.Mode;
import com.nucleolab.client.ProcessIndex.Entry;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.client.event.*;
import org.lwjgl.glfw.GLFW;
import static com.nucleolab.client.LabUi.*;

/** A client GUI layer preserves the server's current container, cursor stack and menu id. */
final class ProcessScreen extends Screen {
    static final KeyMapping LOOKUP=new KeyMapping("ops.nucleolab.lookup.title",GLFW.GLFW_KEY_RIGHT_BRACKET,"key.categories.inventory");
    private final Item context;
    private List<Entry> catalogue=List.of(),visible=List.of();
    private ProcessIndex.Field filter=ProcessIndex.Field.ALL;
    private int left,top,w,h,list,rowCount,first,current;
    private static final int ROW=27;
    private EditBox search;
    private LabButton scope,prev,next;
    private ItemStack tooltip;
    private Component full;
    private int cycle;
    private boolean opened;
    private Collection<?> recipes;

    private ProcessScreen(Item context){super(msg("title"));this.context=context;}
    private static Component msg(String key,Object... args){return Component.translatable("ops.nucleolab.lookup."+key,args);}
    private static Item target(Minecraft mc){
        return mc.level!=null && mc.hitResult instanceof BlockHitResult hit
                ?mc.level.getBlockState(hit.getBlockPos()).getBlock().asItem():null;
    }
    static LabButton button(int x,int y,int size,Item machine){
        return new LabButton(x,y,size,18,msg("button"),false,b->{
            var mc=Minecraft.getInstance();
            mc.pushGuiLayer(new ProcessScreen(machine));
        });
    }
    static void bind(ScreenEvent.Init.Post event){
        if(!(event.getScreen() instanceof AbstractContainerScreen<?> s)
                || s.getClass().getPackage()!=ProcessScreen.class.getPackage())return;
        var mc=Minecraft.getInstance();
        if(mc.level==null)return;
        Item focus=s.getMenu() instanceof MachineMenu m && m.pos()!=null?
                mc.level.getBlockState(m.pos()).getBlock().asItem():target(mc);
        int right=s.getGuiLeft()+s.getXSize(),top=s.getGuiTop();
        if(s.width-right>=67)event.addListener(button(right+3,top+3,61,focus));
        else if(top>=20)event.addListener(button(right-62,top-19,62,focus));
        else{
            var tab=button(s.width-19,1,18,focus);
            tab.setMessage(Component.literal("?"));
            event.addListener(tab);
        }
    }
    static void notice(ScreenEvent.Render.Post event){
        if(!(event.getScreen() instanceof AbstractContainerScreen<?> screen)
                || !(screen.getMenu() instanceof com.nucleolab.team.FacilityMenu menu))return;
        boolean guest=menu.readOnly(), waiting=menu.waiting();
        if(!guest && !waiting)return;
        var label=Component.empty();
        if(guest)label.append(Component.translatable("ops.nucleolab.hud.readonly"));
        if(waiting){
            if(guest)label.append("  ·  ");
            label.append(Component.translatable("ops.nucleolab.standby"));
        }
        var g=event.getGuiGraphics();
        var font=Minecraft.getInstance().font;
        var box=HudLayout.notice(screen.width,screen.getGuiLeft(),screen.getGuiTop(),screen.getXSize(),font.width(label));
        int x=box.x(),y=box.y(),span=box.width();
        int accent=waiting?CYAN:GOLD;
        boolean stack=x+span<=screen.getGuiLeft() && font.width(label)+17>span;
        int height=stack?19+font.split(label,span-9).size()*11:14;
        g.fill(x,y,x+span,y+height,0xf0091926);
        g.fill(x,y,x+2,y+height,accent);
        if(guest){
            g.fill(x+5,y+6,x+11,y+11,accent);
            g.fill(x+6,y+3,x+10,y+6,accent);
            g.fill(x+7,y+4,x+9,y+6,INK);
        }else{
            g.fill(x+5,y+4,x+7,y+10,accent);
            g.fill(x+9,y+4,x+11,y+10,accent);
        }
        if(stack)paragraph(g,font,label,x+5,y+15,span-9,height-17,accent);
        else fit(g,font,label,x+14,y+3,span-17,accent);
    }
    static void hotkey(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();
        while(LOOKUP.consumeClick())if(mc.player!=null && mc.screen==null)
            mc.pushGuiLayer(new ProcessScreen(target(mc)));
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override protected void init(){
        w=Math.min(480,width-10);h=Math.min(282,height-10);
        left=(width-w)/2;top=(height-h)/2;
        list=Math.clamp(w/3,98,155);
        rowCount=Math.max(1,(h-87)/ROW);
        String query=search==null?"":search.getValue();
        int prevChoice=current;
        reload();
        if(!opened && catalogue.stream().anyMatch(e->e.machine()==context)){
            filter=ProcessIndex.Field.MACHINE;
            query=context.getDescription().getString();
        }
        opened=true;
        addRenderableWidget(new LabButton(left+w-26,top+4,19,17,Component.literal("×"),false,b->onClose()));
        scope=addRenderableWidget(new LabButton(left+8,top+30,70,18,mode(),false,b->{
            var modes=ProcessIndex.Field.values();
            filter=modes[(filter.ordinal()+1)%modes.length];
            scope.setMessage(mode());refresh(search.getValue());setFocused(search);
        }));
        search=addRenderableWidget(new EditBox(font,left+83,top+30,w-138,18,msg("hint")));
        search.setMaxLength(128);
        search.setHint(msg("hint"));
        search.setValue(query);
        search.setResponder(this::refresh);
        addRenderableWidget(new LabButton(left+w-50,top+30,42,18,msg("reset"),false,b->{
            filter=ProcessIndex.Field.ALL;scope.setMessage(mode());search.setValue("");refresh("");setFocused(search);
        }));
        prev=addRenderableWidget(new LabButton(left+8,top+h-25,23,17,Component.literal("<"),false,b->select(current-rowCount)));
        next=addRenderableWidget(new LabButton(left+list-15,top+h-25,23,17,Component.literal(">"),false,b->select(current+rowCount)));
        refresh(query);select(prevChoice);
        setInitialFocus(search);
    }
    private void reload(){
        catalogue=ProcessIndex.entries(minecraft.level);
        recipes=minecraft.level.getRecipeManager().getRecipes();
    }
    @Override public void tick(){
        cycle++;
        if(minecraft.level!=null && recipes!=minecraft.level.getRecipeManager().getRecipes()){
            reload();refresh(search.getValue());
        }
    }
    private Component mode(){return msg("scope."+filter.name().toLowerCase(Locale.ROOT));}
    private void refresh(String value){
        var word=ProcessIndex.normalize(value.strip());
        visible=catalogue.stream().filter(e->e.matches(filter,word)).toList();
        first=0;select(0);
    }
    private void select(int n){
        current=Math.clamp(n,0,Math.max(0,visible.size()-1));
        first=Math.min(first,current);
        if(current>=first+rowCount)first=current-rowCount+1;
        first=Math.min(first,Math.max(0,visible.size()-rowCount));
        prev.active=current>0;next.active=current+1<visible.size();
    }
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(dy!=0)select(current+(dy>0?-1:1));
        return true;
    }
    @Override public boolean mouseClicked(double x,double y,int which){
        int row=(int)(y-top-55)/ROW;
        if(which==0 && x>=left+8 && x<left+8+list && y>=top+55 && row<rowCount && first+row<visible.size()){
            select(first+row);return true;
        }
        return super.mouseClicked(x,y,which);
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        int delta=switch(key){
            case GLFW.GLFW_KEY_DOWN->1;
            case GLFW.GLFW_KEY_UP->-1;
            case GLFW.GLFW_KEY_PAGE_UP->-rowCount;
            case GLFW.GLFW_KEY_PAGE_DOWN->rowCount;
            default->0;
        };
        if(delta!=0){select(current+delta);return true;}
        return super.keyPressed(key,scan,mods);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        tooltip=null;full=null;
        super.render(g,mx,my,partial);
        if(tooltip!=null)g.renderTooltip(font,tooltip,mx,my);
        else if(full!=null)g.renderTooltip(font,font.split(full,Math.min(265,width-19)),mx,my);
    }
    @Override public void renderBackground(GuiGraphics g,int mx,int my,float partial){
        g.fill(0,0,width,height,0xcf04121e);
        panel(g,left,top,w,h);
        int x=left+8,y=top+55;
        // A small brass manifold, sized independently of the height of the selected model.
        for(int i=0;i<3;i++){
            int yy=top+5+6*i;
            g.fill(x,yy,x+4,yy+4,i==1?GOLD:CYAN);
            g.fill(x+4,yy+1,x+9,yy+3,LINE);
        }
        g.fill(x+8,top+6,x+10,top+20,MUTED);
        g.fill(x+10,top+12,x+15,top+14,MUTED);
        g.fill(x+13,top+10,x+18,top+16,GREEN);
        fit(g,font,title,x+22,top+9,w-163,PAPER);
        var count=msg("count",visible.size(),catalogue.size());
        fit(g,font,count,left+w-39-Math.min(118,font.width(count)),top+9,119,CYAN);
        g.fill(x,y,x+list,top+h-30,INK);
        for(int i=0;i<rowCount && first+i<visible.size();i++){
            var e=visible.get(first+i);
            var job=e.job();
            var result=e.note()!=null?e.machine().getDefaultInstance():job.products().getFirst();
            // Random rolls and radiopharmacy batches often share a result; distinguish their feeds.
            boolean byInput=job!=null && (job.mode()==Mode.PGNA || job.mode()==Mode.CHECKED) && !job.inputs().isEmpty();
            if(byInput && job.inputs().getFirst().getItems().length>0)result=job.inputs().getFirst().getItems()[0];
            var name=label(result);
            if(byInput && !job.nuclide().isEmpty())name=Component.literal(nuclide(job.nuclide())+" · ").append(name);
            int yy=y+i*ROW;
            boolean selected=current==first+i;
            boolean over=inside(mx,my,x,yy,list,ROW-1);
            g.fill(x,yy,x+list,yy+ROW-1,selected?0xff22485c:over?0xff183749:0xff102332);
            if(selected)g.fill(x,yy,x+2,yy+ROW-1,CYAN);
            g.renderItem(result,x+5,yy+5);
            fit(g,font,name,x+25,yy+3,list-28,selected?CYAN:PAPER);
            var kind=e.note()!=null?msg("note"):e.machine().getDescription();
            fit(g,font,kind,x+25,yy+15,list-28,e.note()!=null?GOLD:MUTED);
            if(over)full=name.copy().append(" · ").append(kind);
        }
        String page=(visible.isEmpty()?0:current+1)+" / "+visible.size();
        g.drawCenteredString(font,page,x+list/2,top+h-20,MUTED);
        int dx=x+list+7,dw=w-list-23;
        g.fill(dx,y,dx+dw,top+h-8,0xff0c1d2b);
        if(visible.isEmpty())paragraph(g,font,msg("empty"),dx+8,y+18,dw-16,46,GOLD);
        else details(g,visible.get(current),dx,y,dw,mx,my);
    }
    private static boolean inside(int mx,int my,int x,int y,int w,int h){
        return mx>=x && mx<x+w && my>=y && my<y+h;
    }
    private void details(GuiGraphics g,Entry entry,int x,int y,int width,int mx,int my){
        var r=entry.job();
        var machine=entry.machine().getDefaultInstance();
        g.fill(x,y,x+width,y+24,0xff1b3e4e);
        if(machine.getItem() instanceof net.minecraft.world.item.BlockItem bi
                && com.nucleolab.oncology.StationTop.needed(bi.getBlock().defaultBlockState())){
            g.pose().pushPose();
            g.pose().translate(x+8,y+9,0);
            g.pose().scale(.625f,.625f,1);
            g.renderItem(machine,0,0);
            g.pose().popPose();
        }else g.renderItem(machine,x+5,y+4);
        fit(g,font,machine.getHoverName(),x+25,y+8,width-30,PAPER);
        if(inside(mx,my,x,y,width,24))tooltip=machine;
        if(entry.note()!=null){
            var note=entry.note();
            var text=Component.translatable(note.key());
            int bottom=top+h-13;
            if(!note.materials().isEmpty()){
                int count=note.materials().size();
                int cell=Math.min(26,(width-10)/count);
                fit(g,font,msg("build"),x+6,bottom-34,width-12,CYAN);
                for(int i=0;i<count;i++){
                    var choices=note.materials().get(i).getItems();
                    if(choices.length!=0)renderItem(g,choices[(cycle/40)%choices.length],x+5+i*cell,bottom-22,cell-1,mx,my,null);
                }
                bottom-=38;
            }
            if(!note.examples().isEmpty()){
                int cells=Math.min(note.examples().size(),(width-10)/20);
                int offset=cycle/40*cells;
                for(int i=0;i<cells;i++){
                    var example=note.examples().get((offset+i)%note.examples().size());
                    int px=x+6+i*20;
                    g.fill(px-1,bottom-19,px+17,bottom-1,INK);
                    g.renderItem(example,px,bottom-18);
                    if(inside(mx,my,px-1,bottom-19,18,18))tooltip=example;
                }
                fit(g,font,msg("examples"),x+6,bottom-32,width-12,GOLD);
                bottom-=36;
            }
            paragraph(g,font,text,x+6,y+29,width-12,bottom-y-30,PAPER);
            return;
        }
        String costs=r.fe()+" FE   ·   "+r.ticks()+" t"+(r.water()>0?"   ·   "+r.water()+" mB":"");
        if(!r.nuclide().isEmpty())costs+="   ·   "+nuclide(r.nuclide());
        fit(g,font,Component.literal(costs),x+6,y+29,width-10,GOLD);
        if(inside(mx,my,x,y+25,width,15))full=Component.literal(costs);
        fit(g,font,msg("inputs"),x+6,y+44,width-10,MUTED);
        ItemStack feed=ItemStack.EMPTY;
        int count=r.inputs().size();
        if(count==0)fit(g,font,msg(r.water()>0?"water":"air"),x+8,y+61,width-14,CYAN);
        for(int i=0;i<count;i++){
            var options=r.inputs().get(i).getItems();
            if(options.length==0)continue;
            var stack=options[(cycle/36)%options.length];
            if(i==0)feed=stack;
            int cell=(width-8)/count;
            renderItem(g,stack,x+5+i*cell,y+55,cell-2,mx,my,null);
        }
        fit(g,font,msg(r.mode()==Mode.PGNA?"roll":"outputs"),x+6,y+81,width-10,GREEN);
        int foot=top+h-21;
        int slots=r.products().size();
        int room=Math.max(1,(foot-y-119)/23);
        int cols=Math.max(Math.ceilDiv(slots,room),Math.min(2,slots));
        boolean odds=r.mode()==Mode.PGNA;
        // Compact slots show the probability below the icon, never on top of the next row.
        if(odds && (width-8)/cols<98)cols=slots;
        int cell=(width-8)/cols;
        for(int i=0;i<slots;i++){
            String chance=odds?FieldPhysics.pgnaPercent(i,feed.is(Field.TAIL.get()))+"%":null;
            renderItem(g,r.products().get(i),x+5+(i%cols)*cell,y+92+(i/cols)*23,cell-2,mx,my,chance);
        }
        int sy=y+94+23*Math.ceilDiv(slots,cols)+(odds && cell<98?9:0);
        var note=msg("note."+(entry.smelting()?"smelt":r.mode().key()));
        paragraph(g,font,note,x+6,sy,width-12,Math.max(10,foot-sy-2),PAPER);
        if(inside(mx,my,x,sy,width,foot-sy))full=note;
        var id=Component.literal(entry.id().toString());
        fit(g,font,id,x+6,foot,width-12,MUTED);
        if(inside(mx,my,x,foot,width,12))full=id;
    }
    private static String nuclide(String id){
        int n=0;
        while(n<id.length() && Character.isLetter(id.charAt(n)))n++;
        if(n<1 || n>=id.length())return id;
        return id.substring(0,1).toUpperCase(Locale.ROOT)+id.substring(1,n)+"-"+id.substring(n);
    }
    private static Component label(ItemStack stack){
        String isotope=ProcessIndex.isotope(stack);
        return isotope.isEmpty()?stack.getHoverName():Component.literal(nuclide(isotope));
    }
    private void renderItem(GuiGraphics g,ItemStack item,int x,int y,int w,int mx,int my,String chance){
        g.fill(x,y,x+w,y+21,0xff193244);
        boolean named=chance==null?w>=66:w>=96;
        int icon=named?x+2:x+(w-16)/2;
        g.renderItem(item,icon,y+2);
        g.renderItemDecorations(font,item,icon,y+2);
        if(named){
            int space=chance==null?0:font.width(chance)+5;
            fit(g,font,label(item),x+22,y+6,w-25-space,PAPER);
            if(chance!=null)g.drawString(font,chance,x+w-space,y+6,CYAN,false);
        }else if(chance!=null)g.drawCenteredString(font,chance,x+w/2,y+21,CYAN);
        if(inside(mx,my,x,y,w,21))tooltip=item;
    }
}
