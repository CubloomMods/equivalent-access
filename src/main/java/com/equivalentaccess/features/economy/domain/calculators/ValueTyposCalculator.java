package com.equivalentaccess.features.economy.domain.calculators;

import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;

/**
 * Finds the ids of the values file that name nothing. What belongs to a mod that is not installed
 * is left alone, so that a pack can price optional mods.
 */
public final class ValueTyposCalculator {
    /** Holds functions only: never made. */
    private ValueTyposCalculator() {}

    /** One line for each unknown item, empty tag and unreadable component, in name order. */
    public static List<String> problems(
            ValueOverridesEntity changes,
            Predicate<String> itemExists,
            Predicate<String> modInstalled,
            Predicate<String> tagHasItems,
            Predicate<String> componentReadable) {
        Set<String> items = new TreeSet<>(changes.items().keySet());
        items.addAll(changes.learns().keySet());
        changes.rules().keySet().stream().filter(key -> !key.startsWith("#")).forEach(items::add);
        changes.learns().values().forEach(target -> target.ifPresent(items::add));
        List<String> problems = new ArrayList<>();
        items.stream()
                .filter(id -> !itemExists.test(id) && modInstalled.test(namespace(id)))
                .forEach(id -> problems.add("values.json: no item is called " + id));
        Set<String> tags = new TreeSet<>(changes.tags().keySet());
        changes.rules().keySet().stream()
                .filter(key -> key.startsWith("#"))
                .forEach(key -> tags.add(key.substring(1)));
        tags.stream()
                // "c" tags are shared by mods, so no one mod answers for them
                .filter(tag ->
                        !tagHasItems.test(tag)
                                && (namespace(tag).equals("c")
                                        || modInstalled.test(namespace(tag))))
                .forEach(tag -> problems.add("values.json: no item is in the tag #" + tag));
        changes.rules().values().stream()
                .flatMap(List::stream)
                .map(rule -> rule.key().component())
                .distinct()
                .sorted()
                .filter(id -> !componentReadable.test(id) && modInstalled.test(namespace(id)))
                .forEach(id -> problems.add("values.json: no data component can be read as " + id));
        return problems;
    }

    /** The mod an id belongs to; without one it is the game's. */
    private static String namespace(String id) {
        int colon = id.indexOf(':');
        return colon < 0 ? "minecraft" : id.substring(0, colon);
    }
}
