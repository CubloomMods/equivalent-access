package com.equivalentaccess.features.chronicle.client.states;

import com.equivalentaccess.core.constants.Enums;

/**
 * A purchase the player asked for.
 *
 * @param id the story
 * @param amount how many were asked for
 * @param owned how many the player had
 * @param income what those yielded a minute
 */
public record PurchaseState(String id, Enums.BuyAmount amount, int owned, long income) {}
