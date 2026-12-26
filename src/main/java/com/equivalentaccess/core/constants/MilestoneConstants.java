package com.equivalentaccess.core.constants;

/** Fixed values of milestones. */
public final class MilestoneConstants {
    /** The milestones file a fresh install gets. */
    public static final String SAMPLE =
            """
            {
              "facts": {},
              "milestones": []
            }
            """;

    /** Ticks between checks of statistics, which are cheap. */
    public static final int STATISTICS_TICKS = 40;

    /** Ticks between checks of saved data, which cost a snapshot. */
    public static final int SAVED_DATA_TICKS = 100;

    /** Ticks between passes; both intervals are multiples of it. */
    public static final int PASS_TICKS = 20;

    /** The mod whose quests show milestone progress. */
    public static final String QUEST_MOD = "ftbquests";

    /** Ticks between checks of one quest task. */
    public static final int QUEST_CHECK_TICKS = 100;

    /** Holds constants only: never made. */
    private MilestoneConstants() {}
}
