package com.equivalentaccess.features.estate.domain.entities;

/**
 * What one holding holds, or what several hold together.
 *
 * @param name the holding, empty for the several left out of a long list
 * @param amount what waits there
 */
public record ShareEntity(String name, long amount) {}
