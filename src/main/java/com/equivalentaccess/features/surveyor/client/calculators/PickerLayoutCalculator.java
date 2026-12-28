package com.equivalentaccess.features.surveyor.client.calculators;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.client.entities.PickerLayoutEntity;

/** Fits a picker's list under its button, only as tall as what it offers. */
public final class PickerLayoutCalculator {
    /** Holds functions only: never made. */
    private PickerLayoutCalculator() {}

    /**
     * The list of {@code picker} with {@code choices} to show after {@code query}. It has a search
     * box while there are more than fit, or while something is typed.
     */
    public static PickerLayoutEntity layout(Enums.Picker picker, int choices, String query) {
        int width = Constants.Compass.PICKER_WIDTH;
        int left =
                picker == Enums.Picker.SOURCE
                        ? Constants.Compass.SOURCE_X
                        : Constants.Compass.DIMENSION_X + Constants.Compass.BUTTON_WIDTH - width;
        boolean search = choices > Constants.Compass.CHOICES_SHOWN || !query.isEmpty();
        int top = Constants.Compass.PICKER_TOP;
        int choicesTop = top + 3 + (search ? 18 : 0);
        int rows = Math.max(1, Math.min(choices, Constants.Compass.CHOICES_SHOWN));
        int height = choicesTop - top + rows * Constants.Compass.CHOICE_HEIGHT + 3;
        return new PickerLayoutEntity(left, top, width, height, search, choicesTop);
    }
}
