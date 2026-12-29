package com.nucleolab.client;

import com.nucleolab.frontier.BlueprintLayers;
import net.minecraft.core.BlockPos;

import com.nucleolab.accelerator.AcceleratorContent;
import com.nucleolab.advancedeng.AdvancedEngContent;
import com.nucleolab.applied.AppliedContent;
import com.nucleolab.apps.AppsContent;
import com.nucleolab.centennial.CentennialContent;
import com.nucleolab.collider.ColliderStructure;
import com.nucleolab.cosmos.CosmosContent;
import com.nucleolab.engfrontier.EngFrontierContent;
import com.nucleolab.grand20.Grand20Content;
import com.nucleolab.quantumbio.QuantumBioContent;
import com.nucleolab.civ22.Civ22Content;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.fuel.FuelContent;
import com.nucleolab.fusion.TokamakStructure;
import com.nucleolab.history.HistoryContent;
import com.nucleolab.medicine.MedicineContent;
import com.nucleolab.megascience.MegascienceContent;
import com.nucleolab.metrology.MetrologyContent;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.particle.ParticleContent;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.power.PowerContent;
import com.nucleolab.precision.PrecisionContent;
import com.nucleolab.quantum.QuantumContent;
import com.nucleolab.reactor.PoolBlueprint;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.nucleolab.client.LabNotebookScreen.text;
import static com.nucleolab.client.LabUi.*;

/**
 * Interactive blueprints and architectural atlas inside the Survival Lab Notebook:
 *  - Pages 1..12: Layer-by-layer visual block grids for Stage 1-3 core apparatus (Pool Reactor, Tokamak, Collider, etc.)
 *  - Pages 13..19: Large facility catalog (W x H x D in blocks, subsystems & /nucleolab demo command!)
 */
final class BlueprintView {
    private static final String[] PAGES = {"floor", "core", "water", "power", "apps", "cloud", "beam", "fuel",
            "fusion_floor", "fusion_ring", "fusion_roof", "collider",
            "mono1", "mono2", "mono3", "mono4", "mono5", "mono6", "mono7", "isotopes", "lights", "microgrid", "expedition"};
    private static final int ISOTOPES = 19, LIGHTS = 20, MICROGRID = 21, TRAVERSE = 22;
    private int process, lightingStep, gridStep, roverStep;
    private static final String[] STEPS = {"return", "assay", "press", "power", "measure"};
    private static final int MONO_START = 12;
    private static final int MONO_PER_PAGE = 6;
    private int x, y, width, height, split, page;
    private BlueprintLayers detail;
    private int layer, listPage;
    private int rows() { return Math.max(1, (height - 75) / 16); }
    private int pages() { return Math.ceilDiv(detail.totals.size(), rows()); }
    private List<PoolBlueprint.Part> pool = List.of();
    private List<PoolBlueprint.Part> extension = List.of();
    private final Map<Block, Integer> parts = new LinkedHashMap<>();

    String suggest(){
        if(detail!=null)return "class_"+detail.kind.id;
        if(page<=3)return page==3?"cycle":"pool";
        if(page>=8&&page<=10)return "mini";
        if(page==MICROGRID)return "anchor";
        return null;
    }

    void init(LabNotebookScreen owner, int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        split = Math.min(width * 44 / 100, height - 24);
        if (detail != null) {
            int by = y + height - 21;
            owner.button(x, by, 52, 21, text("plan.back"), () -> detail = null);
            owner.button(x + 56, by, 32, 21, Component.literal("Y−"), () -> step(-1));
            owner.button(x + width - 32, by, 32, 21, Component.literal("Y+"), () -> step(1));
            if (pages() > 1) owner.button(x + width - 88, by, 52, 21,
                    Component.literal((listPage + 1) + "/" + pages() + " →"),
                    () -> listPage = (listPage + 1) % pages());
            return;
        }
        if (page < MONO_START) {
            pool = page < 4 ? PoolBlueprint.layer(Math.min(page, 2))
                    : page == 11 ? ColliderStructure.layer() : page >= 8 ? TokamakStructure.layer(page - 8) : equipment(page);
            extension = page == 3 ? PoolBlueprint.layer(3) : List.of();
            parts.clear();
            for (var part : (page == 3 ? extension : pool)) parts.merge(part.block(), 1, Integer::sum);
            // The rack itself must be waterlogged in addition to the visible source above it.
            if (parts.containsKey(FuelContent.RACK.get())) parts.merge(Blocks.WATER, 1, Integer::sum);
        } else {
            pool = List.of();
            extension = List.of();
            parts.clear();
        }
        if (page == TRAVERSE) {
            for (int i=0;i<5;i++) {
                int part = i;
                owner.button(x + i * width / 5, y, width / 5 - 2, 20,
                        com.nucleolab.expedition.Expedition.say("step." + i), () -> roverStep = part)
                        .selected(i == roverStep);
            }
        }
        if (page == MICROGRID) {
            for (int i=0;i<5;i++) {
                int part = i;
                owner.button(x + i * width / 5, y, width / 5 - 2, 20,
                        com.nucleolab.grid.Grid.say("step." + i), () -> gridStep = part)
                        .selected(i == gridStep);
            }
        }
        if (page == LIGHTS) {
            for (int i=0;i<5;i++) {
                int part = i;
                owner.button(x + i * width / 5, y, width / 5 - 2, 20,
                        com.nucleolab.light.Lighting.say("step." + i), () -> lightingStep = part)
                        .selected(i == lightingStep);
            }
        }
        if (page == ISOTOPES) {
            for (int i = 0; i < STEPS.length; i++) {
                int part = i;
                owner.button(x + i * width / STEPS.length, y, width / STEPS.length - 2, 20,
                        com.nucleolab.isotope.Isotopes.text("step." + STEPS[i]), () -> process = part)
                        .selected(i == process);
            }
        }
        owner.button(x, y + height - 21, 21, 21, Component.literal("←"), () -> step(-1));
        owner.button(x + width - 21, y + height - 21, 21, 21, Component.literal("→"), () -> step(1));
        int count = Math.min(4, PAGES.length - page / 4 * 4);
        for (int i = 0; i < count; i++) {
            int p = page / 4 * 4 + i;
            int start = 24 + (width - 45) * i / count;
            int end = 24 + (width - 45) * (i + 1) / count;
            owner.button(x + start, y + height - 21, end - start - 3, 21,
                    Component.literal((p + 1) + " ").append(text("plan." + PAGES[p])), () -> page = p).selected(p == page);
        }
    }

    /** In the equipment elevations, the row index increases downwards. */
    private static PoolBlueprint.Part at(int x, int row, Block block) { return new PoolBlueprint.Part(x, 0, row, block); }

    private static List<PoolBlueprint.Part> equipment(int page) {
        var buffer = PowerContent.BUFFER.get();
        return switch (page) {
            case 4 -> List.of(at(0, 1, AppsContent.MEDICAL.get()), at(1, 1, AppsContent.IRRADIATOR.get()),
                    at(2, 1, AppsContent.RTG.get()), at(2, 2, buffer));
            case 5 -> List.of(at(1, 1, ParticleContent.CHAMBER.get()), at(1, 2, Blocks.BLUE_ICE),
                    at(2, 1, ParticleContent.COIL.get()), at(2, 0, Blocks.LEVER));
            case 6 -> List.of(at(0, 1, ParticleContent.CYCLOTRON.get()), at(0, 2, buffer),
                    at(2, 1, ParticleContent.BENCH.get()));
            case 7 -> List.of(at(0, 1, FuelContent.CENTRIFUGE.get()), at(0, 2, buffer),
                    at(1, 1, Blocks.WATER), at(1, 2, FuelContent.RACK.get()), at(2, 1, FuelContent.KILN.get()),
                    at(2, 2, buffer));
            default -> throw new IllegalArgumentException("Unknown equipment page");
        };
    }

    void step(int delta) {
        if (detail != null) layer = detail.step(layer, delta);
        else page = Math.floorMod(page + delta, PAGES.length);
    }

    boolean scroll(double mx, double my, double amount) {
        if (detail == null || mx < x || my < y || mx >= x + width || my >= y + height || amount == 0) return false;
        step(amount > 0 ? 1 : -1);
        return true;
    }

    private int cardWidth() { return (width - 20) / 2; }
    private int cardHeight() { return (height - 55) / 3; }
    private int cardLeft(int i) { return x + 8 + i % 2 * (cardWidth() + 4); }
    private int cardTop(int i) { return y + 23 + i / 2 * cardHeight(); }

    private int cardAt(double mx, double my) {
        for (int i = 0; i < MONO_PER_PAGE; i++) {
            int a = cardLeft(i), b = cardTop(i);
            if (mx >= a && my >= b && mx < a + cardWidth() && my < b + cardHeight() - 4) return i;
        }
        return -1;
    }

    boolean select(double mx, double my) {
        if (page < MONO_START || page >= ISOTOPES || detail != null) return false;
        int card = cardAt(mx, my);
        if (card == -1) return false;
        var kinds = MonumentalKind.values();
        int index = (page - MONO_START) * MONO_PER_PAGE + card;
        if (index >= kinds.length) return false;
        detail = new BlueprintLayers(kinds[index]);
        layer = listPage = 0;
        return true;
    }

    void draw(GuiGraphics g, Font font, int mx, int my) {
        int bottom = y + height - 27;
        if (page == TRAVERSE) {
            drawRover(g, font, bottom);
            return;
        }
        if (page == MICROGRID) {
            drawGrid(g, font, bottom);
            return;
        }
        if (page == LIGHTS) {
            drawLighting(g, font, bottom);
            return;
        }
        if (page == ISOTOPES) {
            drawIsotopes(g, font, bottom);
            return;
        }
        if (page >= MONO_START) {
            if (detail == null) drawMonumentalCatalog(g, font, bottom, cardAt(mx, my));
            else drawLayer(g, font, bottom, mx, my);
            return;
        }
        g.fill(x, y, x + split, bottom, INK);
        g.fill(x + split + 5, y, x + width, bottom, INK);
        var facing = text(page < 4 || page >= 8 ? "plan.front" : "plan.side");
        int fx = Math.min(split - 8, font.width(facing));
        fit(g, font, facing, x + (split - fx) / 2, y + 8, fx, CYAN);
        int n = page >= 8 && page <= 10 ? 5 : page == 3 ? 4 : 3;
        int pitch = Math.min((split - 12) / n, (bottom - y - 25) / n);
        int u = x + (split - n * pitch) / 2;
        int v = y + 20 + (bottom - y - 20 - n * pitch) / 2;
        Component hovered = null;
        for (var layer : List.of(pool, extension)) {
            for (var part : layer) {
                int a = u + part.x() * pitch, b = v + (part.z() + (page == 3 ? 1 : 0)) * pitch;
                boolean hit = mx >= a && mx < a + pitch && my >= b && my < b + pitch;
                if (hit) hovered = part.block().getName();
                g.fill(a, b, a + pitch - 1, b + pitch - 1, layer == extension ? 0xff246687 : 0xff213e52);
                if (hit) g.renderOutline(a, b, pitch - 1, pitch - 1, CYAN);
                g.pose().pushPose();
                g.pose().translate(a + 2, b + 2, 0);
                float scale = (pitch - 5) / 16f;
                g.pose().scale(scale, scale, 1);
                g.renderItem(icon(part.block()), 0, 0);
                g.pose().popPose();
            }
        }
        int left = x + split + 13, w = width - split - 21, ty = y + 8;
        fit(g, font, text("plan.parts"), left, ty, w, CYAN);
        ty += 13;
        for (var entry : parts.entrySet()) {
            g.renderItem(icon(entry.getKey()), left, ty);
            fit(g, font, entry.getKey().getName(), left + 20, ty + 4, w - 43, PAPER);
            g.drawString(font, "×" + entry.getValue(), left + w - 17, ty + 4, GOLD, false);
            ty += 17;
        }
        g.fill(left, ty + 2, left + w, ty + 3, LINE);
        paragraph(g, font, text("plan." + PAGES[page] + ".body"), left, ty + 9, w, bottom - ty - 12, MUTED);
        if (hovered != null) g.renderTooltip(font, hovered, mx, my);
    }

    private void drawLighting(GuiGraphics g, Font font, int bottom) {
        int row = (bottom - y - 24) / 3;
        for (int i = 0; i < 3; i++) {
            int top = y + 24 + i * row;
            int n = lightingStep * 3 + i;
            net.minecraft.world.level.ItemLike icon = switch (n) {
                case 0 -> Items.TORCH;
                case 1 -> com.nucleolab.climate.ClimateContent.SCANNER;
                case 2 -> com.nucleolab.light.Lighting.WICK;
                case 3 -> Items.COAL;
                case 4 -> PowerContent.TURBINE;
                case 5 -> com.nucleolab.isotope.Isotopes.DOCK;
                case 6, 7, 14 -> com.nucleolab.light.Lighting.WIRE;
                case 8 -> com.nucleolab.light.Lighting.FEED;
                case 9 -> com.nucleolab.light.Lighting.STRIP;
                case 10 -> com.nucleolab.light.Lighting.BAY;
                case 11 -> com.nucleolab.light.Lighting.FLOOD;
                case 12 -> Items.COMPARATOR;
                default -> Items.CLOCK;
            };
            g.fill(x,top,x+width,top+row-3,INK);
            g.fill(x,top,x+2,top+row-3,i == 2 ? GOLD : CYAN);
            g.renderItem(new ItemStack(icon),x+8,top+row/2-9);
            paragraph(g,font,com.nucleolab.light.Lighting.say("plan."+n),
                    x+32,top+6,width-40,row-9,i == 2 ? GOLD : PAPER);
        }
    }

    private void drawGrid(GuiGraphics g, Font font, int bottom) {
        int row = (bottom - y - 24) / 3;
        for (int i = 0; i < 3; i++) {
            int top = y + 24 + i * row;
            int n = gridStep * 3 + i;
            net.minecraft.world.level.ItemLike icon = switch (n) {
                case 0, 6 -> com.nucleolab.grid.Grid.HUB;
                case 1, 3 -> com.nucleolab.grid.Grid.RACK;
                case 2, 4, 5 -> com.nucleolab.grid.Grid.PACK;
                case 7, 12 -> com.nucleolab.grid.Grid.BUS;
                case 8, 9 -> com.nucleolab.grid.Grid.TAP;
                case 10 -> com.nucleolab.light.Lighting.FEED;
                case 11 -> com.nucleolab.grid.Grid.BANK;
                case 13 -> Items.REDSTONE;
                default -> Items.CLOCK;
            };
            g.fill(x,top,x+width,top+row-3,INK);
            g.fill(x,top,x+2,top+row-3,i == 2 ? GOLD : CYAN);
            g.renderItem(new ItemStack(icon),x+8,top+row/2-9);
            paragraph(g,font,com.nucleolab.grid.Grid.say("plan."+n),
                    x+32,top+6,width-40,row-9,i == 2 ? GOLD : PAPER);
        }
    }

    private void drawRover(GuiGraphics g, Font font, int bottom) {
        int row = (bottom - y - 24) / 3;
        for (int i = 0; i < 3; i++) {
            int top = y + 24 + i * row;
            int n = roverStep * 3 + i;
            net.minecraft.world.level.ItemLike icon = switch (n) {
                case 0, 1, 3, 4, 5 -> com.nucleolab.expedition.Expedition.KIT;
                case 2, 10 -> com.nucleolab.grid.Grid.PACK;
                case 6, 7, 8 -> com.nucleolab.expedition.Expedition.SLATE;
                case 9, 12 -> com.nucleolab.expedition.Expedition.HUB;
                case 11 -> com.nucleolab.light.Lighting.FEED;
                case 13 -> Items.COMPARATOR;
                default -> Items.CLOCK;
            };
            g.fill(x,top,x+width,top+row-3,INK);
            g.fill(x,top,x+2,top+row-3,i == 2 ? GOLD : CYAN);
            g.renderItem(new ItemStack(icon),x+8,top+row/2-9);
            paragraph(g,font,com.nucleolab.expedition.Expedition.say("plan."+n),
                    x+32,top+6,width-40,row-9,i == 2 ? GOLD : PAPER);
        }
    }

    private void drawIsotopes(GuiGraphics g, Font font, int bottom) {
        int row = (bottom - y - 24) / 3;
        for (int i = 0; i < 3; i++) {
            int top = y + 24 + i * row;
            int n = process * 3 + i;
            net.minecraft.world.level.ItemLike icon = switch (n) {
                case 0 -> com.nucleolab.isotope.Isotopes.RABBIT;
                case 1 -> PowerContent.BUFFER;
                case 2 -> com.nucleolab.field.Field.NI62;
                case 3 -> com.nucleolab.sample.SampleContent.ANALYZER;
                case 4 -> com.nucleolab.isotope.Isotopes.JACKET;
                case 5 -> com.nucleolab.isotope.Isotopes.ASSAY;
                case 6 -> com.nucleolab.isotope.Isotopes.JUNCTION;
                case 7 -> com.nucleolab.isotope.Isotopes.COUPLE;
                case 8 -> com.nucleolab.isotope.Isotopes.PRESS;
                case 9 -> com.nucleolab.isotope.Isotopes.DOCK;
                case 10 -> com.nucleolab.field.Field.PROBE;
                case 11 -> com.nucleolab.field.Field.RELAY;
                case 12 -> com.nucleolab.isotope.Isotopes.RECEIVER;
                case 13 -> com.nucleolab.isotope.Isotopes.GAUGE;
                default -> Items.PAPER;
            };
            g.fill(x,top,x+width,top+row-3,INK);
            g.fill(x,top,x+2,top+row-3,i == 2 ? GOLD : CYAN);
            g.renderItem(new ItemStack(icon), x+8, top+row/2-9);
            paragraph(g,font,com.nucleolab.isotope.Isotopes.text("plan."+n),
                    x+32,top+6,width-40,row-9,i == 2 ? GOLD : PAPER);
        }
    }

    private void drawMonumentalCatalog(GuiGraphics g, Font font, int bottom, int hover) {
        g.fill(x, y, x + width, bottom, INK);
        int slice = page - MONO_START;
        int startIdx = slice * MONO_PER_PAGE;
        var all = MonumentalKind.values();
        int endIdx = Math.min(all.length, startIdx + MONO_PER_PAGE);
        fit(g, font, Component.translatable("ui2.nucleolab.plan_mono_header", startIdx + 1, endIdx, all.length),
                x + 8, y + 6, width * 3 / 5 - 12, CYAN);
        fit(g, font, text("plan.open"), x + width * 3 / 5, y + 6, width * 2 / 5 - 8, GOLD);
        g.fill(x + 8, y + 18, x + width - 8, y + 19, LINE);

        int colW = cardWidth();
        int rowH = cardHeight();
        for (int idx = startIdx; idx < endIdx; idx++) {
            var kind = all[idx];
            int local = idx - startIdx;
            int cx = cardLeft(local);
            int cy = cardTop(local);
            g.fill(cx, cy, cx + colW, cy + rowH - 4, 0xff0d1b2a);
            g.renderOutline(cx, cy, colW, rowH - 4, hover == local ? CYAN : LINE);
            g.renderItem(monumentIcon(kind), cx + 4, cy + 4);
            fit(g, font, Component.literal("#" + (idx + 1) + " ").append(Component.translatable("ui2.nucleolab.mono." + kind.id)),
                    cx + 24, cy + 4, colW - 28, GOLD);
            fit(g, font, Component.translatable("ui2.nucleolab.plan_mono_spec",
                    kind.widthM, kind.heightM, kind.depthM, kind.requiredSubsystems),
                    cx + 24, cy + 16, colW - 28, PAPER);
            if (rowH >= 42) fit(g, font, Component.literal("/nucleolab demo " + demoCmd(kind)),
                    cx + 6, cy + 28, colW - 12, CYAN);
        }
    }

    private void drawLayer(GuiGraphics g, Font font, int bottom, int mx, int my) {
        var slice = detail.layers.get(layer);
        int dy = slice.y() - detail.console.getY();
        int left = x + split + 6, w = width - split - 6;
        g.fill(x, y, left - 5, bottom, INK);
        g.fill(left, y, x + width, bottom, INK);
        fit(g, font, Component.translatable("ui2.nucleolab.mono." + detail.kind.id), x + 5, y + 5, split - 10, GOLD);
        fit(g, font, text("plan.list"), left + 6, y + 5, w - 12, CYAN);
        fit(g, font, text("plan.legend"), left + 6, bottom - 13, w - 12, MUTED);
        fit(g, font, text("plan.origin"), x + 5, bottom - 13, split - 10, CYAN);
        fit(g, font, text("plan.layer", layer + 1, detail.layers.size(), dy),
                x + 95, bottom + 12, width - (pages() > 1 ? 188 : 135), PAPER);

        int nx = detail.maxX - detail.minX + 1, nz = detail.maxZ - detail.minZ + 1;
        int cell = Math.max(1, Math.min(18, Math.min((split - 8) / nx, (bottom - y - 34) / nz)));
        int gx = x + (split - cell * nx) / 2, gz = y + (bottom - y - cell * nz) / 2;
        Component tip = null;
        Block highlight = null;
        int row = -listPage * rows();
        for (var entry : detail.totals.entrySet()) {
            if (row >= rows()) break;
            int ty = y + 18 + row++ * 16;
            if (ty < y + 18) continue;
            var block = entry.getKey();
            boolean hit = mx >= left && mx < left + w && my >= ty && my < ty + 16;
            int n = slice.counts().getOrDefault(block, 0);
            if (hit) {
                highlight = block;
                tip = block.getName();
                g.fill(left, ty, left + w, ty + 16, 0xff234357);
            }
            g.renderItem(icon(block), left + 3, ty);
            String count = n + " / " + entry.getValue();
            int end = left + w - 5 - font.width(count);
            fit(g, font, block.getName(), left + 22, ty + 4, end - left - 25, detail.required(block) ? GOLD : MUTED);
            g.drawString(font, count, end, ty + 4, n > 0 ? PAPER : MUTED, false);
        }
        for (int i = 0; i < nx; i++) for (int j = 0; j < nz; j++) {
            var pos = new BlockPos(detail.minX + i, slice.y(), detail.maxZ - j);
            var block = slice.cells().get(pos);
            int a = gx + i * cell, b = gz + j * cell;
            boolean hit = mx >= a && mx < a + cell && my >= b && my < b + cell;
            var offset = pos.subtract(detail.console);
            boolean center = offset.getX() == 0 && offset.getZ() == 0;
            int fill = block == null ? 0xff112536 : detail.required(block) ? 0xff38536a : 0xff202f41;
            g.fill(a, b, a + cell - 1, b + cell - 1, fill);
            if (block != null) {
                g.pose().pushPose();
                g.pose().translate(a, b, 0);
                float scale = (cell - 1) / 16f;
                g.pose().scale(scale, scale, 1);
                g.renderItem(icon(block), 0, 0);
                g.pose().popPose();
            }
            if (hit || center || block != null && block == highlight)
                g.renderOutline(a, b, cell, cell, hit ? PAPER : center ? GOLD : CYAN);
            if (center && block == null && cell >= 9) g.drawString(font, "+", a + cell / 2 - 3, b + cell / 2 - 4, GOLD, false);
            if (hit) tip = text("plan.cell", block == null ? "—" : block.getName(), offset.getX(), offset.getZ(), dy);
        }
        if (tip != null) g.renderTooltip(font, font.split(tip, width - 16), mx, my);
    }

    private static ItemStack monumentIcon(MonumentalKind kind) {
        return switch (kind) {
            case ONION_COLLIDER_1TO1 -> MegascienceContent.ONION_COLLIDER_HALL.toStack();
            case CONTAINMENT_DOME_1TO1 -> AdvancedEngContent.CONTAINMENT_SAFETY_CONSOLE.toStack();
            case PROTON_GANTRY_1TO1 -> AcceleratorContent.RADIOTHERAPY_GANTRY.toStack();
            case LINAC_RING_1TO1 -> AcceleratorContent.RING_ACCELERATOR_CONSOLE.toStack();
            case JUNO_SPHERE_1TO1 -> MegascienceContent.DEEP_UNDERGROUND_LAB.toStack();
            case FUEL_CASCADE_1TO1 -> AdvancedEngContent.FUEL_CASCADE_PUREX_BENCH.toStack();
            case NTR_ROCKET_STAND_1TO1 -> FrontierContent.NUCLEAR_ROCKET_TEST_STAND.toStack();
            case ADS_CORE_1TO1 -> FrontierContent.ADS_TRANSMUTATION_CONSOLE.toStack();
            case CSNS_SPALLATION_1TO1 -> MegascienceContent.SPALLATION_NEUTRON_SOURCE.toStack();
            case SSRF_UNDULATOR_1TO1 -> MegascienceContent.SYNCHROTRON_LIGHT_SOURCE.toStack();
            case METROLOGY_HALL_1TO1 -> MetrologyContent.NEUTRON_CALIBRATION_HALL.toStack();
            case PET_CT_SUITE_1TO1 -> MedicineContent.PET_CT_SCANNER_CONSOLE.toStack();
            case BUBBLE_CHAMBER_1TO1 -> NobelContent.BUBBLE_CHAMBER_CONSOLE.toStack();
            case SUPER_K_TANK_1TO1 -> NobelContent.SOLAR_NEUTRINO_OBSERVATORY.toStack();
            case POUND_REBKA_TOWER_1TO1 -> NobelContent.MOSSBAUER_GRAVITY_TOWER.toStack();
            case PENNING_TRAP_1TO1 -> QuantumContent.PENNING_TRAP_SPECTROMETER.toStack();
            case WU_CRYOSTAT_1TO1 -> QuantumContent.WU_PARITY_CRYOSTAT.toStack();
            case GAMMA_BUNKER_1TO1 -> AppliedContent.INDUSTRIAL_IRRADIATOR_CONSOLE.toStack();
            case MMRTG_CHAMBER_1TO1 -> AppliedContent.SPACE_RTG_BAY_CONSOLE.toStack();
            case MUOGRAPHY_TELESCOPE_1TO1 -> CentennialContent.MUOGRAPHY_SCANNER_CONSOLE.toStack();
            case TRITIUM_TOWER_1TO1 -> CentennialContent.TRITIUM_FUEL_PLANT_CONSOLE.toStack();
            case OKLO_REACTOR_1TO1 -> HistoryContent.OKLO_REACTOR_CONSOLE.toStack();
            case CP1_PILE_1TO1 -> HistoryContent.CP1_PILE_CONSOLE.toStack();
            case AMS_FACILITY_1TO1 -> HistoryContent.AMS_SPECTROMETER_CONSOLE.toStack();
            case NEUTRON_SANS_1TO1 -> PrecisionContent.NEUTRON_DIFFRACTOMETER_CONSOLE.toStack();
            case UCN_BOTTLE_1TO1 -> PrecisionContent.UCN_LIFETIME_BOTTLE_CONSOLE.toStack();
            case MUON_G2_RING_1TO1 -> PrecisionContent.MUON_G2_RING_CONSOLE.toStack();
            case ALPHA_G_TOWER_1TO1 -> CosmosContent.ANTIMATTER_TRAP_CONSOLE.toStack();
            case LIGO_KILONOVA_1TO1 -> CosmosContent.GW_KILONOVA_CONSOLE.toStack();
            case SOLAR_CORE_1TO1 -> CosmosContent.SOLAR_CORE_CONSOLE.toStack();
            case MEDICAL_CYCLOTRON_1TO1 -> EngFrontierContent.MEDICAL_CYCLOTRON_CONSOLE.toStack();
            case MSR_CHEMISTRY_LOOP_1TO1 -> EngFrontierContent.MSR_CHEMISTRY_CONSOLE.toStack();
            case DIVERTOR_TESTBED_1TO1 -> EngFrontierContent.DIVERTOR_PLASMA_CONSOLE.toStack();
            case LEGEND_GE76_1TO1 -> Grand20Content.DOUBLE_BETA_CONSOLE.toStack();
            case NEP_THRUSTER_BAY_1TO1 -> Grand20Content.NEP_THRUSTER_CONSOLE.toStack();
            case SPI_MITIGATOR_1TO1 -> Grand20Content.DISRUPTION_SPI_CONSOLE.toStack();
            case MRI_3T_SUITE_1TO1 -> QuantumBioContent.MRI_NMR_CONSOLE.toStack();
            case RADIOBIOLOGY_LAB_1TO1 -> QuantumBioContent.RADIOBIOLOGY_LAB_CONSOLE.toStack();
            case TH229_NUCLEAR_CLOCK_1TO1 -> QuantumBioContent.NUCLEAR_CLOCK_CONSOLE.toStack();
            case HEAVY_WATER_TOWER_1TO1 -> Civ22Content.HEAVY_WATER_TOWER_CONSOLE.toStack();
            case ANEUTRONIC_FRC_1TO1 -> Civ22Content.ANEUTRONIC_FRC_CONSOLE.toStack();
            case NUCLEAR_DESALINATION_1TO1 -> Civ22Content.NUCLEAR_COGENERATION_CONSOLE.toStack();
        };
    }

    private static String demoCmd(MonumentalKind kind) {
        return switch (kind) {
            case ONION_COLLIDER_1TO1 -> "onion_collider";
            case CONTAINMENT_DOME_1TO1 -> "containment_dome";
            case PROTON_GANTRY_1TO1 -> "proton_gantry";
            case LINAC_RING_1TO1 -> "linac_ring";
            case JUNO_SPHERE_1TO1 -> "juno_sphere";
            case FUEL_CASCADE_1TO1 -> "fuel_canyon";
            case NTR_ROCKET_STAND_1TO1 -> "ntr_rocket";
            case ADS_CORE_1TO1 -> "ads_transmuter";
            case CSNS_SPALLATION_1TO1 -> "csns_hall";
            case SSRF_UNDULATOR_1TO1 -> "ssrf_ring";
            case METROLOGY_HALL_1TO1 -> "metrology_hall";
            case PET_CT_SUITE_1TO1 -> "pet_ct_suite";
            case BUBBLE_CHAMBER_1TO1 -> "bubble_chamber";
            case SUPER_K_TANK_1TO1 -> "super_k_tank";
            case POUND_REBKA_TOWER_1TO1 -> "pound_rebka_tower";
            case PENNING_TRAP_1TO1 -> "penning_trap";
            case WU_CRYOSTAT_1TO1 -> "wu_cryostat";
            case GAMMA_BUNKER_1TO1 -> "gamma_bunker";
            case MMRTG_CHAMBER_1TO1 -> "mmrtg_chamber";
            case MUOGRAPHY_TELESCOPE_1TO1 -> "muography_telescope";
            case TRITIUM_TOWER_1TO1 -> "tritium_plant";
            case OKLO_REACTOR_1TO1 -> "oklo_reactor";
            case CP1_PILE_1TO1 -> "cp1_pile";
            case AMS_FACILITY_1TO1 -> "ams_facility";
            case NEUTRON_SANS_1TO1 -> "neutron_sans";
            case UCN_BOTTLE_1TO1 -> "ucn_bottle";
            case MUON_G2_RING_1TO1 -> "muon_g2_ring";
            case ALPHA_G_TOWER_1TO1 -> "alpha_g_tower";
            case LIGO_KILONOVA_1TO1 -> "ligo_kilonova";
            case SOLAR_CORE_1TO1 -> "solar_core_lab";
            case MEDICAL_CYCLOTRON_1TO1 -> "medical_cyclotron";
            case MSR_CHEMISTRY_LOOP_1TO1 -> "msr_chemistry_loop";
            case DIVERTOR_TESTBED_1TO1 -> "divertor_testbed";
            case LEGEND_GE76_1TO1 -> "legend_ge76";
            case NEP_THRUSTER_BAY_1TO1 -> "nep_thruster_bay";
            case SPI_MITIGATOR_1TO1 -> "spi_mitigator";
            case MRI_3T_SUITE_1TO1 -> "mri_3t_suite";
            case RADIOBIOLOGY_LAB_1TO1 -> "radiobiology_lab";
            case TH229_NUCLEAR_CLOCK_1TO1 -> "th229_nuclear_clock";
            case HEAVY_WATER_TOWER_1TO1 -> "heavy_water_tower";
            case ANEUTRONIC_FRC_1TO1 -> "aneutronic_frc";
            case NUCLEAR_DESALINATION_1TO1 -> "nuclear_desalination";
        };
    }

    private static ItemStack icon(Block block) {
        return (block == Blocks.WATER ? Items.WATER_BUCKET : block.asItem()).getDefaultInstance();
    }
}
