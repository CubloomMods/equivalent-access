package com.equivalentaccess.features.shop.data;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;

/** Builds real stacks from the JSON of shop files. */
public final class ItemStacks {
    private ItemStacks() {}

    /** The stack ({@code {"id":..., "count":..., "components":{...}}}), if the game knows it. */
    public static Optional<ItemStack> resolve(HolderLookup.Provider registries, String stackJson) {
        return ItemStack.CODEC
                .parse(
                        RegistryOps.create(JsonOps.INSTANCE, registries),
                        JsonParser.parseString(stackJson))
                .result();
    }
}
