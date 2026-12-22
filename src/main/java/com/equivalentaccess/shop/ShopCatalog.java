package com.equivalentaccess.shop;

import com.equivalentaccess.core.ConfigDirectory;

import java.util.List;
import java.util.Optional;

/** Every shop defined by the pack (config/equivalent_access/shops/*.json). */
public final class ShopCatalog {
    private static final ConfigDirectory<Shop> DIR = new ConfigDirectory<>("shops", Shop::parse);

    private ShopCatalog() {}

    public static List<Shop> all() {
        return DIR.get();
    }

    public static Optional<Shop> find(String id) {
        return all().stream().filter(s -> s.id().equals(id)).findFirst();
    }
}
