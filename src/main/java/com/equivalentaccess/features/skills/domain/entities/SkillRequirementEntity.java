package com.equivalentaccess.features.skills.domain.entities;

import com.equivalentaccess.features.economy.domain.entities.RequirementEntity;

/**
 * A condition of a skill or a seal.
 *
 * @param icon the item the pack chose for its line, empty for the usual one
 */
public record SkillRequirementEntity(RequirementEntity rule, String icon) {}
