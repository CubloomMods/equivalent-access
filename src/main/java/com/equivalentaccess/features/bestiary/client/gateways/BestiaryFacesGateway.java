package com.equivalentaccess.features.bestiary.client.gateways;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.client.renderers.HeadIconRenderer;
import com.equivalentaccess.features.bestiary.client.screens.BestiaryScreen;
import com.equivalentaccess.features.codex.client.gateways.CreatureFacesGateway;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import net.minecraft.client.gui.GuiGraphics;

/** The Bestiary's faces and pages, offered to the other tabs. */
public final class BestiaryFacesGateway implements CreatureFacesGateway {
    /** Draws heads as the contents page does. */
    private final HeadIconRenderer heads = new HeadIconRenderer();

    /** A resource pack's sprite, or the creature's model. */
    @Override
    public void draw(GuiGraphics g, String entityId, int x, int y, int size) {
        heads.draw(g, entityId, x, y, size);
    }

    /** Opens the Bestiary at this creature; its contents when the player has not met it. */
    @Override
    public void open(CodexHostScreen host, String entityId) {
        host.showTab(Constants.Bestiary.TAB);
        if (host.shows(Constants.Bestiary.TAB)
                && host.panel(Constants.Bestiary.TAB) instanceof BestiaryScreen panel) {
            panel.look(entityId);
        }
    }
}
