package com.equivalentaccess.features.surveyor.domain.gateways;

/** The compasses a player has on them. */
public interface CompassInventoryGateway {
    /** Whether the compass of this place is with the player. */
    public boolean carries(String place);

    /** Puts one in the inventory; false when there is no room. */
    public boolean give(String place);

    /** Removes every compass of this place from the player. */
    public void take(String place);
}
