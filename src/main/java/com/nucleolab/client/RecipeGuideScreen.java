package com.nucleolab.client;

import com.nucleolab.NucleoLab;
import com.nucleolab.process.ProcessRecipe;
import java.util.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

import static com.nucleolab.client.LabUi.*;

/**
 * Built-in zero-dependency JEI-style Crafting (3x3), Smelting, Stonecutting & Machine Process browser.
 * Supports Chinese/English search, dynamic visible-row pagination, multi-output display with search target
 * highlighting, clickable ingredient drill-down, history back-stack, Uses view, and compact 320x240 layout.
 */
public final class RecipeGuideScreen extends Screen {
    static final KeyMapping OPEN_KEY = new KeyMapping("recipeui.nucleolab.key", GLFW.GLFW_KEY_R, "key.categories.inventory");
    private static final int CELL = 24;

    private record DisplayRecipe(String kind, ItemStack station, List<Ingredient> grid, int gw, int gh,
                                 List<ItemStack> outputs, Component meta) {}

    public record Layout(int left, int top, int w, int h, boolean compact,
                         int gx, int gy, int gw, int gh, int gridCols, int visibleRows,
                         int rx, int ry, int rw, int rh,
                         int outputX, int outputY, int variantPrevX, int variantNextX) {
        public int pageSize() { return Math.max(1, gridCols * visibleRows); }
    }

    /** Pure layout & visible-row pagination geometry shared by UI and automated regression tests. */
    public static Layout computeLayout(int width, int height) {
        int w = Math.min(462, Math.max(240, width - 8));
        int h = Math.min(266, Math.max(216, height - 8));
        int left = (width - w) / 2;
        int top = (height - h) / 2;
        boolean compact = w < 430;

        int gx = left + 8;
        int gy = top + 48;
        int gw = compact ? w - 16 : 190;
        int gh = h - 76;
        int gridCols = Math.max(4, Math.min(compact ? 11 : 6, (gw - 8) / CELL));
        int visibleRows = gh < 24 ? 1 : ((gh - 24) / CELL + 1);

        int rx = compact ? left + 8 : gx + gw + 8;
        int ry = top + 48;
        int rw = compact ? w - 16 : (left + w - 8 - rx);
        int rh = h - 56;

        int sx = rx + 10;
        int sy = ry + 70;
        int outputX = sx + 104;
        int outputY = sy + 22;
        int variantNextX = rx + rw - 22;
        int variantPrevX = rx + rw - 66;

        return new Layout(left, top, w, h, compact,
                gx, gy, gw, gh, gridCols, visibleRows,
                rx, ry, rw, rh,
                outputX, outputY, variantPrevX, variantNextX);
    }

    private final Deque<Item> history = new ArrayDeque<>();
    private final List<Item> allModItems = new ArrayList<>();
    private final List<Item> allWorldItems = new ArrayList<>();
    private List<Item> filtered = List.of();
    private List<DisplayRecipe> activeRecipes = List.of();
    private final List<SlotHit> clickableSlots = new ArrayList<>();

    private record SlotHit(int x, int y, ItemStack stack) {}

    private Item selected;
    private boolean onlyMod = true;
    private boolean showUses = false;
    private boolean compactInspector;
    private int page, recipeIdx;
    private Layout layout;
    private EditBox search;
    private LabButton prevPageBtn, nextPageBtn;
    private ItemStack hoveredStack;
    private boolean initializedCatalog;

    private RecipeGuideScreen(Item initial) {
        super(tr("title"));
        this.selected = initial;
        this.compactInspector = initial != null;
    }

    public static void openFor(ItemStack stack) {
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Item target = stack != null && !stack.isEmpty() ? stack.getItem() : null;
        mc.pushGuiLayer(new RecipeGuideScreen(target));
    }

    static void hotkey(ClientTickEvent.Post ignored) {
        var mc = Minecraft.getInstance();
        while (OPEN_KEY.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
                Item held = mc.player.getMainHandItem().isEmpty() ? null : mc.player.getMainHandItem().getItem();
                mc.pushGuiLayer(new RecipeGuideScreen(held));
            }
        }
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("recipeui.nucleolab." + key, args);
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
        renderTransparentBackground(g);
    }

    private int pageSize() {
        return layout == null ? 36 : layout.pageSize();
    }

    private int maxPageIndex() {
        int ps = pageSize();
        return Math.max(0, (filtered.size() - 1) / ps);
    }

    private void updatePageButtons() {
        int maxPage = maxPageIndex();
        page = Math.clamp(page, 0, maxPage);
        if (prevPageBtn != null) prevPageBtn.active = page > 0;
        if (nextPageBtn != null) nextPageBtn.active = page < maxPage;
    }

    private void buildCatalog() {
        if (initializedCatalog || minecraft == null || minecraft.level == null) return;
        initializedCatalog = true;
        var reg = minecraft.level.registryAccess();
        Set<Item> modSet = new LinkedHashSet<>();
        Set<Item> worldSet = new LinkedHashSet<>();
        for (var holder : minecraft.level.getRecipeManager().getRecipes()) {
            var r = holder.value();
            ItemStack out = r.getResultItem(reg);
            if (!out.isEmpty()) {
                worldSet.add(out.getItem());
                if (BuiltInRegistries.ITEM.getKey(out.getItem()).getNamespace().equals(NucleoLab.MODID))
                    modSet.add(out.getItem());
            }
            if (r instanceof ProcessRecipe pr) {
                for (var p : pr.products()) {
                    if (!p.isEmpty()) {
                        worldSet.add(p.getItem());
                        if (BuiltInRegistries.ITEM.getKey(p.getItem()).getNamespace().equals(NucleoLab.MODID))
                            modSet.add(p.getItem());
                    }
                }
            }
        }
        allModItems.clear();
        allModItems.addAll(modSet);
        allModItems.sort(Comparator.comparing(i -> i.getDescription().getString()));
        allWorldItems.clear();
        allWorldItems.addAll(worldSet);
        allWorldItems.sort(Comparator.comparing(i -> i.getDescription().getString()));
        if (selected == null && !allModItems.isEmpty()) selected = allModItems.getFirst();
    }

    private void refreshFilter() {
        String q = search == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
        var source = onlyMod ? allModItems : allWorldItems;
        if (q.isEmpty()) {
            filtered = source;
        } else {
            List<Item> out = new ArrayList<>();
            for (Item item : source) {
                String name = item.getDescription().getString().toLowerCase(Locale.ROOT);
                String id = BuiltInRegistries.ITEM.getKey(item).toString().toLowerCase(Locale.ROOT);
                if (name.contains(q) || id.contains(q)) out.add(item);
            }
            filtered = out;
        }
        updatePageButtons();
    }

    private void selectItem(Item next, boolean pushHistory) {
        if (next == null || next == Items.AIR) return;
        if (pushHistory && selected != null && selected != next) {
            history.push(selected);
            if (history.size() > 24) history.removeLast();
        }
        selected = next;
        recipeIdx = 0;
        if (layout != null && layout.compact()) compactInspector = true;
        refreshRecipes();
        rebuildWidgets();
    }

    private void refreshRecipes() {
        if (minecraft == null || minecraft.level == null || selected == null) {
            activeRecipes = List.of();
            return;
        }
        var reg = minecraft.level.registryAccess();
        ItemStack probe = new ItemStack(selected);
        List<DisplayRecipe> found = new ArrayList<>();
        for (var holder : minecraft.level.getRecipeManager().getRecipes()) {
            var r = holder.value();
            if (r instanceof CraftingRecipe cr) {
                ItemStack out = cr.getResultItem(reg);
                boolean match = showUses ? usesItem(cr.getIngredients(), probe) : (!out.isEmpty() && out.is(selected));
                if (!match) continue;
                int gw = cr instanceof ShapedRecipe sr ? sr.getWidth() : Math.min(3, Math.max(1, cr.getIngredients().size()));
                int gh = cr instanceof ShapedRecipe sr ? sr.getHeight() : (cr.getIngredients().size() + 2) / 3;
                List<Ingredient> grid = new ArrayList<>(Collections.nCopies(9, Ingredient.EMPTY));
                var ings = cr.getIngredients();
                if (cr instanceof ShapedRecipe sr) {
                    for (int row = 0; row < sr.getHeight(); row++)
                        for (int col = 0; col < sr.getWidth(); col++) {
                            int idx = row * sr.getWidth() + col;
                            if (idx < ings.size()) grid.set(row * 3 + col, ings.get(idx));
                        }
                } else {
                    for (int i = 0; i < Math.min(9, ings.size()); i++) grid.set(i, ings.get(i));
                }
                found.add(new DisplayRecipe("crafting", new ItemStack(Items.CRAFTING_TABLE), grid, gw, gh,
                        List.of(out), tr(cr instanceof ShapedRecipe ? "shaped" : "shapeless")));
            } else if (r instanceof AbstractCookingRecipe cook) {
                ItemStack out = cook.getResultItem(reg);
                boolean match = showUses ? usesItem(cook.getIngredients(), probe) : (!out.isEmpty() && out.is(selected));
                if (!match) continue;
                Item station = r instanceof BlastingRecipe ? Items.BLAST_FURNACE
                        : r instanceof SmokingRecipe ? Items.SMOKER : Items.FURNACE;
                found.add(new DisplayRecipe("cooking", new ItemStack(station), cook.getIngredients(), 1, 1,
                        List.of(out), tr("cooking", cook.getCookingTime() / 20)));
            } else if (r instanceof StonecutterRecipe cut) {
                ItemStack out = cut.getResultItem(reg);
                boolean match = showUses ? usesItem(cut.getIngredients(), probe) : (!out.isEmpty() && out.is(selected));
                if (!match) continue;
                found.add(new DisplayRecipe("stonecut", new ItemStack(Items.STONECUTTER), cut.getIngredients(), 1, 1,
                        List.of(out), tr("stonecut")));
            } else if (r instanceof ProcessRecipe pr) {
                boolean match = showUses
                        ? pr.inputs().stream().anyMatch(i -> i.test(probe))
                        : pr.products().stream().anyMatch(o -> !o.isEmpty() && o.is(selected));
                if (!match) continue;
                List<ItemStack> outs = new ArrayList<>();
                for (var p : pr.products()) if (!p.isEmpty()) outs.add(p.copy());
                if (outs.isEmpty()) outs.add(ItemStack.EMPTY);
                ItemStack machine = new ItemStack(pr.machine());
                found.add(new DisplayRecipe("process", machine, pr.inputs(), Math.min(3, Math.max(1, pr.inputs().size())), 1,
                        List.copyOf(outs), tr("process_meta", pr.fe(), pr.ticks())));
            }
        }
        activeRecipes = found;
        recipeIdx = Math.clamp(recipeIdx, 0, Math.max(0, activeRecipes.size() - 1));
    }

    private static boolean usesItem(List<Ingredient> list, ItemStack probe) {
        for (var ing : list) if (!ing.isEmpty() && ing.test(probe)) return true;
        return false;
    }

    @Override protected void init() {
        buildCatalog();
        layout = computeLayout(width, height);
        int left = layout.left(), top = layout.top(), w = layout.w(), h = layout.h();

        prevPageBtn = null;
        nextPageBtn = null;

        addRenderableWidget(new LabButton(left + w - 22, top + 3, 18, 16, Component.literal("×"), false, b -> onClose()));
        if (layout.compact()) {
            addRenderableWidget(new LabButton(left + w - 82, top + 3, 56, 16,
                    tr(compactInspector ? "tab_catalog" : "tab_recipe"), false, b -> {
                compactInspector = !compactInspector;
                rebuildWidgets();
            }).selected(compactInspector));
        }

        boolean showCatalog = !layout.compact() || !compactInspector;
        boolean showInspector = !layout.compact() || compactInspector;

        String prevQuery = search == null ? "" : search.getValue();
        if (showCatalog) {
            int scopeW = 58;
            int searchW = layout.gw() - scopeW - 4;
            search = new EditBox(font, layout.gx(), top + 26, searchW, 16, tr("search"));
            search.setMaxLength(48);
            search.setHint(tr("search"));
            search.setValue(prevQuery);
            search.setResponder(s -> { page = 0; refreshFilter(); });
            addRenderableWidget(search);

            addRenderableWidget(new LabButton(layout.gx() + searchW + 4, top + 25, scopeW, 18,
                    tr(onlyMod ? "scope.mod" : "scope.all"), false, b -> {
                onlyMod = !onlyMod;
                page = 0;
                refreshFilter();
                rebuildWidgets();
            }));

            prevPageBtn = addRenderableWidget(new LabButton(layout.gx(), top + h - 24, 38, 17, Component.literal("<"), false, b -> {
                if (page > 0) { page--; updatePageButtons(); }
            }));
            nextPageBtn = addRenderableWidget(new LabButton(layout.gx() + layout.gw() - 38, top + h - 24, 38, 17, Component.literal(">"), false, b -> {
                if (page < maxPageIndex()) { page++; updatePageButtons(); }
            }));
        }

        refreshFilter();
        refreshRecipes();

        if (showInspector) {
            int rx = layout.rx();
            int backW = layout.compact() ? 46 : 48;
            int usesW = layout.compact() ? 60 : 62;
            var backBtn = addRenderableWidget(new LabButton(rx, top + 25, backW, 18, tr("back"), false, b -> {
                if (!history.isEmpty()) selectItem(history.pop(), false);
            }));
            backBtn.active = !history.isEmpty();

            addRenderableWidget(new LabButton(rx + backW + 4, top + 25, usesW, 18,
                    tr(showUses ? "mode.uses" : "mode.craft"), false, b -> {
                showUses = !showUses;
                recipeIdx = 0;
                refreshRecipes();
                rebuildWidgets();
            }).selected(showUses));

            if (activeRecipes.size() > 1) {
                addRenderableWidget(new LabButton(layout.variantPrevX(), top + 25, 22, 18, Component.literal("<"), false, b -> {
                    recipeIdx = Math.floorMod(recipeIdx - 1, activeRecipes.size());
                    rebuildWidgets();
                }));
                addRenderableWidget(new LabButton(layout.variantNextX(), top + 25, 22, 18, Component.literal(">"), false, b -> {
                    recipeIdx = (recipeIdx + 1) % activeRecipes.size();
                    rebuildWidgets();
                }));
            }
        }
    }

    private ItemStack cycleIngredient(Ingredient ing) {
        if (ing == null || ing.isEmpty()) return ItemStack.EMPTY;
        var items = ing.getItems();
        if (items.length == 0) return ItemStack.EMPTY;
        long tick = minecraft != null && minecraft.level != null ? minecraft.level.getGameTime() : 0;
        return items[(int) ((tick / 24) % items.length)];
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        hoveredStack = null;
        clickableSlots.clear();
        if (layout == null) layout = computeLayout(width, height);
        int left = layout.left(), top = layout.top(), w = layout.w(), h = layout.h();

        panel(g, left, top, w, h);
        fit(g, font, tr("title"), left + 8, top + 7, layout.compact() ? 140 : 210, CYAN);
        if (!layout.compact()) {
            fit(g, font, tr("count", filtered.size()), left + 224, top + 7, 195, MUTED);
        }

        boolean showCatalog = !layout.compact() || !compactInspector;
        boolean showInspector = !layout.compact() || compactInspector;

        if (showCatalog) {
            int gx = layout.gx(), gy = layout.gy(), gw = layout.gw(), gh = layout.gh();
            g.fill(gx, gy, gx + gw, gy + gh, INK);
            g.renderOutline(gx, gy, gw, gh, LINE);

            int cols = layout.gridCols();
            int ps = layout.pageSize();
            int start = page * ps;
            int gridLeft = gx + (gw - cols * CELL) / 2;
            int gridTop = gy + 4;
            for (int i = 0; i < ps && start + i < filtered.size(); i++) {
                Item item = filtered.get(start + i);
                int cx = gridLeft + (i % cols) * CELL;
                int cy = gridTop + (i / cols) * CELL;
                boolean isSel = item == selected;
                boolean hov = mx >= cx && mx < cx + 20 && my >= cy && my < cy + 20;
                g.fill(cx, cy, cx + 20, cy + 20, isSel ? 0xff224c66 : hov ? 0xff19394d : 0xff0c1b29);
                g.renderOutline(cx, cy, 20, 20, isSel ? CYAN : hov ? GOLD : LINE);
                ItemStack st = new ItemStack(item);
                g.renderItem(st, cx + 2, cy + 2);
                clickableSlots.add(new SlotHit(cx, cy, st));
                if (hov) hoveredStack = st;
            }
            int totalPages = Math.max(1, (filtered.size() + ps - 1) / ps);
            fit(g, font, Component.literal((page + 1) + " / " + totalPages),
                    gx + gw / 2 - 20, top + h - 19, 44, PAPER);
        }

        if (showInspector) {
            int rx = layout.rx(), ry = layout.ry(), rw = layout.rw(), rh = layout.rh();
            g.fill(rx, ry, rx + rw, ry + rh, INK);
            g.renderOutline(rx, ry, rw, rh, LINE);

            if (activeRecipes.size() > 1) {
                int labelX = layout.variantPrevX() + 24;
                int labelW = Math.max(16, layout.variantNextX() - labelX - 2);
                fit(g, font, Component.literal((recipeIdx + 1) + "/" + activeRecipes.size()), labelX, top + 30, labelW, GOLD);
            }

            if (selected != null) {
                ItemStack selStack = new ItemStack(selected);
                g.renderItem(selStack, rx + 8, ry + 7);
                fit(g, font, selStack.getHoverName(), rx + 28, ry + 7, rw - 36, PAPER);
                fit(g, font, Component.literal(BuiltInRegistries.ITEM.getKey(selected).toString()), rx + 28, ry + 19, rw - 36, MUTED);
                g.fill(rx + 6, ry + 31, rx + rw - 6, ry + 32, LINE);
            }

            if (activeRecipes.isEmpty()) {
                paragraph(g, font, tr(showUses ? "no_uses" : "no_recipe"), rx + 10, ry + 44, rw - 20, 64, GOLD);
            } else {
                var dr = activeRecipes.get(recipeIdx);
                g.renderItem(dr.station(), rx + 8, ry + 37);
                fit(g, font, dr.station().getHoverName(), rx + 28, ry + 38, rw - 36, CYAN);
                fit(g, font, dr.meta(), rx + 28, ry + 49, rw - 36, MUTED);

                int sx = rx + 10, sy = ry + 70;
                if (dr.kind().equals("crafting")) {
                    for (int r = 0; r < 3; r++) {
                        for (int c = 0; c < 3; c++) {
                            int x0 = sx + c * CELL, y0 = sy + r * CELL;
                            ItemStack ingStack = cycleIngredient(dr.grid().get(r * 3 + c));
                            drawRecipeSlot(g, x0, y0, ingStack, mx, my, false, false);
                        }
                    }
                } else {
                    for (int i = 0; i < Math.min(3, dr.grid().size()); i++) {
                        drawRecipeSlot(g, sx + i * CELL, sy + 22, cycleIngredient(dr.grid().get(i)), mx, my, false, false);
                    }
                }
                fit(g, font, Component.literal("==>"), sx + 74, sy + 28, 26, GOLD);
                drawOutputs(g, layout.outputX(), layout.outputY(), rx + rw - 8, dr.outputs(), mx, my);
                paragraph(g, font, tr("click_tip"), rx + 10, ry + rh - 26, rw - 20, 22, MUTED);
            }
        }

        for (var widget : renderables) widget.render(g, mx, my, partial);
        if (hoveredStack != null && !hoveredStack.isEmpty()) {
            g.renderTooltip(font, hoveredStack, mx, my);
        }
    }

    private void drawOutputs(GuiGraphics g, int ox, int oy, int maxRight, List<ItemStack> outputs, int mx, int my) {
        if (outputs.size() <= 1) {
            ItemStack st = outputs.isEmpty() ? ItemStack.EMPTY : outputs.getFirst();
            boolean focus = selected != null && !st.isEmpty() && st.is(selected);
            drawRecipeSlot(g, ox, oy, st, mx, my, true, focus);
            return;
        }
        // Multi-output process recipes (e.g., XFEL alloy/flux/target producing molecular_movie as 2nd output)
        boolean canRow = ox + outputs.size() * 25 <= maxRight;
        int startY = canRow ? oy : Math.max(layout.ry() + 66, oy - ((outputs.size() - 1) * 12));
        for (int i = 0; i < outputs.size(); i++) {
            ItemStack st = outputs.get(i);
            int x = canRow ? ox + i * 25 : ox;
            int y = canRow ? oy : startY + i * 24;
            boolean focus = selected != null && !st.isEmpty() && st.is(selected);
            drawRecipeSlot(g, x, y, st, mx, my, true, focus);
        }
    }

    private void drawRecipeSlot(GuiGraphics g, int x, int y, ItemStack stack, int mx, int my, boolean output, boolean highlight) {
        boolean hov = mx >= x && mx < x + 22 && my >= y && my < y + 22;
        g.fill(x, y, x + 22, y + 22, highlight ? 0xff163b4d : hov ? 0xff1e455c : 0xff091521);
        g.renderOutline(x, y, 22, 22, highlight ? CYAN : output ? GOLD : hov ? CYAN : LINE);
        if (highlight) g.renderOutline(x - 1, y - 1, 24, 24, GOLD);
        if (!stack.isEmpty()) {
            g.renderItem(stack, x + 3, y + 3);
            g.renderItemDecorations(font, stack, x + 3, y + 3);
            clickableSlots.add(new SlotHit(x, y, stack));
            if (hov) hoveredStack = stack;
        }
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        if (button == 0) {
            for (var hit : clickableSlots) {
                if (mx >= hit.x() && mx < hit.x() + 22 && my >= hit.y() && my < hit.y() + 22 && !hit.stack().isEmpty()) {
                    showUses = false;
                    selectItem(hit.stack().getItem(), true);
                    return true;
                }
            }
        }
        return false;
    }

    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int maxPage = maxPageIndex();
        if (sy < 0 && page < maxPage) { page++; updatePageButtons(); return true; }
        if (sy > 0 && page > 0) { page--; updatePageButtons(); return true; }
        return super.mouseScrolled(mx, my, sx, sy);
    }
}
