package com.nucleolab.machine;

import com.google.common.collect.ArrayTable;
import com.google.common.collect.ForwardingTable;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * The vanilla dense table duplicates the page index in every state. For a field
 * section keep the same canonical lookup that vanilla uses to populate it instead.
 * StateDefinition finishes collecting all states before populating any neighbours.
 */
public final class SectionNeighbours<S> extends ForwardingTable<Property<?>,Comparable<?>,S> {
    public interface Indexed {}
    private final Reference2ObjectArrayMap<Property<?>,Comparable<?>> current;
    private final Map<Map<Property<?>,Comparable<?>>,S> states;
    private volatile Table<Property<?>,Comparable<?>,S> materialized;

    public SectionNeighbours(Reference2ObjectArrayMap<Property<?>,Comparable<?>> current,
                             Map<Map<Property<?>,Comparable<?>>,S> states){
        this.current=current;
        this.states=states;
    }

    @Override public S get(Object key,Object value){
        var complete=materialized;
        if(complete!=null)return complete.get(key,value);
        if(!(key instanceof Property<?> property)||!(value instanceof Comparable<?> v))return null;
        var before=current.get(property);
        if(before==null||before.equals(v))return null;
        var next=current.clone();
        next.put(property,v);
        return states.get(next);
    }

    // StateHolder's setters use only get(). If another integration needs a whole
    // table, expose the same row/column layout and mutation semantics as vanilla.
    @Override protected synchronized Table<Property<?>,Comparable<?>,S> delegate(){
        if(materialized==null){
            Table<Property<?>,Comparable<?>,S> table=HashBasedTable.create();
            current.forEach((key,old)->{
                for(var value:key.getPossibleValues())
                    if(!old.equals(value))table.put(key,value,get(key,value));
            });
            materialized=ArrayTable.create(table);
        }
        return materialized;
    }
}
