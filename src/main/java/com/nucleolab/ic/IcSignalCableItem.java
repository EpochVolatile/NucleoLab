package com.nucleolab.ic;

import com.nucleolab.fusionlab.FusionFacilityControllerBlockEntity;
import com.nucleolab.particle.CyclotronBlockEntity;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.reactor.PoolReactorControllerBlockEntity;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

/**
 * Shielded Nuclear I&C Signal & Interlock Cable.
 * Right-click a Reactor, Fusion Facility, Cyclotron, or Sensor to record its coordinates,
 * then right-click an RPS Cabinet, Auto-CRDM PID Controller, or Control Room SCADA Console to bind them!
 */
public final class IcSignalCableItem extends Item {
    IcSignalCableItem() {
        super(new Properties().stacksTo(1));
    }

    @Override public InteractionResult useOn(UseOnContext ctx) {
        var level = ctx.getLevel();
        var pos = ctx.getClickedPos();
        var stack = ctx.getItemInHand();
        var player = ctx.getPlayer();
        var be = level.getBlockEntity(pos);
        if (be == null) return InteractionResult.PASS;

        // First: if clicked block accepts a bound link (implemented by WP-43 I&C blocks), bind it!
        if (be instanceof IcLinkTarget target) {
            var link = stack.get(IcContent.IC_LINK_DATA.get());
            if (link == null) {
                if (!level.isClientSide && player != null) {
                    player.displayClientMessage(Component.translatable("ic.nucleolab.cable.empty")
                            .withStyle(ChatFormatting.YELLOW), true);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (!level.isClientSide) {
                if(!(player instanceof net.minecraft.server.level.ServerPlayer user)
                        || !com.nucleolab.team.Access.write(user,pos)
                        || !com.nucleolab.team.Access.write(user,link.pos()))return InteractionResult.FAIL;
                boolean ok = target.bindIcSource(link.pos(), link.kind());
                if (player != null) {
                    player.displayClientMessage(Component.translatable(ok
                            ? "ic.nucleolab.cable.bound" : "ic.nucleolab.cable.too_far",
                            link.x(), link.y(), link.z()).withStyle(ok ? ChatFormatting.GREEN : ChatFormatting.RED), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // Otherwise, if clicked block is a valid I&C source, record its coordinates!
        String kind = null;
        if (be instanceof PlantReactorControllerBlockEntity || be instanceof PoolReactorControllerBlockEntity) {
            kind = "reactor";
        } else if (be instanceof com.nucleolab.metrology.NeutronCalibrationBlockEntity) {
            kind = "neutron_hall";
        } else if (be instanceof FusionFacilityControllerBlockEntity) {
            kind = "fusion";
        } else if (be instanceof CyclotronBlockEntity) {
            kind = "cyclotron";
        } else if (be instanceof IcLinkSource src) {
            kind = src.icSourceKind();
        }
        if (kind != null) {
            if (!level.isClientSide) {
                stack.set(IcContent.IC_LINK_DATA.get(), new IcLinkComponent(pos.getX(), pos.getY(), pos.getZ(), kind));
                if (player != null) {
                    player.displayClientMessage(Component.translatable("ic.nucleolab.cable.recorded",
                            kind, pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.AQUA), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        var link = stack.get(IcContent.IC_LINK_DATA.get());
        if (link == null) {
            tip.add(Component.translatable("ic.nucleolab.cable.tip_empty").withStyle(ChatFormatting.GRAY));
        } else {
            tip.add(Component.translatable("ic.nucleolab.cable.tip_linked",
                    link.kind(), link.x(), link.y(), link.z()).withStyle(ChatFormatting.AQUA));
        }
    }

    public interface IcLinkTarget {
        boolean bindIcSource(net.minecraft.core.BlockPos sourcePos, String kind);
    }

    public interface IcLinkSource {
        String icSourceKind();
    }
}
