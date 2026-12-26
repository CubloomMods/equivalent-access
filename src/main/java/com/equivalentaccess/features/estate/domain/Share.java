package com.equivalentaccess.features.estate.domain;

/**
 * What one holding holds, or what several hold together.
 *
 * @param name the holding, empty for the several left out of a long list
 * @param copper what waits there
 */
public record Share(String name, long copper) {}
