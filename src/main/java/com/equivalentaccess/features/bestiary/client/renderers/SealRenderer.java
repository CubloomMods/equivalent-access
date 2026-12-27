package com.equivalentaccess.features.bestiary.client.renderers;

import com.equivalentaccess.features.bestiary.domain.entities.JournalRowEntity;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The wax seal of a creature: a ring that fills from below until the sigil is unlocked, then one
 * picture for each milestone reached. All are sprites a resource pack can replace; it may add
 * {@code seal_4} and further.
 */
public final class SealRenderer {
    /** Holds functions only: never made. */
    private SealRenderer() {}

    /** Draws a line's seal: the tier reached, or one filling up with kills. */
    public static void draw(GuiGraphics g, JournalRowEntity row, int x, int y, int size) {
        if (!row.sigil()) return;
        if (row.sealed() && row.standing().tier() > 0) {
            g.blitSprite(ModIdFormatter.id(tier(row.standing().tier())), x, y, size, size);
            return;
        }
        g.blitSprite(ModIdFormatter.id("codex/seal_empty"), x, y, size, size);
        int filled = (int) Math.floor(size * row.share());
        if (filled <= 0) return;
        g.enableScissor(x, y + size - filled, x + size, y + size);
        g.blitSprite(ModIdFormatter.id("codex/seal"), x, y, size, size);
        g.disableScissor();
    }

    /** The picture of the highest tier up to this one that there is. */
    private static String tier(int reached) {
        for (int tier = reached; tier > 0; tier--) {
            String sprite = "codex/seal_" + tier;
            if (Minecraft.getInstance()
                    .getResourceManager()
                    .getResource(ModIdFormatter.id("textures/gui/sprites/" + sprite + ".png"))
                    .isPresent()) {
                return sprite;
            }
        }
        return "codex/seal";
    }
}
