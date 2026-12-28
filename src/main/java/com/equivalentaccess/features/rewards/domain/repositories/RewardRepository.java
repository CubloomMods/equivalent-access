package com.equivalentaccess.features.rewards.domain.repositories;

import com.equivalentaccess.features.rewards.domain.entities.RewardSetEntity;

/** The rewards the pack defines. */
public interface RewardRepository {
    /** The rewards as they are now. */
    RewardSetEntity current();
}
