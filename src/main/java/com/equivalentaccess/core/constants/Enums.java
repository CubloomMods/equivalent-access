package com.equivalentaccess.core.constants;

/** The enums of the mod. */
public final class Enums {
    /** Why an operation the player asked for did not happen. */
    public enum FailureReason {
        /** What was asked for does not exist. */
        NOT_FOUND,
        /** The pack's description of it cannot be turned into something real. */
        BROKEN,
        /** A requirement is not met. */
        LOCKED,
        /** It was already bought as often as allowed. */
        LIMIT_REACHED,
        /** The player does not have the EMC. */
        CANNOT_AFFORD,
        /** The pack does not allow it. */
        NOT_ALLOWED,
        /** The world is peaceful and the creature is not. */
        PEACEFUL,
        /** The game or another mod refused it. */
        REFUSED,
        /** A command of a shop entry failed. */
        COMMAND_FAILED,
        /** The commands ran but did not do what was promised. */
        VERIFY_FAILED
    }

    private Enums() {}
}
