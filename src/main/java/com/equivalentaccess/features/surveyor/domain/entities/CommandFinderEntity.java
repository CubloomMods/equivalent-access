package com.equivalentaccess.features.surveyor.domain.entities;

/**
 * A place another mod's command finds. The command leaves its answer in a command storage, which is
 * only read.
 */
public record CommandFinderEntity(String command, String storage) {}
