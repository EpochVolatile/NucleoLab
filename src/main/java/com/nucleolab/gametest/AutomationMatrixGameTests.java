package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.grid.Frame;
import com.nucleolab.grid.Grid;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class AutomationMatrixGameTests {
    private final Set<Block> items=new HashSet<>(), energy=new HashSet<>(), fluids=new HashSet<>();
    private final List<String> errors=new ArrayList<>();
    private final List<ItemStack> samples=new ArrayList<>();
    private int ports, inputs, tanks;
    private String name;

    private void check(boolean ok,String detail) {
        if (!ok && errors.size()<24) errors.add(name+" "+detail);
    }

    @GameTest(template="campus",batch="external_ports",timeoutTicks=300)
    public static void everyRegisteredMachineQuotesAndCommitsTheSameTransfer(GameTestHelper h) {
        new AutomationMatrixGameTests().run(h);
    }

    private void run(GameTestHelper h) {
        var level=h.getLevel();
        for (var item:BuiltInRegistries.ITEM) {
            if (item!=Items.AIR) samples.add(item.getDefaultInstance());
        }
        var sides=new ArrayList<>(List.of(Direction.values()));
        sides.add(null); // unsided access is also requested by networks
        int index=0;
        for (var block:BuiltInRegistries.BLOCK) {
            var key=BuiltInRegistries.BLOCK.getKey(block);
            if (!key.getNamespace().equals(NucleoLab.MODID) || !block.defaultBlockState().hasBlockEntity()) continue;
            var p=h.absolutePos(new BlockPos(3+2*(index%18),5,3+2*(index/18)));
            index++;
            level.setBlock(p,block.defaultBlockState(),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
            if (level.getBlockEntity(p) instanceof Frame f) f.insert(Grid.PACK.toStack());
            boolean tried=false;
            var cached=new ArrayList<IEnergyStorage>();
            for (var side:sides) {
                name=key.getPath()+"/"+side;
                var io=level.getCapability(Capabilities.ItemHandler.BLOCK,p,side);
                var fe=level.getCapability(Capabilities.EnergyStorage.BLOCK,p,side);
                var water=level.getCapability(Capabilities.FluidHandler.BLOCK,p,side);
                if (io!=null) { items.add(block); ports++; test(io,!tried,block==com.nucleolab.engineering.Engineering.STORES.get()); tried=true; }
                if (fe!=null) { energy.add(block); ports++; test(fe); cached.add(fe); }
                if (water!=null) { fluids.add(block); ports++; test(water); }
            }
            level.setBlock(p,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
            for (var fe:cached) check(fe.receiveEnergy(50,false)==0 && fe.extractEnergy(50,false)==0,
                    "removed machine accepted a transfer");
        }
        System.out.println("NucleoLab port matrix machines="+index+" item="+items.size()+" energy="+energy.size()
                +" fluid="+fluids.size()+" exposedSides="+ports+" acceptedSlots="+inputs+" filled="+tanks);
        h.assertTrue(!items.isEmpty() && !energy.isEmpty() && !fluids.isEmpty() && inputs>0 && tanks>0,"No live ports");
        h.assertTrue(errors.isEmpty(),errors.toString());
        h.succeed();
    }

    private void test(IEnergyStorage port) {
        int before=port.getEnergyStored();
        for(int n:new int[]{Integer.MIN_VALUE,-1,0})
            check(port.receiveEnergy(n,false)==0 && port.extractEnergy(n,false)==0,"non-positive FE");
        int quote=port.receiveEnergy(Integer.MAX_VALUE,true);
        check(port.getEnergyStored()==before,"FE quote mutated storage");
        int got=port.receiveEnergy(Integer.MAX_VALUE,false);
        check(quote==got && got>=0 && (got==0 || port.getEnergyStored()>=before),"FE input");
        int charged=port.getEnergyStored();
        check(charged>=0 && charged<=port.getMaxEnergyStored(),"capacity");
        quote=port.extractEnergy(Integer.MAX_VALUE,true);
        check(port.getEnergyStored()==charged,"extraction quote mutated storage");
        got=port.extractEnergy(Integer.MAX_VALUE,false);
        check(quote==got && got>=0 && got<=charged && port.getEnergyStored()==charged-got,"FE output");
    }

    private void test(IFluidHandler port) {
        var wrong=new FluidStack(Fluids.LAVA,1000);
        check(port.fill(wrong,SIMULATE)==0 && port.fill(wrong,EXECUTE)==0,"unrelated lava");
        for(var fluid:BuiltInRegistries.FLUID) {
            if(fluid==Fluids.EMPTY || !fluid.isSource(fluid.defaultFluidState()))continue;
            var sample=new FluidStack(fluid,Integer.MAX_VALUE);
            var before=port.getFluidInTank(0).copy();
            int quote=port.fill(sample,SIMULATE);
            check(FluidStack.matches(before,port.getFluidInTank(0)),"fluid simulation");
            int got=port.fill(sample,EXECUTE);
            check(got==quote && got>=0 && port.getFluidInTank(0).getAmount()<=port.getTankCapacity(0),"fluid input");
            if(got>0)tanks++;
            var filled=port.getFluidInTank(0).copy();
            var expected=port.drain(Integer.MAX_VALUE,SIMULATE);
            check(FluidStack.matches(filled,port.getFluidInTank(0)),"drain simulation");
            check(FluidStack.matches(expected,port.drain(Integer.MAX_VALUE,EXECUTE)),"drain");
        }
    }

    private void test(IItemHandler port,boolean findInput,boolean buildingSupplies) {
        for(int i=0;i<port.getSlots();i++) {
            // Pink glazed terracotta is used in the SMR drawing.
            var junk=new ItemStack(buildingSupplies?Items.ROTTEN_FLESH:Items.PINK_GLAZED_TERRACOTTA,64);
            var prior=port.getStackInSlot(i).copy();
            check(ItemStack.matches(junk,port.insertItem(i,junk,true)) && ItemStack.matches(junk,port.insertItem(i,junk,false))
                    && ItemStack.matches(prior,port.getStackInSlot(i)),"wrong item in slot "+i);
            check(port.extractItem(i,-1,false).isEmpty() && port.extractItem(i,0,false).isEmpty(),"negative extraction");
            if(!findInput || !prior.isEmpty())continue;
            for(var sample:samples) {
                if(sample.isEmpty() || !port.isItemValid(i,sample)) continue;
                var stack=sample.copyWithCount(sample.getMaxStackSize());
                int offered=stack.getCount();
                var quote=port.insertItem(i,stack,true);
                check(port.getStackInSlot(i).isEmpty() && offered==stack.getCount(),"insert simulation");
                var left=port.insertItem(i,stack,false);
                int accepted=offered-left.getCount();
                check(ItemStack.matches(quote,left) && accepted==port.getStackInSlot(i).getCount()
                        && accepted<=port.getSlotLimit(i) && stack.getCount()==offered,"insert conservation "+i);
                if(accepted<=0)continue;
                inputs++;
                check(port.extractItem(i,Integer.MAX_VALUE,true).isEmpty()
                        && port.extractItem(i,Integer.MAX_VALUE,false).isEmpty(),"retrieved a work item in slot "+i);
                port.getStackInSlot(i).setCount(0);
                check(port.getStackInSlot(i).getCount()==accepted,"mutable alias "+i);
                check(ItemStack.matches(stack,port.insertItem(i,stack,false)),"full slot overflow "+i);
                break;
            }
        }
    }
}
