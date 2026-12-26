package com.equivalentaccess.features.economy.knowledge.domain.usecases;

import com.equivalentaccess.features.economy.knowledge.domain.gateways.LearnerGateway;

/** A set to teach one player. */
public record LearnKnowledgeSetParams(String setId, LearnerGateway learner) {}
