package com.equivalentaccess.features.skills.domain.entities;

import java.util.List;

/**
 * What a pack says about a skill or a seal, each a text or a language key, empty when not written.
 *
 * @param description what it does
 * @param chant the words spoken to use it
 * @param effects short lines shown in place of the description, when there are any
 * @param noteIconJson the item stack drawn before the note, empty for none
 */
public record SkillTextEntity(
        String description, String chant, List<SkillEffectEntity> effects, String noteIconJson) {
    /** Keeps its own copy of the effects. */
    public SkillTextEntity {
        effects = List.copyOf(effects);
    }

    /** A description and a chant alone. */
    public SkillTextEntity(String description, String chant) {
        this(description, chant, List.of(), "");
    }

    /** Nothing written. */
    public static final SkillTextEntity NONE = new SkillTextEntity("", "");
}
