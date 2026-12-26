package com.equivalentaccess.features.bestiary.client;

import com.equivalentaccess.features.bestiary.domain.JournalRow;
import com.equivalentaccess.shared.platform.ModIds;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The wax seal of a creature: a ring that fills from below until the sigil is unlocked. Both
 * pictures are sprites a resource pack can replace.
 */
final class Seals {
    private Seals() {}

    static void draw(GuiGraphics g, JournalRow row, int x, int y, int size) {
        if (!row.sigil()) return;
        g.blitSprite(ModIds.id("codex/seal_empty"), x, y, size, size);
        int filled = (int) Math.floor(size * row.share());
        if (filled <= 0) return;
        g.enableScissor(x, y + size - filled, x + size, y + size);
        g.blitSprite(ModIds.id("codex/seal"), x, y, size, size);
        g.disableScissor();
    }
}
