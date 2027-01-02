package com.equivalentaccess.features.chronicle.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.chronicle.domain.entities.ChronicleConfigEntity;
import com.equivalentaccess.features.chronicle.domain.entities.IncomeSettingsEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The whole of {@code chronicle/stories.json}. */
public record ChronicleModel(
        long baseIncome,
        int capMinutes,
        int bulk,
        int mostPerPurchase,
        int listed,
        List<StoryModel> stories) {
    /** Keeps its own copies of what it is given. */
    public ChronicleModel {
        stories = List.copyOf(stories);
    }

    /** Reads the file, filling in what it leaves out; a bad story is skipped with a warning. */
    public static ChronicleModel fromJson(JsonObject root) {
        long base = root.has("baseIncome") ? root.get("baseIncome").getAsLong() : 0L;
        int cap =
                root.has("capMinutes")
                        ? root.get("capMinutes").getAsInt()
                        : Constants.Income.DEFAULT_CAP_MINUTES;
        List<StoryModel> out = new ArrayList<>();
        JsonArray list = root.has("stories") ? root.getAsJsonArray("stories") : new JsonArray();
        Set<String> ids = new HashSet<>();
        for (JsonElement element : list) {
            try {
                StoryModel model = StoryModel.fromJson(element.getAsJsonObject());
                if (ids.add(model.id())) {
                    out.add(model);
                } else {
                    Constants.Mod.LOG.warn(
                            "chronicle/stories.json: '{}' is listed twice", model.id());
                }
            } catch (RuntimeException ex) {
                Constants.Mod.LOG.warn(
                        "chronicle/stories.json: skipped a story: {}", ex.getMessage());
            }
        }
        int most =
                within(
                        root,
                        "mostPerPurchase",
                        Constants.Income.DEFAULT_MOST_PER_PURCHASE,
                        1,
                        Constants.Income.LARGEST_PURCHASE);
        return new ChronicleModel(
                Math.max(0, base),
                Math.max(0, cap),
                within(root, "bulkAmount", Constants.Income.DEFAULT_BULK, 1, most),
                most,
                within(
                        root,
                        "listedInHover",
                        Constants.Income.DEFAULT_LISTED,
                        0,
                        Constants.Income.LARGEST_LISTED),
                out);
    }

    /** A whole number of the file, brought between two bounds. */
    private static int within(JsonObject root, String key, int otherwise, int least, int most) {
        int value = root.has(key) ? root.get(key).getAsInt() : otherwise;
        return Math.max(least, Math.min(most, value));
    }

    /** The config the file defines. */
    public ChronicleConfigEntity toEntity() {
        return new ChronicleConfigEntity(
                new IncomeSettingsEntity(baseIncome, capMinutes, bulk, mostPerPurchase, listed),
                stories.stream().map(StoryModel::toEntity).toList());
    }
}
