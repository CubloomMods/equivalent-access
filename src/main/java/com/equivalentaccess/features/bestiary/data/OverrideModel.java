package com.equivalentaccess.features.bestiary.data;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.domain.CreatureOverride;
import com.equivalentaccess.features.bestiary.domain.Milestone;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * A creature file, or one mod's rules in {@code bestiary.json}. A setting that is unknown or has a
 * wrong value is left out and listed in {@link #problems()}; the rest still count.
 */
public record OverrideModel(CreatureOverride override, List<String> problems) {
    /** Keeps its own copy of the problems. */
    public OverrideModel {
        problems = List.copyOf(problems);
    }

    /** Reads every setting the object holds. */
    public static OverrideModel fromJson(JsonObject root) {
        Reader in = new Reader(root);
        Optional<Boolean> shown = in.flag("shown");
        Optional<Boolean> sigil = in.flag("sigil");
        Optional<Long> price = in.number("price", v -> v >= 1 && whole(v)).map(Double::longValue);
        Optional<Integer> kills =
                in.number("kills", v -> v >= 1 && v <= Integer.MAX_VALUE && whole(v))
                        .map(Double::intValue);
        Optional<Boolean> boss = in.flag("boss");
        Optional<Enums.LootMode> loot =
                in.value(
                        "loot",
                        e -> Enums.LootMode.valueOf(e.getAsString().toUpperCase(Locale.ROOT)));
        Optional<Double> scale = in.number("portraitScale", v -> v > 0 && v <= 10);
        Optional<Integer> profit =
                in.number("profitPercent", v -> v > -100 && v <= 10_000 && whole(v))
                        .map(Double::intValue);
        Map<String, Double> keep = in.value("keep", OverrideModel::chances).orElse(Map.of());
        Optional<List<String>> codeDrops = in.value("codeDrops", OverrideModel::ids);
        Optional<String> trophy = in.value("trophy", JsonElement::getAsString);
        Optional<List<Milestone>> milestones =
                in.value("milestones", e -> MilestoneModel.fromJson(e, "milestones", in.problems));
        in.reportUnknown();
        return new OverrideModel(
                new CreatureOverride(
                        shown,
                        sigil,
                        price,
                        kills,
                        boss,
                        loot,
                        scale,
                        profit,
                        keep,
                        codeDrops,
                        trophy,
                        milestones),
                in.problems);
    }

    private static boolean whole(double value) {
        return value == Math.rint(value);
    }

    private static Map<String, Double> chances(JsonElement element) {
        Map<String, Double> chances = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
            double chance = entry.getValue().getAsDouble();
            if (!(chance >= 0 && chance <= 1)) throw new IllegalArgumentException(entry.getKey());
            chances.put(entry.getKey(), chance);
        }
        return chances;
    }

    private static List<String> ids(JsonElement element) {
        List<String> ids = new ArrayList<>();
        element.getAsJsonArray().forEach(e -> ids.add(e.getAsString()));
        return ids;
    }

    /** Reads settings one by one, remembering what it could not use. */
    private static final class Reader {
        private final JsonObject root;
        private final List<String> known = new ArrayList<>();
        private final List<String> problems = new ArrayList<>();

        private Reader(JsonObject root) {
            this.root = root;
        }

        private <T> Optional<T> value(String key, Function<JsonElement, T> read) {
            known.add(key);
            if (!root.has(key)) return Optional.empty();
            try {
                return Optional.of(read.apply(root.get(key)));
            } catch (RuntimeException ex) {
                problems.add("wrong value for '" + key + "': " + root.get(key));
                return Optional.empty();
            }
        }

        private Optional<Boolean> flag(String key) {
            return value(
                    key,
                    e -> {
                        if (!e.getAsJsonPrimitive().isBoolean()) {
                            throw new IllegalArgumentException(key);
                        }
                        return e.getAsBoolean();
                    });
        }

        private Optional<Double> number(String key, Predicate<Double> fits) {
            return value(
                    key,
                    e -> {
                        double v = e.getAsDouble();
                        if (!fits.test(v)) throw new IllegalArgumentException(key);
                        return v;
                    });
        }

        private void reportUnknown() {
            for (String key : root.keySet()) {
                if (!known.contains(key) && !key.startsWith("_"))
                    problems.add("unknown setting '" + key + "'");
            }
        }
    }
}
