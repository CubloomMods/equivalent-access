package com.equivalentaccess.features.codex.client.gateways;

import net.minecraft.client.gui.GuiGraphics;

/** What a tab may ask of whoever knows creatures: their faces. */
public interface CreatureFacesGateway {
    /** Draws a creature's head in a square. */
    public void draw(GuiGraphics g, String entityId, int x, int y, int size);
}
