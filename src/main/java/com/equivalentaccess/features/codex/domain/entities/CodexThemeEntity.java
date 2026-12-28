package com.equivalentaccess.features.codex.domain.entities;

import java.util.List;
import java.util.Map;

/**
 * The colours of the Codex, as ARGB, and the icons the mod picks by itself. A resource pack changes
 * them.
 */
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
        int focus,
        int lockedVeil,
        int noMetal,
        List<Integer> badges,
        Map<String, String> icons,
        int card,
        int cardOff,
        int cardLine,
        int track,
        int barFill,
        int barFull,
        int barNext,
        int barSilver,
        int barCopper) {
    /** Keeps its own copies. */
    public CodexThemeEntity {
        badges = List.copyOf(badges);
        icons = Map.copyOf(icons);
    }

    /** The item of this place in the menus: the pack's, else {@code otherwise}. */
    public String icon(String place, String otherwise) {
        return icons.getOrDefault(place, otherwise);
    }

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
                    0xFFFFFFFF,
                    0x99140C08,
                    0xFF5A4636,
                    List.of(0xFF3F6B3A, 0xFF7A2F24, 0xFF34507A, 0xFF6B4A7A, 0xFF8A6A22, 0xFF2C6C68),
                    Map.of(),
                    0xFFD8C496,
                    0xFFC8B892,
                    0xFF967C5A,
                    0xFF382808,
                    0xFF78AA50,
                    0xFFE2B242,
                    0xFF5A8CBE,
                    0xFFC8CDD7,
                    0xFFC87838);
}
