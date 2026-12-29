package com.nucleolab.fuel;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.process.ProcessRecipe;
import com.nucleolab.machine.PoweredMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** One item per port. A complete, valid input set and empty output ports are required on every powered tick. */
abstract class FuelProcessor extends PoweredMachine {
    private final int inputs;
    private int progress;
    private ProcessRecipe current;

    FuelProcessor(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineMenu.Layout layout, int inputs) {
        super(type, pos, state, layout);
        this.inputs = inputs;
    }

    @Override protected final boolean acceptsPort(int slot,ItemStack stack) {
        return slot<inputs && ProcessRecipe.allowed(level,getBlockState().getBlock(),slot,stack);
    }

    @Override protected final void slotChanged(int slot) { progress = 0; }

    @Override protected final void work(ServerLevel world) {
        boolean paid = advance(world);
        drive(world,paid);
    }

    protected void drive(ServerLevel world, boolean paid) {}

    private boolean advance(ServerLevel world) {
        if(stack(0).isEmpty())return false;
        for (int i=inputs;i<items.getSlots();i++)if(!stack(i).isEmpty())return false;
        var recipe=inputs==1?ProcessRecipe.find(world,getBlockState().getBlock(),stack(0)):
                ProcessRecipe.find(world,getBlockState().getBlock(),stack(0),stack(1),stack(2));
        if(recipe==null)return false;
        if(current!=null && recipe!=current || progress>=recipe.ticks())progress=0;
        current=recipe;
        int debit=recipe.specification().debit(progress);
        if(debit>0 && !spend(debit))return false;
        progress++;
        if(progress==recipe.ticks()){
            for(int i=0;i<recipe.products().size();i++)items.setStackInSlot(inputs+i,recipe.products().get(i).copy());
            for(int i=0;i<inputs;i++)items.setStackInSlot(i,ItemStack.EMPTY);
        } else setChanged();
        return true;
    }

    @Override protected final int reading(int index) {
        if(index!=0)return input().getEnergyStored();
        int scale=inputs==1?GasCentrifugeBlockEntity.TICKS:VitrificationKilnBlockEntity.TICKS;
        return current==null?progress:progress*scale/current.ticks();
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putInt("progress", progress);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        progress = Math.clamp(tag.getInt("progress"), 0, 71999);
    }
}
