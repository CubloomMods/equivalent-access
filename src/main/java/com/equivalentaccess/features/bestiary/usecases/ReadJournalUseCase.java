package com.equivalentaccess.features.bestiary.usecases;

import com.equivalentaccess.features.bestiary.domain.CreatureSettings;
import com.equivalentaccess.features.bestiary.domain.DropLines;
import com.equivalentaccess.features.bestiary.domain.Journal;
import com.equivalentaccess.features.bestiary.domain.JournalRow;
import com.equivalentaccess.features.bestiary.domain.Milestones;
import com.equivalentaccess.features.bestiary.domain.Progress;
import com.equivalentaccess.features.bestiary.domain.SigilOffer;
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
                SigilOffer offer = params.offers().apply(id);
                known.add(
                        new JournalRow(
                                id,
                                progress,
                                settings.kills(),
                                settings.sigil(),
                                offer.price(),
                                DropLines.of(
                                        offer,
                                        params.kills().drops(id),
                                        params.unseen(),
                                        params.sells()),
                                settings.portraitScale().orElse(1.0),
                                params.kills().favourite(id),
                                Milestones.standing(settings.milestones(), progress.defeated())));
            } else {
                unknown++;
            }
        }
        return new Journal(known, unknown);
    }
}
