package com.equivalentaccess.features.economy.condition.domain.entities;

/**
 * Why a requirement is not met.
 *
 * @param full a sentence for a tooltip
 * @param brief a few words for a narrow line
 */
public record UnmetRequirementEntity(String full, String brief) {}
