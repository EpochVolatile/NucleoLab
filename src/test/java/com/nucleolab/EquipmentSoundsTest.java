package com.nucleolab;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class EquipmentSoundsTest {
    private static final Path ROOT=Path.of(System.getProperty("nucleolab.projectRoot","."));
    private static final Path ASSETS=ROOT.resolve("src/main/resources/assets/nucleolab");
    private static JsonObject read(Path file)throws IOException{
        return JsonParser.parseString(Files.readString(file)).getAsJsonObject();
    }
    @Test void alignedCopiesShareOneEffectsGain(){
        assertEquals(0f,com.nucleolab.physics.feedback.Drive.loopGain(0));
        for(int n=1;n<=6;n++)assertEquals(1f,n*com.nucleolab.physics.feedback.Drive.loopGain(n),1e-6f);
    }
    @Test void everyEffectHasLocalSubtitlesAndPlayableMonoVorbisPages() throws IOException {
        var catalog=read(ASSETS.resolve("sounds.json"));
        var names=new HashSet<String>();
        var lang=ROOT.resolve("src/generated/resources/assets/nucleolab/lang");
        var cn=read(lang.resolve("zh_cn.json"));
        var en=read(lang.resolve("en_us.json"));
        for(var entry:catalog.entrySet()){
            var event=entry.getValue().getAsJsonObject();
            String subtitle=event.get("subtitle").getAsString();
            assertTrue(en.has(subtitle)&&cn.has(subtitle),subtitle);
            for(var sound:event.getAsJsonArray("sounds")){
                String key=sound.getAsString();
                assertTrue(key.startsWith("nucleolab:"),key);
                String name=key.substring("nucleolab:".length())+".ogg";
                names.add(name);
                var b=ByteBuffer.wrap(Files.readAllBytes(ASSETS.resolve("sounds").resolve(name)))
                        .order(ByteOrder.LITTLE_ENDIAN);
                boolean last=false;
                long frames=0;
                int pages=0;
                while(b.hasRemaining()){
                    assertFalse(last,name);
                    int start=b.position();
                    assertEquals(0x5367674f,b.getInt(),name);
                    assertEquals(0,b.get(),name);
                    last=(b.get()&4)!=0;
                    frames=b.getLong();
                    b.position(start+26);
                    int segments=Byte.toUnsignedInt(b.get()),bytes=0;
                    for(int n=0;n<segments;n++)bytes+=Byte.toUnsignedInt(b.get());
                    if(pages++==0){
                        assertEquals(1,b.get(b.position()));
                        assertEquals(0x62726f76,b.getInt(b.position()+1),name);
                        assertEquals(0x7369,b.getShort(b.position()+5),name);
                        assertEquals(1,b.get(b.position()+11),name);
                        assertEquals(44100,b.getInt(b.position()+12),name);
                    }
                    b.position(b.position()+bytes);
                }
                assertTrue(last && frames>0 && pages>1,name);
            }
        }
        assertFalse(names.isEmpty());
        try(var files=Files.list(ASSETS.resolve("sounds"))){
            files.filter(p->p.toString().endsWith(".ogg")).forEach(p->assertTrue(names.contains(p.getFileName().toString())));
        }
    }
}
