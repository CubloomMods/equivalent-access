package com.equivalentaccess.features.economy.domain.entities;

/**
 * One line of a table to write.
 *
 * @param entry the item id, or {@code #} and a tag id, whose rule has the table
 * @param key what the rule reads
 * @param list whether the rule prices each name of a list, rather than one text
 * @param name the name as the table writes it
 * @param value what it is worth
 */
public record TableLineEntity(
        String entry, DataKeyEntity key, boolean list, String name, long value) {}
