package com.equivalentaccess.features.economy.domain.formatters;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** A value written as a pack maker would write it in a file. */
public final class AmountTextFormatter {
    /** Holds functions only: never made. */
    private AmountTextFormatter() {}

    /** A whole number, or a fraction to two places; one too small for that is {@code <0.01}. */
    public static String plain(AmountEntity amount) {
        BigDecimal rounded =
                new BigDecimal(amount.numerator())
                        .divide(new BigDecimal(amount.denominator()), 2, RoundingMode.HALF_UP);
        if (rounded.signum() == 0 && !amount.isZero()) return "<0.01";
        return rounded.stripTrailingZeros().toPlainString();
    }
}
