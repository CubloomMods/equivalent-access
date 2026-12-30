package com.equivalentaccess.features.economy.data.parsers;

import com.google.gson.JsonElement;
import java.util.Optional;

/** The text a value rule compares, out of a data component written as JSON. */
public final class ComponentTextParser {
    /** Holds functions only: never made. */
    private ComponentTextParser() {}

    /**
     * The text, number or switch at {@code field}, a dotted path, or the component itself without
     * one. Empty when there is nothing there or it is a list or an object.
     */
    public static Optional<String> text(JsonElement written, Optional<String> field) {
        Optional<JsonElement> at = Optional.of(written);
        for (String step : field.map(path -> path.split("\\.")).orElse(new String[0])) {
            at =
                    at.filter(JsonElement::isJsonObject)
                            .map(element -> element.getAsJsonObject().get(step));
        }
        return at.filter(JsonElement::isJsonPrimitive).map(JsonElement::getAsString);
    }
}
