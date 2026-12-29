package com.nucleolab.physics.climate;

/** Service observations in a teaching village, not an air-quality or emissions certification. */
public final class TownEvolution {
    public static final int RADIUS=16, INTERVAL=40, DEMO=6, TOWN=30;
    public static final int IRRIGATION_TICKS=24_000, WATER_RADIUS=64;
    public static final double CLEAR_PM=5;
    private TownEvolution() {}

    public enum Grade { VILLAGE, DEMONSTRATION, SCIENCE }
    public enum Need { RESIDENT, HEAT, AIR, CARE, LIGHT, READY, SLEEP }
    public record Services(int adults,boolean heated,double pm,boolean clear,boolean care,boolean lights) {
        public boolean clean(){return clear&&Double.isFinite(pm)&&pm>=0&&pm<=CLEAR_PM;}
        public Need need(){
            if(adults<=0)return Need.RESIDENT;
            if(!heated)return Need.HEAT;
            if(!clean())return Need.AIR;
            if(!care)return Need.CARE;
            return lights?Need.READY:Need.LIGHT;
        }
    }
    /** Grades fall more slowly than services. Benefits stop with the first failed inspection. */
    public record State(int points,Grade grade) {
        public State {
            points=Math.clamp(points,0,TOWN);
            if(points==0)grade=Grade.VILLAGE;
            else if(points>=TOWN)grade=Grade.SCIENCE;
            else if(points>=DEMO&&(grade==null || grade==Grade.VILLAGE))grade=Grade.DEMONSTRATION;
            else if(grade==null)grade=Grade.VILLAGE;
            if(grade==Grade.SCIENCE&&points<20)grade=Grade.DEMONSTRATION;
        }
        public State next(Need need){
            return need==Need.SLEEP?this:new State(points+(need==Need.READY?1:-2),grade);
        }
        public Grade active(Need need){return need==Need.READY?grade:Grade.VILLAGE;}
        public int percent(){return points*100/TOWN;}
    }
    public static final State START=new State(0,Grade.VILLAGE);
    public static double cropChance(Grade grade,boolean watered){
        return cropChance(grade)+(watered&&grade!=Grade.VILLAGE?.05:0);
    }
    public static double cropChance(Grade grade){
        return switch(grade){case VILLAGE->0;case DEMONSTRATION->.12;case SCIENCE->.25;};
    }
}
