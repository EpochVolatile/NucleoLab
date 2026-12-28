package com.nucleolab.physics.radiation;

@FunctionalInterface
public interface ShieldingLookup {
    ShieldingProfile at(int x, int y, int z);
}
