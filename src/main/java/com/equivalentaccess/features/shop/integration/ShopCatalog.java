package com.equivalentaccess.features.shop.integration;

import com.equivalentaccess.features.shop.data.JsonShopRepository;
import com.equivalentaccess.features.shop.data.ShopModel;
import com.equivalentaccess.features.shop.domain.Shop;
import com.equivalentaccess.features.shop.domain.ShopRepository;
import com.equivalentaccess.shared.config.JsonDirectorySource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.equivalentaccess.shared.platform.ModPaths;
import java.util.List;
import java.util.Optional;

/** Every shop of the pack. */
public final class ShopCatalog {
    private static final ShopRepository REPOSITORY =
            new JsonShopRepository(
                    new ReloadingConfig<>(
                            new JsonDirectorySource<>(
                                    ModPaths.config("shops"), ShopModel::fromJson),
                            models -> models.stream().map(ShopModel::toEntity).toList(),
                            List.of(),
                            System::currentTimeMillis));

    private ShopCatalog() {}

    public static List<Shop> all() {
        return REPOSITORY.all();
    }

    public static Optional<Shop> find(String id) {
        return REPOSITORY.find(id);
    }
}
