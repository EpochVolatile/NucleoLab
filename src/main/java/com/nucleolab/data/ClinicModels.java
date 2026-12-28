package com.nucleolab.data;

import com.nucleolab.NucleoLab;
import java.util.List;
import net.neoforged.neoforge.client.model.generators.ModelBuilder;

final class ClinicModels {
    static <T extends ModelBuilder<T>> T build(T model,List<int[]> pieces){
        String[] skins={"porcelain","graphite","marine","ion","bronze","screen","banner"};
        for(int i=0;i<skins.length;i++)model.texture("finish"+i,NucleoLab.id("block/clinic_"+skins[i]));
        model.texture("particle",NucleoLab.id("block/clinic_marine"));
        for(int[] b:pieces){
            var element=model.element().from(b[0],b[1],b[2]).to(b[3],b[4],b[5]);
            element.allFaces((f,face)->{
                face.texture("#finish"+b[6]);
                if(b[6]==6 || b[6]==5)face.uvs(0,0,16,16);
            }).end();
        }
        return model;
    }
}
