package com.nucleolab.physics.progression;

/** Game ticks. Readout error must never enter the simulated dose or any safety interlock. */
public final class InstrumentCheck {
    public static final int TERM=72000;
    private InstrumentCheck(){}
    public static boolean valid(long epoch,long now){return epoch>=0&&now>=epoch&&now-epoch<TERM;}
    public static double display(double reading,boolean checked){return checked?reading:reading*1.025;}
    public static int coordinate(int x,boolean checked){return checked?x:Math.floorDiv(x,4)*4+2;}
}
