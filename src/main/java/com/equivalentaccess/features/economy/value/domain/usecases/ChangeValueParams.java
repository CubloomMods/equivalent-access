package com.equivalentaccess.features.economy.value.domain.usecases;

import java.util.Optional;

/**
 * One change of an item's value.
 *
 * @param itemId the item
 * @param value copper, 0 to stop it being traded, or empty to go back to the default
 */
public record ChangeValueParams(String itemId, Optional<Long> value) {}
