package com.nucleolab.museum;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.*;
import net.minecraft.network.codec.*;
import net.minecraft.world.item.ItemStack;
import static com.nucleolab.museum.Museum.*;

/** Only display fields travel with the object. No player UUID, health records or precise coordinates. */
public record Stamp(String kind, String source, String author, long acquired, double primary, double secondary, int mode) {
    public static final Codec<Stamp> CODEC = RecordCodecBuilder.create(i->i.group(
            Codec.string(1,48).fieldOf("kind").forGetter(Stamp::kind),
            Codec.string(1,48).fieldOf("source").forGetter(Stamp::source),
            Codec.string(0,64).fieldOf("name").forGetter(Stamp::author),
            Codec.LONG.fieldOf("tick").forGetter(Stamp::acquired),
            Codec.DOUBLE.fieldOf("value").forGetter(Stamp::primary),
            Codec.DOUBLE.fieldOf("second").forGetter(Stamp::secondary),
            Codec.INT.fieldOf("mode").forGetter(Stamp::mode)
    ).apply(i,Stamp::new));
    public static final StreamCodec<RegistryFriendlyByteBuf,Stamp> STREAM=ByteBufCodecs.fromCodec(CODEC).cast();
    public boolean valid(){
        return piece()!=null && source.matches("[a-z0-9_]{1,48}") && author.length()<=64
                && Double.isFinite(primary) && Double.isFinite(secondary);
    }
    public Piece piece(){return Piece.find(kind);}
    public static Stamp relic(Piece kind){return new Stamp(kind.id(),"legacy","",-1,0,0,0);}
    public static Stamp study(Piece kind){return new Stamp(kind.id(),"study","",-1,0,0,0);}
    public ItemStack item(){
        var s=piece().blank();
        s.set(STAMP.get(),this);
        return s;
    }
    public static Stamp read(ItemStack item){
        if(item.isEmpty())return null;
        var stamp=item.get(STAMP.get());
        var form=Piece.original(item);
        if(stamp!=null && stamp.valid() && (stamp.piece()==form || item.is(stamp.piece().blank().getItem())))
            return stamp;
        return form==null?null:relic(form);
    }
    public Component title(){
        if(piece()==Piece.HONOUR && mode>=0 && mode<5 && !source.equals("study"))
            return piece().title().copy().append(" · ").append(text("case."+mode));
        return piece().title();
    }
    public Component credit(){
        if(acquired<0)return text(source.equals("study")?"sample":"unrecorded");
        if(author.isEmpty())return text("automated",acquired/24000+1);
        return text("credit",author,acquired/24000+1,
                String.format(Locale.ROOT,"%02d:%02d",(acquired/1000+6)%24,acquired%1000*60/1000));
    }
    public static String format(double v){
        if(v==0)return "0";
        if(Math.abs(v)<.01 || Math.abs(v)>100000)return String.format(Locale.ROOT,"%.2e",v);
        return String.format(Locale.ROOT,"%.2f",v).replaceAll("\\.?0+$","");
    }
    public Component values(){return text("measure."+source,format(primary),format(secondary));}
}
