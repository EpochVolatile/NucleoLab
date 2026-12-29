package com.nucleolab.client;

import com.nucleolab.light.Feed;
import com.nucleolab.light.FeedMenu;
import com.nucleolab.light.Lighting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.Block;

import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.light.Lighting.say;

public final class FeedScreen extends AbstractContainerScreen<FeedMenu> {
    private LabButton breaker, mode;
    public FeedScreen(FeedMenu menu, Inventory inv, Component title) {
        super(menu,inv,title);
        imageWidth = 308;
        imageHeight = 206;
    }
    @Override protected void init() {
        super.init();
        breaker = addRenderableWidget(new LabButton(leftPos+11,topPos+177,136,19,Component.empty(),false,b -> action(0)));
        mode = addRenderableWidget(new LabButton(leftPos+154,topPos+177,143,19,Component.empty(),false,b -> action(1)));
    }
    private void action(int id) {
        if (minecraft != null && minecraft.gameMode != null)
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);
    }
    @Override protected void renderLabels(GuiGraphics g, int x, int y) {}
    @Override protected void renderBg(GuiGraphics g, float dt, int mx, int my) {
        int x=leftPos, y=topPos, st=menu.v(0);
        int tone=st==Feed.Status.ONLINE.ordinal()?GREEN:st==Feed.Status.LIMIT.ordinal()?ALERT:GOLD;
        panel(g,x,y,imageWidth,imageHeight);
        fit(g,font,title,x+10,y+7,165,PAPER);
        fit(g,font,say("state."+st),x+183,y+7,114,tone);
        breaker.setMessage(say("toggle."+menu.v(8)));
        mode.setMessage(say("mode."+menu.v(9)));

        g.fill(x+10,y+27,x+298,y+75,INK);
        int live = menu.v(4), target = menu.v(3);
        fit(g,font,say("lit",live,target),x+17,y+33,121,PAPER);
        fit(g,font,say("demand",menu.v(5)),x+159,y+33,130,GOLD);
        bar(g,x+17,y+47,272,target==0?0:(double)live/target,tone);
        fit(g,font,say("cable",menu.v(1),menu.v(2)),x+17,y+58,138,MUTED);
        fit(g,font,say("signal",menu.v(13)),x+159,y+58,130,CYAN);

        Block[] lamps={Lighting.STRIP.get(), Lighting.BAY.get(), Lighting.FLOOD.get()};
        for (int k=0;k<lamps.length;k++) {
            int left=x+10+97*k;
            g.fill(left,y+79,left+94,y+103,INK);
            g.renderItem(lamps[k].asItem().getDefaultInstance(),left+3,y+83);
            fit(g,font,say("group."+k,menu.v(10+k)),left+22,y+87,69,menu.v(10+k)>0?PAPER:MUTED);
        }
        fit(g,font,say("supply."+menu.v(7)),x+12,y+111,136,CYAN);
        fit(g,font,say("spent",menu.meter()),x+155,y+111,142,PAPER);
        fit(g,font,say("storage",menu.v(6),Feed.CAPACITY),x+12,y+126,136,MUTED);
        fit(g,font,say("pending",menu.v(14)),x+155,y+126,142,MUTED);
        paragraph(g,font,say(menu.v(9)==1 && st==Feed.Status.EMPTY.ordinal() ? "push" : "help."+st),
                x+12,y+142,284,31,PAPER);
    }
}
