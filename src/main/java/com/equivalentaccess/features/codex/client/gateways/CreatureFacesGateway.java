package com.equivalentaccess.features.codex.client.gateways;

import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import net.minecraft.client.gui.GuiGraphics;

/** What a tab may ask of whoever knows creatures: their faces, and their own page. */
public interface CreatureFacesGateway {
    /** Draws a creature's head in a square. */
    public void draw(GuiGraphics g, String entityId, int x, int y, int size);

    /** Shows the tab about creatures, open at this one. */
    public void open(CodexHostScreen host, String entityId);
}
