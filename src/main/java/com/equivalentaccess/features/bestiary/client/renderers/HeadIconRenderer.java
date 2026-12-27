package com.equivalentaccess.features.bestiary.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.client.calculators.HeadCalculator;
import com.equivalentaccess.features.bestiary.client.calculators.ModelExtentsCalculator;
import com.equivalentaccess.features.bestiary.client.states.HeadIconState;
import com.equivalentaccess.shared.caches.BoundedCache;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/**
 * The little heads of the contents page, taken from the live model so that any mod's creature has
 * one. A model without a head, such as a slime's, shows whole. A resource pack's sprite at {@code
 * heads/<mod>/<creature>} replaces either.
 */
public final class HeadIconRenderer {
    /** Degrees that turn a creature to face the player. */
    private static final float FACING = 180;

    /** Degrees of tilt that show a flat creature from above. */
    private static final float FROM_ABOVE = 50;

    /** The heads worked out so far, the least used forgotten first. */
    private final BoundedCache<String, HeadIconState> icons =
            new BoundedCache<>(Constants.Bestiary.HEADS_KEPT);

    /** Draws a creature's head: a resource pack's sprite, or its model. */
    public void draw(GuiGraphics g, String entityId, int x, int y, int size) {
        if (sprite(g, entityId, x, y, size)) return;
        HeadIconState icon = icons.get(entityId, id -> load(id, size));
        if (icon.drawing().isEmpty() || icon.fit().isEmpty()) return;
        try {
            CreatureRenderer.draw(g, icon.drawing().get(), icon.fit().get(), x, y, size, size);
        } catch (RuntimeException ex) {
            // Another mod's model: its error costs the picture, not the game.
            Constants.Mod.LOG.error("Could not draw the head of {}", entityId, ex);
            icons.put(entityId, HeadIconState.NONE);
        }
    }

    /** Draws the pack's sprite; false when it has none. */
    private static boolean sprite(GuiGraphics g, String entityId, int x, int y, int size) {
        String name = "heads/" + entityId.replace(':', '/');
        ResourceLocation file = ModIdFormatter.id("textures/gui/sprites/" + name + ".png");
        if (Minecraft.getInstance().getResourceManager().getResource(file).isEmpty()) return false;
        g.blitSprite(ModIdFormatter.id(name), x, y, size, size);
        return true;
    }

    /** Finds a way to draw the head, trying the closest first; an error leaves none. */
    private static HeadIconState load(String entityId, int size) {
        try {
            Optional<LivingEntity> made = CreatureRenderer.make(entityId, FACING);
            if (made.isEmpty()) return HeadIconState.NONE;
            List<BiConsumer<PoseStack, MultiBufferSource>> ways = drawings(made.get());
            for (int i = 0; i < ways.size(); i++) {
                Optional<ModelExtentsCalculator> found = CreatureRenderer.measure(ways.get(i));
                // a head that is only a sliver says less than the whole creature does
                boolean last = i == ways.size() - 1;
                if (found.isEmpty() || (!last && found.get().isSliver())) continue;
                return new HeadIconState(
                        Optional.of(ways.get(i)), Optional.of(found.get().fit(size, size, 1)));
            }
        } catch (RuntimeException ex) {
            Constants.Mod.LOG.error("Could not make a head of {}", entityId, ex);
        }
        return HeadIconState.NONE;
    }

    /** The ways to draw the creature's head, the best first; the whole creature comes last. */
    private static List<BiConsumer<PoseStack, MultiBufferSource>> drawings(LivingEntity entity) {
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        EntityRenderer<? super LivingEntity> renderer = dispatcher.getRenderer(entity);
        BiConsumer<PoseStack, MultiBufferSource> whole =
                (pose, buffers) -> CreatureRenderer.whole(entity, 0, pose, buffers);
        List<BiConsumer<PoseStack, MultiBufferSource>> ways = new ArrayList<>();
        GeckoHeadRenderer.of(renderer, entity)
                .ifPresent(head ->
                        ways.add((pose, buffers) -> head.alone(() -> whole.accept(pose, buffers))));
        if (renderer instanceof LivingEntityRenderer<?, ?> living) {
            HeadCalculator.part(living.getModel())
                    .flatMap(part -> part(renderer, entity, part))
                    .ifPresent(ways::add);
        }
        ways.add(whole);
        // what lies flat, such as a butterfly, is only seen from above
        ways.add((pose, buffers) -> CreatureRenderer.whole(entity, FROM_ABOVE, pose, buffers));
        return ways;
    }

    /** One model part drawn by itself, with the creature's texture. */
    private static Optional<BiConsumer<PoseStack, MultiBufferSource>> part(
            EntityRenderer<? super LivingEntity> renderer, LivingEntity entity, Object part) {
        Optional<Method> render = Optional.empty();
        for (Method method : part.getClass().getMethods()) {
            Class<?>[] takes = method.getParameterTypes();
            if (takes.length == 4
                    && takes[0] == PoseStack.class
                    && takes[1] == VertexConsumer.class) {
                method.setAccessible(true);
                render = Optional.of(method);
            }
        }
        return render.map(found ->
                (pose, buffers) -> {
                    // drawing the whole creature unseen first turns the head to the front
                    CreatureRenderer.measure(
                            (unseen, to) -> CreatureRenderer.whole(entity, 0, unseen, to));
                    pose.pushPose();
                    pose.scale(1, 1, -1);
                    try {
                        found.invoke(
                                part,
                                pose,
                                buffers.getBuffer(
                                        RenderType.entityCutoutNoCull(
                                                renderer.getTextureLocation(entity))),
                                LightTexture.FULL_BRIGHT,
                                OverlayTexture.NO_OVERLAY);
                    } catch (ReflectiveOperationException ex) {
                        throw new IllegalStateException(ex);
                    } finally {
                        pose.popPose();
                    }
                });
    }
}
