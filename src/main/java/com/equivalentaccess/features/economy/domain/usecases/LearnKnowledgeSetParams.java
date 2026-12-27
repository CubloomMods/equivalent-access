package com.equivalentaccess.features.economy.domain.usecases;

import com.equivalentaccess.features.economy.domain.gateways.LearnerGateway;

/** A set to teach one player. */
public record LearnKnowledgeSetParams(String setId, LearnerGateway learner) {}
