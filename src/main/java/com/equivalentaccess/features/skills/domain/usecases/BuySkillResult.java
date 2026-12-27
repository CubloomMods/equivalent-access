package com.equivalentaccess.features.skills.domain.usecases;

import com.equivalentaccess.core.errors.Failure;
import java.util.Optional;

/** How a purchase ended: what was asked for, when it exists, and why it failed if it did. */
public record BuySkillResult(Optional<String> name, Optional<Failure> failure) {}
