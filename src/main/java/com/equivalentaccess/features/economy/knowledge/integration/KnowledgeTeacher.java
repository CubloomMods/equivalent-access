package com.equivalentaccess.features.economy.knowledge.integration;

import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;

/** What the knowledge feature offers to others. */
public interface KnowledgeTeacher {
    /** Teaches a set to a player; empty when there is no such set. */
    Optional<Integer> learn(ServerPlayer player, String setId);
}
