package com.equivalentaccess.features.skills.data.models;

import com.equivalentaccess.features.skills.domain.entities.SchoolEntity;
import com.equivalentaccess.shared.config.models.ReportingModel;
import java.util.List;

/**
 * One school file, {@code config/equivalent_access/skills/<id>.json}, and what had to be left out
 * of it. The format is in {@code docs/guide/skills.md}.
 */
public record SchoolModel(SchoolEntity entity, List<String> problems) implements ReportingModel {
    /** Keeps its own copy of the problems. */
    public SchoolModel {
        problems = List.copyOf(problems);
    }
}
