package com.equivalentaccess.features.surveyor.domain.calculators;

import com.equivalentaccess.features.surveyor.domain.entities.CellEntity;
import java.util.ArrayList;
import java.util.List;

/** Works out the cells of one square ring, in the order {@code /locate} looks at them. */
public final class RingWalkCalculator {
    /** No instances: only static members. */
    private RingWalkCalculator() {}

    /** The cells exactly {@code ring} cells away; the middle one for 0. */
    public static List<CellEntity> ring(int ring) {
        List<CellEntity> cells = new ArrayList<>();
        for (int x = -ring; x <= ring; x++) {
            boolean side = Math.abs(x) == ring;
            for (int z = -ring; z <= ring; z += side ? 1 : 2 * ring)
                cells.add(new CellEntity(x, z));
        }
        return cells;
    }
}
