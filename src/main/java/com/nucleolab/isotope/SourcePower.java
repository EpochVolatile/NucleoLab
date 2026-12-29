package com.nucleolab.isotope;

import com.nucleolab.team.Access;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;

/** A dock exports FE, production benches only accept FE. Never ask for an unloaded neighbour. */
final class SourcePower extends EnergyStorage {
    private final SourceBench owner;
    SourcePower(SourceBench owner, boolean dock) {
        super(4800, dock ? 0 : 128, dock ? 64 : 0);
        this.owner = owner;
    }

    @Override public int receiveEnergy(int n, boolean simulate) {
        if (owner.isRemoved() || n <= 0) return 0;
        int accepted = super.receiveEnergy(n, simulate);
        if (!simulate && accepted > 0) owner.setChanged();
        return accepted;
    }
    @Override public int extractEnergy(int n, boolean simulate) {
        if (owner.isRemoved() || n <= 0) return 0;
        int sent = super.extractEnergy(n, simulate);
        if (!simulate && sent > 0) owner.setChanged();
        return sent;
    }
    void balance(int amount) {
        if (amount == 0) return;
        if (amount < -energy || amount > capacity - energy) throw new IllegalStateException("FE out of bounds");
        energy += amount;
        owner.setChanged();
    }

    void exchange(ServerLevel level) {
        int budget = canExtract() ? extractEnergy(64, true) : receiveEnergy(128, true);
        for (Direction d : Direction.values()) {
            if (budget <= 0 || owner.isRemoved()) break;
            var p = owner.getBlockPos().relative(d);
            if (!level.isLoaded(p) || canExtract() && !Access.maySupply(owner,p)) continue;
            var peer = level.getCapability(Capabilities.EnergyStorage.BLOCK, p, d.getOpposite());
            if (peer == null) continue;
            if (canExtract() && peer.canReceive()) {
                budget -= extractEnergy(peer.receiveEnergy(budget, false), false);
            } else if (canReceive() && peer.canExtract()) {
                budget -= receiveEnergy(peer.extractEnergy(budget, false), false);
            }
        }
    }
}
