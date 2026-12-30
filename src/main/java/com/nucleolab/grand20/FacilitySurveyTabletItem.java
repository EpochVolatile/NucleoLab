package com.nucleolab.grand20;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.team.Access;
import com.nucleolab.team.AccessPolicy;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.nobel.BlueprintScaleInspectorItem;
import com.nucleolab.radiation.RadiationContent;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Survival Nuclear Facility Diagnostics Survey Tablet (20.0.0):
 * Chunk-safe +-16 m scan counting nearby 1:1 Monumental Consoles, NucleoLab Machines,
 * and live ambient dose rate — helping survival players audit mega-campuses cleanly!
 */
public final class FacilitySurveyTabletItem extends Item {
    public FacilitySurveyTabletItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            BlockPos origin = player.blockPosition();
            int monuments = 0;
            int machines = 0;
            // Visit only already-loaded block entities. A private controller must not be
            // detectable by subtracting two nearby surveys. Never request a chunk ticket.
            if(player instanceof ServerPlayer viewer){
                var source=viewer.serverLevel().getChunkSource();
                for(int x=(origin.getX()-16)>>4;x<=(origin.getX()+16)>>4;x++){
                    for(int z=(origin.getZ()-16)>>4;z<=(origin.getZ()+16)>>4;z++){
                        var chunk=source.getChunkNow(x,z);
                        if(chunk==null)continue;
                        for(var be:List.copyOf(chunk.getBlockEntities().values())){
                            var at=be.getBlockPos();
                            if(be.isRemoved() || Math.abs(origin.getX()-at.getX())>16 || Math.abs(origin.getZ()-at.getZ())>16
                                    || at.getY()<origin.getY()-6 || at.getY()>origin.getY()+10)continue;
                            if(!Access.equipment(be)
                                    || Access.right(viewer,at)==AccessPolicy.Right.HIDDEN)continue;
                            if(BlueprintScaleInspectorItem.kindFor(be)!=null)monuments++;
                            if(be instanceof LabMachine)machines++;
                        }
                    }
                }
            }
            double rate = player.getData(RadiationContent.RADIATION).rate().total();
            if (player instanceof ServerPlayer sp) {
                GuideProgress.observeGrand20(sp, 6);
            }
            player.displayClientMessage(Component.translatable("g20.nucleolab.tablet.read",
                    monuments, machines, String.format(Locale.ROOT, "%.2f", rate)), false);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        tips.add(Component.translatable("g20.nucleolab.tablet.tip").withStyle(ChatFormatting.GOLD));
    }
}
