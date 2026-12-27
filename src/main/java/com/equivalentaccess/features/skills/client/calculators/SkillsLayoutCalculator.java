package com.equivalentaccess.features.skills.client.calculators;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.skills.client.entities.SearchResultEntity;
import com.equivalentaccess.features.skills.client.entities.SkillTargetEntity;
import com.equivalentaccess.features.skills.client.states.SkillsPageState;
import com.equivalentaccess.features.skills.domain.entities.RankViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillViewEntity;
import java.util.ArrayList;
import java.util.List;

/**
 * Where everything that can be pointed at lies, from the window's corner. The page is drawn and
 * clicked from the same list.
 */
public final class SkillsLayoutCalculator {
    /** The middle of the wheel, across. */
    public static final int WHEEL_X = 90;

    /** The middle of the wheel, down. */
    public static final int WHEEL_Y = 115;

    /** Where the card's button lies, whatever the card's height. */
    public static final int BUTTON_Y = 193;

    /** The middle of a ring, across. */
    public static final int RING_X = 80;

    /** Holds functions only: never made. */
    private SkillsLayoutCalculator() {}

    /** The middle of a ring, down; it stays put whether or not a card is open. */
    public static final int RING_Y = 76;

    /** How far the skills of a ring lie from its middle. */
    public static final int RADIUS = 38;

    /** Where a card of this many requirement lines starts; past four it grows over the ring. */
    public static int cardY(int lines) {
        return Math.max(29, 128 - 9 * Math.max(0, lines - 4));
    }

    /** The size of a node: bigger on a bare ring, smaller on a full one. */
    public static int node(int count) {
        if (count <= Constants.Skills.FEW_SKILLS) return 26;
        int spacing = (int) (2 * Math.PI * RADIUS / (count + 1));
        return Math.max(16, Math.min(20, spacing - 1));
    }

    /** Where a skill sits, clockwise from the top; a bare ring is balanced around its middle. */
    private static double angle(int index, int count, boolean sealed) {
        if (sealed) return 360.0 * (index + 1) / (count + 1);
        if (count == 1) return 180;
        if (count == Constants.Skills.FEW_SKILLS) return 90 + 180.0 * index;
        return 360.0 * index / count;
    }

    /** Everything that can be pointed at right now, in the order the keyboard walks it. */
    public static List<SkillTargetEntity> targets(
            List<SchoolViewEntity> schools, SkillsPageState state) {
        if (state.query().isPresent()) return search(schools, state);
        List<SkillTargetEntity> out = new ArrayList<>(drawn(schools, state));
        if (state.school(schools).isPresent() && state.card().isPresent()) {
            // what the card lies over is still drawn, but cannot be pointed at
            int card = cardY(state.cardLines());
            out.removeIf(t -> t.y() + t.height() > card);
            out.addAll(cardTargets(schools, state.school(schools).orElseThrow(), state));
        }
        return out;
    }

    /** Everything the wheel or the ring shows, whether or not a card lies over it. */
    public static List<SkillTargetEntity> drawn(
            List<SchoolViewEntity> schools, SkillsPageState state) {
        List<SkillTargetEntity> out =
                new ArrayList<>(
                        state.school(schools)
                                .map(school -> ring(schools, school, state))
                                .orElseGet(() -> wheel(schools)));
        out.add(new SkillTargetEntity(Enums.SkillTarget.SEARCH, "", 80, 9, 17, 15));
        return out;
    }

    /** The results that fit, and what closes the search. */
    private static List<SkillTargetEntity> search(
            List<SchoolViewEntity> schools, SkillsPageState state) {
        List<SearchResultEntity> found =
                SkillSearchCalculator.search(schools, state.query().orElse(""));
        int first = state.scroll(found.size(), Constants.Skills.RESULTS);
        List<SkillTargetEntity> out = new ArrayList<>();
        for (int i = first; i < Math.min(found.size(), first + Constants.Skills.RESULTS); i++) {
            out.add(
                    new SkillTargetEntity(
                            Enums.SkillTarget.RESULT,
                            found.get(i).key(),
                            8,
                            29 + (i - first) * 28,
                            164,
                            26));
        }
        out.add(new SkillTargetEntity(Enums.SkillTarget.SEARCH, "", 155, 9, 17, 15));
        return out;
    }

    /** The schools around the wheel. */
    private static List<SkillTargetEntity> wheel(List<SchoolViewEntity> schools) {
        List<SkillTargetEntity> out = new ArrayList<>();
        int radius = schools.size() > 6 ? 68 : 58;
        for (int i = 0; i < schools.size(); i++) {
            out.add(
                    around(
                            Enums.SkillTarget.SCHOOL,
                            schools.get(i).id(),
                            WHEEL_X,
                            WHEEL_Y,
                            radius,
                            360.0 * i / schools.size(),
                            22));
        }
        return out;
    }

    /** The seal, the skills, the middle, the rail and the arrows of one rank. */
    private static List<SkillTargetEntity> ring(
            List<SchoolViewEntity> schools, SchoolViewEntity school, SkillsPageState state) {
        List<SkillTargetEntity> out = new ArrayList<>();

        int index = state.rank(school);
        RankViewEntity rank = school.ranks().get(index);
        List<SkillViewEntity> skills = rank.skills();
        int size = node(skills.size());
        if (rank.sealed()) {
            out.add(around(Enums.SkillTarget.SEAL, "#" + index, RING_X, RING_Y, RADIUS, 0, 22));
        }
        for (int i = 0; i < skills.size(); i++) {
            out.add(
                    around(
                            Enums.SkillTarget.SKILL,
                            skills.get(i).id(),
                            RING_X,
                            RING_Y,
                            RADIUS,
                            angle(i, skills.size(), rank.sealed()),
                            size));
        }
        out.add(
                new SkillTargetEntity(
                        Enums.SkillTarget.BACK, "", RING_X - 12, RING_Y - 12, 24, 24));

        for (int i = 0; i < school.ranks().size(); i++) {
            out.add(
                    new SkillTargetEntity(
                            Enums.SkillTarget.RANK,
                            Integer.toString(i),
                            i == index ? 147 : 149,
                            25 + i * 14,
                            i == index ? 25 : 23,
                            12));
        }
        if (schools.size() > 1) {
            int at = schools.indexOf(school);
            out.add(arrow(Enums.SkillTarget.PREVIOUS, schools, at - 1, 12));
            out.add(arrow(Enums.SkillTarget.NEXT, schools, at + 1, 126));
        }
        return out;
    }

    /** The button of the open card, and the second school of a skill that has one. */
    private static List<SkillTargetEntity> cardTargets(
            List<SchoolViewEntity> schools, SchoolViewEntity school, SkillsPageState state) {
        int lines = state.cardLines();
        List<SkillTargetEntity> out = new ArrayList<>();
        out.add(button());
        String open = state.card().orElse("");
        school.ranks().stream()
                .flatMap(r -> r.skills().stream())
                .filter(s -> s.id().equals(open))
                .findFirst()
                .ifPresent(s -> {
                    if (offers(schools, s.also())) {
                        out.add(
                                new SkillTargetEntity(
                                        Enums.SkillTarget.OTHER_SCHOOL,
                                        s.also(),
                                        107,
                                        cardY(lines) + 15,
                                        62,
                                        11));
                    }
                    // the same rule as the card: no button to a school the pack does not have
                    boolean reachable =
                            s.buttonSchool().isEmpty() || offers(schools, s.buttonSchool());
                    if (!s.buttonLabel().isEmpty() && reachable) {
                        out.add(
                                new SkillTargetEntity(
                                        Enums.SkillTarget.EXTRA, s.id(), 12, BUTTON_Y, 76, 14));
                    }
                });
        return out;
    }

    /** Whether there is a school with this id. */
    private static boolean offers(List<SchoolViewEntity> schools, String id) {
        return schools.stream().anyMatch(s -> s.id().equals(id));
    }

    /** The button at the foot of a card. */
    private static SkillTargetEntity button() {
        return new SkillTargetEntity(Enums.SkillTarget.BUTTON, "", 92, BUTTON_Y, 76, 14);
    }

    /** The button to the school {@code at}, counting round. */
    private static SkillTargetEntity arrow(
            Enums.SkillTarget kind, List<SchoolViewEntity> schools, int at, int x) {
        String id = schools.get(Math.floorMod(at, schools.size())).id();
        return new SkillTargetEntity(kind, id, x, 186, 22, 22);
    }

    /** A square of {@code size} at {@code degrees} clockwise from the top. */
    private static SkillTargetEntity around(
            Enums.SkillTarget kind,
            String key,
            int cx,
            int cy,
            int radius,
            double degrees,
            int size) {
        double radians = Math.toRadians(degrees - 90);
        int x = (int) Math.round(cx + radius * Math.cos(radians));
        int y = (int) Math.round(cy + radius * Math.sin(radians));
        return new SkillTargetEntity(kind, key, x - size / 2, y - size / 2, size, size);
    }
}
