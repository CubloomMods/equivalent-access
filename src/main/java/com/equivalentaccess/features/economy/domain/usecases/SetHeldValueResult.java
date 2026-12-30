package com.equivalentaccess.features.economy.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.economy.domain.entities.TableLineEntity;
import java.util.List;
import java.util.Optional;

/**
 * How pricing the held item went.
 *
 * @param outcome what was done, or why nothing was
 * @param line the table line written or wanted, for outcomes about one table
 * @param components the data to choose from, when there is more than one table
 */
public record SetHeldValueResult(
        Enums.HeldOutcome outcome, Optional<TableLineEntity> line, List<String> components) {}
