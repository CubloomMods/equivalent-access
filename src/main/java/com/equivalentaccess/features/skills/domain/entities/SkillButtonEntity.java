package com.equivalentaccess.features.skills.domain.entities;

import java.util.List;

/**
 * A button a pack puts on a skill's card, beside the mod's own.
 *
 * @param school the id of the school it opens, empty when it runs commands
 * @param commands run as the player on the server, each time it is pressed
 */
public record SkillButtonEntity(String label, String school, List<String> commands) {
    /** Keeps its own copy of the commands. */
    public SkillButtonEntity {
        commands = List.copyOf(commands);
    }
}
