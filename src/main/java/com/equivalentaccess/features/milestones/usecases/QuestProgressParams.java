package com.equivalentaccess.features.milestones.usecases;

import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import java.util.Map;
import java.util.function.Function;

/** The quest task of one player. */
public record QuestProgressParams(
        String taskCode, Function<Map<String, String>, FactGateway> facts) {}
