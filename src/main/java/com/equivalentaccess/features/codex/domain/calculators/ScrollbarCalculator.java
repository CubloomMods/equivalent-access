package com.equivalentaccess.features.codex.domain.calculators;

/** Where the thumb of a scrollbar sits, and which row a place on its track stands for. */
public final class ScrollbarCalculator {
    /** Holds functions only: never made. */
    private ScrollbarCalculator() {}

    /** The thumb's height: the track's share that is visible, never below {@code smallest}. */
    public static int thumbHeight(int track, int totalRows, int visibleRows, int smallest) {
        if (totalRows <= visibleRows) return track;
        return Math.max(Math.min(smallest, track), track * visibleRows / totalRows);
    }

    /** How far down the track the thumb starts for the first row shown. */
    public static int thumbTop(int track, int thumb, int row, int lastRow) {
        return lastRow <= 0 ? 0 : (track - thumb) * row / lastRow;
    }

    /** The first row to show when the middle of the thumb is dragged to {@code y} on the track. */
    public static int rowAt(double y, int track, int thumb, int lastRow) {
        int room = track - thumb;
        if (room <= 0 || lastRow <= 0) return 0;
        long row = Math.round((y - thumb / 2.0) * lastRow / room);
        return (int) Math.max(0, Math.min(lastRow, row));
    }
}
