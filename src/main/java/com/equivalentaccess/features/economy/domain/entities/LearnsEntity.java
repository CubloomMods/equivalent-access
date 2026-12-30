package com.equivalentaccess.features.economy.domain.entities;

import java.util.Optional;

/**
 * What a pack says selling an item teaches.
 *
 * @param item the item taught, empty for nothing
 */
public record LearnsEntity(Optional<String> item) {}
