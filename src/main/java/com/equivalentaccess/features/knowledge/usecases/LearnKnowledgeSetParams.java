package com.equivalentaccess.features.knowledge.usecases;

import com.equivalentaccess.features.knowledge.domain.Learner;

/** A set to teach one player. */
public record LearnKnowledgeSetParams(String setId, Learner learner) {}
