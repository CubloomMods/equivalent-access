package com.equivalentaccess.features.bestiary.domain.usecases;

import com.equivalentaccess.features.bestiary.domain.entities.ConfigReportEntity;
import java.util.ArrayList;
import java.util.List;

/** Lists what does not work in the Bestiary's files, for a pack maker. */
public final class CheckBestiaryUseCase {
    /** One line for each problem, each starting with its file. */
    public List<String> execute(CheckBestiaryParams params) {
        List<String> lines = new ArrayList<>();
        for (ConfigReportEntity report : params.reports()) {
            String file = report.file() + ": ";
            report.problems().forEach(problem -> lines.add(file + problem));
            report.entityId()
                    .filter(id -> !params.creature().test(id))
                    .ifPresent(id -> lines.add(file + "no creature is called " + id));
            report.items().stream()
                    .filter(item -> !params.item().test(item))
                    .forEach(item -> lines.add(file + "no item is called " + item));
        }
        return lines;
    }
}
