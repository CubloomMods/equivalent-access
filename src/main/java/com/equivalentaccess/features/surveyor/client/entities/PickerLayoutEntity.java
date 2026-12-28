package com.equivalentaccess.features.surveyor.client.entities;

/**
 * Where an open picker's list lies, from the window's corner.
 *
 * @param search whether it has a box to narrow it
 * @param choicesTop the top of its first choice
 */
public record PickerLayoutEntity(
        int left, int top, int width, int height, boolean search, int choicesTop) {
    /** Whether a point of the window is on the list. */
    public boolean contains(double x, double y) {
        return x >= left && x < left + width && y >= top && y < top + height;
    }
}
