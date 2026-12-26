package com.equivalentaccess.features.surveyor.domain.entities;

/**
 * What a search costs and how far it reaches.
 *
 * @param cost copper per successful search, 0 when free
 * @param searchRadiusChunks at least one
 */
public record LocatorSettingsEntity(long cost, int searchRadiusChunks) {}
