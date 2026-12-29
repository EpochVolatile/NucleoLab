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

    // The client draws the vanilla bars before our instruments. Measure the rows
    // it actually drew, including any changes in inter-row spacing by other mods.
    static void begin(net.neoforged.neoforge.client.event.RenderGuiEvent.Pre event) { top=6; }
    static void row(net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent.BossEventProgress event) {
        top=Math.max(top,event.getY()+10);
    }
    static int top(){return top;}

    static void added(ToastAddEvent event) {
        var toast = event.getToast();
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

    static int width() { return width; }
}
