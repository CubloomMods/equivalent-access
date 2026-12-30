package com.equivalentaccess.features.economy;

import com.equivalentaccess.features.economy.domain.entities.LearnsEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueEntryEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Builds a pack's value changes from what each test cares about. */
public final class Changes {
    /** Holds functions only: never made. */
    private Changes() {}

    /** Values by item and tag, and what items teach, on top of the built-in values. */
    public static ValueOverridesEntity of(
            Map<String, Long> items, Map<String, Long> tags, Map<String, Optional<String>> learns) {
        return of(items, tags, learns, true);
    }

    /** The same, saying whether the built-in values count. */
    public static ValueOverridesEntity of(
            Map<String, Long> items,
            Map<String, Long> tags,
            Map<String, Optional<String>> learns,
            boolean builtInValues) {
        return of(items, tags, learns, builtInValues, Map.of());
    }

    /** The same, with rules by item id or {@code #} and a tag id. */
    public static ValueOverridesEntity of(
            Map<String, Long> items,
            Map<String, Long> tags,
            Map<String, Optional<String>> learns,
            boolean builtInValues,
            Map<String, List<ValueRuleEntity>> rules) {
        Set<String> ids = new HashSet<>(items.keySet());
        ids.addAll(learns.keySet());
        Set<String> tagIds = new HashSet<>(tags.keySet());
        rules.keySet()
                .forEach(key -> {
                    if (key.startsWith("#")) {
                        tagIds.add(key.substring(1));
                    } else {
                        ids.add(key);
                    }
                });
        Map<String, ValueEntryEntity> byItem = new HashMap<>();
        ids.forEach(id ->
                byItem.put(
                        id,
                        new ValueEntryEntity(
                                Optional.ofNullable(items.get(id)),
                                Optional.ofNullable(learns.get(id)).map(LearnsEntity::new),
                                rules.getOrDefault(id, List.of()))));
        Map<String, ValueEntryEntity> byTag = new HashMap<>();
        tagIds.forEach(tag ->
                byTag.put(
                        tag,
                        new ValueEntryEntity(
                                Optional.ofNullable(tags.get(tag)),
                                Optional.empty(),
                                rules.getOrDefault("#" + tag, List.of()))));
        return new ValueOverridesEntity(byItem, byTag, builtInValues);
    }
}
