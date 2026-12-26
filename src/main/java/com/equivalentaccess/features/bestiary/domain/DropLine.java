package com.equivalentaccess.features.bestiary.domain;

import com.equivalentaccess.core.constants.Enums;
import java.util.Optional;

/**
 * One drop slot of a creature's page.
 *
 * @param item the item's id, empty until the player has seen it drop
 */
public record DropLine(Optional<String> item, Enums.DropRarity rarity) {}
