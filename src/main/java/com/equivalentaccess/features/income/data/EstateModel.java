package com.equivalentaccess.features.income.data;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.income.domain.EstateConfig;
import com.equivalentaccess.features.income.domain.IncomeSettings;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The whole of {@code estate.json}. */
public record EstateModel(long baseIncome, int capMinutes, List<HoldingModel> holdings) {
    /** Keeps its own copies of what it is given. */
    public EstateModel {
        holdings = List.copyOf(holdings);
    }

    /** Reads the file, filling in what it leaves out; a bad holding is skipped with a warning. */
    public static EstateModel fromJson(JsonObject root) {
        long base = root.has("baseIncome") ? root.get("baseIncome").getAsLong() : 0L;
        int cap =
                root.has("capMinutes")
                        ? root.get("capMinutes").getAsInt()
                        : IncomeConstants.DEFAULT_CAP_MINUTES;
        List<HoldingModel> out = new ArrayList<>();
        JsonArray list = root.has("holdings") ? root.getAsJsonArray("holdings") : new JsonArray();
        Set<String> ids = new HashSet<>();
        for (JsonElement element : list) {
            try {
                HoldingModel model = HoldingModel.fromJson(element.getAsJsonObject());
                if (ids.add(model.id())) {
                    out.add(model);
                } else {
                    ModConstants.LOG.warn("estate.json: '{}' is listed twice", model.id());
                }
            } catch (RuntimeException ex) {
                ModConstants.LOG.warn("estate.json: skipped a holding: {}", ex.getMessage());
            }
        }
        return new EstateModel(Math.max(0, base), Math.max(0, cap), out);
    }

    /** The config the file defines. */
    public EstateConfig toEntity() {
        return new EstateConfig(
                new IncomeSettings(baseIncome, capMinutes),
                holdings.stream().map(HoldingModel::toEntity).toList());
    }
}
