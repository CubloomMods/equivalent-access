package com.equivalentaccess.features.skills.client.calculators;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.skills.client.entities.CardLineEntity;
import com.equivalentaccess.features.skills.client.entities.SkillCardEntity;
import com.equivalentaccess.features.skills.domain.entities.RankViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillViewEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/** What the card says of a skill or a seal of one rank. */
public final class SkillCardCalculator {
    /** Holds functions only: never made. */
    private SkillCardCalculator() {}

    /** The card of {@code target} in this rank; empty when the rank no longer has it. */
    public static Optional<SkillCardEntity> card(
            List<SchoolViewEntity> schools,
            SchoolViewEntity school,
            int index,
            String target,
            long balance) {
        RankViewEntity rank = school.ranks().get(index);
        OptionalInt closed =
                IntStream.range(0, index).filter(i -> !school.ranks().get(i).open()).findFirst();
        if (target.equals("#" + index)) return Optional.of(seal(rank, target, closed));
        return rank.skills().stream()
                .filter(s -> s.id().equals(target))
                .findFirst()
                .map(s -> {
                    OptionalInt seal =
                            closed.isEmpty() && !rank.open() ? OptionalInt.of(index) : closed;
                    Optional<SchoolViewEntity> other =
                            schools.stream().filter(o -> o.id().equals(s.also())).findFirst();
                    return skill(rank, s, balance, seal, other);
                });
    }

    /** The card of a rank's seal. */
    private static SkillCardEntity seal(
            RankViewEntity rank, String target, OptionalInt closedBelow) {
        List<CardLineEntity> lines = new ArrayList<>();
        for (String reason : rank.missing()) lines.add(new CardLineEntity("", reason, false));
        Enums.CardButton button;
        if (rank.open()) {
            button = Enums.CardButton.OWNED;
        } else if (rank.buyable()) {
            button = Enums.CardButton.BUY;
        } else {
            button = closedBelow.isPresent() ? Enums.CardButton.GO_SEAL : Enums.CardButton.LOCKED;
        }
        return new SkillCardEntity(
                target,
                rank.name(),
                Constants.Skills.SEAL_ICON,
                "",
                true,
                lines,
                rank.price(),
                button,
                closedBelow.isPresent() ? Integer.toString(closedBelow.getAsInt()) : "");
    }

    /** The card of a skill. */
    private static SkillCardEntity skill(
            RankViewEntity rank,
            SkillViewEntity s,
            long balance,
            OptionalInt closedSeal,
            Optional<SchoolViewEntity> other) {
        List<CardLineEntity> lines = new ArrayList<>();
        if (s.state() != Enums.SkillState.OWNED) {
            if (!rank.open()) lines.add(new CardLineEntity("closed", rank.name(), false));
            s.after().forEach(p -> lines.add(new CardLineEntity("after", p.name(), p.met())));
            s.missing().forEach(m -> lines.add(new CardLineEntity("", m, false)));
        }
        Enums.CardButton button =
                switch (s.state()) {
                    case OWNED -> Enums.CardButton.OWNED;
                    case LOCKED -> Enums.CardButton.LOCKED;
                    case OPEN ->
                            balance >= s.price() ? Enums.CardButton.BUY : Enums.CardButton.LOCKED;
                };
        String jump = "";
        if (button == Enums.CardButton.LOCKED && closedSeal.isPresent()) {
            button = Enums.CardButton.GO_SEAL;
            jump = Integer.toString(closedSeal.getAsInt());
        } else if (button == Enums.CardButton.LOCKED && other.isPresent()) {
            button = Enums.CardButton.GO_SCHOOL;
            jump = other.get().id();
        }
        return new SkillCardEntity(
                s.id(), s.name(), s.iconJson(), s.note(), false, lines, s.price(), button, jump);
    }
}
