package com.equivalentaccess.features.bestiary.domain.entities;

import com.equivalentaccess.core.constants.Enums;
import java.util.Optional;

/**
 * One drop slot of a creature's page, holding only what the player may know.
 *
 * @param item the item's id, empty while it is kept secret
 * @param seen whether the player has seen it drop
 * @param chance the share of kills that give it, 0 to 1, when known and told
 * @param average how many one kill gives on average, told once seen
 * @param value copper selling one pays, told once seen
 */
public record DropLineEntity(
        Optional<String> item,
        Enums.DropRarity rarity,
        boolean seen,
        Optional<Double> chance,
        Optional<Double> average,
        Optional<Long> value) {}
