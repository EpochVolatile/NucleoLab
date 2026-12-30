package com.nucleolab.museum;

import com.nucleolab.physics.collider.StandardModelParticle;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import static com.nucleolab.museum.Museum.*;

/** The first 17 entries follow the particle names, never persistent ordinal numbers. */
public enum Piece {
    UP(0xFFB663), DOWN(0xFF8353), CHARM(0xE894FF), STRANGE(0xE579BA), TOP(0xFFE989), BOTTOM(0xF07452),
    ELECTRON(0x82EDFF), MUON(0x48E9BC), TAU(0x94B2FF), ELECTRON_NEUTRINO(0x73D5FF),
    MUON_NEUTRINO(0x67F4D9), TAU_NEUTRINO(0xAAA1FF),
    PHOTON(0xFFDC67), GLUON(0xFFA363), W_BOSON(0xBB90FF), Z_BOSON(0x7E9CFF), HIGGS_BOSON(0xFFE5AA),
    CLOUD(0x96EDFF), BUBBLE(0xFFCE8A), OKLO(0xF7B565), HONOUR(0xFFE586), HEALER(0xFF7764),
    TOWN(0x49D7AE), POLAR(0xA8BEFF), ABYSS(0x58B0FF), MOVIE(0x72E6F7), BURST(0xFFAD68), BOULE(0xA2ADFF),
    LICENSE(0x80DFEA), COMMISSION(0xFFC45A), LOG(0x84AFFE), JOURNAL(0xFF9A72);

    public final int color;
    Piece(int color){this.color=color;}
    // Collectible studies in the permanent exhibition. Personal paperwork can only be mounted
    // as an original, never printed from the archive or distributed as a tour sample.
    public static final List<Piece> ALL=Arrays.stream(values()).filter(p->!p.originalOnly()).toList();
    private boolean originalOnly(){return this==LICENSE || this==COMMISSION || this==LOG || this==JOURNAL;}
    public String id(){return name().toLowerCase(Locale.ROOT);}
    public static Piece find(String key){
        for(var entry:values())if(entry.id().equals(key))return entry;
        return null;
    }
    public Component title(){return text("piece."+id());}
    public boolean particle(){return ordinal()<StandardModelParticle.ALL.size();}
    public boolean film(){return this==CLOUD || this==BUBBLE;}
    public ItemStack blank(){
        if(particle())return PARTICLE.toStack();
        if(film())return FRAME.toStack();
        return this==HONOUR?MEDAL.toStack():STUDY.toStack();
    }
    /** Unlabelled artefacts from existing saves have no evidence about their finder. */
    public static Piece original(ItemStack stack){
        if(stack.is(com.nucleolab.medicine.MedicineContent.OPERATOR_LICENSE_BADGE.get()))return LICENSE;
        if(stack.is(com.nucleolab.engineering.Engineering.PROOF.get()))return COMMISSION;
        if(stack.is(com.nucleolab.field.Field.LOG.get()))return LOG;
        if(stack.is(com.nucleolab.field.Field.NOTES.get()))return JOURNAL;
        if(stack.is(com.nucleolab.history.HistoryContent.GABON_URANINITE_CORE.get()))return OKLO;
        if(stack.is(com.nucleolab.oncology.Clinic.PENNANT.get().asItem()))return HEALER;
        if(stack.is(com.nucleolab.town.Town.ORBIT.get().asItem()))return TOWN;
        if(stack.is(com.nucleolab.expedition.Polar.PLATE.get().asItem()) && com.nucleolab.expedition.Polar.full(stack))return POLAR;
        if(stack.is(com.nucleolab.ocean.SeaLab.TRACE.get()))return ABYSS;
        if(stack.is(com.nucleolab.orbital.Orbit.CHART.get()) && stack.has(com.nucleolab.orbital.Orbit.SKY.get()))return BURST;
        if(stack.is(com.nucleolab.orbital.Orbit.GEM.get()))return BOULE;
        if(stack.is(com.nucleolab.xfel.Xfel.MOVIE.get()))return MOVIE;
        return null;
    }
}
