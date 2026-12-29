package com.equivalentaccess.features.economy.domain.repositories;

import java.util.List;
import java.util.Optional;

/** Keeps the lists of values that pack makers ask for. */
public interface ValueReportRepository {
    /** Keeps the lines under a name; says where, or nothing when they could not be written. */
    Optional<String> save(String name, List<String> lines);
}
