package com.equivalentaccess.features.skills.domain.calculators;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.economy.domain.calculators.RequirementsCalculator;
import com.equivalentaccess.features.economy.domain.entities.RequirementEntity;
import com.equivalentaccess.features.economy.domain.gateways.FactGateway;
import com.equivalentaccess.features.skills.domain.entities.PrerequisiteEntity;
import com.equivalentaccess.features.skills.domain.entities.RankEntity;
import com.equivalentaccess.features.skills.domain.entities.RankStandingEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolStandingEntity;
import com.equivalentaccess.features.skills.domain.entities.SealEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillStandingEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;

/**
 * Works out what a player owns, what is open and what can be bought. A seal can be bought only
 * while the rank below is open; a check that holds opens it in any order.
 */
public final class SkillTreeCalculator {
    /** Holds functions only: never made. */
    private SkillTreeCalculator() {}

    /**
     * The school as this player stands in it.
     *
     * @param bought whether the player bought the skill id, or the seal key, of this school
     */
    public static SchoolStandingEntity stand(
            SchoolEntity school,
            FactGateway facts,
            BiPredicate<String, String> bought,
            long balance) {
        List<RankStandingEntity> ranks = new ArrayList<>();
        boolean belowOpen = true;
        for (int i = 0; i < school.ranks().size(); i++) {
            RankStandingEntity rank = rank(school, i, facts, bought, balance, belowOpen);
            ranks.add(rank);
            belowOpen = rank.open();
        }
        return new SchoolStandingEntity(school, ranks);
    }

    /** The key a bought seal is recorded under. */
    public static String sealKey(int rank) {
        return "#" + rank;
    }

    /** Whether the player owns the skill: bought, or its check holds. */
    public static boolean owns(
            SchoolEntity school,
            SkillEntity skill,
            FactGateway facts,
            BiPredicate<String, String> bought) {
        return bought.test(school.id(), skill.id()) || holds(skill.verify(), facts);
    }

    /** One rank and its skills. */
    private static RankStandingEntity rank(
            SchoolEntity school,
            int index,
            FactGateway facts,
            BiPredicate<String, String> bought,
            long balance,
            boolean belowOpen) {
        RankEntity rank = school.ranks().get(index);
        boolean open = true;
        long price = 0;
        List<String> missing = List.of();
        boolean buyable = false;
        if (rank.seal().isPresent()) {
            SealEntity seal = rank.seal().get();
            open =
                    seal.verify().isEmpty()
                            ? bought.test(school.id(), sealKey(index))
                            : holds(seal.verify(), facts);
            if (!open) {
                price = seal.price().of(facts);
                missing = missing(seal.requires(), facts);
                buyable = belowOpen && missing.isEmpty() && balance >= price;
            }
        }
        List<SkillStandingEntity> skills = new ArrayList<>();
        for (SkillEntity skill : rank.skills()) {
            skills.add(skill(school, skill, open, facts, bought, balance));
        }
        return new RankStandingEntity(rank, open, price, missing, buyable, skills);
    }

    /** One skill of a rank that is open or not. */
    private static SkillStandingEntity skill(
            SchoolEntity school,
            SkillEntity skill,
            boolean rankOpen,
            FactGateway facts,
            BiPredicate<String, String> bought,
            long balance) {
        long price = skill.price().of(facts);
        if (owns(school, skill, facts, bought)) {
            return new SkillStandingEntity(
                    skill, Enums.SkillState.OWNED, price, List.of(), List.of(), false);
        }
        List<PrerequisiteEntity> after = new ArrayList<>();
        for (String id : skill.after()) {
            Optional<SkillEntity> first = school.skill(id);
            first.ifPresent(f ->
                    after.add(new PrerequisiteEntity(f.name(), owns(school, f, facts, bought))));
        }
        List<String> missing = missing(skill.requires(), facts);
        boolean open =
                rankOpen && missing.isEmpty() && after.stream().allMatch(PrerequisiteEntity::met);
        return new SkillStandingEntity(
                skill,
                open ? Enums.SkillState.OPEN : Enums.SkillState.LOCKED,
                price,
                after,
                missing,
                open && balance >= price);
    }

    /** True when there is something to check and all of it is met. */
    private static boolean holds(List<RequirementEntity> verify, FactGateway facts) {
        return !verify.isEmpty() && RequirementsCalculator.firstUnmet(verify, facts).isEmpty();
    }

    /** The sentence of every unmet requirement. */
    private static List<String> missing(List<RequirementEntity> requires, FactGateway facts) {
        return requires.stream().flatMap(r -> r.unmet(facts).stream()).map(u -> u.full()).toList();
    }
}
