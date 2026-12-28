package com.nucleolab.accelerator;

import com.nucleolab.physics.engfrontier.MedicalCyclotronSimulator.IsotopeTarget;
import com.nucleolab.sample.SampleContent;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** An individual Minecraft sample carries its own history. Numeric activity is independent
 * of the accelerated discovery animation on ordinary nuclide items. */
public record ClinicalBatch(UUID id,String isotope,long epoch,double mbq,double halfMinutes,int stage) {
    public static final int TARGET=1, VIAL=2, CHECKED=3;
    static final Codec<ClinicalBatch> CODEC=RecordCodecBuilder.create(b->b.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(ClinicalBatch::id),
            Codec.STRING.fieldOf("isotope").forGetter(ClinicalBatch::isotope),
            Codec.LONG.fieldOf("epoch").forGetter(ClinicalBatch::epoch),
            Codec.DOUBLE.fieldOf("mbq").forGetter(ClinicalBatch::mbq),
            Codec.DOUBLE.fieldOf("half_minutes").forGetter(ClinicalBatch::halfMinutes),
            Codec.intRange(TARGET,CHECKED).fieldOf("stage").forGetter(ClinicalBatch::stage)
    ).apply(b,ClinicalBatch::new));
    static final StreamCodec<ByteBuf,ClinicalBatch> STREAM=StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,ClinicalBatch::id, ByteBufCodecs.STRING_UTF8,ClinicalBatch::isotope,
            ByteBufCodecs.VAR_LONG,ClinicalBatch::epoch, ByteBufCodecs.DOUBLE,ClinicalBatch::mbq,
            ByteBufCodecs.DOUBLE,ClinicalBatch::halfMinutes, ByteBufCodecs.VAR_INT,ClinicalBatch::stage,
            ClinicalBatch::new);

    public static ClinicalBatch start(IsotopeTarget target,long tick,double gbq) {
        String isotope=switch(target) {
            case F18_FDG -> "f18";
            case GA68_SOLID -> "ga68";
            case AC225_ALPHA -> "ac225";
        };
        return new ClinicalBatch(UUID.randomUUID(),isotope,tick,1000*gbq,target.halfLifeMin,TARGET);
    }
    public double activity(long tick) {
        return com.nucleolab.physics.oncology.Theranostics.Isotope.vial(mbq,halfMinutes,tick-epoch);
    }
    public ItemStack capsule() {
        return mark(IrradiatedCapsuleItem.of(isotope,"cyclotron",mbq));
    }
    public ItemStack vial(double recovery) {
        return new ClinicalBatch(id,isotope,epoch,mbq*recovery,halfMinutes,VIAL).mark(SampleContent.sample(isotope));
    }
    public ItemStack check(ItemStack vial) {
        return new ClinicalBatch(id,isotope,epoch,mbq,halfMinutes,CHECKED).mark(vial.copyWithCount(1));
    }
    public boolean matches(ItemStack stack) {
        var sample=stack.get(SampleContent.COMPONENT.get());
        return sample!=null && isotope.equals(sample.primaryNuclideId());
    }
    public static ClinicalBatch read(ItemStack stack) {
        return stack.get(AcceleratorContent.CLINICAL_BATCH.get());
    }
    private ItemStack mark(ItemStack stack) {
        stack.set(AcceleratorContent.CLINICAL_BATCH.get(),this);
        stack.set(DataComponents.CUSTOM_NAME,Component.translatable("facility.nucleolab.batch."+stage,
                isotope.equals("f18") && stage>TARGET ? "F-18 FDG" : isotope, id.toString().substring(0,7),epoch));
        return stack;
    }
}
