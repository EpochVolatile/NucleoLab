package com.nucleolab.client;

import com.nucleolab.LabClientConfig;
import com.nucleolab.guide.*;
import com.nucleolab.guide.ConstructionBook.Sheet;
import com.nucleolab.guide.Survey.Mark;
import com.nucleolab.machine.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.guide.ConstructionBook.text;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;
import static org.lwjgl.glfw.GLFW.*;

/** One local overlay. No level writes, chunk tickets, synthetic ray hits or saved player data. */
final class Projection {
    private Projection(){}
    private static KeyMapping key(String name,int code){
        return new KeyMapping("draft.nucleolab.key."+name,code,"key.categories.inventory");
    }
    static final KeyMapping MENU=key("plans",GLFW_KEY_J),ROTATE=key("turn",PlanLayout.TURN_KEY),
            UP=key("up",GLFW_KEY_PAGE_UP),DOWN=key("down",GLFW_KEY_PAGE_DOWN),
            ALL=key("all",GLFW_KEY_HOME),STOP=key("stop",GLFW_KEY_END);
    static void register(RegisterKeyMappingsEvent e){
        for(var k:List.of(MENU,ROTATE,UP,DOWN,ALL,STOP))e.register(k);
    }
    static boolean enabled(){return LabClientConfig.PROJECTION.get()&&LabClientConfig.OPACITY.get()>0;}
    static Active active;
    private static boolean pinHeld;
    static final class Active {
        final Sheet sheet;
        final Survey plan;
        final int grade;
        final Survey.Progress progress;
        final ClientLevel level;
        final BlockPos origin;
        final GhostBlocks mesh;
        private int cursor;
        int layer=-1;
        int focus=-1;
        final List<Integer> sockets=new ArrayList<>();
        Active(Sheet sheet,Survey plan,BlockPos origin,int layer){
            this.sheet=sheet;this.plan=plan;this.origin=origin;this.layer=layer;
            grade=com.nucleolab.engineering.Precision.tier(sheet,plan);
            progress=plan.new Progress();
            level=Minecraft.getInstance().level;
            mesh=origin==null?null:new GhostBlocks(plan,origin);
            if(origin!=null){
                var user=Minecraft.getInstance().player;
                if(user!=null && sheet.key().equals("orbital_station"))
                    com.nucleolab.orbital.FlightPlan.of(plan.bearing).advise(user,origin);
                for(int i=0;i<plan.cells.size();i++)if(plan.cells.get(i).socket())sockets.add(i);
                scan();
            }
        }
        boolean visible(int i){return layer<0||plan.cells.get(i).pos().getY()==layer;}
        int index(BlockPos absolute){return origin==null?-1:plan.index(absolute.subtract(origin));}
        BlockPos position(int i){return origin.offset(plan.cells.get(i).pos());}
        void page(int step){
            layer=PlanLayout.slice(layer,step,plan.height);
        }
        void rotate(){active=new Active(sheet,sheet.layout(plan.bearing.getClockWise()),origin,layer);}
        private void read(int i,BlockPos p){
            var expected=plan.cells.get(i).state();
            Mark result=!level.isInWorldBounds(p)||!level.getWorldBorder().isWithinBounds(p)?Mark.OUTSIDE:
                    !level.hasChunkAt(p)?Mark.UNSEEN:Survey.assess(expected,level.getBlockState(p));
            progress.update(i,result);
        }
        void scan(){
            int n=plan.cells.size(),batch=Math.min(n,3072);
            for(int j=0;j<batch;j++){
                read(cursor,position(cursor));
                if(++cursor==n)cursor=0;
            }
            // A placed block under the crosshair updates immediately, even in the largest hall.
            var mc=Minecraft.getInstance();
            focus=-1;
            if(mc.hitResult instanceof BlockHitResult hit&&hit.getType()==HitResult.Type.BLOCK){
                var p=hit.getBlockPos();
                int i=index(p);
                if(i>=0){
                    read(i,p);
                    if(visible(i)&&progress.mark(i)==Mark.WRONG)focus=i;
                }
                var next=p.relative(hit.getDirection());
                i=index(next);
                if(i>=0){
                    read(i,next);
                    if(visible(i)&&focus<0&&progress.mark(i)==Mark.MISSING)focus=i;
                }
            }
            if(focus<0&&mc.player!=null){
                var eye=mc.player.getEyePosition();
                var v=mc.player.getLookAngle();
                double reach=mc.hitResult!=null&&mc.hitResult.getType()!=HitResult.Type.MISS?
                        Math.min(9,mc.hitResult.getLocation().distanceTo(eye)):9;
                for(double d=.10;d<reach;d+=.125){
                    int i=index(BlockPos.containing(eye.add(v.scale(d))));
                    if(i>=0&&visible(i)&&progress.mark(i)==Mark.MISSING){focus=i;break;}
                }
            }
        }
    }
    static void open(String key){
        var mc=Minecraft.getInstance();
        if(mc.player==null||mc.level==null)return;
        if(!enabled()){mc.player.displayClientMessage(text("disabled"),true);return;}
        mc.setScreen(new DrawingScreen(mc.screen,key));
    }
    static void click(InputEvent.InteractionKeyMappingTriggered e){
        if(!e.isUseItem()||active==null||!enabled()||e.getHand()!=InteractionHand.MAIN_HAND)return;
        var mc=Minecraft.getInstance();
        if(mc.screen!=null||mc.level!=active.level||mc.player==null||!mc.player.getMainHandItem().is(GuideContent.NOTEBOOK.get()))return;
        e.setCanceled(true);
        e.setSwingHand(false);
        if(pinHeld)return;
        if(mc.player.isShiftKeyDown()||active.origin!=null){open(null);return;}
        if(mc.hitResult instanceof BlockHitResult hit&&hit.getType()==HitResult.Type.BLOCK&&hit.getDirection()==Direction.UP){
            pinHeld=true;
            active=new Active(active.sheet,active.plan,hit.getBlockPos().above(),active.layer);
        }else mc.player.displayClientMessage(text("place"),true);
    }

    /** Fired after ensureHasSentCarriedItem and before the vanilla placement packet. */
    static void forming(PlayerInteractEvent.RightClickBlock e){
        var mc=Minecraft.getInstance();
        if(!e.getLevel().isClientSide||active==null||active.origin==null||e.getLevel()!=active.level
                ||mc.player!=e.getEntity()||mc.getConnection()==null||!enabled()
                || e.getHand()!=InteractionHand.MAIN_HAND && e.getItemStack().is(com.nucleolab.engineering.Engineering.BOARD.get()))return;
        var root=com.nucleolab.engineering.Trunnion.base(e.getLevel(),e.getPos());
        if(e.getItemStack().is(com.nucleolab.engineering.Engineering.BOARD.get())
                && e.getLevel().getBlockState(root).is(com.nucleolab.engineering.Engineering.CANNON.get())){
            var order=new com.nucleolab.engineering.WorkOrder(root,active.origin,active.plan.bearing,active.sheet.key());
            if(mc.getConnection().hasChannel(order))PacketDistributor.sendToServer(order);
            return;
        }
        if(!(Block.byItem(e.getItemStack().getItem()) instanceof ArcSection))return;
        var ctx=new BlockPlaceContext(mc.player,e.getHand(),e.getItemStack(),e.getHitVec());
        var pos=ctx.getClickedPos();
        int i=active.index(pos);
        if(i<0||!active.visible(i))return;
        var s=active.plan.cells.get(i).state();
        if(!(s.getBlock() instanceof ArcSection)||!e.getItemStack().is(s.getBlock().asItem()))return;
        var die=new SectionHint(pos,Block.getId(s),e.getHand());
        if(mc.getConnection().hasChannel(die)&&die.prepare(mc.player))PacketDistributor.sendToServer(die);
    }
    static void tick(ClientTickEvent.Post ignored){
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null||active!=null&&(mc.level!=active.level||!enabled()))active=null;
        if(active==null||!mc.options.keyUse.isDown())pinHeld=false;
        boolean game=mc.level!=null&&mc.player!=null&&mc.screen==null;
        while(MENU.consumeClick())if(game&&(active!=null||mc.player.isHolding(GuideContent.NOTEBOOK.get())))open(null);
        while(STOP.consumeClick())if(game)active=null;
        while(ROTATE.consumeClick())if(game&&active!=null)active.rotate();
        while(ALL.consumeClick())if(game&&active!=null)active.layer=-1;
        while(UP.consumeClick())if(game&&active!=null)active.page(1);
        while(DOWN.consumeClick())if(game&&active!=null)active.page(-1);
        if(active!=null&&active.origin!=null&&!mc.isPaused())active.scan();
    }
    static Component bearing(Direction d){return text("dir."+d.getName());}
    static Component layer(Survey plan,int layer){return layer<0?text("all"):text("layer",layer+1,plan.height);}
    static Component describe(BlockState s){
        if(s.isAir())return text("clear");
        var label=s.getBlock().getName().copy();
        if(s.getBlock() instanceof ArcSection)label.append(" · "+ArcSection.key(s));
        if(s.hasProperty(HORIZONTAL_FACING))label.append(" · ").append(bearing(s.getValue(HORIZONTAL_FACING)));
        if(s.hasProperty(AXIS))label.append(" · "+s.getValue(AXIS).getName().toUpperCase(Locale.ROOT));
        if(s.hasProperty(SLAB_TYPE))label.append(" · ").append(text("slab."+s.getValue(SLAB_TYPE).getSerializedName()));
        if(s.hasProperty(HALF))label.append(" · ").append(text("slab."+s.getValue(HALF).getSerializedName()));
        if(s.getBlock() instanceof FloorInstrumentBlock&&s.getValue(FloorInstrumentBlock.MODE).front==null)label.append(" · ").append(text("compact"));
        return label;
    }
    static void hud(GuiGraphics g,DeltaTracker time){
        var a=active;
        if(a==null||!enabled())return;
        var mc=Minecraft.getInstance();
        if(mc.options.hideGui||mc.screen!=null||mc.player==null||mc.getDebugOverlay().showDebugScreen())return;
        var font=mc.font;
        var p=a.progress;
        var box=ToastSpace.projection(g.guiWidth(),g.guiHeight());
        int x=box.x(),y=box.y(),w=box.width();
        boolean waiting=a.origin==null;
        int room=g.guiHeight()-48-y;
        if(room<26)return;
        boolean compact=room<(waiting?31:51);
        int h=compact?26:waiting?31:51;
        int accent=waiting?GOLD:p.outside()+p.wrong()>0?ALERT:p.complete()?GREEN:CYAN;
        g.fill(x,y,x+w,y+h,0xda071827);
        g.fill(x,y,x+2,y+h,accent);
        var name=Component.empty().append(a.sheet.title()).append("  ·  ").append(bearing(a.plan.bearing))
                .append("  ·  ").append(layer(a.plan,a.layer));
        if(!compact||waiting)fit(g,font,name,x+7,y+(compact?3:5),w-12,accent);
        if(waiting){
            fit(g,font,text("place"),x+7,y+(compact?14:18),w-12,PAPER);
            return;
        }
        fit(g,font,p.complete()?text("complete"):text("tally",p.correct(),a.plan.total,p.wrong(),p.outside()+p.unknown()),
                x+7,y+(compact?3:16),w-12,p.wrong()>0?ALERT:PAPER);
        int end=(int)((w-12L)*p.correct()/a.plan.total);
        if(!compact){
            g.fill(x+7,y+26,x+w-5,y+28,0xff304858);
            g.fill(x+7,y+26,x+7+end,y+28,accent);
        }
        var info=a.focus>=0?describe(a.plan.cells.get(a.focus).state()):text("origin",a.origin.toShortString());
        if(!p.complete()&&!a.sockets.isEmpty()&&(a.focus<0||p.mark(a.focus)!=Mark.WRONG)){
            int closest=-1;double delta=Double.MAX_VALUE;
            for(int slot:a.sockets)if(p.mark(slot)!=Mark.MATCH){
                double distance=a.position(slot).distToCenterSqr(mc.player.position());
                if(distance<delta){closest=slot;delta=distance;}
            }
            if(closest>=0)info=text("socket",a.position(closest).toShortString());
        }
        if(a.grade>0 && mc.player.getMainHandItem().is(com.nucleolab.engineering.Engineering.BOARD.get()))
            info=com.nucleolab.engineering.Engineering.msg("selectplan",a.grade);
        fit(g,font,info,x+7,y+(compact?14:30),w-12,a.focus>=0&&p.mark(a.focus)==Mark.WRONG?ALERT:GOLD);
        if(!compact)fit(g,font,text("tips",MENU.getTranslatedKeyMessage(),ROTATE.getTranslatedKeyMessage(),UP.getTranslatedKeyMessage(),
                DOWN.getTranslatedKeyMessage(),STOP.getTranslatedKeyMessage()),x+7,y+40,w-12,MUTED);
    }
    static void render(RenderLevelStageEvent event){
        if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_PARTICLES&&active!=null&&active.mesh!=null&&enabled()
                &&active.level==Minecraft.getInstance().level)active.mesh.render(event,active);
    }
}
