package com.equivalentaccess.features.economy.domain.entities;

/**
 * How far one player is towards one requirement, as "have of need".
 *
 * @param subject the statistic counted, or "fact" for a place in the player's saved data
 * @param label what the pack calls it, empty for a statistic, which the client names
 */
public record RequirementStandingEntity(
        String subject, String label, long have, long need, boolean met) {}
