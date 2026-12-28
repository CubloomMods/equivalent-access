package com.equivalentaccess.features.codex.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.domain.entities.CodexThemeEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The theme as {@code codex_theme.json} holds it. */
public final class CodexThemeModel {
    /** The alpha of a colour written without one. */
    private static final int OPAQUE = 0xFF000000;

    /** Reads {@code codex_theme.json}: colours written as #RRGGBB or #AARRGGBB. */
    public static CodexThemeEntity fromJson(JsonObject root) {
        CodexThemeEntity base = CodexThemeEntity.DEFAULT;
        return new CodexThemeEntity(
                colour(root, "title", base.title()),
                colour(root, "text", base.text()),
                colour(root, "muted", base.muted()),
                colour(root, "disabled", base.disabled()),
                colour(root, "balance", base.balance()),
                colour(root, "good", base.good()),
                colour(root, "bad", base.bad()),
                colour(root, "line", base.line()),
                colour(root, "selection", base.selection()),
                colour(root, "highlight", base.highlight()),
                colour(root, "tabText", base.tabText()),
                colour(root, "selectedTabText", base.selectedTabText()),
                colour(root, "tooDear", base.tooDear()),
                colour(root, "ink", base.ink()),
                colour(root, "inkMuted", base.inkMuted()),
                colour(root, "wax", base.wax()),
                colour(root, "paperRow", base.paperRow()),
                colour(root, "fade", base.fade()),
                colour(root, "faint", base.faint()),
                colour(root, "fadedScene", base.fadedScene()),
                number(root, "inkTicks", base.inkTicks(), 200),
                number(root, "stampTicks", base.stampTicks(), 200),
                number(root, "coinTicks", base.coinTicks(), 200),
                number(root, "coinsOfAKind", base.coinsOfAKind(), 20),
                colour(root, "focus", base.focus()),
                colour(root, "lockedVeil", base.lockedVeil()),
                colour(root, "noMetal", base.noMetal()),
                colours(root, "badges", base.badges()),
                icons(root),
                colour(root, "card", base.card()),
                colour(root, "cardOff", base.cardOff()),
                colour(root, "cardLine", base.cardLine()),
                colour(root, "track", base.track()),
                colour(root, "barFill", base.barFill()),
                colour(root, "barFull", base.barFull()),
                colour(root, "barNext", base.barNext()),
                colour(root, "barSilver", base.barSilver()),
                colour(root, "barCopper", base.barCopper()),
                number(root, "tabJoin", base.tabJoin(), 8));
    }

    /** A list of colours, or the fallback when absent, empty or wrong. */
    private static List<Integer> colours(JsonObject root, String key, List<Integer> otherwise) {
        if (!root.has(key)) return otherwise;
        List<Integer> read = new ArrayList<>();
        try {
            for (JsonElement element : root.getAsJsonArray(key)) {
                JsonObject one = new JsonObject();
                one.add(key, element);
                read.add(colour(one, key, otherwise.get(0)));
            }
        } catch (RuntimeException ex) {
            Constants.Mod.LOG.warn("Codex theme: '{}' is not a list of colours", key);
        }
        return read.isEmpty() ? otherwise : read;
    }

    /** The item ids under {@code icons}; an entry that is not one is left out. */
    private static Map<String, String> icons(JsonObject root) {
        Map<String, String> read = new LinkedHashMap<>();
        if (root.get("icons") instanceof JsonObject icons) {
            for (var entry : icons.entrySet()) {
                if (entry.getValue() instanceof JsonPrimitive item
                        && item.getAsString().matches(Constants.Compass.ID_PATTERN)) {
                    read.put(entry.getKey(), item.getAsString());
                } else {
                    Constants.Mod.LOG.warn("Codex theme: '{}' is not an item id", entry.getKey());
                }
            }
        }
        return read;
    }

    /** A count setting from 0 to {@code most}, or the fallback when absent or wrong. */
    private static int number(JsonObject root, String key, int otherwise, int most) {
        if (!root.has(key)) return otherwise;
        try {
            return Math.max(0, Math.min(most, root.get(key).getAsInt()));
        } catch (RuntimeException ex) {
            Constants.Mod.LOG.warn("Codex theme: '{}' is not a whole number", key);
            return otherwise;
        }
    }

    /** A colour setting, or the fallback when absent or wrong. */
    private static int colour(JsonObject root, String key, int otherwise) {
        if (!root.has(key)) return otherwise;
        try {
            String text = root.get(key).getAsString();
            if (!text.matches("#(\\p{XDigit}{6}|\\p{XDigit}{8})")) {
                throw new IllegalArgumentException(text);
            }
            int value = Integer.parseUnsignedInt(text.substring(1), 16);
            return text.length() == 7 ? OPAQUE | value : value;
        } catch (RuntimeException ex) {
            Constants.Mod.LOG.warn("Codex theme: '{}' is not a colour like #RRGGBB", key);
            return otherwise;
        }
    }

    /** Holds functions only: never made. */
    private CodexThemeModel() {}
}
