package com.nucleolab.guide;

import com.google.gson.JsonParser;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.frontier.NuclearQuizBank;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 22.1.0 Permanent Automated Asset, Texture, Mineable-Tag & Bilingual Schema Guard:
 * Runs in JUnit on every build to guarantee zero missing PNG textures, zero malformed PNG sizes,
 * 100% block mineable-tool tag coverage across all 242+ blocks, 100% exact en_us/zh_cn key parity,
 * and 100% localization of all 130 Quiz questions and all 42 True 1:1 Monuments!
 */
final class AssetAndSchemaIntegrityTest {
    private static final Path ROOT = Path.of(System.getProperty("nucleolab.projectRoot", "."));
    private static final Path GEN = ROOT.resolve("src/generated/resources");
    private static final Path TEX = ROOT.resolve("src/main/resources/assets/nucleolab/textures");

    @Test
    void instrumentSkinsResolveEveryFaceOfTheirSharedChassis() throws IOException {
        Path blocks = GEN.resolve("assets/nucleolab/models/block");
        try (var files = Files.list(blocks)) {
            for (var file : files.filter(p -> p.toString().endsWith(".json")).toList()) {
                var skin = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
                if (!skin.has("parent")) continue;
                String parent = skin.get("parent").getAsString();
                if (!parent.startsWith("nucleolab:instrument/")) continue;
                Path path = blocks.getParent().resolve(parent.substring("nucleolab:".length()) + ".json");
                var chassis = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                var keys = new HashSet<>(chassis.getAsJsonObject("textures").keySet());
                keys.addAll(skin.getAsJsonObject("textures").keySet());
                for (var part : chassis.getAsJsonArray("elements")) {
                    for (var face : part.getAsJsonObject().getAsJsonObject("faces").entrySet()) {
                        var texture = face.getValue().getAsJsonObject().get("texture").getAsString();
                        assertTrue(keys.contains(texture.substring(1)), file + " unresolved " + texture);
                    }
                }
            }
        }
    }

    @Test
    void everyGeneratedModelTextureExistsAndIsCrisp16x16Png() throws IOException {
        List<String> missing = new ArrayList<>();
        int modelsChecked = 0;
        try (var walk = Files.walk(GEN.resolve("assets/nucleolab/models"))) {
            for (Path mf : walk.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
                modelsChecked++;
                var obj = JsonParser.parseString(Files.readString(mf)).getAsJsonObject();
                var textures = obj.getAsJsonObject("textures");
                if (textures == null) continue;
                for (var entry : textures.entrySet()) {
                    if (!entry.getValue().isJsonPrimitive()) continue;
                    String val = entry.getValue().getAsString();
                    if (val.startsWith("nucleolab:")) {
                        String rel = val.substring("nucleolab:".length()) + ".png";
                        if (!Files.exists(TEX.resolve(rel))) {
                            missing.add(GEN.relativize(mf) + " -> " + val);
                        }
                    }
                }
            }
        }
        assertTrue(modelsChecked >= 630, "Expected >= 630 generated models, got " + modelsChecked);
        assertTrue(missing.isEmpty(), "Missing texture PNGs referenced by models:\n" + String.join("\n", missing));

        List<String> badDim = new ArrayList<>();
        int pngCount = 0;
        try (var walk = Files.walk(TEX)) {
            for (Path png : walk.filter(p -> p.toString().endsWith(".png")).sorted().toList()) {
                pngCount++;
                String rel = TEX.relativize(png).toString().replace('\\', '/');
                byte[] hdr = Files.readAllBytes(png);
                if (hdr.length < 24 || hdr[0] != (byte) 0x89 || hdr[1] != 0x50 || hdr[2] != 0x4E || hdr[3] != 0x47) {
                    badDim.add(rel + ": invalid PNG header");
                    continue;
                }
                int w = ByteBuffer.wrap(hdr, 16, 4).getInt();
                int h = ByteBuffer.wrap(hdr, 20, 4).getInt();
                if (!rel.startsWith("models/armor/") && (w != 16 || h != 16)) {
                    badDim.add(rel + ": " + w + "x" + h);
                }
            }
        }
        assertTrue(pngCount >= 529, "Expected >= 529 PNG textures, got " + pngCount);
        assertTrue(badDim.isEmpty(), "Non-16x16 PNGs found:\n" + String.join("\n", badDim));
    }

    @Test
    void everyBlockWithLootTableHasMineableToolTag() throws IOException {
        Set<String> tagged = new HashSet<>();
        Path mineableDir = GEN.resolve("data/minecraft/tags/block/mineable");
        try (var walk = Files.list(mineableDir)) {
            for (Path tagFile : walk.filter(p -> p.toString().endsWith(".json")).toList()) {
                var arr = JsonParser.parseString(Files.readString(tagFile)).getAsJsonObject().getAsJsonArray("values");
                for (var el : arr) tagged.add(el.getAsString());
            }
        }
        List<String> untagged = new ArrayList<>();
        int blocks = 0;
        try (var walk = Files.list(GEN.resolve("data/nucleolab/loot_table/blocks"))) {
            for (Path lt : walk.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
                blocks++;
                String id = "nucleolab:" + lt.getFileName().toString().replace(".json", "");
                if (!tagged.contains(id)) untagged.add(id);
            }
        }
        assertTrue(blocks >= 242, "Expected >= 242 block loot tables, got " + blocks);
        assertTrue(untagged.isEmpty(), "Blocks missing ANY minecraft:mineable/* tool tag: " + untagged);
    }

    @Test
    void exactBilingualParityAndAll130QuizAnd42MonumentsLocalized() throws IOException {
        var en = JsonParser.parseString(Files.readString(GEN.resolve("assets/nucleolab/lang/en_us.json"))).getAsJsonObject();
        var zh = JsonParser.parseString(Files.readString(GEN.resolve("assets/nucleolab/lang/zh_cn.json"))).getAsJsonObject();
        assertEquals(en.keySet(), zh.keySet(), "en_us.json and zh_cn.json must have 100% identical key sets!");
        assertTrue(en.size() >= 5060, "Expected >= 5060 matched bilingual keys, got " + en.size());

        assertEquals(130, NuclearQuizBank.QUESTIONS.size(), "Expected EXACT 130 Quiz questions");
        for (var q : NuclearQuizBank.QUESTIONS) {
            String p = String.format("quiz.nucleolab.q%02d.", q.id());
            for (String suffix : List.of("prompt", "c0", "c1", "c2", "c3", "explain")) {
                assertTrue(en.has(p + suffix) && !en.get(p + suffix).getAsString().isBlank(), "Missing EN " + p + suffix);
                assertTrue(zh.has(p + suffix) && !zh.get(p + suffix).getAsString().isBlank(), "Missing ZH " + p + suffix);
            }
        }
        assertEquals(42, MonumentalKind.values().length, "Expected EXACT 42 True 1:1 Monuments");
        for (var kind : MonumentalKind.values()) {
            String key = "ui2.nucleolab.mono." + kind.id;
            assertTrue(en.has(key) && zh.has(key), "Missing MonumentalKind translation: " + key);
        }
    }
}
