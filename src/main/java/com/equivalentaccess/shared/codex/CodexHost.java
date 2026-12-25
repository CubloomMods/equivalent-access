package com.equivalentaccess.shared.codex;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;

/**
 * What a panel may ask of the Codex window that hosts it. Keeps panels independent of the screen
 * class.
 */
public interface CodexHost {
    /** Inner area of the window, in screen coordinates. */
    int left();

    int top();

    int width();

    int height();

    /**
     * The player's EMC right now (kept in sync by the game, so it moves as income is paid). Clamped
     * to a long.
     */
    long emc();

    Font font();

    Minecraft minecraft();

    /** Adds a widget that is drawn and clicked while this panel is shown. */
    <T extends GuiEventListener & Renderable & NarratableEntry> T add(T widget);

    /**
     * The panel of another tab (created on first use), so slices can push data to each other's
     * panels.
     */
    CodexPanel panel(String tabId);

    /** Rebuilds all widgets (call after your data changed). */
    void rebuild();
}
