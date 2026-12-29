package com.equivalentaccess.features.economy.domain.entities;

import java.util.Optional;

/**
 * One piece of the data a stack carries.
 *
 * @param component the data component's id
 * @param field the field inside it, empty when the component is the value itself
 */
public record DataKeyEntity(String component, Optional<String> field) {}
