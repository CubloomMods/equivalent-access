package com.equivalentaccess.features.surveyor.game.formatters;

import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.shared.text.formatters.NameFormatter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Writes what a place is called. */
public final class PlaceNameFormatter {
    /** No instances: only static members. */
    private PlaceNameFormatter() {}

    /** The pack's name, else the language's, else the id's words. */
    public static MutableComponent of(PlaceEntity place) {
        return place.name()
                .map(Component::translatable)
                .orElseGet(() ->
                        Component.translatableWithFallback(
                                "place.equivalent_access." + place.id().replace(':', '.'),
                                NameFormatter.capitalized(NameFormatter.lastSegment(place.id()))));
    }
}
