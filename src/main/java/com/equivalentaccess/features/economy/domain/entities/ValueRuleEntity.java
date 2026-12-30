package com.equivalentaccess.features.economy.domain.entities;

import java.util.Map;
import java.util.Optional;

/** One way the data on a stack changes what it is worth. */
public sealed interface ValueRuleEntity permits TableRuleEntity, ScaleRuleEntity {
    /** The data the rule reads. */
    DataKeyEntity key();

    /**
     * The value after this rule, for a stack that reads {@code read}; unchanged when the rule does
     * not list it or reads another shape. {@code namespace} is the item's mod, which a short name
     * belongs to.
     */
    Optional<AmountEntity> apply(
            Optional<AmountEntity> value, DataReadEntity read, String namespace);

    /** What the table says for the text read, written in full or without the item's mod. */
    static Optional<AmountEntity> listed(
            Map<String, AmountEntity> table, String read, String namespace) {
        String start = namespace + ":";
        return Optional.ofNullable(table.get(read))
                .or(() ->
                        read.startsWith(start)
                                ? Optional.ofNullable(table.get(read.substring(start.length())))
                                : Optional.empty());
    }
}
