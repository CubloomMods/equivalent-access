package com.equivalentaccess.features.codex.domain.calculators;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.domain.entities.TabSlotEntity;
import java.util.ArrayList;
import java.util.List;

/**
 * Where the Codex tabs lie: the open one as wide as its name needs, the closed ones sharing the
 * rest. Pure arithmetic, so it can be tested.
 */
public final class TabLayoutCalculator {
    /** Holds functions only: never made. */
    private TabLayoutCalculator() {}

    /**
     * The tabs of a row {@code width} wide, of which {@code open} is shown and wants {@code wanted}
     * pixels. The open tab also takes what the closed ones leave over, once they are narrowed.
     */
    public static List<TabSlotEntity> of(int width, int tabs, int open, int wanted) {
        if (tabs <= 0) return List.of();
        int others = tabs - 1;
        int gap = Constants.Codex.TAB_GAP;
        int room = width - others * (Constants.Codex.CLOSED_TAB_NARROWEST + gap);
        // with very many tabs the open one is still no narrower than an even share
        int share = Math.min(Constants.Codex.CLOSED_TAB_NARROWEST, width / tabs);
        int openWidth = Math.max(share, Math.min(wanted, room));
        int closed = 0;
        if (others > 0) {
            int even = (width - openWidth - others * gap) / others;
            closed = Math.max(0, Math.min(Constants.Codex.CLOSED_TAB_WIDEST, even));
            if (closed < Constants.Codex.CLOSED_TAB_WIDEST) {
                openWidth = width - others * (closed + gap);
            }
        }
        List<TabSlotEntity> slots = new ArrayList<>();
        int x = 0;
        for (int i = 0; i < tabs; i++) {
            int own = i == open ? openWidth : closed;
            slots.add(new TabSlotEntity(x, own));
            x += own + gap;
        }
        return slots;
    }
}
