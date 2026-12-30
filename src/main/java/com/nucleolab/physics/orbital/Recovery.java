package com.nucleolab.physics.orbital;

/** Local training overlay. A physical trip interrupts the exercise immediately.
 * No simulated controls may bypass a real repair or award power or materials. */
public record Recovery(Cause cause,boolean practice,int step,int mistakes) {
    public enum Cause { NONE, WING, POWER, XENON, HARDWARE }
    public enum Action { SHED, RESERVE, INSPECT, RESET }
    public static final Recovery CLEAR=new Recovery(Cause.NONE,false,0,0);
    public Recovery{
        if(cause==null||step<0||step>3||mistakes<0||mistakes>99)throw new IllegalArgumentException("Checklist");
    }
    public static Recovery trip(Cause cause,boolean practice){
        return new Recovery(cause,practice,0,0);
    }
    public boolean active(){return cause!=Cause.NONE;}
    public Action recommended(){
        if(step==3)return Action.RESET;
        if(step==2)return Action.INSPECT;
        boolean reserveFirst=cause==Cause.POWER;
        return reserveFirst==(step==0)?Action.RESERVE:Action.SHED;
    }
    public Recovery press(Action action,boolean repaired){
        if(!active())return this;
        if(!practice)return action==Action.RESET && repaired?CLEAR:this;
        if(action!=recommended())return new Recovery(cause,true,step,Math.min(99,mistakes+1));
        if(step>=2 && !repaired)return this;
        return action==Action.RESET?CLEAR:new Recovery(cause,true,step+1,mistakes);
    }
    public String grade(){return mistakes==0?"S":mistakes==1?"A":"B";}
}
