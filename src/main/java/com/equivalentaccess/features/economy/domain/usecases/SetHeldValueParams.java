package com.equivalentaccess.features.economy.domain.usecases;

import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.DataReadEntity;
import java.util.Map;
import java.util.Optional;

/**
 * A price for the item in hand.
 *
 * @param itemId the item
 * @param value what it, or what it reads, is worth
 * @param component the data whose table to write, when the sender names one
 * @param read what the item's rules read on the stack
 * @param found the data of the stack a new table could read
 */
public record SetHeldValueParams(
        String itemId,
        long value,
        Optional<String> component,
        Map<DataKeyEntity, DataReadEntity> read,
        Map<DataKeyEntity, DataReadEntity> found) {}
