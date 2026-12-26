package com.equivalentaccess.features.bestiary.client;

import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.bestiary.domain.PortraitFit;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The living creature on its page, fitted to the frame and clipped to it. A creature that cannot be
 * made or drawn, as another mod's may, shows a question mark.
 */
final class Portrait {
    private static final float TURNED = 200;

    private String shown = "";
    private Optional<LivingEntity> entity = Optional.empty();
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
        if (entity.isPresent() && fit.isPresent()) {
            g.enableScissor(left, top, left + width, top + height);
            try {
                InventoryScreen.renderEntityInInventory(
                        g,
                        left + width / 2f,
                        top + height / 2f,
                        fit.get().scale(),
                        new Vector3f(fit.get().centreX(), fit.get().centreY(), 0),
                        new Quaternionf().rotateZ((float) Math.PI),
                        null,
                        entity.get());
                return;
            } catch (RuntimeException ex) {
                // Another mod's model: its error costs the picture, not the game.
                ModConstants.LOG.error("Could not draw {}", entityId, ex);
                entity = Optional.empty();
            } finally {
                g.disableScissor();
            }
        }
        g.drawString(font, "?", left + width / 2 - 2, top + height / 2 - 4, ink, false);
    }

    private void load(String entityId, int width, int height, double factor) {
        shown = entityId;
        entity = Optional.empty();
        fit = Optional.empty();
        try {
            Optional<LivingEntity> made =
                    CreatureNames.type(entityId)
                            .map(type -> (Entity) type.create(Minecraft.getInstance().level))
                            .filter(LivingEntity.class::isInstance)
                            .map(LivingEntity.class::cast);
            made.ifPresent(living -> {
                living.yBodyRot = TURNED;
                living.yBodyRotO = TURNED;
                living.setYRot(TURNED);
                living.yHeadRot = TURNED;
                living.yHeadRotO = TURNED;
                ModelExtents found = ModelExtents.of(living);
                fit =
                        Optional.of(
                                PortraitFit.of(
                                        found.minX(),
                                        found.maxX(),
                                        found.minY(),
                                        found.maxY(),
                                        width,
                                        height,
                                        factor));
            });
            entity = made;
        } catch (RuntimeException ex) {
            ModConstants.LOG.error("Could not make a picture of {}", entityId, ex);
        }
    }
}
