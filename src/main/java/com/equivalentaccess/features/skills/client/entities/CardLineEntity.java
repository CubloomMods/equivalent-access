package com.equivalentaccess.features.skills.client.entities;

/**
 * One line of a card: a sentence of the server's, or a wording of the mod's with a name in it.
 *
 * @param key the wording's last part, empty when {@code text} is shown as it is
 */
public record CardLineEntity(String key, String text, boolean met) {}
