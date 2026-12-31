package com.nucleolab.sample;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.AutomationPorts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

import static com.nucleolab.sample.SampleContent.*;

public final class NuclideAnalyzerBlockEntity extends BlockEntity implements MenuProvider {
    private final ItemStackHandler samples = new ItemStackHandler(1) {
        @Override public int getSlotLimit(int slot) { return 1; }

        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(SAMPLE.get()) && stack.has(COMPONENT.get());
        }

        @Override protected void onContentsChanged(int slot) {
            if (level != null && !level.isClientSide) {
                NuclideSampleItem.update(getStackInSlot(slot), level.getGameTime());
                setChanged();
            }
        }
    };
    private final AutomationPorts automation = new AutomationPorts(this, samples, i -> true,
            i -> samples.getStackInSlot(i).get(COMPONENT.get()) != null
                    && samples.getStackInSlot(i).get(COMPONENT.get()).identified());
    public AutomationPorts automation() { return automation; }


    public NuclideAnalyzerBlockEntity(BlockPos pos, BlockState state) {
        super(ENTITY.get(), pos, state);
    }

    public ItemStackHandler samples() { return samples; }

    public void refresh() {
        if (level == null || level.isClientSide) return;
        var stack = samples.getStackInSlot(0);
        var sample = stack.get(COMPONENT.get());
        if (sample != null && level.getGameTime() - sample.lastUpdatedGameTime() >= 20) {
            stack.set(COMPONENT.get(),sample.atTime(level.getGameTime(),com.nucleolab.team.Collective.benefit(this,4)));
            setChanged();
        }
    }

    public boolean identify(ServerPlayer player) {
        if (level != player.serverLevel() || isRemoved() || !player.canInteractWithBlock(worldPosition, 4.0)) return false;
        var stack = samples.getStackInSlot(0);
        var sample = stack.get(COMPONENT.get());
        if (sample == null || !stack.is(SAMPLE.get())) return false;
        var result = sample.atTime(level.getGameTime(),com.nucleolab.team.Collective.benefit(this,4)).identify();
        stack.set(COMPONENT.get(), result);
        setChanged();
        GuideProgress.identified(player, result);
        if(com.nucleolab.team.Progression.calibration.getAsBoolean()){
            boolean valid=com.nucleolab.metrology.InstrumentService.current(this);
            player.sendSystemMessage(com.nucleolab.team.Collective.text("analysis",
                    com.nucleolab.team.Collective.text(valid?"checked":"analyzer"),
                    Math.round(com.nucleolab.physics.progression.InstrumentCheck.display(result.remainingFraction()*10000,valid))/100.0));
        }
        player.displayClientMessage(Component.translatable("analyzer.nucleolab.identified", stack.getHoverName()), true);
        return true;
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        refresh();
        return new NuclideAnalyzerMenu(id, inventory, worldPosition);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.put("samples", samples.serializeNBT(lookup));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        if (tag.contains("samples")) samples.deserializeNBT(lookup,com.nucleolab.server.SavedValues.fixedSlots(tag.getCompound("samples"),samples));
    }
}
