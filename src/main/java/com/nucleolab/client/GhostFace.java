package com.nucleolab.client;

/** Accept only four distinct unit corners on the expected outer plane. */
final class GhostFace {
    private GhostFace() {}
    static boolean unit(int[] packed,int axis,int step){
        if(packed.length%4!=0||packed.length<12)return false;
        int stride=packed.length/4,corners=0;
        for(int i=0;i<packed.length;i+=stride){
            if(Float.intBitsToFloat(packed[i+axis])!=(step>0?1:0))return false;
            float a=Float.intBitsToFloat(packed[i+(axis+1)%3]);
            float b=Float.intBitsToFloat(packed[i+(axis+2)%3]);
            if((a!=0&&a!=1)||(b!=0&&b!=1))return false;
            corners|=1<<((int)a*2+(int)b);
        }
        return corners==15;
    }
}
