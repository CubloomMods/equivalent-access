package com.equivalentaccess.features.codex.client.renderers;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/** Draws coins arcing from one spot to another, one after another. */
public final class CoinFlightRenderer {
    /** No instances: only static members. */
    private CoinFlightRenderer() {}

    /** The coins at {@code progress}, from 0 to 1, of their way between two spots on the screen. */
    public static void draw(
            GuiGraphics g,
            List<Enums.Coin> pieces,
            int fromX,
            int fromY,
            int toX,
            int toY,
            float progress) {
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        // the last coin leaves half way through, so that each has as long to fly
        float apart = 0.5f / Math.max(1, pieces.size());
        for (int i = 0; i < pieces.size(); i++) {
            float own = (progress - i * apart) / 0.5f;
            if (own <= 0 || own >= 1) continue;
            int spread = i % 7 - 3;
            double x = fromX + spread * 7 * (1 - own) + (toX - fromX) * own;
            double arc = Math.sin(own * Math.PI) * (30 - Math.abs(spread) * 4);
            double y = fromY + (toY - fromY) * own - arc;
            g.blit(
                    ModIdFormatter.id("textures/font/coins.png"),
                    (int) x,
                    (int) y,
                    start(pieces.get(i)),
                    0,
                    8,
                    8,
                    24,
                    8);
        }
        g.pose().popPose();
    }

    /** Where a metal's coin starts in the coin picture. */
    private static int start(Enums.Coin coin) {
        return switch (coin) {
            case GOLD -> 0;
            case SILVER -> 8;
            case COPPER -> 16;
        };
    }
}
