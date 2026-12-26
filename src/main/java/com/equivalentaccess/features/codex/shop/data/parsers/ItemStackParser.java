package com.equivalentaccess.features.codex.shop.data.parsers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.caches.BoundedCache;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;

/** Builds real stacks from the JSON of shop files, parsing each text once. */
public final class ItemStackParser {
    /** Item stacks already parsed, so that a row is not read again each time. */
    private final BoundedCache<String, JsonElement> parsed =
            new BoundedCache<>(Constants.Shop.PARSED_STACKS);

    /** The stack ({@code {"id":..., "count":..., "components":{...}}}), if the game knows it. */
    public Optional<ItemStack> resolve(HolderLookup.Provider registries, String stackJson) {
        return ItemStack.CODEC
                .parse(
                        RegistryOps.create(JsonOps.INSTANCE, registries),
                        parsed.get(stackJson, JsonParser::parseString))
                .result();
    }
}
