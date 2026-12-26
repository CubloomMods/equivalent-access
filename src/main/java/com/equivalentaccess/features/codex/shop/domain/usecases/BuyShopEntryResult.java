package com.equivalentaccess.features.codex.shop.domain.usecases;

import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntryEntity;
import java.util.Optional;

/** How a purchase ended: the entry when there is one, and why it did not happen if it did not. */
public record BuyShopEntryResult(Optional<ShopEntryEntity> entry, Optional<Failure> failure) {}
