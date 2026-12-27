package com.equivalentaccess.features.skills.domain.entities;

/** A skill that must be owned first, and whether it is. */
public record PrerequisiteEntity(String name, boolean met) {}
