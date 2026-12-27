package com.equivalentaccess.features.surveyor.client.formatters;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import com.equivalentaccess.shared.text.formatters.NameFormatter;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.fml.ModList;

/** Writes the names the compass page shows. */
public final class CompassWordsFormatter {
    /** No instances: only static members. */
    private CompassWordsFormatter() {}

    /** One of the page's own words. */
    public static MutableComponent words(String key, Object... args) {
        return Component.translatable("screen.equivalent_access.compass." + key, args);
    }

    /** One of the page's words about a metal, such as how many more earn it. */
    public static MutableComponent metal(String key, Enums.Metal metal, Object... args) {
        return words(key + "." + metal.name().toLowerCase(Locale.ROOT), args);
    }

    /** The pack's name of a place, else the language's, else the id's words. */
    public static MutableComponent place(CompassRowEntity row) {
        return row.name().map(Component::translatable).orElseGet(() -> named("place", row.id()));
    }

    /** The heading of a category. */
    public static MutableComponent category(String id) {
        return named("category", id);
    }

    /** The name of a dimension. */
    public static MutableComponent dimension(String id) {
        return named("dimension", id);
    }

    /** The name a mod gives itself, else its id. */
    public static String mod(String id) {
        return ModList.get()
                .getModContainerById(id)
                .map(found -> found.getModInfo().getDisplayName())
                .orElse(id);
    }

    /** A language entry for an id, falling back to the id's words. */
    private static MutableComponent named(String kind, String id) {
        return Component.translatableWithFallback(
                kind + ".equivalent_access." + id.replace(':', '.'),
                NameFormatter.capitalized(NameFormatter.lastSegment(id)));
    }
}
