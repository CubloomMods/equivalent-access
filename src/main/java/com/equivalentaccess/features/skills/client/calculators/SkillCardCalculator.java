package com.equivalentaccess.features.skills.client.calculators;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.skills.client.entities.SkillCardEntity;
import com.equivalentaccess.features.skills.domain.entities.NeedEntity;
import com.equivalentaccess.features.skills.domain.entities.RankViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillTextEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillViewEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/** What the card says of a skill or a seal of one rank. */
public final class SkillCardCalculator {
    /** Holds functions only: never made. */
    private SkillCardCalculator() {}

    /** No seal stands in the way. */
    private static final OptionalInt NONE = OptionalInt.empty();

    /** The card of {@code target} in this rank; empty when the rank no longer has it. */
    public static Optional<SkillCardEntity> card(
            List<SchoolViewEntity> schools,
            SchoolViewEntity school,
            int index,
            String target,
            long balance) {
        RankViewEntity rank = school.ranks().get(index);
        if (target.equals("#" + index)) {
            boolean blocked = index > 0 && !school.ranks().get(index - 1).open();
            return Optional.of(
                    seal(school, rank, target, balance, blocked ? wayIn(school, index - 1) : NONE));
        }
        return rank.skills().stream()
                .filter(s -> s.id().equals(target))
                .findFirst()
                .map(s -> {
                    Optional<SchoolViewEntity> other =
                            schools.stream().filter(o -> o.id().equals(s.also())).findFirst();
                    // a button to a school the pack does not have is not offered
                    boolean offered =
                            s.buttonSchool().isEmpty()
                                    || schools.stream()
                                            .anyMatch(o -> o.id().equals(s.buttonSchool()));
                    OptionalInt closed = rank.open() ? NONE : wayIn(school, index);
                    return skill(school, rank, s, balance, closed, other, offered);
                });
    }

    /** The lowest rank of the closed run that reaches up to this closed rank. */
    private static OptionalInt wayIn(SchoolViewEntity school, int closed) {
        int rank = closed;
        while (rank > 0 && !school.ranks().get(rank - 1).open()) rank--;
        return OptionalInt.of(rank);
    }

    /** The card of a rank's seal. */
    private static SkillCardEntity seal(
            SchoolViewEntity school,
            RankViewEntity rank,
            String target,
            long balance,
            OptionalInt closedBelow) {

        Enums.CardButton button;
        if (rank.open()) {
            button = Enums.CardButton.OWNED;
        } else if (rank.earned()) {
            button = Enums.CardButton.EARN;
        } else if (rank.ready()) {
            button = rank.buyable(balance) ? Enums.CardButton.BUY : Enums.CardButton.NEED;
        } else {
            button = closedBelow.isPresent() ? Enums.CardButton.GO_SEAL : Enums.CardButton.LOCKED;
        }
        List<NeedEntity> lines = new ArrayList<>(rank.needs());
        if (button == Enums.CardButton.NEED) lines.add(coins(balance, rank.price()));
        return new SkillCardEntity(
                target,
                rank.name(),
                Constants.Skills.SEAL_ICON,
                "",
                true,
                lines,
                rank.price(),
                button,
                closedBelow.isPresent() ? Integer.toString(closedBelow.getAsInt()) : "",
                "",
                "",
                "",
                new SkillTextEntity(rank.description(), ""),
                rank.skills(),
                school.name(),
                rank.name(),
                school.color());
    }

    /** The card of a skill. */
    private static NeedEntity coins(long balance, long price) {
        return new NeedEntity("coins", "", "", balance, price, false);
    }

    private static SkillCardEntity skill(
            SchoolViewEntity school,
            RankViewEntity rank,
            SkillViewEntity s,
            long balance,
            OptionalInt closedSeal,
            Optional<SchoolViewEntity> other,
            boolean offered) {
        List<NeedEntity> lines = new ArrayList<>();
        if (s.state() != Enums.SkillState.OWNED) {
            if (!rank.open()) {
                lines.add(new NeedEntity("rank", rank.name(), "", 0, 1, false));
            }
            lines.addAll(s.needs());
        }
        Enums.CardButton button =
                switch (s.state()) {
                    case OWNED -> Enums.CardButton.OWNED;
                    case LOCKED -> Enums.CardButton.LOCKED;
                    case OPEN ->
                            balance >= s.price() ? Enums.CardButton.BUY : Enums.CardButton.NEED;
                };
        if (button == Enums.CardButton.NEED) lines.add(coins(balance, s.price()));
        String jump = "";
        if (button == Enums.CardButton.LOCKED && closedSeal.isPresent()) {
            button = Enums.CardButton.GO_SEAL;
            jump = Integer.toString(closedSeal.getAsInt());
        }
        return new SkillCardEntity(
                s.id(),
                s.name(),
                s.iconJson(),
                s.note(),
                false,
                lines,
                s.price(),
                button,
                jump,
                other.map(SchoolViewEntity::id).orElse(""),
                offered ? s.buttonLabel() : "",
                offered ? s.buttonSchool() : "",
                s.text(),
                List.of(),
                school.name(),
                rank.name(),
                school.color());
    }
}
