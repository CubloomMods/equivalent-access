package com.equivalentaccess.features.surveyor.domain;

/**
 * What a search costs and how far it reaches.
 *
 * @param cost copper per successful search, 0 when free
 * @param searchRadiusChunks at least one
 */
public record LocatorSettings(long cost, int searchRadiusChunks) {}
