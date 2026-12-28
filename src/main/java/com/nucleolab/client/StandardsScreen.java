package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import static com.nucleolab.client.LabUi.*;

/** Keep the slots accessible for inspection, but never show a qualified result on a broken rig. */
abstract class StandardsScreen extends MachineScreen {
    StandardsScreen(MachineMenu menu,Inventory inv,Component title,String code) {
        super(menu,inv,title,code,true);
    }

    protected abstract void measurement(GuiGraphics g,float partial);

    @Override protected final void instrument(GuiGraphics g,float partial) {
        measurement(g,partial);
        if (v(5)==5 || v(5)==6) {
            boolean busy=v(5)==6;
            String key=busy?"collect":v(7)==1?"empty":"load";
            var msg=Component.translatable("met.nucleolab.station."+key);
            g.fill(11,108,139,146,INK);
            g.fill(149,29,310,141,INK);
            label(g,msg,155,53,147,busy?CYAN:GOLD);
            if (busy) {
                g.fill(157,82,300,89,LINE);
                g.fill(157,82,157+143*v(6)/100,89,CYAN);
                label(g,fmt("%d %%",v(6)),157,96,143,PAPER);
            }
            caption(g,msg);
            return;
        }
        if (v(5)!=2) return;
        g.fill(11,103,139,146,INK);
        g.fill(149,29,310,141,INK);
        g.fill(153,36,156,119,ALERT);
        var name=BuiltInRegistries.BLOCK.byId(v(9)).getName();
        label(g,Component.translatable("met.nucleolab.station.fault"),14,114,120,ALERT);
        label(g,Component.translatable("hall.nucleolab.offline"),14,130,120,MUTED);
        label(g,name,164,46,138,GOLD);
        label(g,fmt("X  %d",v(6)),164,65,135,PAPER);
        label(g,fmt("Y  %d",v(7)),164,81,135,PAPER);
        label(g,fmt("Z  %d",v(8)),164,97,135,PAPER);
        caption(g,Component.translatable("met.nucleolab.station.part",name,v(6),v(7),v(8)));
    }
}
