package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.frontier.HallConsole;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

abstract class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    private final String code;
    private final boolean withCaption;
    private Component caption;
    private LabButton power,selector;

    private Component station() {
        int type=menu.hall(7),mode=menu.hall(8),a=menu.hall(9),b=menu.hall(10),c=menu.hall(11);
        var alarm=Component.translatable("facility.nucleolab.alarm."+menu.hall(12));
        if(menu.hall(12)>0 && type!=3)return alarm;
        return switch(type) {
            case 21 -> fmt("%s · %.5f MHz",new String[]{"¹¹Li⁺","¹³²Sn¹⁰⁺","p̄"}[a],b/1e6);
            case 22 -> fmt("⁶⁰Co · CMN   %d mK   %.1f%%",a,b/10.);
            case 23 -> fmt("%s · Δτ = 9.95 s",a==0?"UCN 877.75 s":Readout.text("in_beam"));
            case 24 -> a==0?fmt("ALPHA-g   ↓ %d   ↑ %d",b,c):fmt("1S → 2S  · 243 nm");
            case 25 -> fmt("%s%d  ·  #%06x",mode==0?"A":"B",a+1,c);
            case 26 -> fmt("²²⁹Th · CaF₂   148.38 nm  #%06x",c);
            case 27 -> fmt("W%02d   %s  ·  %s",mode+1,new String[]{"¹⁴C","²⁶Al","²⁴⁴Pu","¹⁰Be"}[a],b>0?b+" a":"—");
            case 28 -> fmt("LH₂  #%04d  %s",a,mode!=0?"◀":c>0?"✦":"");
            case 29 -> fmt("%d m   q %.4f–%.4f Å⁻¹",a,b/1e5,c/1e5);
            case 30 -> fmt("γ  #%06x  ·  %.1f kGy",c,b/10.);
            case 31 -> fmt("W  #%06x   %d → %d%%",c,a,b);
            case 32 -> fmt("FLiBe #%06x  IV/III %d  Xe %d pcm",c,a,b);
            case 33 -> fmt("Ge %d/16 · BI %.1e",a,b*1e-6);
            case 1 -> fmt("F-18 #%07x · %.2f MBq · %d s",c,a/100.,b);
            case 3 -> fmt("SPECT %d° · ",mode==0?180:90).copy().append(menu.hall(12)>0?alarm:fmt("Tc #%07x · %.2f MBq",c,a/100.));
            case 5,6 -> fmt("%s · %d MeV · %d µA",type==5?"SRF":"SRF → RAMP",a,b);
            case 7 -> c==0 ? Component.translatable("facility.nucleolab.info.7",new String[]{"O-18","Zn-68","Ra-226"}[a])
                    : Component.translatable("facility.nucleolab.lot",String.format(Locale.ROOT,"%07x",c));
            case 8 -> fmt("%s %d m · %d µs · Δλ/λ %.3f%%",mode==0?"INS":"NPD",a,b,c/10000.);
            case 9 -> fmt("%s · %.1f mA · τ %d s",mode==0?"XAS":"XRD",a/10.,b);
            case 10 -> a==0?Component.translatable("facility.nucleolab.info.10"):fmt("PAR · PRHR · %d MW",b);
            case 11 -> c!=0?Readout.line("cask", c):Component.translatable("facility.nucleolab.info.11");
            default -> Component.translatable("facility.nucleolab.info."+type);
        };
    }
    private final java.util.List<LabButton> hallControls = new java.util.ArrayList<>();

    MachineScreen(MachineMenu menu, Inventory inv, Component title, String code) {
        this(menu, inv, title, code, false);
    }

    MachineScreen(MachineMenu menu, Inventory inv, Component title, String code, boolean withCaption) {
        super(menu, inv, title);
        this.withCaption = withCaption;
        this.code = code;
        imageWidth = menu.sideBySide() ? 318 : 304;
        imageHeight = 226;
    }

    @Override protected void init() {
        imageHeight = withCaption && height >= 270 ? 262 : 226;
        super.init();
        hallControls.clear();
        if (menu.hasHallPanel()) {
            power = addRenderableWidget(new LabButton(leftPos + imageWidth - 67, topPos + 4, 59, 17,
                    Component.empty(), false, b -> {
                if (minecraft != null && minecraft.gameMode != null)
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId,
                            menu.hall(0) == HallConsole.STOPPED ? HallConsole.RESTART : HallConsole.STOP);
            }));
            selector=addRenderableWidget(new LabButton(leftPos+imageWidth-126,topPos+4,56,17,
                    Component.empty(),false,b->{
                if(minecraft!=null && minecraft.gameMode!=null)
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId,HallConsole.SELECT);
            }));
            selector.visible=false;
            power.visible = false;
        }
    }

    /** Keep explanatory text out of the player inventory (y=143..219). */
    protected final void caption(GuiGraphics g, Component text) {
        caption = text;
        if (imageHeight > 226) {
            g.fill(8, 222, imageWidth - 8, 256, INK);
            paragraph(g, font, text, 12, 224, imageWidth - 24, 30, PAPER);
        } else {
            label(g, Component.translatable("ui.nucleolab.expand_hint"), 154, 128, 150, CYAN);
        }
    }

    protected final LabButton control(int x, int y, int width, int height, Component text, int id) {
        var button = addRenderableWidget(new LabButton(leftPos + x, topPos + y, width, height, text, false, b -> {
            if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }));
        if (menu.hasHallPanel()) hallControls.add(button);
        return button;
    }

    protected final int v(int index) { return menu.value(index); }

    protected final boolean empty(int slot) { return !menu.getSlot(slot).hasItem(); }

    protected static Component fmt(String format, Object... args) {
        return Component.literal(String.format(Locale.ROOT, format, args));
    }

    protected final void label(GuiGraphics g, Component text, int x, int y, int width, int color) {
        fit(g, font, text, x, y, width, color);
    }

    protected final void center(GuiGraphics g, Component text, int x, int y, int width, int color) {
        label(g, text, x - Math.min(font.width(text), width) / 2, y, width, color);
    }

    protected final void note(GuiGraphics g, Component heading, Component body) {
        label(g, heading, 189, 135, 100, GOLD);
        paragraph(g, font, body, 189, 149, 100, 63, PAPER);
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        if (power != null) {
            int state = menu.hall(0);
            power.visible = state != HallConsole.DESK;
            power.active = state != HallConsole.MISSING && state != HallConsole.WAITING;
            power.setMessage(Component.translatable(!power.active ? "hall.nucleolab.locked"
                    : state == HallConsole.STOPPED
                    ? "hall.nucleolab.restart" : "hall.nucleolab.stop"));
        }
        boolean disabled = menu.hall(0) == HallConsole.MISSING || menu.hall(0) == HallConsole.WAITING
                || menu.hall(0) == HallConsole.STOPPED;
        if(selector!=null) {
            int type=menu.hall(7);
            selector.visible=selector.active=!disabled && (type==1||type==3||type==4||type==8||type==9||type==11||type==25||type==27||type==28||type==29||type==33
                    || type==10 && (menu.hall(9)>0||menu.hall(12)==8));
            if(selector.visible)selector.setMessage(Component.translatable("facility.nucleolab.btn."+
                    (type==4&&menu.hall(8)==1?"confirm":Integer.toString(type))));
        }
        for (var button : hallControls) button.visible = button.active = !disabled;
        updateControls();
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
        if (menu.hall(0) != HallConsole.DESK && isHovering(6,2,imageWidth - 76,21,mouseX,mouseY)) {
            var detail = Component.translatable("hall.nucleolab.info", title, menu.hall(5),
                    Component.translatable("hall.nucleolab." + Direction.from2DDataValue(menu.hall(6)).getName()));
            if(menu.hall(7)>0)detail.append("\n").append(station());
            g.renderTooltip(font,font.split(detail,Math.min(width - 32,240)),mouseX,mouseY);
        }
        if (aux(0) > 0 && isHovering(6,2,imageWidth - 12,21,mouseX,mouseY)) {
            var design = com.nucleolab.fusionlab.FusionDesign.values()[aux(0)-1];
            var tip = title.copy().append("\n")
                    .append(Component.translatable("fusionlab.nucleolab.design." + design.name()))
                    .append("\n").append(equipment()).append("\n")
                    .append(Component.translatable("fusionlab.nucleolab.aux.help",
                            Component.translatable("hall.nucleolab." + Direction.from2DDataValue(aux(14)).getName())));
            g.renderTooltip(font,font.split(tip, Math.min(width - 32,250)), mouseX,mouseY);
        }
        if (caption != null && (imageHeight == 226
                ? isHovering(149, 125, 160, 16, mouseX, mouseY)
                : isHovering(8, 222, imageWidth - 16, 34, mouseX, mouseY))) {
            g.renderTooltip(font, font.split(caption, Math.min(250, width - 32)), mouseX, mouseY);
        }
    }

    protected void updateControls() {}

    @Override protected final void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        panel(g, leftPos, topPos, imageWidth, imageHeight);
        g.pose().pushPose();
        g.pose().translate(leftPos, topPos, 0);
        if (menu.slots.isEmpty()) {
            g.fill(8, 26, 162, 219, INK);
            g.fill(167, 26, 310, 219, INK);
        } else if (menu.sideBySide()) {
            g.fill(8, 26, 142, 219, INK);
            g.fill(147, 26, 311, 139, INK);
        } else {
            g.fill(8, 26, 296, 123, INK);
            g.fill(182, 128, 296, 219, INK);
        }
        int state = menu.hall(0);
        if (state == HallConsole.MISSING || state == HallConsole.WAITING || state == HallConsole.STOPPED)
            maintenance(g,state);
        else {
            instrument(g,partial);
            if(menu.hall(7)>=21&&menu.hall(12)>0&&menu.hall(12)<=33){
                g.fill(10,90,140,111,INK);
                label(g,Component.translatable("lab.nucleolab.preview"),12,96,126,GOLD);
            }
        }
        for (var slot : menu.slots) {
            int x = slot.x - 1, y = slot.y - 1;
            boolean port = slot.index < menu.portCount();
            g.fill(x, y, x + 18, y + 18, 0xff08131e);
            g.renderOutline(x, y, 18, 18, port ? CYAN : LINE);
            if (port) g.renderOutline(x - 3, y - 3, 24, 24, LINE);
        }
        g.pose().popPose();
    }

    private void maintenance(GuiGraphics g, int state) {
        var direction = Component.translatable("hall.nucleolab." + Direction.from2DDataValue(menu.hall(6)).getName());
        int color = state == HallConsole.MISSING ? ALERT : GOLD;
        paragraph(g,font,title,13,40,123,38,PAPER);
        label(g,Component.translatable("hall.nucleolab.members",menu.hall(5)),13,87,123,MUTED);
        label(g,Component.translatable("hall.nucleolab.base",direction),13,106,123,CYAN);
        paragraph(g,font,Component.translatable("hall.nucleolab.help." + state),13,129,123,52,PAPER);
        g.fill(154,34,157,122,color);
        var block = BuiltInRegistries.BLOCK.byId(menu.hall(4));
        if (state == HallConsole.MISSING && block != null) {
            g.renderItem(block.asItem().getDefaultInstance(),164,39);
            label(g,block.getName(),186,43,118,PAPER);
        } else {
            label(g,Component.translatable("hall.nucleolab.state." + state),164,43,139,color);
        }
        if(menu.hall(7)==33 && state==HallConsole.MISSING)
            label(g,Component.translatable("lab.nucleolab.bg"),164,56,139,ALERT);
        if (state != HallConsole.STOPPED) {
            var here = menu.pos();
            label(g,Component.translatable("hall.nucleolab.delta"),164,70,139,MUTED);
            label(g,fmt("X%+d  Y%+d  Z%+d", menu.hall(1)-here.getX(),menu.hall(2)-here.getY(),
                    menu.hall(3)-here.getZ()),164,87,139,CYAN);
        }
        label(g,Component.translatable("hall.nucleolab.offline"),164,108,139,color);
        caption(g,Component.translatable("hall.nucleolab.info",title,menu.hall(5),direction));
    }

    protected Component demonstrationSlot() { return null; }

    protected final Component specimen(String key) {
        return Component.translatable("fusionlab.nucleolab.aux." + key, empty(0)
                ? Component.translatable("fusionlab.nucleolab.aux.empty") : menu.getSlot(0).getItem().getHoverName());
    }

    private int aux(int index) { return menu.auxiliary(index); }

    private Component equipment() {
        var d = com.nucleolab.fusionlab.FusionDesign.values()[aux(0)-1];
        String item = switch (d) {
            case NIF -> "ports";
            case Z -> "banks";
            case CRAFT -> "bays";
            default -> "tiles";
        };
        return Component.translatable("fusionlab.nucleolab.aux.live",aux(4),aux(5),aux(6),aux(7),
                Component.translatable("fusionlab.nucleolab.aux." + item),aux(13));
    }

    protected abstract void instrument(GuiGraphics g, float partial);

    @Override protected final void renderLabels(GuiGraphics g, int mx, int my) {
        int state = menu.hall(0);
        if (state != HallConsole.DESK) {
            int width = imageWidth - 82;
            var status = Component.translatable("hall.nucleolab.state." + state);
            if (state == HallConsole.MISSING || state == HallConsole.WAITING) {
                var block = BuiltInRegistries.BLOCK.byId(menu.hall(4));
                if (state == HallConsole.MISSING && block != null) status.append(" · ").append(block.getName());
                label(g,status,10,3,width,state == HallConsole.MISSING ? ALERT : GOLD);
                label(g,fmt("XYZ   %d   %d   %d",menu.hall(1),menu.hall(2),menu.hall(3)),10,14,width,PAPER);
            } else {
                if(menu.hall(7)>0 && state!=HallConsole.STOPPED) {
                    if(selector.visible)width-=59;
                    label(g,title.copy().append(" · ").append(status),10,3,width,state==HallConsole.LIVE?GREEN:GOLD);
                    label(g,station(),10,14,width,menu.hall(12)>0?ALERT:CYAN);
                    return;
                }
                if (demonstrationSlot() != null) {
                    label(g,title.copy().append(" · ").append(status),10,3,width,state == HallConsole.LIVE ? GREEN : GOLD);
                    label(g,demonstrationSlot(),10,14,width,PAPER);
                    return;
                }
                int w = Math.min(128,font.width(status));
                label(g,title,10,8,width-w-7,PAPER);
                label(g,status,10+width-w,8,w,state == HallConsole.LIVE ? GREEN : GOLD);
            }
            return;
        }
        if (aux(0) > 0) {
            var d = com.nucleolab.fusionlab.FusionDesign.values()[aux(0)-1];
            label(g,Component.translatable("fusionlab.nucleolab.aux.count",d.label,aux(3),aux(2),aux(1)),
                    10,3,imageWidth-20,aux(8)==0 ? GREEN : GOLD);
            if (aux(8)==0) label(g,equipment(),10,14,imageWidth-20,PAPER);
            else {
                var block = BuiltInRegistries.BLOCK.byId(aux(12));
                label(g,Component.translatable("fusionlab.nucleolab.aux."+aux(8),block==null?"?":block.getName())
                        .append(fmt("  XYZ %d %d %d",aux(9),aux(10),aux(11))),10,14,imageWidth-20,ALERT);
            }
            return;
        }
        if (demonstrationSlot() != null) {
            label(g,title,10,3,imageWidth-20,PAPER);
            label(g,demonstrationSlot(),10,14,imageWidth-20,CYAN);
            return;
        }
        if(this instanceof PlantReactorScreen && (v(16)&32768)!=0) {
            int id=((v(16)>>9)&15)-1;
            var types=com.nucleolab.command.VesselGallery.Exhibit.values();
            if(id>=0 && id<types.length) {
                label(g,title,10,3,190,PAPER);
                label(g,Component.translatable("nucleolab.cycle."+types[id].id),10,14,298,CYAN);
                if(v(23)==-3)label(g,fmt("XYZ %d %d %d",v(20),v(21),v(22)),202,3,106,GOLD);
                return;
            }
        }
        int badge = Math.min(82, font.width(code));
        label(g, title, 10, 8, imageWidth - 26 - badge, PAPER);
        label(g, Component.literal(code), imageWidth - 10 - badge, 8, badge, CYAN);
        if (!menu.sideBySide()) label(g, playerInventoryTitle, 13, 130, 160, MUTED);
    }
}
