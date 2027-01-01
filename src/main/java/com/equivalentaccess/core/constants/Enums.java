package com.equivalentaccess.core.constants;

/** The enums of the mod. */
public final class Enums {
    /** Where an item's value comes from. */
    public enum ValueOrigin {
        /** The pack's entry for the item. */
        PACK_ITEM,
        /** The pack's entry for a tag the item is in. */
        PACK_TAG,
        /** Another item's value, which this one stands for. */
        COPIED,
        /** The values the mod ships. */
        BUILT_IN,
        /** What a recipe uses up. */
        RECIPE,
        /** The pack set it to 0, so it is not traded. */
        REMOVED
    }

    /** How many stories one purchase asks for. */
    public enum BuyAmount {
        /** The next one. */
        ONE,
        /** The pack's bulk amount together, or none. */
        BULK,
        /** As many as the balance reaches. */
        ALL
    }

    /** What clicking a story on the index does. */
    public enum RowClick {
        /** Turns to its page. */
        OPEN,
        /** Buys the first one. */
        BUY,
        /** Nothing: not owned and too dear. */
        NOTHING
    }

    /** Where a skill stands for a player. */
    public enum SkillState {
        /** Already theirs. */
        OWNED,
        /** May be bought, if the coins reach. */
        OPEN,
        /** Something else is needed first. */
        LOCKED
    }

    /** What a place on the Skills page is. */
    public enum SkillTarget {
        /** A school on the wheel. */
        SCHOOL,
        /** The middle of a ring, which leads back to the wheel. */
        BACK,
        /** The seal of the rank shown. */
        SEAL,
        /** A skill of the rank shown. */
        SKILL,
        /** A skill in the list of what a seal opens. */
        UNLOCK,
        /** A rank on the side rail. */
        RANK,
        /** The arrow to the school before this one. */
        PREVIOUS,
        /** The arrow to the school after this one. */
        NEXT,
        /** The button back to every school. */
        HOME,
        /** The button of the card. */
        BUTTON,
        /** The second school named on a card. */
        OTHER_SCHOOL,
        /** The pack's own button on a card. */
        EXTRA,
        /** What opens or closes the search. */
        SEARCH,
        /** A skill the search found. */
        RESULT,
        /** The cross that closes the sheet. */
        CLOSE
    }

    /** How the keyboard moves on the Skills page. */
    public enum FocusMove {
        /** To the one before, round the wheel or ring. */
        LEFT,
        /** To the one after, round the wheel or ring. */
        RIGHT,
        /** To the next part of the page. */
        ONWARD,
        /** To the part of the page before. */
        BACKWARD
    }

    /** What the button of a skill's card offers. */
    public enum CardButton {
        /** Buy it now. */
        BUY,
        /** Something else is needed first. */
        LOCKED,
        /** Already the player's. */
        OWNED,
        /** A seal that opens by itself and is not sold. */
        EARN,
        /** Leads to the first closed seal on the way. */
        GO_SEAL,
        /** Only coins are missing. */
        NEED
    }

    /** The unit a wait is told in. */
    public enum SpanUnit {
        /** Under an hour and a half. */
        MINUTES,
        /** Under two days. */
        HOURS,
        /** Anything longer. */
        DAYS
    }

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
        /** The player does not have the coins. */
        CANNOT_AFFORD,
        /** The item has no value, so it cannot be traded. */
        NOT_TRADABLE,
        /** Something inside the item has no value. */
        CONTENT_NOT_TRADABLE,
        /** The item has things inside that a sale would destroy unpaid. */
        HOLDS_ITEMS,
        /** The player locked the item against selling. */
        ITEM_LOCKED,
        /** The sale waits for the player to agree. */
        NOT_CONFIRMED,
        /** The player has not learned the item. */
        NOT_LEARNED,
        /** There is nowhere to put what was bought. */
        NO_ROOM,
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
        /** The purchase failed and the coins taken for it could not be returned. */
        REFUND_FAILED
    }

    /** How pricing the item in hand went. */
    public enum HeldOutcome {
        /** The item's value was set. */
        VALUE_SET,
        /** One line of a table was set. */
        LINE_SET,
        /** More than one table reads the item. */
        SEVERAL_TABLES,
        /** The item does not have the data asked for. */
        NOT_ON_ITEM,
        /** The item has more than one entry, so which one is meant is unknown. */
        MANY_ENTRIES,
        /** The entry's level is not 1. */
        HIGHER_LEVEL,
        /** The table multiplies, and a value is not a factor. */
        MULTIPLIER,
        /** The entry writes its one rule beside its value, so a second cannot be added. */
        ONE_RULE_ENTRY,
        /** The values file could not be changed. */
        BROKEN
    }

    /** What a compass found when it was used. */
    public enum SearchOutcome {
        /** A place other than the last one. */
        NEW_PLACE,
        /** The same place as the last search. */
        SAME_PLACE,
        /** No place within reach. */
        NOTHING,
        /** The place does not spawn in this dimension. */
        OTHER_DIMENSION
    }

    /** Where a player stands with the compass of a place. */
    public enum CompassStanding {
        /** Not bought yet. */
        FOR_SALE,
        /** Bought, and kept in the Codex. */
        STORED,
        /** Bought, and on the player. */
        CARRIED
    }

    /** What a player asks to do with a compass. */
    public enum CompassAction {
        /** Pay for it once. */
        BUY,
        /** Put it in the inventory. */
        TAKE,
        /** Put it back in the Codex. */
        RETURN,
        /** Mark it as a favourite, or unmark it. */
        FAVOURITE
    }

    /** What a click on the page of a place lands on. */
    public enum PlaceSpot {
        /** The way back to the list. */
        BACK,
        /** The favourite mark. */
        STAR,
        /** The button that buys, takes or returns. */
        BUTTON
    }

    /** What an item keeps besides what a vanilla container holds, worst last. */
    public enum Holding {
        /** Nothing that a sale would lose. */
        EMPTY,
        /** It cannot be told. */
        UNKNOWN,
        /** Something that a sale would destroy without paying for it. */
        HOLDS
    }

    /** A line a price tooltip can show. */
    public enum PriceLine {
        /** What selling all that is pointed at pays. */
        SELLS_FOR,
        /** What buying one costs. */
        BUY,
        /** What selling one of them pays. */
        EACH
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

    /** What a creature a sigil summoned leaves behind. */
    public enum LootMode {
        /** Its drops, thinned only where a chance says so. */
        FULL,
        /** No items and no experience. */
        NONE
    }

    /** Which creatures the Bestiary's contents page lists. */
    public enum JournalFilter {
        /** Every one the player knows, and a dash for each other. */
        ALL,
        /** Those whose sigil is unlocked. */
        SEALED,
        /** Those on the way to unlocking, the nearest first. */
        CLOSE
    }

    /** How often a creature leaves one of its drops. */
    public enum DropRarity {
        /** At least every other kill. */
        COMMON,
        /** At least one kill in ten. */
        UNCOMMON,
        /** Less often than that. */
        RARE
    }

    /** Which layer decided a creature's setting. */
    public enum SettingSource {
        /** The creature's own file. */
        CREATURE,
        /** The rules for its mod. */
        MOD,
        /** The shared rules. */
        RULES,
        /** A choice the mod ships. */
        BUILT_IN,
        /** Nobody said, so it follows from the game. */
        AUTOMATIC
    }

    /** What a drop the player has not seen gives away. */
    public enum UnseenDrops {
        /** Only how rare it is. */
        SECRET,
        /** How rare it is and its chance. */
        CHANCE,
        /** The item itself and its chance. */
        SHOWN
    }

    /** A way into the Codex, each of which a pack can turn off. */
    public enum CodexWay {
        /** The placed table. */
        TABLE,
        /** The carried tablet. */
        TABLET,
        /** The key. */
        KEY
    }

    /** When items outside the Codex show prices. */
    public enum PriceTooltips {
        /** Every time. */
        ALWAYS,
        /** While Shift is held. */
        SHIFT,
        /** Never. */
        OFF;

        /** Whether the lines show; inside the Codex they always do. */
        public boolean shows(boolean inCodex, boolean shift) {
            return inCodex || this == ALWAYS || (this == SHIFT && shift);
        }
    }

    /** When a recipe of the table or the tablet works. */
    public enum CodexRecipe {
        /** The table's, while the table is on. */
        TABLE,
        /** The tablet's made from a table, while both are on. */
        TABLET_FROM_TABLE,
        /** The tablet's made without one, while the tablet is on and the table off. */
        TABLET_ALONE
    }

    /** The two lists that narrow the compass page. */
    public enum Picker {
        /** Where a place comes from: the game or a mod. */
        SOURCE,
        /** Where a place can be found. */
        DIMENSION
    }

    /** The coin a group of compasses has earned. */
    public enum Metal {
        /** None yet. */
        NONE,
        /** The first share of the group is owned. */
        COPPER,
        /** The second share of the group is owned. */
        SILVER,
        /** The whole group is owned. */
        GOLD
    }

    /** What a click on the grid does with a held item. */
    public enum GridClick {
        /** The held item is offered for sale. */
        SELL,
        /** One more of the held item is bought. */
        BUY,
        /** The click is ignored. */
        NOTHING
    }

    /** Holds constants only: never made. */
    private Enums() {}
}
