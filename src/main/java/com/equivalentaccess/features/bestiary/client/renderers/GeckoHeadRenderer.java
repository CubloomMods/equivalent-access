package com.equivalentaccess.features.bestiary.client.renderers;

import com.equivalentaccess.features.bestiary.client.calculators.HeadCalculator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.LivingEntity;

/**
 * The head bone of a GeckoLib model. Everything else is hidden while the creature is drawn, which
 * keeps the library's own textures and layers. GeckoLib is not required: it is met by name.
 */
final class GeckoHeadRenderer {
    /** The top bones of the model. */
    private final List<Object> roots;

    /** The bone that is the head. */
    private final Object head;

    /** A head among these bones. */
    private GeckoHeadRenderer(List<Object> roots, Object head) {
        this.roots = roots;
        this.head = head;
    }

    /** The head, when the creature is drawn by GeckoLib and has a bone of that name. */
    static Optional<GeckoHeadRenderer> of(EntityRenderer<?> renderer, LivingEntity entity) {
        return HeadCalculator.call(renderer, "getGeoModel")
                .flatMap(model -> {
                    Optional<Object> baked =
                            HeadCalculator.call(model, "getModelResource", entity, renderer)
                                    .flatMap(id -> HeadCalculator.call(model, "getBakedModel", id));
                    return baked.flatMap(found -> HeadCalculator.call(found, "topLevelBones"))
                            .filter(List.class::isInstance)
                            .flatMap(roots -> {
                                List<Object> bones = new ArrayList<>((List<?>) roots);
                                return named(bones).map(head -> new GeckoHeadRenderer(bones, head));
                            });
                });
    }

    /** The bone called head, or else starting with it, nearest to the root. */
    private static Optional<Object> named(List<Object> bones) {
        List<Object> all = new ArrayList<>(bones);
        for (int i = 0; i < all.size(); i++) all.addAll(children(all.get(i)));
        Optional<Object> exact = all.stream().filter(bone -> name(bone).equals("head")).findFirst();
        return exact.or(
                () -> all.stream().filter(bone -> name(bone).startsWith("head")).findFirst());
    }

    /** A bone's name in lower case; empty when it has none. */
    private static String name(Object bone) {
        return HeadCalculator.call(bone, "getName")
                .map(n -> n.toString().toLowerCase(Locale.ROOT))
                .orElse("");
    }

    /** A bone's child bones; none when the model does not say. */
    private static List<Object> children(Object bone) {
        return HeadCalculator.call(bone, "getChildBones")
                .filter(List.class::isInstance)
                .map(list -> new ArrayList<Object>((List<?>) list))
                .orElseGet(ArrayList::new);
    }

    /** Draws with only the head showing, then shows everything again. */
    void alone(Runnable draw) {
        List<Object> changed = new ArrayList<>();
        roots.forEach(root -> hide(root, changed));
        try {
            draw.run();
        } finally {
            changed.forEach(bone -> HeadCalculator.call(bone, "setHidden", false));
        }
    }

    /** Hides the bone unless it is the head; returns whether the head is at or below it. */
    private boolean hide(Object bone, List<Object> changed) {
        if (bone == head) return true;
        boolean leads = false;
        for (Object child : children(bone)) leads |= hide(child, changed);
        boolean hidden =
                HeadCalculator.call(bone, "isHidden").map(Boolean.TRUE::equals).orElse(false);
        if (!hidden) {
            HeadCalculator.call(bone, "setHidden", true);
            // a bone on the way to the head keeps its children in sight
            if (leads) HeadCalculator.call(bone, "setChildrenHidden", false);
            changed.add(bone);
        }
        return leads;
    }
}
