package com.equivalentaccess.features.economy.domain.entities;

/**
 * One entry of a list on a stack.
 *
 * @param level how strong it is, 1 when the data gives none
 */
public record ReadEntryEntity(String name, AmountEntity level) {}
