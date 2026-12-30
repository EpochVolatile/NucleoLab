package com.nucleolab.client;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.Toast;
import net.neoforged.neoforge.client.event.ToastAddEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Reserve actual toast widths, including language-dependent multiline warnings.
 * The toast manager owns their lifetimes and knows when a notification has slid away. */
final class ToastSpace {
    private ToastSpace() {}
    private static final Set<Toast> seen = Collections.newSetFromMap(new WeakHashMap<>());
    private static int width;
    private static int top = 6;
    private static int left, right;

    // The client draws the vanilla bars before our instruments. Measure the rows
    // it actually drew, including any changes in inter-row spacing by other mods.
    static void begin(net.neoforged.neoforge.client.event.RenderGuiEvent.Pre event) { top=6; left=right=0; }
    static void row(net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent.BossEventProgress event) {
        top=Math.max(top,event.getY()+10);
    }
    static int top(){return top;}

    // Called by the instruments as they draw, before the projection layer.
    static void occupy(int screen, HudLayout box, int height) {
        int floor = box.y() + height + 4;
        if (box.x() < screen/2) left = Math.max(left, floor);
        if (box.x() + box.width() > screen/2) right = Math.max(right, floor);
    }
    static HudLayout projection(int screen, int height) {
        int slots = 0;
        for (var toast : seen) slots += toast.slotCount();
        int banner = slots == 0 ? 0 : Math.min(5, slots) * 32 + 3;
        return PlanLayout.status(screen, height, left, Math.max(right, banner));
    }

    static void added(ToastAddEvent event) {
        var toast = event.getToast();
        // Wrap only the stock advancement banner. Recipe, tutorial, system and
        // third-party notifications keep their own timing and identity.
        if (toast.getClass() == net.minecraft.client.gui.components.toasts.AdvancementToast.class) {
            event.setCanceled(true);
            Minecraft.getInstance().getToasts().addToast(new ReadingToast(toast));
            return;
        }
        seen.add(toast);
        width = Math.max(width, toast.width());
    }

    static void tick(ClientTickEvent.Post ignored) {
        var manager = Minecraft.getInstance().getToasts();
        width = 0;
        for (var it = seen.iterator(); it.hasNext();) {
            var toast = it.next();
            if (manager.getToast(toast.getClass(), toast.getToken()) == null) it.remove();
            else width = Math.max(width, toast.width());
        }
    }

    private static final class ReadingToast implements Toast {
        private final Toast banner;
        private final ReadingTime clock = new ReadingTime();

        ReadingToast(Toast banner) { this.banner = banner; }
        @Override public int width() { return banner.width(); }
        @Override public int height() { return banner.height(); }
        @Override public Object getToken() { return banner.getToken(); }

        @Override public Visibility render(net.minecraft.client.gui.GuiGraphics gui,
                net.minecraft.client.gui.components.toasts.ToastComponent manager, long elapsed) {
            var screen = manager.getMinecraft().screen;
            boolean hidden = screen != null && screen.getClass().getPackage() == ToastSpace.class.getPackage();
            long displayed = clock.update(elapsed, hidden);
            return hidden ? Visibility.SHOW : banner.render(gui, manager, displayed);
        }
    }

    static int width() { return width; }
}
