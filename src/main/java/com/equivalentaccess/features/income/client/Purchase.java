package com.equivalentaccess.features.income.client;

import com.equivalentaccess.core.constants.Enums;

/**
 * A purchase the player asked for.
 *
 * @param id the holding
 * @param amount how many were asked for
 * @param owned how many the player had
 * @param income what those yielded a minute
 */
record Purchase(String id, Enums.BuyAmount amount, int owned, long income) {}
