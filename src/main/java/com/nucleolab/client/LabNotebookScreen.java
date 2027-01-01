package com.nucleolab.client;

import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.PlayerDiscoveryData;
import com.nucleolab.guide.SyncDiscoveryPayload;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.collider.StandardModelParticle;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import static com.nucleolab.client.LabUi.*;

/** Live, read-only view of server discoveries. The world continues to run while taking notes. */
public final class LabNotebookScreen extends Screen {
    private static final String[] TABS = {"experiments", "chart", "articles", "plans", "standard_model", "reactor_atlas", "fusion_atlas", "detector_atlas", "climate", "oncology"};
    private static final Experiment[] LESSONS = Experiment.values();
    private static final String[] FUEL_PAGES = {"xenon", "fuel", "waste"};
    private static final String[] DETECTOR_PAGES = {"detectors", "confinement", "neutrinos"};
    private final StandardModelWall wall = new StandardModelWall();
    private final ReactorAtlasView atlas = new ReactorAtlasView();
    private final FusionAtlasView fusionAtlas = new FusionAtlasView();
    private final DetectorAtlasView detectorAtlas = new DetectorAtlasView();
    private int fuelPage, detectorPage;
    private final NuclideChart chart = new NuclideChart();
    private final BlueprintView plans = new BlueprintView();
    private SyncDiscoveryPayload records;
    private int tab, lesson, chapter;
    private int left, top, w, h, x, y, bw, bh, listWidth;

    private LabNotebookScreen(SyncDiscoveryPayload packet) {
        super(GuideContent.NOTEBOOK.get().getDescription());
        records = packet;
        if (packet.standardModel()) tab = 4;
        for (int i = 0; i < LESSONS.length; i++) {
            if (!packet.data().completed(LESSONS[i])) { lesson = i; break; }
        }
    }

    static void receive(SyncDiscoveryPayload.Received event) {
        var mc = Minecraft.getInstance();
        if (mc.screen instanceof LabNotebookScreen screen) {
            screen.records = event.packet;
            if (event.packet.standardModel()) screen.tab = 4;
            screen.rebuildWidgets();
        } else if (event.packet.open() && mc.screen == null && mc.player != null) {
            mc.setScreen(new LabNotebookScreen(event.packet));
        }
    }

    static Component text(String key, Object... args) {
        return Component.translatable("guide.nucleolab." + key, args);
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override protected void init() {
        w = Math.min(458, width - 12);
        // Leave room for the tallest atlas first. On large screens also clear a vanilla toast row.
        int reserve = NotebookStrip.reserve(height);
        h = Math.min(262, height - 12 - reserve);
        left = (width - w) / 2;
        top = Math.max(6 + reserve, (height - h) / 2);
        x = left + 8;
        y = top + 51;
        bw = w - 16;
        bh = h - 59;
        listWidth = Math.min(136, bw / 3);
        addRenderableWidget(new LabButton(left + w / 2 - 115, top + 3, 44, 18,
                Component.translatable("quest.nucleolab.short"), false, b -> QuestScreen.requestOpen()));
        addRenderableWidget(new LabButton(left + w / 2 - 69, top + 3, 44, 18,
                Component.translatable("recipeui.nucleolab.short"), false, b -> RecipeGuideScreen.openFor(null)));
        addRenderableWidget(ProcessScreen.button(left+w/2-23, top+3, 54, null));
        addRenderableWidget(new LabButton(left+w/2+34,top+3,PlanLayout.BOOK_BUTTON,18,com.nucleolab.guide.ConstructionBook.text("button"),
                false,b->Projection.open(tab==3?plans.suggest():null)));
        int[] labels = java.util.Arrays.stream(TABS).mapToInt(id -> font.width(text("tab." + id))).toArray();
        int[] edges = NotebookStrip.edges(bw, labels);
        for (int i = 0; i < TABS.length; i++) {
            int t = i;
            int start = edges[i];
            int end = edges[i+1];
            button(x + start, top + 25, end - start - 3, 20, text("tab." + TABS[i]), () -> tab = t)
                    .scaled().selected(i == tab);
        }
        if (tab == 1) chart.init(this, x, y, bw, bh);
        else if (tab == 3) plans.init(this, x, y, bw, bh);
        else if (tab == 4) wall.init(this::addRenderableWidget, records.data(), x, y, bw, bh);
        else if (tab == 5) atlas.init(this::addRenderableWidget, records.data(), x, y, bw, bh);
        else if (tab == 6) fusionAtlas.init(this::addRenderableWidget, records.data(), x, y, bw, bh);
        else if (tab == 7) detectorAtlas.init(this::addRenderableWidget, records.data(), x, y, bw, bh);
        else if(tab==8 || tab==9){
            for(int n=0;n<4;n++){
                int i=n;
                button(x,y+3+i*29,bw/3,24,chapterText("title"+n),()->chapter=i)
                    .wrapped().selected(chapter==n);
            }
        }else initReading(records.data());
    }

    LabButton button(int left, int top, int width, int height, Component label, Runnable press) {
        return addRenderableWidget(new LabButton(left, top, width, height, label, false, b -> {
            press.run();
            rebuildWidgets();
        }));
    }

    private void initReading(PlayerDiscoveryData data) {
        int[] starts = {0, Experiment.MEDICAL.ordinal(), Experiment.TOKAMAK.ordinal(),
                Experiment.PWR_LOOP.ordinal(), Experiment.GRAND_TOKAMAK.ordinal(),
                Experiment.PLASTIC_AND_LSC.ordinal(), Experiment.NEUTRON_BONNER_PSD.ordinal(),
                Experiment.DOSIMETRY_PRIMARY_STANDARDS.ordinal(), Experiment.TANDEM_AND_SRF_LINAC.ordinal(),
                Experiment.CSNS_SPALLATION_TOF.ordinal(),
                Experiment.CLOSED_FUEL_PUREX_REPO.ordinal(),
                Experiment.NERVA_NUCLEAR_ROCKET.ordinal(),
                Experiment.PET_CT_AND_SPECT.ordinal(),
                Experiment.BUBBLE_CHAMBER_TRACKS.ordinal(),
                Experiment.SEMF_BINDING_CURVE.ordinal(),
                Experiment.GAMMA_STERILIZATION_PLANT.ordinal(),
                Experiment.COSMIC_MUOGRAPHY.ordinal(),
                Experiment.OKLO_NATURAL_REACTOR.ordinal(),
                Experiment.NEUTRON_SANS_OPTICS.ordinal(),
                Experiment.ALPHA_G_ANTIMATTER_GRAVITY.ordinal(),
                Experiment.MEDICAL_CYCLOTRON_HMINUS.ordinal(),
                Experiment.LEGEND_GE76_DOUBLE_BETA.ordinal(),
                Experiment.NUCLEAR_MRI_LARMOR_ZERO_DOSE.ordinal(),
                Experiment.HEAVY_WATER_GIRDLER_SULFIDE.ordinal(), LESSONS.length};
        int numStages = starts.length - 1;
        int stage = 0;
        for (int s = 0; s < numStages; s++) {
            if (lesson >= starts[s] && lesson < starts[s + 1]) { stage = s; break; }
        }
        int offset = starts[stage], count = starts[stage + 1] - offset;
        // Row 1: Crisp Prev/Next Stage Navigator (<  [Stage X/N]  >) so 17+ stages never crowd or clip!
        int prevStage = Math.floorMod(stage - 1, numStages);
        int nextStage = Math.floorMod(stage + 1, numStages);
        button(x, y, 16, 13, Component.literal("<"), () -> lesson = starts[prevStage]);
        var stagePill = text("stage" + (stage + 1)).copy()
                .append(Component.literal(" (" + (stage + 1) + "/" + numStages + ")"));
        button(x + 17, y, listWidth - 34, 13, stagePill, () -> lesson = starts[nextStage]).selected(true);
        button(x + listWidth - 16, y, 16, 13, Component.literal(">"), () -> lesson = starts[nextStage]);
        // The row above supplies the localized stage name. Keep shortcuts legible at every scale.
        int pageStart = (stage / 6) * 6;
        int pageEnd = Math.min(numStages, pageStart + 6);
        int cols = pageEnd - pageStart;
        for (int i = pageStart; i < pageEnd; i++) {
            int index = starts[i];
            int col = i - pageStart;
            int u = (listWidth + 2) * col / cols;
            int length = (listWidth + 2) * (col + 1) / cols - u - 1;
            button(x + u, y + 14, length, 13, Component.literal(Integer.toString(i + 1)), () -> lesson = index)
                    .selected(stage == i);
        }
        int rows = Math.max(6, count);
        int gap = rows > 10 ? 1 : 2;
        int listTop = 29;
        for (int i = offset; i < offset + count; i++) {
            int index = i;
            var exp = LESSONS[i];
            var title = tab == 0 ? Component.literal(String.format(Locale.ROOT, "%02d  ", i + 1))
                    .append(text(exp.id + ".title")) : text("article." + exp.article + ".title");
            int start = listTop + (bh - listTop + 2) * (i - offset) / rows;
            int end = listTop + (bh - listTop + 2) * (i - offset + 1) / rows;
            button(x, y + start, listWidth, Math.max(11, end - start - gap), title, () -> lesson = index)
                    .wrapped().selected(lesson == i).entry(tab == 0 ? data.completed(exp) : data.unlockedArticles().contains(exp.article));
        }
        int width = Math.min(119, bw - listWidth - 22);
        boolean fuel = LESSONS[lesson] == Experiment.FUEL_CYCLE;
        if (tab == 2 && (fuel || LESSONS[lesson] == Experiment.DETECTORS)) {
            width = Math.min(width, bw - listWidth - 86);
            int page = fuel ? fuelPage : detectorPage;
            int pages = fuel ? FUEL_PAGES.length : DETECTOR_PAGES.length;
            button(x + listWidth + 15, y + bh - 25, 58, 19,
                    Component.literal((page + 1) + " / " + pages + "  →"), () -> {
                        if (fuel) fuelPage = (page + 1) % pages;
                        else detectorPage = (page + 1) % pages;
                    });
        }
        button(x + bw - width - 7, y + bh - 25, width, 19, text(tab == 0 ? "reading" : "experiment"),
                () -> tab = tab == 0 ? 2 : 0);
    }

    @Override public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        panel(g, left, top, w, h);
        var data = records.data();
        g.renderItem(GuideContent.NOTEBOOK.toStack(), left + 6, top + 4);
        var honours=com.nucleolab.team.Collective.lines(records.honours());
        fit(g, font, tab==0&&!honours.isEmpty()?honours.getFirst():title, left + 26, top + 8, w / 2 - 61, PAPER);
        var progress = text("progress", data.completedExperiments().size(), LESSONS.length,
                data.discoveredNuclides().size(), NuclideRegistry.core().size());
        int width = Math.min(w / 2 - 103, font.width(progress));
        fit(g, font, progress, left + w - 8 - width, top + 8, width, CYAN);
        if (tab == 1) chart.draw(g, font, data, mouseX, mouseY);
        else if (tab == 3) plans.draw(g, font, mouseX, mouseY);
        else if (tab == 4) wall.draw(g, font, data);
        else if (tab == 5) atlas.draw(g, font, data);
        else if (tab == 6) fusionAtlas.draw(g, font, data);
        else if (tab == 7) detectorAtlas.draw(g, font, data);
        else if(tab==8 || tab==9){
            int dx=x+bw/3+12, space=bw-bw/3-17;
            var icon=tab==9?switch(chapter){
                case 0 -> com.nucleolab.oncology.Clinic.MONITOR.toStack();
                case 1 -> com.nucleolab.oncology.Clinic.REPORT.toStack();
                case 2 -> com.nucleolab.oncology.Clinic.BENCH.toStack();
                default -> com.nucleolab.oncology.Clinic.FOLLOWUP.toStack();
            }:switch(chapter){
                case 0 -> com.nucleolab.climate.ClimateContent.COMPASS.toStack();
                case 1 -> com.nucleolab.climate.ClimateContent.Kind.GENERATOR.block.toStack();
                case 2 -> com.nucleolab.climate.ClimateContent.GRAPHITE.toStack();
                default -> com.nucleolab.climate.ClimateContent.Kind.DAC.block.toStack();
            };
            g.renderItem(icon,dx,y+6);
            fit(g,font,chapterText("title"+chapter),dx+23,y+10,space-23,CYAN);
            paragraph(g,font,chapterText("chapter"+chapter),dx,y+32,space,bh-36,PAPER);
        }else drawReading(g, data);
        if(tab==0&&mouseX>=left&&mouseX<left+w/2&&mouseY>=top&&mouseY<top+22&&!honours.isEmpty())
            g.renderComponentTooltip(font,honours,mouseX,mouseY);

    }

    private Component chapterText(String key){
        return tab==9?com.nucleolab.oncology.Clinic.msg(key):com.nucleolab.climate.School.text(key);
    }

    private void drawReading(GuiGraphics g, PlayerDiscoveryData data) {
        var exp = LESSONS[lesson];
        int dx = x + listWidth + 15;
        int width = bw - listWidth - 24;
        int ty = y + 9;
        int area = bh - 54;
        g.fill(dx - 9, y, x + bw, y + bh, INK);
        g.fill(dx, ty + 13, dx + width, ty + 14, LINE);
        if (tab == 0) {
            fit(g, font, text(exp.id + ".title"), dx, ty, width - 62, CYAN);
            var label = text(data.completed(exp) ? "recorded" : "goal");
            int size = Math.min(58, font.width(label));
            fit(g, font, label, dx + width - size, ty, size, data.completed(exp) ? GREEN : GOLD);
            int a = (area - 11) * 29 / 100, b = (area - 11) * 43 / 100;
            ty += 20;
            ty += paragraph(g, font, text(exp.id + ".goal"), dx, ty, width, a, PAPER) + 5;
            ty += paragraph(g, font, text(exp.id + ".steps"), dx, ty, width, b, MUTED) + 6;
            paragraph(g, font, text(exp.id + ".result"), dx, ty, width, y + bh - 29 - ty, GOLD);
            if (exp == Experiment.FUEL_CYCLE) {
                fit(g, font, Component.literal(records.fuelSteps() + " / 3"), dx, y + bh - 19, 40, CYAN);
            }
            if (exp == Experiment.DETECTORS) {
                long signatures = StandardModelParticle.ALL.stream().filter(p -> data.standardModel().contains(p.id()))
                        .map(p -> p.signature).filter(s -> s != StandardModelParticle.Signature.RESONANCE).distinct().count();
                fit(g, font, Component.literal(signatures + " / 4"), dx, y + bh - 19, 40, CYAN);
            }
            if (exp == Experiment.SHIELDING || exp == Experiment.TRACKS) {
                String symbols = exp == Experiment.SHIELDING ? "αβγ" : "αβμ";
                for (int i = 0; i < 3; i++) {
                    boolean done = exp == Experiment.SHIELDING ? (records.shields() & (1 << i)) != 0
                            : data.discoveredParticles().contains(exp.criteria.get(i));
                    g.drawString(font, symbols.substring(i, i + 1), dx + i * 12, y + bh - 19, done ? GREEN : MUTED, false);
                    if (done) g.fill(dx + i * 12, y + bh - 10, dx + i * 12 + 6, y + bh - 9, GREEN);
                }
            }
        } else {
            var key = "article." + (exp == Experiment.FUEL_CYCLE ? FUEL_PAGES[fuelPage]
                    : exp == Experiment.DETECTORS ? DETECTOR_PAGES[detectorPage] : exp.article);
            fit(g, font, text(key + ".title"), dx, ty, width, CYAN);
            ty += 20;
            ty += paragraph(g, font, text(key + ".body"), dx, ty, width, (area - 16) * 2 / 3, PAPER) + 6;
            if (data.unlockedArticles().contains(exp.article)) {
                fit(g, font, text("result"), dx, ty, width, GREEN);
                paragraph(g, font, text(key + ".note"), dx, ty + 12, width, y + bh - 41 - ty, MUTED);
            } else {
                paragraph(g, font, text("followup", lesson + 1), dx, ty, width, y + bh - 29 - ty, GOLD);
            }
        }
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (tab == 3 && button == 0 && plans.select(mx, my)) {
            rebuildWidgets();
            return true;
        }
        if (tab == 1 && button == 0 && chart.select(mx, my)) {
            rebuildWidgets();
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        if (tab == 3 && plans.scroll(mx, my, vertical)) {
            rebuildWidgets();
            return true;
        }
        if (tab == 1 && chart.zoom(mx, my, vertical)) {
            rebuildWidgets();
            return true;
        }
        return super.mouseScrolled(mx, my, horizontal, vertical);
    }

    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        if (minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        if (key == GLFW.GLFW_KEY_PAGE_DOWN || key == GLFW.GLFW_KEY_PAGE_UP) {
            int direction = key == GLFW.GLFW_KEY_PAGE_DOWN ? 1 : -1;
            if (tab == 1) chart.step(direction);
            else if (tab == 3) plans.step(direction);
            else if (tab == 4) wall.step(direction);
            else if (tab == 5) atlas.step(direction);
            else if (tab == 6) fusionAtlas.step(direction);
            else if (tab == 7) detectorAtlas.step(direction);
            else if(tab==8 || tab==9) chapter=Math.floorMod(chapter+direction,4);
            else lesson = Math.floorMod(lesson + direction, LESSONS.length);
            rebuildWidgets();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }
}
