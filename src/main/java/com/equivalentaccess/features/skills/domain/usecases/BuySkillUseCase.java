package com.equivalentaccess.features.skills.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.domain.entities.RequirementEntity;
import com.equivalentaccess.features.economy.domain.usecases.ChargeForDeliveryParams;
import com.equivalentaccess.features.economy.domain.usecases.ChargeForDeliveryUseCase;
import com.equivalentaccess.features.economy.domain.usecases.RunVerifiedCommandsParams;
import com.equivalentaccess.features.economy.domain.usecases.RunVerifiedCommandsUseCase;
import com.equivalentaccess.features.skills.domain.calculators.SkillTreeCalculator;
import com.equivalentaccess.features.skills.domain.entities.RankStandingEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolStandingEntity;
import com.equivalentaccess.features.skills.domain.entities.SealEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillStandingEntity;
import com.equivalentaccess.features.skills.domain.repositories.SchoolRepository;
import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;

/** Buys a skill or a rank's seal, once, when the player may. */
public final class BuySkillUseCase {
    /** The pack's schools. */
    private final SchoolRepository schools;

    /** Sells from {@code schools}. */
    public BuySkillUseCase(SchoolRepository schools) {
        this.schools = schools;
    }

    /** Buys, or says why not. An unknown school or target has no name in the result. */
    public BuySkillResult execute(BuySkillParams params) {
        Optional<SchoolEntity> school = schools.find(params.schoolId());
        if (school.isEmpty()) return notFound();
        BiPredicate<String, String> bought =
                (id, key) -> params.records().bought(recordId(id), key) > 0;
        SchoolStandingEntity standing =
                SkillTreeCalculator.stand(
                        school.get(), params.facts().apply(school.get()), bought, Long.MAX_VALUE);
        for (int i = 0; i < standing.ranks().size(); i++) {
            RankStandingEntity rank = standing.ranks().get(i);
            if (params.target().equals(SkillTreeCalculator.sealTarget(i))) {
                return seal(params, school.get(), rank);
            }
            for (SkillStandingEntity skill : rank.skills()) {
                if (skill.skill().id().equals(params.target())) {
                    return skill(params, school.get(), skill);
                }
            }
        }
        return notFound();
    }

    /** The key purchases of a school are recorded under, apart from those of shops. */
    public static String recordId(String schoolId) {
        return "skill:" + schoolId;
    }

    /** Buys the seal of a rank that is closed. */
    private static BuySkillResult seal(
            BuySkillParams params, SchoolEntity school, RankStandingEntity rank) {
        String name = rank.rank().name();
        if (rank.rank().seal().isEmpty() || rank.open()) {
            return result(name, Failure.of(Enums.FailureReason.LIMIT_REACHED));
        }
        // the calculator was told of unlimited coins: only the rules can make it not buyable
        if (!rank.buyable()) return result(name, Failure.of(Enums.FailureReason.LOCKED));
        SealEntity seal = rank.rank().seal().get();
        return charge(
                params,
                school,
                name,
                SkillTreeCalculator.sealKey(rank.rank().id()),
                rank.price(),
                seal.commands(),
                seal.verify());
    }

    /** Buys a skill that is open. */
    private static BuySkillResult skill(
            BuySkillParams params, SchoolEntity school, SkillStandingEntity skill) {
        String name = skill.skill().name();
        if (skill.state() == Enums.SkillState.OWNED) {
            return result(name, Failure.of(Enums.FailureReason.LIMIT_REACHED));
        }
        if (skill.state() == Enums.SkillState.LOCKED) {
            return result(name, Failure.of(Enums.FailureReason.LOCKED));
        }
        return charge(
                params,
                school,
                name,
                skill.skill().id(),
                skill.price(),
                skill.skill().commands(),
                skill.skill().verify());
    }

    /** Takes the price, runs the commands and records the purchase. */
    private static BuySkillResult charge(
            BuySkillParams params,
            SchoolEntity school,
            String name,
            String key,
            long price,
            List<String> commands,
            List<RequirementEntity> verify) {
        String what = "School '" + school.id() + "' '" + params.target() + "'";
        Optional<Failure> failure =
                new ChargeForDeliveryUseCase()
                        .execute(
                                new ChargeForDeliveryParams(
                                        what,
                                        price,
                                        params.wallet(),
                                        () ->
                                                new RunVerifiedCommandsUseCase()
                                                        .execute(
                                                                new RunVerifiedCommandsParams(
                                                                        what,
                                                                        commands,
                                                                        commands.isEmpty()
                                                                                ? List.of()
                                                                                : verify,
                                                                        params.commands(),
                                                                        () ->
                                                                                params.facts()
                                                                                        .apply(
                                                                                                school)))));
        if (failure.isEmpty()) {
            params.records().record(recordId(school.id()), key);
        }
        return result(name, failure);
    }

    /** The result for something that exists. */
    private static BuySkillResult result(String name, Optional<Failure> failure) {
        return new BuySkillResult(Optional.of(name), failure);
    }

    /** The result for something that does not. */
    private static BuySkillResult notFound() {
        return new BuySkillResult(Optional.empty(), Failure.of(Enums.FailureReason.NOT_FOUND));
    }
}
