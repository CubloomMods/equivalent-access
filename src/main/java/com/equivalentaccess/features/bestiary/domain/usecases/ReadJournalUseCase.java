package com.equivalentaccess.features.bestiary.domain.usecases;

import com.equivalentaccess.features.bestiary.domain.calculators.DropLinesCalculator;
import com.equivalentaccess.features.bestiary.domain.calculators.MilestoneCalculator;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureSettingsEntity;
import com.equivalentaccess.features.bestiary.domain.entities.JournalEntity;
import com.equivalentaccess.features.bestiary.domain.entities.JournalRowEntity;
import com.equivalentaccess.features.bestiary.domain.entities.ProgressEntity;
import com.equivalentaccess.features.bestiary.domain.entities.SigilOfferEntity;
import java.util.ArrayList;
import java.util.List;

/** Tells one player the creatures they know, and only the number of the rest. */
public final class ReadJournalUseCase {
    /** Leaves out what the settings hide. */
    public JournalEntity execute(ReadJournalParams params) {
        List<JournalRowEntity> known = new ArrayList<>();
        int unknown = 0;
        for (String id : params.creatures()) {
            CreatureSettingsEntity settings = params.settings().apply(id);
            if (!settings.shown()) continue;
            ProgressEntity progress = params.kills().of(id);
            if (progress.revealed()) {
                SigilOfferEntity offer = params.offers().apply(id);
                known.add(
                        new JournalRowEntity(
                                id,
                                progress,
                                settings.kills(),
                                settings.sigil(),
                                offer.price(),
                                DropLinesCalculator.of(
                                        offer,
                                        params.kills().drops(id),
                                        params.unseen(),
                                        params.sells()),
                                settings.portraitScale().orElse(1.0),
                                params.kills().favourite(id),
                                MilestoneCalculator.standing(
                                        settings.milestones(), progress.defeated())));
            } else {
                unknown++;
            }
        }
        return new JournalEntity(known, unknown);
    }
}
