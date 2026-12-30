package com.equivalentaccess.features.economy.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.domain.entities.MoneyEntity;
import com.equivalentaccess.shared.config.models.ReportingModel;
import com.google.gson.JsonObject;
import java.util.List;

/** {@code economy/settings.json}. */
public record EconomyModel(
        int buyPercent, int sellPercent, MoneyEntity money, List<String> problems)
        implements ReportingModel {
    /** Settings with nothing left out. */
    public EconomyModel(int buyPercent, int sellPercent, MoneyEntity money) {
        this(buyPercent, sellPercent, money, List.of());
    }

    /** Keeps its own copy of the problems. */
    public EconomyModel {
        problems = List.copyOf(problems);
    }

    /** Reads the file, filling in what it leaves out. */
    public static EconomyModel fromJson(JsonObject root) {
        EconomyModel model =
                new EconomyModel(
                        percent(root, "buyPercent", Constants.Value.DEFAULT_BUY_PERCENT),
                        percent(root, "sellPercent", Constants.Value.DEFAULT_SELL_PERCENT),
                        CoinModel.money(root),
                        CoinModel.problems(root));
        if (model.toEntity().sellsAboveBuying()) { // toEntity rejects a wrong number here
            Constants.Mod.LOG.warn(
                    "economy/settings.json sells above buying: trading back and forth earns");
        }
        return model;
    }

    /** A whole percentage, or the default when absent. */
    private static int percent(JsonObject root, String key, int otherwise) {
        if (!root.has(key)) return otherwise;
        int percent = root.get(key).getAsBigDecimal().intValueExact();
        if (percent > Constants.Value.LARGEST_PERCENT) {
            throw new IllegalArgumentException(key + " is too large: " + percent);
        }
        return percent;
    }

    /** The settings the file defines; a number out of range is rejected. */
    public EconomySettingsEntity toEntity() {
        return new EconomySettingsEntity(buyPercent, sellPercent, money);
    }
}
