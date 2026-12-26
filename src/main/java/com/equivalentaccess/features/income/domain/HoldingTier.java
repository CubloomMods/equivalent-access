package com.equivalentaccess.features.income.domain;

import java.util.Optional;

/**
 * What changes once a number of one holding is owned.
 *
 * @param at how many must be owned
 * @param percent added to the yield, on top of the earlier tiers' percentages
 * @param capMinutes how many minutes of income it holds from then on, if that changes
 * @param costGrowth how much more each later one costs from then on, if that changes
 */
public record HoldingTier(
        int at, int percent, Optional<Integer> capMinutes, Optional<Double> costGrowth) {}
