package com.nucleolab.climate;

import com.nucleolab.team.Access;
import com.nucleolab.radiation.RadiationContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import static com.nucleolab.climate.ClimateContent.*;
import static com.nucleolab.climate.School.*;

public final class SurveyTool extends Item {
    private final int mode;
    SurveyTool(int mode){super(new Properties().stacksTo(1));this.mode=mode;}
    // Menus on these five endpoints normally consume even a non-empty hand.
    // Resolve only a main-hand wiring gesture ahead of them, including a hit
    // on the cannon's upper shell. All link checks stay in useOn.
    @Override public InteractionResult onItemUseFirst(ItemStack stack,UseOnContext ctx){
        if(mode!=0 || ctx.getHand()!=InteractionHand.MAIN_HAND)return InteractionResult.PASS;
        var level=ctx.getLevel();
        var hit=ctx.getClickedPos();
        var base=level.getBlockState(hit).is(com.nucleolab.NucleoLab.STATION_TOP.get())?hit.below():hit;
        var block=level.getBlockState(base).getBlock();
        if(!(block instanceof com.nucleolab.power.SteamTurbineBlock
                || block instanceof com.nucleolab.plant.GiantTurbineControllerBlock
                || block==com.nucleolab.engineering.Engineering.CANNON.get()
                || block==com.nucleolab.xfel.Xfel.CONSOLE.get()
                || block==com.nucleolab.orbital.Orbit.BRIDGE.get()))return InteractionResult.PASS;
        if(ctx.getPlayer() instanceof ServerPlayer p && (!p.canInteractWithBlock(hit,1)
                || stack!=p.getMainHandItem() || !Access.write(p,base)))return InteractionResult.FAIL;
        return useOn(ctx);
    }
    @Override public InteractionResult useOn(UseOnContext ctx){
        if(!(ctx.getPlayer() instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        if(mode!=0)return InteractionResult.PASS;
        var l=p.serverLevel();var pos=Access.base(l,ctx.getClickedPos());
        if(!l.isLoaded(pos))return InteractionResult.FAIL;
        var be=l.getBlockEntity(pos);
        var stack=ctx.getItemInHand();
        if(ClimateUnit.turbine(be)!=null){
            CustomData.update(DataComponents.CUSTOM_DATA,stack,t->{t.putLong("source",pos.asLong());t.putString("level",l.dimension().location().toString());});
            say(p,"wired",pos.toShortString());
        }else if(be instanceof ClimateUnit u && u.kind.consumer()
                ||be instanceof com.nucleolab.engineering.Works||be!=null&&com.nucleolab.team.Utility.required(be)){
            var tag=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
            boolean ok=tag.contains("source") && l.dimension().location().toString().equals(tag.getString("level"))
                && l.isLoaded(BlockPos.of(tag.getLong("source")))&&Access.write(p,be)&&Access.write(p,BlockPos.of(tag.getLong("source")))
                && (be instanceof ClimateUnit machine?machine.connect(BlockPos.of(tag.getLong("source"))):
                   com.nucleolab.team.Utility.connect(be,BlockPos.of(tag.getLong("source"))));
            say(p,ok?"linked":"power");
        }else{
            if(be instanceof ClimateUnit u && u.kind==Kind.BOILER){learn(p,8);say(p,u.heated()?"district":"boiler");}
            report(p,pos);
        }
        return InteractionResult.CONSUME;
    }
    static {
        InfoPanelNet.registerHandler("carbon_analyzer", (p, pos, btn) -> report(p, p.blockPosition()));
    }

    public static void report(ServerPlayer p,BlockPos pos){
        var l=p.serverLevel();var d=ClimateData.get(l);
        int sources=0;
        var found=new java.util.ArrayList<Component>();
        for(var be:ClimateEvents.nearby(l,pos,24)){
            if(be instanceof ClimateUnit m && (m.kind==Kind.BOILER&&!m.heated()||m.kind==Kind.GENERATOR&&m.burning())
                ||be instanceof AbstractFurnaceBlockEntity && be.getBlockState().getValue(AbstractFurnaceBlock.LIT)){
                if(++sources<=4)found.add(text("source",be.getBlockState().getBlock().getName(),be.getBlockPos().toShortString()));
            }
        }
        double ppm = Math.round(d.ppm() * 100.0) / 100.0;
        long pm = Math.round(d.pm(l, pos));
        double warm = Math.round(com.nucleolab.physics.climate.Atmosphere.warming(d.ppm()) * 100.0) / 100.0;
        int accent = d.stage() == com.nucleolab.physics.climate.Atmosphere.Stage.CLEAR ? InfoPanelNet.GREEN
                : d.stage() == com.nucleolab.physics.climate.Atmosphere.Stage.HAZE ? InfoPanelNet.GOLD : InfoPanelNet.ALERT;
        var meters = java.util.List.of(
                new InfoPanelNet.Meter(Component.literal("CO₂"), Component.literal(ppm + " ppm  (+" + warm + " °C)"),
                        (float) Math.clamp((d.ppm() - 315.0) / 235.0, 0.0, 1.0), accent),
                new InfoPanelNet.Meter(Component.literal("PM2.5"), Component.literal(pm + " / 160"),
                        (float) Math.clamp(pm / 160.0, 0.0, 1.0), pm > 40 ? InfoPanelNet.GOLD : InfoPanelNet.CYAN));
        var lines = new java.util.ArrayList<Component>();
        lines.add(text("report", ppm, pm, text("stage" + d.stage().ordinal()), sources));
        lines.addAll(found);
        var btns = java.util.List.of(new InfoPanelNet.ButtonSpec(1, Component.translatable("stationui.nucleolab.rescan"), true, false));
        if (InfoPanelNet.showInteractive(p, pos, "carbon_analyzer", SCANNER.get().getDescription(),
                text("stage" + d.stage().ordinal()), meters, lines, Component.empty(), accent, btns)) return;
        for (var line : found) p.sendSystemMessage(line);
        say(p,"report",ppm,pm,text("stage"+d.stage().ordinal()),sources);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level l,Player player,InteractionHand hand){
        var stack=player.getItemInHand(hand);
        if(player instanceof ServerPlayer p){
            var pos=p.blockPosition();
            if(mode==0){
                report(p,pos);
                p.getCooldowns().addCooldown(this,30);
            }
            if(mode==2){say(p,"plan");say(p,"chapter2");}
            if(mode==1){
                int i=Math.floorMod(stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt("ore"),7);
                int selected=p.isShiftKeyDown()?(i+1)%7:i;
                if(p.isShiftKeyDown())CustomData.update(DataComponents.CUSTOM_DATA,stack,t->t.putInt("ore",selected));
                var target=target(selected);
                if(p.isShiftKeyDown())say(p,"select",target.getName());
                else{
                    var q=findNatural(p.serverLevel(),pos,target);
                    if(q==null)say(p,missingHint(target),target.getName());
                    else{
                        if(com.nucleolab.team.Progression.calibration.getAsBoolean())
                            p.displayClientMessage(com.nucleolab.team.Collective.text(com.nucleolab.metrology.InstrumentService.current(stack,l.getGameTime())?"checked":"drift"),true);
                        q=com.nucleolab.metrology.InstrumentService.reading(stack,l.getGameTime(),q);
                        double yaw=Math.toDegrees(Math.atan2(pos.getX()-q.getX(),q.getZ()-pos.getZ()));
                        int turn=Math.round(net.minecraft.util.Mth.wrapDegrees((float)yaw-p.getYRot()));
                        say(p,"ore",target.getName(),q.toShortString(),Math.round(Math.sqrt(pos.distSqr(q))),turn);
                    }
                    p.getCooldowns().addCooldown(this,40);
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack,l.isClientSide);
    }
    public static String missingHint(Block target){
        if(target==com.nucleolab.field.Field.BRINE.get())return "missing_salt";
        if(target==com.nucleolab.field.Field.MONAZITE.get())return "missing_shore";
        return "missing";
    }
    public static Block target(int index){
        return switch(Math.floorMod(index,7)){
            case 1->RadiationContent.GALENA.get();
            case 2->RadiationContent.BORAX.get();
            case 3->com.nucleolab.field.Field.MONAZITE.get();
            case 4->com.nucleolab.field.Field.ZIRCON.get();
            case 5->com.nucleolab.field.Field.FLUOR.get();
            case 6->com.nucleolab.field.Field.BRINE.get();
            default->RadiationContent.URANINITE.get();
        };
    }
    public static BlockPos find(ServerLevel l,BlockPos pos,Block block){
        return nearest(l,pos,block,false);
    }
    public static BlockPos findNatural(ServerLevel l,BlockPos pos,Block block){
        return nearest(l,pos,block,true);
    }
    private static BlockPos nearest(ServerLevel l,BlockPos pos,Block block,boolean natural){
        var origin=com.nucleolab.field.DepositBlock.NATURAL;
        java.util.function.Predicate<net.minecraft.world.level.block.state.BlockState> candidate=
                state->state.is(block)&&(!natural||state.hasProperty(origin)&&state.getValue(origin));
        BlockPos best=null;double dist=96*96+1;
        for(int dx=-6;dx<=6;dx++)for(int dz=-6;dz<=6;dz++){
            int x=(pos.getX()>>4)+dx,z=(pos.getZ()>>4)+dz;
            var chunk=l.getChunkSource().getChunkNow(x,z);
            if(chunk==null)continue;
            var sections=chunk.getSections();
            for(int i=0;i<sections.length;i++){
                var section=sections[i];
                int y=l.getMinBuildHeight()+16*i;
                if(section.hasOnlyAir() || y>pos.getY()+96 || y+15<pos.getY()-96 || !section.maybeHas(candidate))continue;
                for(int a=0;a<16;a++)for(int b=0;b<16;b++)for(int c=0;c<16;c++){
                    if(!candidate.test(section.getBlockState(a,b,c)))continue;
                    BlockPos p=new BlockPos((x<<4)+a,y+b,(z<<4)+c);
                    if(p.distSqr(pos)<dist){dist=p.distSqr(pos);best=p;}
                }
            }
        }
        return best;
    }
}
