package com.equivalentaccess.features.codex.domain.entities;

import java.util.List;
import java.util.Map;

/**
 * The colours of the Codex, as ARGB, and the icons the mod picks by itself. A resource pack changes
 * them. {@code tabJoin} is how far the open tab reaches down over the window's frame.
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
        int barCopper,
        int tabJoin) {
    /** Keeps its own copies. */
    public CodexThemeEntity {
        badges = List.copyOf(badges);
        icons = Map.copyOf(icons);
    }

    /** The item of this place in the menus: the pack's, else {@code otherwise}. */
    public String icon(String place, String otherwise) {
        return icons.getOrDefault(place, otherwise);
    }

    /** The colours of the Minecraft style, used for whatever the file leaves out or gets wrong. */
    public static final CodexThemeEntity DEFAULT =
            new CodexThemeEntity(
                    0xFF303030,
                    0xFF3F3F3F,
                    0xFF585858,
                    0xFF7D7D7D,
                    0xFF3F3F3F,
                    0xFF206E20,
                    0xFFA0241C,
                    0xFF828282,
                    0xFFB2B2B2,
                    0x80FFFFFF,
                    0xFFFFFFFF,
                    0xFF303030,
                    0xA0C6C6C6,
                    0xFF3F3F3F,
                    0xFF585858,
                    0xFF8A2E1E,
                    0xFFDADADA,
                    0xA0C6C6C6,
                    0x99585858,
                    0x66FFFFFF,
                    24,
                    14,
                    24,
                    5,
                    0xFF141414,
                    0x99140C08,
                    0xFF5A4636,
                    List.of(0xFF3F6B3A, 0xFF7A2F24, 0xFF34507A, 0xFF6B4A7A, 0xFF8A6A22, 0xFF2C6C68),
                    Map.of(),
                    0xFFDADADA,
                    0xFFB2B2B2,
                    0xFF828282,
                    0xFF373737,
                    0xFF5AAF46,
                    0xFFE8B028,
                    0xFF427EC4,
                    0xFFE4E8F0,
                    0xFFBE6E38,
                    2);
}
