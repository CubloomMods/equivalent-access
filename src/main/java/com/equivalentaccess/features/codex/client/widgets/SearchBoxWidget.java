package com.equivalentaccess.features.codex.client.widgets;

import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/**
 * A text box for dark words on parchment. The vanilla one gives its text a drop shadow, which
 * smears dark letters, so this one draws the words and the cursor itself and leaves the editing to
 * vanilla.
 */
public final class SearchBoxWidget extends EditBox {
    /** How long the cursor stays on or off. */
    private static final long BLINK_MILLIS = 500;

    /** The font the text is drawn in. */
    private final Font font;

    /** What shows while nothing is typed. */
    private Component empty;

    /** The colour of typed text. */
    private int color;

    /** The colour of the placeholder. */
    private final int emptyColor;

    /** A box for the words, saying {@code empty} while it holds none. */
    public SearchBoxWidget(
            Font font,
            int x,
            int y,
            int width,
            int height,
            Component empty,
            int color,
            int emptyColor) {
        super(font, x, y, width, height, empty);
        this.font = font;
        this.empty = empty;
        this.color = color;
        this.emptyColor = emptyColor;
        setBordered(false);
    }

    /** Says {@code words} while it holds none, and draws typed words in {@code typed}. */
    public void show(Component words, int typed) {
        empty = words;
        color = typed;
    }

    /** Draws the text so that the cursor is always inside the box. */
    @Override
    public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        String value = getValue();
        if (value.isEmpty() && !isFocused()) {
            g.drawString(font, empty, getX(), getY(), emptyColor, false);
            return;
        }
        int cursor = Math.min(getCursorPosition(), value.length());
        int room = getWidth() - font.width("_");
        String before = font.plainSubstrByWidth(value.substring(0, cursor), room, true);
        String after = font.plainSubstrByWidth(value.substring(cursor), room - font.width(before));
        g.drawString(font, before, getX(), getY(), color, false);
        int cursorX = getX() + font.width(before);
        g.drawString(font, after, cursorX, getY(), color, false);
        if (isFocused() && Util.getMillis() / BLINK_MILLIS % 2 == 0) {
            g.fill(cursorX, getY() - 1, cursorX + 1, getY() + font.lineHeight, color);
        }
    }
}
