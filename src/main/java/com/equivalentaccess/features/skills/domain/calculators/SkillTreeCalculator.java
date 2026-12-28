package com.equivalentaccess.features.skills.domain.calculators;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.economy.domain.calculators.RequirementsCalculator;
import com.equivalentaccess.features.economy.domain.entities.RequirementEntity;
import com.equivalentaccess.features.economy.domain.entities.RequirementStandingEntity;
import com.equivalentaccess.features.economy.domain.gateways.FactGateway;
import com.equivalentaccess.features.skills.domain.entities.NeedEntity;
import com.equivalentaccess.features.skills.domain.entities.RankEntity;
import com.equivalentaccess.features.skills.domain.entities.RankStandingEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolStandingEntity;
import com.equivalentaccess.features.skills.domain.entities.SealEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillRequirementEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillStandingEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;

/**
 * Works out what a player owns, what is open and what can be bought. A seal can be bought only
 * while the rank below is open; a check that holds opens it in any order, and a seal with a check
 * but no commands is never sold.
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

    /** How a purchase names the seal of the rank at this position. */
    public static String sealTarget(int position) {
        return "#" + position;
    }

    /** The key a bought seal is saved under, which stays when ranks are added or moved. */
    public static String sealKey(String rankId) {
        return "#" + rankId;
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
        List<NeedEntity> needs = List.of();
        boolean buyable = false;
        if (rank.seal().isPresent()) {
            SealEntity seal = rank.seal().get();
            open =
                    seal.verify().isEmpty()
                            ? bought.test(school.id(), sealKey(rank.id()))
                            : holds(seal.verify(), facts);
            if (!open && seal.earnedOnly()) {
                needs = needs(checks(seal.verify()), facts);
            } else if (!open) {
                price = seal.price().of(facts);
                needs = needs(seal.requires(), facts);
                buyable = belowOpen && needs.stream().allMatch(NeedEntity::met) && balance >= price;
            }
        }
        List<SkillStandingEntity> skills = new ArrayList<>();
        for (SkillEntity skill : rank.skills()) {
            skills.add(skill(school, skill, open, facts, bought, balance));
        }
        return new RankStandingEntity(rank, open, price, needs, buyable, skills);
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
            return new SkillStandingEntity(skill, Enums.SkillState.OWNED, price, List.of(), false);
        }
        List<NeedEntity> needs = new ArrayList<>();
        for (String id : skill.after()) {
            school.skill(id).ifPresent(f -> needs.add(earlier(f, owns(school, f, facts, bought))));
        }
        needs.addAll(needs(skill.requires(), facts));
        boolean open = rankOpen && needs.stream().allMatch(NeedEntity::met);
        return new SkillStandingEntity(
                skill,
                open ? Enums.SkillState.OPEN : Enums.SkillState.LOCKED,
                price,
                needs,
                open && balance >= price);
    }

    /** True when there is something to check and all of it is met. */
    private static boolean holds(List<RequirementEntity> verify, FactGateway facts) {
        return !verify.isEmpty() && RequirementsCalculator.firstUnmet(verify, facts).isEmpty();
    }

    /** A seal's checks as conditions to show, with the usual icons. */
    private static List<SkillRequirementEntity> checks(List<RequirementEntity> verify) {
        return verify.stream().map(rule -> new SkillRequirementEntity(rule, "")).toList();
    }

    /** The line of an earlier skill that must be owned. */
    private static NeedEntity earlier(SkillEntity skill, boolean owned) {
        return new NeedEntity("skill", skill.name(), skill.iconJson(), owned ? 1 : 0, 1, owned);
    }

    /** Where the player stands on every condition. */
    private static List<NeedEntity> needs(
            List<SkillRequirementEntity> requires, FactGateway facts) {
        return requires.stream()
                .map(r -> {
                    RequirementStandingEntity s = r.rule().standing(facts);
                    return new NeedEntity(
                            s.subject(), s.label(), r.icon(), s.have(), s.need(), s.met());
                })
                .toList();
    }
}
