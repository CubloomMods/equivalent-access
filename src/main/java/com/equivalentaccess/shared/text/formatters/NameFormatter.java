package com.equivalentaccess.shared.text.formatters;

/** Readable names made from ids. */
public final class NameFormatter {
    /** Holds functions only: never made. */
    private NameFormatter() {}

    /**
     * The last path segment of an id or "#tag", as words: "#minecraft:village/plains" is "Plains".
     */
    public static String lastSegment(String target) {
        String t = target.startsWith("#") ? target.substring(1) : target;
        String path = t.substring(t.indexOf(':') + 1);
        return capitalized(path.substring(path.lastIndexOf('/') + 1));
    }

    /** The text with underscores as spaces and a capital first letter. */
    public static String capitalized(String id) {
        String text = id.replace('_', ' ');
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
