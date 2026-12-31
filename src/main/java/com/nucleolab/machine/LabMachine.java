package com.nucleolab.machine;

import com.nucleolab.sample.NuclideSampleComponent;
import com.nucleolab.geometry.FittingIndex;
import com.nucleolab.sample.NuclideSampleItem;
import com.nucleolab.sample.SampleContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

public abstract class LabMachine extends BlockEntity implements MenuProvider {
    final MachineMenu.Layout layout;
    private boolean sampleBench;
    public final void installSampleBench() { sampleBench=true; setChanged(); }
    protected final boolean sampleBench() { return sampleBench; }

    protected final boolean sampleReady(boolean valid, ServerPlayer player, String route) {
        if(!sampleBench || valid && stack(1).isEmpty())return true;
        if(player!=null)player.displayClientMessage(Component.translatable("facility.nucleolab.need."+route),true);
        return false;
    }
    protected final void reportSample(String route,String reading) {
        if(!sampleBench)return;
        var page=new ItemStack(net.minecraft.world.item.Items.PAPER);
        page.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
                Component.translatable("facility.nucleolab.report."+route,reading));
        items.extractItem(0,1,false);
        items.setStackInSlot(1,page);
    }
    protected final ItemStackHandler items;
    private final AutomationPorts automation;

    protected LabMachine(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineMenu.Layout layout) {
        super(type, pos, state);
        this.layout = layout;
        items = new ItemStackHandler(layout.ports.size()) {
            @Override public int getSlotLimit(int slot) { return 1; }
            @Override public boolean isItemValid(int slot, ItemStack stack) {
                return accessible(slot) && acceptsPort(slot,stack);
            }
            @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return accessible(slot) ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
            }
            @Override protected void onContentsChanged(int slot) {
                if (level instanceof ServerLevel server) {
                    NuclideSampleItem.update(getStackInSlot(slot), server.getGameTime());
                    slotChanged(slot);
                    setChanged();
                }
            }
        };
        automation = new AutomationPorts(this, items, i -> true, i -> layout.ports.get(i).canExtract()
                && (!(this instanceof com.nucleolab.fuel.SpentFuelRackBlockEntity)
                || com.nucleolab.fuel.SpentFuelAssemblyItem.cooled(stack(i))));
    }

    @Override public void onLoad() {
        super.onLoad();
        FittingIndex.loaded(this);
    }

    @Override public void setRemoved() {
        FittingIndex.removed(this);
        super.setRemoved();
    }

    @Override public void onChunkUnloaded() {
        FittingIndex.removed(this);
        super.onChunkUnloaded();
    }

    public final AutomationPorts automation() { return automation; }
    public final ItemStackHandler inventory() { return items; }
    protected final ItemStack stack(int slot) { return items.getStackInSlot(slot); }
    protected final NuclideSampleComponent sample(int slot) { return stack(slot).get(SampleContent.COMPONENT.get()); }

    public static boolean acceptsSample(ItemStack stack, String... ids) {
        var sample = stack.get(SampleContent.COMPONENT.get());
        if (!stack.is(SampleContent.SAMPLE.get()) || sample == null) return false;
        for (String id : ids) if (id.equals(sample.primaryNuclideId())) return true;
        return false;
    }

    protected void slotChanged(int slot) {}
    /** Dedicated stations may narrow a shared bench port without blocking retrieval. */
    protected boolean acceptsPort(int slot,ItemStack stack){
        return layout.ports.get(slot).accepts().test(stack) && acceptsInput(slot,stack);
    }
    protected boolean acceptsInput(int slot,ItemStack stack){return true;}
    protected boolean accessible(int slot) { return true; }
    protected void tick(ServerLevel level) {}
    protected void observe(ServerPlayer player) {}
    protected boolean press(ServerPlayer player, int button) { return false; }
    protected abstract int reading(int index);
    protected int reading(Player viewer, int index) { return reading(index); }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    protected final MachineMenu through(int id,Inventory inv,LabMachine target) {
        return new MachineMenu(layout,id,inv,worldPosition,target);
    }

    @Override public MachineMenu createMenu(int id, Inventory inv, Player player) {
        return new MachineMenu(layout, id, inv, worldPosition, this);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        sampleBench=tag.getBoolean("SampleBench");
        if (tag.contains("items")) {
            var saved=tag.getCompound("items");
            // Keep the original slot when adding the cyclotron outlet or the SANS specimen holder.
            if ((this instanceof com.nucleolab.engfrontier.MedicalCyclotronBlockEntity
                    || this instanceof com.nucleolab.precision.NeutronOpticsBlockEntity) && saved.getInt("Size")==1) {
                saved=saved.copy();
                saved.putInt("Size",2);
            }
            items.deserializeNBT(registries,com.nucleolab.server.SavedValues.fixedSlots(saved,items));
        }
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if(sampleBench)tag.putBoolean("SampleBench",true);
        tag.put("items", items.serializeNBT(registries));
    }
}
