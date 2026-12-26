package com.equivalentaccess.features.income.domain;

/**
 * The income every player gets and how long holdings fill.
 *
 * @param baseIncome Copper per minute without any holding, paid straight to the balance
 * @param capMinutes minutes of income a holding stores until collected; 0 pays it straight out
 */
public record IncomeSettings(long baseIncome, int capMinutes) {}
