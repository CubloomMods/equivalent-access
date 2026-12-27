package com.equivalentaccess.features.codex.domain.states;

import com.equivalentaccess.features.codex.domain.calculators.MotionCalculator;
import com.equivalentaccess.features.economy.domain.calculators.PricingCalculator;

/** The coins of the last sales on their way to the balance, which counts up as they fly. */
public final class SaleFlightState {
    /** The copper of sales not yet sent flying. */
    private long waiting;

    /** The copper in flight when the flight began. */
    private long amount;

    /** Ticks since the flight began. */
    private int age;

    /** How many sales were heard of, to play a sound for each. */
    private int sales;

    /** How many flights began, to tell a new one from the one being drawn. */
    private int flights;

    /** Counts a sale of this much; its coins fly once launched. */
    public void add(long copper) {
        sales++;
        if (copper > 0) waiting = PricingCalculator.sum(waiting, copper);
    }

    /** Sends what waits flying, together with what has not yet arrived. */
    public void launch(int duration) {
        if (waiting == 0) return;
        amount = PricingCalculator.sum(left(duration, 0), waiting);
        waiting = 0;
        age = 0;
        flights++;
    }

    /** One client tick passed. */
    public void tick() {
        if (amount > 0 && age < Integer.MAX_VALUE) age++;
    }

    /** How far the flight is, from 0 to 1; 1 when nothing flies. */
    public float progress(int duration, float partial) {
        return amount == 0 ? 1 : MotionCalculator.progress(0, age + partial, duration);
    }

    /** The balance to show: what has not arrived is still missing from it. */
    public long shown(long balance, int duration, float partial) {
        return Math.max(0, balance - left(duration, partial) - waiting);
    }

    /** The copper of the flight that has not yet arrived. */
    private long left(int duration, float partial) {
        return amount - MotionCalculator.between(0, amount, progress(duration, partial));
    }

    /** The copper of the flight, whose coins are drawn. */
    public long amount() {
        return amount;
    }

    /** A number that grows with every sale, so that each can be heard once. */
    public int sales() {
        return sales;
    }

    /** A number that grows with every flight. */
    public int flights() {
        return flights;
    }

    /** Lands everything at once, when a window closes or a new one opens. */
    public void clear() {
        waiting = 0;
        amount = 0;
    }
}
