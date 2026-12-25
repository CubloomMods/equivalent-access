package com.equivalentaccess.features.milestone.usecases;

import com.equivalentaccess.features.condition.domain.FactSource;
import java.util.Map;
import java.util.function.Function;

/** The quest task of one player. */
public record QuestProgressParams(
        String taskCode, Function<Map<String, String>, FactSource> facts) {}
