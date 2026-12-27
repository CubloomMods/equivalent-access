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

/** What the card says of a skill or a seal of one rank. */
public final class SkillCardCalculator {
    /** Holds functions only: never made. */
    private SkillCardCalculator() {}

    /** The card of {@code target} in this rank; empty when the rank no longer has it. */
    public static Optional<SkillCardEntity> card(
            SchoolViewEntity school, int index, String target, long balance) {
        RankViewEntity rank = school.ranks().get(index);
        if (target.equals("#" + index)) return Optional.of(seal(rank, target));
        return rank.skills().stream()
                .filter(s -> s.id().equals(target))
                .findFirst()
                .map(s -> skill(rank, s, balance));
    }

    /** The card of a rank's seal. */
    private static SkillCardEntity seal(RankViewEntity rank, String target) {
        List<CardLineEntity> lines = new ArrayList<>();
        for (String reason : rank.missing()) lines.add(new CardLineEntity("", reason, false));
        Enums.CardButton button =
                rank.open()
                        ? Enums.CardButton.OWNED
                        : rank.buyable() ? Enums.CardButton.BUY : Enums.CardButton.LOCKED;
        return new SkillCardEntity(
                target,
                rank.name(),
                Constants.Skills.SEAL_ICON,
                "",
                true,
                lines,
                rank.price(),
                button);
    }

    /** The card of a skill. */
    private static SkillCardEntity skill(RankViewEntity rank, SkillViewEntity s, long balance) {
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
        return new SkillCardEntity(
                s.id(), s.name(), s.iconJson(), s.note(), false, lines, s.price(), button);
    }
}
