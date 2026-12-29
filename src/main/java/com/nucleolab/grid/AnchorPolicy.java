package com.nucleolab.grid;

/** A zero limit disables that class of registrations. Offline time is wall time across saves. */
public final class AnchorPolicy {
    private AnchorPolicy() {}
    public enum State { ACTIVE, NO_POWER, OFFLINE, LIMIT, DISABLED, CLEARED }
    public static State evaluate(boolean enabled,int perPlayer,int perTeam,int ownIndex,int teamIndex,
                                 boolean online,long lastOnline,long now,int minutes) {
        if(!enabled)return State.DISABLED;
        if(ownIndex>=perPlayer || teamIndex>=0 && teamIndex>=perTeam)return State.LIMIT;
        if(!online && (minutes==0 || now<lastOnline || now-lastOnline>=minutes*60_000L))return State.OFFLINE;
        return State.ACTIVE;
    }
    public static int count(int radius){return radius<0?0:(2*radius+1)*(2*radius+1);}
}
