package com.equivalentaccess.features.surveyor.domain.gateways;

import com.equivalentaccess.features.surveyor.domain.entities.CommandAnswerEntity;
import com.equivalentaccess.features.surveyor.domain.entities.CommandFinderEntity;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import java.util.List;
import java.util.Optional;

/** A search from where one player stands. */
public interface StructureSearchGateway {
    /** The dimension the player is in, by id. */
    public String dimension();

    /** Whether any of the structures can spawn in this dimension. */
    public boolean spawnsHere(List<String> structures);

    /** The nearest of the structures within the reach. */
    public Optional<FoundSpotEntity> nearest(List<String> structures, int radiusChunks);

    /** Runs a finding command as the player and reads what it left in its storage. */
    public CommandAnswerEntity ask(CommandFinderEntity finder);

    /** Where the player stands, east to west. */
    public double x();

    /** Where the player stands, north to south. */
    public double z();
}
