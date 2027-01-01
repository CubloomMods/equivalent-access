package com.equivalentaccess.features.skills.client.calculators;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.skills.client.entities.SkillTargetEntity;
import java.util.List;
import java.util.Optional;

/**
 * Where the keyboard goes next. The page has parts: the wheel or ring, the rank tabs, the arrows
 * and the card's buttons. Left and Right walk within a part, Tab goes from part to part.
 */
public final class SkillFocusCalculator {
    /** Holds functions only: never made. */
    private SkillFocusCalculator() {}

    /**
     * The target the move leads to; empty when Tab leaves the page at either end, or when there is
     * nothing to walk.
     */
    public static Optional<SkillTargetEntity> move(
            List<SkillTargetEntity> targets,
            Optional<SkillTargetEntity> from,
            Enums.FocusMove move) {
        int step = move == Enums.FocusMove.LEFT || move == Enums.FocusMove.BACKWARD ? -1 : 1;
        if (move == Enums.FocusMove.LEFT || move == Enums.FocusMove.RIGHT) {
            int part = from.map(t -> part(t.kind())).orElse(0);
            List<SkillTargetEntity> walk =
                    targets.stream().filter(t -> part(t.kind()) == part).toList();
            if (walk.isEmpty()) return Optional.empty();
            int at = from.map(walk::indexOf).orElse(-1);
            if (at < 0) return Optional.of(walk.get(step > 0 ? 0 : walk.size() - 1));
            return Optional.of(walk.get(Math.floorMod(at + step, walk.size())));
        }
        List<Integer> parts =
                targets.stream()
                        .map(t -> part(t.kind()))
                        .filter(p -> p >= 0)
                        .distinct()
                        .sorted()
                        .toList();
        int at = from.map(t -> parts.indexOf(part(t.kind()))).orElse(step > 0 ? -1 : parts.size());
        int next = at + step;
        if (next < 0 || next >= parts.size()) return Optional.empty();
        return targets.stream().filter(t -> part(t.kind()) == parts.get(next)).findFirst();
    }

    /** Which part of the page a kind belongs to; -1 for what the keyboard skips. */
    public static int part(Enums.SkillTarget kind) {
        return switch (kind) {
            case SCHOOL, SEAL, SKILL, RESULT -> 0;
            case RANK -> 1;
            case PREVIOUS, NEXT -> 2;
            case BUTTON, STEP_BACK, STEP_ON, OTHER_SCHOOL, EXTRA, CLOSE -> 3;
            case SEARCH, HOME -> 4;
            case UNLOCK -> 5;
            case BACK -> -1;
        };
    }
}
