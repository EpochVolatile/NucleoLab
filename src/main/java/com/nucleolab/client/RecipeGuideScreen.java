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
 * Supports Chinese/English search, clicking any ingredient to drill down, history back-stack, and Uses view.
 */
public final class RecipeGuideScreen extends Screen {
    static final KeyMapping OPEN_KEY = new KeyMapping("recipeui.nucleolab.key", GLFW.GLFW_KEY_R, "key.categories.inventory");
    private static final int COLS = 6, ROWS = 8, PER_PAGE = COLS * ROWS;

    private record DisplayRecipe(String kind, ItemStack station, List<Ingredient> grid, int gw, int gh,
                                 ItemStack result, Component meta) {}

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
    private int page, recipeIdx;
    private int left, top, w, h;
    private EditBox search;
    private ItemStack hoveredStack;
    private boolean initializedCatalog;

    private RecipeGuideScreen(Item initial) {
        super(tr("title"));
        this.selected = initial;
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
        // Also ensure every NucleoLab item with a recipe or process is listed in clean registry order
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
        int maxPage = Math.max(0, (filtered.size() - 1) / PER_PAGE);
        page = Math.clamp(page, 0, maxPage);
    }

    private void selectItem(Item next, boolean pushHistory) {
        if (next == null || next == Items.AIR) return;
        if (pushHistory && selected != null && selected != next) {
            history.push(selected);
            if (history.size() > 24) history.removeLast();
        }
        selected = next;
        recipeIdx = 0;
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
                found.add(new DisplayRecipe("crafting", new ItemStack(Items.CRAFTING_TABLE), grid, gw, gh, out,
                        tr(cr instanceof ShapedRecipe ? "shaped" : "shapeless")));
            } else if (r instanceof AbstractCookingRecipe cook) {
                ItemStack out = cook.getResultItem(reg);
                boolean match = showUses ? usesItem(cook.getIngredients(), probe) : (!out.isEmpty() && out.is(selected));
                if (!match) continue;
                Item station = r instanceof BlastingRecipe ? Items.BLAST_FURNACE
                        : r instanceof SmokingRecipe ? Items.SMOKER : Items.FURNACE;
                found.add(new DisplayRecipe("cooking", new ItemStack(station), cook.getIngredients(), 1, 1, out,
                        tr("cooking", cook.getCookingTime() / 20)));
            } else if (r instanceof StonecutterRecipe cut) {
                ItemStack out = cut.getResultItem(reg);
                boolean match = showUses ? usesItem(cut.getIngredients(), probe) : (!out.isEmpty() && out.is(selected));
                if (!match) continue;
                found.add(new DisplayRecipe("stonecut", new ItemStack(Items.STONECUTTER), cut.getIngredients(), 1, 1, out,
                        tr("stonecut")));
            } else if (r instanceof ProcessRecipe pr) {
                boolean match;
                if (showUses) {
                    match = pr.inputs().stream().anyMatch(i -> i.test(probe));
                } else {
                    match = pr.products().stream().anyMatch(o -> !o.isEmpty() && o.is(selected));
                }
                if (!match) continue;
                ItemStack res = pr.products().isEmpty() ? ItemStack.EMPTY : pr.products().getFirst();
                ItemStack machine = new ItemStack(pr.machine());
                found.add(new DisplayRecipe("process", machine, pr.inputs(), Math.min(3, Math.max(1, pr.inputs().size())), 1, res,
                        tr("process_meta", pr.fe(), pr.ticks())));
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
        w = Math.min(462, width - 12);
        h = Math.min(266, height - 12);
        left = (width - w) / 2;
        top = (height - h) / 2;

        String prevQuery = search == null ? "" : search.getValue();
        search = new EditBox(font, left + 10, top + 27, 134, 16, tr("search"));
        search.setMaxLength(48);
        search.setHint(tr("search"));
        search.setValue(prevQuery);
        search.setResponder(s -> { page = 0; refreshFilter(); });
        addRenderableWidget(search);

        addRenderableWidget(new LabButton(left + 148, top + 26, 62, 18, tr(onlyMod ? "scope.mod" : "scope.all"), false, b -> {
            onlyMod = !onlyMod;
            page = 0;
            refreshFilter();
            rebuildWidgets();
        }));
        addRenderableWidget(new LabButton(left + w - 26, top + 3, 18, 17, Component.literal("×"), false, b -> onClose()));

        refreshFilter();
        refreshRecipes();

        int maxPage = Math.max(0, (filtered.size() - 1) / PER_PAGE);
        var prevBtn = addRenderableWidget(new LabButton(left + 10, top + h - 25, 42, 17, Component.literal("<"), false, b -> {
            if (page > 0) { page--; rebuildWidgets(); }
        }));
        prevBtn.active = page > 0;
        var nextBtn = addRenderableWidget(new LabButton(left + 168, top + h - 25, 42, 17, Component.literal(">"), false, b -> {
            if (page < maxPage) { page++; rebuildWidgets(); }
        }));
        nextBtn.active = page < maxPage;

        int rx = left + 220;
        var backBtn = addRenderableWidget(new LabButton(rx, top + 26, 52, 18, tr("back"), false, b -> {
            if (!history.isEmpty()) selectItem(history.pop(), false);
        }));
        backBtn.active = !history.isEmpty();

        addRenderableWidget(new LabButton(rx + 56, top + 26, 66, 18, tr(showUses ? "mode.uses" : "mode.craft"), false, b -> {
            showUses = !showUses;
            recipeIdx = 0;
            refreshRecipes();
            rebuildWidgets();
        }).selected(showUses));

        if (activeRecipes.size() > 1) {
            addRenderableWidget(new LabButton(rx + 128, top + 26, 22, 18, Component.literal("<"), false, b -> {
                recipeIdx = Math.floorMod(recipeIdx - 1, activeRecipes.size());
                rebuildWidgets();
            }));
            addRenderableWidget(new LabButton(rx + 194, top + 26, 22, 18, Component.literal(">"), false, b -> {
                recipeIdx = (recipeIdx + 1) % activeRecipes.size();
                rebuildWidgets();
            }));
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

        panel(g, left, top, w, h);
        fit(g, font, tr("title"), left + 10, top + 7, 220, CYAN);
        fit(g, font, tr("count", filtered.size()), left + 240, top + 7, 175, MUTED);

        // Left item grid
        int gx = left + 10, gy = top + 49;
        int gw = 200, gh = h - 78;
        g.fill(gx, gy, gx + gw, gy + gh, INK);
        g.renderOutline(gx, gy, gw, gh, LINE);

        int start = page * PER_PAGE;
        int cell = 24;
        int gridLeft = gx + (gw - COLS * cell) / 2;
        int gridTop = gy + 4;
        for (int i = 0; i < PER_PAGE && start + i < filtered.size(); i++) {
            Item item = filtered.get(start + i);
            int cx = gridLeft + (i % COLS) * cell;
            int cy = gridTop + (i / COLS) * cell;
            if (cy + 20 > gy + gh) break;
            boolean isSel = item == selected;
            boolean hov = mx >= cx && mx < cx + 20 && my >= cy && my < cy + 20;
            g.fill(cx, cy, cx + 20, cy + 20, isSel ? 0xff224c66 : hov ? 0xff19394d : 0xff0c1b29);
            g.renderOutline(cx, cy, 20, 20, isSel ? CYAN : hov ? GOLD : LINE);
            ItemStack st = new ItemStack(item);
            g.renderItem(st, cx + 2, cy + 2);
            clickableSlots.add(new SlotHit(cx, cy, st));
            if (hov) hoveredStack = st;
        }
        int maxPage = Math.max(1, (filtered.size() + PER_PAGE - 1) / PER_PAGE);
        fit(g, font, Component.literal((page + 1) + " / " + maxPage), left + 92, top + h - 20, 44, PAPER);

        // Right recipe inspector panel
        int rx = left + 220, ry = top + 49, rw = w - 230, rh = h - 59;
        g.fill(rx, ry, rx + rw, ry + rh, INK);
        g.renderOutline(rx, ry, rw, rh, LINE);

        if (activeRecipes.size() > 1) {
            fit(g, font, Component.literal((recipeIdx + 1) + "/" + activeRecipes.size()), rx + 156, top + 31, 36, GOLD);
        }

        if (selected != null) {
            ItemStack selStack = new ItemStack(selected);
            g.renderItem(selStack, rx + 8, ry + 8);
            fit(g, font, selStack.getHoverName(), rx + 30, ry + 8, rw - 38, PAPER);
            fit(g, font, Component.literal(BuiltInRegistries.ITEM.getKey(selected).toString()), rx + 30, ry + 20, rw - 38, MUTED);
            g.fill(rx + 8, ry + 33, rx + rw - 8, ry + 34, LINE);
        }

        if (activeRecipes.isEmpty()) {
            paragraph(g, font, tr(showUses ? "no_uses" : "no_recipe"), rx + 12, ry + 48, rw - 24, 60, GOLD);
        } else {
            var dr = activeRecipes.get(recipeIdx);
            g.renderItem(dr.station(), rx + 10, ry + 40);
            fit(g, font, dr.station().getHoverName(), rx + 30, ry + 42, rw - 40, CYAN);
            fit(g, font, dr.meta(), rx + 30, ry + 53, rw - 40, MUTED);

            int sx = rx + 14, sy = ry + 74;
            if (dr.kind().equals("crafting")) {
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        int x0 = sx + c * 24, y0 = sy + r * 24;
                        ItemStack ingStack = cycleIngredient(dr.grid().get(r * 3 + c));
                        drawRecipeSlot(g, x0, y0, ingStack, mx, my, false);
                    }
                }
                fit(g, font, Component.literal("==>"), sx + 78, sy + 28, 30, GOLD);
                drawRecipeSlot(g, sx + 114, sy + 22, dr.result(), mx, my, true);
            } else {
                for (int i = 0; i < Math.min(3, dr.grid().size()); i++) {
                    drawRecipeSlot(g, sx + i * 24, sy + 22, cycleIngredient(dr.grid().get(i)), mx, my, false);
                }
                fit(g, font, Component.literal("==>"), sx + 78, sy + 28, 30, GOLD);
                drawRecipeSlot(g, sx + 114, sy + 22, dr.result(), mx, my, true);
            }
            paragraph(g, font, tr("click_tip"), rx + 12, ry + rh - 30, rw - 24, 24, MUTED);
        }

        for (var widget : renderables) widget.render(g, mx, my, partial);
        if (hoveredStack != null && !hoveredStack.isEmpty()) {
            g.renderTooltip(font, hoveredStack, mx, my);
        }
    }

    private void drawRecipeSlot(GuiGraphics g, int x, int y, ItemStack stack, int mx, int my, boolean output) {
        boolean hov = mx >= x && mx < x + 22 && my >= y && my < y + 22;
        g.fill(x, y, x + 22, y + 22, hov ? 0xff1e455c : 0xff091521);
        g.renderOutline(x, y, 22, 22, output ? GOLD : hov ? CYAN : LINE);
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
        int maxPage = Math.max(0, (filtered.size() - 1) / PER_PAGE);
        if (sy < 0 && page < maxPage) { page++; rebuildWidgets(); return true; }
        if (sy > 0 && page > 0) { page--; rebuildWidgets(); return true; }
        return super.mouseScrolled(mx, my, sx, sy);
    }
}
