package com.equivalentaccess.features.bestiary.usecases;

import com.equivalentaccess.features.bestiary.domain.Milestone;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Gives the coins and runs the commands of every milestone a player has passed and not yet had, so
 * that one added later is caught up on the next kill.
 */
public final class ClaimMilestonesUseCase {
    /** Returns the milestones given now, the lowest first. A summoned kill gives none. */
    public List<Milestone> execute(ClaimMilestonesParams params) {
        List<Milestone> given = new ArrayList<>();
        if (params.summoned() || !params.settings().shown()) return given;
        for (Milestone each :
                params.settings().milestones().stream()
                        .sorted(Comparator.comparingInt(Milestone::kills))
                        .toList()) {
            // by name where there is one, so that moving its kills does not pay it again
            String key =
                    params.entityId() + "#" + (each.name().isEmpty() ? each.kills() : each.name());
            if (params.progress().defeated() < each.kills() || params.claimed().claimed(key)) {
                continue;
            }
            // claimed first: a command that kills cannot earn the same reward again
            params.claimed().claim(key);
            params.wallet().add(each.coins());
            each.commands().forEach(command -> params.command().accept(fill(command, params)));
            given.add(each);
        }
        return given;
    }

    private static String fill(String command, ClaimMilestonesParams params) {
        return command.replace("{player}", params.playerName())
                .replace("%player%", params.playerName())
                .replace("{creature}", params.entityId())
                .replace("%creature%", params.entityId());
    }
}
