package com.equivalentaccess.features.bestiary.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.domain.entities.PortraitFitEntity;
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
public final class PortraitRenderer {
    /** Degrees that show a creature slightly from the side. */
    private static final float TURNED = 215;

    /** Degrees it is seen from above. */
    private static final float TILT = 15;

    /** The creature the drawing was made for. */
    private String shown = "";

    /** How to draw it; empty when it cannot be drawn. */
    private Optional<BiConsumer<PoseStack, MultiBufferSource>> drawing = Optional.empty();

    /** How it fits the frame; empty when nothing could be measured. */
    private Optional<PortraitFitEntity> fit = Optional.empty();

    /** Draws the creature in its frame, or a question mark when it cannot. */
    public void draw(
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
                CreatureRenderer.draw(g, drawing.get(), fit.get(), left, top, width, height);
                return;
            } catch (RuntimeException ex) {
                // Another mod's model: its error costs the picture, not the game.
                Constants.Mod.LOG.error("Could not draw {}", entityId, ex);
                drawing = Optional.empty();
            }
        }
        g.drawString(font, "?", left + width / 2 - 2, top + height / 2 - 4, ink, false);
    }

    /** Makes and measures the drawing of another creature. */
    private void load(String entityId, int width, int height, double factor) {
        shown = entityId;
        fit = Optional.empty();
        drawing =
                CreatureRenderer.make(entityId, TURNED)
                        .map(entity ->
                                (pose, buffers) ->
                                        CreatureRenderer.whole(entity, TILT, pose, buffers));
        try {
            fit =
                    drawing.flatMap(CreatureRenderer::measure)
                            .map(found -> found.fit(width, height, factor));
        } catch (RuntimeException ex) {
            Constants.Mod.LOG.error("Could not measure {}", entityId, ex);
        }
    }
}
