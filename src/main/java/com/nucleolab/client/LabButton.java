package com.nucleolab.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

final class LabButton extends Button {
    private final boolean emergency;
    private boolean selected;
    private boolean listing;
    private boolean complete;
    private boolean wrap;
    private Component fullLabel;

    @Override public void setMessage(Component label) {
        if (label.equals(fullLabel)) return;
        fullLabel = label;
        var font = Minecraft.getInstance().font;
        int max = Math.max(1, width - (listing ? 18 : 6));
        Component shown = label;
        if (font.width(label) > max && !wrap && !listing && !scaleLabel) {
            if (label.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents tr) {
                String key = "short." + tr.getKey();
                if (net.minecraft.client.resources.language.I18n.exists(key))
                    shown = Component.translatable(key, tr.getArgs());
            }
            if (font.width(shown) > max) {
                String value = shown.getString();
                if (value.matches("[+-][0-9.]+[V%]?")) {
                    shown = Component.literal(value.startsWith("-") ? "−" : "+");
                } else {
                    String head = font.plainSubstrByWidth(value, Math.max(1, max - font.width("…")));
                    shown = Component.literal(head.stripTrailing() + "…");
                }
            }
        }
        setTooltip(font.width(label) > max ? net.minecraft.client.gui.components.Tooltip.create(label) : null);
        super.setMessage(shown);
    }

    @Override protected net.minecraft.network.chat.MutableComponent createNarrationMessage() {
        return wrapDefaultNarrationMessage(fullLabel);
    }

    private void reflow() {
        var text = fullLabel;
        fullLabel = null;
        setMessage(text);
    }

    private boolean scaleLabel;

    LabButton scaled() {
        scaleLabel = true;
        reflow();
        return this;
    }

    LabButton wrapped() {
        wrap = true;
        reflow();
        return this;
    }

    LabButton(int x, int y, int w, int h, Component label, boolean emergency, OnPress handler) {
        super(x, y, w, h, label, handler, DEFAULT_NARRATION);
        this.emergency = emergency;
        setMessage(label);
    }

    LabButton selected(boolean value) {
        selected = value;
        return this;
    }

    LabButton entry(boolean checked) {
        listing = true;
        reflow();
        complete = checked;
        return this;
    }

    @Override protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partial) {
        int edge = !active ? LabUi.LINE : emergency ? 0xffff9087 : isHoveredOrFocused() ? 0xffc2f7ff : 0xff51829c;
        int color = !active ? 0xff172935 : emergency ? (isHoveredOrFocused() ? 0xffee413b : 0xffb42b32)
                : (isHoveredOrFocused() ? 0xff285878 : 0xff1e4056);
        if (listing && !isHoveredOrFocused()) { color = LabUi.INK; edge = LabUi.LINE; }
        if (selected) { color = 0xff25566b; edge = LabUi.CYAN; }
        g.fill(getX(), getY(), getRight(), getBottom(), color);
        g.renderOutline(getX(), getY(), width, height, edge);
        if (selected) g.fill(getX(), getBottom() - 2, getRight(), getBottom(), LabUi.CYAN);
        var font = Minecraft.getInstance().font;
        int available = width - (listing ? 18 : 6);
        int w = Math.min(font.width(getMessage()), available);
        if (listing) {
            int cy = getY() + height / 2;
            g.renderOutline(getX() + 5, cy - 3, 6, 6, complete ? LabUi.GREEN : LabUi.LINE);
            if (complete) g.fill(getX() + 6, cy - 2, getX() + 10, cy + 2, LabUi.GREEN);
        }
        if ((wrap || height >= 23) && height >= 19 && font.width(getMessage()) > w) {
            int padding = listing ? 15 : 4;
            LabUi.paragraph(g, font, getMessage(), getX() + padding, getY() + 3,
                    width - padding - 4, height - 5, selected ? LabUi.CYAN : LabUi.PAPER);
            return;
        }
        LabUi.fit(g, font, getMessage(), getX() + (listing ? 15 : (width - w) / 2), getY() + (height - 8) / 2, w,
                active ? (selected ? LabUi.CYAN : LabUi.PAPER) : 0xff78909e);
    }
}
