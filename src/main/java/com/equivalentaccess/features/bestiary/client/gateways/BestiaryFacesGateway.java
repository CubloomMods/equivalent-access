package com.equivalentaccess.features.bestiary.client.gateways;

import com.equivalentaccess.features.bestiary.client.renderers.HeadIconRenderer;
import com.equivalentaccess.features.codex.client.gateways.CreatureFacesGateway;
import net.minecraft.client.gui.GuiGraphics;

/** The Bestiary's faces, offered to the other tabs. */
public final class BestiaryFacesGateway implements CreatureFacesGateway {
    /** Draws heads as the contents page does. */
    private final HeadIconRenderer heads = new HeadIconRenderer();

    /** A resource pack's sprite, or the creature's model. */
    @Override
    public void draw(GuiGraphics g, String entityId, int x, int y, int size) {
        heads.draw(g, entityId, x, y, size);
    }
}
