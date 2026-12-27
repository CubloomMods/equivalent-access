package com.equivalentaccess.features.surveyor.client.entities;

import java.util.Optional;

/** Where each part of a place's page sits, from the top of the window; empty parts are left out. */
public record PlaceLayoutEntity(
        Optional<Integer> residents,
        Optional<Integer> loot,
        Optional<Integer> toLearn,
        Optional<Integer> only,
        int button) {}
