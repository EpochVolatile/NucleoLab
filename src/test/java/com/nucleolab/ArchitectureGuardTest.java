package com.nucleolab;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ArchitectureGuardTest {
    private static final Path ROOT = Path.of(System.getProperty("nucleolab.projectRoot", "."));
    private static final Path SOURCES = ROOT.resolve("src/main/java/com/nucleolab");
    private static final Path GENERATED = ROOT.resolve("src/generated/resources/assets/nucleolab");
    private static final Path TEXTURES = ROOT.resolve("src/main/resources/assets/nucleolab/textures");
    private static final Pattern GAME_IMPORT = Pattern.compile(
            "\\bimport\\s+(?:static\\s+)?(?:net\\.(?:minecraft|neoforged)|com\\.mojang|org\\.lwjgl)\\.");

    @Test
    void physicsIsIndependentOfTheGame() throws IOException {
        var sources = files(SOURCES, ".java");
        assertFalse(sources.isEmpty());
        for (Path source : sources) {
            if (source.startsWith(SOURCES.resolve("physics"))) {
                assertFalse(GAME_IMPORT.matcher(Files.readString(source)).find(), source.toString());
            }
        }
    }

    @Test
    void compiledServerTypesDoNotLinkToClientCode() throws IOException {
        // Class names and descriptors use ASCII within modified UTF-8. Inspect the
        // complete files so signatures, synthetic lambdas and inner classes count too.
        Path classes = Path.of(System.getProperty("nucleolab.classes"));
        var client = classes.resolve("com/nucleolab/client");
        var pattern = Pattern.compile("(net/minecraft/client/|com/mojang/blaze3d/|com/nucleolab/client/)[a-zA-Z0-9_/$]+");
        var artifacts = files(classes, ".class");
        assertTrue(artifacts.contains(classes.resolve("com/nucleolab/NucleoLab.class")));
        int checked = 0;
        for (Path file : artifacts) {
            if (file.startsWith(client)) continue;
            var links = pattern.matcher(Files.readString(file, java.nio.charset.StandardCharsets.ISO_8859_1));
            if (links.find()) fail(file.getFileName() + " links to " + links.group());
            ++checked;
        }
        System.out.println("Server isolation: " + checked + " common classes, no client references");
    }

    @Test
    void clientTypesStayOffTheDedicatedServer() throws IOException {
        for (var source : files(SOURCES, ".java")) {
            if (source.startsWith(SOURCES.resolve("client"))) continue;
            String code = Files.readString(source);
            assertFalse(code.contains("net.minecraft.client.") || code.contains("Minecraft.getInstance()")
                    || code.contains("com.nucleolab.client."), source.toString());
        }
    }

    @Test
    void translationsHaveIdenticalKeysAndNonemptyText() throws IOException {
        var en = read(GENERATED.resolve("lang/en_us.json"));
        var zh = read(GENERATED.resolve("lang/zh_cn.json"));
        assertTrue(en.size() > 0);
        assertEquals(en.keySet(), zh.keySet());
        for (String key : en.keySet()) {
            assertFalse(en.get(key).getAsString().isBlank(), key);
            assertFalse(zh.get(key).getAsString().isBlank(), key);
        }
    }

    @Test
    void everyModelTextureIsPresent() throws IOException {
        Path root = GENERATED.resolve("models");
        var models = files(root, ".json");
        assertFalse(models.isEmpty(), "runData must generate models");
        // Thousands of models reuse the same PNG. Decode each path once per test.
        var decoded = new java.util.HashMap<Path, java.awt.image.BufferedImage>();
        int references = 0;
        for (Path path : models) {
            var model = read(path);
            if (model.has("parent")) {
                String parent = model.get("parent").getAsString();
                if (parent.startsWith("nucleolab:")) {
                    assertTrue(Files.isRegularFile(root.resolve(parent.substring("nucleolab:".length()) + ".json")), parent);
                }
            }
            if (!model.has("textures")) continue;
            for (var entry : model.getAsJsonObject("textures").entrySet()) {
                String texture = entry.getValue().getAsString();
                if (texture.startsWith("#")) continue;
                assertTrue(texture.startsWith("nucleolab:"), () -> path + " unexpected texture " + texture);
                Path png = TEXTURES.resolve(texture.substring("nucleolab:".length()) + ".png");
                assertTrue(Files.isRegularFile(png), () -> path + " references missing " + png);
                assertTrue(Files.size(png) > 32, png.toString());
                var image = decoded.get(png);
                if (image == null) {
                    image = ImageIO.read(png.toFile());
                    decoded.put(png, image);
                }
                assertNotNull(image, png.toString());
                assertEquals(16, image.getWidth(), png.toString());
                assertEquals(16, image.getHeight(), png.toString());
                references++;
            }
        }
        assertTrue(references > 0, "No textures referenced by generated models");
    }

    private static List<Path> files(Path root, String suffix) throws IOException {
        try (var paths = Files.walk(root)) {
            return paths.filter(path -> path.toString().endsWith(suffix)).sorted().toList();
        }
    }

    private static JsonObject read(Path path) throws IOException {
        return JsonParser.parseString(Files.readString(path)).getAsJsonObject();
    }
}
