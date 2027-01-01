package com.equivalentaccess.features.skills.domain.entities;

/**
 * What a pack says about a skill or a seal, each a text or a language key, empty when not written.
 *
 * @param description what it does
 * @param chant the words spoken to use it
 */
public record SkillTextEntity(String description, String chant) {
    /** Nothing written. */
    public static final SkillTextEntity NONE = new SkillTextEntity("", "");
}
