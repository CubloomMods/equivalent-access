package com.equivalentaccess.features.economy.knowledge.usecases;

import com.equivalentaccess.features.economy.knowledge.domain.Learner;

/** A set to teach one player. */
public record LearnKnowledgeSetParams(String setId, Learner learner) {}
