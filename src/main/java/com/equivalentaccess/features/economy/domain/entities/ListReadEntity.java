package com.equivalentaccess.features.economy.domain.entities;

import com.equivalentaccess.features.economy.domain.formatters.AmountTextFormatter;
import java.util.List;
import java.util.stream.Collectors;

/** Several things on a stack, such as its enchantments. */
public record ListReadEntity(List<ReadEntryEntity> entries) implements DataReadEntity {
    /** Keeps its own copy. */
    public ListReadEntity {
        entries = List.copyOf(entries);
    }

    /** Each name with its level. */
    @Override
    public String describe() {
        return entries.stream()
                .map(e -> e.name() + " " + AmountTextFormatter.plain(e.level()))
                .collect(Collectors.joining(", "));
    }
}
