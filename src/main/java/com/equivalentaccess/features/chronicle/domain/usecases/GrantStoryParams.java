package com.equivalentaccess.features.chronicle.domain.usecases;

import com.equivalentaccess.features.chronicle.domain.repositories.ChronicleRepository;

/** A story to give for free. */
public record GrantStoryParams(String storyId, ChronicleRepository chronicle, long now) {}
