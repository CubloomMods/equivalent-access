package com.equivalentaccess.features.codex.client.renderers;

import com.equivalentaccess.features.codex.client.calculators.BarCalculator;
import com.equivalentaccess.features.codex.domain.entities.CodexThemeEntity;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.client.gui.GuiGraphics;

/** The parts a row of a list is made of, at places on the screen. */
public final class CardRenderer {
    /** Holds functions only: never made. */
    private CardRenderer() {}

    /** A row's card; {@code off} for one that is not yet the player's. */
    public static void card(
            GuiGraphics g,
            CodexThemeEntity theme,
            int x,
            int y,
            int width,
            int height,
            boolean off) {
        g.fill(x, y, x + width, y + height, off ? theme.cardOff() : theme.card());
        g.renderOutline(x, y, width, height, theme.cardLine());
    }

    /** A bar filled with {@code colour} by {@code done} of {@code whole}. */
    public static void bar(
            GuiGraphics g,
            CodexThemeEntity theme,
            int x,
            int y,
            int width,
            int height,
            long done,
            long whole,
            int colour) {
        g.fill(x, y, x + width, y + height, theme.track());
        int filled = BarCalculator.filled(done, whole, width - 2);
        g.fill(x + 1, y + 1, x + 1 + filled, y + height - 1, colour);
    }

    /** The slot an icon sits in. */
    public static void slot(GuiGraphics g, int x, int y, int size) {
        g.blitSprite(ModIdFormatter.id("codex/slot"), x, y, size, size);
    }
}
