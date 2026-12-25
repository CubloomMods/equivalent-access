package com.equivalentaccess.features.shop.usecases;

import com.equivalentaccess.features.shop.domain.ShopEntry;

/**
 * One entry as a player sees it.
 *
 * @param lock why it cannot be bought, empty when it can
 * @param owned bought up to the limit, or already in the player's data
 */
public record ShopRow(
        ShopEntry entry, long price, String lock, String lockBrief, int bought, boolean owned) {}
