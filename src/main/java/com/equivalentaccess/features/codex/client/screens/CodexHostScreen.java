package com.equivalentaccess.features.codex.client.screens;

import com.equivalentaccess.features.codex.domain.entities.CodexThemeEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;

/**
 * What a panel may ask of the Codex window that hosts it. Keeps panels independent of the screen
 * class.
 */
public interface CodexHostScreen {
    /** Inner area of the window, in screen coordinates. */
    int left();

    /** Top edge of the window, in screen coordinates. */
    int top();

    /** Inner width of the window. */
    int width();

    /** Inner height of the window. */
    int height();

    /** The copper the player holds, as the server last said. */
    long balance();

    /**
     * A page wrote {@code amount} ending at {@code right}, on the screen; pointing at it then shows
     * all of a shortened one.
     */
    void balanceAt(long amount, int right, int top);

    /** The colours to draw with. */
    CodexThemeEntity theme();

    /** The font panels draw with. */
    public Font font();

    /** The client. */
    Minecraft minecraft();

    /** Adds a widget that is drawn and clicked while this panel is shown. */
    public <T extends GuiEventListener & Renderable & NarratableEntry> T add(T widget);

    /** Plays one of the mod's sounds by its name in {@code sounds.json}, as the player set them. */
    public void play(String sound);

    /** Gives a widget the keyboard, so that Tab moves on from it. */
    void focus(GuiEventListener widget);

    /**
     * The panel of another tab (created on first use), so slices can push data to each other's
     * panels.
     */
    CodexPanelScreen panel(String tabId);

    /** True when this tab is the one on screen. */
    boolean shows(String tabId);

    /** Rebuilds all widgets (call after your data changed). */
    void rebuild();
}
