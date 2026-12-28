package com.equivalentaccess.features.rewards.domain.usecases;

import com.equivalentaccess.features.economy.domain.gateways.FactGateway;
import java.util.Map;
import java.util.function.Function;

/** The quest task of one player. */
public record QuestProgressParams(
        String taskCode, Function<Map<String, String>, FactGateway> facts) {}
