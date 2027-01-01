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
import java.util.Optional;

/**
 * Where everything that can be pointed at lies, from the window's corner. The page is drawn and
 * clicked from the same list.
 */
public final class SkillsLayoutCalculator {
    /** The middle of the wheel, across. */
    public static final int WHEEL_X = 90;

    /** The middle of the wheel, down. */
    public static final int WHEEL_Y = 128;

    /** How far the schools lie from the middle of the wheel. */
    public static final int WHEEL_RADIUS = 66;

    /** How tall one row of what a seal opens is. */
    public static final int ROW = 12;

    /** Where the panel's buttons lie. */
    public static final int BUTTON_Y = 197;

    /** Where the panel starts, from the window's left edge. */
    public static final int PANEL_X = 180 + Constants.Skills.PANEL_GAP;

    /** The middle of a ring, across. */
    public static final int RING_X = 90;

    /** How wide the page is. */
    private static final int WIDTH = 180;

    /** How tall the page and the panel are. */
    private static final int HEIGHT = 216;

    /** Holds functions only: never made. */
    private SkillsLayoutCalculator() {}

    /** The middle of a ring, down; it stays put whether or not a card is open. */
    public static final int RING_Y = 126;

    /** How far the skills of a ring lie from its middle. */
    public static final int RADIUS = 62;

    /** The room the rank tabs share across the page. */
    private static final int TABS_WIDTH = 164;

    /** Half the side of the tile in the middle of a ring. */
    public static final int HUB = 18;

    /** The size of a node, a little smaller on the fullest rings so that none overlap. */
    public static int node(int count) {
        if (count <= 10) return Constants.Skills.NODE;
        return count == 11 ? 20 : 18;
    }

    /** Where a skill sits, clockwise from the top, leaving the top to a seal. */
    private static double angle(int index, int count, boolean sealed) {
        return sealed ? 360.0 * (index + 1) / (count + 1) : 360.0 * index / count;
    }

    /** Everything that can be pointed at right now, in the order the keyboard walks it. */
    public static List<SkillTargetEntity> targets(
            List<SchoolViewEntity> schools, SkillsPageState state) {
        if (state.query().isPresent()) return search(schools, state);
        List<SkillTargetEntity> out = new ArrayList<>(drawn(schools, state));
        Optional<SchoolViewEntity> school = state.school(schools);
        if (school.isPresent() && state.card().isPresent()) {
            out.addAll(cardTargets(schools, school.get(), state));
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
        out.add(new SkillTargetEntity(Enums.SkillTarget.SEARCH, "", 155, 7, 15, 14));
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

    /** The size of a school on the wheel, a little smaller on the fullest wheels. */
    private static int school(int count) {
        return count <= 10 ? 26 : 22;
    }

    /** The schools around the wheel. */
    private static List<SkillTargetEntity> wheel(List<SchoolViewEntity> schools) {
        List<SkillTargetEntity> out = new ArrayList<>();
        for (int i = 0; i < schools.size(); i++) {
            out.add(
                    around(
                            Enums.SkillTarget.SCHOOL,
                            schools.get(i).id(),
                            WHEEL_X,
                            WHEEL_Y,
                            WHEEL_RADIUS,
                            360.0 * i / schools.size(),
                            school(schools.size())));
        }
        return out;
    }

    /** The seal, the skills, the middle, the rank tabs and the buttons to other schools. */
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
                        Enums.SkillTarget.BACK, "", RING_X - HUB, RING_Y - HUB, 2 * HUB, 2 * HUB));

        out.addAll(tabs(school.ranks().size()));
        out.add(new SkillTargetEntity(Enums.SkillTarget.HOME, "", 8, 6, 18, 16));
        if (schools.size() > 1) {
            int at = schools.indexOf(school);
            out.add(arrow(Enums.SkillTarget.PREVIOUS, schools, at - 1, 8));
            out.add(arrow(Enums.SkillTarget.NEXT, schools, at + 1, 142));
        }
        return out;
    }

    /** What a panel can step through in a rank: its seal, if any, then its skills. */
    public static List<String> stops(SchoolViewEntity school, int rank) {
        RankViewEntity shown = school.ranks().get(rank);
        List<String> out = new ArrayList<>();
        if (shown.sealed()) out.add("#" + rank);
        shown.skills().forEach(s -> out.add(s.id()));
        return out;
    }

    /** The panel's buttons, and the second school of a skill that has one. */
    private static List<SkillTargetEntity> cardTargets(
            List<SchoolViewEntity> schools, SchoolViewEntity school, SkillsPageState state) {
        List<SkillTargetEntity> out = new ArrayList<>();
        out.add(button());
        if (stops(school, state.rank(school)).size() > 1) {
            out.add(step(Enums.SkillTarget.STEP_BACK, 4));
            out.add(step(Enums.SkillTarget.STEP_ON, 19));
        }
        out.add(close());
        String open = state.card().orElse("");
        if (open.startsWith("#"))
            out.addAll(unlocks(school.ranks().get(state.rank(school)), state));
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
                                        PANEL_X + 6,
                                        29,
                                        124,
                                        11));
                    }
                    // the same rule as the card: no button to a school the pack does not have
                    boolean reachable =
                            s.buttonSchool().isEmpty() || offers(schools, s.buttonSchool());
                    if (!s.buttonLabel().isEmpty() && reachable) {
                        out.add(
                                new SkillTargetEntity(
                                        Enums.SkillTarget.EXTRA,
                                        s.id(),
                                        PANEL_X + 6,
                                        BUTTON_Y - 17,
                                        124,
                                        14));
                    }
                });
        return out;
    }

    /** Whether there is a school with this id. */
    private static boolean offers(List<SchoolViewEntity> schools, String id) {
        return schools.stream().anyMatch(s -> s.id().equals(id));
    }

    /** The rows of what a seal opens that are scrolled into view. */
    private static List<SkillTargetEntity> unlocks(RankViewEntity rank, SkillsPageState state) {
        List<SkillViewEntity> skills = rank.skills();
        int first = state.textScroll(skills.size(), state.listRows());
        List<SkillTargetEntity> out = new ArrayList<>();
        for (int i = first; i < Math.min(skills.size(), first + state.listRows()); i++) {
            out.add(
                    new SkillTargetEntity(
                            Enums.SkillTarget.UNLOCK,
                            skills.get(i).id(),
                            PANEL_X + 6,
                            state.listTop() + ROW * (i - first),
                            124,
                            ROW - 1));
        }
        return out;
    }

    /** The cross in the panel's top corner. */
    private static SkillTargetEntity close() {
        return new SkillTargetEntity(Enums.SkillTarget.CLOSE, "", PANEL_X + 119, 6, 11, 11);
    }

    /**
     * Whether a point lies on the page itself, where a click beside everything closes the panel.
     */
    public static boolean onPage(double x, double y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    /** Whether a point lies on the panel beside the page. */
    public static boolean onPanel(double x, double y) {
        return x >= PANEL_X && x < PANEL_X + Constants.Skills.PANEL_WIDTH && y >= 0 && y < HEIGHT;
    }

    /** One of the panel's arrows. */
    private static SkillTargetEntity step(Enums.SkillTarget kind, int x) {
        return new SkillTargetEntity(kind, "", PANEL_X + x, BUTTON_Y, 14, 14);
    }

    /** The button at the foot of the panel. */
    private static SkillTargetEntity button() {
        return new SkillTargetEntity(Enums.SkillTarget.BUTTON, "", PANEL_X + 35, BUTTON_Y, 97, 14);
    }

    /** A tab a rank, side by side, sharing the same width however many there are. */
    private static List<SkillTargetEntity> tabs(int ranks) {
        int width = (TABS_WIDTH - (ranks - 1) * 2) / ranks;
        List<SkillTargetEntity> out = new ArrayList<>();
        for (int i = 0; i < ranks; i++) {
            out.add(
                    new SkillTargetEntity(
                            Enums.SkillTarget.RANK,
                            Integer.toString(i),
                            8 + i * (width + 2),
                            23,
                            width,
                            14));
        }
        return out;
    }

    /** The arrow in a bottom corner to the school {@code at}, counting round. */
    private static SkillTargetEntity arrow(
            Enums.SkillTarget kind, List<SchoolViewEntity> schools, int at, int x) {
        String id = schools.get(Math.floorMod(at, schools.size())).id();
        return new SkillTargetEntity(kind, id, x, 188, 30, 22);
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
