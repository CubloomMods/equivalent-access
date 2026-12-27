package com.equivalentaccess.features.surveyor.domain.calculators;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.CompassMetalsEntity;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import com.equivalentaccess.features.surveyor.domain.entities.MetalStandingEntity;
import java.util.List;
import java.util.stream.IntStream;

/** Works out the coin a group of compasses has earned. */
public final class MetalCalculator {
    /** No instances: only static members. */
    private MetalCalculator() {}

    /**
     * The coin of the share of these places that is owned. A share is earned once reached, so it is
     * rounded up to whole compasses; a metal that needs them all is gold.
     */
    public static MetalStandingEntity standing(
            List<CompassRowEntity> rows, CompassMetalsEntity metals) {
        int total = rows.size();
        if (total == 0) return new MetalStandingEntity(Enums.Metal.NONE, Enums.Metal.NONE, 0);
        int owned =
                (int)
                        rows.stream()
                                .filter(row -> row.standing() != Enums.CompassStanding.FOR_SALE)
                                .count();
        int copper = needed(total, metals.copper());
        int silver = Math.max(copper, needed(total, metals.silver()));
        Enums.Metal metal = metal(owned, total, copper, silver);
        return IntStream.of(copper, silver, total).filter(at -> at > owned).min().stream()
                .mapToObj(at ->
                        new MetalStandingEntity(
                                metal, metal(at, total, copper, silver), at - owned))
                .findFirst()
                .orElseGet(() -> new MetalStandingEntity(metal, Enums.Metal.NONE, 0));
    }

    /** The compasses that make this share of a group: at least one. */
    private static int needed(int total, int percent) {
        return (int) Math.max(1, (total * (long) percent + 99) / 100);
    }

    /** The coin that owning this many gives. */
    private static Enums.Metal metal(int owned, int total, int copper, int silver) {
        if (owned >= total) return Enums.Metal.GOLD;
        if (owned >= silver) return Enums.Metal.SILVER;
        return owned >= copper ? Enums.Metal.COPPER : Enums.Metal.NONE;
    }
}
