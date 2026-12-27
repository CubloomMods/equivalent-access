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

    /** Where a card of this many requirement lines starts; it grows upwards. */
    public static int cardY(int lines) {
        return Math.max(29, 131 - 10 * Math.max(0, lines - 3));
    }

    /** Whether a card of this many lines still leaves room for the ring and the rail. */
    public static boolean ringShown(int lines) {
        return lines <= 4;
    }

    /** The middle of a ring, down: higher while a card is open. */
    public static int ringY(boolean card, int lines) {
        return card ? cardY(lines) - 55 : 117;
    }

    /** How far the skills of a ring lie from its middle. */
    public static int radius(boolean card, int lines) {
        return card ? 40 - (131 - cardY(lines)) / 2 : 59;
    }

    /** The size of a node, smaller when a ring is full. */
    public static int node(int radius, int count) {
        int spacing = (int) (2 * Math.PI * radius / (count + 1));
        return Math.max(16, Math.min(radius > 50 ? 22 : 20, spacing - 1));
    }

    /** Everything that can be pointed at right now, in the order the keyboard walks it. */
    public static List<SkillTargetEntity> targets(
            List<SchoolViewEntity> schools, SkillsPageState state) {
        if (state.query().isPresent()) return search(schools, state);
        List<SkillTargetEntity> out =
                new ArrayList<>(
                        state.school(schools)
                                .map(school -> ring(schools, school, state))
                                .orElseGet(() -> wheel(schools)));
        if (state.card().isEmpty() || ringShown(state.cardLines())) {
            out.add(new SkillTargetEntity(Enums.SkillTarget.SEARCH, "", 80, 9, 17, 15));
        }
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
        boolean card = state.card().isPresent();
        int lines = state.cardLines();
        if (card && !ringShown(lines)) return cardTargets(school, state, lines);
        int cy = ringY(card, lines);
        int radius = radius(card, lines);
        int index = state.rank(school);
        RankViewEntity rank = school.ranks().get(index);
        List<SkillViewEntity> skills = rank.skills();
        int places = skills.size() + (rank.sealed() ? 1 : 0);
        int size = node(radius, skills.size());
        int first = rank.sealed() ? 1 : 0;
        if (rank.sealed()) {
            out.add(
                    around(
                            Enums.SkillTarget.SEAL,
                            "#" + index,
                            RING_X,
                            cy,
                            radius,
                            0,
                            card ? 18 : 22));
        }
        for (int i = 0; i < skills.size(); i++) {
            double angle = 360.0 * (i + first) / Math.max(1, places);
            out.add(
                    around(
                            Enums.SkillTarget.SKILL,
                            skills.get(i).id(),
                            RING_X,
                            cy,
                            radius,
                            angle,
                            size));
        }
        out.add(new SkillTargetEntity(Enums.SkillTarget.BACK, "", RING_X - 12, cy - 12, 24, 24));
        int step = card ? 13 : 24;
        for (int i = 0; i < school.ranks().size(); i++) {
            out.add(
                    new SkillTargetEntity(
                            Enums.SkillTarget.RANK,
                            Integer.toString(i),
                            i == index ? 147 : 149,
                            25 + i * step,
                            i == index ? 25 : 23,
                            step - 2));
        }
        if (!card && schools.size() > 1) {
            int at = schools.indexOf(school);
            out.add(arrow(Enums.SkillTarget.PREVIOUS, schools, at - 1, 12));
            out.add(arrow(Enums.SkillTarget.NEXT, schools, at + 1, 126));
        }
        if (card) out.addAll(cardTargets(school, state, lines));
        return out;
    }

    /** The button of the open card, and the second school of a skill that has one. */
    private static List<SkillTargetEntity> cardTargets(
            SchoolViewEntity school, SkillsPageState state, int lines) {
        List<SkillTargetEntity> out = new ArrayList<>();
        out.add(button());
        String open = state.card().orElse("");
        school.ranks().stream()
                .flatMap(r -> r.skills().stream())
                .filter(s -> s.id().equals(open) && !s.also().isEmpty())
                .findFirst()
                .ifPresent(s ->
                        out.add(
                                new SkillTargetEntity(
                                        Enums.SkillTarget.OTHER_SCHOOL,
                                        s.also(),
                                        107,
                                        cardY(lines) + 7,
                                        62,
                                        11)));
        return out;
    }

    /** The button at the foot of a card. */
    private static SkillTargetEntity button() {
        return new SkillTargetEntity(Enums.SkillTarget.BUTTON, "", 96, BUTTON_Y, 72, 14);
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
