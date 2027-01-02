package com.equivalentaccess.features.chronicle.domain.entities;

/**
 * What one story holds, or what several hold together.
 *
 * @param name the story, empty for the several left out of a long list
 * @param amount what waits there
 */
public record ShareEntity(String name, long amount) {}
