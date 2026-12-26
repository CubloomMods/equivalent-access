package com.equivalentaccess.features.bestiary.domain.calculators;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.domain.entities.DropLineEntity;
import com.equivalentaccess.features.bestiary.domain.entities.SigilOfferEntity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * The drop slots of a page: the likeliest first. What the player has not seen is cut down here, on
 * the server, so that a secret never reaches a client.
 */
public final class DropLinesCalculator {
    /** Holds functions only: never made. */
    private DropLinesCalculator() {}

    /**
     * One line for each drop the offer knows, then one for each seen item it does not know, such as
     * gear the creature carried.
     *
     * @param seen what the player has seen it drop
     * @param unseen what a drop not yet seen gives away
     * @param sells what selling one of an item pays, for those that have a value
     */
    public static List<DropLineEntity> of(
            SigilOfferEntity offer,
            List<String> seen,
            Enums.UnseenDrops unseen,
            Function<String, Optional<Long>> sells) {
        List<DropLineEntity> lines = new ArrayList<>();
        offer.shares().entrySet().stream()
                .sorted(
                        Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder())
                                .thenComparing(Map.Entry.comparingByKey()))
                .forEach(e ->
                        lines.add(
                                line(
                                        offer,
                                        e.getKey(),
                                        e.getValue(),
                                        seen.contains(e.getKey()),
                                        unseen,
                                        sells)));
        seen.stream()
                .filter(item -> !offer.shares().containsKey(item))
                .forEach(item ->
                        lines.add(
                                new DropLineEntity(
                                        Optional.of(item),
                                        Enums.DropRarity.RARE,
                                        true,
                                        Optional.empty(),
                                        Optional.empty(),
                                        sells.apply(item))));
        return lines;
    }

    /** One drop, with only as much as the player may know of it. */
    private static DropLineEntity line(
            SigilOfferEntity offer,
            String item,
            double share,
            boolean seen,
            Enums.UnseenDrops unseen,
            Function<String, Optional<Long>> sells) {
        boolean named = seen || unseen == Enums.UnseenDrops.SHOWN;
        boolean odds = seen || unseen != Enums.UnseenDrops.SECRET;
        return new DropLineEntity(
                Optional.of(item).filter(id -> named),
                rarity(share),
                seen,
                Optional.of(share).filter(s -> odds),
                Optional.ofNullable(offer.counts().get(item)).filter(c -> seen),
                seen ? sells.apply(item) : Optional.empty());
    }

    /** How rare a share of kills makes a drop. */
    private static Enums.DropRarity rarity(double share) {
        if (share >= Constants.Bestiary.COMMON_SHARE) return Enums.DropRarity.COMMON;
        return share >= Constants.Bestiary.UNCOMMON_SHARE
                ? Enums.DropRarity.UNCOMMON
                : Enums.DropRarity.RARE;
    }
}
