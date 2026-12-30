package com.equivalentaccess.features.economy.domain.calculators;

import com.equivalentaccess.features.economy.domain.entities.PackPricesEntity;
import com.equivalentaccess.features.economy.domain.entities.StandInsEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Works out whose value each stand-in takes and what its sale teaches. */
public final class StandInsCalculator {
    /** Holds functions only: never made. */
    private StandInsCalculator() {}

    /** Follows the mod's stand-ins and the pack's lessons over them; circles are ignored. */
    public static StandInsEntity calculate(
            Map<String, String> shipped, ValueOverridesEntity changes, PackPricesEntity pack) {
        Map<String, Optional<String>> learns = new HashMap<>();
        changes.items()
                .forEach((id, entry) ->
                        entry.learns().ifPresent(taught -> learns.put(id, taught.item())));
        // whose value each item takes; a pack naming another item beats the shipped entry
        Map<String, String> named = new HashMap<>(shipped);
        Set<String> itself = new HashSet<>();
        learns.forEach((item, other) ->
                other.ifPresent(o -> {
                    if (o.equals(item)) {
                        itself.add(item);
                    } else {
                        named.put(item, o);
                    }
                }));
        // naming itself only changes what is taught, so the value still comes from the same place
        Map<String, String> teaching = new HashMap<>(named);
        teaching.keySet().removeAll(itself);

        Map<String, String> copies = new HashMap<>();
        ends(named)
                .forEach((item, base) -> {
                    // naming another item beats a price the tag gives, but not the item's own
                    boolean names =
                            !itself.contains(item)
                                    && learns.getOrDefault(item, Optional.empty()).isPresent();
                    if (pack.named(item) || (pack.prices().containsKey(item) && !names)) return;
                    copies.put(item, base);
                });
        return new StandInsEntity(copies, taught(learns, teaching));
    }

    /** Where each stand-in leads, followed to the end. */
    private static Map<String, String> ends(Map<String, String> named) {
        Map<String, String> result = new HashMap<>();
        named.keySet()
                .forEach(item -> {
                    Set<String> seen = new HashSet<>();
                    String last = item;
                    while (named.containsKey(last) && seen.add(last)) {
                        last = named.get(last);
                    }
                    // entries that lead round in a circle are ignored
                    if (!seen.contains(last)) result.put(item, last);
                });
        return result;
    }

    /** What each sale teaches: the end it stands for, or nothing when it leads to "never". */
    private static Map<String, Optional<String>> taught(
            Map<String, Optional<String>> learns, Map<String, String> named) {
        Set<String> never = new HashSet<>();
        learns.forEach((item, other) -> {
            if (other.isEmpty()) never.add(item);
        });
        Map<String, Optional<String>> result = new HashMap<>();
        ends(named).forEach((item, base) -> result.put(item, Optional.of(base)));
        Set<String> all = new HashSet<>(named.keySet());
        all.addAll(never);
        for (String item : all) {
            Set<String> seen = new HashSet<>();
            for (String at = item; at != null && seen.add(at); at = named.get(at)) {
                if (never.contains(at)) result.put(item, Optional.empty());
            }
        }
        return result;
    }
}
