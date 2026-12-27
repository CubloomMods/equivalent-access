package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.gateways.RunningSearchGateway;
import java.util.Optional;

/** Either a search that has started, or why there is none to run. */
public record BeginSearchResult(
        Optional<RunningSearchGateway> running, Optional<Enums.SearchOutcome> ended) {}
