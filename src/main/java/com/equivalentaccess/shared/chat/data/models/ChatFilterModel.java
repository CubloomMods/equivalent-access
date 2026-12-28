package com.equivalentaccess.shared.chat.data.models;

import com.equivalentaccess.shared.chat.domain.services.ChatFilterService;
import com.equivalentaccess.shared.config.calculators.JsonMergeCalculator;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * {@code chat_filters.json}: {@code { "hide": [ "^Learned spell: " ] }}. Each entry is a regular
 * expression.
 */
public record ChatFilterModel(List<String> hide) {
    /** Reads the file; a missing list hides nothing. */
    public static ChatFilterModel fromJson(JsonObject root) {
        List<String> out = new ArrayList<>();
        if (root != null && root.has("hide")) {
            for (JsonElement e : root.getAsJsonArray("hide")) out.add(e.getAsString());
        }
        return new ChatFilterModel(out);
    }

    /**
     * Reads the layers the datapacks hold, lowest first.
     *
     * @throws RuntimeException when an entry is not text
     */
    public static ChatFilterModel fromLayers(List<JsonObject> layers) {
        return fromJson(JsonMergeCalculator.merge(layers).orElseGet(JsonObject::new));
    }

    /** The filter, with entries that do not compile set aside. */
    public ChatFilterService toEntity() {
        List<Pattern> patterns = new ArrayList<>();
        List<String> rejected = new ArrayList<>();
        for (String text : hide) {
            try {
                patterns.add(Pattern.compile(text));
            } catch (PatternSyntaxException ex) {
                rejected.add(text);
            }
        }
        return new ChatFilterService(patterns, rejected);
    }
}
