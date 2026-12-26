package com.equivalentaccess.features.bestiary.usecases;

import com.equivalentaccess.features.bestiary.domain.CreatureSettings;
import com.equivalentaccess.features.bestiary.domain.Journal;
import com.equivalentaccess.features.bestiary.domain.JournalRow;
import com.equivalentaccess.features.bestiary.domain.Progress;
import java.util.ArrayList;
import java.util.List;

/** Tells one player the creatures they know, and only the number of the rest. */
public final class ReadJournalUseCase {
    /** Leaves out what the settings hide. */
    public Journal execute(ReadJournalParams params) {
        List<JournalRow> known = new ArrayList<>();
        int unknown = 0;
        for (String id : params.creatures()) {
            CreatureSettings settings = params.settings().apply(id);
            if (!settings.shown()) continue;
            Progress progress = params.kills().of(id);
            if (progress.revealed()) {
                known.add(
                        new JournalRow(
                                id,
                                progress,
                                settings.kills(),
                                settings.sigil(),
                                params.kills().drops(id),
                                settings.portraitScale().orElse(1.0)));
            } else {
                unknown++;
            }
        }
        return new Journal(known, unknown);
    }
}
