package com.equivalentaccess.features.economy.condition.domain;

/**
 * Why a requirement is not met.
 *
 * @param full a sentence for a tooltip
 * @param brief a few words for a narrow line
 */
public record UnmetRequirement(String full, String brief) {}
