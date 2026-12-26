package com.equivalentaccess.features.codex.domain.entities;

import com.equivalentaccess.core.constants.Constants;
import com.google.gson.JsonObject;

/** The colours of the Codex's text and lines, as ARGB. A resource pack changes them. */
public record CodexThemeEntity(
        int title,
        int text,
        int muted,
        int disabled,
        int balance,
        int good,
        int bad,
        int line,
        int selection,
        int highlight,
        int tabText,
        int selectedTabText,
        int tooDear,
        int ink,
        int inkMuted,
        int wax,
        int paperRow,
        int fade,
        int faint,
        int fadedScene,
        int inkTicks,
        int stampTicks,
        int coinTicks,
        int coinsOfAKind,
        int stampSize) {
    /** The alpha of a colour written without one. */
    private static final int OPAQUE = 0xFF000000;

    /** The fantasy library colours, used for whatever the file leaves out or gets wrong. */
    public static final CodexThemeEntity DEFAULT =
            new CodexThemeEntity(
                    0xFFE8C060,
                    0xFFE8E0C8,
                    0xFFA89870,
                    0xFF806850,
                    0xFFF0D890,
                    0xFF78C878,
                    0xFFC87860,
                    0xFF5A4020,
                    0xFF503018,
                    0x80FFFFFF,
                    0xFFE8D8B0,
                    0xFF382808,
                    0xA0CDB785,
                    0xFF382808,
                    0xFF806850,
                    0xFF8A2E1E,
                    0xFFD8C494,
                    0xA0E9D9B0,
                    0x99806850,
                    0x66FFFFFF,
                    24,
                    14,
                    24,
                    5,
                    160);

    /** Reads {@code codex_theme.json}: colours written as #RRGGBB or #AARRGGBB. */
    public static CodexThemeEntity fromJson(JsonObject root) {
        return new CodexThemeEntity(
                colour(root, "title", DEFAULT.title),
                colour(root, "text", DEFAULT.text),
                colour(root, "muted", DEFAULT.muted),
                colour(root, "disabled", DEFAULT.disabled),
                colour(root, "balance", DEFAULT.balance),
                colour(root, "good", DEFAULT.good),
                colour(root, "bad", DEFAULT.bad),
                colour(root, "line", DEFAULT.line),
                colour(root, "selection", DEFAULT.selection),
                colour(root, "highlight", DEFAULT.highlight),
                colour(root, "tabText", DEFAULT.tabText),
                colour(root, "selectedTabText", DEFAULT.selectedTabText),
                colour(root, "tooDear", DEFAULT.tooDear),
                colour(root, "ink", DEFAULT.ink),
                colour(root, "inkMuted", DEFAULT.inkMuted),
                colour(root, "wax", DEFAULT.wax),
                colour(root, "paperRow", DEFAULT.paperRow),
                colour(root, "fade", DEFAULT.fade),
                colour(root, "faint", DEFAULT.faint),
                colour(root, "fadedScene", DEFAULT.fadedScene),
                number(root, "inkTicks", DEFAULT.inkTicks, 200),
                number(root, "stampTicks", DEFAULT.stampTicks, 200),
                number(root, "coinTicks", DEFAULT.coinTicks, 200),
                number(root, "coinsOfAKind", DEFAULT.coinsOfAKind, 20),
                Math.max(100, number(root, "stampSize", DEFAULT.stampSize, 600)));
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
}
