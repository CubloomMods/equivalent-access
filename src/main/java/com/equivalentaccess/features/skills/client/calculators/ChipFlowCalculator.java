package com.equivalentaccess.features.skills.client.calculators;

import com.equivalentaccess.features.skills.client.entities.ChipSpotEntity;
import java.util.ArrayList;
import java.util.List;

/** Lays chips side by side, starting a new row when the next one does not fit. */
public final class ChipFlowCalculator {
    /** Holds functions only: never made. */
    private ChipFlowCalculator() {}

    /** A spot for each chip of these widths; one wider than the room takes a row of its own. */
    public static List<ChipSpotEntity> spots(List<Integer> widths, int room, int gap) {
        List<ChipSpotEntity> out = new ArrayList<>();
        int x = 0;
        int row = 0;
        for (int width : widths) {
            if (x > 0 && x + width > room) {
                x = 0;
                row++;
            }
            out.add(new ChipSpotEntity(x, row));
            x += width + gap;
        }
        return out;
    }
}
