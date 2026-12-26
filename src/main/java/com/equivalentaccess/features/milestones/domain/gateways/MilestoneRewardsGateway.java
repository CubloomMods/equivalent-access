package com.equivalentaccess.features.milestones.domain.gateways;

/** What reaching a milestone does to one player. */
public interface MilestoneRewardsGateway {
    /** Teaches a knowledge set; false when the pack has no such set. */
    boolean learn(String setId);

    /** Runs a command as the server, with %player% replaced by the player's name. */
    void run(String command);

    /** Shows a message to the player. */
    void say(String message);
}
