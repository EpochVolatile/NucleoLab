package com.nucleolab.oncology;

import com.mojang.serialization.Codec;
import com.nucleolab.server.SavedValues;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nucleolab.physics.oncology.Exposure.Lesion;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.entity.LivingEntity;

public record Report(UUID patient, String name, long episode, Lesion lesion, int stage, String modality,
                     double reading, double contrast, String treatment) {
    static final Codec<Report> CODEC=RecordCodecBuilder.create(b->b.group(
        UUIDUtil.CODEC.fieldOf("id").forGetter(Report::patient),
        Codec.STRING.fieldOf("name").forGetter(Report::name),
        Codec.LONG.fieldOf("episode").forGetter(Report::episode),
        SavedValues.enumName(Lesion.class).fieldOf("lesion").forGetter(Report::lesion),
        Codec.intRange(1,3).fieldOf("stage").forGetter(Report::stage),
        Codec.STRING.fieldOf("scan").forGetter(Report::modality),
        Codec.doubleRange(-Double.MAX_VALUE,Double.MAX_VALUE).fieldOf("value").forGetter(Report::reading),
        Codec.doubleRange(-Double.MAX_VALUE,Double.MAX_VALUE).fieldOf("contrast").forGetter(Report::contrast),
        Codec.STRING.fieldOf("course").forGetter(Report::treatment)
    ).apply(b,Report::new));
    public boolean current(LivingEntity entity) {
        var h=entity.getData(Clinic.HEALTH);
        return treatment.isEmpty() && patient.equals(entity.getUUID()) && episode==h.episode()
                && lesion==h.lesion() && stage==h.stage();
    }
    public Report completed(String route) {
        return new Report(patient,name,episode,lesion,stage,modality,reading,contrast,route);
    }
}
