package com.equivalentaccess.features.locator.domain;

/**
 * What a search costs and how far it reaches.
 *
 * @param emcCost EMC per successful search, 0 when free
 * @param searchRadiusChunks at least one
 */
public record LocatorSettings(long emcCost, int searchRadiusChunks) {}
