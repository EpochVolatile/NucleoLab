package com.nucleolab.physics.progression;

import java.util.*;

/** Distinct achievements are shared. Neither currency nor item claims are part of a union. */
public final class Honours {
    private final Set<String> entries=new HashSet<>();
    private final Map<String,Integer> totals=new HashMap<>();
    private int wings;
    public boolean add(String key){
        if(!entries.add(key))return false;
        int split=key.indexOf('/');
        if(split>0)totals.merge(key.substring(0,split),1,Integer::sum);
        if(key.startsWith("show/")||key.startsWith("beam/")||key.startsWith("care/")){
            if(has("show/particle")&&(has("show/cloud")||has("show/bubble")))wings|=1;
            if(has("show/honour")&&has("show/oklo"))wings|=2;
            if(has("show/healer")&&count("care")>0)wings|=4;
            if(has("show/movie")&&has("beam/ssrf")&&has("beam/heps"))wings|=8;
            if(has("show/polar")&&has("show/abyss")&&has("show/burst"))wings|=16;
        }
        return true;
    }
    public boolean merge(Honours other){
        boolean changed=false;
        for(String key:other.entries)changed|=add(key);
        return changed;
    }
    public int wings(){return wings;}
    public boolean has(String key){return entries.contains(key);}
    public Set<String> entries(){return Collections.unmodifiableSet(entries);}
    public Set<String> ids(String group){
        var set=new HashSet<String>();
        for(String key:entries)if(key.startsWith(group+"/"))set.add(key.substring(group.length()+1));
        return set;
    }
    public int count(String group){return totals.getOrDefault(group,0);}
    public int lessons(){
        int n=0;
        for(int b=1;b<=8;b*=2)if(has("lesson/"+b))n|=b;
        return n;
    }
    public int points(){
        return count("lesson")*5+count("exp")*2+count("nuclide")+count("quiz")+count("care")*4+
               count("works")*3+count("drill")*3+count("collection")*2+count("standard")*2+count("metrology")*2;
    }
    public static double recovery(double base,boolean equipped){return equipped?Math.min(1,base*1.12):base;}
    public static double decaySeconds(long ticks,String isotope,boolean equipped){
        return ticks/20.0*(equipped&&Set.of("mo99","tc99m","f18","i131","lu177","ga68").contains(isotope)?.9:1);
    }
    public int rank(){int n=points();return n>=80?3:n>=20?2:n>=5?1:0;}
}
