package com.equivalentaccess.features.surveyor.domain.gateways;

import java.util.List;
import java.util.Optional;

/** What the game knows about a structure. */
public interface StructureInfoGateway {
    /** Whether a structure of this id is registered. */
    public boolean exists(String structure);

    /** Whether the game has a command of this first word. */
    public boolean hasCommand(String command);

    /** Every dimension, by id. */
    public List<String> dimensions();

    /** The dimensions whose biomes it can spawn in, by id. */
    public List<String> dimensionsOf(String structure);

    /** The category its structure tags name, if any does. */
    public Optional<String> categoryOf(String structure);
}
