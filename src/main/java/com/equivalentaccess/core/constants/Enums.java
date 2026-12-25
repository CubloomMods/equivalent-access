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
        VERIFY_FAILED,
        /** The purchase failed and the EMC taken for it could not be returned. */
        REFUND_FAILED
    }

    /** What a shop row is telling the player. */
    public enum RowTone {
        /** It can be bought. */
        NORMAL,
        /** A requirement is missing. */
        LOCKED,
        /** It was already bought or learned. */
        DONE
    }

    /** How much of a player's saved data a set of fact paths needs. */
    public enum SnapshotScope {
        /** Only the mod attachments. */
        ATTACHMENTS,
        /** The whole player. */
        FULL
    }

    private Enums() {}
}
