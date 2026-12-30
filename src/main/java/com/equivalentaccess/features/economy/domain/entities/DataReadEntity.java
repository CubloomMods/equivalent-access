package com.equivalentaccess.features.economy.domain.entities;

/** What a value rule reads from a stack: one text, or a list of names with levels. */
public sealed interface DataReadEntity permits TextReadEntity, ListReadEntity {
    /** As a person reads it. */
    String describe();
}
