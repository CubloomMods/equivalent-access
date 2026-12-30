package com.equivalentaccess.features.economy.domain.entities;

import java.math.BigInteger;

/**
 * An exact amount of money, in the lowest coin; never below zero. Balances are whole numbers: a
 * fraction only lives in values and in the sum of a trade, until {@link #roundedUp()}.
 *
 * @param numerator at least 0
 * @param denominator at least 1, with no factor shared with the numerator
 */
public record AmountEntity(BigInteger numerator, BigInteger denominator)
        implements Comparable<AmountEntity> {
    /** The most money an amount can hold. */
    private static final BigInteger LARGEST = BigInteger.valueOf(Long.MAX_VALUE);

    /** Nothing. */
    public static final AmountEntity ZERO = new AmountEntity(BigInteger.ZERO, BigInteger.ONE);

    /** Keeps the fraction in its lowest terms; a negative amount is rejected. */
    public AmountEntity {
        if (numerator.signum() < 0 || denominator.signum() <= 0) {
            throw new IllegalArgumentException("Not an amount: " + numerator + "/" + denominator);
        }
        BigInteger shared = numerator.gcd(denominator);
        numerator = numerator.divide(shared);
        denominator = denominator.divide(shared);
    }

    /** A whole amount. */
    public static AmountEntity of(long amount) {
        return new AmountEntity(BigInteger.valueOf(amount), BigInteger.ONE);
    }

    /** {@code amount} shared over {@code parts}. */
    public static AmountEntity of(long amount, long parts) {
        return new AmountEntity(BigInteger.valueOf(amount), BigInteger.valueOf(parts));
    }

    /**
     * Reads what {@link #toString()} writes.
     *
     * @throws IllegalArgumentException when the text is neither a number nor a fraction
     */
    public static AmountEntity parse(String text) {
        int slash = text.indexOf('/');
        return slash < 0
                ? new AmountEntity(new BigInteger(text), BigInteger.ONE)
                : new AmountEntity(
                        new BigInteger(text.substring(0, slash)),
                        new BigInteger(text.substring(slash + 1)));
    }

    /** The sum of both. */
    public AmountEntity plus(AmountEntity other) {
        return new AmountEntity(
                numerator.multiply(other.denominator).add(other.numerator.multiply(denominator)),
                denominator.multiply(other.denominator));
    }

    /** What is left after taking {@code other} away, or nothing when it is the larger. */
    public AmountEntity minus(AmountEntity other) {
        BigInteger left =
                numerator
                        .multiply(other.denominator)
                        .subtract(other.numerator.multiply(denominator));
        return left.signum() <= 0
                ? ZERO
                : new AmountEntity(left, denominator.multiply(other.denominator));
    }

    /** This amount {@code factor} times; {@code factor} is at least 0. */
    public AmountEntity times(long factor) {
        return new AmountEntity(numerator.multiply(BigInteger.valueOf(factor)), denominator);
    }

    /** Whether this is less than the other. */
    public boolean isLessThan(AmountEntity other) {
        return compareTo(other) < 0;
    }

    /** This amount, or {@code most} when it is more. */
    public AmountEntity atMost(long most) {
        AmountEntity cap = of(most);
        return compareTo(cap) > 0 ? cap : this;
    }

    /** This amount scaled by another, such as one and a half. */
    public AmountEntity times(AmountEntity factor) {
        return new AmountEntity(
                numerator.multiply(factor.numerator), denominator.multiply(factor.denominator));
    }

    /** One of {@code parts} equal shares; {@code parts} is at least 1. */
    public AmountEntity dividedBy(long parts) {
        return new AmountEntity(numerator, denominator.multiply(BigInteger.valueOf(parts)));
    }

    /** True when there is nothing. */
    public boolean isZero() {
        return numerator.signum() == 0;
    }

    /** The next whole number, staying at {@link Long#MAX_VALUE} when too large. */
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
    public int compareTo(AmountEntity other) {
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
