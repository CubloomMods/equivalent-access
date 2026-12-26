package com.equivalentaccess.features.economy.money.domain.entities;

import java.math.BigInteger;

/**
 * An exact amount of copper, which may be a fraction of one; never below zero. Balances are whole
 * copper: a fraction only lives in values and in the sum of a trade, until {@link #roundedUp()}.
 *
 * @param numerator at least 0
 * @param denominator at least 1, with no factor shared with the numerator
 */
public record CopperEntity(BigInteger numerator, BigInteger denominator)
        implements Comparable<CopperEntity> {
    /** The most copper an amount can hold. */
    private static final BigInteger LARGEST = BigInteger.valueOf(Long.MAX_VALUE);

    /** Nothing. */
    public static final CopperEntity ZERO = new CopperEntity(BigInteger.ZERO, BigInteger.ONE);

    /** Keeps the fraction in its lowest terms; a negative amount is rejected. */
    public CopperEntity {
        if (numerator.signum() < 0 || denominator.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Not an amount of copper: " + numerator + "/" + denominator);
        }
        BigInteger shared = numerator.gcd(denominator);
        numerator = numerator.divide(shared);
        denominator = denominator.divide(shared);
    }

    /** A whole amount. */
    public static CopperEntity of(long copper) {
        return new CopperEntity(BigInteger.valueOf(copper), BigInteger.ONE);
    }

    /** {@code copper} shared over {@code parts}. */
    public static CopperEntity of(long copper, long parts) {
        return new CopperEntity(BigInteger.valueOf(copper), BigInteger.valueOf(parts));
    }

    /**
     * Reads what {@link #toString()} writes.
     *
     * @throws IllegalArgumentException when the text is neither a number nor a fraction
     */
    public static CopperEntity parse(String text) {
        int slash = text.indexOf('/');
        return slash < 0
                ? new CopperEntity(new BigInteger(text), BigInteger.ONE)
                : new CopperEntity(
                        new BigInteger(text.substring(0, slash)),
                        new BigInteger(text.substring(slash + 1)));
    }

    /** The sum of both. */
    public CopperEntity plus(CopperEntity other) {
        return new CopperEntity(
                numerator.multiply(other.denominator).add(other.numerator.multiply(denominator)),
                denominator.multiply(other.denominator));
    }

    /** What is left after taking {@code other} away, or nothing when it is the larger. */
    public CopperEntity minus(CopperEntity other) {
        BigInteger left =
                numerator
                        .multiply(other.denominator)
                        .subtract(other.numerator.multiply(denominator));
        return left.signum() <= 0
                ? ZERO
                : new CopperEntity(left, denominator.multiply(other.denominator));
    }

    /** This amount {@code factor} times; {@code factor} is at least 0. */
    public CopperEntity times(long factor) {
        return new CopperEntity(numerator.multiply(BigInteger.valueOf(factor)), denominator);
    }

    /** One of {@code parts} equal shares; {@code parts} is at least 1. */
    public CopperEntity dividedBy(long parts) {
        return new CopperEntity(numerator, denominator.multiply(BigInteger.valueOf(parts)));
    }

    /** True when there is nothing. */
    public boolean isZero() {
        return numerator.signum() == 0;
    }

    /** The next whole copper, staying at {@link Long#MAX_VALUE} when too large. */
    public long roundedUp() {
        BigInteger[] parts = numerator.divideAndRemainder(denominator);
        BigInteger up = parts[1].signum() == 0 ? parts[0] : parts[0].add(BigInteger.ONE);
        return up.min(LARGEST).longValue();
    }

    /**
     * How many of this amount fit in {@code balance}, so that their rounded up total is paid; 0
     * when this is nothing.
     */
    public long countIn(long balance) {
        if (isZero() || balance <= 0) return 0;
        return BigInteger.valueOf(balance)
                .multiply(denominator)
                .divide(numerator)
                .min(LARGEST)
                .longValue();
    }

    /** Orders by amount. */
    @Override
    public int compareTo(CopperEntity other) {
        return numerator
                .multiply(other.denominator)
                .compareTo(other.numerator.multiply(denominator));
    }

    /** {@code 3} or {@code 3/8}. */
    @Override
    public String toString() {
        return denominator.equals(BigInteger.ONE)
                ? numerator.toString()
                : numerator + "/" + denominator;
    }
}
