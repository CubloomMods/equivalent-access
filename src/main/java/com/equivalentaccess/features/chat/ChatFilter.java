package com.equivalentaccess.features.chat;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * config/equivalent_access/chat_filters.json: chat lines other mods print that the pack does not
 * want to see. { "hide": [ "^Learned spell: " ] } Each entry is a regular expression searched in
 * the plain text of a system chat line (action-bar text is never touched). The default hides
 * nothing.
 */
public final class ChatFilter {
    public static final String SAMPLE =
            """
            {
              "hide": []
            }
            """;

    private final List<Pattern> hide;
    private final List<String> rejected;

    private ChatFilter(List<Pattern> hide, List<String> rejected) {
        this.hide = List.copyOf(hide);
        this.rejected = List.copyOf(rejected);
    }

    public static ChatFilter parse(JsonObject root) {
        List<Pattern> patterns = new ArrayList<>();
        List<String> rejected = new ArrayList<>();
        if (root != null && root.has("hide")) {
            for (JsonElement e : root.getAsJsonArray("hide")) {
                String text = e.getAsString();
                try {
                    patterns.add(Pattern.compile(text));
                } catch (PatternSyntaxException ex) {
                    rejected.add(text);
                }
            }
        }
        return new ChatFilter(patterns, rejected);
    }

    public boolean hides(String plainText) {
        for (Pattern pattern : hide) {
            if (pattern.matcher(plainText).find()) return true;
        }
        return false;
    }

    /**
     * Entries that are not valid regular expressions; they are skipped, and the slice logs them
     * once.
     */
    public List<String> rejected() {
        return rejected;
    }

    public int size() {
        return hide.size();
    }
}
