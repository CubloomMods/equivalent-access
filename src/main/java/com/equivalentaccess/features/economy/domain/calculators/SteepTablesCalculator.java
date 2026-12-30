package com.equivalentaccess.features.economy.domain.calculators;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.ListPriceEntity;
import com.equivalentaccess.features.economy.domain.entities.ListRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Finds list prices where one high level is worth more than two of the level below. A player can
 * join two such entries, at an anvil for example, and sell the result for more.
 */
public final class SteepTablesCalculator {
    /** Holds functions only: never made. */
    private SteepTablesCalculator() {}

    /** One line for each rule or name that is too steep, in entry order. */
    public static List<String> problems(Map<String, List<ValueRuleEntity>> rules) {
        List<String> problems = new ArrayList<>();
        new TreeMap<>(rules)
                .forEach((entry, listed) -> {
                    for (ValueRuleEntity rule : listed) {
                        if (rule instanceof ListRuleEntity list) add(problems, entry, list);
                    }
                });
        return problems;
    }

    /** What is too steep in one list rule. */
    private static void add(List<String> problems, String entry, ListRuleEntity rule) {
        String start = "values.json: " + entry + ": ";
        String gain = ", so joining two and selling makes money";
        if (rule.perLevel().filter(AmountEntity.of(2)::isLessThan).isPresent()) {
            problems.add(start + "per_level is above 2" + gain);
        }
        new TreeMap<>(rule.prices())
                .forEach((name, price) -> {
                    if (steep(price)) {
                        problems.add(
                                start
                                        + name
                                        + " more than doubles from one level to the next"
                                        + gain);
                    }
                });
    }

    /** Whether a written level is worth more than twice the one before. */
    private static boolean steep(ListPriceEntity price) {
        for (int i = 1; i < price.levels().size(); i++) {
            if (price.levels().get(i - 1).times(2).isLessThan(price.levels().get(i))) return true;
        }
        return false;
    }
}
