package com.nucleolab.field;

import com.nucleolab.climate.*;
import com.nucleolab.oncology.*;
import com.nucleolab.radiation.*;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import static com.nucleolab.field.Field.*;

public class FieldItem extends Item {
    public FieldItem(Properties p){super(p);}
    @Override public int getBurnTime(ItemStack s,RecipeType<?> type){return this==H2.get()?12800:super.getBurnTime(s,type);}
    @Override public void appendHoverText(ItemStack s,TooltipContext context,List<Component> list,TooltipFlag flag){
        if(this==NI62.get()||this==BATTERY.get()||this==PROBE.get()||this==LOG.get()||this==NOTES.get()||this==RATION.get()
                ||this==DAMAGED.get()||this==SCANNED.get()||this==OPEN.get()||this==CASE.get()||this==CAN.get())
            list.add(Component.translatable(s.getDescriptionId()+".tip").withStyle(net.minecraft.ChatFormatting.AQUA));
    }
    public static boolean powered(ServerPlayer p){return p.getInventory().contains(BATTERY.toStack());}
    @Override public void inventoryTick(ItemStack s,Level world,Entity entity,int slot,boolean selected){
        if(!(entity instanceof ServerPlayer p) || p.tickCount%20!=0)return;
        var l=p.serverLevel();
        if(this==PROBE.get() && selected){
            var r=Survey.scan(l,p.blockPosition());
            boolean cell=powered(p);
            p.displayClientMessage(msg("gamma",Math.round(r.bi()),Math.round(r.tl()),r.bearing(),cell?"∞":s.getMaxDamage()-s.getDamageValue()),true);
            if(!cell && p.tickCount%100==0)s.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);
        }else if(this==BATTERY.get() && p.getInventory().findSlotMatchingItem(s)==slot){
            var held=p.getMainHandItem();
            if(held.is(Clinic.MONITOR.get()))p.displayClientMessage(msg("radon",Math.round(RoomAir.read(l,p.blockPosition()).concentration())),true);
            if(held.is(ClimateContent.SCANNER.get()))p.displayClientMessage(msg("ppm",Math.round(ClimateData.get(l).ppm())),true);
            if(held.is(RadiationContent.GEIGER.get()))p.displayClientMessage(msg("dose",Math.round(1000*p.getData(RadiationContent.RADIATION).rate().total())),true);
        }
    }
}
