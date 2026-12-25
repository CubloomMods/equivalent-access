package com.equivalentaccess.shared.text;

/** Readable names made from ids. */
public final class Names {
    private Names() {}

    /** The text with underscores as spaces and a capital first letter. */
    public static String capitalized(String id) {
        String text = id.replace('_', ' ');
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
