package com.equivalentaccess.features.economy.knowledge.domain.gateways;

import java.util.List;

/** Teaches the items a set's entries name to one player. */
public interface LearnerGateway {
    /** Teaches what the entries of {@code setId} name; returns how many items were new. */
    int learn(String setId, List<String> entries);
}
