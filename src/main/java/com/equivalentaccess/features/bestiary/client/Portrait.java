package com.equivalentaccess.features.bestiary.client;

import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.bestiary.domain.PortraitFit;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;

/**
 * The living creature on its page, seen a little from the side and from above, fitted to the frame
 * and clipped to it. A creature that cannot be made or drawn shows a question mark.
 */
final class Portrait {
    private static final float TURNED = 215;
    private static final float TILT = 15;

    private String shown = "";
    private Optional<BiConsumer<PoseStack, MultiBufferSource>> drawing = Optional.empty();
    private Optional<PortraitFit> fit = Optional.empty();

    void draw(
            GuiGraphics g,
            Font font,
            String entityId,
            double factor,
            int left,
            int top,
            int width,
            int height,
            int ink) {
        if (!shown.equals(entityId)) load(entityId, width, height, factor);
        if (drawing.isPresent() && fit.isPresent()) {
            try {
                CreatureDrawing.draw(g, drawing.get(), fit.get(), left, top, width, height);
                return;
            } catch (RuntimeException ex) {
                // Another mod's model: its error costs the picture, not the game.
                ModConstants.LOG.error("Could not draw {}", entityId, ex);
                drawing = Optional.empty();
            }
        }
        g.drawString(font, "?", left + width / 2 - 2, top + height / 2 - 4, ink, false);
    }

    private void load(String entityId, int width, int height, double factor) {
        shown = entityId;
        fit = Optional.empty();
        drawing =
                CreatureDrawing.make(entityId, TURNED)
                        .map(entity ->
                                (pose, buffers) ->
                                        CreatureDrawing.whole(entity, TILT, pose, buffers));
        try {
            fit =
                    drawing.flatMap(CreatureDrawing::measure)
                            .map(found -> found.fit(width, height, factor));
        } catch (RuntimeException ex) {
            ModConstants.LOG.error("Could not measure {}", entityId, ex);
        }
    }
}
