package com.equivalentaccess.features.economy.domain.entities;

import java.util.Optional;

/**
 * One piece of the data a stack carries.
 *
 * @param component the data component's id
 * @param field the path inside it, empty when the component is the value itself
 * @param name the word an object of a list names itself with
 * @param level the word an object of a list gives its level with
 */
public record DataKeyEntity(String component, Optional<String> field, String name, String level) {
    /** A key whose list objects use {@code id} and {@code level}. */
    public DataKeyEntity(String component, Optional<String> field) {
        this(component, field, "id", "level");
    }

    /** The component, and the field after it when there is one. */
    public String label() {
        return component + field.map(name -> " " + name).orElse("");
    }
}
