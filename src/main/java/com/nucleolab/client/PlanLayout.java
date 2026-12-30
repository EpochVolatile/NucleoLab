package com.nucleolab.client;

/** Logical pixels. Keep the bill between the instructions and the two rows of controls. */
record PlanLayout(int left,int top,int w,int h,int divider,int titles,int materials) {
    static final int TURN_KEY=org.lwjgl.glfw.GLFW.GLFW_KEY_V;
    static final int BOOK_BUTTON=58;
    static PlanLayout fit(int screenWidth,int screenHeight){
        int w=Math.min(screenWidth-12,480),h=Math.min(screenHeight-12,282);
        int left=(screenWidth-w)/2,top=(screenHeight-h)/2;
        return new PlanLayout(left,top,w,h,left+Math.min(168,w*36/100),
                Math.max(1,(h-71)/19),Math.max(1,(h-155)/17));
    }
    static HudLayout status(int width,int height){
        return new HudLayout(6,Math.min(height/2+10,height-117),Math.clamp(width/2-22,118,204));
    }
    static HudLayout status(int width,int height,int leftFloor,int rightFloor){
        var normal=status(width,height);
        if(leftFloor<=normal.y())return normal;
        int limit=height-48;
        if(leftFloor+51<=limit)return new HudLayout(6,leftFloor,normal.width());
        if(rightFloor<leftFloor)
            return new HudLayout(width-6-normal.width(),Math.max(normal.y(),rightFloor),normal.width());
        return new HudLayout(6,leftFloor,normal.width());
    }
    static int slice(int current,int step,int height){
        if(step==0)return -1;
        if(current<0)return step<0?height-1:0;
        return Math.floorMod(current+step,height);
    }
}
