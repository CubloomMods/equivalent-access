package com.equivalentaccess.features.surveyor.domain.gateways;

import com.equivalentaccess.features.surveyor.domain.entities.CommandFinderEntity;
import java.util.List;

/** A search from where one player stands. */
public interface StructureSearchGateway {
    /** The dimension the player is in, by id. */
    public String dimension();

    /** Whether any of the structures can spawn in this dimension. */
    public boolean spawnsHere(List<String> structures);

    /** Starts looking for the nearest of the structures within this many rings. */
    public RunningSearchGateway nearest(List<String> structures, int rings);

    /** Runs a finding command as the player and reads what it left in its storage. */
    public RunningSearchGateway ask(CommandFinderEntity finder);

    /** Where the player stands, east to west. */
    public double x();

    /** Where the player stands, north to south. */
    public double z();
}
