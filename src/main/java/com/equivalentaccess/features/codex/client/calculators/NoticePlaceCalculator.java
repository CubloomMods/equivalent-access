package com.equivalentaccess.features.codex.client.calculators;

/** Where the small notice goes: by the mouse, and always wholly on the screen. */
public final class NoticePlaceCalculator {
    /** Holds functions only: never made. */
    private NoticePlaceCalculator() {}

    /**
     * The left edge of a tag {@code width} wide, centred on the mouse, {@code edge} from the sides.
     */
    public static int left(int mouseX, int width, int screenWidth, int edge) {
        return Math.max(edge, Math.min(mouseX - width / 2, screenWidth - width - edge));
    }

    /** The top edge: {@code gap} above the mouse, or below it where there is no room above. */
    public static int top(int mouseY, int height, int gap, int edge) {
        int above = mouseY - gap - height;
        return above >= edge ? above : mouseY + gap;
    }
}
