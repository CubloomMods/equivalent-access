package com.equivalentaccess.features.surveyor.client.calculators;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.client.entities.PlaceLayoutEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceFactsEntity;
import java.util.Optional;

/** Stacks the parts of a place's page, closing up over what the pack did not say. */
public final class PlaceLayoutCalculator {
    /** No instances: only static members. */
    private PlaceLayoutCalculator() {}

    /**
     * The page of a place whose description takes {@code lines} lines. Without anyone to draw faces
     * the creatures are left out.
     */
    public static PlaceLayoutEntity layout(PlaceFactsEntity facts, int lines, boolean faces) {
        int y = Constants.Compass.TEXT_TOP + lines * Constants.Compass.LINE_HEIGHT + 2;
        Optional<Integer> residents = Optional.empty();
        if (faces && !facts.residents().isEmpty()) {
            residents = Optional.of(y);
            y += Constants.Compass.SECTION_HEIGHT;
        }
        Optional<Integer> loot = Optional.empty();
        Optional<Integer> toLearn = Optional.empty();
        Optional<Integer> only = Optional.empty();
        if (!facts.loot().isEmpty()) {
            loot = Optional.of(y);
            y += Constants.Compass.SECTION_HEIGHT;
            toLearn = Optional.of(y);
            y += Constants.Compass.LINE_HEIGHT;
            if (facts.only().stream().anyMatch(facts.loot()::contains)) {
                only = Optional.of(y);
                y += Constants.Compass.LINE_HEIGHT;
            }
        }
        return new PlaceLayoutEntity(
                residents, loot, toLearn, only, Math.max(y + 2, Constants.Compass.BUTTON_LOWEST));
    }
}
