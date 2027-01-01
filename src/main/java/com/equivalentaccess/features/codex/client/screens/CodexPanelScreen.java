package com.equivalentaccess.features.codex.client.screens;

import net.minecraft.client.gui.GuiGraphics;

/** One tab's content inside the Codex window. Created by the tab's factory, owned by the window. */
public interface CodexPanelScreen {
    /**
     * (Re)builds this panel's widgets. Called on open, on resize and whenever the host rebuilds.
     */
    void init(CodexHostScreen host);

    /** Draws everything except the widgets added via the host (those are drawn by the window). */
    void render(CodexHostScreen host, GuiGraphics g, int mouseX, int mouseY, float partialTick);

    /**
     * The room this panel wants beside the window, on its right, 0 for none. The window then moves
     * left so that both are centred, and the panel draws and clicks there itself.
     */
    default int sideWidth(CodexHostScreen host) {
        return 0;
    }

    /** Called each time the tab becomes the shown one. */
    default void onShow() {}

    /** Called every client tick while shown. */
    public default void tick() {}

    /** Panel-specific clicks that are not widget clicks. Return true if handled. */
    default boolean mouseClicked(double mouseX, double mouseY, int button) {
        return false;
    }

    /** The mouse moving with a button held, after this panel took the click. */
    default void mouseDragged(double mouseX, double mouseY) {}

    /**
     * A key pressed while this tab is shown and no text box has the keyboard. Return true if
     * handled.
     */
    default boolean keyPressed(int key) {
        return false;
    }

    /** A mouse button was let go. */
    default void mouseReleased() {}

    /** The mouse wheel over the window. Return true if handled. */
    default boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        return false;
    }
}
