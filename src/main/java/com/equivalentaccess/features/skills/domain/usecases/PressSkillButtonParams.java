package com.equivalentaccess.features.skills.domain.usecases;

import com.equivalentaccess.features.economy.domain.gateways.CommandGateway;

/** One press of the pack's button on a skill. */
public record PressSkillButtonParams(String schoolId, String skillId, CommandGateway commands) {}
