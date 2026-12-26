package com.equivalentaccess.features.bestiary.client;

import com.equivalentaccess.shared.codex.CodexHost;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Words placed on a journal page. */
final class JournalText {
    private static final int RIGHT = 166;

    private JournalText() {}

    static void centred(CodexHost host, GuiGraphics g, Component text, int y, int color) {
        int x = host.left() + (host.width() - host.font().width(text)) / 2;
        g.drawString(host.font(), text, x, host.top() + y, color, false);
    }

    static void right(CodexHost host, GuiGraphics g, String text, int y, int color) {
        int x = host.left() + RIGHT - host.font().width(text);
        g.drawString(host.font(), text, x, host.top() + y, color, false);
    }
}
