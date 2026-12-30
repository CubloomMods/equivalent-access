package com.equivalentaccess.features.economy.domain.entities;

/** One value on a stack, as text. */
public record TextReadEntity(String text) implements DataReadEntity {
    /** The text itself. */
    @Override
    public String describe() {
        return text;
    }
}
