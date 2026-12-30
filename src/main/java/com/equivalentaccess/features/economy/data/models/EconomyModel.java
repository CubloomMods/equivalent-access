package com.equivalentaccess.features.economy.data.models;

import com.equivalentaccess.features.economy.domain.entities.MoneyEntity;
import com.equivalentaccess.shared.config.models.ReportingModel;
import com.google.gson.JsonObject;
import java.util.List;

/** {@code economy/settings.json}: the coins. */
public record EconomyModel(MoneyEntity money, List<String> problems) implements ReportingModel {
    /** Settings with nothing left out. */
    public EconomyModel(MoneyEntity money) {
        this(money, List.of());
    }

    /** Keeps its own copy of the problems. */
    public EconomyModel {
        problems = List.copyOf(problems);
    }

    /** Reads the file, filling in what it leaves out. */
    public static EconomyModel fromJson(JsonObject root) {
        return new EconomyModel(CoinModel.money(root), CoinModel.problems(root));
    }
}
