package com.equivalentaccess.features.chronicle.domain.entities;

import com.equivalentaccess.core.constants.Constants;

/**
 * The Chronicle's settings: the income every player gets, how long stories fill and how buying
 * works.
 *
 * @param baseIncome Money per minute without any story, paid straight to the balance
 * @param capMinutes minutes of income a story stores until collected; 0 pays it straight out
 * @param bulk how many the middle seal buys
 * @param mostPerPurchase the most one purchase buys
 * @param listed how many stories the hover over "Collect all" names
 */
public record IncomeSettingsEntity(
        long baseIncome, int capMinutes, int bulk, int mostPerPurchase, int listed) {
    /** Settings with the usual buying and hover. */
    public IncomeSettingsEntity(long baseIncome, int capMinutes) {
        this(
                baseIncome,
                capMinutes,
                Constants.Income.DEFAULT_BULK,
                Constants.Income.DEFAULT_MOST_PER_PURCHASE,
                Constants.Income.DEFAULT_LISTED);
    }
}
