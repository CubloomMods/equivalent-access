package com.equivalentaccess.features.codex.shop.domain.usecases;

import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntryEntity;
import java.util.Optional;

/**
 * One entry as a player sees it.
 *
 * @param lock why it cannot be bought; empty when it can
 * @param owned bought up to the limit, or already in the player's data
 */
public record ShopRowResult(
        ShopEntryEntity entry,
        long price,
        Optional<String> lock,
        Optional<String> lockBrief,
        int bought,
        boolean owned) {}
