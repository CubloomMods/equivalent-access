package com.equivalentaccess.features.chronicle.client.states;

/**
 * One step of a moving picture.
 *
 * @param index which frame of the sheet, from the top
 * @param ticks how long it shows
 */
public record FrameState(int index, int ticks) {}
