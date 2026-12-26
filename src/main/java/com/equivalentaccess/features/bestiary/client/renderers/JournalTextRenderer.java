package com.equivalentaccess.features.bestiary.client.renderers;

import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Words placed on a journal page. */
public final class JournalTextRenderer {
    /** Where right-aligned text ends, in pixels from the window's left. */
    private static final int RIGHT = 166;

    /** Holds functions only: never made. */
    private JournalTextRenderer() {}

    /** Draws text in the middle of the window. */
    public static void centred(
            CodexHostScreen host, GuiGraphics g, Component text, int y, int color) {
        int x = host.left() + (host.width() - host.font().width(text)) / 2;
        g.drawString(host.font(), text, x, host.top() + y, color, false);
    }

    /** Draws text ending at the page's right edge. */
    public static void right(CodexHostScreen host, GuiGraphics g, String text, int y, int color) {
        int x = host.left() + RIGHT - host.font().width(text);
        g.drawString(host.font(), text, x, host.top() + y, color, false);
    }
}
