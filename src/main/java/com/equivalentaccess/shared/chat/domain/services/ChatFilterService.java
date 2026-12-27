package com.equivalentaccess.shared.chat.domain.services;

import java.util.List;
import java.util.regex.Pattern;

/** The chat lines a pack does not want to see. */
public final class ChatFilterService {
    /** A line matching any of these is hidden. */
    private final List<Pattern> hide;

    /** The patterns that are not valid expressions. */
    private final List<String> rejected;

    /**
     * Hides what any of {@code hide} finds; {@code rejected} are entries that were not patterns.
     */
    public ChatFilterService(List<Pattern> hide, List<String> rejected) {
        this.hide = List.copyOf(hide);
        this.rejected = List.copyOf(rejected);
    }

    /** True when the plain text of a line should not be shown. */
    public boolean hides(String plainText) {
        for (Pattern pattern : hide) {
            if (pattern.matcher(plainText).find()) return true;
        }
        return false;
    }

    /** Entries that are not valid regular expressions; they are skipped. */
    public List<String> rejected() {
        return rejected;
    }
}
