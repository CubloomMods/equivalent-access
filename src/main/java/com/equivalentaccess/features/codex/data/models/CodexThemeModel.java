package com.equivalentaccess.features.codex.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.domain.entities.CodexThemeEntity;
import com.google.gson.JsonObject;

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
                Math.max(100, number(root, "stampSize", base.stampSize(), 600)),
                colour(root, "focus", base.focus()));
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
